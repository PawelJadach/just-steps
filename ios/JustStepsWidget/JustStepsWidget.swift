import SwiftUI
import UIKit
import WidgetKit

struct JustStepsEntry: TimelineEntry {
    let date: Date
    let steps: Int
}

struct JustStepsProvider: TimelineProvider {
    func placeholder(in context: Context) -> JustStepsEntry {
        JustStepsEntry(date: Date(), steps: 7_524)
    }

    func getSnapshot(in context: Context, completion: @escaping (JustStepsEntry) -> Void) {
        // Gallery / locked snapshots must be instant — never wait on Core Motion.
        if context.isPreview {
            completion(JustStepsEntry(date: Date(), steps: StepSharedStore.loadTodayCount()))
            return
        }
        StepSharedStore.fetchTodayStepsFromPedometer { steps in
            completion(JustStepsEntry(date: Date(), steps: steps))
        }
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<JustStepsEntry>) -> Void) {
        let now = Date()
        StepSharedStore.fetchTodayStepsFromPedometer(now: now) { steps in
            let entry = JustStepsEntry(date: now, steps: steps)
            let next = Calendar.current.date(byAdding: .minute, value: 15, to: now)
                ?? now.addingTimeInterval(15 * 60)
            completion(Timeline(entries: [entry], policy: .after(next)))
        }
    }
}

struct JustStepsWidgetView: View {
    var entry: JustStepsEntry

    private var countFont: Font {
        if UIFont(name: "Montserrat", size: 28) != nil {
            return .custom("Montserrat", size: 28).weight(.bold)
        }
        return .system(size: 28, weight: .bold)
    }

    private var labelFont: Font {
        if UIFont(name: "Montserrat", size: 12) != nil {
            return .custom("Montserrat", size: 12).weight(.medium)
        }
        return .system(size: 12, weight: .medium)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Image("LogoMark")
                .resizable()
                .interpolation(.high)
                .scaledToFit()
                .frame(width: 22, height: 22)
                .accessibilityHidden(true)

            Spacer(minLength: 0)

            Text(formatted(entry.steps))
                .font(countFont)
                .foregroundStyle(Color(red: 57 / 255, green: 231 / 255, blue: 95 / 255))
                .minimumScaleFactor(0.6)
                .lineLimit(1)

            Text(String(localized: "widget_steps"))
                .font(labelFont)
                .foregroundStyle(Color(red: 166 / 255, green: 169 / 255, blue: 176 / 255))
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
        .containerBackground(for: .widget) {
            Color(red: 16 / 255, green: 17 / 255, blue: 20 / 255)
        }
        .accessibilityElement(children: .combine)
        .accessibilityLabel(String(localized: "widget_a11y \(formatted(entry.steps))"))
    }

    private func formatted(_ value: Int) -> String {
        let f = NumberFormatter()
        f.numberStyle = .decimal
        f.groupingSeparator = " "
        return f.string(from: NSNumber(value: value)) ?? "\(value)"
    }
}

struct JustStepsWidget: Widget {
    let kind = StepSharedStore.widgetKind

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: JustStepsProvider()) { entry in
            JustStepsWidgetView(entry: entry)
        }
        .configurationDisplayName("juststeps")
        .description(String(localized: "widget_description"))
        .supportedFamilies([.systemSmall])
    }
}

#Preview(as: .systemSmall) {
    JustStepsWidget()
} timeline: {
    JustStepsEntry(date: .now, steps: 7_524)
}
