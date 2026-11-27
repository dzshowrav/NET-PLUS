package com.example.notification

import android.app.Notification
import android.content.Context
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.monitoring.MonitoringState
import com.example.monitoring.MonitoringStatus
import com.example.settings.DisplayMetricsMode
import com.example.settings.LockscreenVisibility
import com.example.settings.NetPulseSettings
import com.example.settings.NotificationStyleMode
import com.netpulse.utils.SpeedFormatter

data class NotificationRenderResult(
    val notification: Notification,
    val contentSignature: String
)

class NotificationRenderer(
    private val context: Context,
    private val iconGenerator: StatusBarSpeedIconGenerator = StatusBarSpeedIconGenerator()
) {

    fun render(
        state: MonitoringState,
        settings: NetPulseSettings
    ): NotificationRenderResult {
        val dlFormatted = SpeedFormatter.format(
            bytesPerSec = state.speed.downloadBytesPerSec,
            unit = settings.speedUnit,
            precision = settings.decimalPrecision
        )
        val ulFormatted = SpeedFormatter.format(
            bytesPerSec = state.speed.uploadBytesPerSec,
            unit = settings.speedUnit,
            precision = settings.decimalPrecision
        )
        val combinedFormatted = SpeedFormatter.format(
            bytesPerSec = state.speed.combinedBytesPerSec,
            unit = settings.speedUnit,
            precision = settings.decimalPrecision
        )

        val isPaused = state.status == MonitoringStatus.PAUSED
        val statusWord = when {
            isPaused -> context.getString(R.string.status_paused)
            state.speed.isMeasurementUnavailable -> context.getString(R.string.status_unavailable)
            else -> context.getString(R.string.status_monitoring)
        }

        val networkLabel = state.network.type.displayLabel
        val connectionLabel = state.network.status.displayLabel

        val primaryLine = buildCompactPrimaryLine(
            isPaused = isPaused,
            isUnavailable = state.speed.isMeasurementUnavailable,
            mode = settings.displayMetrics,
            dl = dlFormatted.fullText,
            ul = ulFormatted.fullText
        )

        val secondaryLine = buildCompactSecondaryLine(
            isPaused = isPaused,
            mode = settings.displayMetrics,
            combined = combinedFormatted.fullText,
            connectionLabel = connectionLabel,
            showStatus = settings.showConnectionStatus
        )

        val visibilityInt = when (settings.lockscreenVisibility) {
            LockscreenVisibility.PUBLIC -> NotificationCompat.VISIBILITY_PUBLIC
            LockscreenVisibility.PRIVATE -> NotificationCompat.VISIBILITY_PRIVATE
        }

        val builder = NotificationCompat.Builder(
            context,
            NotificationChannelManager.MONITORING_CHANNEL_ID
        )
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(visibilityInt)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(NotificationActions.openAppPendingIntent(context))
            .setContentTitle(primaryLine)
            .setContentText(secondaryLine)

        if (settings.showNetworkType) {
            builder.setSubText(networkLabel)
        }

        // Dynamic live speed icon in status bar when running & enabled; vector fallback otherwise
        if (settings.showStatusBarSpeedIcon && !isPaused && !state.speed.isMeasurementUnavailable) {
            val statusSpeedBytes = when (settings.displayMetrics) {
                DisplayMetricsMode.DOWNLOAD_ONLY -> state.speed.downloadBytesPerSec
                DisplayMetricsMode.UPLOAD_ONLY -> state.speed.uploadBytesPerSec
                DisplayMetricsMode.DOWNLOAD_UPLOAD,
                DisplayMetricsMode.DOWNLOAD_UPLOAD_COMBINED -> state.speed.combinedBytesPerSec
            }
            val compactStatusSpeed = SpeedFormatter.formatForStatusBar(
                bytesPerSec = statusSpeedBytes,
                unit = settings.speedUnit
            )
            builder.setSmallIcon(iconGenerator.createSpeedIcon(compactStatusSpeed))
        } else {
            builder.setSmallIcon(R.drawable.ic_stat_netpulse)
        }

        // Apply Compact / Expanded / Both custom decorated templates
        val compactViews = buildCompactRemoteViews(
            primaryLine = primaryLine,
            secondaryLine = secondaryLine,
            networkLabel = networkLabel,
            showNetworkType = settings.showNetworkType
        )
        val expandedViews = buildExpandedRemoteViews(
            statusWord = statusWord,
            connectionLabel = connectionLabel,
            networkLabel = networkLabel,
            dlValue = dlFormatted.value,
            dlUnit = dlFormatted.unit,
            ulValue = ulFormatted.value,
            ulUnit = ulFormatted.unit,
            combinedText = combinedFormatted.fullText,
            settings = settings,
            isPaused = isPaused,
            isUnavailable = state.speed.isMeasurementUnavailable
        )

        builder.setStyle(NotificationCompat.DecoratedCustomViewStyle())
        when (settings.notificationStyle) {
            NotificationStyleMode.COMPACT -> {
                builder.setCustomContentView(compactViews)
            }
            NotificationStyleMode.EXPANDED -> {
                builder.setCustomContentView(compactViews)
                builder.setCustomBigContentView(expandedViews)
            }
            NotificationStyleMode.BOTH -> {
                builder.setCustomContentView(compactViews)
                builder.setCustomBigContentView(expandedViews)
            }
        }

        // Explicit action buttons (Pause/Resume, Stop, Settings)
        if (isPaused) {
            builder.addAction(
                0,
                context.getString(R.string.action_resume),
                NotificationActions.resumePendingIntent(context)
            )
        } else {
            builder.addAction(
                0,
                context.getString(R.string.action_pause),
                NotificationActions.pausePendingIntent(context)
            )
        }
        builder.addAction(
            0,
            context.getString(R.string.action_stop),
            NotificationActions.stopPendingIntent(context)
        )
        builder.addAction(
            0,
            context.getString(R.string.action_settings),
            NotificationActions.openSettingsPendingIntent(context)
        )

        val signature = buildString {
            append(state.status.name).append('|')
            append(primaryLine).append('|')
            append(secondaryLine).append('|')
            append(dlFormatted.fullText).append('|')
            append(ulFormatted.fullText).append('|')
            append(combinedFormatted.fullText).append('|')
            append(networkLabel).append('|')
            append(connectionLabel).append('|')
            append(settings.notificationStyle.name).append('|')
            append(settings.displayMetrics.name).append('|')
            append(settings.showNetworkType).append('|')
            append(settings.showConnectionStatus).append('|')
            append(settings.showStatusBarSpeedIcon).append('|')
            append(settings.lockscreenVisibility.name)
        }

        return NotificationRenderResult(
            notification = builder.build(),
            contentSignature = signature
        )
    }

    private fun buildCompactPrimaryLine(
        isPaused: Boolean,
        isUnavailable: Boolean,
        mode: DisplayMetricsMode,
        dl: String,
        ul: String
    ): String {
        if (isPaused) return context.getString(R.string.status_paused)
        if (isUnavailable) return context.getString(R.string.status_unavailable)
        return when (mode) {
            DisplayMetricsMode.DOWNLOAD_ONLY -> "↓ $dl"
            DisplayMetricsMode.UPLOAD_ONLY -> "↑ $ul"
            DisplayMetricsMode.DOWNLOAD_UPLOAD,
            DisplayMetricsMode.DOWNLOAD_UPLOAD_COMBINED -> "↓ $dl  ↑ $ul"
        }
    }

    private fun buildCompactSecondaryLine(
        isPaused: Boolean,
        mode: DisplayMetricsMode,
        combined: String,
        connectionLabel: String,
        showStatus: Boolean
    ): String {
        val parts = mutableListOf<String>()
        if (isPaused) {
            parts.add("Tap Resume to continue live updates")
        } else if (mode == DisplayMetricsMode.DOWNLOAD_UPLOAD_COMBINED) {
            parts.add("Total: $combined")
        }
        if (showStatus) {
            parts.add(connectionLabel)
        }
        return if (parts.isEmpty()) {
            context.getString(R.string.app_name)
        } else {
            parts.joinToString(" · ")
        }
    }

    private fun buildCompactRemoteViews(
        primaryLine: String,
        secondaryLine: String,
        networkLabel: String,
        showNetworkType: Boolean
    ): RemoteViews {
        return RemoteViews(context.packageName, R.layout.notification_netpulse_compact).apply {
            setTextViewText(R.id.tv_compact_primary, primaryLine)
            setTextViewText(R.id.tv_compact_secondary, secondaryLine)
            if (showNetworkType) {
                setViewVisibility(R.id.tv_compact_network, View.VISIBLE)
                setTextViewText(R.id.tv_compact_network, networkLabel)
            } else {
                setViewVisibility(R.id.tv_compact_network, View.GONE)
            }
        }
    }

    private fun buildExpandedRemoteViews(
        statusWord: String,
        connectionLabel: String,
        networkLabel: String,
        dlValue: String,
        dlUnit: String,
        ulValue: String,
        ulUnit: String,
        combinedText: String,
        settings: NetPulseSettings,
        isPaused: Boolean,
        isUnavailable: Boolean
    ): RemoteViews {
        val statusHeader = if (settings.showConnectionStatus) {
            "$statusWord · $connectionLabel"
        } else {
            statusWord
        }

        val showDownload = settings.displayMetrics != DisplayMetricsMode.UPLOAD_ONLY
        val showUpload = settings.displayMetrics != DisplayMetricsMode.DOWNLOAD_ONLY
        val showCombined = settings.displayMetrics == DisplayMetricsMode.DOWNLOAD_UPLOAD_COMBINED

        return RemoteViews(context.packageName, R.layout.notification_netpulse_expanded).apply {
            setTextViewText(R.id.tv_expanded_status_label, statusHeader)

            if (settings.showNetworkType) {
                setViewVisibility(R.id.tv_expanded_network_badge, View.VISIBLE)
                setTextViewText(R.id.tv_expanded_network_badge, networkLabel)
            } else {
                setViewVisibility(R.id.tv_expanded_network_badge, View.GONE)
            }

            setViewVisibility(R.id.tile_download, if (showDownload) View.VISIBLE else View.GONE)
            setViewVisibility(R.id.tile_upload, if (showUpload) View.VISIBLE else View.GONE)
            setViewVisibility(R.id.row_combined, if (showCombined) View.VISIBLE else View.GONE)

            val displayDlVal = if (isPaused || isUnavailable) "--" else dlValue
            val displayUlVal = if (isPaused || isUnavailable) "--" else ulValue
            val displayCombined = if (isPaused || isUnavailable) "--" else combinedText

            setTextViewText(R.id.tv_expanded_download_value, displayDlVal)
            setTextViewText(R.id.tv_expanded_download_unit, dlUnit)
            setTextViewText(R.id.tv_expanded_upload_value, displayUlVal)
            setTextViewText(R.id.tv_expanded_upload_unit, ulUnit)
            setTextViewText(R.id.tv_expanded_combined, displayCombined)
        }
    }
}
