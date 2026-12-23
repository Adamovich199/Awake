package app.dayglass

import app.dayglass.data.model.AppCategory
import app.dayglass.data.model.AppUsageEntry
import app.dayglass.data.model.DailyUsageSnapshot
import app.dayglass.data.model.RhythmArchetype
import app.dayglass.domain.DailyReportGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyReportGeneratorTest {

    private val day = LocalDate.of(2026, 12, 22)

    @Test
    fun generatesSteadyFlowUnderGoalWithAccurateDelta() {
        val hourly = MutableList(24) { 0 }.apply {
            this[9] = 20
            this[13] = 25
            this[18] = 35
            this[20] = 40
        }
        val apps = listOf(
            AppUsageEntry("notion.id", "Notion", AppCategory.PRODUCTIVITY, 60L * 60_000L, 4, 0L),
            AppUsageEntry("com.instagram.android", "Instagram", AppCategory.SOCIAL, 35L * 60_000L, 8, 0L),
            AppUsageEntry("com.whatsapp", "WhatsApp", AppCategory.MESSAGING, 25L * 60_000L, 6, 0L)
        )
        val snapshot = DailyUsageSnapshot(
            date = day,
            totalMillis = 120L * 60_000L,
            unlockCount = 28,
            sessionCount = 18,
            longestBreakMinutes = 140,
            firstActiveMinuteOfDay = 9 * 60,
            hourlyMinutes = hourly,
            apps = apps
        )

        val report = DailyReportGenerator.generate(
            snapshot = snapshot,
            dailyGoalMinutes = 240,
            previousDayTotalMinutes = 160,
            streakDaysUnderGoal = 5
        )

        assertEquals(-40, report.deltaFromPreviousMinutes)
        assertEquals(20, report.peakHour)
        assertEquals(5, report.streakDaysUnderGoal)
        assertTrue(report.focusScore >= 85)
        assertEquals(RhythmArchetype.DAWN_KEEPER, report.archetype)
        assertTrue(report.narrative.contains("40m less"))
    }

    @Test
    fun detectsNightOwlArchetypeAndAppliesNightPenalty() {
        val hourly = MutableList(24) { 0 }.apply {
            this[14] = 40
            this[22] = 30
            this[23] = 45
            this[0] = 25
        }
        val apps = listOf(
            AppUsageEntry("com.zhiliaoapp.musically", "TikTok", AppCategory.SOCIAL, 140L * 60_000L, 12, 0L)
        )
        val snapshot = DailyUsageSnapshot(
            date = day,
            totalMillis = 140L * 60_000L,
            unlockCount = 42,
            sessionCount = 14,
            longestBreakMinutes = 60,
            firstActiveMinuteOfDay = 14 * 60,
            hourlyMinutes = hourly,
            apps = apps
        )

        val report = DailyReportGenerator.generate(
            snapshot = snapshot,
            dailyGoalMinutes = 120,
            previousDayTotalMinutes = null,
            streakDaysUnderGoal = 0
        )

        assertEquals(RhythmArchetype.NIGHT_OWL, report.archetype)
        assertTrue(report.focusScore < 80)
    }

    @Test
    fun detectsBusySparkWhenUnlockCountHigh() {
        val hourly = MutableList(24) { 0 }.apply { this[12] = 90 }
        val apps = listOf(
            AppUsageEntry("com.whatsapp", "WhatsApp", AppCategory.MESSAGING, 90L * 60_000L, 85, 0L)
        )
        val snapshot = DailyUsageSnapshot(
            date = day,
            totalMillis = 90L * 60_000L,
            unlockCount = 92,
            sessionCount = 85,
            longestBreakMinutes = 25,
            firstActiveMinuteOfDay = 7 * 60,
            hourlyMinutes = hourly,
            apps = apps
        )

        val report = DailyReportGenerator.generate(
            snapshot = snapshot,
            dailyGoalMinutes = 240,
            previousDayTotalMinutes = 90,
            streakDaysUnderGoal = 2
        )

        assertEquals(RhythmArchetype.BUSY_SPARK, report.archetype)
    }
}
