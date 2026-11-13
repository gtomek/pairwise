package uk.org.tomek.pairwise.widget

import android.content.Context
import android.content.Intent
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.WidgetCurrencies

/**
 * The small contract between a widget tap and the app.
 *
 * The widget module cannot reference the app activity, so the pair travels as intent extras on
 * the package's normal launch intent.
 */
object WidgetDeepLink {

    const val EXTRA_BASE = "uk.org.tomek.pairwise.widget.extra.BASE"
    const val EXTRA_QUOTE = "uk.org.tomek.pairwise.widget.extra.QUOTE"
    const val EXTRA_OPEN_DETAIL = "uk.org.tomek.pairwise.widget.extra.OPEN_DETAIL"

    fun launchIntent(
        context: Context,
        pair: CurrencyPair,
        openDetail: Boolean = true,
    ): Intent? =
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            putExtra(EXTRA_BASE, pair.base)
            putExtra(EXTRA_QUOTE, pair.quote)
            putExtra(EXTRA_OPEN_DETAIL, openDetail)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
        }

    fun readOpenDetail(intent: Intent?): Boolean =
        intent?.getBooleanExtra(EXTRA_OPEN_DETAIL, false) == true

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
