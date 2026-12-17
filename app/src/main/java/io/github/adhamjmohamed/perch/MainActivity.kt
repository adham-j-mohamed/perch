package io.github.adhamjmohamed.perch

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private val requestNotification = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        // no-op; service can be started afterwards
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val btn = Button(this).apply { text = "Start Overlay" }
        val btnKeep = Button(this).apply { text = getString(R.string.keep_perch_title) }
        layout.addView(btn)
        layout.addView(btnKeep)
        setContentView(layout)

        btn.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                // open overlay permission
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                startActivity(intent)
                return@setOnClickListener
            }
            // ask for notifications permission on Android 13+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    requestNotification.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            // start the service
            val svc = Intent(this, OverlayService::class.java)
            ContextCompat.startForegroundService(this, svc)
        }

        btnKeep.setOnClickListener {
            val intent = Intent(this, SetupGuideActivity::class.java)
            startActivity(intent)
        }
    }
}
