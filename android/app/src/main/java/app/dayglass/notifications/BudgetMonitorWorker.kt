package app.dayglass.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import app.dayglass.DayglassApplication
import app.dayglass.data.usage.UsageAccessHelper
import app.dayglass.domain.BudgetAlertTracker
import app.dayglass.widget.DayglassWidgetProvider
import java.time.LocalDate

/**
 * Battery-friendly periodic background worker (every 15 min) that:
 * 1. Refreshes today's Dayglass report & home screen widget snapshot
 * 2. Fires gentle Focus Shield pause notifications for apps crossing 80% or 100% of their daily budget
 */
class BudgetMonitorWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as DayglassApplication
        if (!UsageAccessHelper.hasUsageStatsPermission(applicationContext)) {
            return Result.success()
        }

        return try {
            val (snapshot, report) = app.repository.syncAndBuildReport()
            val prefs = app.preferencesStore.current()

            // Evaluate Focus Shield budget alerts
            val pending = BudgetAlertTracker.evaluate(
                date = LocalDate.now(),
                apps = snapshot.apps,
                alreadySentKeys = app.preferencesStore.getSentBudgetAlertKeys(),
                snoozedUntilMillis = app.preferencesStore.getSnoozedUntilMap(),
                nowMillis = System.currentTimeMillis(),
                shieldEnabled = prefs.focusShieldEnabled
            )
            pending.forEach { alert ->
                NotificationHelper.showBudgetPauseAlert(applicationContext, alert)
                app.preferencesStore.markBudgetAlertSent(
                    BudgetAlertTracker.alertKey(LocalDate.now(), alert.packageName, alert.level)
                )
            }

            // Refresh Android home screen widget with fresh metrics
            DayglassWidgetProvider.updateAllWidgets(applicationContext, report)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
