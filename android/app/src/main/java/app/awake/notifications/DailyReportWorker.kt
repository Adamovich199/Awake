package app.awake.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import app.awake.AwakeApplication
import app.awake.data.usage.UsageAccessHelper

class DailyReportWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as AwakeApplication
        if (!app.preferencesStore.current().dailyReportEnabled) {
            return Result.success()
        }
        if (!UsageAccessHelper.hasUsageStatsPermission(applicationContext)) {
            return Result.success()
        }

        return try {
            val (_, report) = app.repository.syncAndBuildReport()
            NotificationHelper.showDailyReport(applicationContext, report)
            // Reschedule precisely for tomorrow's chosen report hour/minute
            val prefs = app.preferencesStore.current()
            ReportScheduler.scheduleDailyReport(
                context = applicationContext,
                hour = prefs.reportHour,
                minute = prefs.reportMinute,
                enabled = prefs.dailyReportEnabled
            )
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
