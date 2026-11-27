package com.example.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.netPulseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "netpulse_preferences"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val NOTIFICATION_STYLE = stringPreferencesKey("notification_style")
        val DISPLAY_METRICS = stringPreferencesKey("display_metrics")
        val SPEED_UNIT = stringPreferencesKey("speed_unit")
        val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
        val SHOW_NETWORK_TYPE = booleanPreferencesKey("show_network_type")
        val SHOW_CONNECTION_STATUS = booleanPreferencesKey("show_connection_status")
        val SHOW_STATUS_BAR_SPEED_ICON = booleanPreferencesKey("show_status_bar_speed_icon")
        val LOCKSCREEN_VISIBILITY = stringPreferencesKey("lockscreen_visibility")
        val SAMPLING_INTERVAL_SEC = intPreferencesKey("sampling_interval_sec")
        val LOW_POWER_MODE = booleanPreferencesKey("low_power_mode")
        val AUTO_START_ON_BOOT = booleanPreferencesKey("auto_start_on_boot")
        val WAS_EXPLICITLY_STOPPED = booleanPreferencesKey("was_explicitly_stopped")
    }

    val settingsFlow: Flow<NetPulseSettings> = context.netPulseDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs -> prefs.toSettings() }

    suspend fun getCurrentSettings(): NetPulseSettings = settingsFlow.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.netPulseDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.netPulseDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setNotificationStyle(style: NotificationStyleMode) {
        context.netPulseDataStore.edit { it[Keys.NOTIFICATION_STYLE] = style.name }
    }

    suspend fun setDisplayMetrics(mode: DisplayMetricsMode) {
        context.netPulseDataStore.edit { it[Keys.DISPLAY_METRICS] = mode.name }
    }

    suspend fun setSpeedUnit(unit: SpeedUnit) {
        context.netPulseDataStore.edit { it[Keys.SPEED_UNIT] = unit.name }
    }

    suspend fun setDecimalPrecision(precision: Int) {
        val clamped = precision.coerceIn(0, 2)
        context.netPulseDataStore.edit { it[Keys.DECIMAL_PRECISION] = clamped }
    }

    suspend fun setShowNetworkType(show: Boolean) {
        context.netPulseDataStore.edit { it[Keys.SHOW_NETWORK_TYPE] = show }
    }

    suspend fun setShowConnectionStatus(show: Boolean) {
        context.netPulseDataStore.edit { it[Keys.SHOW_CONNECTION_STATUS] = show }
    }

    suspend fun setShowStatusBarSpeedIcon(show: Boolean) {
        context.netPulseDataStore.edit { it[Keys.SHOW_STATUS_BAR_SPEED_ICON] = show }
    }

    suspend fun setLockscreenVisibility(visibility: LockscreenVisibility) {
        context.netPulseDataStore.edit { it[Keys.LOCKSCREEN_VISIBILITY] = visibility.name }
    }

    suspend fun setSamplingInterval(interval: SamplingInterval) {
        context.netPulseDataStore.edit { it[Keys.SAMPLING_INTERVAL_SEC] = interval.seconds }
    }

    suspend fun setLowPowerMode(enabled: Boolean) {
        context.netPulseDataStore.edit { it[Keys.LOW_POWER_MODE] = enabled }
    }

    suspend fun setAutoStartOnBoot(enabled: Boolean) {
        context.netPulseDataStore.edit { it[Keys.AUTO_START_ON_BOOT] = enabled }
    }

    suspend fun setWasExplicitlyStopped(stopped: Boolean) {
        context.netPulseDataStore.edit { it[Keys.WAS_EXPLICITLY_STOPPED] = stopped }
    }

    private fun Preferences.toSettings(): NetPulseSettings {
        val themeMode = enumValueOrDefault(this[Keys.THEME_MODE], ThemeMode.SYSTEM)
        val notificationStyle = enumValueOrDefault(
            this[Keys.NOTIFICATION_STYLE],
            NotificationStyleMode.BOTH
        )
        val displayMetrics = enumValueOrDefault(
            this[Keys.DISPLAY_METRICS],
            DisplayMetricsMode.DOWNLOAD_UPLOAD_COMBINED
        )
        val speedUnit = enumValueOrDefault(this[Keys.SPEED_UNIT], SpeedUnit.AUTO_BYTES)
        val lockscreenVisibility = enumValueOrDefault(
            this[Keys.LOCKSCREEN_VISIBILITY],
            LockscreenVisibility.PUBLIC
        )
        val samplingInterval = SamplingInterval.fromSeconds(
            this[Keys.SAMPLING_INTERVAL_SEC] ?: SamplingInterval.ONE_SEC.seconds
        )

        return NetPulseSettings(
            themeMode = themeMode,
            dynamicColor = this[Keys.DYNAMIC_COLOR] ?: true,
            notificationStyle = notificationStyle,
            displayMetrics = displayMetrics,
            speedUnit = speedUnit,
            decimalPrecision = (this[Keys.DECIMAL_PRECISION] ?: 2).coerceIn(0, 2),
            showNetworkType = this[Keys.SHOW_NETWORK_TYPE] ?: true,
            showConnectionStatus = this[Keys.SHOW_CONNECTION_STATUS] ?: true,
            showStatusBarSpeedIcon = this[Keys.SHOW_STATUS_BAR_SPEED_ICON] ?: true,
            lockscreenVisibility = lockscreenVisibility,
            samplingInterval = samplingInterval,
            lowPowerMode = this[Keys.LOW_POWER_MODE] ?: false,
            autoStartOnBoot = this[Keys.AUTO_START_ON_BOOT] ?: false,
            wasExplicitlyStopped = this[Keys.WAS_EXPLICITLY_STOPPED] ?: false
        )
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(name: String?, default: T): T {
        if (name == null) return default
        return runCatching { enumValueOf<T>(name) }.getOrDefault(default)
    }
}
