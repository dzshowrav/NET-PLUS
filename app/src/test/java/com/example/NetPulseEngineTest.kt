package com.example

import com.example.monitoring.ThroughputCalculator
import com.example.monitoring.TrafficSample
import com.example.settings.SpeedUnit
import com.netpulse.utils.SpeedFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetPulseEngineTest {

    @Test
    fun `first sample establishes baseline and emits zero`() {
        val calc = ThroughputCalculator()
        val reading = calc.calculate(
            sample = TrafficSample(rxBytes = 10_000L, txBytes = 5_000L, elapsedRealtimeMs = 1_000L),
            isNetworkConnected = true
        )
        assertEquals(0.0, reading.downloadBytesPerSec, 0.001)
        assertEquals(0.0, reading.uploadBytesPerSec, 0.001)
        assertEquals(0.0, reading.combinedBytesPerSec, 0.001)
        assertFalse(reading.isMeasurementUnavailable)
    }

    @Test
    fun `accurate download upload and combined speed using actual elapsed time`() {
        val calc = ThroughputCalculator()
        // Baseline at t = 1000ms
        calc.calculate(
            sample = TrafficSample(rxBytes = 100_000L, txBytes = 50_000L, elapsedRealtimeMs = 1_000L),
            isNetworkConnected = true
        )
        // Next sample after 2.0 seconds: +2,097,152 RX (1 MB/s) and +524,288 TX (256 KB/s)
        val reading = calc.calculate(
            sample = TrafficSample(
                rxBytes = 100_000L + 2_097_152L,
                txBytes = 50_000L + 524_288L,
                elapsedRealtimeMs = 3_000L
            ),
            isNetworkConnected = true
        )

        assertEquals(1_048_576.0, reading.downloadBytesPerSec, 0.01)
        assertEquals(262_144.0, reading.uploadBytesPerSec, 0.01)
        assertEquals(1_310_720.0, reading.combinedBytesPerSec, 0.01)
        assertEquals("1.00 MB/s", SpeedFormatter.format(reading.downloadBytesPerSec).fullText)
        assertEquals("256.00 KB/s", SpeedFormatter.format(reading.uploadBytesPerSec).fullText)
        assertEquals("1.25 MB/s", SpeedFormatter.format(reading.combinedBytesPerSec).fullText)
    }

    @Test
    fun `fractional elapsed interval computes exact bytes per second`() {
        val reading = ThroughputCalculator.computeBetween(
            previous = TrafficSample(rxBytes = 1_000L, txBytes = 2_000L, elapsedRealtimeMs = 10_000L),
            current = TrafficSample(rxBytes = 1_500L, txBytes = 2_250L, elapsedRealtimeMs = 10_500L),
            isNetworkConnected = true
        )
        // 500 bytes in 0.5s = 1000 B/s download; 250 bytes in 0.5s = 500 B/s upload
        assertEquals(1_000.0, reading.downloadBytesPerSec, 0.001)
        assertEquals(500.0, reading.uploadBytesPerSec, 0.001)
        assertEquals(1_500.0, reading.combinedBytesPerSec, 0.001)
    }

    @Test
    fun `counter reset detection avoids negative speed spikes`() {
        val calc = ThroughputCalculator()
        calc.calculate(
            sample = TrafficSample(rxBytes = 5_000_000L, txBytes = 2_000_000L, elapsedRealtimeMs = 1_000L),
            isNetworkConnected = true
        )
        val reading = calc.calculate(
            sample = TrafficSample(rxBytes = 1_000L, txBytes = 500L, elapsedRealtimeMs = 2_000L),
            isNetworkConnected = true
        )
        assertEquals(0.0, reading.downloadBytesPerSec, 0.001)
        assertEquals(0.0, reading.uploadBytesPerSec, 0.001)
        assertEquals(0.0, reading.combinedBytesPerSec, 0.001)
    }

    @Test
    fun `independent rx counter reset preserves valid tx throughput`() {
        val reading = ThroughputCalculator.computeBetween(
            previous = TrafficSample(rxBytes = 9_000L, txBytes = 1_000L, elapsedRealtimeMs = 1_000L),
            current = TrafficSample(rxBytes = 500L, txBytes = 3_000L, elapsedRealtimeMs = 2_000L),
            isNetworkConnected = true
        )
        assertEquals(0.0, reading.downloadBytesPerSec, 0.001)
        assertEquals(2_000.0, reading.uploadBytesPerSec, 0.001)
        assertEquals(2_000.0, reading.combinedBytesPerSec, 0.001)
    }

    @Test
    fun `duplicate timestamp preserves baseline for subsequent valid tick`() {
        val calc = ThroughputCalculator()
        calc.calculate(TrafficSample(1_000L, 500L, 1_000L), isNetworkConnected = true)
        val dup = calc.calculate(TrafficSample(1_200L, 600L, 1_000L), isNetworkConnected = true)
        assertEquals(0.0, dup.combinedBytesPerSec, 0.001)

        val next = calc.calculate(TrafficSample(2_000L, 1_000L, 2_000L), isNetworkConnected = true)
        assertEquals(1_000.0, next.downloadBytesPerSec, 0.001)
        assertEquals(500.0, next.uploadBytesPerSec, 0.001)
        assertEquals(1_500.0, next.combinedBytesPerSec, 0.001)
    }

    @Test
    fun `reset clears stored baseline cleanly`() {
        val calc = ThroughputCalculator()
        calc.calculate(TrafficSample(1_000L, 1_000L, 1_000L), isNetworkConnected = true)
        calc.reset()
        val afterReset = calc.calculate(TrafficSample(5_000L, 3_000L, 2_000L), isNetworkConnected = true)
        assertEquals(0.0, afterReset.downloadBytesPerSec, 0.001)
        assertEquals(0.0, afterReset.uploadBytesPerSec, 0.001)
        assertEquals(0.0, afterReset.combinedBytesPerSec, 0.001)
    }

    @Test
    fun `idle state with unchanged counters reports zero`() {
        val calc = ThroughputCalculator()
        calc.calculate(TrafficSample(50_000L, 25_000L, 1_000L), isNetworkConnected = true)
        val idle = calc.calculate(TrafficSample(50_000L, 25_000L, 2_000L), isNetworkConnected = true)
        assertEquals(0.0, idle.downloadBytesPerSec, 0.001)
        assertEquals(0.0, idle.uploadBytesPerSec, 0.001)
        assertEquals(0.0, idle.combinedBytesPerSec, 0.001)
    }

    @Test
    fun `disconnected network reports zero throughput`() {
        val calc = ThroughputCalculator()
        calc.calculate(
            sample = TrafficSample(rxBytes = 1_000L, txBytes = 1_000L, elapsedRealtimeMs = 1_000L),
            isNetworkConnected = false
        )
        val reading = calc.calculate(
            sample = TrafficSample(rxBytes = 5_000L, txBytes = 3_000L, elapsedRealtimeMs = 2_000L),
            isNetworkConnected = false
        )
        assertEquals(0.0, reading.downloadBytesPerSec, 0.001)
        assertEquals(0.0, reading.uploadBytesPerSec, 0.001)
        assertEquals(0.0, reading.combinedBytesPerSec, 0.001)
    }

    @Test
    fun `unsupported traffic counters flag measurement unavailable`() {
        val calc = ThroughputCalculator()
        val reading = calc.calculate(
            sample = TrafficSample(rxBytes = -1L, txBytes = -1L, elapsedRealtimeMs = 1_000L),
            isNetworkConnected = true
        )
        assertTrue(reading.isMeasurementUnavailable)
        assertEquals(0.0, reading.combinedBytesPerSec, 0.001)
    }

    @Test
    fun `speed formatter supports auto bytes, KB_s, MB_s, Mbps and precision`() {
        val bytesPerSec = 1_250_000.0 // 10 Mbps
        assertEquals("10.00 Mbps", SpeedFormatter.format(bytesPerSec, SpeedUnit.MBPS_BITS, 2).fullText)
        assertEquals("10.0 Mbps", SpeedFormatter.format(bytesPerSec, SpeedUnit.MBPS_BITS, 1).fullText)
        assertEquals("10 Mbps", SpeedFormatter.format(bytesPerSec, SpeedUnit.MBPS_BITS, 0).fullText)
        assertEquals("512 B/s", SpeedFormatter.format(512.0, SpeedUnit.AUTO_BYTES, 2).fullText)
        assertEquals("1.00 KB/s", SpeedFormatter.format(1024.0, SpeedUnit.KB_PER_SEC, 2).fullText)
        assertEquals("2.00 MB/s", SpeedFormatter.format(2.0 * 1024.0 * 1024.0, SpeedUnit.MB_PER_SEC, 2).fullText)
    }
}
