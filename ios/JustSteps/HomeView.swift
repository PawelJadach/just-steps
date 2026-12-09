import SwiftUI

enum AppTab: Hashable {
    case start, calendar
}

struct HomeView: View {
    @EnvironmentObject private var steps: StepStore
    @Environment(\.scenePhase) private var scenePhase
    @State private var tab: AppTab = .start
    @State private var showSettings = false

    var body: some View {
        VStack(spacing: 0) {
            Group {
                switch tab {
                case .start: StartTab(onOpenSettings: { showSettings = true })
                case .calendar: CalendarTab()
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)

            BottomNav(tab: $tab)
        }
        .background(JustepsColor.bg.ignoresSafeArea())
        .preferredColorScheme(.dark)
        .onAppear { steps.start() }
        .onChange(of: scenePhase) { _, phase in
            if phase == .active {
                steps.onForeground()
            }
        }
        .sheet(isPresented: $showSettings) {
            NavigationStack {
                SettingsTab()
                    .toolbar {
                        ToolbarItem(placement: .topBarTrailing) {
                            Button(String(localized: "close")) { showSettings = false }
                                .font(JustepsFont.bold(15))
                                .foregroundStyle(JustepsColor.energy)
                        }
                    }
            }
            .preferredColorScheme(.dark)
            .environmentObject(steps)
        }
    }
}

struct StartTab: View {
    @EnvironmentObject private var steps: StepStore
    var onOpenSettings: () -> Void

    private var progress: Double {
        min(1, Double(steps.todaySteps) / Double(max(steps.dailyGoal, 1)))
    }

    private var distanceKm: Double {
        Double(steps.todaySteps) * 0.00072
    }

    private var streakLabel: String {
        let n = steps.goalStreakDays
        if n == 1 { return String(localized: "streak_one") }
        return String(localized: "streak_many \(n)")
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 22) {
                HStack {
                    JuststepsWordmark(size: 16)
                    Spacer()
                    Text(String(localized: "dashboard"))
                        .font(JustepsFont.bold(13))
                        .tracking(1.4)
                        .foregroundStyle(JustepsColor.ink)
                    Spacer()
                    Button(action: onOpenSettings) {
                        Image(systemName: "gearshape")
                            .font(.system(size: 16, weight: .medium))
                            .foregroundStyle(JustepsColor.muted)
                            .frame(width: 72, alignment: .trailing)
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(String(localized: "settings"))
                }
                .padding(.horizontal, 4)

                ZStack {
                    Circle()
                        .stroke(JustepsColor.ringTrack, lineWidth: 16)
                    Circle()
                        .trim(from: 0, to: progress)
                        .stroke(JustepsColor.energy, style: StrokeStyle(lineWidth: 16, lineCap: .round))
                        .rotationEffect(.degrees(-90))
                    VStack(spacing: 8) {
                        FootprintMark(size: 40)
                        Text(steps.todaySteps.formatted(.number.grouping(.automatic)))
                            .font(JustepsFont.bold(48))
                            .foregroundStyle(JustepsColor.ink)
                            .monospacedDigit()
                        Text(String(localized: "steps_today"))
                            .font(JustepsFont.bold(12))
                            .tracking(1.2)
                            .foregroundStyle(JustepsColor.muted)
                    }
                }
                .frame(width: 260, height: 260)
                .padding(.top, 8)

                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        Text(String(localized: "daily_progress"))
                            .font(JustepsFont.bold(11))
                            .tracking(1)
                            .foregroundStyle(JustepsColor.muted)
                        Spacer()
                        Text("\(Int(progress * 100))%")
                            .font(JustepsFont.bold(12))
                            .foregroundStyle(JustepsColor.energy)
                    }
                    GeometryReader { geo in
                        ZStack(alignment: .leading) {
                            Capsule()
                                .fill(JustepsColor.ringTrack)
                            Capsule()
                                .fill(JustepsColor.energy)
                                .frame(width: max(8, geo.size.width * progress))
                        }
                    }
                    .frame(height: 8)

                    HStack(spacing: 8) {
                        Image(systemName: "flame.fill")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(JustepsColor.energy)
                        Text(streakLabel)
                            .font(JustepsFont.bold(13))
                            .foregroundStyle(JustepsColor.ink)
                    }
                    .padding(.top, 2)
                    .accessibilityLabel(String(localized: "goal_streak_a11y \(streakLabel)"))
                }
                .padding(.horizontal, 8)

                StatCard(
                    icon: "map.fill",
                    iconColor: JustepsColor.energy,
                    label: String(localized: "distance"),
                    value: String(format: String(localized: "distance_km %.1f"), distanceKm)
                )
                .padding(.horizontal, 4)

                if steps.isMock {
                    Button(String(localized: "add_demo_steps")) {
                        steps.addMockSteps(100)
                    }
                    .font(JustepsFont.bold(14))
                    .buttonStyle(.borderedProminent)
                    .tint(JustepsColor.energy)
                    .foregroundStyle(JustepsColor.bg)
                }
            }
            .padding(.horizontal, 20)
            .padding(.top, 8)
            .padding(.bottom, 24)
        }
    }
}

struct StatCard: View {
    var icon: String
    var iconColor: Color
    var label: String
    var value: String

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Image(systemName: icon)
                .font(.system(size: 18, weight: .semibold))
                .foregroundStyle(iconColor)
            Text(label)
                .font(JustepsFont.bold(10))
                .tracking(1)
                .foregroundStyle(JustepsColor.muted)
            Text(value)
                .font(JustepsFont.bold(20))
                .foregroundStyle(JustepsColor.ink)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .fill(JustepsColor.panel)
        )
    }
}

struct SettingsTab: View {
    @EnvironmentObject private var steps: StepStore
    @State private var goalText = ""
    @State private var inlineMessage: String?
    @State private var savedFlash = false
    @FocusState private var goalFieldFocused: Bool

    private var parsedGoal: Int? {
        let digits = goalText.filter(\.isNumber)
        guard !digits.isEmpty, let value = Int(digits) else { return nil }
        return value
    }

    private var canSave: Bool {
        guard let value = parsedGoal else { return false }
        return StepStore.isValidGoal(value) && value != steps.dailyGoal
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                Text(String(localized: "settings"))
                    .font(JustepsFont.bold(28))
                    .foregroundStyle(JustepsColor.ink)

                VStack(alignment: .leading, spacing: 14) {
                    Text(String(localized: "daily_goal"))
                        .font(JustepsFont.bold(14))
                        .foregroundStyle(JustepsColor.ink)

                    HStack(alignment: .firstTextBaseline, spacing: 10) {
                        TextField("", text: $goalText)
                            .keyboardType(.numberPad)
                            .font(JustepsFont.bold(28))
                            .foregroundStyle(JustepsColor.ink)
                            .monospacedDigit()
                            .focused($goalFieldFocused)
                            .padding(.horizontal, 14)
                            .padding(.vertical, 12)
                            .background(
                                RoundedRectangle(cornerRadius: 12, style: .continuous)
                                    .fill(JustepsColor.bg)
                            )
                            .overlay(
                                RoundedRectangle(cornerRadius: 12, style: .continuous)
                                    .stroke(JustepsColor.ringTrack, lineWidth: 1)
                            )
                            .onChange(of: goalText) { _, _ in
                                savedFlash = false
                                refreshInlineMessage()
                            }

                        Text(String(localized: "steps_unit"))
                            .font(JustepsFont.regular(14))
                            .foregroundStyle(JustepsColor.muted)
                    }

                    if let inlineMessage {
                        Text(inlineMessage)
                            .font(JustepsFont.regular(13))
                            .foregroundStyle(savedFlash ? JustepsColor.energy : Color(red: 1, green: 0.45, blue: 0.4))
                    }

                    Button(action: saveGoal) {
                        Text(String(localized: "save"))
                            .font(JustepsFont.bold(15))
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 14)
                            .foregroundStyle(canSave ? JustepsColor.bg : JustepsColor.muted)
                            .background(
                                RoundedRectangle(cornerRadius: 14, style: .continuous)
                                    .fill(canSave ? JustepsColor.energy : JustepsColor.ringTrack)
                            )
                    }
                    .disabled(!canSave)
                    .accessibilityLabel(String(localized: "save_daily_goal_a11y"))
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(18)
                .background(
                    RoundedRectangle(cornerRadius: 18, style: .continuous)
                        .fill(JustepsColor.panel)
                )

                VStack(alignment: .leading, spacing: 14) {
                    Text(String(localized: "health_data"))
                        .font(JustepsFont.bold(14))
                        .foregroundStyle(JustepsColor.ink)

                    Text(String(localized: "health_import_help"))
                        .font(JustepsFont.regular(13))
                        .foregroundStyle(JustepsColor.muted)

                    Button {
                        Task { _ = await steps.importStepsFromHealth() }
                    } label: {
                        HStack {
                            if steps.healthImportBusy {
                                ProgressView()
                                    .tint(JustepsColor.bg)
                            }
                            Text(steps.healthImportBusy
                                 ? String(localized: "health_importing")
                                 : String(localized: "health_import_button"))
                                .font(JustepsFont.bold(15))
                        }
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 14)
                        .foregroundStyle(steps.healthImportBusy ? JustepsColor.muted : JustepsColor.bg)
                        .background(
                            RoundedRectangle(cornerRadius: 14, style: .continuous)
                                .fill(steps.healthImportBusy ? JustepsColor.ringTrack : JustepsColor.energy)
                        )
                    }
                    .disabled(steps.healthImportBusy)
                    .accessibilityLabel(String(localized: "health_import_button"))

                    if let healthMessage = steps.healthImportMessage {
                        Text(healthMessage)
                            .font(JustepsFont.regular(13))
                            .foregroundStyle(
                                steps.healthImportSucceeded
                                    ? JustepsColor.energy
                                    : Color(red: 1, green: 0.45, blue: 0.4)
                            )
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(18)
                .background(
                    RoundedRectangle(cornerRadius: 18, style: .continuous)
                        .fill(JustepsColor.panel)
                )
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(24)
        }
        .toolbar {
            ToolbarItemGroup(placement: .keyboard) {
                Spacer()
                Button(String(localized: "done")) {
                    goalFieldFocused = false
                }
                .font(JustepsFont.bold(15))
                .foregroundStyle(JustepsColor.energy)
            }
        }
        .onAppear {
            goalText = "\(steps.dailyGoal)"
            inlineMessage = nil
            savedFlash = false
        }
    }

    private func refreshInlineMessage() {
        let digits = goalText.filter(\.isNumber)
        if digits.isEmpty {
            inlineMessage = nil
            return
        }
        guard Int(digits) != nil else {
            inlineMessage = String(localized: "goal_enter_number")
            return
        }
        if let value = Int(digits), StepStore.isValidGoal(value) {
            if !savedFlash {
                inlineMessage = nil
            }
        } else {
            inlineMessage = String(localized: "goal_range_error")
            savedFlash = false
        }
    }

    private func saveGoal() {
        let digits = goalText.filter(\.isNumber)
        guard !digits.isEmpty, let value = Int(digits) else {
            inlineMessage = String(localized: "goal_enter_number")
            savedFlash = false
            return
        }
        guard StepStore.isValidGoal(value) else {
            inlineMessage = String(localized: "goal_range_error")
            savedFlash = false
            return
        }
        steps.setDailyGoal(value)
        goalText = "\(steps.dailyGoal)"
        goalFieldFocused = false
        savedFlash = true
        inlineMessage = String(localized: "saved")
    }
}

struct BottomNav: View {
    @Binding var tab: AppTab

    var body: some View {
        HStack {
            navItem(.start, "house.fill", String(localized: "tab_start"))
            navItem(.calendar, "calendar", String(localized: "tab_calendar"))
        }
        .padding(.horizontal, 6)
        .padding(.top, 10)
        .padding(.bottom, 10)
        .background(JustepsColor.panel.ignoresSafeArea(edges: .bottom))
    }

    private func navItem(_ value: AppTab, _ icon: String, _ label: String) -> some View {
        Button {
            tab = value
        } label: {
            VStack(spacing: 4) {
                Image(systemName: icon)
                    .font(.system(size: 18, weight: .semibold))
                Text(label)
                    .font(JustepsFont.regular(10))
            }
            .foregroundStyle(tab == value ? JustepsColor.energy : JustepsColor.muted)
            .frame(maxWidth: .infinity)
        }
        .buttonStyle(.plain)
    }
}

#Preview {
    HomeView()
        .environmentObject(StepStore())
}
