package app.dayglass.data.usage

import app.dayglass.data.model.AppCategory
import app.dayglass.data.model.AppUsageEntry
import app.dayglass.data.model.DailyUsageSnapshot
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Pure Kotlin aggregator decoupled from Android framework classes so it is
 * fast, deterministic, and directly covered by JUnit tests.
 */
data class RawUsageEvent(
    val packageName: String,
    val timestampMillis: Long,
    val eventType: Int
) {
    companion object {
        // Matches android.app.usage.UsageEvents.Event constants
        const val ACTIVITY_RESUMED = 1          // Same as MOVE_TO_FOREGROUND
        const val ACTIVITY_PAUSED = 2           // Same as MOVE_TO_BACKGROUND
        const val SCREEN_INTERACTIVE = 15
        const val SCREEN_NON_INTERACTIVE = 16
        const val KEYGUARD_HIDDEN = 18
        const val ACTIVITY_STOPPED = 23
        const val DEVICE_SHUTDOWN = 26
    }
}

data class SessionInterval(
    val packageName: String,
    val startMillis: Long,
    val endMillis: Long
)

object UsageSessionAggregator {

    private const val MIN_MEANINGFUL_SESSION_MS = 1_000L
    private const val MAX_SINGLE_OPEN_SESSION_MS = 4 * 60 * 60 * 1_000L // 4h sanity guard

    fun aggregateDay(
        date: LocalDate,
        events: List<RawUsageEvent>,
        dayStartMillis: Long,
        queryEndMillis: Long,
        zoneId: ZoneId,
        excludedPackages: Set<String>,
        appLimitsMinutes: Map<String, Int> = emptyMap(),
        labelProvider: (String) -> String,
        categoryProvider: (String) -> AppCategory
    ): DailyUsageSnapshot {
        val sorted = events.sortedBy { it.timestampMillis }
        val openStarts = mutableMapOf<String, Long>()
        val rawIntervals = mutableListOf<SessionInterval>()

        var keyguardUnlocks = 0
        var screenInteractiveEvents = 0

        fun closeSession(pkg: String, endTime: Long) {
            val start = openStarts.remove(pkg) ?: return
            val clampedStart = start.coerceIn(dayStartMillis, queryEndMillis)
            val clampedEnd = endTime.coerceIn(dayStartMillis, queryEndMillis)
            val duration = (clampedEnd - clampedStart).coerceAtMost(MAX_SINGLE_OPEN_SESSION_MS)
            if (duration >= MIN_MEANINGFUL_SESSION_MS && pkg !in excludedPackages) {
                rawIntervals.add(SessionInterval(pkg, clampedStart, clampedStart + duration))
            }
        }

        fun closeAll(endTime: Long) {
            openStarts.keys.toList().forEach { closeSession(it, endTime) }
        }

        for (event in sorted) {
            when (event.eventType) {
                RawUsageEvent.KEYGUARD_HIDDEN -> {
                    if (event.timestampMillis in dayStartMillis..queryEndMillis) {
                        keyguardUnlocks++
                    }
                }
                RawUsageEvent.SCREEN_INTERACTIVE -> {
                    if (event.timestampMillis in dayStartMillis..queryEndMillis) {
                        screenInteractiveEvents++
                    }
                }
                RawUsageEvent.ACTIVITY_RESUMED -> {
                    if (event.packageName.isNotBlank() && event.packageName !in excludedPackages) {
                        // Close other active foreground app if Android omitted its PAUSED event
                        openStarts.keys.filter { it != event.packageName }.forEach { other ->
                            closeSession(other, event.timestampMillis)
                        }
                        if (event.packageName !in openStarts) {
                            openStarts[event.packageName] = event.timestampMillis
                        }
                    }
                }
                RawUsageEvent.ACTIVITY_PAUSED,
                RawUsageEvent.ACTIVITY_STOPPED -> {
                    closeSession(event.packageName, event.timestampMillis)
                }
                RawUsageEvent.SCREEN_NON_INTERACTIVE,
                RawUsageEvent.DEVICE_SHUTDOWN -> {
                    closeAll(event.timestampMillis)
                }
            }
        }

        // Any session still open right now gets closed at queryEndMillis
        closeAll(queryEndMillis)

        // Merge overlapping intervals across all apps to compute accurate global total & breaks
        val mergedGlobal = mergeIntervals(rawIntervals.map { it.startMillis to it.endMillis })
        val totalMillis = mergedGlobal.sumOf { it.second - it.first }

        // Group intervals per package (merging rapid internal transitions < 2s apart)
        val perAppIntervals = rawIntervals.groupBy { it.packageName }.mapValues { (_, list) ->
            mergeIntervals(list.map { it.startMillis to it.endMillis }, gapToleranceMs = 2_000L)
        }

        val apps = perAppIntervals.map { (pkg, intervals) ->
            val durationMs = intervals.sumOf { it.second - it.first }
            val lastUsed = intervals.maxOfOrNull { it.second } ?: dayStartMillis
            AppUsageEntry(
                packageName = pkg,
                appName = labelProvider(pkg),
                category = categoryProvider(pkg),
                durationMillis = durationMs,
                sessionCount = intervals.size,
                lastUsedMillis = lastUsed,
                dailyLimitMinutes = appLimitsMinutes[pkg]
            )
        }.filter { it.durationMillis >= 5_000L }
            .sortedByDescending { it.durationMillis }

        // Hourly buckets (milliseconds accumulated, converted to rounded minutes)
        val hourlyMillis = LongArray(24)
        for ((start, end) in mergedGlobal) {
            distributeIntoHourlyBuckets(start, end, zoneId, hourlyMillis)
        }
        val hourlyMinutes = hourlyMillis.map { (it / 60_000L).toInt() }

        // First active minute of the day
        val firstActiveMinute = mergedGlobal.firstOrNull()?.first?.let { ms ->
            val zoned = Instant.ofEpochMilli(ms).atZone(zoneId)
            zoned.hour * 60 + zoned.minute
        }

        // Longest screen-free break between sessions
        var longestBreakMillis = 0L
        for (i in 1 until mergedGlobal.size) {
            val gap = mergedGlobal[i].first - mergedGlobal[i - 1].second
            if (gap > longestBreakMillis) longestBreakMillis = gap
        }

        val unlocks = if (keyguardUnlocks > 0) keyguardUnlocks else screenInteractiveEvents

        return DailyUsageSnapshot(
            date = date,
            totalMillis = totalMillis,
            unlockCount = unlocks,
            sessionCount = mergedGlobal.size,
            longestBreakMinutes = (longestBreakMillis / 60_000L).toInt(),
            firstActiveMinuteOfDay = firstActiveMinute,
            hourlyMinutes = hourlyMinutes,
            apps = apps
        )
    }

    private fun mergeIntervals(
        intervals: List<Pair<Long, Long>>,
        gapToleranceMs: Long = 0L
    ): List<Pair<Long, Long>> {
        if (intervals.isEmpty()) return emptyList()
        val sorted = intervals.sortedBy { it.first }
        val result = mutableListOf<Pair<Long, Long>>()
        var (curStart, curEnd) = sorted[0]
        for (i in 1 until sorted.size) {
            val (nextStart, nextEnd) = sorted[i]
            if (nextStart <= curEnd + gapToleranceMs) {
                curEnd = maxOf(curEnd, nextEnd)
            } else {
                result.add(curStart to curEnd)
                curStart = nextStart
                curEnd = nextEnd
            }
        }
        result.add(curStart to curEnd)
        return result
    }

    private fun distributeIntoHourlyBuckets(
        startMillis: Long,
        endMillis: Long,
        zoneId: ZoneId,
        buckets: LongArray
    ) {
        var cursor = startMillis
        while (cursor < endMillis) {
            val zdt = Instant.ofEpochMilli(cursor).atZone(zoneId)
            val hour = zdt.hour
            val nextHourMillis = zdt
                .withMinute(0)
                .withSecond(0)
                .withNano(0)
                .plusHours(1)
                .toInstant()
                .toEpochMilli()
            val segmentEnd = minOf(endMillis, nextHourMillis)
            if (segmentEnd <= cursor) break
            buckets[hour] += (segmentEnd - cursor)
            cursor = segmentEnd
        }
    }
}
