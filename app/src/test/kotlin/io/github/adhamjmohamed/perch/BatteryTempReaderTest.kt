package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.metrics.BatteryTempReader
import org.junit.Assert
import org.junit.Test

class BatteryTempReaderTest {
    @Test
    fun celsiusConvertsAndBounds() {
        Assert.assertEquals(34, BatteryTempReader.celsius(345))
        Assert.assertNull(BatteryTempReader.celsius(Int.MIN_VALUE))
        Assert.assertNull(BatteryTempReader.celsius(-5))
        Assert.assertNull(BatteryTempReader.celsius(1001 * 10))
    }
}
