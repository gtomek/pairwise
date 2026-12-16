package uk.org.tomek.pairwise.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.work.ExistingWorkPolicy
import co.touchlab.kermit.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * The widget module's public refresh entry point.
 *
 * The app deliberately does not know about WorkManager or the worker class; it only asks the
 * widget module for a refresh when it reaches the foreground or after configuration.
 */
object WidgetRefreshScheduler {

    /**
     * Configuration must not depend on the activity lifecycle: once the pair is saved the
     * update should finish even if the configuration activity is rotating or finishing.
     */
    private val updateScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun onAppForeground(context: Context) {
        WidgetUpdateWorker.schedulePeriodic(context)
        WidgetUpdateWorker.enqueueNow(context)
    }

    internal fun onWidgetConfigured(context: Context, appWidgetId: Int, settings: WidgetSettings) {
        val appContext = context.applicationContext

        // Update the pair and appearance in Glance state and recompose immediately. This does
        // not wait for WorkManager, so the widget changes even when the device is offline.
        updateScope.launch {
            runCatching {
                val glanceId = GlanceAppWidgetManager(appContext).getGlanceIdBy(appWidgetId)
                updateAppWidgetState(appContext, glanceId) { preferences ->
                    preferences[WIDGET_SETTINGS_KEY] = WidgetPreferences.encodeSettings(settings)
                    preferences.remove(WIDGET_LEGACY_PAIR_KEY)
                }
                PairwiseWidget().update(appContext, glanceId)
            }.onFailure { error ->
                Logger.w(error) { "Could not update the configured widget" }
            }
        }

        WidgetUpdateWorker.schedulePeriodic(appContext)
        WidgetUpdateWorker.enqueueNow(appContext, ExistingWorkPolicy.REPLACE)
    }
}
