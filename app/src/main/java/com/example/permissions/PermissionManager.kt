package com.example.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.notification.NotificationChannelManager

data class SystemPermissionStatus(
    val hasNotificationPermission: Boolean = true,
    val areNotificationsEnabled: Boolean = true,
    val isIgnoringBatteryOptimizations: Boolean = false,
    val requiresRuntimeNotificationPermission: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
) {
    val canDisplayNotifications: Boolean
        get() = hasNotificationPermission && areNotificationsEnabled
}

object PermissionManager {

    fun checkStatus(context: Context): SystemPermissionStatus {
        val appContext = context.applicationContext
        val hasRuntimePerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val notificationsEnabled = NotificationManagerCompat.from(appContext)
            .areNotificationsEnabled()

        val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val ignoringBatteryOpt = runCatching {
            powerManager?.isIgnoringBatteryOptimizations(appContext.packageName) ?: false
        }.getOrDefault(false)

        return SystemPermissionStatus(
            hasNotificationPermission = hasRuntimePerm,
            areNotificationsEnabled = notificationsEnabled,
            isIgnoringBatteryOptimizations = ignoringBatteryOpt,
            requiresRuntimeNotificationPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        )
    }

    fun openNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openNotificationChannelSettings(context: Context) {
        NotificationChannelManager.ensureChannelsCreated(context)
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                putExtra(
                    Settings.EXTRA_CHANNEL_ID,
                    NotificationChannelManager.MONITORING_CHANNEL_ID
                )
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    /**
     * Opens Android's standard Battery Optimization Settings screen so the user can
     * voluntarily exempt NetPulse without requesting restricted Play Policy permissions.
     */
    fun openBatteryOptimizationSettings(context: Context) {
        val primaryIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val started = runCatching {
            context.startActivity(primaryIntent)
            true
        }.getOrDefault(false)

        if (!started) {
            val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
        }
    }
}
