package io.github.adhamjmohamed.perch

import org.junit.Assert
import org.junit.Test

class CanCloseTest {
    @Test
    fun systemAppCannotBeClosed() {
        Assert.assertFalse(canClose("com.android.system", true, "io.github.adhamjmohamed.perch", null))
    }

    @Test
    fun ownAppCannotBeClosed() {
        Assert.assertFalse(canClose("io.github.adhamjmohamed.perch", false, "io.github.adhamjmohamed.perch", null))
    }

    @Test
    fun launcherCannotBeClosed() {
        Assert.assertFalse(canClose("com.example.launcher", false, "io.github.adhamjmohamed.perch", "com.example.launcher"))
    }

    @Test
    fun normalAppCanBeClosed() {
        Assert.assertTrue(canClose("com.example.app", false, "io.github.adhamjmohamed.perch", "com.example.launcher"))
    }
}
