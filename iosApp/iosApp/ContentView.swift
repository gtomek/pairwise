import UIKit
import SwiftUI
import Shared

struct ComposeView: UIViewControllerRepresentable {
    let deepLinkState: AppDeepLinkState

    func makeUIViewController(context: Self.Context) -> UIViewController {
        MainViewControllerKt.MainViewController(deepLinkState: deepLinkState)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}
}

struct ContentView: View {
    @State private var deepLinkState = AppDeepLinkState()

    var body: some View {
        ComposeView(deepLinkState: deepLinkState)
            .ignoresSafeArea()
            .onOpenURL { url in
                guard let target = PairwiseDeepLink.shared.parse(url: url.absoluteString) else {
                    return
                }

                deepLinkState.handleDeepLink(
                    base: target.base,
                    quote: target.quote,
                    openDetail: target.openDetail
                )
            }
    }
}
