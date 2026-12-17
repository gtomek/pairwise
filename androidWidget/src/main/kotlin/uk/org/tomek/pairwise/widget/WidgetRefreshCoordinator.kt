package uk.org.tomek.pairwise.widget

import androidx.glance.GlanceId
import co.touchlab.kermit.Logger
import kotlinx.coroutines.CancellationException
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.networking.widget.WidgetSnapshotResult

/**
 * Applies one refresh pass across the placed widget instances.
 *
 * Manager lookups, state writes and recompositions are isolated per widget, so one failing
 * instance cannot prevent the others from updating. [refresh] returns true when WorkManager
 * should retry because enumeration or a network fetch failed.
 */
internal class WidgetRefreshCoordinator(
    private val loadGlanceIds: suspend () -> List<GlanceId>,
    private val appWidgetIdFor: (GlanceId) -> Int,
    private val loadSettings: (Int) -> WidgetSettings,
    private val updateState: suspend (GlanceId, WidgetSettings, CachedSnapshot?) -> Unit,
    private val updateWidget: suspend (GlanceId) -> Unit,
) {

    suspend fun refresh(
        nowMillis: Long,
        freshWindowMillis: Long,
        loadCached: (CurrencyPair) -> CachedSnapshot?,
        fetchSnapshot: suspend (CurrencyPair) -> WidgetSnapshotResult,
        storeSnapshot: (PairSnapshot, Long) -> CachedSnapshot,
    ): Boolean {
        val glanceIds = attempt("Could not list the placed widgets") { loadGlanceIds() } ?: return true
        if (glanceIds.isEmpty()) return false

        val pairs = configuredPairs(glanceIds)
        val batch = fetchSnapshots(
            pairs = pairs,
            nowMillis = nowMillis,
            freshWindowMillis = freshWindowMillis,
            loadCached = loadCached,
            fetchSnapshot = fetchSnapshot,
            storeSnapshot = storeSnapshot,
        )
        // Push each instance's snapshot into Glance state before recomposing. A running
        // composition observes these keys, so it advances without waiting for provideGlance.
        updateWidgets(glanceIds, batch.snapshots)
        return batch.retryable
    }

    private fun configuredPairs(glanceIds: List<GlanceId>): List<CurrencyPair> = glanceIds.mapNotNull { glanceId ->
        val appWidgetId = attempt("Could not resolve a widget id") {
            appWidgetIdFor(glanceId)
        } ?: return@mapNotNull null
        attempt("Could not load settings for widget $appWidgetId") {
            loadSettings(appWidgetId).pair
        }
    }.distinct()

    private suspend fun fetchSnapshots(
        pairs: List<CurrencyPair>,
        nowMillis: Long,
        freshWindowMillis: Long,
        loadCached: (CurrencyPair) -> CachedSnapshot?,
        fetchSnapshot: suspend (CurrencyPair) -> WidgetSnapshotResult,
        storeSnapshot: (PairSnapshot, Long) -> CachedSnapshot,
    ): SnapshotBatch {
        var retryableFailure = false
        val snapshots = mutableMapOf<CurrencyPair, CachedSnapshot>()
        for (pair in pairs) {
            val cached = loadCached(pair)
            if (cached != null && WidgetSnapshotCache.isFresh(cached, nowMillis, freshWindowMillis)) {
                snapshots[pair] = cached
            } else {
                val result = attempt("Could not fetch a widget rate for $pair") {
                    fetchSnapshot(pair)
                } ?: WidgetSnapshotResult(snapshot = null, retryable = true)
                val fetched = result.snapshot
                if (fetched != null) {
                    snapshots[pair] = storeSnapshot(fetched, nowMillis)
                } else {
                    // A cached value is still worth showing, but a retryable network failure should
                    // be retried. A permanent NotFound must not keep WorkManager spinning.
                    retryableFailure = retryableFailure || result.retryable
                    if (cached != null) {
                        snapshots[pair] = cached
                    } else {
                        Logger.w { "No widget rate available for $pair" }
                    }
                }
            }
        }
        return SnapshotBatch(snapshots = snapshots, retryable = retryableFailure)
    }

    private suspend fun updateWidgets(glanceIds: List<GlanceId>, snapshots: Map<CurrencyPair, CachedSnapshot>) {
        for (glanceId in glanceIds) {
            refreshWidgetInstance(glanceId, snapshots)
        }
    }

    private suspend fun refreshWidgetInstance(glanceId: GlanceId, snapshots: Map<CurrencyPair, CachedSnapshot>) {
        val appWidgetId = attempt("Could not resolve a widget id") {
            appWidgetIdFor(glanceId)
        } ?: return
        val settings = attempt("Could not load settings for widget $appWidgetId") {
            loadSettings(appWidgetId)
        } ?: return
        val cached = snapshots[settings.pair]
        attempt("Could not update state for widget $appWidgetId") {
            updateState(glanceId, settings, cached)
        }
        // Recompose even when another instance or pair failed: the rest can still advance.
        attempt("Could not recompose widget $appWidgetId") {
            updateWidget(glanceId)
        }
    }

    private inline fun <T> attempt(operation: String, block: () -> T): T? {
        val result = runCatching(block)
        val error = result.exceptionOrNull()
        if (error is CancellationException) throw error
        error?.let { Logger.w(it) { operation } }
        return result.getOrNull()
    }

    private data class SnapshotBatch(val snapshots: Map<CurrencyPair, CachedSnapshot>, val retryable: Boolean)
}
