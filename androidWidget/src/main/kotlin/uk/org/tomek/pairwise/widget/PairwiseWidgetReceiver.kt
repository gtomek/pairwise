package uk.org.tomek.pairwise.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class PairwiseWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = PairwiseWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        // WorkManager survives reboots and process death, so one periodic registration is
        // enough for every widget instance.
        WidgetUpdateWorker.schedulePeriodic(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        // Do not enqueue one-time work here: onUpdate runs for every host refresh and a
        // completed one-time worker can retrigger the receiver in some launchers.
        WidgetUpdateWorker.schedulePeriodic(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        appWidgetIds.forEach { appWidgetId ->
            WidgetPreferences.clear(context, appWidgetId)
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetUpdateWorker.cancelPeriodic(context)
    }
}
