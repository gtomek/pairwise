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
    @State private var deepLinkTarget: DeepLinkTarget?

    var body: some View {
        ComposeView(
            initialBase: deepLinkTarget?.base,
            initialQuote: deepLinkTarget?.quote,
            initialOpenDetail: deepLinkTarget?.openDetail ?? false
        )
        .id(deepLinkTarget?.id ?? "app")
        .ignoresSafeArea()
        .onOpenURL { url in
            guard let target = PairwiseDeepLink.shared.parse(url: url.absoluteString) else {
                return
            }

            deepLinkTarget = DeepLinkTarget(
                base: target.base,
                quote: target.quote,
                openDetail: target.openDetail
            )
        }
    }
}

private struct DeepLinkTarget: Equatable {
    let base: String
    let quote: String
    let openDetail: Bool
    private let token = UUID()

    var id: String { token.uuidString }
}
