package com.example.monitoring

import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.network.NetworkInfo
import com.example.network.NetworkObserver
import com.example.notification.NotificationActions
import com.example.notification.NotificationChannelManager
import com.example.notification.NotificationRenderer
import com.example.notification.StatusBarSpeedIconGenerator
import com.example.settings.NetPulseSettings
import com.example.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Dedicated foreground service running a single TrafficStats sampling loop and
 * maintaining a persistent, silently-updating real-time speed notification.
 */
class MonitoringService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private lateinit var settingsRepository: SettingsRepository
    private lateinit var networkObserver: NetworkObserver
    private lateinit var notificationManager: NotificationManager
    private lateinit var notificationRenderer: NotificationRenderer
    private val iconGenerator = StatusBarSpeedIconGenerator()
    private val trafficCollector: TrafficStatsCollector = AndroidTrafficStatsCollector()
    private val throughputCalculator = ThroughputCalculator()

    private var samplingJob: Job? = null
    private var settingsJob: Job? = null
    private var networkJob: Job? = null

    @Volatile
    private var currentSettings: NetPulseSettings = NetPulseSettings()
    @Volatile
    private var isForegroundStarted = false
    @Volatile
    private var lastRenderedSignature: String? = null
    @Volatile
    private var lastNetworkTypeName: String? = null

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(applicationContext)
        networkObserver = NetworkObserver(applicationContext)
        notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationRenderer = NotificationRenderer(applicationContext, iconGenerator)

        NotificationChannelManager.ensureChannelsCreated(applicationContext)
        networkObserver.startObserving()
        observeSettings()
        observeNetwork()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            NotificationActions.ACTION_PAUSE -> handlePause()
            NotificationActions.ACTION_RESUME -> handleResume()
            NotificationActions.ACTION_STOP -> {
                handleStop(explicitByUser = true)
                return START_NOT_STICKY
            }
            NotificationActions.ACTION_START, null -> handleStart()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        samplingJob?.cancel()
        settingsJob?.cancel()
        networkJob?.cancel()
        networkObserver.stopObserving()
        iconGenerator.clearCache()
        throughputCalculator.reset()
        MonitoringStateHolder.setStopped(networkObserver.refreshNow())
        runCatching {
            notificationManager.cancel(NotificationChannelManager.MONITORING_NOTIFICATION_ID)
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun observeSettings() {
        settingsJob?.cancel()
        settingsJob = serviceScope.launch {
            settingsRepository.settingsFlow.collectLatest { settings ->
                currentSettings = settings
                NotificationChannelManager.ensureChannelsCreated(
                    applicationContext,
                    settings.lockscreenVisibility
                )
                if (isForegroundStarted) {
                    pushNotificationUpdate(force = true)
                }
            }
        }
    }

    private fun observeNetwork() {
        networkJob?.cancel()
        networkJob = serviceScope.launch {
            networkObserver.networkInfo.collectLatest { netInfo ->
                val typeChanged = lastNetworkTypeName != null &&
                    lastNetworkTypeName != netInfo.type.name
                lastNetworkTypeName = netInfo.type.name

                if (typeChanged) {
                    // Reset baseline cleanly on Wi-Fi <-> Mobile Data handover to prevent stale deltas
                    throughputCalculator.reset()
                }

                MonitoringStateHolder.update { state ->
                    state.copy(
                        network = netInfo,
                        speed = if (!netInfo.isConnected) SpeedReading() else state.speed
                    )
                }

                if (isForegroundStarted) {
                    pushNotificationUpdate(force = true)
                }
            }
        }
    }

    private fun handleStart() {
        serviceScope.launch {
            settingsRepository.setWasExplicitlyStopped(false)
            currentSettings = settingsRepository.getCurrentSettings()
        }

        val currentNetwork = networkObserver.refreshNow()
        throughputCalculator.reset()

        MonitoringStateHolder.update {
            it.copy(
                status = MonitoringStatus.RUNNING,
                speed = SpeedReading(),
                network = currentNetwork,
                errorMessage = null
            )
        }

        promoteToForegroundIfNeeded()
        startSamplingLoop()
    }

    private fun handlePause() {
        if (!isForegroundStarted) {
            // If service wasn't promoted yet, stop cleanly
            stopSelf()
            return
        }
        samplingJob?.cancel()
        samplingJob = null
        throughputCalculator.reset()

        MonitoringStateHolder.update {
            it.copy(
                status = MonitoringStatus.PAUSED,
                speed = SpeedReading()
            )
        }
        pushNotificationUpdate(force = true)
    }

    private fun handleResume() {
        if (!isForegroundStarted) {
            handleStart()
            return
        }
        throughputCalculator.reset()
        MonitoringStateHolder.update {
            it.copy(
                status = MonitoringStatus.RUNNING,
                speed = SpeedReading(),
                errorMessage = null
            )
        }
        pushNotificationUpdate(force = true)
        startSamplingLoop()
    }

    private fun handleStop(explicitByUser: Boolean) {
        samplingJob?.cancel()
        samplingJob = null
        throughputCalculator.reset()

        if (explicitByUser) {
            serviceScope.launch {
                runCatching { settingsRepository.setWasExplicitlyStopped(true) }
            }
        }

        MonitoringStateHolder.setStopped(networkObserver.refreshNow())
        isForegroundStarted = false
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        runCatching {
            notificationManager.cancel(NotificationChannelManager.MONITORING_NOTIFICATION_ID)
        }
        stopSelf()
    }

    private fun promoteToForegroundIfNeeded() {
        val state = MonitoringStateHolder.state.value
        val rendered = notificationRenderer.render(state, currentSettings)
        lastRenderedSignature = rendered.contentSignature

        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }

        ServiceCompat.startForeground(
            this,
            NotificationChannelManager.MONITORING_NOTIFICATION_ID,
            rendered.notification,
            fgsType
        )
        isForegroundStarted = true
    }

    private fun startSamplingLoop() {
        // Prevent duplicate sampling loops
        samplingJob?.cancel()
        samplingJob = serviceScope.launch {
            // Establish initial baseline immediately
            val initialSample = trafficCollector.sample()
            val netInfo = networkObserver.networkInfo.value
            val initialReading = throughputCalculator.calculate(initialSample, netInfo.isConnected)
            MonitoringStateHolder.update {
                it.copy(speed = initialReading, network = netInfo)
            }
            pushNotificationUpdate(force = true)

            while (isActive) {
                val intervalMs = currentSettings.effectiveIntervalMillis
                delay(intervalMs)

                if (MonitoringStateHolder.state.value.status != MonitoringStatus.RUNNING) {
                    break
                }

                val currentNet = networkObserver.networkInfo.value
                val sample = trafficCollector.sample()
                val reading = throughputCalculator.calculate(sample, currentNet.isConnected)

                MonitoringStateHolder.update { state ->
                    state.copy(
                        speed = reading,
                        network = currentNet
                    )
                }

                pushNotificationUpdate(force = false)
            }
        }
    }

    private fun pushNotificationUpdate(force: Boolean) {
        if (!isForegroundStarted) return
        val state = MonitoringStateHolder.state.value
        val rendered = notificationRenderer.render(state, currentSettings)

        // Skip redundant notification IPC updates when content hasn't changed (e.g., idle 0 B/s)
        if (!force && rendered.contentSignature == lastRenderedSignature) {
            return
        }
        lastRenderedSignature = rendered.contentSignature

        runCatching {
            notificationManager.notify(
                NotificationChannelManager.MONITORING_NOTIFICATION_ID,
                rendered.notification
            )
        }
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, MonitoringService::class.java).apply {
                action = NotificationActions.ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun pause(context: Context) {
            val intent = Intent(context, MonitoringService::class.java).apply {
                action = NotificationActions.ACTION_PAUSE
            }
            context.startService(intent)
        }

        fun resume(context: Context) {
            val intent = Intent(context, MonitoringService::class.java).apply {
                action = NotificationActions.ACTION_RESUME
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, MonitoringService::class.java).apply {
                action = NotificationActions.ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
