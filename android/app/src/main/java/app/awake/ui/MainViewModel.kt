package app.awake.ui

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.awake.AwakeApplication
import app.awake.data.export.ReportExporter
import app.awake.data.model.DailyReport
import app.awake.data.model.DailyUsageSnapshot
import app.awake.data.model.FocusSessionState
import app.awake.data.model.UserPreferences
import app.awake.data.usage.UsageAccessHelper
import app.awake.notifications.NotificationHelper
import app.awake.notifications.ReportScheduler
import app.awake.widget.AwakeWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AwakeUiState(
    val hasUsagePermission: Boolean = false,
    val isLoading: Boolean = false,
    val snapshot: DailyUsageSnapshot? = null,
    val report: DailyReport? = null,
    val history: List<DailyReport> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val focusSession: FocusSessionState = FocusSessionState(),
    val statusMessage: String? = null
)

class MainViewModel(
    private val app: AwakeApplication
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AwakeUiState(
            hasUsagePermission = UsageAccessHelper.hasUsageStatsPermission(app),
            preferences = app.preferencesStore.current(),
            focusSession = app.preferencesStore.getFocusSession()
        )
    )
    val uiState: StateFlow<AwakeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            app.preferencesStore.state.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
        refresh()
    }

    fun checkPermissionAndRefresh() {
        val granted = UsageAccessHelper.hasUsageStatsPermission(app)
        _uiState.update {
            it.copy(
                hasUsagePermission = granted,
                focusSession = app.preferencesStore.getFocusSession()
            )
        }
        if (granted) {
            refresh()
        }
    }

    fun refresh() {
        val granted = UsageAccessHelper.hasUsageStatsPermission(app)
        if (!granted) {
            _uiState.update { it.copy(hasUsagePermission = false, isLoading = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(hasUsagePermission = true, isLoading = true, statusMessage = null) }
            runCatching {
                val (snapshot, report) = app.repository.syncAndBuildReport()
                val history = app.repository.loadHistory(limit = 7)
                AwakeWidgetProvider.updateAllWidgets(app, report)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        snapshot = snapshot,
                        report = report,
                        history = history,
                        focusSession = app.preferencesStore.getFocusSession()
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        statusMessage = err.localizedMessage ?: "Couldn't read usage data yet."
                    )
                }
            }
        }
    }

    fun updateGoalMinutes(minutes: Int) {
        app.preferencesStore.updateGoalMinutes(minutes)
        refresh()
    }

    fun updateReportTime(hour: Int, minute: Int) {
        app.preferencesStore.updateReportTime(hour, minute)
        val prefs = app.preferencesStore.current()
        ReportScheduler.scheduleDailyReport(app, prefs.reportHour, prefs.reportMinute, prefs.dailyReportEnabled)
    }

    fun setDailyReportEnabled(enabled: Boolean) {
        app.preferencesStore.setDailyReportEnabled(enabled)
        val prefs = app.preferencesStore.current()
        ReportScheduler.scheduleDailyReport(app, prefs.reportHour, prefs.reportMinute, enabled)
    }

    fun setFocusShieldEnabled(enabled: Boolean) {
        app.preferencesStore.setFocusShieldEnabled(enabled)
        ReportScheduler.scheduleBudgetMonitor(app, enabled)
    }

    fun startFocusSession(minutes: Int) {
        app.preferencesStore.startFocusSession(minutes)
        _uiState.update {
            it.copy(
                focusSession = app.preferencesStore.getFocusSession(),
                statusMessage = "Deep Focus started for ${minutes}m. Step back and enjoy the quiet."
            )
        }
    }

    fun stopFocusSession() {
        app.preferencesStore.stopFocusSession()
        _uiState.update {
            it.copy(
                focusSession = FocusSessionState(isActive = false),
                statusMessage = "Focus session ended."
            )
        }
    }

    fun setAppLimit(packageName: String, limitMinutes: Int?) {
        app.preferencesStore.setAppLimit(packageName, limitMinutes)
        refresh()
    }

    fun toggleExcludedPackage(packageName: String) {
        app.preferencesStore.toggleExcludedPackage(packageName)
        refresh()
    }

    fun sendTestReportNotification() {
        val report = _uiState.value.report ?: return
        NotificationHelper.showDailyReport(app, report)
        _uiState.update { it.copy(statusMessage = "Sent today's report card notification.") }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun shareText(context: Context, title: String, content: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(sendIntent, title))
    }

    fun shareReportSummary(context: Context) {
        val report = _uiState.value.report ?: return
        shareText(context, "Awake Daily Report", ReportExporter.toShareText(report))
    }

    fun exportReportJson(context: Context) {
        val report = _uiState.value.report ?: return
        shareText(context, "awake-${report.date}.json", ReportExporter.toJson(report))
    }

    fun exportHistoryCsv(context: Context) {
        val reports = _uiState.value.history
        if (reports.isEmpty()) return
        shareText(context, "awake-history.csv", ReportExporter.toCsv(reports))
    }

    class Factory(private val app: AwakeApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(app) as T
        }
    }
}
