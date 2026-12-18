package uk.org.tomek.pairwise.widget

import androidx.work.BackoffPolicy
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.PeriodicWorkRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class WidgetWorkSchedulingTest {

    private class RecordingSink : WidgetWorkSink {
        var oneTime: Triple<String, ExistingWorkPolicy, OneTimeWorkRequest>? = null
        var periodic: Triple<String, ExistingPeriodicWorkPolicy, PeriodicWorkRequest>? = null
        var cancelled: String? = null

        override fun enqueueUnique(name: String, policy: ExistingWorkPolicy, request: OneTimeWorkRequest) {
            oneTime = Triple(name, policy, request)
        }

        override fun enqueueUniquePeriodic(
            name: String,
            policy: ExistingPeriodicWorkPolicy,
            request: PeriodicWorkRequest,
        ) {
            periodic = Triple(name, policy, request)
        }

        override fun cancelUnique(name: String) {
            cancelled = name
        }
    }

    @Test
    fun enqueueNowSubmitsOneTimeUniqueWorkWithRequestedPolicy() {
        val sink = RecordingSink()
        val scheduler = WidgetWorkScheduler(sink)

        scheduler.enqueueNow(ExistingWorkPolicy.REPLACE)

        val (name, policy, request) = sink.oneTime!!
        assertEquals(ONE_TIME_WORK_NAME, name)
        assertEquals(ExistingWorkPolicy.REPLACE, policy)
        val spec = request.workSpec
        assertEquals(WidgetUpdateWorker::class.java.name, spec.workerClassName)
        assertFalse(spec.isPeriodic)
        assertEquals(NetworkType.CONNECTED, spec.constraints.requiredNetworkType)
        assertEquals(BackoffPolicy.EXPONENTIAL, spec.backoffPolicy)
        assertEquals(TimeUnit.MINUTES.toMillis(BACKOFF_MINUTES), spec.backoffDelayDuration)
    }

    @Test
    fun enqueueNowDefaultsToKeepPolicy() {
        val sink = RecordingSink()
        WidgetWorkScheduler(sink).enqueueNow()

        assertEquals(ExistingWorkPolicy.KEEP, sink.oneTime?.second)
    }

    @Test
    fun schedulePeriodicSubmitsThreeHourConnectedWorkWithKeepPolicy() {
        val sink = RecordingSink()
        WidgetWorkScheduler(sink).schedulePeriodic()

        val (name, policy, request) = sink.periodic!!
        assertEquals(PERIODIC_WORK_NAME, name)
        assertEquals(ExistingPeriodicWorkPolicy.KEEP, policy)
        val spec = request.workSpec
        assertEquals(WidgetUpdateWorker::class.java.name, spec.workerClassName)
        assertTrue(spec.isPeriodic)
        assertEquals(TimeUnit.HOURS.toMillis(REFRESH_INTERVAL_HOURS), spec.intervalDuration)
        assertEquals(NetworkType.CONNECTED, spec.constraints.requiredNetworkType)
        assertEquals(BackoffPolicy.EXPONENTIAL, spec.backoffPolicy)
        assertEquals(TimeUnit.MINUTES.toMillis(BACKOFF_MINUTES), spec.backoffDelayDuration)
    }

    @Test
    fun cancelPeriodicCancelsThePeriodicUniqueWork() {
        val sink = RecordingSink()
        WidgetWorkScheduler(sink).cancelPeriodic()

        assertEquals(PERIODIC_WORK_NAME, sink.cancelled)
    }
}
