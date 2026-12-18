package io.github.adhamjmohamed.perch.notification

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import io.github.adhamjmohamed.perch.R
import io.github.adhamjmohamed.perch.power.AdbConnection

/**
 * Receiver that handles notification replies for pairing codes.
 *
 * Behaviour:
 * - If the reply is not a six-digit code, do not attempt pairing and update
 *   the notification to inform the user.
 * - If the reply is six digits, attempt to pair via AdbConnection and update
 *   the notification with the result. A failed pair keeps the user able to retry.
 */
class PairingReceiver : BroadcastReceiver() {
    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "pairing"
        private const val REMOTE_INPUT_KEY = "pairing_code"
    }

    override fun onReceive(context: Context, intent: Intent) {
        // Offload pairing work from the BroadcastReceiver main thread to avoid ANRs.
        val pendingResult = goAsync()
        Thread {
            try {
                val results = RemoteInput.getResultsFromIntent(intent)
                val reply = results?.getCharSequence(REMOTE_INPUT_KEY)
                val code = PairingNotification.parseReply(reply)

                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

                if (code == null) {
                    // Invalid input: inform the user and do not attempt pairing.
                    val n = NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.stat_notify_error)
                        .setContentTitle(context.getString(R.string.pairing_invalid_code))
                        .setContentText(context.getString(R.string.pairing_invalid_code))
                        .setAutoCancel(true)
                        .build()
                    nm.notify(NOTIFICATION_ID, n)
                    return@Thread
                }

                // Attempt pairing using the placeholder AdbConnection. The real flow will
                // discover the pairing port via NSD; this simplified path focuses on
                // handling success/failure and notification updates.
                val adb = AdbConnection(context)
                adb.ensureKeyPair()
                val paired = try {
                    adb.pair(0, code)
                } catch (e: Exception) {
                    false
                }

                if (!paired) {
                    // Re-show the pairing request so the user can try again from the
                    // notification (RemoteInput action will be present).
                    PairingNotification(context).showPairingRequest(context.getString(R.string.pairing_wrong_code))
                    return@Thread
                }

                val connected = try {
                    adb.connect()
                } catch (e: Exception) {
                    false
                }

                if (!connected) {
                    // Connection failed after a successful pair step: allow retry.
                    PairingNotification(context).showPairingRequest(context.getString(R.string.pairing_wrong_code))
                    return@Thread
                }

                val n = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.stat_notify_sync)
                    .setContentTitle(context.getString(R.string.pairing_success))
                    .setAutoCancel(true)
                    .build()
                nm.notify(NOTIFICATION_ID, n)
            } finally {
                pendingResult.finish()
            }
        }.start()
    }
}
