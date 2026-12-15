package uk.org.tomek.pairwise

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import co.touchlab.kermit.Logger
import uk.org.tomek.pairwise.deeplink.PairwiseDeepLink
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.widget.WidgetDeepLink
import uk.org.tomek.pairwise.widget.WidgetRefreshScheduler

class MainActivity : ComponentActivity() {

    private var appLaunch by mutableStateOf<AppLaunch?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Logger.d { "MainActivity created" }

        // A link is handled once. A configuration-change recreation receives the same intent
        // again, but the app has already selected the pair and its route is saveable.
        val linkHandled = savedInstanceState?.getBoolean(STATE_LINK_HANDLED) == true
        appLaunch = if (linkHandled) null else intent.toAppLaunch()

        val appGraph = (application as PairwiseApplication).appGraph
        setContent {
            App(
                appGraph = appGraph,
                initialPair = appLaunch?.pair,
                initialPairToken = appLaunch?.token ?: 0L,
                initialOpenDetail = appLaunch?.openDetail == true,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // The launch is kept in state, so the activity intent stays the one it started with.
        appLaunch = intent.toAppLaunch()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_LINK_HANDLED, appLaunch != null)
    }

    override fun onResume() {
        super.onResume()
        // A foreground app is a good moment to refresh placed widgets; the worker no-ops when
        // no widget exists and uses the same cache as the periodic refresh.
        WidgetRefreshScheduler.onAppForeground(this)
    }

    private companion object {
        const val STATE_LINK_HANDLED = "uk.org.tomek.pairwise.state.LINK_HANDLED"
    }
}

private data class AppLaunch(val pair: CurrencyPair, val token: Long, val openDetail: Boolean)

/**
 * Reads a deep link. Links use `pairwise://pair/<BASE>/<QUOTE>`. Intent extras remain readable
 * for widgets placed before the URL migration; remove that fallback after a release.
 */
private fun Intent?.toAppLaunch(): AppLaunch? {
    val intent = this ?: return null
    val target = intent.data?.let { PairwiseDeepLink.parse(it.toString()) }
    val pair = target?.let { CurrencyPair(base = it.base, quote = it.quote) }
        ?: WidgetDeepLink.readPair(intent)
        ?: return null
    val openDetail = target?.openDetail ?: WidgetDeepLink.readOpenDetail(intent)

    return AppLaunch(
        pair = pair,
        token = System.nanoTime(),
        openDetail = openDetail,
    )
}
