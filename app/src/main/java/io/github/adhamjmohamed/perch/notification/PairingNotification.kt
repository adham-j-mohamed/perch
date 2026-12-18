package io.github.adhamjmohamed.perch.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import io.github.adhamjmohamed.perch.R

/**
 * Helper that builds and posts the pairing notification with a RemoteInput
 * so the user can enter a 6-digit pairing code directly from the notification.
 */
class PairingNotification(private val context: Context) {
    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "pairing"
        private const val REMOTE_INPUT_KEY = "pairing_code"

        /**
         * Parse a notification reply into a 6-digit pairing code, or return null.
         * Trims whitespace and rejects anything that is not exactly six ASCII digits.
         */
        fun parseReply(text: CharSequence?): String? {
            if (text == null) return null
            val s = text.toString().trim()
            return if (s.length == 6 && s.all { it in '0'..'9' }) s else null
        }
    }

    /**
     * Show the pairing request notification. If message is non-null it will be
     * used as the notification's content text (useful to indicate a previous
     * failure such as a wrong code).
     */
    fun showPairingRequest(message: String? = null) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create channel if necessary (safe to call repeatedly).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL_ID, CHANNEL_ID, NotificationManager.IMPORTANCE_HIGH)
            nm.createNotificationChannel(ch)
        }

        // Intent that the RemoteInput will be delivered to.
        val intent = Intent(context, PairingReceiver::class.java)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        val pi = PendingIntent.getBroadcast(context, 0, intent, flags)

        val remoteInput = RemoteInput.Builder(REMOTE_INPUT_KEY)
            .setLabel(context.getString(R.string.pairing_code_label))
            .build()

        val action = NotificationCompat.Action.Builder(0, context.getString(R.string.pairing_code_label), pi)
            .addRemoteInput(remoteInput)
            .build()

        val title = context.getString(R.string.pairing_code_label)
        val text = message ?: context.getString(R.string.pairing_code_label)

        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle(title)
            .setContentText(text)
            .addAction(action)
            .setAutoCancel(false)
            .setOngoing(false)
            .build()

        nm.notify(NOTIFICATION_ID, n)
    }

    fun showReconnectAction() {
        // Reserved for future use.
    }


}
