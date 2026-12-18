package io.github.adhamjmohamed.perch.power

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReconnectPolicyTest {
    private val p = ReconnectPolicy()

    @Test
    fun returnsExpectedDelays() {
        assertEquals(0L, p.delayMs(0))
        assertEquals(5_000L, p.delayMs(1))
        assertEquals(15_000L, p.delayMs(2))
        assertNull(p.delayMs(3))
    }

    @Test
    fun negativeAttemptReturnsNull() {
        assertNull(p.delayMs(-1))
    }
}
