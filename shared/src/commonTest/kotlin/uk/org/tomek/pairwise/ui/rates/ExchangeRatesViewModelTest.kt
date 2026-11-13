package uk.org.tomek.pairwise.ui.rates

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.BoardRate
import uk.org.tomek.pairwise.domain.model.Currency
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.DEFAULT_BASE_CURRENCY
import uk.org.tomek.pairwise.domain.model.DEFAULT_QUOTE_CURRENCY
import uk.org.tomek.pairwise.domain.model.ExchangeRates
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.model.TimeseriesRates
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.repository.ExchangeRatesRepository
import uk.org.tomek.pairwise.persistence.InMemoryKeyValueStore
import uk.org.tomek.pairwise.persistence.PairPreferences
import uk.org.tomek.pairwise.persistence.StoredPairPreferences
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRatesUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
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

        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.isRefreshing)
        assertFalse(state.refreshFailed)
        assertEquals(DEFAULT_BASE_CURRENCY, state.baseCurrency)
        assertEquals(DEFAULT_QUOTE_CURRENCY, state.quoteCurrency)
        assertEquals(LocalDate(2026, 11, 6), state.date)
        assertEquals(listOf("USD", "CHF", "PLN"), state.rates.map { it.code })
        assertEquals("United States Dollar", state.rates.first().name)
        assertEquals(
            listOf("USD", "EUR", "CHF", "PLN"),
            state.availableCurrencies.map { it.code },
        )
        assertEquals("Euro", state.baseCurrencyName)
    }

    @Test
    fun boardRowForTheBaseCurrencyIsNotListed() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()

        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.rates.any { it.code == state.baseCurrency })
    }

    @Test
    fun summaryRateFollowsTheSelectedQuote() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        assertEquals(0.9412, assertIs<ExchangeRatesUiState.Data>(viewModel.state.value).summaryRate)

        // The board is quoted in the base, so changing the quote needs no request.
        viewModel.selectQuote("PLN")
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals("PLN", state.quoteCurrency)
        assertEquals(4.3121, state.summaryRate)
        assertEquals(listOf(DEFAULT_BASE_CURRENCY), repository.requestedBases)
    }

    @Test
    fun selectingQuoteCurrencyDoesNotReload() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        viewModel.selectQuote("PLN")
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals("PLN", state.quoteCurrency)
        assertEquals(DEFAULT_BASE_CURRENCY, state.baseCurrency)
        assertEquals(listOf(DEFAULT_BASE_CURRENCY), repository.requestedBases)
    }

    @Test
    fun selectingBaseCurrencyReloadsRates() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        repository.boardResult = Result.success(
            board(
                base = "PLN",
                date = LocalDate(2026, 11, 7),
                rows = listOf("EUR" to 0.2321, "USD" to 0.2718),
            ),
        )

        viewModel.selectBaseCurrency("PLN")
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals("PLN", state.baseCurrency)
        assertEquals(LocalDate(2026, 11, 7), state.date)
        assertEquals(listOf("EUR", "USD"), state.rates.map { it.code })
        assertEquals(listOf(DEFAULT_BASE_CURRENCY, "PLN"), repository.requestedBases)
    }

    @Test
    fun selectingCurrentBaseCurrencyDoesNotReload() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        viewModel.selectBaseCurrency(DEFAULT_BASE_CURRENCY)
        advanceUntilIdle()

        assertEquals(listOf(DEFAULT_BASE_CURRENCY), repository.requestedBases)
    }

    @Test
    fun swappingThePairReloadsWithTheSwappedBase() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        viewModel.swapPair()
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals(DEFAULT_QUOTE_CURRENCY, state.baseCurrency)
        assertEquals(DEFAULT_BASE_CURRENCY, state.quoteCurrency)
        assertEquals(listOf(DEFAULT_BASE_CURRENCY, DEFAULT_QUOTE_CURRENCY), repository.requestedBases)
    }

    @Test
    fun switchingBaseEntersLoadingBeforeTheRequestRuns() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        viewModel.selectBaseCurrency("PLN")

        // The switch replaces the state synchronously, so rates for EUR cannot survive it.
        val state = assertIs<ExchangeRatesUiState.Loading>(viewModel.state.value)
        assertEquals("PLN", state.baseCurrency)
        assertEquals(listOf("USD", "EUR", "CHF", "PLN"), state.availableCurrencies.map { it.code })
        assertTrue(state.isBusy)
    }

    @Test
    fun retryFromDataMarksRefreshing() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        val gate = CompletableDeferred<Unit>()
        repository.boardGate = gate
        viewModel.retry()
        runCurrent()

        val refreshing = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertTrue(refreshing.isRefreshing)
        assertFalse(refreshing.refreshFailed)
        assertEquals(listOf("USD", "CHF", "PLN"), refreshing.rates.map { it.code })

        gate.complete(Unit)
        advanceUntilIdle()

        val loaded = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(loaded.isRefreshing)
    }

    @Test
    fun showsErrorWhenRatesFail() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            boardResult = Result.failure(IllegalStateException("boom")),
        )

        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Error>(viewModel.state.value)
        assertFalse(state.isBusy)
        assertEquals(DEFAULT_BASE_CURRENCY, state.baseCurrency)
        assertEquals(listOf("USD", "EUR", "CHF", "PLN"), state.availableCurrencies.map { it.code })
    }

    @Test
    fun failedBaseSwitchShowsErrorInsteadOfStaleRates() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        repository.boardResult = Result.failure(IllegalStateException("boom"))
        viewModel.selectBaseCurrency("PLN")
        advanceUntilIdle()

        // Rates computed against EUR must never be shown under a PLN header. Modelling the
        // failure as its own state makes that impossible rather than merely tested.
        val state = assertIs<ExchangeRatesUiState.Error>(viewModel.state.value)
        assertEquals("PLN", state.baseCurrency)
        assertEquals(listOf("USD", "EUR", "CHF", "PLN"), state.availableCurrencies.map { it.code })
    }

    @Test
    fun failedRefreshKeepsRatesForTheCurrentBase() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        repository.boardResult = Result.failure(IllegalStateException("boom"))
        viewModel.retry()
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertTrue(state.refreshFailed)
        assertFalse(state.isRefreshing)
        assertEquals(DEFAULT_BASE_CURRENCY, state.baseCurrency)
        assertEquals(listOf("USD", "CHF", "PLN"), state.rates.map { it.code })
        assertEquals(LocalDate(2026, 11, 6), state.date)
    }

    @Test
    fun successfulRetryClearsRefreshFailure() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        repository.boardResult = Result.failure(IllegalStateException("boom"))
        viewModel.retry()
        advanceUntilIdle()
        assertTrue(assertIs<ExchangeRatesUiState.Data>(viewModel.state.value).refreshFailed)

        repository.boardResult = Result.success(board())
        viewModel.retry()
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.refreshFailed)
        assertEquals(listOf("USD", "CHF", "PLN"), state.rates.map { it.code })
    }

    @Test
    fun stillShowsRatesWhenCurrenciesFail() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            currenciesResult = Result.failure(IllegalStateException("no currencies")),
        )

        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.refreshFailed)
        assertEquals(listOf("USD", "CHF", "PLN"), state.rates.map { it.code })
        // Without currency names we fall back to the ISO code instead of an empty label.
        assertEquals("USD", state.rates.first().name)
    }

    @Test
    fun emptyCurrencyListFallsBackToSelectedCodeWithoutRetrying() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            currenciesResult = Result.success(emptyList()),
        )

        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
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
            boardResult = Result.failure(IllegalStateException("boom")),
        )
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()
        assertIs<ExchangeRatesUiState.Error>(viewModel.state.value)

        repository.boardResult = Result.success(board())
        viewModel.retry()
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.refreshFailed)
        assertEquals(listOf("USD", "CHF", "PLN"), state.rates.map { it.code })
    }

    @Test
    fun boardRowsCarryTheirDailyChange() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            boardResult = Result.success(
                board(deltas = mapOf("USD" to 1.25, "CHF" to 0.75, "PLN" to -0.5)),
            ),
        )

        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals(1.25, state.rates.first { it.code == "USD" }.deltaPct)
        assertEquals(0.75, state.rates.first { it.code == "CHF" }.deltaPct)
        assertEquals(-0.5, state.rates.first { it.code == "PLN" }.deltaPct)
        // The summary follows the quote, which is CHF by default.
        assertEquals(0.75, state.summaryDeltaPct)
    }

    @Test
    fun baseAndQuoteTheSameCurrencyHasAUnitRate() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        viewModel.selectQuote(DEFAULT_BASE_CURRENCY)
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals(1.0, state.summaryRate)
        assertEquals(0.0, state.summaryDeltaPct)
        assertNull(state.rates.firstOrNull { it.code == DEFAULT_BASE_CURRENCY })
    }

    @Test
    fun aLateResponseForAnOldBaseDoesNotOverwriteTheCurrentRates() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, FakePairPreferences())
        advanceUntilIdle()

        // Hold the first response open, then move to another base while it is in flight.
        val gate = CompletableDeferred<Unit>()
        repository.boardGate = gate
        viewModel.refresh()
        runCurrent()

        repository.boardGate = null
        viewModel.selectBaseCurrency("PLN")
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals("PLN", state.baseCurrency)

        // The held response lands late; it must not replace the rates on screen.
        gate.complete(Unit)
        advanceUntilIdle()

        val afterLateResponse = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals("PLN", afterLateResponse.baseCurrency)
    }

    @Test
    fun restoresTheSavedPairAndUsesItForTheFirstRequest() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            boardResult = Result.success(
                board(base = "GBP", rows = listOf("JPY" to 188.4, "USD" to 1.27)),
            ),
        )

        val viewModel = ExchangeRatesViewModel(
            repository = repository,
            preferences = FakePairPreferences(stored = CurrencyPair("GBP", "JPY")),
        )
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals("GBP", state.baseCurrency)
        assertEquals("JPY", state.quoteCurrency)
        // The very first request already quoted the restored base, so the UI never shows the
        // default pair and then swaps underneath the user.
        assertEquals(listOf("GBP"), repository.requestedBases)
    }

    @Test
    fun theFirstFrameStartsWithTheSavedPair() = runTest(dispatcher) {
        val viewModel = ExchangeRatesViewModel(
            repository = FakeExchangeRatesRepository(),
            preferences = FakePairPreferences(stored = CurrencyPair("GBP", "JPY")),
        )

        // Deliberately not advancing: this is the state the first composition reads.
        val state = assertIs<ExchangeRatesUiState.Loading>(viewModel.state.value)
        assertEquals("GBP", state.baseCurrency)
        assertEquals("JPY", state.quoteCurrency)
    }

    @Test
    fun aFreshInstallStartsOnTheDefaultPair() = runTest(dispatcher) {
        val viewModel = ExchangeRatesViewModel(
            repository = FakeExchangeRatesRepository(),
            preferences = FakePairPreferences(),
        )
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals(DEFAULT_BASE_CURRENCY, state.baseCurrency)
        assertEquals(DEFAULT_QUOTE_CURRENCY, state.quoteCurrency)
    }

    @Test
    fun selectingQuotePersistsThePair() = runTest(dispatcher) {
        val preferences = FakePairPreferences()
        val viewModel = ExchangeRatesViewModel(FakeExchangeRatesRepository(), preferences)
        advanceUntilIdle()

        viewModel.selectQuote("PLN")
        advanceUntilIdle()

        assertEquals(CurrencyPair(DEFAULT_BASE_CURRENCY, "PLN"), preferences.saved)
    }

    @Test
    fun selectingBasePersistsThePair() = runTest(dispatcher) {
        val preferences = FakePairPreferences()
        val viewModel = ExchangeRatesViewModel(FakeExchangeRatesRepository(), preferences)
        advanceUntilIdle()

        viewModel.selectBaseCurrency("PLN")
        advanceUntilIdle()

        assertEquals(CurrencyPair("PLN", DEFAULT_QUOTE_CURRENCY), preferences.saved)
    }

    @Test
    fun swappingPersistsThePair() = runTest(dispatcher) {
        val preferences = FakePairPreferences()
        val viewModel = ExchangeRatesViewModel(FakeExchangeRatesRepository(), preferences)
        advanceUntilIdle()

        viewModel.swapPair()
        advanceUntilIdle()

        assertEquals(CurrencyPair(DEFAULT_QUOTE_CURRENCY, DEFAULT_BASE_CURRENCY), preferences.saved)
    }

    @Test
    fun aNewViewModelRestoresThePairAPreviousOneSaved() = runTest(dispatcher) {
        val store = InMemoryKeyValueStore()
        val first = ExchangeRatesViewModel(
            repository = FakeExchangeRatesRepository(),
            preferences = StoredPairPreferences(store),
        )
        advanceUntilIdle()

        first.selectPair(base = "GBP", quote = "JPY")

        // The save is synchronous, so a fresh instance (the next launch) sees it immediately.
        val repository = FakeExchangeRatesRepository(
            boardResult = Result.success(
                board(base = "GBP", rows = listOf("JPY" to 188.4, "USD" to 1.27)),
            ),
        )
        val second = ExchangeRatesViewModel(
            repository = repository,
            preferences = StoredPairPreferences(store),
        )
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(second.state.value)
        assertEquals("GBP", state.baseCurrency)
        assertEquals("JPY", state.quoteCurrency)
        assertEquals(listOf("GBP"), repository.requestedBases)
    }

    @Test
    fun pickingTheCurrentPairDoesNotPersist() = runTest(dispatcher) {
        val preferences = FakePairPreferences()
        val viewModel = ExchangeRatesViewModel(FakeExchangeRatesRepository(), preferences)
        advanceUntilIdle()

        viewModel.selectBaseCurrency(DEFAULT_BASE_CURRENCY)
        advanceUntilIdle()

        assertNull(preferences.saved)
    }
}

/**
 * An in-memory [PairPreferences] that records writes, so tests can assert what the ViewModel
 * persisted without touching a platform store.
 */
private class FakePairPreferences(
    private val stored: CurrencyPair? = null,
) : PairPreferences {

    /** The last pair written, or `null` when nothing was persisted. */
    var saved: CurrencyPair? = null
        private set

    override fun load(): CurrencyPair? = stored

    override fun save(pair: CurrencyPair) {
        saved = pair
    }
}

/** A board for [base] with one row per quote, including the base itself. */
private fun board(
    base: String = DEFAULT_BASE_CURRENCY,
    date: LocalDate = LocalDate(2026, 11, 6),
    rows: List<Pair<String, Double>> = listOf(
        "USD" to 1.0874,
        DEFAULT_QUOTE_CURRENCY to 0.9412,
        "PLN" to 4.3121,
    ),
    deltas: Map<String, Double> = emptyMap(),
): List<BoardRate> = buildList {
    add(BoardRate(code = base, rate = 1.0, date = date, deltaPct = null))
    rows.forEach { (code, rate) ->
        add(BoardRate(code = code, rate = rate, date = date, deltaPct = deltas[code]))
    }
}

private class FakeExchangeRatesRepository(
    var currenciesResult: Result<List<Currency>> = Result.success(
        listOf(
            Currency(code = "EUR", name = "Euro"),
            Currency(code = DEFAULT_QUOTE_CURRENCY, name = "Swiss Franc"),
            Currency(code = "PLN", name = "Polish Złoty"),
            Currency(code = "USD", name = "United States Dollar"),
        ),
    ),
    var boardResult: Result<List<BoardRate>> = Result.success(board()),
) : ExchangeRatesRepository {

    val requestedBases = mutableListOf<String>()
    var currenciesRequests = 0

    /** When set, `getBoard` suspends until completed, exposing the in-flight state. */
    var boardGate: CompletableDeferred<Unit>? = null

    override suspend fun getCurrencies(): Result<List<Currency>> {
        currenciesRequests += 1
        return currenciesResult
    }

    override suspend fun getRate(base: String, quote: String): Result<PairRate> =
        error("getRate is not used by this test")

    override suspend fun getSnapshot(
        base: String,
        quote: String,
        endDate: LocalDate,
    ): Result<PairSnapshot> = error("getSnapshot is not used by this test")

    override suspend fun getSeries(
        base: String,
        quote: String,
        period: ChartPeriod,
        endDate: LocalDate,
    ): Result<List<RatePoint>> = error("getSeries is not used by this test")

    override suspend fun getBoard(base: String): Result<List<BoardRate>> {
        requestedBases += base
        boardGate?.await()
        return boardResult
    }

    override suspend fun getLatestRates(
        baseCurrency: String?,
        symbols: List<String>?,
    ): Result<ExchangeRates> = error("getLatestRates is not used by this test")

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
