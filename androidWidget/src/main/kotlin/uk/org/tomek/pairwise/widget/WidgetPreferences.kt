package uk.org.tomek.pairwise.widget

import android.content.Context
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.WidgetCurrencies
import uk.org.tomek.pairwise.persistence.SharedPreferencesStore

/**
 * Remembers the pair and appearance chosen for each widget instance.
 *
 * The launcher identifies an instance by its `appWidgetId`, so that is the key. Values are
 * stored in the app's existing preferences file rather than Glance state: the worker and the
 * configuration activity both need to read the pair outside a Glance composition.
 */
internal object WidgetPreferences {

    private const val KEY_PREFIX = "widget.settings."
    private const val LEGACY_KEY_PREFIX = "widget.pair."
    private const val PAIR_SEPARATOR = "/"
    private const val FIELD_SEPARATOR = "|"
    private const val FIELD_COUNT = 4
    private const val LEGACY_FIELD_COUNT = 5

    fun load(context: Context, appWidgetId: Int): CurrencyPair = loadSettings(context, appWidgetId).pair

    fun loadSettings(context: Context, appWidgetId: Int): WidgetSettings {
        val keyStore = store(context)
        val current = keyStore.getString(KEY_PREFIX + appWidgetId)?.let(::parseSettings)
        if (current != null) return current
        // Widgets placed before appearance settings existed stored only the pair, under the
        // legacy key. Reading it keeps those widgets on their chosen pair across the upgrade;
        // the next save rewrites the value under the current key and removes the legacy one.
        val legacy = keyStore.getString(LEGACY_KEY_PREFIX + appWidgetId)?.let(::parseSettings)
        return legacy ?: WidgetSettings()
    }

    fun save(context: Context, appWidgetId: Int, settings: WidgetSettings) {
        val keyStore = store(context)
        keyStore.putString(KEY_PREFIX + appWidgetId, encodeSettings(settings))
        keyStore.remove(LEGACY_KEY_PREFIX + appWidgetId)
    }

    fun clear(context: Context, appWidgetId: Int) {
        val keyStore = store(context)
        keyStore.remove(KEY_PREFIX + appWidgetId)
        keyStore.remove(LEGACY_KEY_PREFIX + appWidgetId)
    }

    /** Pairs still configured for any widget instance, including legacy pair-only entries. */
    fun configuredPairs(context: Context): Set<CurrencyPair> {
        val keyStore = store(context)
        return keyStore.keys()
            .mapNotNull { key ->
                when {
                    key.startsWith(KEY_PREFIX) -> key.removePrefix(KEY_PREFIX).toIntOrNull()
                    key.startsWith(LEGACY_KEY_PREFIX) -> key.removePrefix(LEGACY_KEY_PREFIX).toIntOrNull()
                    else -> null
                }
            }
            .distinct()
            .map { appWidgetId -> loadSettings(context, appWidgetId).pair }
            .toSet()
    }

    internal fun encodePair(pair: CurrencyPair): String {
        val base = WidgetCurrencies.find(pair.base)?.code ?: CurrencyPair.Default.base
        val quote = WidgetCurrencies.find(pair.quote)?.code ?: CurrencyPair.Default.quote
        return "$base$PAIR_SEPARATOR$quote"
    }

    internal fun parsePair(stored: String): CurrencyPair? {
        val parts = stored.split(PAIR_SEPARATOR)
        if (parts.size != 2) return null
        val base = WidgetCurrencies.find(parts[0]) ?: return null
        val quote = WidgetCurrencies.find(parts[1]) ?: return null
        return CurrencyPair(base.code, quote.code)
    }

    internal fun encodeSettings(settings: WidgetSettings): String = listOf(
        encodePair(settings.pair),
        settings.surface.name.lowercase(),
        settings.theme.name.lowercase(),
        if (settings.showWeekChange) "1" else "0",
    ).joinToString(FIELD_SEPARATOR)

    internal fun parseSettings(stored: String): WidgetSettings? {
        val parts = stored.split(FIELD_SEPARATOR)
        // A pair-only value is the format written before appearance settings existed.
        if (parts.size == 1) {
            return parsePair(parts[0])?.let { WidgetSettings(pair = it) }
        }
        if (parts.size != FIELD_COUNT && parts.size != LEGACY_FIELD_COUNT) return null
        val pair = parsePair(parts[0]) ?: return null
        return WidgetSettings(
            pair = pair,
            surface = when (parts[1]) {
                "solid" -> WidgetSurface.Solid
                else -> WidgetSurface.Glass
            },
            theme = when (parts[2]) {
                "dark" -> WidgetTheme.Dark
                "light" -> WidgetTheme.Light
                else -> WidgetTheme.System
            },
            showWeekChange = parts[3] == "1",
        )
    }

    private fun store(context: Context) = SharedPreferencesStore(context)
}
