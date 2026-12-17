package io.github.adhamjmohamed.perch

import org.junit.Assert
import org.junit.Test

class OverlayPlacementTest {
    @Test
    fun positionsMapCorrectly() {
        val end = OverlayPlacement.of(OverlayConfig.Position.END)
        val center = OverlayPlacement.of(OverlayConfig.Position.CENTER)
        val start = OverlayPlacement.of(OverlayConfig.Position.START)

        Assert.assertEquals(96, end.xOffsetDp)
        Assert.assertEquals(0, center.xOffsetDp)
        Assert.assertEquals(0, start.xOffsetDp)
    }
}
