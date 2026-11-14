package uk.org.tomek.pairwise

import androidx.compose.ui.window.ComposeUIViewController
import dev.zacsweers.metro.createGraphFactory
import platform.UIKit.UIViewController
import uk.org.tomek.pairwise.di.AppGraph
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.persistence.UserDefaultsStore

private val appGraph: AppGraph by lazy {
    createGraphFactory<AppGraph.Factory>().create(UserDefaultsStore())
}

// Named for Swift: the iOS host calls `MainViewController()` directly.
@Suppress("FunctionNaming")
fun MainViewController(
    initialBase: String? = null,
    initialQuote: String? = null,
    initialOpenDetail: Boolean = false,
): UIViewController = ComposeUIViewController {
    val initialPair = if (initialBase != null && initialQuote != null) {
        CurrencyPair(base = initialBase, quote = initialQuote)
    } else {
        null
    }
    App(
        appGraph = appGraph,
        initialPair = initialPair,
        initialPairToken = if (initialPair != null) 1L else 0L,
        initialOpenDetail = initialOpenDetail,
    )
}
