package com.example.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.example.R
import com.example.settings.LockscreenVisibility

object NotificationChannelManager {

    const val MONITORING_CHANNEL_ID = "netpulse_monitoring"
    const val ALERTS_CHANNEL_ID = "netpulse_alerts"
    const val MONITORING_NOTIFICATION_ID = 1001
    const val BOOT_RESUME_NOTIFICATION_ID = 1002

    fun ensureChannelsCreated(
        context: Context,
        lockscreenVisibility: LockscreenVisibility = LockscreenVisibility.PUBLIC
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val monitoringChannel = NotificationChannel(
            MONITORING_CHANNEL_ID,
            context.getString(R.string.channel_monitoring_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.channel_monitoring_desc)
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
            this.lockscreenVisibility = when (lockscreenVisibility) {
                LockscreenVisibility.PUBLIC -> Notification.VISIBILITY_PUBLIC
                LockscreenVisibility.PRIVATE -> Notification.VISIBILITY_PRIVATE
            }
        }

        val alertsChannel = NotificationChannel(
            ALERTS_CHANNEL_ID,
            context.getString(R.string.channel_alerts_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.channel_alerts_desc)
            setShowBadge(false)
            enableVibration(false)
            setSound(null, null)
        }

        manager.createNotificationChannel(monitoringChannel)
        manager.createNotificationChannel(alertsChannel)
    }
}
