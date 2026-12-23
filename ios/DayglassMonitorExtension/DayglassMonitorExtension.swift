import DeviceActivity
import FamilyControls
import ManagedSettings
import UserNotifications
import DayglassShared

/// Background monitor invoked by iOS automatically even when Dayglass is closed.
/// Logs daily threshold milestones into the App Group store, manages optional Focus Shield, and fires calm local nudges.
class DayglassMonitorExtension: DeviceActivityMonitor {

    private let shieldStore = ManagedSettingsStore(named: .init("dayglass.focus.shield"))
    private let sharedDefaults = UserDefaults(suiteName: AppGroupStore.suiteName)

    override func intervalDidStart(for activity: DeviceActivityName) {
        super.intervalDidStart(for: activity)
        shieldStore.shield.applications = nil
        shieldStore.shield.applicationCategories = nil
        sharedDefaults?.set(false, forKey: "dayglass_shield_active")
        AppGroupStore.shared.recordMilestone(thresholdMinutes: 0, label: "Dayglass tracking started")
    }

    override func intervalDidEnd(for activity: DeviceActivityName) {
        super.intervalDidEnd(for: activity)
        let prefs = AppGroupStore.shared.loadPreferences()
        if prefs.dailyReportEnabled {
            postNotification(
                id: "dayglass.nightly.recap",
                title: "Your Dayglass report is ready",
                body: "Open Dayglass to see your Focus Score, top apps, and tomorrow's gentle nudge."
            )
        }
    }

    override func eventDidReachThreshold(_ event: DeviceActivityEvent.Name, activity: DeviceActivityName) {
        super.eventDidReachThreshold(event, activity: activity)
        let prefs = AppGroupStore.shared.loadPreferences()
        let goal = max(30, prefs.dailyGoalMinutes)

        let (minutes, label, message): (Int, String, String) = {
            switch event.rawValue {
            case "goal_50":
                let m = goal / 2
                return (m, "Halfway through daily goal", "You've reached \(DayglassFormatters.formatMinutes(m)) today — halfway to your goal.")
            case "goal_80":
                let m = Int(Double(goal) * 0.8)
                return (m, "80% of daily goal", "Gentle heads-up: you're at \(DayglassFormatters.formatMinutes(m)). Great moment for a quiet stretch.")
            case "goal_100":
                applyAutoShieldIfConfigured()
                return (goal, "Daily goal reached", "You've reached your \(DayglassFormatters.formatMinutes(goal)) daily screen goal.")
            case "goal_125":
                let m = Int(Double(goal) * 1.25)
                return (m, "25% past daily goal", "Screen time drifted to \(DayglassFormatters.formatMinutes(m)). Tomorrow is a fresh glass.")
            default:
                return (goal / 2, "Screen time milestone", "Milestone reached.")
            }
        }()

        AppGroupStore.shared.recordMilestone(thresholdMinutes: minutes, label: label)
        if prefs.dailyReportEnabled {
            postNotification(id: "dayglass.milestone.\(event.rawValue)", title: "Dayglass · \(label)", body: message)
        }
    }

    private func applyAutoShieldIfConfigured() {
        guard let data = sharedDefaults?.data(forKey: "dayglass_shield_selection"),
              let selection = try? PropertyListDecoder().decode(FamilyActivitySelection.self, from: data) else {
            return
        }
        if !selection.applicationTokens.isEmpty {
            shieldStore.shield.applications = selection.applicationTokens
        }
        if !selection.categoryTokens.isEmpty {
            shieldStore.shield.applicationCategories = .specific(selection.categoryTokens)
        }
        sharedDefaults?.set(true, forKey: "dayglass_shield_active")
    }

    private func postNotification(id: String, title: String, body: String) {
        let content = UNMutableNotificationContent()
        content.title = title
        content.body = body
        content.sound = .default
        let request = UNNotificationRequest(identifier: id, content: content, trigger: nil)
        UNUserNotificationCenter.current().add(request)
    }
}
