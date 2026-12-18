package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.power.Shell
import io.github.adhamjmohamed.perch.power.ShellException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.fail
import org.junit.Test

class ShellExceptionTest {
    private class ThrowingShell : Shell {
        override suspend fun exec(cmd: String): String {
            throw ShellException("fail")
        }
    }

    @Test
    fun shellExceptionsSurface() = runBlocking {
        val shell = ThrowingShell()
        try {
            shell.exec("any")
            fail("expected ShellException")
        } catch (e: ShellException) {
            // expected
        }
    }
}
