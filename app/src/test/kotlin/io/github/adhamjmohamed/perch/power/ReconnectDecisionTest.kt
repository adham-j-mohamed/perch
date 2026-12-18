package io.github.adhamjmohamed.perch.power

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReconnectDecisionTest {
    @Test
    fun enabledFalse() {
        assertFalse(shouldReconnect(false, true, true, 30))
    }

    @Test
    fun grantedFalse() {
        assertFalse(shouldReconnect(true, false, true, 30))
    }

    @Test
    fun notOnWifi() {
        assertFalse(shouldReconnect(true, true, false, 30))
    }

    @Test
    fun sdkTooLow() {
        assertFalse(shouldReconnect(true, true, true, 29))
    }

    @Test
    fun allTrue() {
        assertTrue(shouldReconnect(true, true, true, 30))
    }
}
