package app.dayglass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dayglass.data.model.Formatters
import app.dayglass.ui.DayglassUiState
import app.dayglass.ui.components.AppRowCard
import app.dayglass.ui.components.CategoryLegendRow
import app.dayglass.ui.components.DayglassRing
import app.dayglass.ui.components.GlassCard
import app.dayglass.ui.components.HourlyRhythmChart
import app.dayglass.ui.components.MetricPill
import app.dayglass.ui.theme.DayglassColors
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(
    state: DayglassUiState,
    onRefresh: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenReport: () -> Unit,
    onStartFocus: (Int) -> Unit,
    onStopFocus: () -> Unit
) {
    val report = state.report
    val snapshot = state.snapshot
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 108.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Dayglass",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                val dateLabel = report?.date?.format(DateTimeFormatter.ofPattern("EEEE, MMM d")) ?: "Today"
                Text(
                    text = dateLabel,
                    fontSize = 13.sp,
                    color = DayglassColors.TextSecondary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                report?.let {
                    if (it.streakDaysUnderGoal > 0) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(DayglassColors.Sage.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${it.streakDaysUnderGoal}d streak",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DayglassColors.Sage
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }
                IconButton(onClick = onRefresh) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = DayglassColors.Amber
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh usage",
                            tint = DayglassColors.TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Hero Dayglass Ring Card
        GlassCard {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                DayglassRing(
                    totalMinutes = report?.totalMinutes ?: 0,
                    goalMinutes = state.preferences.dailyGoalMinutes,
                    categories = report?.categories ?: emptyList()
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            if (report != null && report.categories.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CategoryLegendRow(report.categories)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = "Score",
                    value = "${report?.focusScore ?: "—"}",
                    accent = DayglassColors.Amber,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Pickups",
                    value = "${report?.unlockCount ?: 0}",
                    accent = DayglassColors.Coral,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Longest Off",
                    value = Formatters.formatMinutes(report?.longestBreakMinutes ?: 0),
                    accent = DayglassColors.Sage,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Deep Focus Quick Pause Card
        GlassCard {
            val remaining = state.focusSession.remainingMinutes(System.currentTimeMillis())
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.focusSession.isActive) "FOCUS SHIELD ACTIVE" else "DEEP FOCUS PAUSE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.focusSession.isActive) DayglassColors.Sage else DayglassColors.Lavender
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (state.focusSession.isActive) "${remaining}m remaining — enjoy the quiet"
                        else "Start a calm screen-free stretch",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DayglassColors.TextPrimary
                    )
                }
                if (state.focusSession.isActive) {
                    androidx.compose.material3.TextButton(onClick = onStopFocus) {
                        Text("End", color = DayglassColors.Rose, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (!state.focusSession.isActive) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(25, 45, 60).forEach { mins ->
                        androidx.compose.material3.OutlinedButton(
                            onClick = { onStartFocus(mins) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("${mins}m", color = DayglassColors.Amber, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Daily Report Teaser Banner
        report?.let { r ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(r.archetype.accentHex).copy(alpha = 0.22f),
                                DayglassColors.Surface
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(r.archetype.accentHex),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DAILY REPORT · ${r.archetype.displayLabel.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(r.archetype.accentHex)
                            )
                        }
                        androidx.compose.material3.TextButton(onClick = onOpenReport) {
                            Text("Open →", color = DayglassColors.TextPrimary, fontSize = 12.sp)
                        }
                    }
                    Text(
                        text = r.headline,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DayglassColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = r.narrative,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 24-Hour Daylight Rhythm
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("24-Hour Rhythm", style = MaterialTheme.typography.titleMedium)
                report?.let {
                    Text(
                        text = "Peak ${Formatters.formatHourLabel(it.peakHour)}",
                        fontSize = 12.sp,
                        color = DayglassColors.Amber
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            HourlyRhythmChart(
                hourlyMinutes = report?.hourlyMinutes ?: List(24) { 0 }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Top Apps Preview
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Top Apps Today", style = MaterialTheme.typography.titleMedium)
                androidx.compose.material3.TextButton(onClick = onOpenApps) {
                    Text("See all", color = DayglassColors.Amber, fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            val apps = snapshot?.apps?.take(4) ?: emptyList()
            val maxMin = apps.maxOfOrNull { it.durationMinutes } ?: 1
            if (apps.isEmpty()) {
                Text(
                    text = "No foreground app activity recorded yet today.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    apps.forEach { entry ->
                        AppRowCard(entry = entry, maxMinutes = maxMin, onClick = onOpenApps)
                    }
                }
            }
        }
    }
}
