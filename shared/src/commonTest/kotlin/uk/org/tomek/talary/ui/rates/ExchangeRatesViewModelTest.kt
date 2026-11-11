package uk.org.tomek.talary.ui.rates

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uk.org.tomek.talary.domain.model.Currency
import uk.org.tomek.talary.domain.model.ExchangeRates
import uk.org.tomek.talary.domain.model.TimeseriesRates
import uk.org.tomek.talary.domain.repository.ExchangeRatesRepository
import uk.org.tomek.talary.ui.rates.model.DEFAULT_BASE_CURRENCY
import uk.org.tomek.talary.ui.rates.model.ExchangeRatesUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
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

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.isRefreshing)
        assertFalse(state.refreshFailed)
        assertEquals(DEFAULT_BASE_CURRENCY, state.baseCurrency)
        assertEquals("2026-11-06", state.date)
        assertEquals(listOf("EUR", "USD"), state.rates.map { it.code })
        assertEquals("Euro", state.rates.first().name)
        assertEquals(listOf("EUR", "PLN", "USD"), state.availableCurrencies.map { it.code })
        assertEquals("Euro", state.baseCurrencyName)
    }

    @Test
    fun selectingBaseCurrencyReloadsRates() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        repository.latestResult = Result.success(
            latestRates(base = "PLN", date = "2026-11-07", rates = mapOf("EUR" to 4.31, "USD" to 1.17)),
        )

        viewModel.selectBaseCurrency("PLN")
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals("PLN", state.baseCurrency)
        assertEquals("2026-11-07", state.date)
        assertEquals(listOf("EUR", "USD"), state.rates.map { it.code })
        assertEquals(listOf<String?>(DEFAULT_BASE_CURRENCY, "PLN"), repository.requestedBases)
    }

    @Test
    fun selectingCurrentBaseCurrencyDoesNotReload() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        viewModel.selectBaseCurrency(DEFAULT_BASE_CURRENCY)
        advanceUntilIdle()

        assertEquals(listOf<String?>(DEFAULT_BASE_CURRENCY), repository.requestedBases)
    }

    @Test
    fun switchingBaseEntersLoadingBeforeTheRequestRuns() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        viewModel.selectBaseCurrency("PLN")

        // The switch replaces the state synchronously, so rates for EUR cannot survive it.
        val state = assertIs<ExchangeRatesUiState.Loading>(viewModel.state.value)
        assertEquals("PLN", state.baseCurrency)
        assertEquals(listOf("EUR", "PLN", "USD"), state.availableCurrencies.map { it.code })
        assertTrue(state.isBusy)
    }

    @Test
    fun retryFromDataMarksRefreshing() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        val gate = CompletableDeferred<Unit>()
        repository.latestGate = gate
        viewModel.retry()
        runCurrent()

        val refreshing = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertTrue(refreshing.isRefreshing)
        assertFalse(refreshing.refreshFailed)
        assertEquals(listOf("EUR", "USD"), refreshing.rates.map { it.code })

        gate.complete(Unit)
        advanceUntilIdle()

        val loaded = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(loaded.isRefreshing)
    }

    @Test
    fun showsErrorWhenRatesFail() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            latestResult = Result.failure(IllegalStateException("boom")),
        )

        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Error>(viewModel.state.value)
        assertFalse(state.isBusy)
        assertEquals(DEFAULT_BASE_CURRENCY, state.baseCurrency)
        assertEquals(listOf("EUR", "PLN", "USD"), state.availableCurrencies.map { it.code })
    }

    @Test
    fun failedBaseSwitchShowsErrorInsteadOfStaleRates() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        repository.latestResult = Result.failure(IllegalStateException("boom"))
        viewModel.selectBaseCurrency("PLN")
        advanceUntilIdle()

        // Rates computed against EUR must never be shown under a PLN header. Modelling the
        // failure as its own state makes that impossible rather than merely tested.
        val state = assertIs<ExchangeRatesUiState.Error>(viewModel.state.value)
        assertEquals("PLN", state.baseCurrency)
        assertEquals(listOf("EUR", "PLN", "USD"), state.availableCurrencies.map { it.code })
    }

    @Test
    fun failedRefreshKeepsRatesForTheCurrentBase() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        repository.latestResult = Result.failure(IllegalStateException("boom"))
        viewModel.retry()
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertTrue(state.refreshFailed)
        assertFalse(state.isRefreshing)
        assertEquals(DEFAULT_BASE_CURRENCY, state.baseCurrency)
        assertEquals(listOf("EUR", "USD"), state.rates.map { it.code })
        assertEquals("2026-11-06", state.date)
    }

    @Test
    fun successfulRetryClearsRefreshFailure() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        repository.latestResult = Result.failure(IllegalStateException("boom"))
        viewModel.retry()
        advanceUntilIdle()
        assertTrue(assertIs<ExchangeRatesUiState.Data>(viewModel.state.value).refreshFailed)

        repository.latestResult = Result.success(latestRates())
        viewModel.retry()
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.refreshFailed)
        assertEquals(listOf("EUR", "USD"), state.rates.map { it.code })
    }

    @Test
    fun stillShowsRatesWhenCurrenciesFail() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            currenciesResult = Result.failure(IllegalStateException("no currencies")),
        )

        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.refreshFailed)
        assertEquals(listOf("EUR", "USD"), state.rates.map { it.code })
        // Without currency names we fall back to the ISO code instead of an empty label.
        assertEquals("EUR", state.rates.first().name)
    }

    @Test
    fun emptyCurrencyListFallsBackToSelectedCodeWithoutRetrying() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            currenciesResult = Result.success(emptyList()),
        )

        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals(
            listOf(DEFAULT_BASE_CURRENCY),
            state.availableCurrencies.map { it.code },
        )

        viewModel.retry()
        advanceUntilIdle()

        // An empty answer is treated as final instead of being retried on every load.
        assertEquals(1, repository.currenciesRequests)
    }

    @Test
    fun retryReloadsAfterFailure() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            latestResult = Result.failure(IllegalStateException("boom")),
        )
        val viewModel = ExchangeRatesViewModel(repository)
        advanceUntilIdle()
        assertIs<ExchangeRatesUiState.Error>(viewModel.state.value)

        repository.latestResult = Result.success(latestRates())
        viewModel.retry()
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.refreshFailed)
        assertEquals(listOf("EUR", "USD"), state.rates.map { it.code })
    }
}

private fun latestRates(
    base: String = DEFAULT_BASE_CURRENCY,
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
    var currenciesRequests = 0

    /** When set, `getLatestRates` suspends until completed, exposing the in-flight state. */
    var latestGate: CompletableDeferred<Unit>? = null

    override suspend fun getCurrencies(): Result<List<Currency>> {
        currenciesRequests += 1
        return currenciesResult
    }

    override suspend fun getLatestRates(
        baseCurrency: String?,
        symbols: List<String>?,
    ): Result<ExchangeRates> {
        requestedBases += baseCurrency
        latestGate?.await()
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
