package io.github.adhamjmohamed.perch

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.os.IBinder
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class OverlayService : Service() {

    companion object {
        const val CHANNEL_ID = "overlay"
        const val NOTIF_ID = 1

        const val ACTION_PAUSE = "io.github.adhamjmohamed.perch.action.PAUSE"
        const val ACTION_RESUME = "io.github.adhamjmohamed.perch.action.RESUME"
        const val ACTION_SETTINGS = "io.github.adhamjmohamed.perch.action.SETTINGS"
        const val ACTION_RECONNECT = "io.github.adhamjmohamed.perch.action.RECONNECT"
        const val ACTION_CLOSE = "io.github.adhamjmohamed.perch.action.CLOSE"
    }

    private val scope = CoroutineScope(Dispatchers.Default)
    private var updateJob: Job? = null
    private lateinit var wm: WindowManager
    private var tv: TextView? = null
    private var paused = false

    private var config: OverlayConfig = OverlayConfig.fromPrefs(emptyMap())
    private val prefs by lazy { androidx.preference.PreferenceManager.getDefaultSharedPreferences(this) }
    private val prefsListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, _ ->
        val m = prefsToMap(sharedPreferences)
        config = OverlayConfig.fromPrefs(m)
        updateNotification()
        // Update overlay placement and text
        applyPlacement()
        scope.launch { refreshOverlayText() }
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> stopUpdates()
                Intent.ACTION_SCREEN_ON -> startUpdates()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        try { registerReceiver(screenReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF)) } catch (_: Exception) {}
        try { registerReceiver(screenReceiver, IntentFilter(Intent.ACTION_SCREEN_ON)) } catch (_: Exception) {}

        // Initial read of preferences
        config = OverlayConfig.fromPrefs(prefsToMap(prefs))
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
        // Start foreground first on Android 14+ to avoid crashes
        startForegroundNotification()
        createOverlay()
    }

    private var windowParams: WindowManager.LayoutParams? = null

    private fun createOverlay() {
        tv = TextView(this).apply {
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#59000000"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.MONOSPACE
            setPadding(8, 0, 8, 0)
        }

        // Determine placement
        val placement = OverlayPlacement.of(config.position)

        val statusBarHeightRes = resources.getIdentifier("status_bar_height", "dimen", "android")
        val statusBarHeightPx = if (statusBarHeightRes != 0) resources.getDimensionPixelSize(statusBarHeightRes) else dpToPx(24)

        val params = WindowManager.LayoutParams().apply {
            type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
            format = PixelFormat.TRANSLUCENT
            flags = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            gravity = placement.gravity
            // x: offset from edge in px
            x = dpToPx(placement.xOffsetDp)
            y = 0
            width = WindowManager.LayoutParams.WRAP_CONTENT
            height = statusBarHeightPx
        }
        windowParams = params
        try {
            wm.addView(tv, params)
        } catch (_: Exception) {
        }
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                paused = true
                tv?.visibility = android.view.View.GONE
                updateNotification()
            }
            ACTION_RESUME -> {
                paused = false
                tv?.visibility = android.view.View.VISIBLE
                updateNotification()
            }
            ACTION_CLOSE -> {
                stopForeground(true)
                stopSelf()
            }
            ACTION_SETTINGS -> {
                // handled by pending intent
            }
            ACTION_RECONNECT -> {
                // User tapped Reconnect from the notification. For now update the
                // power state to OFF so overlays and other components can react.
                io.github.adhamjmohamed.perch.power.PowerStateHolder.state = io.github.adhamjmohamed.perch.power.PowerState.OFF
                updateNotification()
            }
            else -> {
                // normal start
            }
        }
        startForegroundNotification()
        startUpdates()
        return START_STICKY
    }

    private fun startForegroundNotification() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = CHANNEL_ID
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(channelId, getString(R.string.notification_channel_overlay), NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(ch)
        }
        val n: Notification = buildNotification()
        startForeground(NOTIF_ID, n)
    }

    override fun onDestroy() {
        try {
            tv?.let { wm.removeView(it) }
        } catch (_: Exception) {
        }
        try { unregisterReceiver(screenReceiver) } catch (_: Exception) {}
        stopUpdates()
        try { prefs.unregisterOnSharedPreferenceChangeListener(prefsListener) } catch (_: Exception) {}
        try { stopForeground(true) } catch (_: Exception) {}
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        val settingsIntent = Intent(this, SettingsActivity::class.java)
        val settingsAction = PendingIntent.getActivity(this, 2, settingsIntent, PendingIntent.FLAG_UPDATE_CURRENT or flagImmutable())

        val pauseIntent = Intent(this, OverlayService::class.java).setAction(if (paused) ACTION_RESUME else ACTION_PAUSE)
        val pauseAction = PendingIntent.getService(this, 1, pauseIntent, PendingIntent.FLAG_UPDATE_CURRENT or flagImmutable())
        val closeAction = PendingIntent.getService(this, 3, Intent(this, OverlayService::class.java).setAction(ACTION_CLOSE), PendingIntent.FLAG_UPDATE_CURRENT or flagImmutable())

        // Decide whether to show Reconnect instead of Settings. When Reconnect is shown
        // the content intent still opens SettingsActivity so users can reach settings.
        val prefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(this)
        val powerEnabled = prefs.getBoolean("power_enabled", false)
        val powerGranted = prefs.getBoolean("power_granted", false)
        val showReconnect = powerEnabled && powerGranted && (io.github.adhamjmohamed.perch.power.PowerStateHolder.state == io.github.adhamjmohamed.perch.power.PowerState.ERROR)

        val reconnectIntent = Intent(this, OverlayService::class.java).setAction("io.github.adhamjmohamed.perch.action.RECONNECT")
        val reconnectAction = PendingIntent.getService(this, 2, reconnectIntent, PendingIntent.FLAG_UPDATE_CURRENT or flagImmutable())

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(if (paused) getString(R.string.notification_resume) else getString(R.string.notification_pause))
            .setSmallIcon(R.drawable.ic_stat_perch)
            .addAction(0, if (paused) getString(R.string.notification_resume) else getString(R.string.notification_pause), pauseAction)
            .addAction(0, if (showReconnect) getString(R.string.notification_reconnect) else getString(R.string.notification_settings), if (showReconnect) reconnectAction else settingsAction)
            .addAction(0, getString(R.string.notification_close), closeAction)
            .setContentIntent(settingsAction)
            .setOngoing(true)

        return builder.build()
    }

    private fun updateNotification() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification())
    }

    private fun startUpdates() {
        if (updateJob?.isActive == true) return
        updateJob = scope.launch {
            while (true) {
                refreshOverlayText()
                delay((config.intervalS * 1000).toLong())
            }
        }
    }

    private suspend fun refreshOverlayText() {
        // Read metrics on background dispatcher
        var cpuGhz: Double? = null
        var gpuGhz: Double? = null
        var cpuPercent: Int? = null
        var gpuPercent: Int? = null

        if (io.github.adhamjmohamed.perch.power.PowerStateHolder.state == io.github.adhamjmohamed.perch.power.PowerState.CONNECTED) {
            try {
                val conn = io.github.adhamjmohamed.perch.power.AdbConnection(this)
                val shell = io.github.adhamjmohamed.perch.power.AdbShell(conn)
                val sampler = io.github.adhamjmohamed.perch.power.PowerSampler(shell)
                val sample = sampler.sample()
                cpuPercent = sample.cpuPercent
                gpuPercent = sample.gpuPercent
                cpuGhz = sample.cpuGhzFallback
                gpuGhz = sample.gpuGhzFallback
            } catch (_: Exception) {
                // Fall through to GHz-only readers below
            }
        }

        if (cpuGhz == null) cpuGhz = try { io.github.adhamjmohamed.perch.metrics.CpuFreqReader().read() } catch (_: Exception) { null }
        if (gpuGhz == null) gpuGhz = try { io.github.adhamjmohamed.perch.metrics.GpuFreqReader().read() } catch (_: Exception) { null }

        val ramPercent = try {
            val am = getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            io.github.adhamjmohamed.perch.metrics.RamReader.read(am)
        } catch (_: Exception) { null }
        val tempC = try { io.github.adhamjmohamed.perch.metrics.BatteryTempReader.read(this) } catch (_: Exception) { null }
        val refresh = try { wm.defaultDisplay?.refreshRate?.toDouble() } catch (_: Exception) { null }

        val metrics = Metrics(
            cpuGhz = cpuGhz,
            cpuPercent = cpuPercent,
            gpuGhz = gpuGhz,
            gpuPercent = gpuPercent,
            ramPercent = ramPercent,
            tempC = tempC,
            refreshRateHz = refresh
        )
        val parts = MetricsFormatter.format(metrics, config)
        val text = parts.joinToString(" · ")
        tv?.post { tv?.text = text }
    }

    private fun stopUpdates() {
        updateJob?.cancel()
        updateJob = null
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

    private fun applyPlacement() {
        val p = windowParams ?: return
        val placement = OverlayPlacement.of(config.position)
        p.gravity = placement.gravity
        p.x = dpToPx(placement.xOffsetDp)
        p.y = 0
        try {
            tv?.let { wm.updateViewLayout(it, p) }
        } catch (_: Exception) {
        }
    }

    private fun flagImmutable(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
    }
}
