import Foundation

/// One observation from the weekly history the widget sparkline renders.
struct WidgetRatePoint: Codable, Equatable {
    let date: String
    let rate: Double
}

/// The subset of a Kotlin `PairSnapshot` the widget needs.
struct WidgetRate: Codable, Equatable {
    let base: String
    let quote: String
    let rate: Double
    let deltaPct: Double?
    let weekDeltaPct: Double?
    let series: [WidgetRatePoint]
    let date: String

    init(
        base: String,
        quote: String,
        rate: Double,
        deltaPct: Double?,
        weekDeltaPct: Double? = nil,
        series: [WidgetRatePoint] = [],
        date: String
    ) {
        self.base = base
        self.quote = quote
        self.rate = rate
        self.deltaPct = deltaPct
        self.weekDeltaPct = weekDeltaPct
        self.series = series
        self.date = date
    }

    private enum CodingKeys: String, CodingKey {
        case base, quote, rate, deltaPct, weekDeltaPct, series, date
    }

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        base = try container.decode(String.self, forKey: .base)
        quote = try container.decode(String.self, forKey: .quote)
        rate = try container.decode(Double.self, forKey: .rate)
        deltaPct = try container.decodeIfPresent(Double.self, forKey: .deltaPct)
        date = try container.decode(String.self, forKey: .date)
        // Snapshots cached before the redesign lack these two keys.
        weekDeltaPct = try container.decodeIfPresent(Double.self, forKey: .weekDeltaPct)
        series = try container.decodeIfPresent([WidgetRatePoint].self, forKey: .series) ?? []
    }
}
