package uk.org.tomek.pairwise

import android.app.Application
import dev.zacsweers.metro.createGraphFactory
import uk.org.tomek.pairwise.di.AppGraph
import uk.org.tomek.pairwise.persistence.SharedPreferencesStore

class PairwiseApplication : Application() {

    lateinit var appGraph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        // Built here rather than in the activity so the preferences file is opened before the
        // first frame, which lets the restored pair seed the first render instead of arriving
        // one frame late.
        appGraph = createGraphFactory<AppGraph.Factory>().create(SharedPreferencesStore(this))
    }
}
