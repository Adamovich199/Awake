import Foundation
import UserNotifications
import AwakeShared

/// Standalone local store for the free-Apple-ID Awake build (no App Groups or Family Controls required).
/// Persists preferences, logged app minutes, and focus sessions in standard UserDefaults.
@MainActor
final class AwakeDemoStore: ObservableObject {
    @Published var preferences: UserPreferences
    @Published var snapshot: DailyUsageSnapshot
    @Published var history: [DailyReport]
    @Published var activeFocusEndsAt: Date?
    @Published var focusMinutesSelected: Int = 25
    @Published var toastMessage: String?

    private let defaults = UserDefaults.standard
    private let encoder = JSONEncoder()
    private let decoder = JSONDecoder()

    private enum Keys {
        static let preferences = "awake_demo_preferences"
        static let snapshot = "awake_demo_snapshot"
        static let focusEndsAt = "awake_demo_focus_ends_at"
    }

    init() {
        let loadedPrefs: UserPreferences = {
            guard let data = defaults.data(forKey: Keys.preferences),
                  let decoded = try? decoder.decode(UserPreferences.self, from: data) else {
                return UserPreferences()
            }
            return decoded
        }()
        self.preferences = loadedPrefs

        let loadedSnapshot: DailyUsageSnapshot = {
            if let data = defaults.data(forKey: Keys.snapshot),
               let decoded = try? decoder.decode(DailyUsageSnapshot.self, from: data),
               decoded.dateISO == AwakeFormatters.todayISO() {
                return decoded
            }
            return AwakeSampleData.sampleSnapshot()
        }()
        self.snapshot = loadedSnapshot
        self.history = AwakeSampleData.sampleWeek(goalMinutes: loadedPrefs.dailyGoalMinutes)

        let savedEnd = defaults.double(forKey: Keys.focusEndsAt)
        if savedEnd > Date().timeIntervalSince1970 {
            self.activeFocusEndsAt = Date(timeIntervalSince1970: savedEnd)
        }
    }

    var currentReport: DailyReport {
        DailyReportEngine.generate(
            snapshot: snapshot,
            dailyGoalMinutes: preferences.dailyGoalMinutes,
            previousDayTotalMinutes: 236,
            streakDaysUnderGoal: snapshot.totalMinutes <= preferences.dailyGoalMinutes ? 5 : 0
        )
    }

    func updatePreferences(_ updated: UserPreferences) {
        preferences = updated
        if let data = try? encoder.encode(updated) {
            defaults.set(data, forKey: Keys.preferences)
        }
        history = AwakeSampleData.sampleWeek(goalMinutes: updated.dailyGoalMinutes)
        Task {
            await NotificationScheduler.requestAndSchedule(preferences: updated)
        }
    }

    func logQuickMinutes(appName: String, category: AppCategory, addedMinutes: Int) {
        var apps = snapshot.apps
        if let idx = apps.firstIndex(where: { $0.appName.lowercased() == appName.lowercased() }) {
            let existing = apps[idx]
            apps[idx] = AppUsageEntry(
                id: existing.id,
                appName: existing.appName,
                category: existing.category,
                durationMinutes: max(0, existing.durationMinutes + addedMinutes),
                sessionCount: existing.sessionCount + 1,
                dailyLimitMinutes: existing.dailyLimitMinutes
            )
        } else {
            apps.append(
                AppUsageEntry(
                    id: "demo.\(appName.lowercased())",
                    appName: appName,
                    category: category,
                    durationMinutes: max(0, addedMinutes),
                    sessionCount: 1
                )
            )
        }
        apps.sort { $0.durationMinutes > $1.durationMinutes }

        let newTotal = apps.reduce(0) { $0 + $1.durationMinutes }
        var hourly = snapshot.hourlyMinutes
        let currentHour = Calendar.current.component(.hour, from: Date())
        if currentHour >= 0 && currentHour < hourly.count {
            hourly[currentHour] = max(0, hourly[currentHour] + addedMinutes)
        }

        snapshot = DailyUsageSnapshot(
            dateISO: AwakeFormatters.todayISO(),
            totalMinutes: newTotal,
            unlockCount: snapshot.unlockCount + 1,
            sessionCount: snapshot.sessionCount + 1,
            longestBreakMinutes: snapshot.longestBreakMinutes,
            firstActiveMinuteOfDay: snapshot.firstActiveMinuteOfDay,
            hourlyMinutes: hourly,
            apps: apps
        )
        persistSnapshot()
        toastMessage = "Logged +\(addedMinutes)m in \(appName)"
    }

    func loadPreset(_ preset: String) {
        let baseDate = AwakeFormatters.todayISO()
        switch preset {
        case "calm":
            snapshot = DailyUsageSnapshot(
                dateISO: baseDate,
                totalMinutes: 138,
                unlockCount: 24,
                sessionCount: 20,
                longestBreakMinutes: 185,
                firstActiveMinuteOfDay: 510,
                hourlyMinutes: [0,0,0,0,0,0,0,0,10,14,12,8,18,12,8,6,10,14,12,10,4,0,0,0],
                apps: [
                    AppUsageEntry(id: "notion.id", appName: "Notion", category: .productivity, durationMinutes: 46, sessionCount: 3),
                    AppUsageEntry(id: "net.whatsapp", appName: "WhatsApp", category: .messaging, durationMinutes: 32, sessionCount: 7),
                    AppUsageEntry(id: "com.amazon.kindle", appName: "Kindle", category: .reading, durationMinutes: 28, sessionCount: 2),
                    AppUsageEntry(id: "com.instagram", appName: "Instagram", category: .social, durationMinutes: 18, sessionCount: 4),
                    AppUsageEntry(id: "com.youtube", appName: "YouTube", category: .video, durationMinutes: 14, sessionCount: 2)
                ]
            )
        case "night":
            snapshot = DailyUsageSnapshot(
                dateISO: baseDate,
                totalMinutes: 298,
                unlockCount: 52,
                sessionCount: 41,
                longestBreakMinutes: 94,
                firstActiveMinuteOfDay: 540,
                hourlyMinutes: [22,12,0,0,0,0,0,0,0,12,14,16,22,18,14,12,18,22,20,24,24,20,16,12],
                apps: [
                    AppUsageEntry(id: "com.youtube", appName: "YouTube", category: .video, durationMinutes: 96, sessionCount: 8),
                    AppUsageEntry(id: "com.tiktok", appName: "TikTok", category: .social, durationMinutes: 84, sessionCount: 14),
                    AppUsageEntry(id: "com.instagram", appName: "Instagram", category: .social, durationMinutes: 58, sessionCount: 11),
                    AppUsageEntry(id: "net.whatsapp", appName: "WhatsApp", category: .messaging, durationMinutes: 36, sessionCount: 9),
                    AppUsageEntry(id: "notion.id", appName: "Notion", category: .productivity, durationMinutes: 24, sessionCount: 3)
                ]
            )
        case "busy":
            snapshot = DailyUsageSnapshot(
                dateISO: baseDate,
                totalMinutes: 234,
                unlockCount: 94,
                sessionCount: 82,
                longestBreakMinutes: 38,
                firstActiveMinuteOfDay: 415,
                hourlyMinutes: [0,0,0,0,0,0,0,10,16,18,16,14,22,16,18,14,18,20,16,14,12,10,0,0],
                apps: [
                    AppUsageEntry(id: "net.whatsapp", appName: "WhatsApp", category: .messaging, durationMinutes: 64, sessionCount: 36),
                    AppUsageEntry(id: "com.instagram", appName: "Instagram", category: .social, durationMinutes: 62, sessionCount: 24),
                    AppUsageEntry(id: "com.slack", appName: "Slack", category: .productivity, durationMinutes: 52, sessionCount: 14),
                    AppUsageEntry(id: "com.youtube", appName: "YouTube", category: .video, durationMinutes: 34, sessionCount: 5),
                    AppUsageEntry(id: "com.apple.notes", appName: "Notes", category: .productivity, durationMinutes: 22, sessionCount: 4)
                ]
            )
        default:
            snapshot = AwakeSampleData.sampleSnapshot()
        }
        persistSnapshot()
    }

    func startFocusTimer(minutes: Int) {
        let ends = Date().addingTimeInterval(TimeInterval(max(1, minutes) * 60))
        focusMinutesSelected = minutes
        activeFocusEndsAt = ends
        defaults.set(ends.timeIntervalSince1970, forKey: Keys.focusEndsAt)
        toastMessage = "Focus stretch started for \(minutes)m"

        Task {
            let center = UNUserNotificationCenter.current()
            let granted = (try? await center.requestAuthorization(options: [.alert, .sound])) ?? false
            guard granted else { return }
            center.removePendingNotificationRequests(withIdentifiers: ["awake.demo.focus.done"])
            let content = UNMutableNotificationContent()
            content.title = "Awake · Focus stretch complete"
            content.body = "Nice work taking \(minutes)m away from distractions."
            content.sound = .default
            let trigger = UNTimeIntervalNotificationTrigger(timeInterval: TimeInterval(max(60, minutes * 60)), repeats: false)
            try? await center.add(UNNotificationRequest(identifier: "awake.demo.focus.done", content: content, trigger: trigger))
        }
    }

    func stopFocusTimer() {
        activeFocusEndsAt = nil
        defaults.set(0.0, forKey: Keys.focusEndsAt)
        UNUserNotificationCenter.current().removePendingNotificationRequests(withIdentifiers: ["awake.demo.focus.done"])
        toastMessage = "Focus stretch ended"
    }

    private func persistSnapshot() {
        if let data = try? encoder.encode(snapshot) {
            defaults.set(data, forKey: Keys.snapshot)
        }
    }
}
