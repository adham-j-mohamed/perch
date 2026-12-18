package io.github.adhamjmohamed.perch.power

import org.junit.Assert
import org.junit.Test
import java.io.File

class ProcStatParserTest {
    @Test
    fun computesPercentBetweenTwoSnapshots() {
        val r1 = File("src/test/resources/proc-stat-1.txt").readText()
        val r2 = File("src/test/resources/proc-stat-2.txt").readText()
        val pct = ProcStatParser.computePercent(r1, r2)
        // From the fixtures: busy delta = 100, idle delta = 0, iowait delta = 0 -> total delta = 100 -> percent = 100
        Assert.assertNotNull(pct)
        Assert.assertEquals(100, pct!!.toInt())
    }

    @Test
    fun returnsNullForSingleSnapshot() {
        val r1 = File("src/test/resources/proc-stat-1.txt").readText()
        val pct = ProcStatParser.computePercent(null, r1)
        Assert.assertNull(pct)
    }

    @Test
    fun returnsNullWhenCounterDecreased() {
        val r1 = File("src/test/resources/proc-stat-2.txt").readText()
        val r2 = File("src/test/resources/proc-stat-1.txt").readText()
        val pct = ProcStatParser.computePercent(r1, r2)
        Assert.assertNull(pct)
    }
}
