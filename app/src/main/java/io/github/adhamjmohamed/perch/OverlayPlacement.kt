package io.github.adhamjmohamed.perch

import android.view.Gravity

// Pure placement helper
class OverlayPlacement {
    data class Placement(val gravity: Int, val xOffsetDp: Int)

    companion object {
        fun of(position: OverlayConfig.Position): Placement {
            return when (position) {
                OverlayConfig.Position.END -> Placement(Gravity.TOP or Gravity.END, 96)
                OverlayConfig.Position.CENTER -> Placement(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0)
                OverlayConfig.Position.START -> Placement(Gravity.TOP or Gravity.START, 0)
            }
        }
    }
}
