package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SignalWifiOff
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.monitoring.MonitoringState
import com.example.monitoring.MonitoringStatus
import com.example.network.NetworkType
import com.example.permissions.SystemPermissionStatus
import com.example.settings.NetPulseSettings
import com.example.ui.components.NotificationPreviewCard
import com.example.ui.theme.LocalTelemetryColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    monitoringState: MonitoringState,
    settings: NetPulseSettings,
    permissionStatus: SystemPermissionStatus,
    bannerMessage: String?,
    onStartMonitoring: () -> Unit,
    onStopMonitoring: () -> Unit,
    onPauseMonitoring: () -> Unit,
    onResumeMonitoring: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenChannelSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissBanner: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = stringResource(R.string.cd_netpulse_logo),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.app_tagline),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_open_settings),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWideLayout = maxWidth >= 700.dp

            if (isWideLayout) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        item {
                            MonitoringControlCard(
                                monitoringState = monitoringState,
                                settings = settings,
                                permissionStatus = permissionStatus,
                                bannerMessage = bannerMessage,
                                onStartMonitoring = onStartMonitoring,
                                onStopMonitoring = onStopMonitoring,
                                onPauseMonitoring = onPauseMonitoring,
                                onResumeMonitoring = onResumeMonitoring,
                                onRequestNotificationPermission = onRequestNotificationPermission,
                                onOpenNotificationSettings = onOpenNotificationSettings,
                                onDismissBanner = onDismissBanner
                            )
                        }
                        item {
                            SystemReadinessCard(
                                permissionStatus = permissionStatus,
                                onRequestNotificationPermission = onRequestNotificationPermission,
                                onOpenNotificationSettings = onOpenNotificationSettings,
                                onOpenChannelSettings = onOpenChannelSettings,
                                onOpenBatterySettings = onOpenBatterySettings
                            )
                        }
                        item { AccuracyAndAppInfoFooter() }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        item {
                            NotificationPreviewCard(
                                monitoringState = monitoringState,
                                settings = settings,
                                onPauseOrResume = {
                                    if (monitoringState.isPaused) onResumeMonitoring()
                                    else onPauseMonitoring()
                                },
                                onStop = onStopMonitoring,
                                onOpenSettings = onOpenSettings
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        MonitoringControlCard(
                            monitoringState = monitoringState,
                            settings = settings,
                            permissionStatus = permissionStatus,
                            bannerMessage = bannerMessage,
                            onStartMonitoring = onStartMonitoring,
                            onStopMonitoring = onStopMonitoring,
                            onPauseMonitoring = onPauseMonitoring,
                            onResumeMonitoring = onResumeMonitoring,
                            onRequestNotificationPermission = onRequestNotificationPermission,
                            onOpenNotificationSettings = onOpenNotificationSettings,
                            onDismissBanner = onDismissBanner
                        )
                    }
                    item {
                        NotificationPreviewCard(
                            monitoringState = monitoringState,
                            settings = settings,
                            onPauseOrResume = {
                                if (monitoringState.isPaused) onResumeMonitoring()
                                else onPauseMonitoring()
                            },
                            onStop = onStopMonitoring,
                            onOpenSettings = onOpenSettings
                        )
                    }
                    item {
                        SystemReadinessCard(
                            permissionStatus = permissionStatus,
                            onRequestNotificationPermission = onRequestNotificationPermission,
                            onOpenNotificationSettings = onOpenNotificationSettings,
                            onOpenChannelSettings = onOpenChannelSettings,
                            onOpenBatterySettings = onOpenBatterySettings
                        )
                    }
                    item { AccuracyAndAppInfoFooter() }
                }
            }
        }
    }
}

@Composable
private fun MonitoringControlCard(
    monitoringState: MonitoringState,
    settings: NetPulseSettings,
    permissionStatus: SystemPermissionStatus,
    bannerMessage: String?,
    onStartMonitoring: () -> Unit,
    onStopMonitoring: () -> Unit,
    onPauseMonitoring: () -> Unit,
    onResumeMonitoring: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onDismissBanner: () -> Unit
) {
    val telemetryColors = LocalTelemetryColors.current
    val statusColor = when (monitoringState.status) {
        MonitoringStatus.RUNNING -> telemetryColors.download
        MonitoringStatus.PAUSED -> telemetryColors.paused
        MonitoringStatus.STOPPED -> MaterialTheme.colorScheme.outline
    }

    val pulseTransition = rememberInfiniteTransition(label = "status_beacon")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beacon_alpha"
    )

    val glowColor = statusColor.copy(alpha = if (monitoringState.isRunning) 0.16f else 0.06f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = if (monitoringState.isRunning) {
                statusColor.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor, Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.15f),
                            radius = size.maxDimension * 0.75f
                        ),
                        radius = size.maxDimension * 0.75f,
                        center = Offset(size.width * 0.85f, size.height * 0.15f)
                    )
                }
                .padding(20.dp)
        ) {
            // Top Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = statusColor.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(
                                    statusColor.copy(
                                        alpha = if (monitoringState.isRunning) pulseAlpha + 0.25f else 1f
                                    )
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (monitoringState.status) {
                                MonitoringStatus.RUNNING -> stringResource(R.string.status_monitoring)
                                MonitoringStatus.PAUSED -> stringResource(R.string.status_paused)
                                MonitoringStatus.STOPPED -> stringResource(R.string.status_stopped)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = statusColor,
                            modifier = Modifier.testTag("monitoring_status_text")
                        )
                    }
                }

                // Active Network Badge
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = networkIcon(monitoringState.network.type),
                            contentDescription = null,
                            tint = if (monitoringState.network.isConnected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${monitoringState.network.type.displayLabel} · ${monitoringState.network.status.displayLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = when (monitoringState.status) {
                    MonitoringStatus.RUNNING -> "Live speed is active in your notification panel"
                    MonitoringStatus.PAUSED -> "Sampling is paused — notification remains pinned"
                    MonitoringStatus.STOPPED -> "Start the foreground monitor to view live speed in your notification panel"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buildString {
                    append("Refresh: ${settings.effectiveIntervalMillis / 1000L}s")
                    if (settings.lowPowerMode) append(" (Low Power)")
                    append(" · Unit: ${settings.speedUnit.shortLabel}")
                    append(" · Style: ${settings.notificationStyle.name.lowercase().replaceFirstChar { it.uppercase() }}")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Notification permission warning if denied
            AnimatedVisibility(visible = !permissionStatus.canDisplayNotifications) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.permission_notifications_denied),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(
                            onClick = {
                                if (permissionStatus.requiresRuntimeNotificationPermission &&
                                    !permissionStatus.hasNotificationPermission
                                ) {
                                    onRequestNotificationPermission()
                                } else {
                                    onOpenNotificationSettings()
                                }
                            },
                            modifier = Modifier.testTag("banner_allow_notifications_button")
                        ) {
                            Text(
                                text = stringResource(R.string.permission_grant_action),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = bannerMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bannerMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissBanner) {
                            Text("OK")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Controls: Start/Stop + Pause/Resume
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isServiceActive = monitoringState.isServiceActive

                Button(
                    onClick = {
                        if (isServiceActive) {
                            onStopMonitoring()
                        } else {
                            if (!permissionStatus.canDisplayNotifications &&
                                permissionStatus.requiresRuntimeNotificationPermission
                            ) {
                                onRequestNotificationPermission()
                            } else {
                                onStartMonitoring()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("toggle_monitoring_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = if (isServiceActive) {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                ) {
                    Icon(
                        imageVector = if (isServiceActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isServiceActive) {
                            stringResource(R.string.action_stop_monitoring)
                        } else {
                            stringResource(R.string.action_start_monitoring)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (isServiceActive) {
                    FilledTonalButton(
                        onClick = {
                            if (monitoringState.isPaused) onResumeMonitoring()
                            else onPauseMonitoring()
                        },
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("pause_resume_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = if (monitoringState.isPaused) {
                                Icons.Rounded.PlayArrow
                            } else {
                                Icons.Rounded.Pause
                            },
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (monitoringState.isPaused) {
                                stringResource(R.string.action_resume)
                            } else {
                                stringResource(R.string.action_pause)
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemReadinessCard(
    permissionStatus: SystemPermissionStatus,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenChannelSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val telemetryColors = LocalTelemetryColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = stringResource(R.string.system_readiness_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 1. Notification Permission Row
            ReadinessRow(
                icon = if (permissionStatus.canDisplayNotifications) {
                    Icons.Outlined.Notifications
                } else {
                    Icons.Outlined.NotificationsOff
                },
                iconTint = if (permissionStatus.canDisplayNotifications) {
                    telemetryColors.download
                } else {
                    MaterialTheme.colorScheme.error
                },
                title = stringResource(R.string.permission_notifications_title),
                subtitle = if (permissionStatus.canDisplayNotifications) {
                    stringResource(R.string.permission_notifications_granted)
                } else {
                    stringResource(R.string.permission_notifications_denied)
                },
                actionLabel = if (permissionStatus.canDisplayNotifications) {
                    null
                } else if (permissionStatus.requiresRuntimeNotificationPermission &&
                    !permissionStatus.hasNotificationPermission
                ) {
                    stringResource(R.string.permission_grant_action)
                } else {
                    stringResource(R.string.permission_open_settings_action)
                },
                isHealthy = permissionStatus.canDisplayNotifications,
                actionTestTag = "request_notification_permission_button",
                onAction = {
                    if (permissionStatus.requiresRuntimeNotificationPermission &&
                        !permissionStatus.hasNotificationPermission
                    ) {
                        onRequestNotificationPermission()
                    } else {
                        onOpenNotificationSettings()
                    }
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            // 2. Battery Optimization Guidance Row
            ReadinessRow(
                icon = if (permissionStatus.isIgnoringBatteryOptimizations) {
                    Icons.Outlined.BatteryChargingFull
                } else {
                    Icons.Outlined.BatteryAlert
                },
                iconTint = if (permissionStatus.isIgnoringBatteryOptimizations) {
                    telemetryColors.download
                } else {
                    telemetryColors.paused
                },
                title = stringResource(R.string.battery_optimization_title),
                subtitle = if (permissionStatus.isIgnoringBatteryOptimizations) {
                    stringResource(R.string.battery_optimization_unrestricted)
                } else {
                    stringResource(R.string.battery_optimization_restricted)
                },
                actionLabel = stringResource(R.string.battery_guidance_action),
                isHealthy = permissionStatus.isIgnoringBatteryOptimizations,
                actionTestTag = "battery_optimization_button",
                onAction = onOpenBatterySettings
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            // 3. Notification Channel Configuration Row
            ReadinessRow(
                icon = Icons.Outlined.Tune,
                iconTint = MaterialTheme.colorScheme.primary,
                title = stringResource(R.string.notification_channel_title),
                subtitle = stringResource(R.string.notification_channel_subtitle),
                actionLabel = stringResource(R.string.notification_channel_action),
                isHealthy = false,
                showHealthyCheck = false,
                actionTestTag = "channel_settings_button",
                onAction = onOpenChannelSettings
            )
        }
    }
}

@Composable
private fun ReadinessRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    actionLabel: String?,
    isHealthy: Boolean,
    showHealthyCheck: Boolean = true,
    actionTestTag: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = iconTint.copy(alpha = 0.12f),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (actionLabel != null) {
            TextButton(
                onClick = onAction,
                modifier = Modifier.testTag(actionTestTag)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        } else if (isHealthy && showHealthyCheck) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Allowed",
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun AccuracyAndAppInfoFooter() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(16.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.accuracy_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "NetPulse v${BuildConfig.VERSION_NAME} · Notification Edition · On-device only",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
    }
}

private fun networkIcon(type: NetworkType): ImageVector = when (type) {
    NetworkType.WIFI -> Icons.Rounded.Wifi
    NetworkType.MOBILE -> Icons.Rounded.CellTower
    NetworkType.ETHERNET -> Icons.Rounded.Lan
    NetworkType.VPN -> Icons.Rounded.VpnLock
    NetworkType.OTHER -> Icons.Rounded.Wifi
    NetworkType.NONE -> Icons.Rounded.SignalWifiOff
}
