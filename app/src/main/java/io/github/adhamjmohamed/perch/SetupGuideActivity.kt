/*
 Manual verification required (see PR adham-j-mohamed/perch#27):
 - On Xiaomi/HyperOS devices the Autostart step must be visible and each button should open
   a settings screen (or fall back to the App Details screen). This cannot be validated by
   unit tests and must be verified manually on a Xiaomi device as described in the PR.

 Manual verification checklist (for the reviewer on a Xiaomi-family device):
 1) Open the app, tap "Keep Perch running" from the main screen. Verify the Autostart step is shown.
 2) Tap the Battery button: the system "Ignore battery optimizations" screen should open, or the
    App Details settings if the former is not available.
 3) Tap the Autostart button: Xiaomi's Autostart management screen should open, or the App Details
    settings if the explicit MIUI activity is unavailable.
 4) Tap the Overlay button: the system overlay permission screen should open for Perch.

 Document the manual check in the PR if all steps behave as expected.
*/
package io.github.adhamjmohamed.perch

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SetupGuideActivity : AppCompatActivity() {

    private lateinit var batteryCheck: ImageView
    private lateinit var overlayCheck: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setup_guide)

        val batteryBtn = findViewById<Button>(R.id.btn_battery)
        val autostartBtn = findViewById<Button>(R.id.btn_autostart)
        val overlayBtn = findViewById<Button>(R.id.btn_overlay)

        batteryCheck = findViewById(R.id.check_battery)
        overlayCheck = findViewById(R.id.check_overlay)

        batteryBtn.setOnClickListener {
            val pkgUri = Uri.parse("package:$packageName")
            val candidates = listOf(
                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkgUri),
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri)
            )
            IntentLauncher.firstThatStarts(candidates) { intent ->
                try {
                    startActivity(intent)
                    true
                } catch (e: ActivityNotFoundException) {
                    false
                } catch (e: SecurityException) {
                    false
                }
            }
        }

        if (DeviceVendor.isXiaomiFamily(Build.MANUFACTURER)) {
            autostartBtn.visibility = View.VISIBLE
            autostartBtn.setOnClickListener {
                val candidates = listOf(
                    Intent().setClassName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
                )
                IntentLauncher.firstThatStarts(candidates) { intent ->
                    try {
                        startActivity(intent)
                        true
                    } catch (e: ActivityNotFoundException) {
                        false
                    } catch (e: SecurityException) {
                        false
                    }
                }
            }
        } else {
            autostartBtn.visibility = View.GONE
        }

        overlayBtn.setOnClickListener {
            val pkgUri = Uri.parse("package:$packageName")
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkgUri)
            IntentLauncher.firstThatStarts(listOf(intent)) { itn ->
                try {
                    startActivity(itn)
                    true
                } catch (e: ActivityNotFoundException) {
                    false
                } catch (e: SecurityException) {
                    false
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val pm = getSystemService(PowerManager::class.java)
        val isIgnored = pm?.isIgnoringBatteryOptimizations(packageName) == true
        batteryCheck.visibility = if (isIgnored) View.VISIBLE else View.INVISIBLE

        val canOverlay = Settings.canDrawOverlays(this)
        overlayCheck.visibility = if (canOverlay) View.VISIBLE else View.INVISIBLE
    }
}
