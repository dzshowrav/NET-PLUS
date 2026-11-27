package com.example.monitoring

import com.example.network.ConnectionStatus
import com.example.network.NetworkInfo
import com.example.network.NetworkType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class MonitoringStatus {
    STOPPED,
    RUNNING,
    PAUSED
}

data class SpeedReading(
    val downloadBytesPerSec: Double = 0.0,
    val uploadBytesPerSec: Double = 0.0,
    val combinedBytesPerSec: Double = 0.0,
    val isMeasurementUnavailable: Boolean = false,
    val timestampElapsedMs: Long = 0L
)

data class MonitoringState(
    val status: MonitoringStatus = MonitoringStatus.STOPPED,
    val speed: SpeedReading = SpeedReading(),
    val network: NetworkInfo = NetworkInfo(NetworkType.NONE, ConnectionStatus.DISCONNECTED),
    val errorMessage: String? = null
) {
    val isRunning: Boolean get() = status == MonitoringStatus.RUNNING
    val isPaused: Boolean get() = status == MonitoringStatus.PAUSED
    val isServiceActive: Boolean get() = status != MonitoringStatus.STOPPED
}

/**
 * Shared in-process state holder synchronizing MonitoringService, NotificationRenderer,
 * and the Compose UI without spawning duplicate monitoring loops.
 */
object MonitoringStateHolder {
    private val _state = MutableStateFlow(MonitoringState())
    val state: StateFlow<MonitoringState> = _state.asStateFlow()

    fun update(transform: (MonitoringState) -> MonitoringState) {
        _state.update(transform)
    }

    fun setStopped(network: NetworkInfo? = null) {
        _state.update { current ->
            current.copy(
                status = MonitoringStatus.STOPPED,
                speed = SpeedReading(),
                network = network ?: current.network,
                errorMessage = null
            )
        }
    }
}
