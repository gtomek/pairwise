package uk.org.tomek.pairwise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import co.touchlab.kermit.Logger
import uk.org.tomek.pairwise.widget.WidgetRefreshScheduler

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Logger.d { "MainActivity created" }

        val appGraph = (application as PairwiseApplication).appGraph
        setContent {
            App(appGraph)
        }
    }

    override fun onResume() {
        super.onResume()
        // A foreground app is a good moment to refresh placed widgets; the worker no-ops when
        // no widget exists and uses the same cache as the periodic refresh.
        WidgetRefreshScheduler.onAppForeground(this)
    }
}
