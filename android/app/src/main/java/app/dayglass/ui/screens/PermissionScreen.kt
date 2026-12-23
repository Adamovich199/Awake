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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dayglass.ui.components.GlassCard
import app.dayglass.ui.theme.DayglassColors

@Composable
fun PermissionScreen(
    onGrantAccess: () -> Unit,
    onRecheck: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DayglassColors.Background)
            .padding(horizontal = 24.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(DayglassColors.Amber, DayglassColors.Coral)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = DayglassColors.Background,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Welcome to\nDayglass.",
                style = MaterialTheme.typography.displayLarge.copy(lineHeight = 48.sp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Your calm, automatic screen time companion. Turn on Android Usage Access once so Dayglass can measure every app and craft your daily report card.",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(28.dp))

            GlassCard {
                PermissionRow(
                    icon = Icons.Rounded.AutoGraph,
                    title = "Automatic per-app tracking",
                    body = "Reads real foreground sessions across every app on your phone via Android UsageStatsManager."
                )
                Spacer(modifier = Modifier.height(16.dp))
                PermissionRow(
                    icon = Icons.Rounded.Schedule,
                    title = "Sweet evening daily reports",
                    body = "Delivers your Focus Score, archetype, peak hour, and a gentle tip every night."
                )
                Spacer(modifier = Modifier.height(16.dp))
                PermissionRow(
                    icon = Icons.Rounded.Lock,
                    title = "100% private on your phone",
                    body = "Your app history never leaves this device. Stored locally in SQLite."
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onGrantAccess,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DayglassColors.Amber,
                    contentColor = DayglassColors.Background
                )
            ) {
                Text(
                    text = "Grant Usage Access",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onRecheck,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DayglassColors.SurfaceElevated,
                    contentColor = DayglassColors.TextPrimary
                )
            ) {
                Text("I already enabled it — Refresh", fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    body: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(DayglassColors.Amber.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DayglassColors.Amber,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, color = DayglassColors.TextPrimary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, fontSize = 13.sp)
        }
    }
}
