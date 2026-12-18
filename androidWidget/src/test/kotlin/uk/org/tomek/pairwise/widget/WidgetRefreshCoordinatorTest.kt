package uk.org.tomek.pairwise.widget

import androidx.glance.GlanceId
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.networking.widget.WidgetSnapshotResult

class WidgetRefreshCoordinatorTest {

    private data class TestGlanceId(val id: Int) : GlanceId

    private val GlanceId.testId: Int
        get() = (this as TestGlanceId).id

    private val eurChf = CurrencyPair("EUR", "CHF")
    private val gbpJpy = CurrencyPair("GBP", "JPY")
    private val usdCad = CurrencyPair("USD", "CAD")
    private val pairByAppWidgetId = mapOf(101 to eurChf, 102 to gbpJpy, 103 to usdCad)

    @Test
    fun enumerationFailureRequestsRetry() = runBlocking {
        var updated = false
        val retry = refresh(
            loadGlanceIds = { throw IllegalStateException("manager unavailable") },
            updateState = { _, _, _ -> updated = true },
        )

        assertTrue(retry)
        assertFalse(updated)
    }

    @Test
    fun emptyWidgetListSucceedsWithoutWork() = runBlocking {
        var fetched = false
        val retry = refresh(
            loadGlanceIds = { emptyList() },
            fetchSnapshot = { pair ->
                fetched = true
                WidgetSnapshotResult(snapshot(pair), retryable = false)
            },
        )

        assertFalse(retry)
        assertFalse(fetched)
    }

    @Test
    fun lookupFailureForOneWidgetStillRefreshesOthers() = runBlocking {
        val ids = listOf(TestGlanceId(1), TestGlanceId(2), TestGlanceId(3))
        val fetched = mutableListOf<CurrencyPair>()
        val stateUpdates = mutableListOf<Int>()
        val recompositions = mutableListOf<Int>()
        val retry = refresh(
            loadGlanceIds = { ids },
            appWidgetIdFor = { glanceId ->
                if (glanceId == ids[1]) throw IllegalStateException("missing widget")
                glanceId.testId + 100
            },
            updateState = { glanceId, _, _ -> stateUpdates += glanceId.testId },
            updateWidget = { glanceId -> recompositions += glanceId.testId },
            fetchSnapshot = { pair ->
                fetched += pair
                WidgetSnapshotResult(snapshot(pair), retryable = false)
            },
        )

        assertFalse(retry)
        assertEquals(listOf(eurChf, usdCad), fetched)
        assertEquals(listOf(1, 3), stateUpdates)
        assertEquals(listOf(1, 3), recompositions)
    }

    @Test
    fun stateWriteFailureForOneWidgetStillUpdatesOthers() = runBlocking {
        val ids = listOf(TestGlanceId(1), TestGlanceId(2), TestGlanceId(3))
        val stateUpdates = mutableListOf<Int>()
        val recompositions = mutableListOf<Int>()
        val retry = refresh(
            loadGlanceIds = { ids },
            updateState = { glanceId, _, _ ->
                stateUpdates += glanceId.testId
                if (glanceId.testId == 1) throw IllegalStateException("state failed")
            },
            updateWidget = { glanceId -> recompositions += glanceId.testId },
        )

        assertFalse(retry)
        assertEquals(listOf(1, 2, 3), stateUpdates)
        assertEquals(listOf(1, 2, 3), recompositions)
    }

    @Test
    fun recomposeFailureForOneWidgetStillUpdatesOthers() = runBlocking {
        val ids = listOf(TestGlanceId(1), TestGlanceId(2), TestGlanceId(3))
        val stateUpdates = mutableListOf<Int>()
        val recompositions = mutableListOf<Int>()
        val retry = refresh(
            loadGlanceIds = { ids },
            updateState = { glanceId, _, _ -> stateUpdates += glanceId.testId },
            updateWidget = { glanceId ->
                recompositions += glanceId.testId
                if (glanceId.testId == 2) throw IllegalStateException("update failed")
            },
        )

        assertFalse(retry)
        assertEquals(listOf(1, 2, 3), stateUpdates)
        assertEquals(listOf(1, 2, 3), recompositions)
    }

    @Test
    fun fetchFailureForOnePairRetriesAndStillUpdatesEveryWidget() = runBlocking {
        val ids = listOf(TestGlanceId(1), TestGlanceId(2))
        val stateSnapshots = mutableMapOf<Int, CachedSnapshot?>()
        val recompositions = mutableListOf<Int>()
        val retry = refresh(
            loadGlanceIds = { ids },
            updateState = { glanceId, _, cached -> stateSnapshots[glanceId.testId] = cached },
            updateWidget = { glanceId -> recompositions += glanceId.testId },
            fetchSnapshot = { pair ->
                if (pair == eurChf) throw IllegalStateException("fetch failed")
                WidgetSnapshotResult(snapshot(pair), retryable = false)
            },
        )

        assertTrue(retry)
        assertEquals(setOf(1, 2), stateSnapshots.keys)
        assertEquals(listOf(1, 2), recompositions)
    }

    @Test
    fun widgetsSharingPairFetchOnceAndUpdateEveryInstance() = runBlocking {
        val ids = listOf(TestGlanceId(1), TestGlanceId(2))
        val fetched = mutableListOf<CurrencyPair>()
        val stateSnapshots = mutableMapOf<Int, CachedSnapshot?>()
        val retry = refresh(
            loadGlanceIds = { ids },
            settingsFor = { WidgetSettings(pair = eurChf) },
            updateState = { glanceId, _, cached -> stateSnapshots[glanceId.testId] = cached },
            fetchSnapshot = { pair ->
                fetched += pair
                WidgetSnapshotResult(snapshot(pair), retryable = false)
            },
        )

        assertFalse(retry)
        assertEquals(listOf(eurChf), fetched)
        assertEquals(setOf(1, 2), stateSnapshots.keys)
        assertEquals(1_000L, stateSnapshots.getValue(1)?.storedAtMillis)
        assertEquals(stateSnapshots[1], stateSnapshots[2])
    }

    @Test
    fun freshCacheSkipsFetchAndReusesCachedSnapshot() = runBlocking {
        val cached = CachedSnapshot(snapshot(eurChf), storedAtMillis = 699_500L)
        var fetched = false
        var applied: CachedSnapshot? = null
        val retry = refresh(
            nowMillis = 700_000L,
            loadGlanceIds = { listOf(TestGlanceId(1)) },
            loadCached = { pair -> cached.takeIf { pair == eurChf } },
            fetchSnapshot = { pair ->
                fetched = true
                WidgetSnapshotResult(snapshot(pair), retryable = false)
            },
            updateState = { _, _, state -> applied = state },
        )

        assertFalse(retry)
        assertFalse(fetched)
        assertEquals(cached, applied)
    }

    @Test
    fun staleCacheRefetchesAndStoresWithInjectedNow() = runBlocking {
        val stale = CachedSnapshot(snapshot(eurChf), storedAtMillis = 100L)
        val refreshedSnapshot = snapshot(eurChf).copy(rate = 2.0)
        var fetchCount = 0
        var storedSnapshot: PairSnapshot? = null
        var storedAtMillis: Long? = null
        var applied: CachedSnapshot? = null
        val retry = refresh(
            nowMillis = 700_000L,
            loadGlanceIds = { listOf(TestGlanceId(1)) },
            loadCached = { stale },
            fetchSnapshot = {
                fetchCount += 1
                WidgetSnapshotResult(refreshedSnapshot, retryable = false)
            },
            storeSnapshot = { newSnapshot, now ->
                storedSnapshot = newSnapshot
                storedAtMillis = now
                CachedSnapshot(newSnapshot, now)
            },
            updateState = { _, _, state -> applied = state },
        )

        assertFalse(retry)
        assertEquals(1, fetchCount)
        assertEquals(refreshedSnapshot, storedSnapshot)
        assertEquals(700_000L, storedAtMillis)
        assertEquals(2.0, applied?.snapshot?.rate)
        assertEquals(700_000L, applied?.storedAtMillis)
    }

    @Test
    fun failedFetchKeepsCachedSnapshotAndHonoursRetryableFlag() = runBlocking {
        val stale = CachedSnapshot(snapshot(eurChf), storedAtMillis = 100L)
        for (retryable in listOf(true, false)) {
            var applied: CachedSnapshot? = null
            val retry = refresh(
                nowMillis = 700_000L,
                loadGlanceIds = { listOf(TestGlanceId(1)) },
                loadCached = { stale },
                fetchSnapshot = { WidgetSnapshotResult(snapshot = null, retryable = retryable) },
                updateState = { _, _, state -> applied = state },
            )

            assertEquals(retryable, retry)
            assertEquals(stale, applied)
        }
    }

    @Test
    fun failedFetchWithoutCacheStillRecomposesWithoutSnapshot() = runBlocking {
        val stateUpdates = mutableListOf<Pair<Int, CachedSnapshot?>>()
        val recompositions = mutableListOf<Int>()
        val retry = refresh(
            loadGlanceIds = { listOf(TestGlanceId(1)) },
            updateState = { glanceId, _, cached -> stateUpdates += glanceId.testId to cached },
            updateWidget = { glanceId -> recompositions += glanceId.testId },
            fetchSnapshot = { WidgetSnapshotResult(snapshot = null, retryable = false) },
        )

        assertFalse(retry)
        assertEquals(listOf(1 to null), stateUpdates)
        assertEquals(listOf(1), recompositions)
    }

    private suspend fun refresh(
        nowMillis: Long = 1_000L,
        loadGlanceIds: suspend () -> List<GlanceId>,
        appWidgetIdFor: (GlanceId) -> Int = { glanceId -> (glanceId as TestGlanceId).id + 100 },
        settingsFor: (Int) -> WidgetSettings = { appWidgetId ->
            WidgetSettings(pair = pairByAppWidgetId.getValue(appWidgetId))
        },
        updateState: suspend (GlanceId, WidgetSettings, CachedSnapshot?) -> Unit = { _, _, _ -> },
        updateWidget: suspend (GlanceId) -> Unit = {},
        loadCached: (CurrencyPair) -> CachedSnapshot? = { null },
        fetchSnapshot: suspend (CurrencyPair) -> WidgetSnapshotResult = { pair ->
            WidgetSnapshotResult(snapshot(pair), retryable = false)
        },
        storeSnapshot: (PairSnapshot, Long) -> CachedSnapshot = { snapshot, storedAtMillis ->
            CachedSnapshot(snapshot, storedAtMillis)
        },
    ): Boolean {
        val coordinator = WidgetRefreshCoordinator(
            loadGlanceIds = loadGlanceIds,
            appWidgetIdFor = appWidgetIdFor,
            loadSettings = settingsFor,
            updateState = updateState,
            updateWidget = updateWidget,
        )
        return coordinator.refresh(
            nowMillis = nowMillis,
            freshWindowMillis = 600_000L,
            loadCached = loadCached,
            fetchSnapshot = fetchSnapshot,
            storeSnapshot = storeSnapshot,
        )
    }

    private fun snapshot(pair: CurrencyPair) = PairSnapshot(
        base = pair.base,
        quote = pair.quote,
        rate = 1.0,
        deltaPct = null,
        date = LocalDate(2026, 11, 13),
        weekDeltaPct = null,
        series = emptyList(),
    )
}
