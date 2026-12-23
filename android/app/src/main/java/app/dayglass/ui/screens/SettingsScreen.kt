package app.dayglass.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dayglass.data.model.Formatters
import app.dayglass.ui.DayglassUiState
import app.dayglass.ui.components.GlassCard
import app.dayglass.ui.theme.DayglassColors
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: DayglassUiState,
    onUpdateGoal: (Int) -> Unit,
    onUpdateReportTime: (Int, Int) -> Unit,
    onToggleReports: (Boolean) -> Unit,
    onToggleFocusShield: (Boolean) -> Unit,
    onOpenUsageSettings: () -> Unit,
    onSendTestAlert: () -> Unit
) {
    val prefs = state.preferences
    var goalDraft by remember(prefs.dailyGoalMinutes) {
        mutableFloatStateOf(prefs.dailyGoalMinutes.toFloat())
    }
    var hourDraft by remember(prefs.reportHour) {
        mutableFloatStateOf(prefs.reportHour.toFloat())
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 108.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Tune your goal and daily evening report.", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(16.dp))

        // Daily Screen Time Goal
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Goal", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = Formatters.formatMinutes(goalDraft.roundToInt()),
                    color = DayglassColors.Amber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Slider(
                value = goalDraft,
                onValueChange = { goalDraft = it },
                onValueChangeFinished = { onUpdateGoal((goalDraft / 15f).roundToInt() * 15) },
                valueRange = 60f..600f,
                colors = SliderDefaults.colors(
                    thumbColor = DayglassColors.Amber,
                    activeTrackColor = DayglassColors.Amber
                )
            )
            Text(
                text = "Used to calculate your daily Focus Score and streak.",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Focus Shield (Gentle App Budget Alerts)
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Focus Shield Alerts", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Sends a calm pause check at 80% and 100% of any app's daily budget (checks every 15m).",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = prefs.focusShieldEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onToggleFocusShield(enabled)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DayglassColors.Background,
                        checkedTrackColor = DayglassColors.Sage
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Evening Report Schedule
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Nightly Report Digest", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Scheduled automatically via WorkManager.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = prefs.dailyReportEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onToggleReports(enabled)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DayglassColors.Background,
                        checkedTrackColor = DayglassColors.Amber
                    )
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Delivery time", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = Formatters.formatHourLabel(hourDraft.roundToInt()),
                    color = DayglassColors.Amber,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Slider(
                value = hourDraft,
                onValueChange = { hourDraft = it },
                onValueChangeFinished = { onUpdateReportTime(hourDraft.roundToInt(), 0) },
                valueRange = 17f..23f,
                steps = 5,
                colors = SliderDefaults.colors(
                    thumbColor = DayglassColors.Amber,
                    activeTrackColor = DayglassColors.Amber
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSendTestAlert,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Send today's report notification now", color = DayglassColors.Amber)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Home Screen Widget tip
        GlassCard {
            Text("Home Screen Widget", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Long-press your home screen → Widgets → Dayglass Summary to pin your live ring, Focus Score, and streak.",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Privacy & OS Access
        GlassCard {
            Text("System Access & Privacy", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Dayglass reads UsageStatsManager entirely on your device and stores your history in a local SQLite database. Nothing is uploaded anywhere.",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onOpenUsageSettings,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DayglassColors.SurfaceElevated,
                    contentColor = DayglassColors.TextPrimary
                )
            ) {
                Text("Open Android Usage Access Settings")
            }
        }
    }
}
