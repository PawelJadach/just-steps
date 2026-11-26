import SwiftUI
import UIKit

/// Justeps color + type tokens — match site CSS / docs/brand.md.
enum JustepsColor {
    /// Soft cool off-white ground `#F3F6F4`
    static let bg = Color(red: 243 / 255, green: 246 / 255, blue: 244 / 255)
    /// Charcoal text `#1A2420`
    static let ink = Color(red: 26 / 255, green: 36 / 255, blue: 32 / 255)
    /// Muted secondary `#5A6A62`
    static let muted = Color(red: 90 / 255, green: 106 / 255, blue: 98 / 255)
    /// Deep forest / teal primary `#1F6B56`
    static let primary = Color(red: 31 / 255, green: 107 / 255, blue: 86 / 255)
    /// Lime accent `#C8F04D` (sparingly)
    static let accent = Color(red: 200 / 255, green: 240 / 255, blue: 77 / 255)
}

enum JustepsFont {
    /// Display — Syne (bundled variable; PostScript name may vary by OS).
    static func display(_ size: CGFloat, weight: Font.Weight = .bold) -> Font {
        if UIFont(name: "Syne-Bold", size: size) != nil || UIFont(name: "Syne", size: size) != nil {
            return .custom("Syne", size: size).weight(weight)
        }
        return .system(size: size, weight: weight, design: .rounded)
    }

    /// Body — Manrope
    static func body(_ size: CGFloat, weight: Font.Weight = .medium) -> Font {
        if UIFont(name: "Manrope-Medium", size: size) != nil || UIFont(name: "Manrope", size: size) != nil {
            return .custom("Manrope", size: size).weight(weight)
        }
        return .system(size: size, weight: weight)
    }
}
