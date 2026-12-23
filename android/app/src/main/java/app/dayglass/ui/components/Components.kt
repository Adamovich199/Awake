package app.dayglass.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dayglass.data.model.AppUsageEntry
import app.dayglass.data.model.CategoryBreakdown
import app.dayglass.data.model.Formatters
import app.dayglass.ui.theme.DayglassColors

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    val baseModifier = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(DayglassColors.Surface)
        .border(1.dp, DayglassColors.BorderSubtle, shape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .padding(20.dp)

    Column(modifier = baseModifier, content = content)
}

@Composable
fun DayglassRing(
    totalMinutes: Int,
    goalMinutes: Int,
    categories: List<CategoryBreakdown>,
    modifier: Modifier = Modifier,
    size: Dp = 232.dp
) {
    val safeGoal = goalMinutes.coerceAtLeast(1)
    val targetFraction = (totalMinutes.toFloat() / safeGoal.toFloat()).coerceAtMost(1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "ring_progress"
    )
    val isOverGoal = totalMinutes > safeGoal

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = 20.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)

            // Subtle track
            drawArc(
                color = Color(0xFF232733),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            val totalSweep = 270f * animatedProgress
            if (categories.isEmpty() || totalSweep < 2f) {
                drawArc(
                    color = if (isOverGoal) DayglassColors.Rose else DayglassColors.Amber,
                    startAngle = 135f,
                    sweepAngle = totalSweep.coerceAtLeast(2f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            } else {
                val sumMin = categories.sumOf { it.durationMinutes }.coerceAtLeast(1)
                var cursor = 135f
                categories.take(5).forEachIndexed { idx, cat ->
                    val segSweep = totalSweep * (cat.durationMinutes.toFloat() / sumMin.toFloat())
                    if (segSweep > 1f) {
                        val gap = if (idx < categories.lastIndex && segSweep > 8f) 3f else 0f
                        drawArc(
                            color = Color(cat.category.hexColor),
                            startAngle = cursor,
                            sweepAngle = (segSweep - gap).coerceAtLeast(1f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        cursor += segSweep
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "TODAY ON GLASS",
                style = MaterialTheme.typography.labelSmall,
                color = DayglassColors.TextMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = Formatters.formatMinutes(totalMinutes),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp),
                color = if (isOverGoal) DayglassColors.Rose else DayglassColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            val delta = safeGoal - totalMinutes
            Text(
                text = if (delta >= 0) "${Formatters.formatMinutes(delta)} left of ${Formatters.formatMinutes(safeGoal)}"
                else "${Formatters.formatMinutes(-delta)} past ${Formatters.formatMinutes(safeGoal)} goal",
                fontSize = 12.sp,
                color = if (delta >= 0) DayglassColors.Sage else DayglassColors.Coral
            )
        }
    }
}

@Composable
fun HourlyRhythmChart(
    hourlyMinutes: List<Int>,
    modifier: Modifier = Modifier,
    height: Dp = 96.dp
) {
    val maxVal = (hourlyMinutes.maxOrNull() ?: 0).coerceAtLeast(15)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            val count = 24
            val spacing = 4.dp.toPx()
            val barWidth = (size.width - spacing * (count - 1)) / count
            for (h in 0 until count) {
                val mins = hourlyMinutes.getOrElse(h) { 0 }
                val ratio = (mins.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val barHeight = if (mins == 0) 4.dp.toPx() else (size.height * ratio).coerceAtLeast(8.dp.toPx())
                val color = when {
                    mins == 0 -> Color(0xFF232733)
                    h >= 22 || h <= 4 -> DayglassColors.Lavender
                    mins >= 40 -> DayglassColors.Rose
                    mins >= 25 -> DayglassColors.Coral
                    else -> DayglassColors.Amber
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(h * (barWidth + spacing), size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("12A", "6A", "12P", "6P", "11P").forEach { label ->
                Text(label, fontSize = 10.sp, color = DayglassColors.TextMuted)
            }
        }
    }
}

@Composable
fun MetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(DayglassColors.SurfaceElevated)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = DayglassColors.TextMuted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )
    }
}

@Composable
fun AppRowCard(
    entry: AppUsageEntry,
    maxMinutes: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val safeMax = maxMinutes.coerceAtLeast(1)
    val fill = (entry.durationMinutes.toFloat() / safeMax.toFloat()).coerceIn(0.03f, 1f)
    val accent = Color(entry.category.hexColor)
    val overLimit = entry.dailyLimitMinutes != null && entry.durationMinutes > entry.dailyLimitMinutes

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(DayglassColors.SurfaceElevated)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Monogram icon badge colored by category
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = entry.appName.take(1).uppercase(),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = accent
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.appName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DayglassColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = Formatters.formatMinutes(entry.durationMinutes),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (overLimit) DayglassColors.Rose else DayglassColors.TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF282C38))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fill)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(if (overLimit) DayglassColors.Rose else accent)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${entry.category.displayLabel} · ${entry.sessionCount} visits",
                    fontSize = 11.sp,
                    color = DayglassColors.TextMuted
                )
                entry.dailyLimitMinutes?.let { limit ->
                    Text(
                        text = "Limit ${Formatters.formatMinutes(limit)}",
                        fontSize = 11.sp,
                        color = if (overLimit) DayglassColors.Rose else DayglassColors.Sage
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryLegendRow(categories: List<CategoryBreakdown>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        categories.take(3).forEach { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(DayglassColors.SurfaceElevated)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(item.category.hexColor))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${item.category.displayLabel.split(" ").first()} ${item.percentage}%",
                    fontSize = 11.sp,
                    color = DayglassColors.TextSecondary
                )
            }
        }
    }
}
