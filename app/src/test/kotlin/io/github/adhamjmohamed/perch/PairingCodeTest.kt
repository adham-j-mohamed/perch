package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.power.PairingCode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PairingCodeTest {
    @Test
    fun validAndInvalidCodes() {
        assertTrue(PairingCode.isValid("123456"))
        assertFalse(PairingCode.isValid("12345"))
        assertFalse(PairingCode.isValid("1234567"))
        assertFalse(PairingCode.isValid("12a456"))
    }
}
