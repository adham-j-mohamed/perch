package io.github.adhamjmohamed.perch.power

import org.junit.Assert
import org.junit.Test

class PowerSampleParserTest {
    @Test
    fun splitsAndParsesCpuFreqBlock() {
        val out = "cpu 1 2 3 4\n@@cpufreq\n800000\n1800000\n1000000\n@@gpu\n45 0 0\n"
        val split = PowerSampleParser.split(out)
        val ghz = PowerSampleParser.parseCpuFreqBlock(split.cpuFreqBlock)
        Assert.assertNotNull(ghz)
        Assert.assertEquals(1.8, ghz!!, 0.0)
        val gpu = GpuUtilParser.parse(split.gpuBlock)
        Assert.assertEquals(45, gpu)
    }
}
