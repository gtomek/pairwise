package uk.org.tomek.talary.di

import org.koin.core.context.stopKoin
import uk.org.tomek.talary.domain.repository.ExchangeRatesRepository
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull

class InitKoinTest {

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun resolvesRepositoryFromModules() {
        initKoin()

        assertNotNull(getKoin().getOrNull<ExchangeRatesRepository>())
    }

    @Test
    fun initKoinIsIdempotent() {
        initKoin()
        initKoin()

        // Both calls must leave a working container instead of throwing.
        assertNotNull(getKoin().getOrNull<ExchangeRatesRepository>())
    }
}
