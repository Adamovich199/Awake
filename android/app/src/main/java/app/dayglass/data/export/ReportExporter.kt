package app.dayglass.data.export

import app.dayglass.data.model.DailyReport
import app.dayglass.data.model.Formatters
import org.json.JSONArray
import org.json.JSONObject

object ReportExporter {

    fun toShareText(report: DailyReport): String {
        val topLines = report.topApps.take(3).mapIndexed { idx, app ->
            "${idx + 1}. ${app.appName} — ${Formatters.formatMinutes(app.durationMinutes)}"
        }.joinToString("\n")

        return buildString {
            appendLine("Dayglass · ${report.date}")
            appendLine("Score: ${report.focusScore}/100 · ${report.archetype.displayLabel}")
            appendLine("Screen Time: ${Formatters.formatMinutes(report.totalMinutes)} / ${Formatters.formatMinutes(report.dailyGoalMinutes)} goal")
            appendLine("Pickups: ${report.unlockCount} · Longest Break: ${Formatters.formatMinutes(report.longestBreakMinutes)}")
            if (topLines.isNotBlank()) {
                appendLine()
                appendLine("Top Apps:")
                appendLine(topLines)
            }
            appendLine()
            appendLine(report.narrative)
            appendLine()
            append("Tip: ${report.tip}")
        }
    }

    fun toJson(report: DailyReport): String {
        return JSONObject().apply {
            put("date", report.date.toString())
            put("platform", report.platform)
            put("totalMinutes", report.totalMinutes)
            put("dailyGoalMinutes", report.dailyGoalMinutes)
            put("focusScore", report.focusScore)
            put("archetype", report.archetype.name)
            put("archetypeLabel", report.archetype.displayLabel)
            put("unlockCount", report.unlockCount)
            put("sessionCount", report.sessionCount)
            put("longestBreakMinutes", report.longestBreakMinutes)
            put("firstActiveMinute", report.firstActiveMinuteOfDay ?: JSONObject.NULL)
            put("peakHour", report.peakHour)
            put("deltaFromPreviousMinutes", report.deltaFromPreviousMinutes ?: JSONObject.NULL)
            put("streakDaysUnderGoal", report.streakDaysUnderGoal)
            put("hourlyMinutes", JSONArray(report.hourlyMinutes))
            put("categories", JSONArray().apply {
                report.categories.forEach {
                    put(
                        JSONObject()
                            .put("category", it.category.name)
                            .put("label", it.category.displayLabel)
                            .put("minutes", it.durationMinutes)
                            .put("percentage", it.percentage)
                    )
                }
            })
            put("topApps", JSONArray().apply {
                report.topApps.forEach {
                    put(
                        JSONObject()
                            .put("id", it.packageName)
                            .put("name", it.appName)
                            .put("category", it.category.name)
                            .put("minutes", it.durationMinutes)
                            .put("sessions", it.sessionCount)
                    )
                }
            })
            put("headline", report.headline)
            put("narrative", report.narrative)
            put("tip", report.tip)
        }.toString(2)
    }

    fun toCsv(reports: List<DailyReport>): String {
        val header = "date,total_minutes,goal_minutes,focus_score,archetype,unlocks,sessions,longest_break_minutes,peak_hour"
        val rows = reports.sortedBy { it.date }.map {
            "${it.date},${it.totalMinutes},${it.dailyGoalMinutes},${it.focusScore},${it.archetype.name},${it.unlockCount},${it.sessionCount},${it.longestBreakMinutes},${it.peakHour}"
        }
        return (listOf(header) + rows).joinToString("\n")
    }
}
