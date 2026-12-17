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

    private suspend fun refresh(
        loadGlanceIds: suspend () -> List<GlanceId>,
        appWidgetIdFor: (GlanceId) -> Int = { glanceId -> (glanceId as TestGlanceId).id + 100 },
        updateState: suspend (GlanceId, WidgetSettings, CachedSnapshot?) -> Unit = { _, _, _ -> },
        updateWidget: suspend (GlanceId) -> Unit = {},
        fetchSnapshot: suspend (CurrencyPair) -> WidgetSnapshotResult = { pair ->
            WidgetSnapshotResult(snapshot(pair), retryable = false)
        },
    ): Boolean {
        val coordinator = WidgetRefreshCoordinator(
            loadGlanceIds = loadGlanceIds,
            appWidgetIdFor = appWidgetIdFor,
            loadSettings = { appWidgetId ->
                WidgetSettings(pair = pairByAppWidgetId.getValue(appWidgetId))
            },
            updateState = updateState,
            updateWidget = updateWidget,
        )
        return coordinator.refresh(
            nowMillis = 1_000L,
            freshWindowMillis = 600_000L,
            loadCached = { null },
            fetchSnapshot = fetchSnapshot,
            storeSnapshot = { snapshot, storedAtMillis ->
                CachedSnapshot(snapshot, storedAtMillis)
            },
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
