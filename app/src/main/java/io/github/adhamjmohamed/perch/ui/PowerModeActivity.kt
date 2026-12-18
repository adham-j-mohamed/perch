package io.github.adhamjmohamed.perch.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import io.github.adhamjmohamed.perch.R

/**
 * Minimal Power mode activity providing the three-step guide and a button to
 * open Developer options. Keep strings in resources to allow localization.
 */
class PowerModeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = getString(R.string.pref_power_mode_title)

        // Use a simple programmatic layout to avoid adding resources in this PR.
        val tv = TextView(this)
        tv.text = getString(R.string.power_mode_intro)
        val padding = (16 * resources.displayMetrics.density).toInt()
        tv.setPadding(padding, padding, padding, padding)
        val btn = Button(this)
        btn.text = getString(R.string.power_mode_open_dev)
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
