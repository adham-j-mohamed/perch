package io.github.adhamjmohamed.perch.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import io.github.adhamjmohamed.perch.R

/**
 * Minimal Power mode activity providing the three-step guide and a button to
 * open Developer options. This is a lightweight UI so the project compiles
 * and reviewers can run the flow; the full visual polish will come later.
 */
class PowerModeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Use a simple programmatic layout to avoid adding resources in this PR.
        val tv = TextView(this)
        tv.text = "Power mode: enable Developer options → Wireless debugging → Pair device"
        tv.setPadding(16, 16, 16, 16)
        val btn = Button(this)
        btn.text = "Open Developer options"
        btn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
        }
        // Vertical layout
        val layout = android.widget.LinearLayout(this)
        layout.orientation = android.widget.LinearLayout.VERTICAL
        layout.addView(tv)
        layout.addView(btn)
        setContentView(layout)
    }
}
