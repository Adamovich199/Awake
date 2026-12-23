package app.dayglass.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.dayglass.data.usage.UsageAccessHelper
import app.dayglass.ui.screens.AppsScreen
import app.dayglass.ui.screens.HistoryScreen
import app.dayglass.ui.screens.PermissionScreen
import app.dayglass.ui.screens.ReportScreen
import app.dayglass.ui.screens.SettingsScreen
import app.dayglass.ui.screens.TodayScreen
import app.dayglass.ui.theme.DayglassColors

private enum class DayglassTab(val route: String, val label: String, val icon: ImageVector) {
    TODAY("today", "Today", Icons.Rounded.Home),
    APPS("apps", "Apps", Icons.Rounded.Apps),
    REPORT("report", "Report", Icons.Rounded.AutoAwesome),
    HISTORY("history", "History", Icons.Rounded.BarChart),
    SETTINGS("settings", "Tune", Icons.Rounded.Tune)
}

@Composable
fun DayglassAppRoot(
    viewModel: MainViewModel,
    initialTabRoute: String? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember {
        mutableStateOf(
            DayglassTab.entries.firstOrNull { it.route == initialTabRoute } ?: DayglassTab.TODAY
        )
    }

    // Automatically re-check permission & refresh usage whenever the user returns to Dayglass
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkPermissionAndRefresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    if (!state.hasUsagePermission) {
        PermissionScreen(
            onGrantAccess = {
                context.startActivity(UsageAccessHelper.createUsageAccessSettingsIntent(context))
            },
            onRecheck = { viewModel.checkPermissionAndRefresh() }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DayglassColors.Background)
            .statusBarsPadding()
    ) {
        when (activeTab) {
            DayglassTab.TODAY -> TodayScreen(
                state = state,
                onRefresh = viewModel::refresh,
                onOpenApps = { activeTab = DayglassTab.APPS },
                onOpenReport = { activeTab = DayglassTab.REPORT },
                onStartFocus = viewModel::startFocusSession,
                onStopFocus = viewModel::stopFocusSession
            )
            DayglassTab.APPS -> AppsScreen(
                state = state,
                onSetAppLimit = viewModel::setAppLimit,
                onToggleExclude = viewModel::toggleExcludedPackage
            )
            DayglassTab.REPORT -> ReportScreen(
                state = state,
                onShare = { viewModel.shareReportSummary(context) },
                onExportJson = { viewModel.exportReportJson(context) },
                onSendPreviewNotification = viewModel::sendTestReportNotification
            )
            DayglassTab.HISTORY -> HistoryScreen(
                state = state,
                onExportCsv = { viewModel.exportHistoryCsv(context) }
            )
            DayglassTab.SETTINGS -> SettingsScreen(
                state = state,
                onUpdateGoal = viewModel::updateGoalMinutes,
                onUpdateReportTime = viewModel::updateReportTime,
                onToggleReports = viewModel::setDailyReportEnabled,
                onToggleFocusShield = viewModel::setFocusShieldEnabled,
                onOpenUsageSettings = {
                    context.startActivity(UsageAccessHelper.createUsageAccessSettingsIntent(context))
                },
                onSendTestAlert = viewModel::sendTestReportNotification
            )
        }

        // Floating sleek bottom navigation bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(DayglassColors.SurfaceElevated.copy(alpha = 0.96f))
                .padding(vertical = 8.dp, horizontal = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DayglassTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { activeTab = tab }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) DayglassColors.Amber else DayglassColors.TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) DayglassColors.Amber else DayglassColors.TextMuted
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 92.dp)
        )
    }
}
