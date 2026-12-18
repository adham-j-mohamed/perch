package io.github.adhamjmohamed.perch.power

object PairingCode {
    /** Exactly six ASCII digits. */
    fun isValid(code: String): Boolean = code.length == 6 && code.all { it in '0'..'9' }
}
