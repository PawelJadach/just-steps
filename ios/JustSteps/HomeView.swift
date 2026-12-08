import SwiftUI

enum AppTab: Hashable {
    case start, stats, calendar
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
                case .stats: StatsTab()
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
                            Button("Zamknij") { showSettings = false }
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

    private var kcal: Int {
        Int(Double(steps.todaySteps) * 0.055)
    }

    private var streakLabel: String {
        let n = steps.goalStreakDays
        if n == 1 { return "1 dzień z rzędu" }
        return "\(n) dni z rzędu"
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 22) {
                HStack {
                    JuststepsWordmark(size: 16)
                    Spacer()
                    Text("DASHBOARD")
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
                    .accessibilityLabel("Ustawienia")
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
                        Text("STEPS TODAY")
                            .font(JustepsFont.bold(12))
                            .tracking(1.2)
                            .foregroundStyle(JustepsColor.muted)
                    }
                }
                .frame(width: 260, height: 260)
                .padding(.top, 8)

                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        Text("DAILY PROGRESS")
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
                    .accessibilityLabel("Seria celu: \(streakLabel)")
                }
                .padding(.horizontal, 8)

                HStack(spacing: 12) {
                    StatCard(
                        icon: "map.fill",
                        iconColor: JustepsColor.energy,
                        label: "DISTANCE",
                        value: String(format: "%.1f km", distanceKm)
                    )
                    StatCard(
                        icon: "flame.fill",
                        iconColor: Color(red: 1, green: 0.55, blue: 0.2),
                        label: "ENERGY",
                        value: "\(kcal) kcal"
                    )
                }
                .padding(.horizontal, 4)

                if steps.isMock {
                    Button("Dodaj +100 (demo)") {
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

struct StatsTab: View {
    @EnvironmentObject private var steps: StepStore

    private var week: [(key: String, date: Date, steps: Int)] {
        StepStats.lastSevenDays(history: steps.history, dayKey: steps.dayKey(for:))
    }

    private var hasHistory: Bool {
        StepStats.hasAnyHistory(steps.history)
    }

    private var weekdayFormatter: DateFormatter {
        let f = DateFormatter()
        f.locale = Locale(identifier: "pl_PL")
        f.dateFormat = "EE"
        return f
    }

    private var dayFormatter: DateFormatter {
        let f = DateFormatter()
        f.locale = Locale(identifier: "pl_PL")
        f.dateFormat = "d MMM"
        return f
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                Text("Statystyki")
                    .font(JustepsFont.bold(28))
                    .foregroundStyle(JustepsColor.ink)

                if !hasHistory {
                    VStack(alignment: .leading, spacing: 10) {
                        Text("Brak danych")
                            .font(JustepsFont.bold(16))
                            .foregroundStyle(JustepsColor.ink)
                        Text("Gdy zaczniesz zbierać kroki, zobaczysz tu historię, średnią i serie.")
                            .font(JustepsFont.regular(14))
                            .foregroundStyle(JustepsColor.muted)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(18)
                    .background(
                        RoundedRectangle(cornerRadius: 18, style: .continuous)
                            .fill(JustepsColor.panel)
                    )
                } else {
                    todayBlock
                    weekChart
                    metricsGrid
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(24)
            .padding(.bottom, 12)
        }
    }

    private var todayBlock: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("DZIŚ")
                .font(JustepsFont.bold(11))
                .tracking(1)
                .foregroundStyle(JustepsColor.muted)
            Text(steps.todaySteps.formatted(.number.grouping(.automatic)))
                .font(JustepsFont.bold(36))
                .foregroundStyle(JustepsColor.ink)
                .monospacedDigit()
            Text("kroków")
                .font(JustepsFont.regular(14))
                .foregroundStyle(JustepsColor.muted)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(18)
        .background(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .fill(JustepsColor.panel)
        )
    }

    private var weekChart: some View {
        let maxSteps = max(week.map(\.steps).max() ?? 0, 1)
        return VStack(alignment: .leading, spacing: 14) {
            Text("OSTATNIE 7 DNI")
                .font(JustepsFont.bold(11))
                .tracking(1)
                .foregroundStyle(JustepsColor.muted)

            HStack(alignment: .bottom, spacing: 10) {
                ForEach(week, id: \.key) { day in
                    VStack(spacing: 8) {
                        RoundedRectangle(cornerRadius: 6, style: .continuous)
                            .fill(day.steps > 0 ? JustepsColor.energy : JustepsColor.ringTrack)
                            .frame(height: max(8, 110 * CGFloat(day.steps) / CGFloat(maxSteps)))
                        Text(weekdayFormatter.string(from: day.date).replacingOccurrences(of: ".", with: ""))
                            .font(JustepsFont.bold(10))
                            .foregroundStyle(JustepsColor.muted)
                            .lineLimit(1)
                            .minimumScaleFactor(0.7)
                    }
                    .frame(maxWidth: .infinity)
                }
            }
            .frame(height: 140, alignment: .bottom)
        }
        .padding(18)
        .background(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .fill(JustepsColor.panel)
        )
    }

    private var metricsGrid: some View {
        let average = StepStats.averageStepsPerDay(in: week)
        let best = StepStats.bestDay(in: week)
        let total = StepStats.totalSteps(in: week)
        let streak = steps.goalStreakDays
        let longest = steps.longestGoalStreakDays

        return VStack(spacing: 12) {
            HStack(spacing: 12) {
                metricCard(
                    title: "Średnia / dzień",
                    value: average > 0 ? average.formatted(.number.grouping(.automatic)) : "—"
                )
                metricCard(
                    title: "Najlepszy dzień",
                    value: best.map { "\($0.steps.formatted(.number.grouping(.automatic)))" } ?? "—",
                    detail: best.map { dayFormatter.string(from: $0.date) }
                )
            }
            HStack(spacing: 12) {
                metricCard(
                    title: "Suma w tygodniu",
                    value: total.formatted(.number.grouping(.automatic))
                )
                metricCard(
                    title: "Seria",
                    value: streakLabel(streak)
                )
            }
            metricCard(
                title: "Najdłuższa seria",
                value: streakLabel(longest)
            )
        }
    }

    private func metricCard(title: String, value: String, detail: String? = nil) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(title.uppercased())
                .font(JustepsFont.bold(10))
                .tracking(0.8)
                .foregroundStyle(JustepsColor.muted)
            Text(value)
                .font(JustepsFont.bold(22))
                .foregroundStyle(JustepsColor.ink)
                .monospacedDigit()
            if let detail {
                Text(detail)
                    .font(JustepsFont.regular(12))
                    .foregroundStyle(JustepsColor.muted)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(JustepsColor.panel)
        )
    }

    private func streakLabel(_ n: Int) -> String {
        if n == 1 { return "1 dzień z rzędu" }
        return "\(n) dni z rzędu"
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
                Text("Ustawienia")
                    .font(JustepsFont.bold(28))
                    .foregroundStyle(JustepsColor.ink)

                VStack(alignment: .leading, spacing: 14) {
                    Text("Cel dzienny")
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

                        Text("kroków")
                            .font(JustepsFont.regular(14))
                            .foregroundStyle(JustepsColor.muted)
                    }

                    if let inlineMessage {
                        Text(inlineMessage)
                            .font(JustepsFont.regular(13))
                            .foregroundStyle(savedFlash ? JustepsColor.energy : Color(red: 1, green: 0.45, blue: 0.4))
                    }

                    Button(action: saveGoal) {
                        Text("Zapisz")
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
                    .accessibilityLabel("Zapisz cel dzienny")
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(18)
                .background(
                    RoundedRectangle(cornerRadius: 18, style: .continuous)
                        .fill(JustepsColor.panel)
                )

                VStack(alignment: .leading, spacing: 14) {
                    Text("Dane z Zdrowia")
                        .font(JustepsFont.bold(14))
                        .foregroundStyle(JustepsColor.ink)

                    Text("Opcjonalnie uzupełnij historię kroków z aplikacji Zdrowie (tylko odczyt, do 365 dni). Dzisiejszy wynik nadal liczy pedometr.")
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
                            Text(steps.healthImportBusy ? "Importowanie…" : "Importuj kroki z Zdrowia")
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
                    .accessibilityLabel("Importuj kroki z Zdrowia")

                    if let healthMessage = steps.healthImportMessage {
                        Text(healthMessage)
                            .font(JustepsFont.regular(13))
                            .foregroundStyle(
                                healthMessage.hasPrefix("Zaimportowano")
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
                Button("Gotowe") {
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
        guard let value = Int(digits) else {
            inlineMessage = "Podaj liczbę od 1 000 do 100 000."
            return
        }
        if StepStore.isValidGoal(value) {
            if !savedFlash {
                inlineMessage = nil
            }
        } else {
            inlineMessage = "Cel musi być między 1 000 a 100 000."
            savedFlash = false
        }
    }

    private func saveGoal() {
        let digits = goalText.filter(\.isNumber)
        guard !digits.isEmpty, let value = Int(digits) else {
            inlineMessage = "Podaj liczbę od 1 000 do 100 000."
            savedFlash = false
            return
        }
        guard StepStore.isValidGoal(value) else {
            inlineMessage = "Cel musi być między 1 000 a 100 000."
            savedFlash = false
            return
        }
        steps.setDailyGoal(value)
        goalText = "\(steps.dailyGoal)"
        goalFieldFocused = false
        savedFlash = true
        inlineMessage = "Zapisano"
    }
}

struct BottomNav: View {
    @Binding var tab: AppTab

    var body: some View {
        HStack {
            navItem(.start, "house.fill", "Start")
            navItem(.stats, "chart.bar.fill", "Statystyki")
            navItem(.calendar, "calendar", "Kalendarz")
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
