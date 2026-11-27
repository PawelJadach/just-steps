import SwiftUI
import UIKit

enum JustepsColor {
    /// Energy Green `#39E75F`
    static let energy = Color(red: 57 / 255, green: 231 / 255, blue: 95 / 255)
    /// Deep Black `#101114`
    static let bg = Color(red: 16 / 255, green: 17 / 255, blue: 20 / 255)
    /// Pure White `#FFFFFF`
    static let ink = Color.white
    /// Neutral Gray `#A6A9B0`
    static let muted = Color(red: 166 / 255, green: 169 / 255, blue: 176 / 255)
    /// Panel
    static let panel = Color(red: 24 / 255, green: 26 / 255, blue: 31 / 255)
    /// Ring / progress track
    static let ringTrack = Color(red: 42 / 255, green: 46 / 255, blue: 56 / 255)
}

enum JustepsFont {
    static func bold(_ size: CGFloat) -> Font {
        if UIFont(name: "Montserrat-Bold", size: size) != nil || UIFont(name: "Montserrat", size: size) != nil {
            return .custom("Montserrat", size: size).weight(.bold)
        }
        return .system(size: size, weight: .bold)
    }

    static func regular(_ size: CGFloat) -> Font {
        if UIFont(name: "Montserrat-Regular", size: size) != nil || UIFont(name: "Montserrat", size: size) != nil {
            return .custom("Montserrat", size: size).weight(.regular)
        }
        return .system(size: size, weight: .regular)
    }
}
