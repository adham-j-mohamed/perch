package io.github.adhamjmohamed.perch

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import io.github.adhamjmohamed.perch.power.PowerStateHolder

class RamListActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this)
        setContentView(tv)
        // If Power mode not connected, show explanation
        if (PowerStateHolder.state != io.github.adhamjmohamed.perch.power.PowerState.CONNECTED) {
            tv.text = "Power mode is not connected. Enable Power mode in Settings to list apps by RAM."
        } else {
            tv.text = "Apps by RAM (requires Power mode)."
        }
    }
}
