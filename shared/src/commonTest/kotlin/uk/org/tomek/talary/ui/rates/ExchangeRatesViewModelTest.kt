package uk.org.tomek.talary.ui.rates

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uk.org.tomek.talary.domain.model.Currency
import uk.org.tomek.talary.domain.model.ExchangeRates
import uk.org.tomek.talary.domain.model.TimeseriesRates
import uk.org.tomek.talary.domain.repository.ExchangeRatesRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ExchangeRatesViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsRatesOnInit() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()

        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("PLN", state.baseCurrency)
        assertEquals("2026-11-06", state.date)
        assertEquals(listOf("EUR", "USD"), state.rates.map { it.code })
        assertEquals("Euro", state.rates.first().name)
        assertEquals(listOf("PLN", "EUR", "USD"), state.availableBases)
    }

    @Test
    fun selectingBaseCurrencyReloadsRates() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        repository.latestResult = Result.success(
            latestRates(base = "EUR", date = "2026-11-07", rates = mapOf("PLN" to 4.31, "USD" to 1.17)),
        )

        viewModel.selectBaseCurrency("EUR")
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals("EUR", state.baseCurrency)
        assertEquals("2026-11-07", state.date)
        assertEquals(listOf("PLN", "USD"), state.rates.map { it.code })
        assertEquals(listOf<String?>("PLN", "EUR"), repository.requestedBases)
    }

    @Test
    fun selectingCurrentBaseCurrencyDoesNotReload() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        viewModel.selectBaseCurrency("PLN")
        advanceUntilIdle()

        assertEquals(listOf<String?>("PLN"), repository.requestedBases)
    }

    @Test
    fun showsErrorWhenRatesFail() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            latestResult = Result.failure(IllegalStateException("boom")),
        )

        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
        assertTrue(state.rates.isEmpty())
    }

    @Test
    fun stillShowsRatesWhenCurrenciesFail() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            currenciesResult = Result.failure(IllegalStateException("no currencies")),
        )

        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertNull(state.errorMessage)
        assertEquals(listOf("EUR", "USD"), state.rates.map { it.code })
        // Without currency names we fall back to the ISO code instead of an empty label.
        assertEquals("EUR", state.rates.first().name)
    }

    @Test
    fun retryReloadsAfterFailure() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            latestResult = Result.failure(IllegalStateException("boom")),
        )
        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()
        assertNotNull(viewModel.state.value.errorMessage)

        repository.latestResult = Result.success(latestRates())
        viewModel.retry()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertNull(state.errorMessage)
        assertEquals(listOf("EUR", "USD"), state.rates.map { it.code })
    }
}

private fun latestRates(
    base: String = "PLN",
    date: String = "2026-11-06",
    rates: Map<String, Double> = mapOf("EUR" to 0.2321, "USD" to 0.2718),
) = ExchangeRates(
    baseCurrency = base,
    date = date,
    rates = rates,
)

private class FakeExchangeRatesRepository(
    var currenciesResult: Result<List<Currency>> = Result.success(
        listOf(
            Currency(code = "EUR", name = "Euro"),
            Currency(code = "PLN", name = "Polish Złoty"),
            Currency(code = "USD", name = "United States Dollar"),
        ),
    ),
    var latestResult: Result<ExchangeRates> = Result.success(latestRates()),
) : ExchangeRatesRepository {

    val requestedBases = mutableListOf<String?>()

    override suspend fun getCurrencies(): Result<List<Currency>> = currenciesResult

    override suspend fun getLatestRates(
        baseCurrency: String?,
        symbols: List<String>?,
    ): Result<ExchangeRates> {
        requestedBases += baseCurrency
        return latestResult
    }

    override suspend fun getHistoricalRates(
        date: String,
        baseCurrency: String?,
        symbols: List<String>?,
    ): Result<ExchangeRates> = error("getHistoricalRates is not used by this test")

    override suspend fun getTimeseriesRates(
        startDate: String,
        endDate: String?,
        baseCurrency: String?,
        symbols: List<String>?,
    ): Result<TimeseriesRates> = error("getTimeseriesRates is not used by this test")
}
