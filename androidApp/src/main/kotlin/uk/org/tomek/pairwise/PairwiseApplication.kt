package uk.org.tomek.pairwise

import android.app.Application
import dev.zacsweers.metro.createGraph
import uk.org.tomek.pairwise.di.AppGraph

class PairwiseApplication : Application() {

    lateinit var appGraph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        appGraph = createGraph()
    }
}
