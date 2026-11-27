package com.example.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import com.example.monitoring.MonitoringService

/**
 * Handles explicit notification action PendingIntents (Pause, Resume, Stop).
 * Includes a lightweight debounce guard to prevent duplicate rapid taps from racing.
 */
class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return

        val now = SystemClock.elapsedRealtime()
        if (action == lastAction && (now - lastActionTimestampMs) < DEBOUNCE_MS) {
            return
        }
        lastAction = action
        lastActionTimestampMs = now

        when (action) {
            NotificationActions.ACTION_PAUSE -> MonitoringService.pause(context)
            NotificationActions.ACTION_RESUME -> MonitoringService.resume(context)
            NotificationActions.ACTION_STOP -> MonitoringService.stop(context)
        }
    }

    companion object {
        private const val DEBOUNCE_MS = 350L
        @Volatile
        private var lastAction: String? = null
        @Volatile
        private var lastActionTimestampMs: Long = 0L
    }
}
