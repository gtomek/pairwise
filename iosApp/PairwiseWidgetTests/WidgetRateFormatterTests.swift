import XCTest

final class WidgetRateFormatterTests: XCTestCase {

    private let english = Locale(identifier: "en")
    private let french = Locale(identifier: "fr")
    private let german = Locale(identifier: "de")
    private let italian = Locale(identifier: "it")

    func testRateMatchesAppFormatting() {
        XCTAssertEqual(WidgetRateFormatter.formatRate(1.105, locale: english), "1.105")
        XCTAssertEqual(WidgetRateFormatter.formatRate(0.905, locale: english), "0.905")
        XCTAssertEqual(WidgetRateFormatter.formatRate(0.92299, locale: english), "0.92299")
        XCTAssertEqual(WidgetRateFormatter.formatRate(1_234.5, locale: english), "1,234.5")
    }

    func testDeltaMatchesAppFormatting() {
        XCTAssertEqual(WidgetRateFormatter.formatDelta(0.05, locale: english), "+0.05%")
        XCTAssertEqual(WidgetRateFormatter.formatDelta(-0.05, locale: english), "−0.05%")
        XCTAssertEqual(WidgetRateFormatter.formatDelta(0.0001, locale: english), "0.00%")
        XCTAssertEqual(WidgetRateFormatter.formatDelta(nil, locale: english), "—")
    }

    func testFrenchGermanAndItalianSeparators() {
        XCTAssertEqual(WidgetRateFormatter.formatRate(1.105, locale: french), "1,105")
        XCTAssertEqual(WidgetRateFormatter.formatRate(1.105, locale: german), "1,105")
        XCTAssertEqual(WidgetRateFormatter.formatRate(1.105, locale: italian), "1,105")
    }

    func testDisplayLocaleUsesTheSameFallbackAsTheApp() {
        XCTAssertEqual(WidgetRateFormatter.displayLocale(for: "fr-CA").identifier, "fr")
        XCTAssertEqual(WidgetRateFormatter.displayLocale(for: "de-AT").identifier, "de")
        XCTAssertEqual(WidgetRateFormatter.displayLocale(for: "it-IT").identifier, "it")
        XCTAssertEqual(WidgetRateFormatter.displayLocale(for: "es").identifier, "en")
    }
}
