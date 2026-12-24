package app.awake.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.awake.data.model.Formatters
import app.awake.ui.AwakeUiState
import app.awake.ui.components.GlassCard
import app.awake.ui.components.MetricPill
import app.awake.ui.theme.AwakeColors
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(
    state: AwakeUiState,
    onExportCsv: () -> Unit
) {
    val reports = state.history.sortedBy { it.date }
    val avgMinutes = if (reports.isNotEmpty()) reports.map { it.totalMinutes }.average().toInt() else 0
    val avgScore = if (reports.isNotEmpty()) reports.map { it.focusScore }.average().toInt() else 0
    val underGoalDays = reports.count { it.totalMinutes <= it.dailyGoalMinutes }
    val goalMin = state.preferences.dailyGoalMinutes

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 108.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("7-Day Rhythm", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Your weekly screen time trend", style = MaterialTheme.typography.bodyMedium)
            }
            OutlinedButton(
                onClick = onExportCsv,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp), tint = AwakeColors.Amber)
                Spacer(modifier = Modifier.width(4.dp))
                Text("CSV", color = AwakeColors.Amber, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricPill("Avg / Day", Formatters.formatMinutes(avgMinutes), AwakeColors.Amber, Modifier.weight(1f))
            MetricPill("Avg Score", "$avgScore", AwakeColors.Coral, Modifier.weight(1f))
            MetricPill("Under Goal", "$underGoalDays/${reports.size.coerceAtLeast(1)}", AwakeColors.Sage, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard {
            Text("Daily Totals vs Goal", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            if (reports.isEmpty()) {
                Text("Check back tomorrow as your daily history fills in.", style = MaterialTheme.typography.bodyMedium)
            } else {
                val maxVal = maxOf(goalMin, reports.maxOf { it.totalMinutes }).coerceAtLeast(60)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    // Goal dashed line
                    val goalY = size.height * (1f - goalMin.toFloat() / maxVal.toFloat())
                    drawLine(
                        color = AwakeColors.Sage.copy(alpha = 0.65f),
                        start = Offset(0f, goalY),
                        end = Offset(size.width, goalY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                    )

                    val slot = size.width / reports.size.coerceAtLeast(1)
                    val barW = (slot * 0.54f).coerceAtMost(36.dp.toPx())
                    reports.forEachIndexed { idx, r ->
                        val ratio = (r.totalMinutes.toFloat() / maxVal.toFloat()).coerceIn(0.05f, 1f)
                        val barH = size.height * ratio
                        val x = idx * slot + (slot - barW) / 2f
                        drawRoundRect(
                            color = if (r.totalMinutes <= r.dailyGoalMinutes) AwakeColors.Amber else AwakeColors.Rose,
                            topLeft = Offset(x, size.height - barH),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    reports.forEach { r ->
                        Text(
                            text = r.date.format(DateTimeFormatter.ofPattern("EEE")),
                            fontSize = 11.sp,
                            color = AwakeColors.TextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Past Daily Reports", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            reports.reversed().forEach { r ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(AwakeColors.Surface)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = r.date.format(DateTimeFormatter.ofPattern("EEE, MMM d")),
                            color = AwakeColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = r.archetype.displayLabel,
                            color = Color(r.archetype.accentHex),
                            fontSize = 12.sp
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = Formatters.formatMinutes(r.totalMinutes),
                                color = AwakeColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Score ${r.focusScore}",
                                color = AwakeColors.TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
