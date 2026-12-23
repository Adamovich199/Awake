import SwiftUI
import DayglassShared

struct GlassCard<Content: View>: View {
    let content: Content

    init(@ViewBuilder content: () -> Content) {
        self.content = content()
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            content
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(DayglassColors.surface)
        .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 24, style: .continuous)
                .stroke(DayglassColors.borderSubtle, lineWidth: 1)
        )
    }
}

struct DayglassRingView: View {
    let totalMinutes: Int
    let goalMinutes: Int
    let categories: [CategoryBreakdown]

    var body: some View {
        let safeGoal = max(1, goalMinutes)
        let fraction = min(1.0, Double(totalMinutes) / Double(safeGoal))
        let isOver = totalMinutes > safeGoal

        ZStack {
            Circle()
                .trim(from: 0, to: 0.75)
                .stroke(Color(hex: 0x232733), style: StrokeStyle(lineWidth: 18, lineCap: .round))
                .rotationEffect(.degrees(135))

            Circle()
                .trim(from: 0, to: max(0.01, 0.75 * fraction))
                .stroke(
                    LinearGradient(
                        colors: isOver ? [DayglassColors.coral, DayglassColors.rose] : [DayglassColors.amber, DayglassColors.coral],
                        startPoint: .leading,
                        endPoint: .trailing
                    ),
                    style: StrokeStyle(lineWidth: 18, lineCap: .round)
                )
                .rotationEffect(.degrees(135))
                .animation(.easeInOut(duration: 0.8), value: fraction)

            VStack(spacing: 4) {
                Text("TODAY ON GLASS")
                    .font(.caption2.weight(.semibold))
                    .tracking(1.0)
                    .foregroundColor(DayglassColors.textMuted)
                Text(DayglassFormatters.formatMinutes(totalMinutes))
                    .font(.system(size: 38, weight: .bold, design: .rounded))
                    .foregroundColor(isOver ? DayglassColors.rose : DayglassColors.textPrimary)
                let delta = safeGoal - totalMinutes
                Text(delta >= 0 ? "\(DayglassFormatters.formatMinutes(delta)) left of \(DayglassFormatters.formatMinutes(safeGoal))" : "\(DayglassFormatters.formatMinutes(-delta)) past goal")
                    .font(.caption)
                    .foregroundColor(delta >= 0 ? DayglassColors.sage : DayglassColors.coral)
            }
        }
        .frame(width: 224, height: 224)
    }
}

struct MetricPillView: View {
    let label: String
    let value: String
    let accent: Color

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(label.uppercased())
                .font(.caption2.weight(.medium))
                .foregroundColor(DayglassColors.textMuted)
            Text(value)
                .font(.headline.weight(.bold))
                .foregroundColor(accent)
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(DayglassColors.surfaceElevated)
        .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
    }
}

struct HourlyRhythmView: View {
    let hourlyMinutes: [Int]

    var body: some View {
        let maxVal = max(15, hourlyMinutes.max() ?? 15)
        VStack(spacing: 8) {
            HStack(alignment: .bottom, spacing: 4) {
                ForEach(0..<24, id: \.self) { hour in
                    let mins = hour < hourlyMinutes.count ? hourlyMinutes[hour] : 0
                    let ratio = CGFloat(mins) / CGFloat(maxVal)
                    let barColor: Color = {
                        if mins == 0 { return Color(hex: 0x232733) }
                        if hour >= 22 || hour <= 4 { return DayglassColors.lavender }
                        if mins >= 40 { return DayglassColors.rose }
                        if mins >= 25 { return DayglassColors.coral }
                        return DayglassColors.amber
                    }()
                    RoundedRectangle(cornerRadius: 4, style: .continuous)
                        .fill(barColor)
                        .frame(maxWidth: .infinity)
                        .frame(height: mins == 0 ? 4 : max(8, ratio * 88))
                }
            }
            .frame(height: 92, alignment: .bottom)

            HStack {
                ForEach(["12A", "6A", "12P", "6P", "11P"], id: \.self) { label in
                    Text(label)
                        .font(.caption2)
                        .foregroundColor(DayglassColors.textMuted)
                    if label != "11P" { Spacer() }
                }
            }
        }
    }
}
