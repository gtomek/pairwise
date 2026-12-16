import Foundation
import Networking

/// Fetches one pair through the shared, Compose-free networking framework.
enum WidgetRateClient {
    static func fetch(base: String, quote: String) async -> WidgetRate? {
        await withCheckedContinuation { continuation in
            WidgetRates.shared.snapshot(base: base, quote: quote) { snapshot, error in
                guard error == nil, let snapshot else {
                    continuation.resume(returning: nil)
                    return
                }

                let series = snapshot.series.map { point in
                    WidgetRatePoint(
                        date: String(describing: point.date),
                        rate: point.rate
                    )
                }
                continuation.resume(
                    returning: WidgetRate(
                        base: snapshot.base,
                        quote: snapshot.quote,
                        rate: snapshot.rate,
                        deltaPct: snapshot.deltaPct?.doubleValue,
                        weekDeltaPct: snapshot.weekDeltaPct?.doubleValue,
                        series: series,
                        date: String(describing: snapshot.date)
                    )
                )
            }
        }
    }
}

/// Last good value for a pair, kept in the extension's own defaults.
enum WidgetRateCache {
    private static let prefix = "widget.snapshot."

    static func load(base: String, quote: String) -> WidgetRate? {
        guard let data = UserDefaults.standard.data(forKey: key(base: base, quote: quote)) else {
            return nil
        }
        return try? JSONDecoder().decode(WidgetRate.self, from: data)
    }

    static func save(_ rate: WidgetRate) {
        guard let data = try? JSONEncoder().encode(rate) else { return }
        UserDefaults.standard.set(data, forKey: key(base: rate.base, quote: rate.quote))
    }

    private static func key(base: String, quote: String) -> String {
        "\(prefix)\(base)/\(quote)"
    }
}
