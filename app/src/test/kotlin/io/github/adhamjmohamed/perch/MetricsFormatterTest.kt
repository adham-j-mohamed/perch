package io.github.adhamjmohamed.perch

import org.junit.Assert
import org.junit.Test

class MetricsFormatterTest {
    @Test
    fun formatShowsParts() {
        val cfg = OverlayConfig.fromPrefs(mapOf("show_cpu" to true, "show_gpu" to true, "show_ram" to true, "show_temp" to true))
        val metrics = Metrics(cpuGhz = 1.8, cpuPercent = null, gpuGhz = 0.65, gpuPercent = null, ramPercent = 62, tempC = 34, refreshRateHz = null)
        val parts = MetricsFormatter.format(metrics, cfg)
        Assert.assertTrue(parts.contains("CPU 1.8GHz"))
        Assert.assertTrue(parts.contains("GPU 0.65GHz"))
        Assert.assertTrue(parts.contains("RAM 62%"))
        Assert.assertTrue(parts.contains("34°C"))
    }

    @Test
    fun cpuPercentAndGhzTogether() {
        val cfg = OverlayConfig.fromPrefs(mapOf("show_cpu" to true))
        val metrics = Metrics(cpuGhz = 1.8, cpuPercent = 23, gpuGhz = null, gpuPercent = null, ramPercent = null, tempC = null, refreshRateHz = null)
        val parts = MetricsFormatter.format(metrics, cfg)
        Assert.assertTrue(parts.isNotEmpty())
        Assert.assertEquals("CPU 23% 1.8GHz", parts[0])
    }

    @Test
    fun hiddenWhenTurnedOff() {
        val cfg = OverlayConfig.fromPrefs(mapOf("show_ram" to false, "show_temp" to true, "show_cpu" to true))
        val metrics = Metrics(cpuGhz = null, cpuPercent = null, gpuGhz = null, gpuPercent = null, ramPercent = null, tempC = null, refreshRateHz = null)
        val parts = MetricsFormatter.format(metrics, cfg)
        // RAM and temp null so nothing for RAM; temp null so absent
        Assert.assertFalse(parts.any { it.startsWith("RAM") })
        Assert.assertFalse(parts.any { it.endsWith("°C") })
    }
}
