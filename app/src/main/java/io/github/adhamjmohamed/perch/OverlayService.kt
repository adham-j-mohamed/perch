package io.github.adhamjmohamed.perch

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class OverlayService : Service() {

    companion object {
        const val CHANNEL_ID = "overlay"
        const val NOTIF_ID = 1

        const val ACTION_PAUSE = "io.github.adhamjmohamed.perch.action.PAUSE"
        const val ACTION_RESUME = "io.github.adhamjmohamed.perch.action.RESUME"
        const val ACTION_SETTINGS = "io.github.adhamjmohamed.perch.action.SETTINGS"
        const val ACTION_CLOSE = "io.github.adhamjmohamed.perch.action.CLOSE"
    }

    private var paused = false
    private var config: OverlayConfig = OverlayConfig.fromPrefs(emptyMap())
    private val prefs by lazy { androidx.preference.PreferenceManager.getDefaultSharedPreferences(this) }
    private val prefsListener = androidx.preference.SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
        // Rebuild config from all known keys whenever any preference changes
        val m = prefsToMap(sharedPreferences)
        config = OverlayConfig.fromPrefs(m)
        // Apply changes to the overlay view if any (omitted). For now update notification to reflect changes immediately.
        updateNotification()
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        // Initial read of preferences
        config = OverlayConfig.fromPrefs(prefsToMap(prefs))
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
        startForeground(NOTIF_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                paused = true
                updateNotification()
                // Hide overlay view: implementation omitted here
            }
            ACTION_RESUME -> {
                paused = false
                updateNotification()
                // Show overlay view: implementation omitted here
            }
            ACTION_CLOSE -> {
                stopSelf()
            }
            ACTION_SETTINGS -> {
                // Settings action handled via PendingIntent to activity; nothing here
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
        // Cleanup overlay view if any
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(CHANNEL_ID, getString(R.string.notification_channel_overlay), NotificationManager.IMPORTANCE_LOW)
            mgr.createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): Notification {
        val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val settingsIntent = Intent(this, SettingsActivity::class.java)
        val settingsPending = PendingIntent.getActivity(this, 0, settingsIntent, PendingIntent.FLAG_UPDATE_CURRENT or flagImmutable())

        val actionIntent = Intent(this, OverlayService::class.java)
        val pauseIntent = Intent(this, OverlayService::class.java).setAction(if (paused) ACTION_RESUME else ACTION_PAUSE)
        val pauseAction = PendingIntent.getService(this, 1, pauseIntent, PendingIntent.FLAG_UPDATE_CURRENT or flagImmutable())
        val settingsAction = PendingIntent.getActivity(this, 2, settingsIntent, PendingIntent.FLAG_UPDATE_CURRENT or flagImmutable())
        val closeAction = PendingIntent.getService(this, 3, Intent(this, OverlayService::class.java).setAction(ACTION_CLOSE), PendingIntent.FLAG_UPDATE_CURRENT or flagImmutable())

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(if (paused) getString(R.string.notification_resume) else getString(R.string.notification_pause))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .addAction(0, if (paused) getString(R.string.notification_resume) else getString(R.string.notification_pause), pauseAction)
            .addAction(0, getString(R.string.notification_settings), settingsAction)
            .addAction(0, getString(R.string.notification_close), closeAction)
            .setOngoing(true)

        return builder.build()
    }

    private fun updateNotification() {
        val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        mgr.notify(NOTIF_ID, buildNotification())
    }

    private fun prefsToMap(sharedPreferences: android.content.SharedPreferences): Map<String, Any?> {
        val keys = listOf("show_cpu", "show_gpu", "show_ram", "show_temp", "show_refresh_rate", "position", "interval_s", "start_on_boot")
        val m = mutableMapOf<String, Any?>()
        for (k in keys) {
            if (sharedPreferences.contains(k)) {
                m[k] = sharedPreferences.all[k]
            }
        }
        return m
    }

    private fun flagImmutable(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
    }
}
