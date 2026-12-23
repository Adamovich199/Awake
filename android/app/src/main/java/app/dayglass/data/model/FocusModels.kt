package app.dayglass.data.model

// Extension models for Focus Shielding & Home Screen Widget snapshots
data class FocusSessionState(
    val isActive: Boolean = false,
    val label: String = "Deep Focus",
    val endsAtMillis: Long = 0L
) {
    fun remainingMinutes(nowMillis: Long): Int {
        if (!isActive || nowMillis >= endsAtMillis) return 0
        return ((endsAtMillis - nowMillis) / 60_000L).toInt().coerceAtLeast(1)
    }
}

data class WidgetSnapshot(
    val totalMinutes: Int,
    val goalMinutes: Int,
    val focusScore: Int,
    val archetypeLabel: String,
    val archetypeAccentHex: Long,
    val streakDays: Int,
    val topAppName: String?,
    val updatedLabel: String
)
