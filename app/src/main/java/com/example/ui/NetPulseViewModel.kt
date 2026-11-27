package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoring.MonitoringService
import com.example.monitoring.MonitoringState
import com.example.monitoring.MonitoringStateHolder
import com.example.network.NetworkObserver
import com.example.permissions.PermissionManager
import com.example.permissions.SystemPermissionStatus
import com.example.settings.DisplayMetricsMode
import com.example.settings.LockscreenVisibility
import com.example.settings.NetPulseSettings
import com.example.settings.NotificationStyleMode
import com.example.settings.SamplingInterval
import com.example.settings.SettingsRepository
import com.example.settings.SpeedUnit
import com.example.settings.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NetPulseViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val settingsRepository = SettingsRepository(appContext)
    private val networkObserver = NetworkObserver(appContext)

    val settings: StateFlow<NetPulseSettings> = settingsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NetPulseSettings()
        )

    val monitoringState: StateFlow<MonitoringState> = MonitoringStateHolder.state

    private val _permissionStatus = MutableStateFlow(PermissionManager.checkStatus(appContext))
    val permissionStatus: StateFlow<SystemPermissionStatus> = _permissionStatus.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    init {
        refreshSystemStatus()
    }

    fun refreshSystemStatus() {
        _permissionStatus.value = PermissionManager.checkStatus(appContext)
        // Update current network info even when the service is stopped
        if (!monitoringState.value.isServiceActive) {
            val latestNet = networkObserver.refreshNow()
            MonitoringStateHolder.update { it.copy(network = latestNet) }
        }
    }

    fun startMonitoring() {
        _statusBannerMessage.value = null
        runCatching {
            MonitoringService.start(appContext)
        }.onFailure { err ->
            _statusBannerMessage.value =
                "Could not start monitoring service: ${err.localizedMessage ?: "System restricted background start"}"
        }
    }

    fun stopMonitoring() {
        _statusBannerMessage.value = null
        runCatching {
            MonitoringService.stop(appContext)
        }
    }

    fun pauseMonitoring() {
        runCatching {
            MonitoringService.pause(appContext)
        }
    }

    fun resumeMonitoring() {
        runCatching {
            MonitoringService.resume(appContext)
        }
    }

    fun clearBannerMessage() {
        _statusBannerMessage.value = null
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        settingsRepository.setThemeMode(mode)
    }

    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setDynamicColor(enabled)
    }

    fun setNotificationStyle(style: NotificationStyleMode) = viewModelScope.launch {
        settingsRepository.setNotificationStyle(style)
    }

    fun setDisplayMetrics(mode: DisplayMetricsMode) = viewModelScope.launch {
        settingsRepository.setDisplayMetrics(mode)
    }

    fun setSpeedUnit(unit: SpeedUnit) = viewModelScope.launch {
        settingsRepository.setSpeedUnit(unit)
    }

    fun setDecimalPrecision(precision: Int) = viewModelScope.launch {
        settingsRepository.setDecimalPrecision(precision)
    }

    fun setShowNetworkType(show: Boolean) = viewModelScope.launch {
        settingsRepository.setShowNetworkType(show)
    }

    fun setShowConnectionStatus(show: Boolean) = viewModelScope.launch {
        settingsRepository.setShowConnectionStatus(show)
    }

    fun setShowStatusBarSpeedIcon(show: Boolean) = viewModelScope.launch {
        settingsRepository.setShowStatusBarSpeedIcon(show)
    }

    fun setLockscreenVisibility(visibility: LockscreenVisibility) = viewModelScope.launch {
        settingsRepository.setLockscreenVisibility(visibility)
    }

    fun setSamplingInterval(interval: SamplingInterval) = viewModelScope.launch {
        settingsRepository.setSamplingInterval(interval)
    }

    fun setLowPowerMode(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setLowPowerMode(enabled)
    }

    fun setAutoStartOnBoot(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setAutoStartOnBoot(enabled)
    }
}
