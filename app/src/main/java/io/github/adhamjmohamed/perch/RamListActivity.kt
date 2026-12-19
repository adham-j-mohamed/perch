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
            tv.text = getString(R.string.ram_list_power_not_connected)
        } else {
            tv.text = getString(R.string.ram_list_title)
        }
    }
}
