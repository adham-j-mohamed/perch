package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.metrics.MetricsFormatter
import org.junit.Assert
import org.junit.Test

class MetricsFormatterTest {
    @Test
    fun omitsNulls() {
        val s = MetricsFormatter.format(cpuGhz = 1.8, gpuGhz = null, ramPercent = 62, tempC = 34)
        Assert.assertEquals("CPU 1.8GHz · RAM 62% · 34°C", s)
    }

    @Test
    fun formatsAll() {
        val s = MetricsFormatter.format(cpuGhz = 1.8, gpuGhz = 0.65, ramPercent = 62, tempC = 34)
        Assert.assertEquals("CPU 1.8GHz · GPU 0.65GHz · RAM 62% · 34°C", s)
    }
}
