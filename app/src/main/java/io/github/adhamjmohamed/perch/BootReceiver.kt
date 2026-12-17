package io.github.adhamjmohamed.perch

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
            val startOnBoot = prefs.getBoolean("start_on_boot", false)
            if (startOnBoot && Settings.canDrawOverlays(context)) {
                val svc = Intent(context, OverlayService::class.java)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    context.startForegroundService(svc)
                } else {
                    context.startService(svc)
                }
            }
        }
    }
}
