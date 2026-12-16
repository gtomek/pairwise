import XCTest

final class WidgetRateTests: XCTestCase {

    func testDecodesSnapshotWithWeekDeltaAndSeries() throws {
        let json = """
        {
          "base": "GBP",
          "quote": "CHF",
          "rate": 1.105,
          "deltaPct": 0.05,
          "weekDeltaPct": 0.32,
          "series": [
            {"date": "2026-11-07", "rate": 1.1012},
            {"date": "2026-11-13", "rate": 1.105}
          ],
          "date": "2026-11-13"
        }
        """.data(using: .utf8)!

        let rate = try JSONDecoder().decode(WidgetRate.self, from: json)

        XCTAssertEqual(rate.base, "GBP")
        XCTAssertEqual(rate.quote, "CHF")
        XCTAssertEqual(rate.weekDeltaPct, 0.32)
        XCTAssertEqual(
            rate.series,
            [
                WidgetRatePoint(date: "2026-11-07", rate: 1.1012),
                WidgetRatePoint(date: "2026-11-13", rate: 1.105),
            ]
        )
    }

    func testDecodesPreRedesignCacheWithoutWeekFields() throws {
        let legacy = """
        {
          "base": "GBP",
          "quote": "CHF",
          "rate": 1.105,
          "deltaPct": 0.05,
          "date": "2026-11-13"
        }
        """.data(using: .utf8)!

        let rate = try JSONDecoder().decode(WidgetRate.self, from: legacy)

        XCTAssertEqual(rate.rate, 1.105)
        XCTAssertEqual(rate.deltaPct, 0.05)
        XCTAssertNil(rate.weekDeltaPct)
        XCTAssertEqual(rate.series, [])
    }

    func testRoundTripKeepsAllFields() throws {
        let rate = WidgetRate(
            base: "EUR",
            quote: "CHF",
            rate: 0.92299,
            deltaPct: 0.0227,
            weekDeltaPct: -0.14,
            series: [WidgetRatePoint(date: "2026-11-13", rate: 0.92299)],
            date: "2026-11-13"
        )

        let decoded = try JSONDecoder().decode(WidgetRate.self, from: JSONEncoder().encode(rate))

        XCTAssertEqual(decoded, rate)
    }
}
