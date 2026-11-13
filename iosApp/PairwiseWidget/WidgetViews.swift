import SwiftUI
import WidgetKit
import Networking

struct WidgetRateEntry: TimelineEntry {
    let date: Date
    let base: String
    let quote: String
    let rate: Double?
    let deltaPct: Double?

    init(date: Date = Date(), base: String, quote: String, rate: Double?, deltaPct: Double?) {
        self.date = date
        self.base = base
        self.quote = quote
        self.rate = rate
        self.deltaPct = deltaPct
    }

    init(rate: WidgetRate) {
        self.init(
            base: rate.base,
            quote: rate.quote,
            rate: rate.rate,
            deltaPct: rate.deltaPct
        )
    }

    static let placeholder = WidgetRateEntry(
        base: "GBP",
        quote: "CHF",
        rate: 1.105,
        deltaPct: 0.05
    )

    static func empty(base: String, quote: String) -> WidgetRateEntry {
        WidgetRateEntry(base: base, quote: quote, rate: nil, deltaPct: nil)
    }

    var deepLinkURL: URL? {
        URL(string: "pairwise://pair/\(base)/\(quote)?screen=detail")
    }
}

struct PairwiseWidgetEntryView: View {
    @Environment(\.widgetFamily) private var family
    let entry: WidgetRateEntry

    private var locale: Locale { WidgetRateFormatter.displayLocale }
    private var rateText: String {
        entry.rate.map { WidgetRateFormatter.formatRate($0, locale: locale) } ?? "—"
    }
    private var deltaText: String {
        WidgetRateFormatter.formatDelta(entry.deltaPct, locale: locale)
    }

    var body: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .fill(Color.black.opacity(0.36))

            if family == .systemMedium {
                mediumContent
            } else {
                smallContent
            }
        }
        .padding(6)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(accessibilityText)
    }

    private var smallContent: some View {
        VStack(spacing: 3) {
            FlagRow(base: entry.base, quote: entry.quote)
            rateLabel(size: 27)
            deltaLabel
        }
        .padding(10)
    }

    private var mediumContent: some View {
        HStack(spacing: 14) {
            FlagRow(base: entry.base, quote: entry.quote)
            VStack(alignment: .leading, spacing: 2) {
                rateLabel(size: 31)
                deltaLabel
            }
        }
        .padding(10)
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private func rateLabel(size: CGFloat) -> some View {
        Text(rateText)
            .font(.system(size: size, weight: .medium, design: .monospaced))
            .foregroundStyle(.white)
            .lineLimit(1)
            .minimumScaleFactor(0.55)
    }

    private var deltaLabel: some View {
        Text(deltaText)
            .font(.system(size: 13, weight: .medium, design: .monospaced))
            .foregroundStyle(.white.opacity(0.92))
            .lineLimit(1)
    }

    private var accessibilityText: String {
        let rate = entry.rate.map { WidgetRateFormatter.formatRate($0, locale: locale) } ?? "—"
        let delta = WidgetRateFormatter.formatDelta(entry.deltaPct, locale: locale)
        let format = String(
            localized: "widget.accessibility",
            defaultValue: "1 %@ equals %@ %@, %@ compared with the previous day."
        )
        return String(format: format, entry.base, rate, entry.quote, delta)
    }
}

private struct FlagRow: View {
    let base: String
    let quote: String

    var body: some View {
        HStack(spacing: 6) {
            FlagView(code: base)
            FlagView(code: quote)
        }
    }
}

private struct FlagView: View {
    let code: String

    var body: some View {
        if let name = WidgetCurrencyLookup.flagName(for: code) {
            Image(name)
                .resizable()
                .scaledToFill()
                .frame(width: 30, height: 20)
                .clipped()
                .clipShape(RoundedRectangle(cornerRadius: 3, style: .continuous))
        } else {
            Image(systemName: "globe")
                .font(.system(size: 17, weight: .medium))
                .foregroundStyle(.white)
                .frame(width: 30, height: 20)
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
