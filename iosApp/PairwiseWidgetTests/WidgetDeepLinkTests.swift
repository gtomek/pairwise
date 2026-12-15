import XCTest

final class WidgetDeepLinkTests: XCTestCase {

    func testDetailLinkMatchesTheSharedContract() {
        XCTAssertEqual(
            WidgetDeepLink.url(base: "GBP", quote: "CHF")?.absoluteString,
            "pairwise://pair/GBP/CHF?screen=detail"
        )
    }

    func testLinkWithoutDetailOmitsTheScreenParameter() {
        XCTAssertEqual(
            WidgetDeepLink.url(base: "GBP", quote: "CHF", openDetail: false)?.absoluteString,
            "pairwise://pair/GBP/CHF"
        )
    }
}
