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
            return timeline(entry: WidgetRateEntry(rate: fetched))
        }

        let cached = WidgetRateCache.load(base: pair.base, quote: pair.quote)
            .map(WidgetRateEntry.init(rate:))
        return timeline(entry: cached ?? .empty(base: pair.base, quote: pair.quote))
    }

    private func pair(for configuration: PairSelectionIntent) -> (base: String, quote: String) {
        (configuration.base?.id ?? "EUR", configuration.quote?.id ?? "CHF")
    }

    private func timeline(entry: WidgetRateEntry) -> Timeline<WidgetRateEntry> {
        let next = Calendar.current.date(byAdding: .hour, value: 3, to: Date())
            ?? Date().addingTimeInterval(3 * 60 * 60)
        return Timeline(entries: [entry], policy: .after(next))
    }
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
