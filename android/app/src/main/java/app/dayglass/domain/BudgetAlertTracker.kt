package app.dayglass.domain

import app.dayglass.data.model.AppUsageEntry
import java.time.LocalDate

enum class BudgetAlertLevel(val percent: Int) {
    WARNING_80(80),
    LIMIT_100(100)
}

data class PendingBudgetAlert(
    val packageName: String,
    val appName: String,
    val usedMinutes: Int,
    val limitMinutes: Int,
    val level: BudgetAlertLevel
)

/**
 * Pure Kotlin evaluator deciding which apps crossed their 80% warning or 100% daily budget
 * without repeating alerts already fired on the same calendar day (unless snooze expired).
 */
object BudgetAlertTracker {

    fun alertKey(date: LocalDate, packageName: String, level: BudgetAlertLevel): String {
        return "${date}|${packageName}|${level.percent}"
    }

    fun evaluate(
        date: LocalDate,
        apps: List<AppUsageEntry>,
        alreadySentKeys: Set<String>,
        snoozedUntilMillis: Map<String, Long>,
        nowMillis: Long,
        shieldEnabled: Boolean
    ): List<PendingBudgetAlert> {
        if (!shieldEnabled) return emptyList()

        val results = mutableListOf<PendingBudgetAlert>()
        for (app in apps) {
            val limit = app.dailyLimitMinutes ?: continue
            if (limit <= 0) continue

            val snoozeUntil = snoozedUntilMillis[app.packageName] ?: 0L
            if (nowMillis < snoozeUntil) continue

            val used = app.durationMinutes
            val ratio = used.toDouble() / limit.toDouble()
            val level = when {
                ratio >= 1.0 -> BudgetAlertLevel.LIMIT_100
                ratio >= 0.8 -> BudgetAlertLevel.WARNING_80
                else -> null
            } ?: continue

            val key = alertKey(date, app.packageName, level)
            if (key !in alreadySentKeys) {
                results.add(
                    PendingBudgetAlert(
                        packageName = app.packageName,
                        appName = app.appName,
                        usedMinutes = used,
                        limitMinutes = limit,
                        level = level
                    )
                )
            }
        }
        return results
    }
}
