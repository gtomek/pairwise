package uk.org.tomek.pairwise.widget

import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.domain.model.RatePoint

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WidgetSnapshotCacheTest {

    private val pair = CurrencyPair("EUR", "CHF")
    private val snapshot = PairSnapshot(
        base = "EUR",
        quote = "CHF",
        rate = 0.92299,
        deltaPct = 0.0227,
        date = LocalDate(2026, 11, 13),
        weekDeltaPct = -0.14,
        series = listOf(
            RatePoint(LocalDate(2026, 11, 6), 0.92428),
            RatePoint(LocalDate(2026, 11, 10), 0.9235),
            RatePoint(LocalDate(2026, 11, 13), 0.92299),
        ),
    )

    @Test
    fun roundTripPreservesSnapshotAndTimestamp() {
        val encoded = WidgetSnapshotCache.encode(snapshot, fetchedAtMillis = 1_250L)

        val decoded = WidgetSnapshotCache.decodeCached(pair, encoded)

        assertEquals(snapshot, decoded?.snapshot)
        assertEquals(1_250L, decoded?.storedAtMillis)
    }

    @Test
    fun nullDeltaAndMissingSeriesRoundTrip() {
        val withoutDelta = snapshot.copy(
            deltaPct = null,
            weekDeltaPct = null,
            series = emptyList(),
        )

        val decoded = WidgetSnapshotCache.decodeCached(
            pair,
            WidgetSnapshotCache.encode(withoutDelta, fetchedAtMillis = 1L),
        )

        assertEquals(withoutDelta, decoded?.snapshot)
    }

    @Test
    fun pairMismatchIsRejected() {
        val encoded = WidgetSnapshotCache.encode(snapshot, fetchedAtMillis = 1L)

        assertNull(WidgetSnapshotCache.decodeCached(CurrencyPair("GBP", "CHF"), encoded))
    }

    @Test
    fun legacyFivePartValueIsReadableButStale() {
        val legacy = "EUR|CHF|0.92299|0.0227|2026-11-13"

        val decoded = WidgetSnapshotCache.decodeCached(pair, legacy)

        assertEquals(
            snapshot.copy(weekDeltaPct = null, series = emptyList()),
            decoded?.snapshot,
        )
        assertEquals(0L, decoded?.storedAtMillis)
        assertFalse(WidgetSnapshotCache.isFresh(decoded!!, nowMillis = 1_000L, maxAgeMillis = 10_000L))
    }

    @Test
    fun legacySixPartValueKeepsDeltaAndTimestamp() {
        val legacy = "EUR|CHF|0.92299|0.0227|2026-11-13|1250"

        val decoded = WidgetSnapshotCache.decodeCached(pair, legacy)

        assertEquals(
            snapshot.copy(weekDeltaPct = null, series = emptyList()),
            decoded?.snapshot,
        )
        assertEquals(1_250L, decoded?.storedAtMillis)
    }

    @Test
    fun malformedSeriesEntriesAreIgnored() {
        val stored = "EUR|CHF|0.92299|0.0227|2026-11-13|1250|-0.14|2026-11-06=0.92428;bad;2026-11-13=0.92299"

        val decoded = WidgetSnapshotCache.decodeCached(pair, stored)

        assertEquals(
            listOf(
                RatePoint(LocalDate(2026, 11, 6), 0.92428),
                RatePoint(LocalDate(2026, 11, 13), 0.92299),
            ),
            decoded?.snapshot?.series,
        )
    }

    @Test
    fun malformedOrNonFiniteValuesAreRejected() {
        assertNull(WidgetSnapshotCache.decodeCached(pair, "EUR|CHF|nope|0.1|2026-11-13|1"))
        assertNull(
            WidgetSnapshotCache.decodeCached(
                pair,
                "EUR|CHF|NaN|0.1|2026-11-13|1",
            ),
        )
        assertNull(
            WidgetSnapshotCache.decodeCached(
                pair,
                "EUR|CHF|0.9|0.1|not-a-date|1",
            ),
        )
    }

    @Test
    fun clearRemovesOnlyTheRequestedPair() {
        val context = RuntimeEnvironment.getApplication()
        val otherPair = CurrencyPair("GBP", "JPY")
        val otherSnapshot = snapshot.copy(base = "GBP", quote = "JPY")

        WidgetSnapshotCache.store(context, snapshot, fetchedAtMillis = 1_000L)
        WidgetSnapshotCache.store(context, otherSnapshot, fetchedAtMillis = 1_000L)

        WidgetSnapshotCache.clear(context, pair)

        assertNull(WidgetSnapshotCache.loadCached(context, pair))
        assertEquals(otherSnapshot, WidgetSnapshotCache.loadCached(context, otherPair)?.snapshot)
    }

    @Test
    fun freshnessChecksTheWindowAndClockSkew() {
        val cached = CachedSnapshot(snapshot, storedAtMillis = 1_000L)

        assertTrue(WidgetSnapshotCache.isFresh(cached, nowMillis = 1_500L, maxAgeMillis = 600L))
        assertFalse(WidgetSnapshotCache.isFresh(cached, nowMillis = 1_601L, maxAgeMillis = 600L))
        assertFalse(WidgetSnapshotCache.isFresh(cached, nowMillis = 900L, maxAgeMillis = 600L))
        assertFalse(
            WidgetSnapshotCache.isFresh(
                cached.copy(storedAtMillis = 0L),
                nowMillis = 1_000L,
                maxAgeMillis = 600L,
            ),
        )
    }
}
