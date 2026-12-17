package uk.org.tomek.pairwise.widget

import android.content.Context

/**
 * Clears per-instance state once a launcher widget has been deleted.
 *
 * Snapshots are cached per currency pair and shared by widgets showing that pair, so a snapshot
 * is removed only when no remaining widget still uses it.
 */
internal object WidgetDeletionCleanup {

    fun clear(context: Context, appWidgetIds: IntArray) {
        val deletedPairs = appWidgetIds.map { appWidgetId ->
            WidgetPreferences.loadSettings(context, appWidgetId).pair
        }.toSet()
        appWidgetIds.forEach { appWidgetId ->
            WidgetPreferences.clear(context, appWidgetId)
        }

        val remainingPairs = WidgetPreferences.configuredPairs(context)
        deletedPairs.forEach { pair ->
            if (pair !in remainingPairs) {
                WidgetSnapshotCache.clear(context, pair)
            }
        }
    }
}
