package app.dayglass

import app.dayglass.data.model.AppCategory
import app.dayglass.data.model.AppUsageEntry
import app.dayglass.domain.BudgetAlertLevel
import app.dayglass.domain.BudgetAlertTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BudgetAlertTrackerTest {

    private val today = LocalDate.of(2026, 12, 22)

    @Test
    fun triggers80And100PercentAlertsOnceAndRespectsSnooze() {
        val apps = listOf(
            AppUsageEntry("com.instagram.android", "Instagram", AppCategory.SOCIAL, 42L * 60_000L, 6, 0L, dailyLimitMinutes = 50),
            AppUsageEntry("com.google.android.youtube", "YouTube", AppCategory.VIDEO, 65L * 60_000L, 4, 0L, dailyLimitMinutes = 60),
            AppUsageEntry("notion.id", "Notion", AppCategory.PRODUCTIVITY, 90L * 60_000L, 3, 0L, dailyLimitMinutes = null)
        )

        val firstPass = BudgetAlertTracker.evaluate(
            date = today,
            apps = apps,
            alreadySentKeys = emptySet(),
            snoozedUntilMillis = emptyMap(),
            nowMillis = 10_000L,
            shieldEnabled = true
        )
        assertEquals(2, firstPass.size)
        assertEquals(BudgetAlertLevel.WARNING_80, firstPass[0].level)
        assertEquals(BudgetAlertLevel.LIMIT_100, firstPass[1].level)

        // Marking them sent suppresses duplicate notifications on the same day
        val sent = firstPass.map { BudgetAlertTracker.alertKey(today, it.packageName, it.level) }.toSet()
        val secondPass = BudgetAlertTracker.evaluate(
            date = today,
            apps = apps,
            alreadySentKeys = sent,
            snoozedUntilMillis = emptyMap(),
            nowMillis = 20_000L,
            shieldEnabled = true
        )
        assertTrue(secondPass.isEmpty())

        // Active snooze suppresses alert even if unsent
        val snoozedPass = BudgetAlertTracker.evaluate(
            date = today,
            apps = apps,
            alreadySentKeys = emptySet(),
            snoozedUntilMillis = mapOf(
                "com.instagram.android" to 50_000L,
                "com.google.android.youtube" to 50_000L
            ),
            nowMillis = 25_000L,
            shieldEnabled = true
        )
        assertTrue(snoozedPass.isEmpty())

        // Disabled shield suppresses all alerts
        val disabledPass = BudgetAlertTracker.evaluate(
            date = today,
            apps = apps,
            alreadySentKeys = emptySet(),
            snoozedUntilMillis = emptyMap(),
            nowMillis = 25_000L,
            shieldEnabled = false
        )
        assertTrue(disabledPass.isEmpty())
    }
}
