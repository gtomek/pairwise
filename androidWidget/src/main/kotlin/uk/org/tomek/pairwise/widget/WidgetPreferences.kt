package uk.org.tomek.pairwise.widget

import android.content.Context
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.WidgetCurrencies
import uk.org.tomek.pairwise.persistence.SharedPreferencesStore

/**
 * Remembers the pair chosen for each widget instance.
 *
 * The launcher identifies an instance by its `appWidgetId`, so that is the key. Values are
 * stored in the app's existing preferences file rather than Glance state: the worker and the
 * configuration activity both need to read the pair outside a Glance composition.
 */
internal object WidgetPreferences {

    private const val KEY_PREFIX = "widget.pair."
    private const val SEPARATOR = "/"

    fun load(context: Context, appWidgetId: Int): CurrencyPair {
        val stored = store(context).getString(KEY_PREFIX + appWidgetId)
        return stored?.let(::parsePair) ?: CurrencyPair.Default
    }

    fun save(context: Context, appWidgetId: Int, pair: CurrencyPair) {
        store(context).putString(KEY_PREFIX + appWidgetId, encodePair(pair))
    }

    fun clear(context: Context, appWidgetId: Int) {
        store(context).remove(KEY_PREFIX + appWidgetId)
    }

    internal fun encodePair(pair: CurrencyPair): String {
        val base = WidgetCurrencies.find(pair.base)?.code ?: CurrencyPair.Default.base
        val quote = WidgetCurrencies.find(pair.quote)?.code ?: CurrencyPair.Default.quote
        return "$base$SEPARATOR$quote"
    }

    internal fun parsePair(stored: String): CurrencyPair? {
        val parts = stored.split(SEPARATOR)
        if (parts.size != 2) return null
        val base = WidgetCurrencies.find(parts[0]) ?: return null
        val quote = WidgetCurrencies.find(parts[1]) ?: return null
        return CurrencyPair(base.code, quote.code)
    }

    private fun store(context: Context) = SharedPreferencesStore(context)
}
