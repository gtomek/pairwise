package uk.org.tomek.pairwise.widget

import android.content.Context
import co.touchlab.kermit.Logger
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.persistence.SharedPreferencesStore
import kotlin.time.Clock

/** A snapshot plus the time it was fetched, used to throttle foreground refreshes. */
internal data class CachedSnapshot(val snapshot: PairSnapshot, val storedAtMillis: Long)

/**
 * Last successful snapshot for each pair.
 *
 * A widget must render immediately, before WorkManager has had a chance to fetch anything, and
 * must keep showing something useful when the device is offline. The cache is keyed by pair
 * rather than widget id so two widgets sharing a pair share one value.
 */
@Suppress("TooManyFunctions") // Encoding, decoding and store operations share the cache format.
internal object WidgetSnapshotCache {

    private const val KEY_PREFIX = "widget.snapshot."
    private const val SEPARATOR = "|"
    private const val SERIES_SEPARATOR = ";"
    private const val POINT_SEPARATOR = "="
    private const val LEGACY_PARTS = 5
    private const val CURRENT_PARTS = 8
    private const val WEEK_DELTA_INDEX = 6
    private const val SERIES_INDEX = 7

    /** Timestamp slot; absent in five-part legacy values, which are treated as stale. */
    private const val TIMESTAMP_INDEX = 5

    fun load(context: Context, pair: CurrencyPair): PairSnapshot? = loadCached(context, pair)?.snapshot

    fun loadCached(context: Context, pair: CurrencyPair): CachedSnapshot? {
        val stored = store(context).getString(key(pair)) ?: return null
        return decodeCached(pair, stored).also { cached ->
            if (cached == null) {
                Logger.w { "Ignoring an unreadable cached widget snapshot for $pair" }
            }
        }
    }

    fun store(
        context: Context,
        snapshot: PairSnapshot,
        fetchedAtMillis: Long = Clock.System.now().toEpochMilliseconds(),
    ): CachedSnapshot {
        val cached = CachedSnapshot(snapshot = snapshot, storedAtMillis = fetchedAtMillis)
        runCatching {
            store(context).putString(
                key(CurrencyPair(snapshot.base, snapshot.quote)),
                encode(snapshot, fetchedAtMillis),
            )
        }.onFailure { error ->
            Logger.w(error) { "Could not cache the widget snapshot" }
        }
        return cached
    }

    fun clear(context: Context, pair: CurrencyPair) {
        store(context).remove(key(pair))
    }

    /** Encodes a snapshot for both preferences and Glance state. Pair first detects staleness. */
    fun encode(snapshot: PairSnapshot, fetchedAtMillis: Long): String = listOf(
        snapshot.base,
        snapshot.quote,
        snapshot.rate.toString(),
        snapshot.deltaPct?.toString().orEmpty(),
        snapshot.date.toString(),
        fetchedAtMillis.toString(),
        snapshot.weekDeltaPct?.toString().orEmpty(),
        encodeSeries(snapshot.series),
    ).joinToString(SEPARATOR)

    fun decode(expected: CurrencyPair, stored: String): PairSnapshot? = decodeCached(expected, stored)?.snapshot

    fun decodeCached(expected: CurrencyPair, stored: String): CachedSnapshot? = runCatching {
        val parts = stored.split(SEPARATOR)
        if (parts.size !in LEGACY_PARTS..CURRENT_PARTS) return@runCatching null
        if (!parts[0].equals(expected.base, ignoreCase = true)) return@runCatching null
        if (!parts[1].equals(expected.quote, ignoreCase = true)) return@runCatching null
        val rate = parts[2].toDoubleOrNull() ?: return@runCatching null
        val delta = parts[3].takeIf { it.isNotEmpty() }?.toDoubleOrNull()
        val date = LocalDate.parse(parts[4])
        if (!rate.isFinite()) return@runCatching null
        val weekDelta = parts.getOrNull(WEEK_DELTA_INDEX)
            ?.takeIf { it.isNotEmpty() }
            ?.toDoubleOrNull()
            ?.takeIf { it.isFinite() }
        val series = parts.getOrNull(SERIES_INDEX)
            ?.let(::decodeSeries)
            .orEmpty()
        CachedSnapshot(
            snapshot = PairSnapshot(
                base = parts[0],
                quote = parts[1],
                rate = rate,
                deltaPct = delta?.takeIf { it.isFinite() },
                date = date,
                weekDeltaPct = weekDelta,
                series = series,
            ),
            // A five-part value predates timestamps and is treated as stale.
            storedAtMillis = parts.getOrNull(TIMESTAMP_INDEX)?.toLongOrNull() ?: 0L,
        )
    }.getOrNull()

    private fun encodeSeries(series: List<RatePoint>): String = series.joinToString(SERIES_SEPARATOR) { point ->
        "${point.date}$POINT_SEPARATOR${point.rate}"
    }

    private fun decodeSeries(encoded: String): List<RatePoint> {
        if (encoded.isEmpty()) return emptyList()
        return encoded.split(SERIES_SEPARATOR).mapNotNull { entry ->
            val parts = entry.split(POINT_SEPARATOR)
            if (parts.size != 2) return@mapNotNull null
            val date = runCatching { LocalDate.parse(parts[0]) }.getOrNull() ?: return@mapNotNull null
            val rate = parts[1].toDoubleOrNull()?.takeIf { it.isFinite() } ?: return@mapNotNull null
            RatePoint(date = date, rate = rate)
        }
    }

    /** True when the value was fetched within [maxAgeMillis]. Legacy cache values are stale. */
    fun isFresh(cached: CachedSnapshot, nowMillis: Long, maxAgeMillis: Long): Boolean = cached.storedAtMillis > 0L &&
        nowMillis >= cached.storedAtMillis &&
        nowMillis - cached.storedAtMillis <= maxAgeMillis

    private fun key(pair: CurrencyPair): String = KEY_PREFIX + pair.base + "/" + pair.quote

    private fun store(context: Context) = SharedPreferencesStore(context)
}
