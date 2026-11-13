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
import java.util.concurrent.TimeUnit
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.networking.widget.WidgetRates

/**
 * Refreshes every placed widget.
 *
 * The worker owns the network call, so the widget receiver can return within the platform's
 * broadcast budget and the widget itself only ever reads cached values. Each distinct pair is
 * fetched once, even when several widgets use it.
 */
class WidgetUpdateWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val manager = GlanceAppWidgetManager(context)
        val glanceIds = manager.getGlanceIds(PairwiseWidget::class.java)
        if (glanceIds.isEmpty()) return Result.success()

        val pairs = glanceIds.mapNotNull { glanceId ->
            runCatching { manager.getAppWidgetId(glanceId) }.getOrNull()
        }.map { appWidgetId ->
            WidgetPreferences.load(context, appWidgetId)
        }.distinct()

        var missingData = false
        val snapshots = mutableMapOf<CurrencyPair, PairSnapshot>()
        for (pair in pairs) {
            val fetched = WidgetRates.snapshot(pair.base, pair.quote)
            if (fetched != null) {
                WidgetSnapshotCache.store(context, fetched)
                snapshots[pair] = fetched
            } else {
                val cached = WidgetSnapshotCache.load(context, pair)
                if (cached != null) {
                    snapshots[pair] = cached
                } else {
                    missingData = true
                    Logger.w { "No widget rate available for $pair" }
                }
            }
        }

        // Push each instance's snapshot into Glance state before recomposing. A running
        // composition observes these keys, so it advances without waiting for provideGlance.
        for (glanceId in glanceIds) {
            val appWidgetId = runCatching { manager.getAppWidgetId(glanceId) }.getOrNull()
                ?: continue
            val pair = WidgetPreferences.load(context, appWidgetId)
            val snapshot = snapshots[pair] ?: continue
            updateAppWidgetState(context, glanceId) { preferences ->
                preferences[WIDGET_SNAPSHOT_KEY] = WidgetSnapshotCache.encode(snapshot)
            }
        }

        // Recompose every instance even when one pair failed: the others can still advance.
        PairwiseWidget().updateAll(context)

        return if (missingData) Result.retry() else Result.success()
    }

    companion object {

        private const val ONE_TIME_WORK = "pairwise-widget-refresh"
        private const val PERIODIC_WORK = "pairwise-widget-periodic"
        private const val REFRESH_INTERVAL_HOURS = 3L

        private val networkConstraint = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        /** Requests a refresh soon; used when the app opens or a widget is configured. */
        fun enqueueNow(
            context: Context,
            policy: ExistingWorkPolicy = ExistingWorkPolicy.KEEP,
        ) {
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
