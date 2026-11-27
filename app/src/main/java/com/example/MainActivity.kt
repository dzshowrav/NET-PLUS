package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notification.NotificationActions
import com.example.notification.NotificationChannelManager
import com.example.permissions.PermissionManager
import com.example.ui.MainScreen
import com.example.ui.NetPulseViewModel
import com.example.ui.SettingsScreen
import com.example.ui.theme.NetPulseTheme

private enum class NetPulseRoute {
    MAIN,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    private val viewModel: NetPulseViewModel by viewModels()
    private var currentRoute by mutableStateOf(NetPulseRoute.MAIN)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationChannelManager.ensureChannelsCreated(applicationContext)
        handleIncomingIntent(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val monitoringState by viewModel.monitoringState.collectAsStateWithLifecycle()
            val permissionStatus by viewModel.permissionStatus.collectAsStateWithLifecycle()
            val bannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshSystemStatus()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                viewModel.refreshSystemStatus()
                if (granted && !monitoringState.isServiceActive) {
                    viewModel.startMonitoring()
                }
            }

            val requestNotificationPermission: () -> Unit = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    PermissionManager.openNotificationSettings(this@MainActivity)
                }
            }

            NetPulseTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor
            ) {
                AnimatedContent(
                    targetState = currentRoute,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "netpulse_route_transition"
                ) { route ->
                    when (route) {
                        NetPulseRoute.MAIN -> {
                            MainScreen(
                                monitoringState = monitoringState,
                                settings = settings,
                                permissionStatus = permissionStatus,
                                bannerMessage = bannerMessage,
                                onStartMonitoring = viewModel::startMonitoring,
                                onStopMonitoring = viewModel::stopMonitoring,
                                onPauseMonitoring = viewModel::pauseMonitoring,
                                onResumeMonitoring = viewModel::resumeMonitoring,
                                onRequestNotificationPermission = requestNotificationPermission,
                                onOpenNotificationSettings = {
                                    PermissionManager.openNotificationSettings(this@MainActivity)
                                },
                                onOpenChannelSettings = {
                                    PermissionManager.openNotificationChannelSettings(this@MainActivity)
                                },
                                onOpenBatterySettings = {
                                    PermissionManager.openBatteryOptimizationSettings(this@MainActivity)
                                },
                                onOpenSettings = { currentRoute = NetPulseRoute.SETTINGS },
                                onDismissBanner = viewModel::clearBannerMessage
                            )
                        }

                        NetPulseRoute.SETTINGS -> {
                            SettingsScreen(
                                settings = settings,
                                onNavigateBack = { currentRoute = NetPulseRoute.MAIN },
                                onThemeModeChange = viewModel::setThemeMode,
                                onDynamicColorChange = viewModel::setDynamicColor,
                                onNotificationStyleChange = viewModel::setNotificationStyle,
                                onDisplayMetricsChange = viewModel::setDisplayMetrics,
                                onSpeedUnitChange = viewModel::setSpeedUnit,
                                onDecimalPrecisionChange = viewModel::setDecimalPrecision,
                                onShowNetworkTypeChange = viewModel::setShowNetworkType,
                                onShowConnectionStatusChange = viewModel::setShowConnectionStatus,
                                onShowStatusBarSpeedIconChange = viewModel::setShowStatusBarSpeedIcon,
                                onLockscreenVisibilityChange = viewModel::setLockscreenVisibility,
                                onSamplingIntervalChange = viewModel::setSamplingInterval,
                                onLowPowerModeChange = viewModel::setLowPowerMode,
                                onAutoStartOnBootChange = viewModel::setAutoStartOnBoot,
                                onOpenChannelSettings = {
                                    PermissionManager.openNotificationChannelSettings(this@MainActivity)
                                },
                                onOpenBatterySettings = {
                                    PermissionManager.openBatteryOptimizationSettings(this@MainActivity)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(NotificationActions.EXTRA_OPEN_SETTINGS, false)) {
            currentRoute = NetPulseRoute.SETTINGS
        } else if (intent.action == NotificationActions.ACTION_START) {
            currentRoute = NetPulseRoute.MAIN
            if (PermissionManager.checkStatus(applicationContext).canDisplayNotifications) {
                viewModel.startMonitoring()
            }
        }
    }
}
