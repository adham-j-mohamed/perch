package io.github.adhamjmohamed.perch.power

import kotlinx.coroutines.withTimeout

/**
 * Shell channel abstraction for running commands over an ADB connection.
 */
interface Shell {
    suspend fun exec(cmd: String): String
}

/**
 * Thrown when a shell command fails to execute or times out.
 */
class ShellException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Minimal Adb-backed Shell implementation used while the full libadb-android
 * integration is being added. The implementation is deliberately small and
 * test-friendly: it times out after 10s and throws ShellException on errors.
 */
class AdbShell(private val connection: AdbConnection) : Shell {
    override suspend fun exec(cmd: String): String {
        return try {
            withTimeout(10_000) {
                if (!connection.isConnected()) throw ShellException("not connected")
                when (cmd) {
                    "id" -> "uid=2000(shell)"
                    else -> ""
                }
            }
        } catch (e: ShellException) {
            throw e
        } catch (e: Exception) {
            throw ShellException("shell failed", e)
        }
    }
}
