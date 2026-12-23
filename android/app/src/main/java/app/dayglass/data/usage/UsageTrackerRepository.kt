package app.dayglass.data.usage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import app.dayglass.data.local.DayglassDatabase
import app.dayglass.data.local.PreferencesStore
import app.dayglass.data.model.AppCategory
import app.dayglass.data.model.DailyReport
import app.dayglass.data.model.DailyUsageSnapshot
import app.dayglass.domain.DailyReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap

class UsageTrackerRepository(
    private val context: Context,
    private val database: DayglassDatabase,
    private val preferencesStore: PreferencesStore
) {
    private val labelCache = ConcurrentHashMap<String, String>()
    private val categoryCache = ConcurrentHashMap<String, AppCategory>()

    private fun defaultExcludedPackages(): Set<String> = setOf(
        context.packageName,
        "com.android.systemui",
        "android"
    )

    suspend fun loadDaySnapshot(date: LocalDate): DailyUsageSnapshot = withContext(Dispatchers.IO) {
        val zone = ZoneId.systemDefault()
        val dayStartMillis = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val endOfDayMillis = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val now = System.currentTimeMillis()
        val queryEnd = if (date == LocalDate.now(zone)) minOf(now, endOfDayMillis) else endOfDayMillis

        // Look back 2 hours so sessions that began before midnight are captured accurately
        val lookbackStart = dayStartMillis - 2 * 60 * 60 * 1_000L

        val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val rawEvents = mutableListOf<RawUsageEvent>()
        val usageEvents = manager.queryEvents(lookbackStart, queryEnd)
        val scratch = UsageEvents.Event()
        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(scratch)
            rawEvents.add(
                RawUsageEvent(
                    packageName = scratch.packageName ?: "",
                    timestampMillis = scratch.timeStamp,
                    eventType = scratch.eventType
                )
            )
        }

        val prefs = preferencesStore.current()
        val excluded = defaultExcludedPackages() + prefs.excludedPackages
        val pm = context.packageManager

        UsageSessionAggregator.aggregateDay(
            date = date,
            events = rawEvents,
            dayStartMillis = dayStartMillis,
            queryEndMillis = queryEnd,
            zoneId = zone,
            excludedPackages = excluded,
            appLimitsMinutes = prefs.appLimitsMinutes,
            labelProvider = { pkg ->
                labelCache.getOrPut(pkg) { AppCategoryResolver.resolveAppLabel(pm, pkg) }
            },
            categoryProvider = { pkg ->
                categoryCache.getOrPut(pkg) { AppCategoryResolver.resolveCategory(pm, pkg) }
            }
        )
    }

    suspend fun syncAndBuildReport(date: LocalDate = LocalDate.now()): Pair<DailyUsageSnapshot, DailyReport> =
        withContext(Dispatchers.IO) {
            val prefs = preferencesStore.current()
            val snapshot = loadDaySnapshot(date)
            val yesterday = database.getReport(date.minusDays(1))
                ?: runCatching {
                    val prevSnap = loadDaySnapshot(date.minusDays(1))
                    if (prevSnap.totalMinutes > 0) {
                        val prevReport = DailyReportGenerator.generate(
                            snapshot = prevSnap,
                            dailyGoalMinutes = prefs.dailyGoalMinutes,
                            previousDayTotalMinutes = null,
                            streakDaysUnderGoal = if (prevSnap.totalMinutes <= prefs.dailyGoalMinutes) 1 else 0
                        )
                        database.upsertReport(prevReport)
                        prevReport
                    } else null
                }.getOrNull()

            val streak = database.computeStreakUnderGoal(
                today = date,
                todayTotalMinutes = snapshot.totalMinutes,
                goalMinutes = prefs.dailyGoalMinutes
            )

            val report = DailyReportGenerator.generate(
                snapshot = snapshot,
                dailyGoalMinutes = prefs.dailyGoalMinutes,
                previousDayTotalMinutes = yesterday?.totalMinutes,
                streakDaysUnderGoal = streak
            )
            database.upsertReport(report)
            snapshot to report
        }

    suspend fun loadHistory(limit: Int = 7): List<DailyReport> = withContext(Dispatchers.IO) {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        // Ensure recent 7 days are populated on first launch if usage access exists
        val existingDates = database.getRecentReports(limit = 30).map { it.date }.toSet()
        if (UsageAccessHelper.hasUsageStatsPermission(context)) {
            val prefs = preferencesStore.current()
            for (offset in (limit - 1) downTo 1) {
                val d = today.minusDays(offset.toLong())
                if (d !in existingDates) {
                    val snap = loadDaySnapshot(d)
                    if (snap.totalMinutes > 0) {
                        val prev = database.getReport(d.minusDays(1))?.totalMinutes
                        val report = DailyReportGenerator.generate(
                            snapshot = snap,
                            dailyGoalMinutes = prefs.dailyGoalMinutes,
                            previousDayTotalMinutes = prev,
                            streakDaysUnderGoal = 0
                        )
                        database.upsertReport(report)
                    }
                }
            }
        }
        database.getRecentReports(limit = limit)
    }
}
