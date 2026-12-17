package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.metrics.CpuFreqReader
import org.junit.Assert
import org.junit.Test
import java.io.File

class CpuFreqReaderTest {
    @Test
    fun readsHighestAndConvertsToGhz() {
        val tmp = createTempDir(prefix = "cpufreq_test")
        // create cpu0..cpu7, but skip cpu3 to simulate missing
        val valuesKHz = mapOf(
            "cpu0" to 800000,
            "cpu1" to 1800000,
            "cpu2" to 1200000,
            // cpu3 missing
            "cpu4" to 1000000,
            "cpu5" to 900000,
            "cpu6" to 1500000,
            "cpu7" to 700000
        )
        for ((name, v) in valuesKHz) {
            val dir = File(tmp, name)
            dir.mkdirs()
            val cpufreq = File(dir, "cpufreq")
            cpufreq.mkdirs()
            val freqFile = File(cpufreq, "scaling_cur_freq")
            freqFile.writeText(v.toString())
        }

        val reader = CpuFreqReader(tmp.absolutePath)
        val ghz = reader.read()
        // highest is cpu1 = 1800000 kHz -> 1.8 GHz
        Assert.assertNotNull(ghz)
        Assert.assertEquals(1.8, ghz!!, 0.0)
    }
}
