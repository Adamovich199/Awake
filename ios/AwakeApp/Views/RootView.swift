import SwiftUI
import AwakeShared

struct RootView: View {
    var body: some View {
        TabView {
            TodayView()
                .tabItem {
                    Label("Today", systemImage: "house.fill")
                }
            ReportView()
                .tabItem {
                    Label("Report", systemImage: "sparkles")
                }
            HistoryView()
                .tabItem {
                    Label("History", systemImage: "chart.bar.fill")
                }
            SettingsView()
                .tabItem {
                    Label("Tune", systemImage: "slider.horizontal.3")
                }
        }
        .tint(AwakeColors.amber)
    }
}
