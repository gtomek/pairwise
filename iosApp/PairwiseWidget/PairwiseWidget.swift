import SwiftUI
import WidgetKit

struct PairwiseWidget: Widget {
    private let kind = "PairwiseWidget"

    var body: some WidgetConfiguration {
        AppIntentConfiguration(
            kind: kind,
            intent: PairSelectionIntent.self,
            provider: PairwiseTimelineProvider()
        ) { entry in
            PairwiseWidgetEntryView(entry: entry)
                .widgetURL(entry.deepLinkURL)
                .containerBackground(for: .widget) {
                    Color.clear
                }
        }
        .configurationDisplayName("widget.configuration.title")
        .description("widget.configuration.description")
        .supportedFamilies([.systemSmall, .systemMedium])
        .contentMarginsDisabled()
    }
}

struct PairwiseTimelineProvider: AppIntentTimelineProvider {
    func placeholder(in context: Context) -> WidgetRateEntry {
        .placeholder
    }

    func snapshot(
        for configuration: PairSelectionIntent,
        in context: Context
    ) async -> WidgetRateEntry {
        let pair = pair(for: configuration)
        if let cached = WidgetRateCache.load(base: pair.base, quote: pair.quote) {
            return WidgetRateEntry(rate: cached)
        }
        return .empty(base: pair.base, quote: pair.quote)
    }

    func timeline(
        for configuration: PairSelectionIntent,
        in context: Context
    ) async -> Timeline<WidgetRateEntry> {
        let pair = pair(for: configuration)
        if let fetched = await WidgetRateClient.fetch(base: pair.base, quote: pair.quote) {
            WidgetRateCache.save(fetched)
            return timeline(entry: WidgetRateEntry(rate: fetched), interval: Self.refreshInterval)
        }

        let cached = WidgetRateCache.load(base: pair.base, quote: pair.quote)
            .map(WidgetRateEntry.init(rate:))
        return timeline(
            entry: cached ?? .empty(base: pair.base, quote: pair.quote),
            interval: Self.retryInterval
        )
    }

    private func pair(for configuration: PairSelectionIntent) -> (base: String, quote: String) {
        (configuration.base?.id ?? "EUR", configuration.quote?.id ?? "CHF")
    }

    private func timeline(entry: WidgetRateEntry, interval: TimeInterval) -> Timeline<WidgetRateEntry> {
        let next = Date().addingTimeInterval(interval)
        return Timeline(entries: [entry], policy: .after(next))
    }

    private static let refreshInterval: TimeInterval = 3 * 60 * 60
    private static let retryInterval: TimeInterval = 15 * 60
}

#Preview(as: .systemSmall) {
    PairwiseWidget()
} timeline: {
    WidgetRateEntry.placeholder
}

#Preview(as: .systemMedium) {
    PairwiseWidget()
} timeline: {
    WidgetRateEntry.placeholder
}
