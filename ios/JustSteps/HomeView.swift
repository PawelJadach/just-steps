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
                case .stats: StubTab(title: "Statystyki", detail: "Dystans, kalorie i historia — wkrótce.")
                case .challenges: StubTab(title: "Wyzwania", detail: "Cele dzienne i tygodniowe — wkrótce.")
                case .profile: StubTab(title: "Profil", detail: "Ustawienia i cele — wkrótce.")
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

    var body: some View {
        VStack(spacing: 20) {
            HStack {
                JuststepsWordmark(size: 18)
                Spacer()
                Image(systemName: "gearshape")
                    .foregroundStyle(JustepsColor.muted)
            }
            .padding(.horizontal)

            Spacer(minLength: 8)

            ZStack {
                Circle()
                    .stroke(JustepsColor.panel, lineWidth: 14)
                Circle()
                    .trim(from: 0, to: progress)
                    .stroke(JustepsColor.energy, style: StrokeStyle(lineWidth: 14, lineCap: .round))
                    .rotationEffect(.degrees(-90))
                VStack(spacing: 6) {
                    FootprintMark(size: 36)
                    Text("\(steps.todaySteps)")
                        .font(JustepsFont.bold(44))
                        .foregroundStyle(JustepsColor.ink)
                        .monospacedDigit()
                    Text("kroki")
                        .font(JustepsFont.regular(14))
                        .foregroundStyle(JustepsColor.muted)
                }
            }
            .frame(width: 240, height: 240)

            Text("Rób kroki. Osiągaj więcej.")
                .font(JustepsFont.bold(15))
                .foregroundStyle(JustepsColor.muted)

            Text(steps.statusLabel)
                .font(JustepsFont.regular(12))
                .foregroundStyle(JustepsColor.muted)
                .multilineTextAlignment(.center)
                .padding(.horizontal)

            if steps.isMock {
                Button("Dodaj +100 (demo)") {
                    steps.addMockSteps(100)
                }
                .font(JustepsFont.bold(14))
                .buttonStyle(.borderedProminent)
                .tint(JustepsColor.energy)
                .foregroundStyle(JustepsColor.bg)
            }

            Spacer()
        }
        .padding(.top, 12)
    }
}

struct StubTab: View {
    var title: String
    var detail: String

    var body: some View {
        VStack(spacing: 12) {
            Text(title)
                .font(JustepsFont.bold(24))
                .foregroundStyle(JustepsColor.ink)
            Text(detail)
                .font(JustepsFont.regular(15))
                .foregroundStyle(JustepsColor.muted)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 32)
        }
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
        .padding(.horizontal, 8)
        .padding(.top, 10)
        .padding(.bottom, 8)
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
