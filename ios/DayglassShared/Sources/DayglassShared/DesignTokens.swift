import SwiftUI

public enum DayglassColors {
    public static let background = Color(hex: 0x0D0E12)
    public static let surface = Color(hex: 0x16181F)
    public static let surfaceElevated = Color(hex: 0x1E212B)
    public static let borderSubtle = Color.white.opacity(0.08)
    public static let textPrimary = Color(hex: 0xF4F2EE)
    public static let textSecondary = Color(hex: 0x9C9FA9)
    public static let textMuted = Color(hex: 0x6D717D)
    public static let amber = Color(hex: 0xF5A65B)
    public static let coral = Color(hex: 0xFF7E6B)
    public static let sage = Color(hex: 0x68C7A0)
    public static let lavender = Color(hex: 0x9B8CFF)
    public static let sky = Color(hex: 0x64B5F6)
    public static let rose = Color(hex: 0xF06A78)
}

public extension Color {
    init(hex: UInt32, alpha: Double = 1.0) {
        let r = Double((hex >> 16) & 0xFF) / 255.0
        let g = Double((hex >> 8) & 0xFF) / 255.0
        let b = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: r, green: g, blue: b, opacity: alpha)
    }
}
