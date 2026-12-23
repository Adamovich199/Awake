package app.dayglass.data.model

import java.time.LocalDate

enum class AppCategory(
    val displayLabel: String,
    val hexColor: Long,
    val drainWeight: Double
) {
    SOCIAL("Social", 0xFFFF7E6BL, 1.0),
    VIDEO("Video & Media", 0xFFF5A65BL, 0.9),
    GAMES("Games", 0xFFF06A78L, 1.0),
    MESSAGING("Messaging", 0xFF9B8CFFL, 0.45),
    PRODUCTIVITY("Productivity", 0xFF68C7A0L, 0.0),
    READING("Reading & News", 0xFF64B5F6L, 0.1),
    UTILITIES("Utilities", 0xFF7E8799L, 0.15),
    OTHER("Other", 0xFF9C9FA9L, 0.5)
}

enum class RhythmArchetype(
    val displayLabel: String,
    val subtitle: String,
    val accentHex: Long
) {
    DAWN_KEEPER("Dawn Keeper", "Calm morning, guarded attention.", 0xFF68C7A0L),
    DEEP_DIVER("Deep Diver", "Few pickups, long intentional stretches.", 0xFF64B5F6L),
    STEADY_FLOW("Steady Flow", "Balanced screen rhythm all day.", 0xFFF5A65BL),
    BUSY_SPARK("Busy Spark", "Frequent quick checks broke your flow.", 0xFFFF7E6BL),
    NIGHT_OWL("Night Owl", "Late-night glow pulled focus past bedtime.", 0xFF9B8CFFL),
    DRIFT_DAY("Drift Day", "Screen time drifted well beyond your goal.", 0xFFF06A78L),
    GENTLE_PAUSE("Gentle Pause", "A mixed day with clear room to breathe.", 0xFF9C9FA9L)
}

data class AppUsageEntry(
    val packageName: String,
    val appName: String,
    val category: AppCategory,
    val durationMillis: Long,
    val sessionCount: Int,
    val lastUsedMillis: Long,
    val dailyLimitMinutes: Int? = null
) {
    val durationMinutes: Int get() = (durationMillis / 60_000L).toInt()
}

data class CategoryBreakdown(
    val category: AppCategory,
    val durationMinutes: Int,
    val percentage: Int
)

data class DailyUsageSnapshot(
    val date: LocalDate,
    val totalMillis: Long,
    val unlockCount: Int,
    val sessionCount: Int,
    val longestBreakMinutes: Int,
    val firstActiveMinuteOfDay: Int?,
    val hourlyMinutes: List<Int>,
    val apps: List<AppUsageEntry>
) {
    val totalMinutes: Int get() = (totalMillis / 60_000L).toInt()
}

data class DailyReport(
    val date: LocalDate,
    val platform: String = "android",
    val totalMinutes: Int,
    val dailyGoalMinutes: Int,
    val focusScore: Int,
    val archetype: RhythmArchetype,
    val unlockCount: Int,
    val sessionCount: Int,
    val longestBreakMinutes: Int,
    val firstActiveMinuteOfDay: Int?,
    val peakHour: Int,
    val deltaFromPreviousMinutes: Int?,
    val streakDaysUnderGoal: Int,
    val hourlyMinutes: List<Int>,
    val categories: List<CategoryBreakdown>,
    val topApps: List<AppUsageEntry>,
    val headline: String,
    val narrative: String,
    val tip: String
)

data class UserPreferences(
    val dailyGoalMinutes: Int = 240,
    val reportHour: Int = 21,
    val reportMinute: Int = 0,
    val dailyReportEnabled: Boolean = true,
    val focusShieldEnabled: Boolean = true,
    val excludedPackages: Set<String> = emptySet(),
    val appLimitsMinutes: Map<String, Int> = emptyMap()
)

object Formatters {
    fun formatMinutes(minutes: Int): String {
        val safe = minutes.coerceAtLeast(0)
        val h = safe / 60
        val m = safe % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    fun formatMinuteOfDay(minuteOfDay: Int?): String {
        if (minuteOfDay == null) return "—"
        val clamped = minuteOfDay.coerceIn(0, 1439)
        val hour24 = clamped / 60
        val minute = clamped % 60
        val suffix = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "%d:%02d %s".format(hour12, minute, suffix)
    }

    fun formatHourLabel(hour24: Int): String {
        val h = hour24.coerceIn(0, 23)
        return when (h) {
            0 -> "12 AM"
            12 -> "12 PM"
            in 1..11 -> "$h AM"
            else -> "${h - 12} PM"
        }
    }
}
