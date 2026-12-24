package app.awake

import android.app.Application
import app.awake.data.local.AwakeDatabase
import app.awake.data.local.PreferencesStore
import app.awake.data.usage.UsageTrackerRepository
import app.awake.notifications.NotificationHelper
import app.awake.notifications.ReportScheduler

class AwakeApplication : Application() {

    lateinit var database: AwakeDatabase
        private set
    lateinit var preferencesStore: PreferencesStore
        private set
    lateinit var repository: UsageTrackerRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AwakeDatabase(this)
        preferencesStore = PreferencesStore(this)
        repository = UsageTrackerRepository(this, database, preferencesStore)

        NotificationHelper.ensureChannel(this)
        val prefs = preferencesStore.current()
        ReportScheduler.scheduleDailyReport(
            context = this,
            hour = prefs.reportHour,
            minute = prefs.reportMinute,
            enabled = prefs.dailyReportEnabled
        )
        ReportScheduler.scheduleBudgetMonitor(
            context = this,
            enabled = prefs.focusShieldEnabled
        )
    }
}
