import Foundation

/// The canonical widget link, matching the shared `PairwiseDeepLink` parser.
enum WidgetDeepLink {
    static func url(base: String, quote: String, openDetail: Bool = true) -> URL? {
        let query = openDetail ? "?screen=detail" : ""
        return URL(string: "pairwise://pair/\(base)/\(quote)\(query)")
    }
}
