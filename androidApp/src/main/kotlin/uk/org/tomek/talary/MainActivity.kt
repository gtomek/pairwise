package uk.org.tomek.talary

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

        val appGraph = (application as TalaryApplication).appGraph
        setContent {
            App(appGraph)
        }
    }
}
