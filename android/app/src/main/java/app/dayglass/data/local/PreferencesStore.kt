package app.dayglass.data.local

import android.content.Context
import app.dayglass.data.model.FocusSessionState
import app.dayglass.data.model.UserPreferences
import app.dayglass.data.model.WidgetSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

class PreferencesStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(read())
    val state: StateFlow<UserPreferences> = _state.asStateFlow()

    fun current(): UserPreferences = _state.value

    fun updateGoalMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(60, 720)
        prefs.edit().putInt(KEY_GOAL_MINUTES, clamped).apply()
        _state.value = read()
    }

    fun updateReportTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt(KEY_REPORT_HOUR, hour.coerceIn(0, 23))
            .putInt(KEY_REPORT_MINUTE, minute.coerceIn(0, 59))
            .apply()
        _state.value = read()
    }

    fun setDailyReportEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REPORT_ENABLED, enabled).apply()
        _state.value = read()
    }

    fun setFocusShieldEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_FOCUS_SHIELD_ENABLED, enabled).apply()
        _state.value = read()
    }

    fun toggleExcludedPackage(packageName: String) {
        val updated = current().excludedPackages.toMutableSet()
        if (!updated.add(packageName)) {
            updated.remove(packageName)
        }
        prefs.edit().putStringSet(KEY_EXCLUDED_PACKAGES, updated).apply()
        _state.value = read()
    }

    fun setAppLimit(packageName: String, limitMinutes: Int?) {
        val map = current().appLimitsMinutes.toMutableMap()
        if (limitMinutes == null || limitMinutes <= 0) {
            map.remove(packageName)
        } else {
            map[packageName] = limitMinutes.coerceIn(5, 360)
        }
        val json = JSONObject()
        map.forEach { (k, v) -> json.put(k, v) }
        prefs.edit().putString(KEY_APP_LIMITS, json.toString()).apply()
        _state.value = read()
    }

    fun getSentBudgetAlertKeys(): Set<String> {
        return prefs.getStringSet(KEY_SENT_ALERTS, emptySet())?.toSet() ?: emptySet()
    }

    fun markBudgetAlertSent(key: String) {
        val updated = getSentBudgetAlertKeys().toMutableSet()
        updated.add(key)
        // Retain only recent entries to keep SharedPreferences tiny
        val trimmed = if (updated.size > 80) updated.toList().takeLast(80).toSet() else updated
        prefs.edit().putStringSet(KEY_SENT_ALERTS, trimmed).apply()
    }

    fun getSnoozedUntilMap(): Map<String, Long> {
        val raw = prefs.getString(KEY_SNOOZED_UNTIL, "{}") ?: "{}"
        val map = mutableMapOf<String, Long>()
        runCatching {
            val obj = JSONObject(raw)
            obj.keys().forEach { k -> map[k] = obj.optLong(k, 0L) }
        }
        return map
    }

    fun snoozeAppUntil(packageName: String, untilMillis: Long) {
        val map = getSnoozedUntilMap().toMutableMap()
        map[packageName] = untilMillis
        val json = JSONObject()
        map.forEach { (k, v) -> json.put(k, v) }
        prefs.edit().putString(KEY_SNOOZED_UNTIL, json.toString()).apply()
    }

    fun getFocusSession(): FocusSessionState {
        val active = prefs.getBoolean(KEY_FOCUS_ACTIVE, false)
        val endsAt = prefs.getLong(KEY_FOCUS_ENDS_AT, 0L)
        val label = prefs.getString(KEY_FOCUS_LABEL, "Deep Focus") ?: "Deep Focus"
        return if (active && System.currentTimeMillis() < endsAt) {
            FocusSessionState(isActive = true, label = label, endsAtMillis = endsAt)
        } else {
            FocusSessionState(isActive = false)
        }
    }

    fun startFocusSession(durationMinutes: Int, label: String = "Deep Focus") {
        val endsAt = System.currentTimeMillis() + durationMinutes.coerceIn(5, 240) * 60_000L
        prefs.edit()
            .putBoolean(KEY_FOCUS_ACTIVE, true)
            .putLong(KEY_FOCUS_ENDS_AT, endsAt)
            .putString(KEY_FOCUS_LABEL, label)
            .apply()
    }

    fun stopFocusSession() {
        prefs.edit()
            .putBoolean(KEY_FOCUS_ACTIVE, false)
            .putLong(KEY_FOCUS_ENDS_AT, 0L)
            .apply()
    }

    fun saveWidgetSnapshot(snapshot: WidgetSnapshot) {
        val json = JSONObject()
            .put("totalMinutes", snapshot.totalMinutes)
            .put("goalMinutes", snapshot.goalMinutes)
            .put("focusScore", snapshot.focusScore)
            .put("archetypeLabel", snapshot.archetypeLabel)
            .put("archetypeAccentHex", snapshot.archetypeAccentHex)
            .put("streakDays", snapshot.streakDays)
            .put("topAppName", snapshot.topAppName ?: JSONObject.NULL)
            .put("updatedLabel", snapshot.updatedLabel)
        prefs.edit().putString(KEY_WIDGET_SNAPSHOT, json.toString()).apply()
    }

    fun loadWidgetSnapshot(): WidgetSnapshot? {
        val raw = prefs.getString(KEY_WIDGET_SNAPSHOT, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            WidgetSnapshot(
                totalMinutes = obj.optInt("totalMinutes", 0),
                goalMinutes = obj.optInt("goalMinutes", 240),
                focusScore = obj.optInt("focusScore", 0),
                archetypeLabel = obj.optString("archetypeLabel", "Dayglass"),
                archetypeAccentHex = obj.optLong("archetypeAccentHex", 0xFFF5A65BL),
                streakDays = obj.optInt("streakDays", 0),
                topAppName = if (obj.isNull("topAppName")) null else obj.optString("topAppName"),
                updatedLabel = obj.optString("updatedLabel", "Today")
            )
        }.getOrNull()
    }

    private fun read(): UserPreferences {
        val limitsJson = prefs.getString(KEY_APP_LIMITS, "{}") ?: "{}"
        val limits = mutableMapOf<String, Int>()
        runCatching {
            val obj = JSONObject(limitsJson)
            obj.keys().forEach { key ->
                limits[key] = obj.optInt(key, 60)
            }
        }
        return UserPreferences(
            dailyGoalMinutes = prefs.getInt(KEY_GOAL_MINUTES, 240),
            reportHour = prefs.getInt(KEY_REPORT_HOUR, 21),
            reportMinute = prefs.getInt(KEY_REPORT_MINUTE, 0),
            dailyReportEnabled = prefs.getBoolean(KEY_REPORT_ENABLED, true),
            focusShieldEnabled = prefs.getBoolean(KEY_FOCUS_SHIELD_ENABLED, true),
            excludedPackages = prefs.getStringSet(KEY_EXCLUDED_PACKAGES, emptySet()) ?: emptySet(),
            appLimitsMinutes = limits
        )
    }

    companion object {
        private const val PREFS_NAME = "dayglass_prefs"
        private const val KEY_GOAL_MINUTES = "goal_minutes"
        private const val KEY_REPORT_HOUR = "report_hour"
        private const val KEY_REPORT_MINUTE = "report_minute"
        private const val KEY_REPORT_ENABLED = "report_enabled"
        private const val KEY_FOCUS_SHIELD_ENABLED = "focus_shield_enabled"
        private const val KEY_EXCLUDED_PACKAGES = "excluded_packages"
        private const val KEY_APP_LIMITS = "app_limits"
        private const val KEY_SENT_ALERTS = "sent_budget_alerts"
        private const val KEY_SNOOZED_UNTIL = "snoozed_until"
        private const val KEY_FOCUS_ACTIVE = "focus_active"
        private const val KEY_FOCUS_ENDS_AT = "focus_ends_at"
        private const val KEY_FOCUS_LABEL = "focus_label"
        private const val KEY_WIDGET_SNAPSHOT = "widget_snapshot"
    }
}
