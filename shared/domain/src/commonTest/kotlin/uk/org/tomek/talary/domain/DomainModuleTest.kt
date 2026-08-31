package uk.org.tomek.talary.domain

import kotlin.test.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.test.KoinTest
import uk.org.tomek.talary.domain.di.domainModule

class DomainModuleTest : KoinTest {

    @Test
    fun domainModuleCanStart() {
        startKoin {
            modules(domainModule)
        }
        stopKoin()
    }
}
