package app.dayglass

import android.app.Application
import app.dayglass.data.local.DayglassDatabase
import app.dayglass.data.local.PreferencesStore
import app.dayglass.data.usage.UsageTrackerRepository
import app.dayglass.notifications.NotificationHelper
import app.dayglass.notifications.ReportScheduler

class DayglassApplication : Application() {

    lateinit var database: DayglassDatabase
        private set
    lateinit var preferencesStore: PreferencesStore
        private set
    lateinit var repository: UsageTrackerRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = DayglassDatabase(this)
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
