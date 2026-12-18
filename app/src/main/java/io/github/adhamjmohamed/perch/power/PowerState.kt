package io.github.adhamjmohamed.perch.power

enum class PowerState { OFF, PAIRING, CONNECTED, ERROR }

sealed class PowerEvent {
    object PairOk : PowerEvent()
    object PairFailed : PowerEvent()
    object ConnectOk : PowerEvent()
    object ConnectFailed : PowerEvent()
    object Disconnected : PowerEvent()
    object Reset : PowerEvent()
}

/**
 * Pure reducer for power state transitions.
 */
fun reduce(state: PowerState, event: PowerEvent): PowerState = when (state) {
    PowerState.OFF -> when (event) {
        PowerEvent.PairOk -> PowerState.CONNECTED
        PowerEvent.PairFailed -> PowerState.ERROR
        PowerEvent.ConnectOk -> PowerState.CONNECTED
        PowerEvent.ConnectFailed -> PowerState.ERROR
        PowerEvent.Disconnected -> PowerState.OFF
        PowerEvent.Reset -> PowerState.OFF
    }
    PowerState.PAIRING -> when (event) {
        PowerEvent.PairOk -> PowerState.CONNECTED
        PowerEvent.PairFailed -> PowerState.ERROR
        PowerEvent.ConnectOk -> PowerState.CONNECTED
        PowerEvent.ConnectFailed -> PowerState.ERROR
        PowerEvent.Disconnected -> PowerState.OFF
        PowerEvent.Reset -> PowerState.OFF
    }
    PowerState.CONNECTED -> when (event) {
        PowerEvent.Disconnected -> PowerState.OFF
        PowerEvent.Reset -> PowerState.OFF
        PowerEvent.PairOk -> PowerState.CONNECTED
        PowerEvent.PairFailed -> PowerState.ERROR
        PowerEvent.ConnectOk -> PowerState.CONNECTED
        PowerEvent.ConnectFailed -> PowerState.ERROR
    }
    PowerState.ERROR -> when (event) {
        PowerEvent.Reset -> PowerState.OFF
        else -> PowerState.ERROR
    }
}
