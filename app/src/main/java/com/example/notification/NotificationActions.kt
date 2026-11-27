package com.example.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.MainActivity

object NotificationActions {

    const val ACTION_START = "com.example.netpulse.ACTION_START"
    const val ACTION_PAUSE = "com.example.netpulse.ACTION_PAUSE"
    const val ACTION_RESUME = "com.example.netpulse.ACTION_RESUME"
    const val ACTION_STOP = "com.example.netpulse.ACTION_STOP"
    const val EXTRA_OPEN_SETTINGS = "com.example.netpulse.EXTRA_OPEN_SETTINGS"

    private const val REQ_OPEN_APP = 100
    private const val REQ_OPEN_SETTINGS = 101
    private const val REQ_PAUSE = 102
    private const val REQ_RESUME = 103
    private const val REQ_STOP = 104
    private const val REQ_START_FROM_BOOT_NOTICE = 105

    private val immutableFlags: Int
        get() = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_SETTINGS, false)
        }
        return PendingIntent.getActivity(context, REQ_OPEN_APP, intent, immutableFlags)
    }

    fun openSettingsPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_SETTINGS, true)
        }
        return PendingIntent.getActivity(context, REQ_OPEN_SETTINGS, intent, immutableFlags)
    }

    fun pausePendingIntent(context: Context): PendingIntent =
        receiverPendingIntent(context, ACTION_PAUSE, REQ_PAUSE)

    fun resumePendingIntent(context: Context): PendingIntent =
        receiverPendingIntent(context, ACTION_RESUME, REQ_RESUME)

    fun stopPendingIntent(context: Context): PendingIntent =
        receiverPendingIntent(context, ACTION_STOP, REQ_STOP)

    fun startFromBootNoticePendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            action = ACTION_START
        }
        return PendingIntent.getActivity(
            context,
            REQ_START_FROM_BOOT_NOTICE,
            intent,
            immutableFlags
        )
    }

    private fun receiverPendingIntent(
        context: Context,
        action: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(context, requestCode, intent, immutableFlags)
    }
}
