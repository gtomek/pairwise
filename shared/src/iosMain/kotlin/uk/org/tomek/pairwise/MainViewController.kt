package uk.org.tomek.pairwise

import androidx.compose.ui.uikit.ComposeUIViewControllerDelegate
import androidx.compose.ui.window.ComposeUIViewController
import dev.zacsweers.metro.createGraphFactory
import platform.UIKit.UIStatusBarStyle
import platform.UIKit.UIStatusBarStyleDarkContent
import platform.UIKit.UIStatusBarStyleLightContent
import platform.UIKit.UIViewController
import uk.org.tomek.pairwise.deeplink.AppDeepLinkState
import uk.org.tomek.pairwise.di.AppGraph
import uk.org.tomek.pairwise.persistence.UserDefaultsStore
import uk.org.tomek.pairwise.ui.IosStatusBarTheme

private val appGraph: AppGraph by lazy {
    createGraphFactory<AppGraph.Factory>().create(UserDefaultsStore())
}

@Suppress("DEPRECATION")
private val statusBarDelegate = object : ComposeUIViewControllerDelegate {
    override val preferredStatusBarStyle: UIStatusBarStyle?
        get() = if (IosStatusBarTheme.dark) {
            UIStatusBarStyleLightContent
        } else {
            UIStatusBarStyleDarkContent
        }
}

// Named for Swift: the iOS host calls `MainViewController(deepLinkState:)` directly.
@Suppress("FunctionNaming", "DEPRECATION")
fun MainViewController(deepLinkState: AppDeepLinkState): UIViewController = ComposeUIViewController(
    configure = { delegate = statusBarDelegate },
) {
    val request = deepLinkState.request
    App(
        appGraph = appGraph,
        initialPair = request?.pair,
        initialPairToken = request?.token ?: 0L,
        initialOpenDetail = request?.openDetail ?: false,
    )
}
