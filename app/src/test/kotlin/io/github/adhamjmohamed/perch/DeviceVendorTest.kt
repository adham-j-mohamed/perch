package io.github.adhamjmohamed.perch

import org.junit.Assert
import org.junit.Test

class DeviceVendorTest {
    @Test
    fun manufacturers() {
        val trues = listOf("Xiaomi", "Redmi", "POCO", "xiaomi")
        val falses = listOf("samsung", "", null)

        for (m in trues) {
            Assert.assertTrue("$m should be true", DeviceVendor.isXiaomiFamily(m))
        }
        for (m in falses) {
            Assert.assertFalse("$m should be false", DeviceVendor.isXiaomiFamily(m))
        }
    }
}
