import SwiftUI

enum AppTab: Hashable {
    case start, stats, challenges, profile
}

struct HomeView: View {
    @EnvironmentObject private var steps: StepStore
    @State private var tab: AppTab = .start
    private let goal = 10_000

    var body: some View {
        VStack(spacing: 0) {
            Group {
                switch tab {
                case .start: StartTab(goal: goal)
                case .stats: StatsStub()
                case .challenges: ChallengesStub()
                case .profile: ProfileStub()
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)

            BottomNav(tab: $tab)
        }
        .background(JustepsColor.bg.ignoresSafeArea())
        .preferredColorScheme(.dark)
        .onAppear { steps.start() }
    }
}

struct StartTab: View {
    @EnvironmentObject private var steps: StepStore
    var goal: Int

    private var progress: Double {
        min(1, Double(steps.todaySteps) / Double(max(goal, 1)))
    }

    private var distanceKm: Double {
        Double(steps.todaySteps) * 0.00072
    }

    private var kcal: Int {
        Int(Double(steps.todaySteps) * 0.055)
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
                    Image(systemName: "gearshape")
                        .font(.system(size: 16, weight: .medium))
                        .foregroundStyle(JustepsColor.muted)
                        .frame(width: 72, alignment: .trailing)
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
                }
                .padding(.horizontal, 8)

                HStack(spacing: 12) {
                    StatCard(
                        icon: "map.fill",
                        iconColor: JustepsColor.energy,
                        label: "DISTANCE",
                        value: String(format: "%.1f km", distanceKm),
                    )
                    StatCard(
                        icon: "flame.fill",
                        iconColor: Color(red: 1, green: 0.55, blue: 0.2),
                        label: "ENERGY",
                        value: "\(kcal) kcal",
                    )
                }
                .padding(.horizontal, 4)

                Text("Rób kroki. Osiągaj więcej.")
                    .font(JustepsFont.bold(14))
                    .foregroundStyle(JustepsColor.muted)
                    .padding(.top, 4)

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

struct StatsStub: View {
    var body: some View {
        StubScaffold(title: "Statystyki", detail: "Dystans, kalorie i historia aktywności.") {
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .fill(JustepsColor.panel)
                .frame(height: 140)
                .overlay {
                    HStack(spacing: 18) {
                        ForEach([0.45, 0.7, 0.55, 0.9, 0.6, 0.8, 0.75], id: \.self) { h in
                            RoundedRectangle(cornerRadius: 6)
                                .fill(JustepsColor.energy.opacity(0.35 + h * 0.65))
                                .frame(width: 18, height: 90 * h)
                        }
                    }
                    .frame(maxHeight: .infinity, alignment: .bottom)
                    .padding(.bottom, 16)
                }
        }
    }
}

struct ChallengesStub: View {
    var body: some View {
        StubScaffold(title: "Wyzwania", detail: "Cele dzienne i tygodniowe.") {
            VStack(spacing: 10) {
                ChallengeRow(title: "10 000 kroków", subtitle: "Cel dzienny", progress: 0.75)
                ChallengeRow(title: "50 km w tygodniu", subtitle: "Cel tygodniowy", progress: 0.4)
            }
        }
    }
}

struct ChallengeRow: View {
    var title: String
    var subtitle: String
    var progress: Double

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(title)
                .font(JustepsFont.bold(15))
                .foregroundStyle(JustepsColor.ink)
            Text(subtitle)
                .font(JustepsFont.regular(12))
                .foregroundStyle(JustepsColor.muted)
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    Capsule().fill(JustepsColor.ringTrack)
                    Capsule().fill(JustepsColor.energy).frame(width: geo.size.width * progress)
                }
            }
            .frame(height: 6)
        }
        .padding(16)
        .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(JustepsColor.panel))
    }
}

struct ProfileStub: View {
    var body: some View {
        StubScaffold(title: "Profil", detail: "Ustawienia, cele i personalizacja.") {
            VStack(alignment: .leading, spacing: 12) {
                ProfileRow(label: "Cel dzienny", value: "10 000")
                ProfileRow(label: "Jednostki", value: "km / kcal")
                ProfileRow(label: "Powiadomienia", value: "Wkrótce")
            }
            .padding(16)
            .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(JustepsColor.panel))
        }
    }
}

struct ProfileRow: View {
    var label: String
    var value: String

    var body: some View {
        HStack {
            Text(label)
                .font(JustepsFont.regular(14))
                .foregroundStyle(JustepsColor.muted)
            Spacer()
            Text(value)
                .font(JustepsFont.bold(14))
                .foregroundStyle(JustepsColor.ink)
        }
    }
}

struct StubScaffold<Content: View>: View {
    var title: String
    var detail: String
    @ViewBuilder var content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text(title)
                .font(JustepsFont.bold(28))
                .foregroundStyle(JustepsColor.ink)
            Text(detail)
                .font(JustepsFont.regular(14))
                .foregroundStyle(JustepsColor.muted)
            content
            Spacer()
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(24)
    }
}

struct BottomNav: View {
    @Binding var tab: AppTab

    var body: some View {
        HStack {
            navItem(.start, "house.fill", "Start")
            navItem(.stats, "chart.bar.fill", "Statystyki")
            navItem(.challenges, "trophy.fill", "Wyzwania")
            navItem(.profile, "person.fill", "Profil")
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
