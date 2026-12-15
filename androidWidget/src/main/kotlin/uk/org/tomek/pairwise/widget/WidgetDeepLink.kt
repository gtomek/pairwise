package uk.org.tomek.pairwise.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import uk.org.tomek.pairwise.deeplink.PairwiseDeepLink
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.WidgetCurrencies

/**
 * The small contract between a widget tap and the app.
 *
 * A tap opens the same `pairwise://pair/<BASE>/<QUOTE>` link an external source can use. The
 * package restriction keeps the implicit intent inside this app. The extra readers remain for
 * widgets placed before the URL migration; remove them after a release.
 */
object WidgetDeepLink {

    const val EXTRA_BASE = "uk.org.tomek.pairwise.widget.extra.BASE"
    const val EXTRA_QUOTE = "uk.org.tomek.pairwise.widget.extra.QUOTE"
    const val EXTRA_OPEN_DETAIL = "uk.org.tomek.pairwise.widget.extra.OPEN_DETAIL"

    fun launchIntent(context: Context, pair: CurrencyPair, openDetail: Boolean = true): Intent {
        val uri = Uri.parse(
            PairwiseDeepLink.url(base = pair.base, quote = pair.quote, openDetail = openDetail),
        )
        return Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage(context.packageName)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
        }
    }

    fun readOpenDetail(intent: Intent?): Boolean = intent?.getBooleanExtra(EXTRA_OPEN_DETAIL, false) == true

    fun readPair(intent: Intent?): CurrencyPair? {
        val base = intent?.getStringExtra(EXTRA_BASE)
            ?.trim()
            ?.uppercase()
            ?: return null
        val quote = intent.getStringExtra(EXTRA_QUOTE)
            ?.trim()
            ?.uppercase()
            ?: return null

        if (WidgetCurrencies.find(base) == null) return null
        if (WidgetCurrencies.find(quote) == null) return null
        return CurrencyPair(base, quote)
    }
}
