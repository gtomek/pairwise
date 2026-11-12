package uk.org.tomek.pairwise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import co.touchlab.kermit.Logger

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
}
