import Foundation

/// Mirrors `RateFormatter.kt` so the widget and the app agree on decimal places and signs.
enum WidgetRateFormatter {

    /// Match the app's supported number locales: French, German, Italian, and English fallback.
    static var displayLocale: Locale {
        displayLocale(for: Locale.current.language.languageCode?.identifier ?? "en")
    }

    static func displayLocale(for languageCode: String) -> Locale {
        let language = languageCode.lowercased()
        if language.hasPrefix("fr") { return Locale(identifier: "fr") }
        if language.hasPrefix("de") { return Locale(identifier: "de") }
        if language.hasPrefix("it") { return Locale(identifier: "it") }
        return Locale(identifier: "en")
    }

    static func formatRate(_ value: Double, locale: Locale = displayLocale) -> String {
        guard value.isFinite else { return "—" }
        let absolute = abs(value)
        let places: (min: Int, max: Int)
        switch absolute {
        case 1000...:
            places = (0, 2)
        case 100...:
            places = (2, 3)
        case 1...:
            places = (2, 4)
        case 0.01...:
            places = (3, 6)
        case 0.0001...:
            places = (4, 8)
        default:
            places = (6, 10)
        }
        return formatDecimal(value, min: places.min, max: places.max, locale: locale)
    }

    static func formatDelta(_ pct: Double?, locale: Locale = displayLocale) -> String {
        guard let pct, pct.isFinite else { return "—" }

        let sign: String
        if pct > 0.0005 {
            sign = "+"
        } else if pct < -0.0005 {
            sign = "−"
        } else {
            sign = ""
        }

        let body = abs(pct) < 0.005
            ? formatDecimal(0, min: 2, max: 2, locale: locale)
            : formatDecimal(abs(pct), min: 2, max: 2, locale: locale)
        return "\(sign)\(body)%"
    }

    private static func formatDecimal(
        _ value: Double,
        min: Int,
        max: Int,
        locale: Locale
    ) -> String {
        guard value.isFinite else { return "—" }

        let factor = pow(10.0, Double(max))
        let rounded = (value * factor).rounded(.toNearestOrAwayFromZero)
        guard rounded.magnitude < Double(Int64.max) else { return "—" }

        let scaled = Int64(rounded)
        let negative = scaled < 0
        let absolute = scaled == Int64.min ? Int64.max : abs(scaled)
        let whole = absolute / Int64(factor)
        var fraction = String(absolute % Int64(factor)).leftPadded(to: max)

        while fraction.count > min && fraction.hasSuffix("0") {
            fraction.removeLast()
        }

        var wholeText = String(whole)
        if let grouping = locale.groupingSeparator, wholeText.count > 3 {
            wholeText = grouped(wholeText, separator: grouping)
        }

        let decimal = locale.decimalSeparator ?? "."
        let fractionText = fraction.isEmpty ? "" : "\(decimal)\(fraction)"
        return "\(negative ? "-" : "")\(wholeText)\(fractionText)"
    }

    private static func grouped(_ digits: String, separator: String) -> String {
        var result = ""
        for (index, character) in digits.enumerated() {
            if index > 0 && (digits.count - index) % 3 == 0 {
                result += separator
            }
            result.append(character)
        }
        return result
    }
}

private extension String {
    func leftPadded(to length: Int) -> String {
        count >= length ? self : String(repeating: "0", count: length - count) + self
    }
}
