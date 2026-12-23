package app.dayglass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dayglass.data.model.AppCategory
import app.dayglass.data.model.AppUsageEntry
import app.dayglass.data.model.Formatters
import app.dayglass.ui.DayglassUiState
import app.dayglass.ui.components.AppRowCard
import app.dayglass.ui.theme.DayglassColors
import kotlin.math.roundToInt

@Composable
fun AppsScreen(
    state: DayglassUiState,
    onSetAppLimit: (packageName: String, limitMinutes: Int?) -> Unit,
    onToggleExclude: (packageName: String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }
    var editingApp by remember { mutableStateOf<AppUsageEntry?>(null) }

    val allApps = state.snapshot?.apps ?: emptyList()
    val filtered = if (selectedCategory == null) allApps else allApps.filter { it.category == selectedCategory }
    val maxMinutes = filtered.maxOfOrNull { it.durationMinutes } ?: 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 108.dp)
    ) {
        Text("All Apps", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            text = "Tap any app to set a gentle daily budget or exclude it.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(14.dp))

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryChip(
                label = "All (${allApps.size})",
                selected = selectedCategory == null,
                accent = DayglassColors.Amber,
                onClick = { selectedCategory = null }
            )
            AppCategory.entries.forEach { cat ->
                val count = allApps.count { it.category == cat }
                if (count > 0) {
                    CategoryChip(
                        label = "${cat.displayLabel.split(" ").first()} ($count)",
                        selected = selectedCategory == cat,
                        accent = Color(cat.hexColor),
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DayglassColors.Surface)
                    .padding(24.dp)
            ) {
                Text("No apps recorded in this category today.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filtered.forEach { entry ->
                    AppRowCard(
                        entry = entry,
                        maxMinutes = maxMinutes,
                        onClick = { editingApp = entry }
                    )
                }
            }
        }
    }

    editingApp?.let { app ->
        var sliderValue by remember(app) {
            mutableFloatStateOf((app.dailyLimitMinutes ?: 45).toFloat())
        }
        AlertDialog(
            onDismissRequest = { editingApp = null },
            containerColor = DayglassColors.SurfaceElevated,
            title = {
                Text(app.appName, color = DayglassColors.TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text = "Used ${Formatters.formatMinutes(app.durationMinutes)} across ${app.sessionCount} visits today.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Daily budget: ${Formatters.formatMinutes(sliderValue.roundToInt())}",
                        color = DayglassColors.Amber,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Slider(
                        value = sliderValue,
                        onValueChange = { sliderValue = it },
                        valueRange = 10f..240f,
                        steps = 45,
                        colors = SliderDefaults.colors(
                            thumbColor = DayglassColors.Amber,
                            activeTrackColor = DayglassColors.Amber
                        )
                    )
                    TextButton(
                        onClick = {
                            onToggleExclude(app.packageName)
                            editingApp = null
                        }
                    ) {
                        Text("Hide from screen time total", color = DayglassColors.Rose)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetAppLimit(app.packageName, sliderValue.roundToInt())
                        editingApp = null
                    }
                ) {
                    Text("Save budget", color = DayglassColors.Amber)
                }
            },
            dismissButton = {
                Row {
                    if (app.dailyLimitMinutes != null) {
                        TextButton(
                            onClick = {
                                onSetAppLimit(app.packageName, null)
                                editingApp = null
                            }
                        ) {
                            Text("Clear", color = DayglassColors.TextSecondary)
                        }
                    }
                    TextButton(onClick = { editingApp = null }) {
                        Text("Cancel", color = DayglassColors.TextSecondary)
                    }
                }
            }
        )
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) accent.copy(alpha = 0.22f) else DayglassColors.Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) accent else DayglassColors.TextSecondary
        )
    }
}
