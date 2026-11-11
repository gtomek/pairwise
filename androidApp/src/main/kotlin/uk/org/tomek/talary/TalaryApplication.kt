package uk.org.tomek.talary

import android.app.Application
import dev.zacsweers.metro.createGraph
import uk.org.tomek.talary.di.AppGraph

class TalaryApplication : Application() {

    lateinit var appGraph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        appGraph = createGraph()
    }
}
