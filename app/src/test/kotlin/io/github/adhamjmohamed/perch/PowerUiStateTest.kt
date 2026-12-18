package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.power.PowerState
import io.github.adhamjmohamed.perch.power.PowerUi
import io.github.adhamjmohamed.perch.power.uiState
import org.junit.Assert.assertEquals
import org.junit.Test

class PowerUiStateTest {
    @Test
    fun unsupportedTakesPrecedence() {
        // supported=false should return NEEDS_ANDROID_11 regardless of other inputs
        assertEquals(PowerUi.NEEDS_ANDROID_11, uiState(false, false, PowerState.OFF))
        assertEquals(PowerUi.NEEDS_ANDROID_11, uiState(false, true, PowerState.CONNECTED))
    }

    @Test
    fun wifiCheck() {
        // supported=true and onWifi=false -> NEEDS_WIFI
        assertEquals(PowerUi.NEEDS_WIFI, uiState(true, false, PowerState.OFF))
    }

    @Test
    fun mapsPowerState() {
        // With Wi-Fi, map PowerState to UI
        assertEquals(PowerUi.CONNECTED, uiState(true, true, PowerState.CONNECTED))
        assertEquals(PowerUi.ERROR, uiState(true, true, PowerState.ERROR))
    }
}
