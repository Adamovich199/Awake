package app.dayglass.domain

import app.dayglass.data.model.AppCategory
import app.dayglass.data.model.CategoryBreakdown
import app.dayglass.data.model.DailyReport
import app.dayglass.data.model.DailyUsageSnapshot
import app.dayglass.data.model.Formatters
import app.dayglass.data.model.RhythmArchetype
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Implements the Dayglass Daily Report Specification v1.0 identically to Swift's DailyReportEngine.
 */
object DailyReportGenerator {

    private val nightHoursPenalty = setOf(23, 0, 1, 2, 3, 4)
    private val nightHoursArchetype = setOf(22, 23, 0, 1, 2, 3, 4)

    fun generate(
        snapshot: DailyUsageSnapshot,
        dailyGoalMinutes: Int,
        previousDayTotalMinutes: Int?,
        streakDaysUnderGoal: Int
    ): DailyReport {
        val safeGoal = dailyGoalMinutes.coerceAtLeast(30)
        val totalMin = snapshot.totalMinutes

        // 1. Category aggregation
        val categoryTotals = mutableMapOf<AppCategory, Long>()
        snapshot.apps.forEach { app ->
            categoryTotals[app.category] = (categoryTotals[app.category] ?: 0L) + app.durationMillis
        }
        val appTotalMs = categoryTotals.values.sum().coerceAtLeast(1L)
        val categories = categoryTotals.entries
            .sortedByDescending { it.value }
            .map { (cat, ms) ->
                val mins = (ms / 60_000L).toInt()
                val pct = ((ms.toDouble() / appTotalMs.toDouble()) * 100.0).roundToInt()
                CategoryBreakdown(cat, mins, pct)
            }

        // 2. Focus Score (0..100)
        var score = 100.0
        val ratio = totalMin.toDouble() / safeGoal.toDouble()
        score += when {
            ratio <= 0.80 -> 5.0
            ratio <= 1.0 -> 0.0
            else -> -min(35.0, (ratio - 1.0) * 45.0)
        }

        // Category drain penalty
        val weightedDrainMinutes = categories.sumOf { it.durationMinutes * it.category.drainWeight }
        val weightedDrainShare = weightedDrainMinutes / totalMin.coerceAtLeast(1).toDouble()
        score -= min(15.0, weightedDrainShare * 18.0)

        // Pickup fragmentation penalty
        if (snapshot.unlockCount > 35) {
            score -= min(15.0, (snapshot.unlockCount - 35) * 0.25)
        }

        // Late-night usage penalty (11 PM - 5 AM)
        val nightMinutesPenalty = nightHoursPenalty.sumOf { snapshot.hourlyMinutes.getOrElse(it) { 0 } }
        val nightSharePenalty = nightMinutesPenalty.toDouble() / totalMin.coerceAtLeast(1).toDouble()
        score -= min(10.0, nightSharePenalty * 28.0)

        val focusScore = score.roundToInt().coerceIn(0, 100)

        // 3. Rhythm Archetype
        val nightMinutesArchetype = nightHoursArchetype.sumOf { snapshot.hourlyMinutes.getOrElse(it) { 0 } }
        val nightShareArchetype = nightMinutesArchetype.toDouble() / totalMin.coerceAtLeast(1).toDouble()
        val avgSessionMinutes = totalMin.toDouble() / snapshot.sessionCount.coerceAtLeast(1).toDouble()

        val archetype = when {
            nightShareArchetype >= 0.20 && totalMin >= 20 -> RhythmArchetype.NIGHT_OWL
            totalMin >= 60 && avgSessionMinutes >= 10.0 && snapshot.unlockCount <= 40 -> RhythmArchetype.DEEP_DIVER
            snapshot.unlockCount >= 75 -> RhythmArchetype.BUSY_SPARK
            totalMin > (safeGoal * 1.25) -> RhythmArchetype.DRIFT_DAY
            (snapshot.firstActiveMinuteOfDay ?: 0) >= 450 && focusScore >= 70 -> RhythmArchetype.DAWN_KEEPER
            focusScore >= 75 -> RhythmArchetype.STEADY_FLOW
            else -> RhythmArchetype.GENTLE_PAUSE
        }

        // 4. Peak hour
        val peakHour = snapshot.hourlyMinutes
            .withIndex()
            .maxByOrNull { it.value }
            ?.index ?: 20

        // 5. Delta & storytelling
        val delta = previousDayTotalMinutes?.let { totalMin - it }
        val headline = buildHeadline(archetype, totalMin, safeGoal)
        val narrative = buildNarrative(snapshot, delta)
        val tip = buildTip(archetype, snapshot, peakHour)

        return DailyReport(
            date = snapshot.date,
            platform = "android",
            totalMinutes = totalMin,
            dailyGoalMinutes = safeGoal,
            focusScore = focusScore,
            archetype = archetype,
            unlockCount = snapshot.unlockCount,
            sessionCount = snapshot.sessionCount,
            longestBreakMinutes = snapshot.longestBreakMinutes,
            firstActiveMinuteOfDay = snapshot.firstActiveMinuteOfDay,
            peakHour = peakHour,
            deltaFromPreviousMinutes = delta,
            streakDaysUnderGoal = streakDaysUnderGoal,
            hourlyMinutes = snapshot.hourlyMinutes,
            categories = categories,
            topApps = snapshot.apps.take(5),
            headline = headline,
            narrative = narrative,
            tip = tip
        )
    }

    private fun buildHeadline(archetype: RhythmArchetype, totalMin: Int, goalMin: Int): String {
        val diff = goalMin - totalMin
        return when {
            diff > 0 -> "${archetype.displayLabel} — ${Formatters.formatMinutes(diff)} beneath your goal."
            diff == 0 -> "${archetype.displayLabel} — right on your daily goal."
            else -> "${archetype.displayLabel} — ${Formatters.formatMinutes(-diff)} over your goal."
        }
    }

    private fun buildNarrative(snapshot: DailyUsageSnapshot, delta: Int?): String {
        val parts = mutableListOf<String>()
        if (delta != null) {
            when {
                delta < -5 -> parts.add("You spent ${Formatters.formatMinutes(-delta)} less on glass than yesterday")
                delta > 5 -> parts.add("You spent ${Formatters.formatMinutes(delta)} more on glass than yesterday")
                else -> parts.add("Your rhythm almost mirrored yesterday")
            }
        } else {
            parts.add("You gathered ${Formatters.formatMinutes(snapshot.totalMinutes)} across ${snapshot.apps.size} apps today")
        }

        snapshot.firstActiveMinuteOfDay?.let { first ->
            val sentenceJoin = if (delta != null) "and left your phone resting until ${Formatters.formatMinuteOfDay(first)}." else "starting at ${Formatters.formatMinuteOfDay(first)}."
            parts.add(sentenceJoin)
        }

        val firstSentence = parts.joinToString(" ")
        return if (snapshot.longestBreakMinutes >= 30) {
            "$firstSentence Your longest quiet stretch was ${Formatters.formatMinutes(snapshot.longestBreakMinutes)}."
        } else {
            firstSentence
        }
    }

    private fun buildTip(archetype: RhythmArchetype, snapshot: DailyUsageSnapshot, peakHour: Int): String {
        val topApp = snapshot.apps.firstOrNull()?.appName
        val peakLabel = Formatters.formatHourLabel(peakHour)
        return when (archetype) {
            RhythmArchetype.NIGHT_OWL ->
                "Your screen glow lingered late tonight. Docking your phone outside arm's reach 30 minutes before bed protects tomorrow's energy."
            RhythmArchetype.BUSY_SPARK ->
                "You unlocked ${snapshot.unlockCount} times today. Batching quick checks into hourly windows will make your mind feel noticeably quieter."
            RhythmArchetype.DRIFT_DAY ->
                if (topApp != null) "$topApp led the drift around $peakLabel. A gentle 45-minute app budget tomorrow could bring you straight back under goal."
                else "Your busiest wave hit around $peakLabel. Setting a 15-minute wind-down reminder can reclaim an hour tomorrow."
            RhythmArchetype.DEEP_DIVER ->
                "Beautiful focus stretches today. Try pairing a brief eyes-off break between long sessions to stay refreshed."
            RhythmArchetype.DAWN_KEEPER ->
                "Starting calmly after sunrise set the tone for your whole day. Keep guarding that first quiet hour."
            else ->
                if (topApp != null) "Your brightest peak hit around $peakLabel with $topApp. Keep a calm charging spot ready to lock in tomorrow's streak."
                else "Your brightest peak hit around $peakLabel. Keep honoring your quiet stretches tomorrow."
        }
    }
}
