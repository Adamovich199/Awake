package app.awake.ui.screens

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
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import app.awake.data.model.Formatters
import app.awake.ui.AwakeUiState
import app.awake.ui.components.GlassCard
import app.awake.ui.components.HourlyRhythmChart
import app.awake.ui.components.MetricPill
import app.awake.ui.theme.AwakeColors
import java.time.format.DateTimeFormatter

@Composable
fun ReportScreen(
    state: AwakeUiState,
    onShare: () -> Unit,
    onExportJson: () -> Unit,
    onSendPreviewNotification: () -> Unit
) {
    val report = state.report

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 108.dp)
    ) {
        Text("Daily Report", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            text = report?.date?.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")) ?: "Waiting for today's stats",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (report == null) {
            GlassCard {
                Text("No report ready yet. Refresh once you've used your phone for a few minutes.")
            }
            return@Column
        }

        val accent = Color(report.archetype.accentHex)

        // Signature Report Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            accent.copy(alpha = 0.24f),
                            AwakeColors.Surface
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "RHYTHM ARCHETYPE",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = report.archetype.displayLabel,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = AwakeColors.TextPrimary
                        )
                        Text(
                            text = report.archetype.subtitle,
                            fontSize = 13.sp,
                            color = AwakeColors.TextSecondary
                        )
                    }

                    // Focus Score Badge
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(AwakeColors.Background.copy(alpha = 0.72f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${report.focusScore}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            Text(
                                text = "SCORE",
                                fontSize = 9.sp,
                                letterSpacing = 0.8.sp,
                                color = AwakeColors.TextMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = report.headline,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AwakeColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = report.narrative,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = AwakeColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPill(
                        label = "Total",
                        value = Formatters.formatMinutes(report.totalMinutes),
                        accent = AwakeColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricPill(
                        label = "First Look",
                        value = Formatters.formatMinuteOfDay(report.firstActiveMinuteOfDay),
                        accent = AwakeColors.Amber,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPill(
                        label = "Peak Hour",
                        value = Formatters.formatHourLabel(report.peakHour),
                        accent = AwakeColors.Coral,
                        modifier = Modifier.weight(1f)
                    )
                    MetricPill(
                        label = "vs Yesterday",
                        value = report.deltaFromPreviousMinutes?.let { d ->
                            when {
                                d < 0 -> "-${Formatters.formatMinutes(-d)}"
                                d > 0 -> "+${Formatters.formatMinutes(d)}"
                                else -> "Same"
                            }
                        } ?: "Day 1",
                        accent = when {
                            (report.deltaFromPreviousMinutes ?: 0) < 0 -> AwakeColors.Sage
                            (report.deltaFromPreviousMinutes ?: 0) > 0 -> AwakeColors.Rose
                            else -> AwakeColors.TextSecondary
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Gentle tip
        GlassCard {
            Text("TONIGHT'S NUDGE", style = MaterialTheme.typography.labelSmall, color = AwakeColors.Amber)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = report.tip,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = AwakeColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Top Time Sinks & Hourly Rhythm
        GlassCard {
            Text("Top Time Sinks", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            report.topApps.take(5).forEachIndexed { idx, app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${idx + 1}.",
                            color = AwakeColors.TextMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.width(20.dp)
                        )
                        Text(
                            text = app.appName,
                            color = AwakeColors.TextPrimary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        text = Formatters.formatMinutes(app.durationMinutes),
                        color = Color(app.category.hexColor),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            HourlyRhythmChart(hourlyMinutes = report.hourlyMinutes, height = 72.dp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Actions
        Button(
            onClick = onShare,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AwakeColors.Amber,
                contentColor = AwakeColors.Background
            )
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Share Report Card", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onExportJson,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp), tint = AwakeColors.TextPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("JSON", color = AwakeColors.TextPrimary, fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = onSendPreviewNotification,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp), tint = AwakeColors.Amber)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Test Alert", color = AwakeColors.Amber, fontSize = 13.sp)
            }
        }
    }
}
