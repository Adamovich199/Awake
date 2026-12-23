import Foundation

/// App Group shared persistence between DayglassApp, DayglassReportExtension, and DayglassMonitorExtension.
public final class AppGroupStore {
    public static let suiteName = "group.app.dayglass.shared"
    public static let shared = AppGroupStore()

    private let defaults: UserDefaults
    private let encoder = JSONEncoder()
    private let decoder = JSONDecoder()

    private enum Keys {
        static let preferences = "dayglass_preferences"
        static let milestones = "dayglass_milestones"
        static let history = "dayglass_report_history"
        static let lastKnownTotalMinutes = "dayglass_last_known_total_minutes"
        static let lastKnownDateISO = "dayglass_last_known_date_iso"
    }

    public init(defaults: UserDefaults? = UserDefaults(suiteName: AppGroupStore.suiteName)) {
        self.defaults = defaults ?? .standard
    }

    public func loadPreferences() -> UserPreferences {
        guard let data = defaults.data(forKey: Keys.preferences),
              let prefs = try? decoder.decode(UserPreferences.self, from: data) else {
            return UserPreferences()
        }
        return prefs
    }

    public func savePreferences(_ prefs: UserPreferences) {
        if let data = try? encoder.encode(prefs) {
            defaults.set(data, forKey: Keys.preferences)
        }
    }

    public func recordMilestone(thresholdMinutes: Int, label: String, date: Date = Date()) {
        let isoDay = DayglassFormatters.todayISO(date)
        var list = loadMilestones()
        let record = MilestoneRecord(
            dateISO: isoDay,
            thresholdMinutes: thresholdMinutes,
            label: label,
            triggeredAtISO: ISO8601DateFormatter().string(from: date)
        )
        list.removeAll { $0.id == record.id }
        list.append(record)
        // Keep last 40 milestone events
        if list.count > 40 {
            list = Array(list.suffix(40))
        }
        if let data = try? encoder.encode(list) {
            defaults.set(data, forKey: Keys.milestones)
        }
        // Update today's high-water mark total minutes (allowed milestone count outside sandbox)
        let prevDate = defaults.string(forKey: Keys.lastKnownDateISO)
        let prevTotal = prevDate == isoDay ? defaults.integer(forKey: Keys.lastKnownTotalMinutes) : 0
        if thresholdMinutes >= prevTotal {
            defaults.set(isoDay, forKey: Keys.lastKnownDateISO)
            defaults.set(thresholdMinutes, forKey: Keys.lastKnownTotalMinutes)
        }
    }

    public func loadMilestones() -> [MilestoneRecord] {
        guard let data = defaults.data(forKey: Keys.milestones),
              let list = try? decoder.decode([MilestoneRecord].self, from: data) else {
            return []
        }
        return list.sorted { $0.triggeredAtISO > $1.triggeredAtISO }
    }

    public func loadTodayMilestoneMinutes() -> Int {
        guard defaults.string(forKey: Keys.lastKnownDateISO) == DayglassFormatters.todayISO() else {
            return 0
        }
        return defaults.integer(forKey: Keys.lastKnownTotalMinutes)
    }

    public func saveHistory(_ reports: [DailyReport]) {
        if let data = try? encoder.encode(reports) {
            defaults.set(data, forKey: Keys.history)
        }
    }

    public func loadHistory() -> [DailyReport] {
        guard let data = defaults.data(forKey: Keys.history),
              let list = try? decoder.decode([DailyReport].self, from: data) else {
            return []
        }
        return list.sorted { $0.dateISO < $1.dateISO }
    }
}
