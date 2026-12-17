package io.github.adhamjmohamed.perch.metrics

import android.content.Context
import android.content.Intent
import android.content.IntentFilter

object BatteryTempReader {
    // Pure function: tenths (battery intent EXTRA_TEMPERATURE). Return tenths/10 or null for Int.MIN_VALUE or out of 0..1000
    fun celsius(tenths: Int): Int? {
        if (tenths == Int.MIN_VALUE) return null
        // Accept only raw tenths in 0..1000
        if (tenths < 0 || tenths > 1000) return null
        return tenths / 10
    }

    // Thin wrapper that reads the sticky ACTION_BATTERY_CHANGED intent
    fun read(context: Context): Int? {
        val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return null
        val temp = i.getIntExtra("temperature", Int.MIN_VALUE)
        return celsius(temp)
    }
}
