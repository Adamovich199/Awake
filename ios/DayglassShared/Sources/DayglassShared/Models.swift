import Foundation

public enum AppCategory: String, Codable, CaseIterable, Sendable {
    case social = "SOCIAL"
    case video = "VIDEO"
    case games = "GAMES"
    case messaging = "MESSAGING"
    case productivity = "PRODUCTIVITY"
    case reading = "READING"
    case utilities = "UTILITIES"
    case other = "OTHER"

    public var displayLabel: String {
        switch self {
        case .social: return "Social"
        case .video: return "Video & Media"
        case .games: return "Games"
        case .messaging: return "Messaging"
        case .productivity: return "Productivity"
        case .reading: return "Reading & News"
        case .utilities: return "Utilities"
        case .other: return "Other"
        }
    }

    public var hexColor: UInt32 {
        switch self {
        case .social: return 0xFF7E6B
        case .video: return 0xF5A65B
        case .games: return 0xF06A78
        case .messaging: return 0x9B8CFF
        case .productivity: return 0x68C7A0
        case .reading: return 0x64B5F6
        case .utilities: return 0x7E8799
        case .other: return 0x9C9FA9
        }
    }

    public var drainWeight: Double {
        switch self {
        case .social: return 1.0
        case .video: return 0.9
        case .games: return 1.0
        case .messaging: return 0.45
        case .productivity: return 0.0
        case .reading: return 0.1
        case .utilities: return 0.15
        case .other: return 0.5
        }
    }

    public static func fromAppleCategoryName(_ rawName: String?) -> AppCategory {
        guard let lower = rawName?.lowercased() else { return .other }
        if lower.contains("social") { return .social }
        if lower.contains("entertain") || lower.contains("video") || lower.contains("photo") || lower.contains("music") {
            return .video
        }
        if lower.contains("game") { return .games }
        if lower.contains("message") || lower.contains("communication") { return .messaging }
        if lower.contains("productiv") || lower.contains("business") || lower.contains("developer") { return .productivity }
        if lower.contains("reading") || lower.contains("news") || lower.contains("book") || lower.contains("education") {
            return .reading
        }
        if lower.contains("utilit") || lower.contains("navigation") || lower.contains("travel") { return .utilities }
        return .other
    }
}

public enum RhythmArchetype: String, Codable, Sendable {
    case dawnKeeper = "DAWN_KEEPER"
    case deepDiver = "DEEP_DIVER"
    case steadyFlow = "STEADY_FLOW"
    case busySpark = "BUSY_SPARK"
    case nightOwl = "NIGHT_OWL"
    case driftDay = "DRIFT_DAY"
    case gentlePause = "GENTLE_PAUSE"

    public var displayLabel: String {
        switch self {
        case .dawnKeeper: return "Dawn Keeper"
        case .deepDiver: return "Deep Diver"
        case .steadyFlow: return "Steady Flow"
        case .busySpark: return "Busy Spark"
        case .nightOwl: return "Night Owl"
        case .driftDay: return "Drift Day"
        case .gentlePause: return "Gentle Pause"
        }
    }

    public var subtitle: String {
        switch self {
        case .dawnKeeper: return "Calm morning, guarded attention."
        case .deepDiver: return "Few pickups, long intentional stretches."
        case .steadyFlow: return "Balanced screen rhythm all day."
        case .busySpark: return "Frequent quick checks broke your flow."
        case .nightOwl: return "Late-night glow pulled focus past bedtime."
        case .driftDay: return "Screen time drifted well beyond your goal."
        case .gentlePause: return "A mixed day with clear room to breathe."
        }
    }

    public var accentHex: UInt32 {
        switch self {
        case .dawnKeeper: return 0x68C7A0
        case .deepDiver: return 0x64B5F6
        case .steadyFlow: return 0xF5A65B
        case .busySpark: return 0xFF7E6B
        case .nightOwl: return 0x9B8CFF
        case .driftDay: return 0xF06A78
        case .gentlePause: return 0x9C9FA9
        }
    }
}

public struct AppUsageEntry: Identifiable, Codable, Hashable, Sendable {
    public let id: String
    public let appName: String
    public let category: AppCategory
    public let durationMinutes: Int
    public let sessionCount: Int
    public let dailyLimitMinutes: Int?

    public init(
        id: String,
        appName: String,
        category: AppCategory,
        durationMinutes: Int,
        sessionCount: Int,
        dailyLimitMinutes: Int? = nil
    ) {
        self.id = id
        self.appName = appName
        self.category = category
        self.durationMinutes = durationMinutes
        self.sessionCount = sessionCount
        self.dailyLimitMinutes = dailyLimitMinutes
    }
}

public struct CategoryBreakdown: Identifiable, Codable, Hashable, Sendable {
    public var id: String { category.rawValue }
    public let category: AppCategory
    public let durationMinutes: Int
    public let percentage: Int

    public init(category: AppCategory, durationMinutes: Int, percentage: Int) {
        self.category = category
        self.durationMinutes = durationMinutes
        self.percentage = percentage
    }
}

public struct DailyUsageSnapshot: Codable, Sendable {
    public let dateISO: String
    public let totalMinutes: Int
    public let unlockCount: Int
    public let sessionCount: Int
    public let longestBreakMinutes: Int
    public let firstActiveMinuteOfDay: Int?
    public let hourlyMinutes: [Int]
    public let apps: [AppUsageEntry]

    public init(
        dateISO: String,
        totalMinutes: Int,
        unlockCount: Int,
        sessionCount: Int,
        longestBreakMinutes: Int,
        firstActiveMinuteOfDay: Int?,
        hourlyMinutes: [Int],
        apps: [AppUsageEntry]
    ) {
        self.dateISO = dateISO
        self.totalMinutes = totalMinutes
        self.unlockCount = unlockCount
        self.sessionCount = sessionCount
        self.longestBreakMinutes = longestBreakMinutes
        self.firstActiveMinuteOfDay = firstActiveMinuteOfDay
        self.hourlyMinutes = hourlyMinutes
        self.apps = apps
    }
}

public struct DailyReport: Identifiable, Codable, Sendable {
    public var id: String { dateISO }
    public let dateISO: String
    public let platform: String
    public let totalMinutes: Int
    public let dailyGoalMinutes: Int
    public let focusScore: Int
    public let archetype: RhythmArchetype
    public let unlockCount: Int
    public let sessionCount: Int
    public let longestBreakMinutes: Int
    public let firstActiveMinuteOfDay: Int?
    public let peakHour: Int
    public let deltaFromPreviousMinutes: Int?
    public let streakDaysUnderGoal: Int
    public let hourlyMinutes: [Int]
    public let categories: [CategoryBreakdown]
    public let topApps: [AppUsageEntry]
    public let headline: String
    public let narrative: String
    public let tip: String
}

public struct UserPreferences: Codable, Sendable {
    public var dailyGoalMinutes: Int
    public var reportHour: Int
    public var reportMinute: Int
    public var dailyReportEnabled: Bool

    public init(
        dailyGoalMinutes: Int = 240,
        reportHour: Int = 21,
        reportMinute: Int = 0,
        dailyReportEnabled: Bool = true
    ) {
        self.dailyGoalMinutes = dailyGoalMinutes
        self.reportHour = reportHour
        self.reportMinute = reportMinute
        self.dailyReportEnabled = dailyReportEnabled
    }
}

public struct MilestoneRecord: Identifiable, Codable, Sendable {
    public var id: String { "\(dateISO)-\(thresholdMinutes)" }
    public let dateISO: String
    public let thresholdMinutes: Int
    public let label: String
    public let triggeredAtISO: String

    public init(dateISO: String, thresholdMinutes: Int, label: String, triggeredAtISO: String) {
        self.dateISO = dateISO
        self.thresholdMinutes = thresholdMinutes
        self.label = label
        self.triggeredAtISO = triggeredAtISO
    }
}

public enum DayglassFormatters {
    public static func formatMinutes(_ minutes: Int) -> String {
        let safe = max(0, minutes)
        let h = safe / 60
        let m = safe % 60
        if h > 0 && m > 0 { return "\(h)h \(m)m" }
        if h > 0 { return "\(h)h" }
        return "\(m)m"
    }

    public static func formatMinuteOfDay(_ minuteOfDay: Int?) -> String {
        guard let raw = minuteOfDay else { return "—" }
        let clamped = min(max(0, raw), 1439)
        let h24 = clamped / 60
        let m = clamped % 60
        let suffix = h24 < 12 ? "AM" : "PM"
        let h12 = h24 == 0 ? 12 : (h24 > 12 ? h24 - 12 : h24)
        return String(format: "%d:%02d %@", h12, m, suffix)
    }

    public static func formatHourLabel(_ hour24: Int) -> String {
        let h = min(max(0, hour24), 23)
        switch h {
        case 0: return "12 AM"
        case 12: return "12 PM"
        case 1...11: return "\(h) AM"
        default: return "\(h - 12) PM"
        }
    }

    public static func todayISO(_ date: Date = Date()) -> String {
        let fmt = DateFormatter()
        fmt.dateFormat = "yyyy-MM-dd"
        fmt.locale = Locale(identifier: "en_US_POSIX")
        return fmt.string(from: date)
    }
}
