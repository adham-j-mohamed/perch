package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.metrics.GpuFreqReader
import org.junit.Assert
import org.junit.Test
import java.io.File

class GpuFreqReaderTest {
    @Test
    fun returnsNullWhenNoPathReadable() {
        val reader = GpuFreqReader { listOf(File("/nonexistent/path/one"), File("/nonexistent/path/two")) }
        val v = reader.read()
        Assert.assertNull(v)
    }

    @Test
    fun readsHzAndKHzAndConverts() {
        val tmp = createTempDir(prefix = "gpufreq_test")
        // create cur_freq (Hz)
        val curFreq = File(tmp, "cur_freq")
        curFreq.writeText("650000000") // 650 MHz -> 0.65 GHz
        // create current_freqency (kHz)
        val currentFreqFile = File(tmp, "current_freqency")
        currentFreqFile.writeText("650000") // 650000 kHz -> 0.65 GHz

        val reader = GpuFreqReader { listOf(curFreq, currentFreqFile) }
        val v = reader.read()
        Assert.assertNotNull(v)
        // expecting 0.65 GHz rounded to 2 decimals
        Assert.assertEquals(0.65, v!!, 0.0)
    }

    @Test
    fun mediatekCandidateReads() {
        val tmp = createTempDir(prefix = "gpufreq_test_mt")
        val f = File(tmp, "mt_freq")
        f.writeText("800000000") // 800 MHz -> 0.8 GHz
        val reader = GpuFreqReader { listOf(f) }
        val v = reader.read()
        Assert.assertNotNull(v)
        Assert.assertEquals(0.8, v!!, 0.0)
    }
}
