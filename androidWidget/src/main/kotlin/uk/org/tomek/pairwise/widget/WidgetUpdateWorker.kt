package uk.org.tomek.pairwise.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import co.touchlab.kermit.Logger
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.networking.widget.WidgetRates
import java.util.concurrent.TimeUnit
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
        val glanceIds = manager.getGlanceIds(PairwiseWidget::class.java)
        if (glanceIds.isEmpty()) return Result.success()

        val pairs = glanceIds.mapNotNull { glanceId ->
            runCatching { manager.getAppWidgetId(glanceId) }.getOrNull()
        }.map { appWidgetId ->
            WidgetPreferences.loadSettings(context, appWidgetId).pair
        }.distinct()

        val nowMillis = Clock.System.now().toEpochMilliseconds()
        var retryableFailure = false
        val snapshots = mutableMapOf<CurrencyPair, CachedSnapshot>()
        for (pair in pairs) {
            val cached = WidgetSnapshotCache.loadCached(context, pair)
            if (cached != null &&
                WidgetSnapshotCache.isFresh(cached, nowMillis, FRESH_WINDOW_MILLIS)
            ) {
                snapshots[pair] = cached
                continue
            }

            val result = WidgetRates.snapshotResult(pair.base, pair.quote)
            val fetched = result.snapshot
            if (fetched != null) {
                snapshots[pair] = WidgetSnapshotCache.store(context, fetched, nowMillis)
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

        // Push each instance's snapshot into Glance state before recomposing. A running
        // composition observes these keys, so it advances without waiting for provideGlance.
        for (glanceId in glanceIds) {
            val appWidgetId = runCatching { manager.getAppWidgetId(glanceId) }.getOrNull()
                ?: continue
            val settings = WidgetPreferences.loadSettings(context, appWidgetId)
            val cached = snapshots[settings.pair]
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
        }

        // Recompose every instance even when one pair failed: the others can still advance.
        PairwiseWidget().updateAll(context)

        return if (retryableFailure) Result.retry() else Result.success()
    }

    companion object {

        private const val ONE_TIME_WORK = "pairwise-widget-refresh"
        private const val PERIODIC_WORK = "pairwise-widget-periodic"
        private const val REFRESH_INTERVAL_HOURS = 3L

        /**
         * Opening the app repeatedly should not hammer the rate service. Daily reference rates
         * do not change in this window; a later foreground pass will refresh normally.
         */
        private const val FRESH_WINDOW_MILLIS = 30 * 60 * 1000L

        private val networkConstraint = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        /** Requests a refresh soon; used when the app opens or a widget is configured. */
        fun enqueueNow(context: Context, policy: ExistingWorkPolicy = ExistingWorkPolicy.KEEP) {
            val request = OneTimeWorkRequestBuilder<WidgetUpdateWorker>()
                .setConstraints(networkConstraint)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(ONE_TIME_WORK, policy, request)
        }

        /** Keeps widgets fresh while they are on the home screen. */
        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(
                REFRESH_INTERVAL_HOURS,
                TimeUnit.HOURS,
            )
                .setConstraints(networkConstraint)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }

        fun cancelPeriodic(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(PERIODIC_WORK)
        }
    }
}
