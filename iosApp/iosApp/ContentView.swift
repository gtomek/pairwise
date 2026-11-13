import UIKit
import SwiftUI
import Shared

struct ComposeView: UIViewControllerRepresentable {
    let initialBase: String?
    let initialQuote: String?
    let initialOpenDetail: Bool

    func makeUIViewController(context: Self.Context) -> UIViewController {
        MainViewControllerKt.MainViewController(
            initialBase: initialBase,
            initialQuote: initialQuote,
            initialOpenDetail: initialOpenDetail
        )
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}
}

struct ContentView: View {
    @State private var widgetPair: WidgetPair?

    var body: some View {
        ComposeView(
            initialBase: widgetPair?.base,
            initialQuote: widgetPair?.quote,
            initialOpenDetail: widgetPair?.openDetail ?? false
        )
        .id(widgetPair?.id ?? "app")
        .ignoresSafeArea()
        .onOpenURL { url in
            if let pair = WidgetPair(url: url) {
                widgetPair = pair
            }
        }
    }
}

private struct WidgetPair: Equatable {
    let base: String
    let quote: String
    let openDetail: Bool
    private let token = UUID()

    var id: String { token.uuidString }

    init?(url: URL) {
        guard url.scheme?.lowercased() == "pairwise",
              url.host?.lowercased() == "pair",
              let base = url.pathComponents.dropFirst().first?.uppercased(),
              let quote = url.pathComponents.dropFirst().dropFirst().first?.uppercased(),
              base.count == 3,
              quote.count == 3
        else {
            return nil
        }

        let screen = URLComponents(url: url, resolvingAgainstBaseURL: false)?
            .queryItems?
            .first(where: { $0.name == "screen" })?
            .value
        self.base = base
        self.quote = quote
        self.openDetail = screen == "detail"
    }
}
