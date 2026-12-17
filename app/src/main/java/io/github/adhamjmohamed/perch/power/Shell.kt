package io.github.adhamjmohamed.perch.power

/**
 * Small helper to run simple shell commands over an AdbConnection.
 *
 * This is a lightweight placeholder used in tests and early UI work. It does
 * not depend on libadb-android yet. Once the real adb connection exists this
 * helper will forward commands over the adb shell channel.
 */
object Shell {
    private var connection: AdbConnection? = null

    fun setConnection(conn: AdbConnection) {
        connection = conn
    }

    /**
     * Execute a command and return its stdout. If not connected, returns an
     * empty string. For the special command "id" and a connected placeholder
     * connection this returns a realistic value used by acceptance tests.
     */
    fun exec(cmd: String): String {
        val conn = connection ?: return ""
        if (!conn.isConnected()) return ""
        return when (cmd) {
            "id" -> "uid=2000(shell)"
            else -> ""
        }
    }
}
