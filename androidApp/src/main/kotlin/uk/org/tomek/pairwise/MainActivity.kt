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
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.widget.WidgetDeepLink
import uk.org.tomek.pairwise.widget.WidgetRefreshScheduler

class MainActivity : ComponentActivity() {

    private var widgetLaunch by mutableStateOf<WidgetLaunch?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Logger.d { "MainActivity created" }

        widgetLaunch = intent.toWidgetLaunch()

        val appGraph = (application as PairwiseApplication).appGraph
        setContent {
            App(
                appGraph = appGraph,
                initialPair = widgetLaunch?.pair,
                initialPairToken = widgetLaunch?.token ?: 0L,
                initialOpenDetail = widgetLaunch?.openDetail == true,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        widgetLaunch = intent.toWidgetLaunch()
    }

    override fun onResume() {
        super.onResume()
        // A foreground app is a good moment to refresh placed widgets; the worker no-ops when
        // no widget exists and uses the same cache as the periodic refresh.
        WidgetRefreshScheduler.onAppForeground(this)
    }
}

private data class WidgetLaunch(
    val pair: CurrencyPair,
    val token: Long,
    val openDetail: Boolean,
)

/**
 * Reads and consumes the widget's extras so a configuration-change recreation does not select
 * the widget pair again after the user has chosen another pair in the app.
 */
private fun Intent?.toWidgetLaunch(): WidgetLaunch? {
    val pair = WidgetDeepLink.readPair(this) ?: return null
    val openDetail = WidgetDeepLink.readOpenDetail(this)
    this?.removeExtra(WidgetDeepLink.EXTRA_BASE)
    this?.removeExtra(WidgetDeepLink.EXTRA_QUOTE)
    this?.removeExtra(WidgetDeepLink.EXTRA_OPEN_DETAIL)
    return WidgetLaunch(
        pair = pair,
        token = System.nanoTime(),
        openDetail = openDetail,
    )
}
