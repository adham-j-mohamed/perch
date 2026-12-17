package io.github.adhamjmohamed.perch

import org.junit.Assert
import org.junit.Test

class MetricsFormatterTest {
    @Test
    fun refreshRateFormatting() {
        val cfg = OverlayConfig.fromPrefs(mapOf("show_refresh_rate" to true))
        val metrics = Metrics(cpuPercent = 12.3, gpuPercent = 4.6, ramBytes = 2L * 1024 * 1024 * 1024, tempCelsius = 42.7, refreshRate = 90.2)
        val parts = MetricsFormatter.format(metrics, cfg)
        // Ensure refresh rate formatted and present
        Assert.assertTrue(parts.contains("90Hz"))
    }

    @Test
    fun turnedOffValuesAreHidden() {
        val cfg = OverlayConfig.fromPrefs(mapOf("show_ram" to false, "show_gpu" to false))
        val metrics = Metrics(cpuPercent = 30.0, gpuPercent = 5.0, ramBytes = 512L * 1024 * 1024, tempCelsius = 33.0, refreshRate = 60.0)
        val parts = MetricsFormatter.format(metrics, cfg)
        // RAM and GPU should not be present
        Assert.assertFalse(parts.any { it.startsWith("RAM:") })
        Assert.assertFalse(parts.any { it.startsWith("GPU:") })
        // CPU and Temp should still be present
        Assert.assertTrue(parts.any { it.startsWith("CPU:") })
        Assert.assertTrue(parts.any { it.startsWith("Temp:") })
    }
}
