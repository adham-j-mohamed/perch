package io.github.adhamjmohamed.perch

import org.junit.Assert
import org.junit.Test

class IntentLauncherTest {
    @Test
    fun firstFailsSecondStarts() {
        val calls = mutableListOf<String>()
        val a = "a"
        val b = "b"
        val res = IntentLauncher.firstThatStarts(listOf(a, b)) { t ->
            calls.add(t)
            t == b
        }
        Assert.assertEquals(b, res)
        Assert.assertEquals(listOf(a, b), calls)
    }

    @Test
    fun firstStartsOnly() {
        val calls = mutableListOf<String>()
        val a = "a"
        val b = "b"
        val res = IntentLauncher.firstThatStarts(listOf(a, b)) { t ->
            calls.add(t)
            t == a
        }
        Assert.assertEquals(a, res)
        Assert.assertEquals(listOf(a), calls)
    }

    @Test
    fun noneStarts() {
        val calls = mutableListOf<String>()
        val a = "a"
        val b = "b"
        val res = IntentLauncher.firstThatStarts(listOf(a, b)) { t ->
            calls.add(t)
            false
        }
        Assert.assertNull(res)
        Assert.assertEquals(listOf(a, b), calls)
    }
}
