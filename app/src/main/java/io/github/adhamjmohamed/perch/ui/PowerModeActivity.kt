package io.github.adhamjmohamed.perch.ui

import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import io.github.adhamjmohamed.perch.R
import io.github.adhamjmohamed.perch.notification.PairingNotification
import io.github.adhamjmohamed.perch.power.PowerState
import io.github.adhamjmohamed.perch.power.uiState

/**
 * Power mode activity showing the three-step guide, buttons to open
 * Developer options and to post the pairing notification, and the current
 * PowerUi state text.
 */
class PowerModeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = getString(R.string.pref_power_mode_title)

        val padding = (16 * resources.displayMetrics.density).toInt()

        // Intro text
        val tv = TextView(this)
        tv.text = getString(R.string.power_mode_intro)
        tv.setPadding(padding, padding, padding, padding)

        // Button to open Developer options
        val devBtn = Button(this)
        devBtn.text = getString(R.string.power_mode_open_dev)
        devBtn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
        }

        // Button to post the pairing notification (allows entering the 6-digit code)
        val pairingBtn = Button(this)
        pairingBtn.text = getString(R.string.power_mode_enter_code)
        pairingBtn.setOnClickListener {
            PairingNotification(this).showPairingRequest()
        }

        // Current UI state text
        val stateTv = TextView(this)
        stateTv.setPadding(padding, padding, padding, padding)
        val supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
        val onWifi = isOnWifi()
        // We don't have a persistent PowerState yet; show OFF as the default.
        val power = PowerState.OFF
        val ui = uiState(supported, onWifi, power)
        stateTv.text = ui.name.replace('_', ' ')

        // Vertical layout
        val layout = android.widget.LinearLayout(this)
        layout.orientation = android.widget.LinearLayout.VERTICAL
        layout.addView(tv)
        layout.addView(devBtn)
        layout.addView(pairingBtn)
        layout.addView(stateTv)
        setContentView(layout)
    }

    private fun isOnWifi(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val nw = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(nw) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }
}
