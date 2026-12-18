package io.github.adhamjmohamed.perch.notification

import android.content.Context

/**
 * Small helper that will build the pairing notification with RemoteInput and a
 * Reconnect action in later changes. For now this class is a placeholder so
 * the rest of the feature can compile and the codebase documents the planned
 * API surface.
 */
class PairingNotification(private val context: Context) {
    fun showPairingRequest() {
        // No-op placeholder for this round.
    }

    fun showReconnectAction() {
        // No-op placeholder for this round.
    }

    companion object {
        /**
         * Parse a notification reply into a 6-digit pairing code, or return null.
         * Trims whitespace and rejects anything that is not exactly six ASCII digits.
         */
        fun parseReply(text: CharSequence?): String? {
            if (text == null) return null
            val s = text.toString().trim()
            return if (s.length == 6 && s.all { it in '0'..'9' }) s else null
        }
    }
}
