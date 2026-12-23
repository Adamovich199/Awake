package app.dayglass.notifications

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.dayglass.DayglassApplication

/**
 * Handles the "Snooze 15m" action on gentle app-budget pause notifications
 * without forcing the user to open the full app.
 */
class FocusShieldActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_SNOOZE_APP) {
            val pkg = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: return
            val app = context.applicationContext as? DayglassApplication ?: return
            val until = System.currentTimeMillis() + SNOOZE_DURATION_MS
            app.preferencesStore.snoozeAppUntil(pkg, until)
        }
    }

    companion object {
        const val ACTION_SNOOZE_APP = "app.dayglass.ACTION_SNOOZE_APP"
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
        private const val SNOOZE_DURATION_MS = 15 * 60 * 1_000L

        fun snoozePendingIntent(context: Context, packageName: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, FocusShieldActionReceiver::class.java).apply {
                action = ACTION_SNOOZE_APP
                putExtra(EXTRA_PACKAGE_NAME, packageName)
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
