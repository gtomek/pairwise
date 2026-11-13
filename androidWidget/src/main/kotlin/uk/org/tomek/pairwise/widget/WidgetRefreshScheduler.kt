package uk.org.tomek.pairwise.widget

import android.content.Context
import androidx.work.ExistingWorkPolicy

/**
 * The widget module's public refresh entry point.
 *
 * The app deliberately does not know about WorkManager or the worker class; it only asks the
 * widget module for a refresh when it reaches the foreground or after configuration.
 */
object WidgetRefreshScheduler {

    fun onAppForeground(context: Context) {
        WidgetUpdateWorker.schedulePeriodic(context)
        WidgetUpdateWorker.enqueueNow(context)
    }

    fun onWidgetConfigured(context: Context) {
        WidgetUpdateWorker.schedulePeriodic(context)
        WidgetUpdateWorker.enqueueNow(context, ExistingWorkPolicy.REPLACE)
    }
}
