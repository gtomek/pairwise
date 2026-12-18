package uk.org.tomek.pairwise.widget

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

internal const val ONE_TIME_WORK_NAME = "pairwise-widget-refresh"
internal const val PERIODIC_WORK_NAME = "pairwise-widget-periodic"
internal const val REFRESH_INTERVAL_HOURS = 3L
internal const val BACKOFF_MINUTES = 15L

private val networkConstraint = Constraints.Builder()
    .setRequiredNetworkType(NetworkType.CONNECTED)
    .build()

/** Sink for the WorkManager operations used by the widget worker. */
internal interface WidgetWorkSink {
    fun enqueueUnique(name: String, policy: ExistingWorkPolicy, request: OneTimeWorkRequest)

    fun enqueueUniquePeriodic(name: String, policy: ExistingPeriodicWorkPolicy, request: PeriodicWorkRequest)

    fun cancelUnique(name: String)
}

/** Builds and submits the worker's one-time and periodic requests. */
internal class WidgetWorkScheduler(private val sink: WidgetWorkSink) {

    fun enqueueNow(policy: ExistingWorkPolicy = ExistingWorkPolicy.KEEP) {
        sink.enqueueUnique(ONE_TIME_WORK_NAME, policy, oneTimeWorkRequest())
    }

    fun schedulePeriodic() {
        sink.enqueueUniquePeriodic(PERIODIC_WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, periodicWorkRequest())
    }

    fun cancelPeriodic() {
        sink.cancelUnique(PERIODIC_WORK_NAME)
    }
}

internal fun oneTimeWorkRequest(): OneTimeWorkRequest = OneTimeWorkRequestBuilder<WidgetUpdateWorker>()
    .setConstraints(networkConstraint)
    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_MINUTES, TimeUnit.MINUTES)
    .build()

internal fun periodicWorkRequest(): PeriodicWorkRequest = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(
    REFRESH_INTERVAL_HOURS,
    TimeUnit.HOURS,
)
    .setConstraints(networkConstraint)
    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_MINUTES, TimeUnit.MINUTES)
    .build()

private class WorkManagerWidgetWorkSink(context: Context) : WidgetWorkSink {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    override fun enqueueUnique(name: String, policy: ExistingWorkPolicy, request: OneTimeWorkRequest) {
        workManager.enqueueUniqueWork(name, policy, request)
    }

    override fun enqueueUniquePeriodic(
        name: String,
        policy: ExistingPeriodicWorkPolicy,
        request: PeriodicWorkRequest,
    ) {
        workManager.enqueueUniquePeriodicWork(name, policy, request)
    }

    override fun cancelUnique(name: String) {
        workManager.cancelUniqueWork(name)
    }
}

internal fun widgetWorkScheduler(context: Context): WidgetWorkScheduler =
    WidgetWorkScheduler(WorkManagerWidgetWorkSink(context))
