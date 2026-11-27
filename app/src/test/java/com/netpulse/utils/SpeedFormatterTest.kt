package com.netpulse.utils

import com.example.settings.SpeedUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class SpeedFormatterTest {

    @Test
    fun `auto bytes formats B_s, KB_s, MB_s, and GB_s cleanly`() {
        assertEquals("0 B/s", SpeedFormatter.formatText(0.0))
        assertEquals("768 B/s", SpeedFormatter.formatText(768.0))
        assertEquals("1.00 KB/s", SpeedFormatter.formatText(1024.0))
        assertEquals("512.00 KB/s", SpeedFormatter.formatText(512.0 * 1024.0))
        assertEquals("2.45 MB/s", SpeedFormatter.formatText(2.45 * 1024.0 * 1024.0))
        assertEquals("1.50 GB/s", SpeedFormatter.formatText(1.5 * 1024.0 * 1024.0 * 1024.0))
    }

    @Test
    fun `fixed units and Mbps convert accurately with configurable precision`() {
        // 1,250,000 B/s == 10 Mbps
        assertEquals("10.00 Mbps", SpeedFormatter.formatText(1_250_000.0, SpeedUnit.MBPS_BITS, 2))
        assertEquals("10.0 Mbps", SpeedFormatter.formatText(1_250_000.0, SpeedUnit.MBPS_BITS, 1))
        assertEquals("10 Mbps", SpeedFormatter.formatText(1_250_000.0, SpeedUnit.MBPS_BITS, 0))
        assertEquals("512.0 KB/s", SpeedFormatter.formatText(512.0 * 1024.0, SpeedUnit.KB_PER_SEC, 1))
        assertEquals("0.50 MB/s", SpeedFormatter.formatText(512.0 * 1024.0, SpeedUnit.MB_PER_SEC, 2))
    }

    @Test
    fun `negative NaN and infinite values sanitize cleanly to zero`() {
        assertEquals("0 B/s", SpeedFormatter.formatText(-500.0))
        assertEquals("0 B/s", SpeedFormatter.formatText(Double.NaN))
        assertEquals("0 B/s", SpeedFormatter.formatText(Double.POSITIVE_INFINITY))
        assertEquals("0.00 Mbps", SpeedFormatter.formatText(-10.0, SpeedUnit.MBPS_BITS, 2))
    }

    @Test
    fun `status bar formatting keeps values compact for small icon rendering`() {
        val idle = SpeedFormatter.formatForStatusBar(0.0, SpeedUnit.AUTO_BYTES)
        assertEquals("0", idle.value)
        assertEquals("B/s", idle.unit)

        val mb = SpeedFormatter.formatForStatusBar(2.45 * 1024.0 * 1024.0, SpeedUnit.AUTO_BYTES)
        assertEquals("2.5", mb.value)
        assertEquals("MB/s", mb.unit)

        val highKb = SpeedFormatter.formatForStatusBar(512.0 * 1024.0, SpeedUnit.AUTO_BYTES)
        assertEquals("512", highKb.value)
        assertEquals("KB/s", highKb.unit)

        val mbps = SpeedFormatter.formatForStatusBar(1_250_000.0, SpeedUnit.MBPS_BITS)
        assertEquals("10.0", mbps.value)
        assertEquals("Mb/s", mbps.unit)
    }

    @Test
    fun `auto bits formats bps, Kbps, Mbps, and Gbps`() {
        assertEquals("800 bps", SpeedFormatter.formatAutoBits(100.0).fullText)
        assertEquals("8.00 Kbps", SpeedFormatter.formatAutoBits(1_000.0).fullText)
        assertEquals("8.00 Mbps", SpeedFormatter.formatAutoBits(1_000_000.0).fullText)
        assertEquals("8.00 Gbps", SpeedFormatter.formatAutoBits(1_000_000_000.0).fullText)
    }
}
