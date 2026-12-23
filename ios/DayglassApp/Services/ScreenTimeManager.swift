import Foundation
import FamilyControls
import DeviceActivity
import ManagedSettings
import Combine
import DayglassShared

extension DeviceActivityName {
    static let daily = Self("dayglass.daily")
}

extension DeviceActivityReport.Context {
    static let totalActivity = Self("dayglass.totalActivity")
}

@MainActor
final class ScreenTimeManager: ObservableObject {
    @Published var isAuthorized: Bool = false
    @Published var authorizationError: String?
    @Published var preferences: UserPreferences
    @Published var milestones: [MilestoneRecord] = []
    @Published var history: [DailyReport] = []
    @Published var previewModeOnSimulator: Bool = false

    private let center = DeviceActivityCenter()
    private let store = AppGroupStore.shared

    init() {
        self.preferences = store.loadPreferences()
        self.milestones = store.loadMilestones()
        let savedHistory = store.loadHistory()
        self.history = savedHistory.isEmpty ? DayglassSampleData.sampleWeek(goalMinutes: preferences.dailyGoalMinutes) : savedHistory
        refreshStatus()
    }

    func refreshStatus() {
        isAuthorized = AuthorizationCenter.shared.authorizationStatus == .approved
        milestones = store.loadMilestones()
    }

    func requestAuthorization() async {
        authorizationError = nil
        do {
            try await AuthorizationCenter.shared.requestAuthorization(for: .individual)
            isAuthorized = AuthorizationCenter.shared.authorizationStatus == .approved
            if isAuthorized {
                startDailyMonitoring()
                await NotificationScheduler.requestAndSchedule(preferences: preferences)
            }
        } catch {
            authorizationError = error.localizedDescription
        }
    }

    func startDailyMonitoring() {
        let schedule = DeviceActivitySchedule(
            intervalStart: DateComponents(hour: 0, minute: 0),
            intervalEnd: DateComponents(hour: 23, minute: 59),
            repeats: true
        )

        let goal = max(30, preferences.dailyGoalMinutes)
        let events: [DeviceActivityEvent.Name: DeviceActivityEvent] = [
            DeviceActivityEvent.Name("goal_50"): DeviceActivityEvent(
                threshold: DateComponents(minute: goal / 2)
            ),
            DeviceActivityEvent.Name("goal_80"): DeviceActivityEvent(
                threshold: DateComponents(minute: Int(Double(goal) * 0.8))
            ),
            DeviceActivityEvent.Name("goal_100"): DeviceActivityEvent(
                threshold: DateComponents(minute: goal)
            ),
            DeviceActivityEvent.Name("goal_125"): DeviceActivityEvent(
                threshold: DateComponents(minute: Int(Double(goal) * 1.25))
            )
        ]

        do {
            center.stopMonitoring([.daily])
            try center.startMonitoring(.daily, during: schedule, events: events)
        } catch {
            authorizationError = "Couldn't schedule DeviceActivity monitor: \(error.localizedDescription)"
        }
    }

    func updatePreferences(_ updated: UserPreferences) {
        preferences = updated
        store.savePreferences(updated)
        if isAuthorized {
            startDailyMonitoring()
        }
        Task {
            await NotificationScheduler.requestAndSchedule(preferences: updated)
        }
    }

    func enableSimulatorPreview() {
        previewModeOnSimulator = true
    }

    func todayFilter() -> DeviceActivityFilter {
        let cal = Calendar.current
        let start = cal.startOfDay(for: Date())
        let end = cal.date(byAdding: .day, value: 1, to: start) ?? Date()
        return DeviceActivityFilter(
            segment: .hourly(during: DateInterval(start: start, end: end)),
            users: .all,
            devices: .init([.iPhone])
        )
    }
}
