package io.github.adhamjmohamed.perch

import org.junit.Assert
import org.junit.Test

class OverlayConfigTest {
    @Test
    fun defaults() {
        val cfg = OverlayConfig.fromPrefs(emptyMap())
        Assert.assertTrue(cfg.showCpu)
        Assert.assertTrue(cfg.showGpu)
        Assert.assertTrue(cfg.showRam)
        Assert.assertTrue(cfg.showTemp)
        Assert.assertFalse(cfg.showRefreshRate)
        Assert.assertEquals(OverlayConfig.Position.END, cfg.position)
        Assert.assertEquals(1, cfg.intervalS)
        Assert.assertFalse(cfg.startOnBoot)
    }

    @Test
    fun parseBooleansAndStrings() {
        val m = mapOf<String, Any?>(
            "show_cpu" to "false",
            "show_gpu" to true,
            "show_ram" to 0,
            "show_temp" to "true",
            "show_refresh_rate" to "true",
            "position" to "center",
            "interval_s" to "5",
            "start_on_boot" to "true"
        )
        val cfg = OverlayConfig.fromPrefs(m)
        Assert.assertFalse(cfg.showCpu)
        Assert.assertTrue(cfg.showGpu)
        Assert.assertFalse(cfg.showRam)
        Assert.assertTrue(cfg.showTemp)
        Assert.assertTrue(cfg.showRefreshRate)
        Assert.assertEquals(OverlayConfig.Position.CENTER, cfg.position)
        Assert.assertEquals(5, cfg.intervalS)
        Assert.assertTrue(cfg.startOnBoot)
    }

    @Test
    fun unknownValuesFallBackToDefaults() {
        val m = mapOf<String, Any?>(
            "position" to "left",
            "interval_s" to 3,
            "show_cpu" to "not-a-bool"
        )
        val cfg = OverlayConfig.fromPrefs(m)
        // position invalid -> default
        Assert.assertEquals(OverlayConfig.Position.END, cfg.position)
        // interval invalid -> default
        Assert.assertEquals(1, cfg.intervalS)
        // invalid boolean string -> default true
        Assert.assertTrue(cfg.showCpu)
    }
}
