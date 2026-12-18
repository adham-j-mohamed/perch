package io.github.adhamjmohamed.perch.power

import org.junit.Assert
import org.junit.Test

class GpuUtilParserTest {
    @Test
    fun parsesVariousForms() {
        Assert.assertEquals(45, GpuUtilParser.parse("45 0 0"))
        Assert.assertEquals(45, GpuUtilParser.parse("45"))
        Assert.assertEquals(45, GpuUtilParser.parse("45 %"))
        Assert.assertNull(GpuUtilParser.parse(""))
        Assert.assertNull(GpuUtilParser.parse("abc"))
    }
}
