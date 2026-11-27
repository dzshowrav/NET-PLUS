package com.example.monitoring

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.notification.NotificationActions
import com.example.notification.NotificationChannelManager
import com.example.permissions.PermissionManager
import com.example.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Optional boot auto-start receiver.
 * - Starts monitoring only if Auto-Start on Boot is enabled AND the user did not explicitly press Stop.
 * - Gracefully handles Android 12+/15+ background foreground-service start restrictions by showing
 *   a quiet one-tap resume notification if direct launch is restricted by the OS.
 */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_LOCKED_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SettingsRepository(appContext)
                val settings = repo.getCurrentSettings()
                if (!settings.autoStartOnBoot || settings.wasExplicitlyStopped) {
                    return@launch
                }

                try {
                    MonitoringService.start(appContext)
                } catch (_: Exception) {
                    // Android 12+/15+ may restrict starting specialUse FGS directly from boot.
                    // Offer a quiet tap-to-resume notification when notification permission allows.
                    postTapToResumeNotice(appContext)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun postTapToResumeNotice(context: Context) {
        if (!PermissionManager.checkStatus(context).canDisplayNotifications) return
        NotificationChannelManager.ensureChannelsCreated(context)

        val notification = NotificationCompat.Builder(
            context,
            NotificationChannelManager.ALERTS_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_stat_netpulse)
            .setContentTitle(context.getString(R.string.boot_resume_title))
            .setContentText(context.getString(R.string.boot_resume_body))
            .setAutoCancel(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(NotificationActions.startFromBootNoticePendingIntent(context))
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        runCatching {
            manager?.notify(NotificationChannelManager.BOOT_RESUME_NOTIFICATION_ID, notification)
        }
    }
}
