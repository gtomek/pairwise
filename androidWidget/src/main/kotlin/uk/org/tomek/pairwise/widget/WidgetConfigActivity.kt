package uk.org.tomek.pairwise.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme

/** Roughly the smallest 2×2 cell; anything smaller uses the mini widget layout. */
internal const val LARGE_WIDGET_DP = 120

/**
 * Launcher-hosted configuration for one widget instance.
 *
 * The activity must always return a result containing the original widget id; if the user backs
 * out the launcher uses the cancelled result to remove the half-added widget.
 */
class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        // Cancel first, then overwrite with OK only after the selection is saved.
        setResult(Activity.RESULT_CANCELED, resultIntent())

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val initialSettings = WidgetPreferences.loadSettings(this, appWidgetId)
        val allowWeekChange = isLargeWidget(appWidgetId)

        setContent {
            PairwiseTheme {
                WidgetConfigScreen(
                    initialSettings = initialSettings,
                    currencies = uk.org.tomek.pairwise.domain.model.WidgetCurrencies.all,
                    allowWeekChange = allowWeekChange,
                    onCancel = { finish() },
                    onSave = ::saveSettings,
                )
            }
        }
    }

    /**
     * A widget configured at 1×1 must not offer the seven-day option. Launchers that report
     * the cell size in the configuration options let us hide it; when no size is reported we
     * keep the option available because the widget can still be resized to a larger cell.
     */
    private fun isLargeWidget(appWidgetId: Int): Boolean {
        val options = intent?.getBundleExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS)
            ?: AppWidgetManager.getInstance(this).getAppWidgetOptions(appWidgetId)
            ?: return true
        // AppWidgetManager reports these dimensions in dp, not pixels.
        val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
        return allowsWeekChange(widthDp, heightDp)
    }

    /**
     * Saving is intentionally synchronous. The widget module updates Glance state and the
     * widget itself in a process-scoped coroutine, while WorkManager owns the network refresh.
     */
    private fun saveSettings(settings: WidgetSettings) {
        WidgetPreferences.save(this, appWidgetId, settings)
        WidgetRefreshScheduler.onWidgetConfigured(this, appWidgetId, settings)

        setResult(Activity.RESULT_OK, resultIntent())
        finish()
    }

    private fun resultIntent(): Intent = Intent().putExtra(
        AppWidgetManager.EXTRA_APPWIDGET_ID,
        appWidgetId,
    )
}

/**
 * A widget configured at 1×1 must not offer the seven-day option. Launchers that report the
 * cell size in the configuration options let us hide it; when no size is reported (or only
 * one axis is supplied), keep the option available because the widget can be resized.
 */
internal fun allowsWeekChange(widthDp: Int, heightDp: Int): Boolean {
    if (widthDp <= 0 || heightDp <= 0) return true
    return widthDp >= LARGE_WIDGET_DP || heightDp >= LARGE_WIDGET_DP
}
