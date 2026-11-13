package uk.org.tomek.pairwise.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.ui.theme.PairwiseTheme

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

        val initialPair = WidgetPreferences.load(this, appWidgetId)

        setContent {
            PairwiseTheme {
                WidgetConfigScreen(
                    initialPair = initialPair,
                    currencies = uk.org.tomek.pairwise.domain.model.WidgetCurrencies.all,
                    onCancel = { finish() },
                    onSave = ::savePair,
                )
            }
        }
    }

    /**
     * Saving is intentionally synchronous. The widget module updates Glance state and the
     * widget itself in a process-scoped coroutine, while WorkManager owns the network refresh.
     */
    private fun savePair(pair: CurrencyPair) {
        WidgetPreferences.save(this, appWidgetId, pair)
        WidgetRefreshScheduler.onWidgetConfigured(this, appWidgetId, pair)

        setResult(Activity.RESULT_OK, resultIntent())
        finish()
    }

    private fun resultIntent(): Intent = Intent().putExtra(
        AppWidgetManager.EXTRA_APPWIDGET_ID,
        appWidgetId,
    )
}
