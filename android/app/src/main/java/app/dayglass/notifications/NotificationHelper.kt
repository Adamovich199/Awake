package app.dayglass.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.dayglass.MainActivity
import app.dayglass.R
import app.dayglass.data.model.DailyReport
import app.dayglass.data.model.Formatters
import app.dayglass.domain.BudgetAlertLevel
import app.dayglass.domain.PendingBudgetAlert

object NotificationHelper {

    const val CHANNEL_ID = "dayglass_daily_reports"
    const val BUDGET_CHANNEL_ID = "dayglass_budget_alerts"
    private const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val reportChannel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }
            val budgetChannel = NotificationChannel(
                BUDGET_CHANNEL_ID,
                "Focus Shield Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Gentle pause nudges when an app nears or reaches its daily budget."
            }
            manager.createNotificationChannel(reportChannel)
            manager.createNotificationChannel(budgetChannel)
        }
    }

    private fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    fun showDailyReport(context: Context, report: DailyReport) {
        ensureChannel(context)
        if (!canPostNotifications(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", "report")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "${report.archetype.displayLabel} · ${Formatters.formatMinutes(report.totalMinutes)}"
        val summary = "Score ${report.focusScore}/100 · ${report.narrative}"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(report.headline)
            .setStyle(NotificationCompat.BigTextStyle().bigText(summary))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    fun showBudgetPauseAlert(context: Context, alert: PendingBudgetAlert) {
        ensureChannel(context)
        if (!canPostNotifications(context)) return

        val notifId = 2000 + (alert.packageName.hashCode() and 0x7FFF)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", "apps")
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (alert.level == BudgetAlertLevel.LIMIT_100) {
            "Pause check · ${alert.appName} limit reached"
        } else {
            "Heads-up · ${alert.appName} at 80%"
        }
        val body = "${Formatters.formatMinutes(alert.usedMinutes)} used of your ${Formatters.formatMinutes(alert.limitMinutes)} daily budget. Take a quiet breath or snooze 15m."

        val notification = NotificationCompat.Builder(context, BUDGET_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(contentIntent)
            .addAction(
                0,
                "Snooze 15m",
                FocusShieldActionReceiver.snoozePendingIntent(context, alert.packageName, notifId)
            )
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }
}
