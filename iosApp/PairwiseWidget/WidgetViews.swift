import SwiftUI
import WidgetKit
import Networking

struct WidgetRateEntry: TimelineEntry {
    let date: Date
    let base: String
    let quote: String
    let rate: Double?
    let deltaPct: Double?
    let weekDeltaPct: Double?
    let series: [WidgetRatePoint]
    let appearance: WidgetAppearance
    let showWeekChange: Bool

    init(
        date: Date = Date(),
        base: String,
        quote: String,
        rate: Double?,
        deltaPct: Double?,
        weekDeltaPct: Double? = nil,
        series: [WidgetRatePoint] = [],
        appearance: WidgetAppearance = .system,
        showWeekChange: Bool = false
    ) {
        self.date = date
        self.base = base
        self.quote = quote
        self.rate = rate
        self.deltaPct = deltaPct
        self.weekDeltaPct = weekDeltaPct
        self.series = series
        self.appearance = appearance
        self.showWeekChange = showWeekChange
    }

    init(
        rate: WidgetRate,
        appearance: WidgetAppearance = .system,
        showWeekChange: Bool = false
    ) {
        self.init(
            base: rate.base,
            quote: rate.quote,
            rate: rate.rate,
            deltaPct: rate.deltaPct,
            weekDeltaPct: rate.weekDeltaPct,
            series: rate.series,
            appearance: appearance,
            showWeekChange: showWeekChange
        )
    }

    static let placeholder = WidgetRateEntry(
        base: "GBP",
        quote: "CHF",
        rate: 1.105,
        deltaPct: 0.05,
        weekDeltaPct: 0.32,
        series: [
            WidgetRatePoint(date: "2026-11-07", rate: 1.1012),
            WidgetRatePoint(date: "2026-11-08", rate: 1.1025),
            WidgetRatePoint(date: "2026-11-10", rate: 1.1068),
            WidgetRatePoint(date: "2026-11-11", rate: 1.1039),
            WidgetRatePoint(date: "2026-11-13", rate: 1.1050),
        ]
    )

    static func empty(
        base: String,
        quote: String,
        appearance: WidgetAppearance = .system,
        showWeekChange: Bool = false
    ) -> WidgetRateEntry {
        WidgetRateEntry(
            base: base,
            quote: quote,
            rate: nil,
            deltaPct: nil,
            appearance: appearance,
            showWeekChange: showWeekChange
        )
    }

    var deepLinkURL: URL? {
        WidgetDeepLink.url(base: base, quote: quote)
    }
}

struct WidgetPalette {
    let background: Color
    let ink: Color
    let soft: Color
    let up: Color
    let down: Color
    let line: Color

    static func resolve(_ appearance: WidgetAppearance, system: ColorScheme) -> WidgetPalette {
        let dark: Bool
        switch appearance {
        case .dark:
            dark = true
        case .light:
            dark = false
        case .system:
            dark = system == .dark
        }

        if dark {
            return WidgetPalette(
                background: Color(hex: 0x1C1C1E),
                ink: Color(hex: 0xF5F5F7),
                soft: Color(hex: 0x98989F),
                up: Color(hex: 0x63DCAA),
                down: Color(hex: 0xFFA096),
                line: Color(hex: 0xFFFFFF, opacity: 0.10)
            )
        }
        return WidgetPalette(
            background: Color(hex: 0xFFFFFF),
            ink: Color(hex: 0x121715),
            soft: Color(hex: 0x5F6963),
            up: Color(hex: 0x0A6B4A),
            down: Color(hex: 0xA3231D),
            line: Color(hex: 0xE2E6E0)
        )
    }
}

struct PairwiseWidgetEntryView: View {
    @Environment(\.widgetFamily) private var family
    @Environment(\.colorScheme) private var systemColorScheme
    let entry: WidgetRateEntry

    private var locale: Locale { WidgetRateFormatter.displayLocale }
    private var palette: WidgetPalette {
        WidgetPalette.resolve(entry.appearance, system: systemColorScheme)
    }
    private var rateText: String {
        entry.rate.map { WidgetRateFormatter.formatRate($0, locale: locale) } ?? "—"
    }
    private var isLockScreen: Bool {
        family == .accessoryRectangular || family == .accessoryCircular
    }
    /// Seven-day change is opt-in and only affects the medium home widget.
    private var usesWeekChange: Bool {
        family == .systemMedium && entry.showWeekChange
    }
    private var effectiveDeltaPct: Double? {
        usesWeekChange ? entry.weekDeltaPct : entry.deltaPct
    }
    private var deltaText: String {
        WidgetRateFormatter.formatDelta(effectiveDeltaPct, locale: locale)
    }
    /// Larger home widgets and lock-screen widgets use compact pair codes; small widgets keep
    /// the more legible arrow notation.
    private var pairLabel: String {
        if isLockScreen || family == .systemMedium {
            return "\(entry.base)/\(entry.quote)"
        }
        return "\(entry.base) → \(entry.quote)"
    }

    var body: some View {
        Group {
            if isLockScreen {
                lockContent
                    .containerBackground(for: .widget) { Color.clear }
            } else {
                homeContent
                    .containerBackground(for: .widget) { palette.background }
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(accessibilityText)
    }

    @ViewBuilder
    private var homeContent: some View {
        Group {
            if family == .systemMedium {
                mediumContent
            } else {
                smallContent
            }
        }
        .background(palette.background)
        .overlay(
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .stroke(palette.line, lineWidth: 1)
        )
        .clipped()
    }

    private var smallContent: some View {
        VStack(alignment: .leading, spacing: 0) {
            pairRow
            Spacer(minLength: 8)
            rateAndDelta(rateSize: 25)
        }
        .padding(13)
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
    }

    private var mediumContent: some View {
        HStack(alignment: .center, spacing: 14) {
            VStack(alignment: .leading, spacing: 0) {
                pairRow
                Spacer(minLength: 6)
                rateAndDelta(rateSize: 29)
            }
            .frame(maxHeight: .infinity, alignment: .topLeading)

            WidgetSparkline(points: entry.series, color: palette.ink, soft: palette.soft)
                .frame(minWidth: 108, maxWidth: .infinity, minHeight: 54, maxHeight: 54)
        }
        .padding(15)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    private var pairRow: some View {
        HStack(spacing: 6) {
            FlagView(code: entry.base, palette: palette)
            FlagView(code: entry.quote, palette: palette)
            Text(pairLabel)
                .font(.system(size: 9.5, weight: .regular, design: .monospaced))
                .tracking(0.76)
                .foregroundStyle(palette.soft)
                .lineLimit(1)
                .minimumScaleFactor(0.7)
        }
    }

    private func rateAndDelta(rateSize: CGFloat) -> some View {
        VStack(alignment: .leading, spacing: 1) {
            Text(rateText)
                .font(.system(size: rateSize, weight: .medium, design: .monospaced))
                .monospacedDigit()
                .tracking(-rateSize * 0.03)
                .foregroundStyle(palette.ink)
                .lineLimit(1)
                .minimumScaleFactor(0.55)
            Text(deltaText)
                .font(.system(size: 11, weight: .regular, design: .monospaced))
                .monospacedDigit()
                .foregroundStyle(deltaColor)
                .lineLimit(1)
                .minimumScaleFactor(0.75)
        }
    }

    private var deltaColor: Color {
        guard let pct = effectiveDeltaPct, pct.isFinite else { return palette.soft }
        if pct > 0.0005 { return palette.up }
        if pct < -0.0005 { return palette.down }
        return palette.soft
    }

    @ViewBuilder
    private var lockContent: some View {
        if family == .accessoryCircular {
            VStack(spacing: 1) {
                Text(pairLabel)
                    .font(.system(size: 9.5, weight: .medium, design: .monospaced))
                    .tracking(0.6)
                    .foregroundStyle(.secondary)
                    .lineLimit(1)
                    .minimumScaleFactor(0.55)
                Text(rateText)
                    .font(.system(size: 17, weight: .medium, design: .monospaced))
                    .monospacedDigit()
                    .tracking(-0.5)
                    .foregroundStyle(.primary)
                    .lineLimit(1)
                    .minimumScaleFactor(0.5)
                Text(WidgetRateFormatter.formatDelta(entry.deltaPct, locale: locale))
                    .font(.system(size: 10, weight: .regular, design: .monospaced))
                    .monospacedDigit()
                    .foregroundStyle(.secondary)
                    .lineLimit(1)
                    .minimumScaleFactor(0.55)
            }
            .padding(4)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
        } else {
            VStack(alignment: .leading, spacing: 1) {
                Text(pairLabel)
                    .font(.system(size: 9.5, weight: .medium, design: .monospaced))
                    .tracking(0.95)
                    .foregroundStyle(.secondary)
                    .lineLimit(1)
                    .minimumScaleFactor(0.6)
                Text(rateText)
                    .font(.system(size: 20, weight: .medium, design: .monospaced))
                    .monospacedDigit()
                    .tracking(-0.4)
                    .foregroundStyle(.primary)
                    .lineLimit(1)
                    .minimumScaleFactor(0.5)
                Text(WidgetRateFormatter.formatDelta(entry.deltaPct, locale: locale))
                    .font(.system(size: 10, weight: .regular, design: .monospaced))
                    .monospacedDigit()
                    .foregroundStyle(.secondary)
                    .lineLimit(1)
                    .minimumScaleFactor(0.6)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 9)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
        }
    }

    private var accessibilityText: String {
        let rate = entry.rate.map { WidgetRateFormatter.formatRate($0, locale: locale) } ?? "—"
        let delta = WidgetRateFormatter.formatDelta(effectiveDeltaPct, locale: locale)
        let format = usesWeekChange
            ? String(
                localized: "widget.accessibility.week",
                defaultValue: "1 %@ equals %@ %@, %@ compared with a week ago."
            )
            : String(
                localized: "widget.accessibility",
                defaultValue: "1 %@ equals %@ %@, %@ compared with the previous day."
            )
        return String(format: format, entry.base, rate, entry.quote, delta)
    }
}

struct WidgetSparkline: View {
    let points: [WidgetRatePoint]
    let color: Color
    let soft: Color

    var body: some View {
        if points.count >= 2 {
            GeometryReader { proxy in
                let values = points.map(\.rate).filter { $0.isFinite }
                if values.count >= 2, let low = values.min(), let high = values.max() {
                    let width = proxy.size.width
                    let height = proxy.size.height
                    let pad: CGFloat = 4
                    let span = high - low > 0 ? high - low : 1
                    let usableWidth = max(width - pad * 2, 1)
                    let usableHeight = max(height - pad * 2, 1)
                    let coords = values.enumerated().map { index, value in
                        CGPoint(
                            x: pad + CGFloat(index) / CGFloat(values.count - 1) * usableWidth,
                            y: height - pad - CGFloat((value - low) / span) * usableHeight
                        )
                    }
                    ZStack {
                        areaPath(coords: coords, bottom: height)
                            .fill(color.opacity(0.09))
                        linePath(coords: coords)
                            .stroke(
                                color.opacity(0.9),
                                style: StrokeStyle(lineWidth: 1.6, lineCap: .round, lineJoin: .round)
                            )
                    }
                }
            }
        } else {
            Text("widget.sparkline.empty", comment: "Shown when a widget has no weekly history")
                .font(.system(size: 10, weight: .regular, design: .monospaced))
                .foregroundStyle(soft)
                .lineLimit(1)
                .minimumScaleFactor(0.75)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
        }
    }

    private func linePath(coords: [CGPoint]) -> Path {
        var path = Path()
        for (index, point) in coords.enumerated() {
            if index == 0 {
                path.move(to: point)
            } else {
                path.addLine(to: point)
            }
        }
        return path
    }

    private func areaPath(coords: [CGPoint], bottom: CGFloat) -> Path {
        var path = linePath(coords: coords)
        guard let first = coords.first, let last = coords.last else { return path }
        path.addLine(to: CGPoint(x: last.x, y: bottom))
        path.addLine(to: CGPoint(x: first.x, y: bottom))
        path.closeSubpath()
        return path
    }
}

private struct FlagView: View {
    let code: String
    let palette: WidgetPalette

    var body: some View {
        if let name = WidgetCurrencyLookup.flagName(for: code) {
            Image(name)
                .resizable()
                .scaledToFill()
                .frame(width: 22, height: 16)
                .clipped()
                .clipShape(RoundedRectangle(cornerRadius: 5, style: .continuous))
        } else {
            Image(systemName: "globe")
                .font(.system(size: 11, weight: .medium))
                .foregroundStyle(palette.soft)
                .frame(width: 22, height: 16)
        }
    }
}

/// Bridges the shared currency catalogue to the extension's asset names.
private enum WidgetCurrencyLookup {
    static let all = WidgetRates.shared.currencies()

    static func flagName(for code: String) -> String? {
        all.first(where: { $0.code == code }).map { "flag_\($0.flagCode)" }
    }
}

private extension Color {
    init(hex: UInt32, opacity: Double = 1) {
        self.init(
            .sRGB,
            red: Double((hex >> 16) & 0xFF) / 255,
            green: Double((hex >> 8) & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255,
            opacity: opacity
        )
    }
}
