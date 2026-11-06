package uk.org.tomek.talary

import android.app.Application
import uk.org.tomek.talary.di.initKoin

class TalaryApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
