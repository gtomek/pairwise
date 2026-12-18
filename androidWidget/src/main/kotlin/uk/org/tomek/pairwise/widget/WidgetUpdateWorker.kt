package uk.org.tomek.pairwise.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkerParameters
import uk.org.tomek.pairwise.networking.widget.WidgetRates
import kotlin.time.Clock

/**
 * Refreshes every placed widget.
 *
 * The worker owns the network call, so the widget receiver can return within the platform's
 * broadcast budget and the widget itself only ever reads cached values. Each distinct pair is
 * fetched once, even when several widgets use it.
 */
class WidgetUpdateWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val manager = GlanceAppWidgetManager(context)
        val widget = PairwiseWidget()
        val coordinator = WidgetRefreshCoordinator(
            loadGlanceIds = { manager.getGlanceIds(PairwiseWidget::class.java) },
            appWidgetIdFor = { glanceId -> manager.getAppWidgetId(glanceId) },
            loadSettings = { appWidgetId -> WidgetPreferences.loadSettings(context, appWidgetId) },
            updateState = { glanceId, settings, cached ->
                updateAppWidgetState(context, glanceId) { preferences ->
                    preferences[WIDGET_SETTINGS_KEY] = WidgetPreferences.encodeSettings(settings)
                    preferences.remove(WIDGET_LEGACY_PAIR_KEY)
                    if (cached != null) {
                        preferences[WIDGET_SNAPSHOT_KEY] = WidgetSnapshotCache.encode(
                            cached.snapshot,
                            cached.storedAtMillis,
                        )
                    }
                }
            },
            updateWidget = { glanceId -> widget.update(context, glanceId) },
        )
        val retry = coordinator.refresh(
            nowMillis = Clock.System.now().toEpochMilliseconds(),
            freshWindowMillis = FRESH_WINDOW_MILLIS,
            loadCached = { pair -> WidgetSnapshotCache.loadCached(context, pair) },
            fetchSnapshot = { pair -> WidgetRates.snapshotResult(pair.base, pair.quote) },
            storeSnapshot = { snapshot, storedAtMillis ->
                WidgetSnapshotCache.store(context, snapshot, storedAtMillis)
            },
        )
        return if (retry) Result.retry() else Result.success()
    }

    companion object {

        /**
         * Opening the app repeatedly should not hammer the rate service. Daily reference rates
         * do not change in this window; a later foreground pass will refresh normally.
         */
        private const val FRESH_WINDOW_MILLIS = 30 * 60 * 1000L

        /** Requests a refresh soon; used when the app opens or a widget is configured. */
        fun enqueueNow(context: Context, policy: ExistingWorkPolicy = ExistingWorkPolicy.KEEP) {
            widgetWorkScheduler(context).enqueueNow(policy)
        }

        /** Keeps widgets fresh while they are on the home screen. */
        fun schedulePeriodic(context: Context) {
            widgetWorkScheduler(context).schedulePeriodic()
        }

        fun cancelPeriodic(context: Context) {
            widgetWorkScheduler(context).cancelPeriodic()
        }
    }
}
