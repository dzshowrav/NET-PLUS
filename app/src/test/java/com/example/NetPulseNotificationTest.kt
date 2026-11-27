package com.example

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.monitoring.MonitoringState
import com.example.monitoring.MonitoringStatus
import com.example.monitoring.SpeedReading
import com.example.network.ConnectionStatus
import com.example.network.NetworkInfo
import com.example.network.NetworkType
import com.example.notification.NotificationChannelManager
import com.example.notification.NotificationRenderer
import com.example.settings.DisplayMetricsMode
import com.example.settings.NetPulseSettings
import com.example.settings.NotificationStyleMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NetPulseNotificationTest {

    @Test
    fun `notification channel is created with low importance and silent defaults`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NotificationChannelManager.ensureChannelsCreated(context)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = manager.getNotificationChannel(NotificationChannelManager.MONITORING_CHANNEL_ID)

        assertNotNull(channel)
        assertEquals(NotificationManager.IMPORTANCE_LOW, channel.importance)
        assertEquals("NetPulse Monitoring", channel.name.toString())
    }

    @Test
    fun `notification renderer produces ongoing notification with actions and consistent values`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val renderer = NotificationRenderer(context)

        val state = MonitoringState(
            status = MonitoringStatus.RUNNING,
            speed = SpeedReading(
                downloadBytesPerSec = 2.45 * 1024 * 1024,
                uploadBytesPerSec = 512.0 * 1024,
                combinedBytesPerSec = (2.45 * 1024 * 1024) + (512.0 * 1024)
            ),
            network = NetworkInfo(NetworkType.WIFI, ConnectionStatus.CONNECTED)
        )
        val settings = NetPulseSettings(
            notificationStyle = NotificationStyleMode.BOTH,
            displayMetrics = DisplayMetricsMode.DOWNLOAD_UPLOAD_COMBINED,
            showNetworkType = true,
            showConnectionStatus = true
        )

        val result = renderer.render(state, settings)
        val notification = result.notification

        assertTrue((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0)
        assertEquals(3, notification.actions.size)
        assertEquals("Pause", notification.actions[0].title.toString())
        assertEquals("Stop", notification.actions[1].title.toString())
        assertEquals("Settings", notification.actions[2].title.toString())
        assertTrue(result.contentSignature.contains("2.45 MB/s"))
        assertTrue(result.contentSignature.contains("512.00 KB/s"))
        assertTrue(result.contentSignature.contains("Wi-Fi"))
    }

    @Test
    fun `paused notification switches first action to Resume`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val renderer = NotificationRenderer(context)

        val state = MonitoringState(
            status = MonitoringStatus.PAUSED,
            speed = SpeedReading(),
            network = NetworkInfo(NetworkType.MOBILE, ConnectionStatus.CONNECTED)
        )

        val result = renderer.render(state, NetPulseSettings())
        assertEquals("Resume", result.notification.actions[0].title.toString())
    }
}
