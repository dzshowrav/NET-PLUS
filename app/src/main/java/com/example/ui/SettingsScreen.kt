package com.example.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.settings.DisplayMetricsMode
import com.example.settings.LockscreenVisibility
import com.example.settings.NetPulseSettings
import com.example.settings.NotificationStyleMode
import com.example.settings.SamplingInterval
import com.example.settings.SpeedUnit
import com.example.settings.ThemeMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: NetPulseSettings,
    onNavigateBack: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onNotificationStyleChange: (NotificationStyleMode) -> Unit,
    onDisplayMetricsChange: (DisplayMetricsMode) -> Unit,
    onSpeedUnitChange: (SpeedUnit) -> Unit,
    onDecimalPrecisionChange: (Int) -> Unit,
    onShowNetworkTypeChange: (Boolean) -> Unit,
    onShowConnectionStatusChange: (Boolean) -> Unit,
    onShowStatusBarSpeedIconChange: (Boolean) -> Unit,
    onLockscreenVisibilityChange: (LockscreenVisibility) -> Unit,
    onSamplingIntervalChange: (SamplingInterval) -> Unit,
    onLowPowerModeChange: (Boolean) -> Unit,
    onAutoStartOnBootChange: (Boolean) -> Unit,
    onOpenChannelSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    BackHandler(onBack = onNavigateBack)

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Appearance
                item {
                    SettingsGroupCard(title = stringResource(R.string.settings_section_appearance)) {
                        Text(
                            text = stringResource(R.string.settings_theme_mode),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val modes = ThemeMode.entries
                            modes.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = settings.themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = modes.size
                                    ),
                                    modifier = Modifier.testTag("theme_${mode.name.lowercase()}")
                                ) {
                                    Text(
                                        text = when (mode) {
                                            ThemeMode.SYSTEM -> "System"
                                            ThemeMode.LIGHT -> "Light"
                                            ThemeMode.DARK -> "Dark"
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(6.dp))

                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_dynamic_color),
                            subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                stringResource(R.string.settings_dynamic_color_desc)
                            } else {
                                "Requires Android 12 or higher"
                            },
                            checked = settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                            enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                            testTag = "switch_dynamic_color",
                            onCheckedChange = onDynamicColorChange
                        )
                    }
                }

                // 2. Notification Display
                item {
                    SettingsGroupCard(title = stringResource(R.string.settings_section_notification)) {
                        Text(
                            text = stringResource(R.string.settings_notification_style),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        NotificationStyleMode.entries.forEach { style ->
                            RadioOptionRow(
                                title = style.label,
                                subtitle = style.description,
                                selected = settings.notificationStyle == style,
                                testTag = "style_${style.name.lowercase()}",
                                onClick = { onNotificationStyleChange(style) }
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        Text(
                            text = stringResource(R.string.settings_display_metrics),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        DisplayMetricsMode.entries.forEach { metricMode ->
                            RadioOptionRow(
                                title = metricMode.label,
                                subtitle = null,
                                selected = settings.displayMetrics == metricMode,
                                testTag = "metrics_${metricMode.name.lowercase()}",
                                onClick = { onDisplayMetricsChange(metricMode) }
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_show_network_type),
                            subtitle = stringResource(R.string.settings_show_network_type_desc),
                            checked = settings.showNetworkType,
                            testTag = "switch_show_network_type",
                            onCheckedChange = onShowNetworkTypeChange
                        )
                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_show_connection_status),
                            subtitle = stringResource(R.string.settings_show_connection_status_desc),
                            checked = settings.showConnectionStatus,
                            testTag = "switch_show_connection_status",
                            onCheckedChange = onShowConnectionStatusChange
                        )
                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_show_status_bar_speed),
                            subtitle = stringResource(R.string.settings_show_status_bar_speed_desc),
                            checked = settings.showStatusBarSpeedIcon,
                            testTag = "switch_status_bar_speed_icon",
                            onCheckedChange = onShowStatusBarSpeedIconChange
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        Text(
                            text = stringResource(R.string.settings_lockscreen_visibility),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LockscreenVisibility.entries.forEach { vis ->
                            RadioOptionRow(
                                title = vis.label,
                                subtitle = null,
                                selected = settings.lockscreenVisibility == vis,
                                testTag = "lockscreen_${vis.name.lowercase()}",
                                onClick = { onLockscreenVisibilityChange(vis) }
                            )
                        }
                    }
                }

                // 3. Speed & Units
                item {
                    SettingsGroupCard(title = stringResource(R.string.settings_section_speed)) {
                        Text(
                            text = stringResource(R.string.settings_speed_unit),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SpeedUnit.entries.forEach { unit ->
                                FilterChip(
                                    selected = settings.speedUnit == unit,
                                    onClick = { onSpeedUnitChange(unit) },
                                    label = { Text(unit.label) },
                                    modifier = Modifier.testTag("unit_${unit.name.lowercase()}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = stringResource(R.string.settings_precision),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val precisions = listOf(0, 1, 2)
                            precisions.forEachIndexed { index, precision ->
                                SegmentedButton(
                                    selected = settings.decimalPrecision == precision,
                                    onClick = { onDecimalPrecisionChange(precision) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = precisions.size
                                    ),
                                    modifier = Modifier.testTag("precision_$precision")
                                ) {
                                    Text(
                                        when (precision) {
                                            0 -> "0 (2)"
                                            1 -> "1 (2.4)"
                                            else -> "2 (2.45)"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Monitoring & Battery
                item {
                    SettingsGroupCard(title = stringResource(R.string.settings_section_engine)) {
                        Text(
                            text = stringResource(R.string.settings_sampling_interval),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SamplingInterval.entries.forEach { interval ->
                                FilterChip(
                                    selected = settings.samplingInterval == interval,
                                    onClick = { onSamplingIntervalChange(interval) },
                                    label = { Text(interval.label) },
                                    modifier = Modifier.testTag("interval_${interval.seconds}s")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(6.dp))

                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_low_power_mode),
                            subtitle = stringResource(R.string.settings_low_power_mode_desc),
                            checked = settings.lowPowerMode,
                            testTag = "switch_low_power_mode",
                            onCheckedChange = onLowPowerModeChange
                        )

                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_auto_start_boot),
                            subtitle = stringResource(R.string.settings_auto_start_boot_desc),
                            checked = settings.autoStartOnBoot,
                            testTag = "switch_auto_start_boot",
                            onCheckedChange = onAutoStartOnBootChange
                        )
                    }
                }

                // 5. System & About
                item {
                    SettingsGroupCard(title = stringResource(R.string.settings_section_about)) {
                        SettingsActionRow(
                            icon = Icons.Outlined.Tune,
                            title = stringResource(R.string.notification_channel_title),
                            subtitle = stringResource(R.string.notification_channel_subtitle),
                            testTag = "settings_channel_row",
                            onClick = onOpenChannelSettings
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        SettingsActionRow(
                            icon = Icons.Outlined.BatteryAlert,
                            title = stringResource(R.string.battery_optimization_title),
                            subtitle = "Prevent OEM battery savers from stopping live speed updates",
                            testTag = "settings_battery_row",
                            onClick = onOpenBatterySettings
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_netpulse_logo),
                                contentDescription = stringResource(R.string.cd_netpulse_logo),
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_app_version),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Version ${BuildConfig.VERSION_NAME} · Native Kotlin & TrafficStats · No tracking or cloud backend",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                }
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun RadioOptionRow(
    title: String,
    subtitle: String?,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(14.dp))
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
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
