import SwiftUI

/// Minimal Justeps wordmark: Ju + stacked st/st + eps.
struct JustepsMark: View {
    var size: CGFloat = 36

    var body: some View {
        HStack(alignment: .center, spacing: 0) {
            Text("Ju")
                .font(JustepsFont.display(size, weight: .heavy))
                .foregroundStyle(JustepsColor.ink)
            VStack(spacing: -2) {
                Text("st")
                Text("st")
            }
            .font(JustepsFont.display(size * 0.45, weight: .heavy))
            .foregroundStyle(JustepsColor.primary)
            .padding(.horizontal, 2)
            Text("eps")
                .font(JustepsFont.display(size, weight: .heavy))
                .foregroundStyle(JustepsColor.ink)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Justeps")
    }
}

#Preview {
    JustepsMark()
        .padding()
        .background(JustepsColor.bg)
}
