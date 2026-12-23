package app.dayglass

import app.dayglass.data.model.AppCategory
import app.dayglass.data.usage.RawUsageEvent
import app.dayglass.data.usage.UsageSessionAggregator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class UsageSessionAggregatorTest {

    private val zone = ZoneOffset.UTC
    private val day = LocalDate.of(2026, 12, 22)
    private val dayStart = day.atStartOfDay(zone).toInstant().toEpochMilli()

    private fun at(hour: Int, minute: Int): Long {
        return day.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()
    }

    @Test
    fun aggregatesPerAppSessionsHourlyBucketsAndBreaks() {
        val events = listOf(
            RawUsageEvent("com.instagram.android", at(8, 30), RawUsageEvent.KEYGUARD_HIDDEN),
            RawUsageEvent("com.instagram.android", at(8, 30), RawUsageEvent.ACTIVITY_RESUMED),
            // Session crosses 9:00 AM hour boundary (30m in 8h, 15m in 9h)
            RawUsageEvent("com.instagram.android", at(9, 15), RawUsageEvent.ACTIVITY_PAUSED),
            RawUsageEvent("com.android.systemui", at(9, 15), RawUsageEvent.ACTIVITY_RESUMED),
            // Screen off, then 2h break
            RawUsageEvent("com.android.systemui", at(9, 16), RawUsageEvent.SCREEN_NON_INTERACTIVE),
            RawUsageEvent("notion.id", at(11, 15), RawUsageEvent.KEYGUARD_HIDDEN),
            RawUsageEvent("notion.id", at(11, 15), RawUsageEvent.ACTIVITY_RESUMED),
            RawUsageEvent("notion.id", at(11, 45), RawUsageEvent.SCREEN_NON_INTERACTIVE)
        )

        val snapshot = UsageSessionAggregator.aggregateDay(
            date = day,
            events = events,
            dayStartMillis = dayStart,
            queryEndMillis = at(23, 0),
            zoneId = zone,
            excludedPackages = setOf("com.android.systemui"),
            labelProvider = { pkg -> if (pkg.contains("instagram")) "Instagram" else "Notion" },
            categoryProvider = { pkg -> if (pkg.contains("instagram")) AppCategory.SOCIAL else AppCategory.PRODUCTIVITY }
        )

        assertEquals(75, snapshot.totalMinutes)
        assertEquals(2, snapshot.unlockCount)
        assertEquals(2, snapshot.sessionCount)
        assertEquals(120, snapshot.longestBreakMinutes)
        assertEquals(8 * 60 + 30, snapshot.firstActiveMinuteOfDay)

        assertEquals(30, snapshot.hourlyMinutes[8])
        assertEquals(15, snapshot.hourlyMinutes[9])
        assertEquals(30, snapshot.hourlyMinutes[11])

        assertEquals(2, snapshot.apps.size)
        assertEquals("Instagram", snapshot.apps[0].appName)
        assertEquals(45, snapshot.apps[0].durationMinutes)
        assertEquals("Notion", snapshot.apps[1].appName)
        assertEquals(30, snapshot.apps[1].durationMinutes)
    }

    @Test
    fun clampsSessionsCrossingMidnightAndClosesOpenAppOnNextResume() {
        val prevMidnightSessionStart = day.minusDays(1).atTime(23, 40).atZone(zone).toInstant().toEpochMilli()
        val events = listOf(
            RawUsageEvent("com.google.android.youtube", prevMidnightSessionStart, RawUsageEvent.ACTIVITY_RESUMED),
            // Android skipped PAUSED for YouTube and directly resumed WhatsApp
            RawUsageEvent("com.whatsapp", at(0, 20), RawUsageEvent.ACTIVITY_RESUMED),
            RawUsageEvent("com.whatsapp", at(0, 35), RawUsageEvent.ACTIVITY_STOPPED)
        )

        val snapshot = UsageSessionAggregator.aggregateDay(
            date = day,
            events = events,
            dayStartMillis = dayStart,
            queryEndMillis = at(1, 0),
            zoneId = zone,
            excludedPackages = emptySet(),
            labelProvider = { it },
            categoryProvider = { AppCategory.OTHER }
        )

        assertEquals(35, snapshot.totalMinutes)
        assertEquals(35, snapshot.hourlyMinutes[0])
        assertNotNull(snapshot.firstActiveMinuteOfDay)
        assertEquals(0, snapshot.firstActiveMinuteOfDay)
    }
}
