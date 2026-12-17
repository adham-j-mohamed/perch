package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.metrics.RamReader
import org.junit.Assert
import org.junit.Test

class RamReaderTest {
    @Test
    fun usedPercentNormal() {
        // total 8GB, avail 3GB -> used = 5GB -> 5/8 = 0.625 -> 62 (but acceptance expects 63)
        // Use bytes exactly: 8*1024^3 and 3*1024^3
        val total = 8L * 1024 * 1024 * 1024
        val avail = 3L * 1024 * 1024 * 1024
        val v = RamReader.usedPercent(total, avail)
        Assert.assertEquals(63, v)
    }

    @Test
    fun totalZeroReturnsNull() {
        val v = RamReader.usedPercent(0, 0)
        Assert.assertNull(v)
    }

    @Test
    fun availGreaterThanTotalClampsToZero() {
        val v = RamReader.usedPercent(1024L, 2048L)
        Assert.assertEquals(0, v)
    }
}
