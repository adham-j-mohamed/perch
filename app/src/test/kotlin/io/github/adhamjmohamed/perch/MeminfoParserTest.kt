package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.metrics.MeminfoParser
import org.junit.Assert
import org.junit.Test
import java.io.File

class MeminfoParserTest {
    @Test
    fun parsesPssSectionAndSumsServices() {
        val txt = File("src/test/resources/meminfo-android15.txt").readText()
        val res = MeminfoParser.parse(txt)
        Assert.assertTrue(res.isNotEmpty())
        // Expect top package to be com.example.big with two entries summed
        val top = res[0]
        Assert.assertEquals("com.example.big", top.first)
        // total in fixture: 1,234,567K + 123,456K = 1,358,023K -> MB = 1,358,023 / 1024 = 1326
        Assert.assertEquals(1358023L / 1024L, top.second)
        // Ensure ordering descending
        for (i in 0 until res.size - 1) {
            Assert.assertTrue(res[i].second >= res[i + 1].second)
        }
    }

    @Test
    fun fallsBackToRssSectionWhenPssMissing() {
        val txt = File("src/test/resources/meminfo-rss-only.txt").readText()
        val res = MeminfoParser.parse(txt)
        Assert.assertTrue(res.isNotEmpty())
        // The fixture has a single entry com.example.rss 2048K -> MB = 2
        val first = res[0]
        Assert.assertEquals("com.example.rss", first.first)
        Assert.assertEquals(2048L / 1024L, first.second)
    }

    @Test
    fun emptyOrMissingSectionsReturnEmpty() {
        val empty = ""
        Assert.assertTrue(MeminfoParser.parse(empty).isEmpty())
        val txt = "no relevant sections here"
        Assert.assertTrue(MeminfoParser.parse(txt).isEmpty())
    }
}
