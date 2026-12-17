package io.github.adhamjmohamed.perch.power

import android.content.Context
import java.io.File

/**
 * Minimal AdbConnection placeholder used by the power-mode feature.
 *
 * This PR adds a small, test-safe implementation so the rest of the feature
 * can compile and the project can run unit tests. It intentionally does not
 * implement the full libadb-android integration yet; that will be added in
 * a later change.
 */
class AdbConnection(private val context: Context) {
    private val keyFile: File = File(context.filesDir, "adbkey")
    private var paired: Boolean = false
    private var connected: Boolean = false

    /** Persist a generated key pair. This is a no-op placeholder. */
    fun ensureKeyPair(): Boolean {
        if (!keyFile.exists()) {
            try {
                keyFile.writeText("stub-key")
            } catch (_: Exception) {
                return false
            }
        }
        return true
    }

    /**
     * Attempt to pair using a discovered pairing port and user-entered code.
     * Returns true on success. This placeholder accepts any 6-digit numeric
     * code and marks the connection as paired.
     */
    fun pair(port: Int, code: String): Boolean {
        if (code.length == 6 && code.all { it.isDigit() }) {
            paired = true
            return true
        }
        return false
    }

    /**
     * Attempt to connect to the device. The real implementation will find a
     * connect port via NSD and open an adb-over-TLS connection to
     * 127.0.0.1:<port>. This placeholder simply marks the object connected
     * if it was previously paired.
     */
    fun connect(): Boolean {
        if (!paired) return false
        connected = true
        return true
    }

    fun isConnected(): Boolean = connected

    fun isPaired(): Boolean = paired
}
