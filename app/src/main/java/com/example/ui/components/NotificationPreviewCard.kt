package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.monitoring.MonitoringState
import com.example.monitoring.MonitoringStatus
import com.example.settings.DisplayMetricsMode
import com.example.settings.NetPulseSettings
import com.example.settings.NotificationStyleMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTelemetryColors
import com.netpulse.utils.SpeedFormatter

@Composable
fun NotificationPreviewCard(
    monitoringState: MonitoringState,
    settings: NetPulseSettings,
    onPauseOrResume: () -> Unit,
    onStop: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showExpanded by rememberSaveable {
        mutableStateOf(settings.notificationStyle != NotificationStyleMode.COMPACT)
    }

    LaunchedEffect(settings.notificationStyle) {
        when (settings.notificationStyle) {
            NotificationStyleMode.COMPACT -> showExpanded = false
            NotificationStyleMode.EXPANDED -> showExpanded = true
            NotificationStyleMode.BOTH -> Unit
        }
    }

    val telemetryColors = LocalTelemetryColors.current
    val dl = SpeedFormatter.format(
        bytesPerSec = monitoringState.speed.downloadBytesPerSec,
        unit = settings.speedUnit,
        precision = settings.decimalPrecision
    )
    val ul = SpeedFormatter.format(
        bytesPerSec = monitoringState.speed.uploadBytesPerSec,
        unit = settings.speedUnit,
        precision = settings.decimalPrecision
    )
    val combined = SpeedFormatter.format(
        bytesPerSec = monitoringState.speed.combinedBytesPerSec,
        unit = settings.speedUnit,
        precision = settings.decimalPrecision
    )

    val isPaused = monitoringState.status == MonitoringStatus.PAUSED
    val isRunning = monitoringState.status == MonitoringStatus.RUNNING
    val isUnavailable = monitoringState.speed.isMeasurementUnavailable

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.preview_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Live / Idle indicator chip
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isRunning) {
                        telemetryColors.download.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                ) {
                    Text(
                        text = when (monitoringState.status) {
                            MonitoringStatus.RUNNING -> "LIVE"
                            MonitoringStatus.PAUSED -> "PAUSED"
                            MonitoringStatus.STOPPED -> "IDLE"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when (monitoringState.status) {
                            MonitoringStatus.RUNNING -> telemetryColors.download
                            MonitoringStatus.PAUSED -> telemetryColors.paused
                            MonitoringStatus.STOPPED -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                SegmentedButton(
                    selected = !showExpanded,
                    onClick = { showExpanded = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("preview_compact_tab")
                ) {
                    Text(
                        text = stringResource(R.string.preview_compact),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                SegmentedButton(
                    selected = showExpanded,
                    onClick = { showExpanded = true },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("preview_expanded_tab")
                ) {
                    Text(
                        text = stringResource(R.string.preview_expanded),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Simulated Android Notification Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notification_shade_preview"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Android system notification header line
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = " · now",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (settings.showNetworkType) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = telemetryColors.download.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = monitoringState.network.type.displayLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = telemetryColors.download,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    AnimatedContent(
                        targetState = showExpanded,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "notification_preview_mode"
                    ) { expanded ->
                        if (!expanded) {
                            // Compact Notification Preview
                            CompactNotificationBody(
                                isPaused = isPaused,
                                isUnavailable = isUnavailable,
                                dlText = dl.fullText,
                                ulText = ul.fullText,
                                combinedText = combined.fullText,
                                connectionLabel = monitoringState.network.status.displayLabel,
                                settings = settings
                            )
                        } else {
                            // Expanded Notification Preview
                            ExpandedNotificationBody(
                                isPaused = isPaused,
                                isUnavailable = isUnavailable,
                                isServiceActive = monitoringState.isServiceActive,
                                dlValue = dl.value,
                                dlUnit = dl.unit,
                                ulValue = ul.value,
                                ulUnit = ul.unit,
                                combinedText = combined.fullText,
                                statusText = when (monitoringState.status) {
                                    MonitoringStatus.RUNNING -> stringResource(R.string.status_monitoring)
                                    MonitoringStatus.PAUSED -> stringResource(R.string.status_paused)
                                    MonitoringStatus.STOPPED -> stringResource(R.string.status_stopped)
                                },
                                connectionLabel = monitoringState.network.status.displayLabel,
                                settings = settings,
                                onPauseOrResume = onPauseOrResume,
                                onStop = onStop,
                                onOpenSettings = onOpenSettings
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactNotificationBody(
    isPaused: Boolean,
    isUnavailable: Boolean,
    dlText: String,
    ulText: String,
    combinedText: String,
    connectionLabel: String,
    settings: NetPulseSettings
) {
    val primaryLine = when {
        isPaused -> stringResource(R.string.status_paused)
        isUnavailable -> stringResource(R.string.status_unavailable)
        else -> when (settings.displayMetrics) {
            DisplayMetricsMode.DOWNLOAD_ONLY -> "↓ $dlText"
            DisplayMetricsMode.UPLOAD_ONLY -> "↑ $ulText"
            DisplayMetricsMode.DOWNLOAD_UPLOAD,
            DisplayMetricsMode.DOWNLOAD_UPLOAD_COMBINED -> "↓ $dlText   ↑ $ulText"
        }
    }

    val secondaryParts = buildList {
        if (isPaused) {
            add("Tap Resume to continue")
        } else if (settings.displayMetrics == DisplayMetricsMode.DOWNLOAD_UPLOAD_COMBINED) {
            add("Total: $combinedText")
        }
        if (settings.showConnectionStatus) {
            add(connectionLabel)
        }
    }

    Column {
        Text(
            text = primaryLine,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (secondaryParts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = secondaryParts.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExpandedNotificationBody(
    isPaused: Boolean,
    isUnavailable: Boolean,
    isServiceActive: Boolean,
    dlValue: String,
    dlUnit: String,
    ulValue: String,
    ulUnit: String,
    combinedText: String,
    statusText: String,
    connectionLabel: String,
    settings: NetPulseSettings,
    onPauseOrResume: () -> Unit,
    onStop: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val telemetryColors = LocalTelemetryColors.current
    val showDownload = settings.displayMetrics != DisplayMetricsMode.UPLOAD_ONLY
    val showUpload = settings.displayMetrics != DisplayMetricsMode.DOWNLOAD_ONLY
    val showCombined = settings.displayMetrics == DisplayMetricsMode.DOWNLOAD_UPLOAD_COMBINED

    Column {
        Text(
            text = if (settings.showConnectionStatus) "$statusText · $connectionLabel" else statusText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showDownload) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = null,
                                tint = telemetryColors.download,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "DOWNLOAD",
                                style = MaterialTheme.typography.labelSmall,
                                color = telemetryColors.download
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (isPaused || isUnavailable) "--" else dlValue,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = dlUnit,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                }
            }

            if (showUpload) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = null,
                                tint = telemetryColors.upload,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "UPLOAD",
                                style = MaterialTheme.typography.labelSmall,
                                color = telemetryColors.upload
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (isPaused || isUnavailable) "--" else ulValue,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = ulUnit,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        if (showCombined) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Combined Throughput",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isPaused || isUnavailable) "--" else combinedText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(6.dp))

        // Notification action strip (matches real NotificationCompat actions)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NotificationActionLabel(
                text = if (isPaused) {
                    stringResource(R.string.action_resume)
                } else {
                    stringResource(R.string.action_pause)
                },
                enabled = isServiceActive,
                onClick = onPauseOrResume
            )
            NotificationActionLabel(
                text = stringResource(R.string.action_stop),
                enabled = isServiceActive,
                onClick = onStop
            )
            NotificationActionLabel(
                text = stringResource(R.string.action_settings),
                enabled = true,
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun NotificationActionLabel(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            }
        )
    }
}
