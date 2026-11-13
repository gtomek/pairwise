package uk.org.tomek.pairwise.widget

import android.content.Context
import co.touchlab.kermit.Logger
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.persistence.SharedPreferencesStore

/**
 * Last successful snapshot for each pair.
 *
 * A widget must render immediately, before WorkManager has had a chance to fetch anything, and
 * must keep showing something useful when the device is offline. The cache is keyed by pair
 * rather than widget id so two widgets sharing a pair share one value.
 */
internal object WidgetSnapshotCache {

    private const val KEY_PREFIX = "widget.snapshot."
    private const val SEPARATOR = "|"

    fun load(context: Context, pair: CurrencyPair): PairSnapshot? {
        val stored = store(context).getString(key(pair)) ?: return null
        return decode(pair, stored).also { snapshot ->
            if (snapshot == null) {
                Logger.w { "Ignoring an unreadable cached widget snapshot for $pair" }
            }
        }
    }

    fun store(context: Context, snapshot: PairSnapshot) {
        runCatching {
            store(context).putString(
                key(CurrencyPair(snapshot.base, snapshot.quote)),
                encode(snapshot),
            )
        }.onFailure { error ->
            Logger.w(error) { "Could not cache the widget snapshot" }
        }
    }

    /** Encodes a snapshot for both preferences and Glance state. Pair first detects staleness. */
    fun encode(snapshot: PairSnapshot): String = listOf(
        snapshot.base,
        snapshot.quote,
        snapshot.rate.toString(),
        snapshot.deltaPct?.toString().orEmpty(),
        snapshot.date.toString(),
    ).joinToString(SEPARATOR)

    fun decode(expected: CurrencyPair, stored: String): PairSnapshot? = runCatching {
        val parts = stored.split(SEPARATOR)
        if (parts.size != 5) return@runCatching null
        if (!parts[0].equals(expected.base, ignoreCase = true)) return@runCatching null
        if (!parts[1].equals(expected.quote, ignoreCase = true)) return@runCatching null
        val rate = parts[2].toDoubleOrNull() ?: return@runCatching null
        val delta = parts[3].takeIf { it.isNotEmpty() }?.toDoubleOrNull()
        val date = LocalDate.parse(parts[4])
        if (!rate.isFinite()) return@runCatching null
        PairSnapshot(
            base = parts[0],
            quote = parts[1],
            rate = rate,
            deltaPct = delta?.takeIf { it.isFinite() },
            date = date,
        )
    }.getOrNull()

    private fun key(pair: CurrencyPair): String = KEY_PREFIX + pair.base + "/" + pair.quote

    private fun store(context: Context) = SharedPreferencesStore(context)
}
