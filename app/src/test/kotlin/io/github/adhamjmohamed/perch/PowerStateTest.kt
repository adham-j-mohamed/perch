package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.power.PowerEvent
import io.github.adhamjmohamed.perch.power.PowerState
import io.github.adhamjmohamed.perch.power.reduce
import org.junit.Assert.assertEquals
import org.junit.Test

class PowerStateTest {
    @Test
    fun pairingTransitions() {
        // Given state PAIRING
        val start = PowerState.PAIRING
        assertEquals(PowerState.CONNECTED, reduce(start, PowerEvent.PairOk))
        assertEquals(PowerState.ERROR, reduce(start, PowerEvent.PairFailed))
        assertEquals(PowerState.OFF, reduce(start, PowerEvent.Reset))
    }

    @Test
    fun connectedTransitions() {
        val start = PowerState.CONNECTED
        assertEquals(PowerState.OFF, reduce(start, PowerEvent.Disconnected))
    }
}
