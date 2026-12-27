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
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.DEFAULT_BASE_CURRENCY
import uk.org.tomek.pairwise.domain.model.DEFAULT_QUOTE_CURRENCY
import uk.org.tomek.pairwise.persistence.InMemoryKeyValueStore
import uk.org.tomek.pairwise.persistence.StoredPairPreferences
import uk.org.tomek.pairwise.testing.FakeExchangeRatesRepository
import uk.org.tomek.pairwise.testing.FakePairPreferences
import uk.org.tomek.pairwise.testing.testBoard
import uk.org.tomek.pairwise.ui.rates.model.ExchangeRatesUiState
import uk.org.tomek.pairwise.ui.selection.SelectedPair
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

        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.isRefreshing)
        assertFalse(state.refreshFailed)
        assertFalse(state.refreshSucceeded)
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
    fun slowCurrencyMetadataDoesNotBlockTheRatesBoard() = runTest(dispatcher) {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeExchangeRatesRepository().apply { currenciesGate = gate }

        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        runCurrent()

        // Rates can render before the catalogue arrives, using ISO codes as labels.
        val board = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals(listOf("USD", "CHF", "PLN"), board.rates.map { it.code })
        assertEquals("USD", board.rates.first().name)

        gate.complete(Unit)
        advanceUntilIdle()

        val named = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals("United States Dollar", named.rates.first { it.code == "USD" }.name)
        assertEquals("Swiss Franc", named.rates.first { it.code == "CHF" }.name)
    }

    @Test
    fun boardRowForTheBaseCurrencyIsNotListed() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()

        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.rates.any { it.code == state.baseCurrency })
    }

    @Test
    fun summaryRateFollowsTheSelectedQuote() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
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
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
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
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()

        repository.boardResult = Result.success(
            testBoard(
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
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()

        viewModel.selectBaseCurrency(DEFAULT_BASE_CURRENCY)
        advanceUntilIdle()

        assertEquals(listOf(DEFAULT_BASE_CURRENCY), repository.requestedBases)
    }

    @Test
    fun swappingThePairReloadsWithTheSwappedBase() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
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
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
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
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()

        val gate = CompletableDeferred<Unit>()
        repository.boardGate = gate
        viewModel.retry()
        runCurrent()

        val refreshing = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertTrue(refreshing.isRefreshing)
        assertFalse(refreshing.refreshFailed)
        assertFalse(refreshing.refreshSucceeded)
        assertEquals(listOf("USD", "CHF", "PLN"), refreshing.rates.map { it.code })

        gate.complete(Unit)
        advanceUntilIdle()

        val loaded = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(loaded.isRefreshing)
        assertFalse(loaded.refreshFailed)
        assertTrue(loaded.refreshSucceeded)
    }

    @Test
    fun startingRefreshClearsThePreviousSuccessMarker() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()

        viewModel.refresh()
        advanceUntilIdle()
        assertTrue(assertIs<ExchangeRatesUiState.Data>(viewModel.state.value).refreshSucceeded)

        val gate = CompletableDeferred<Unit>()
        repository.boardGate = gate
        viewModel.refresh()
        runCurrent()

        val refreshing = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertTrue(refreshing.isRefreshing)
        assertFalse(refreshing.refreshSucceeded)

        gate.complete(Unit)
        advanceUntilIdle()
        assertTrue(assertIs<ExchangeRatesUiState.Data>(viewModel.state.value).refreshSucceeded)
    }

    @Test
    fun showsErrorWhenRatesFail() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            boardResult = Result.failure(IllegalStateException("boom")),
        )

        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Error>(viewModel.state.value)
        assertFalse(state.isBusy)
        assertEquals(DEFAULT_BASE_CURRENCY, state.baseCurrency)
        assertEquals(listOf("USD", "EUR", "CHF", "PLN"), state.availableCurrencies.map { it.code })
    }

    @Test
    fun failedBaseSwitchShowsErrorInsteadOfStaleRates() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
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
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()

        repository.boardResult = Result.failure(IllegalStateException("boom"))
        viewModel.retry()
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertTrue(state.refreshFailed)
        assertFalse(state.isRefreshing)
        assertFalse(state.refreshSucceeded)
        assertEquals(DEFAULT_BASE_CURRENCY, state.baseCurrency)
        assertEquals(listOf("USD", "CHF", "PLN"), state.rates.map { it.code })
        assertEquals(LocalDate(2026, 11, 6), state.date)
    }

    @Test
    fun successfulRetryClearsRefreshFailure() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()

        repository.boardResult = Result.failure(IllegalStateException("boom"))
        viewModel.retry()
        advanceUntilIdle()
        assertTrue(assertIs<ExchangeRatesUiState.Data>(viewModel.state.value).refreshFailed)

        repository.boardResult = Result.success(testBoard())
        viewModel.retry()
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.refreshFailed)
        assertTrue(state.refreshSucceeded)
        assertEquals(listOf("USD", "CHF", "PLN"), state.rates.map { it.code })
    }

    @Test
    fun stillShowsRatesWhenCurrenciesFail() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            currenciesResult = Result.failure(IllegalStateException("no currencies")),
        )

        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertFalse(state.refreshFailed)
        assertEquals(listOf("USD", "CHF", "PLN"), state.rates.map { it.code })
        // Without currency names we fall back to the ISO code instead of an empty label.
        assertEquals("USD", state.rates.first().name)
    }

    @Test
    fun emptyCurrencyListFallsBackToPairCurrenciesWithoutRetrying() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            currenciesResult = Result.success(emptyList()),
        )

        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals(
            listOf(DEFAULT_BASE_CURRENCY, DEFAULT_QUOTE_CURRENCY),
            state.availableCurrencies.map { it.code },
        )

        viewModel.retry()
        advanceUntilIdle()

        // An empty answer is treated as final instead of being retried on every load.
        assertEquals(1, repository.currenciesRequests)
    }

    @Test
    fun restoredPairSeedsCurrenciesWhenCurrenciesFail() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            currenciesResult = Result.failure(IllegalStateException("no currencies")),
            boardResult = Result.failure(IllegalStateException("offline")),
        )
        val viewModel = ExchangeRatesViewModel(
            repository = repository,
            selectedPair = SelectedPair(FakePairPreferences(stored = CurrencyPair("GBP", "JPY"))),
        )

        val initial = assertIs<ExchangeRatesUiState.Loading>(viewModel.state.value)
        assertEquals("GBP", initial.baseCurrency)
        assertEquals("JPY", initial.quoteCurrency)
        assertEquals(listOf("GBP", "JPY"), initial.availableCurrencies.map { it.code })

        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Error>(viewModel.state.value)
        assertEquals("GBP", state.baseCurrency)
        assertEquals("JPY", state.quoteCurrency)
        assertEquals(listOf("GBP", "JPY"), state.availableCurrencies.map { it.code })
        assertEquals(2, state.availableCurrencies.map { it.code }.distinct().size)
    }

    @Test
    fun retryReloadsAfterFailure() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository(
            boardResult = Result.failure(IllegalStateException("boom")),
        )
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
        advanceUntilIdle()
        assertIs<ExchangeRatesUiState.Error>(viewModel.state.value)

        repository.boardResult = Result.success(testBoard())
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
                testBoard(deltas = mapOf("USD" to 1.25, "CHF" to 0.75, "PLN" to -0.5)),
            ),
        )

        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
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
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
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
        val viewModel = ExchangeRatesViewModel(repository, SelectedPair(FakePairPreferences()))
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
                testBoard(base = "GBP", rows = listOf("JPY" to 188.4, "USD" to 1.27)),
            ),
        )

        val viewModel = ExchangeRatesViewModel(
            repository = repository,
            selectedPair = SelectedPair(FakePairPreferences(stored = CurrencyPair("GBP", "JPY"))),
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
            selectedPair = SelectedPair(FakePairPreferences(stored = CurrencyPair("GBP", "JPY"))),
        )

        // Deliberately not advancing: this is the state the first composition reads.
        val state = assertIs<ExchangeRatesUiState.Loading>(viewModel.state.value)
        assertEquals("GBP", state.baseCurrency)
        assertEquals("JPY", state.quoteCurrency)
        assertEquals(listOf("GBP", "JPY"), state.availableCurrencies.map { it.code })
    }

    @Test
    fun aFreshInstallStartsOnTheDefaultPair() = runTest(dispatcher) {
        val viewModel = ExchangeRatesViewModel(
            repository = FakeExchangeRatesRepository(),
            selectedPair = SelectedPair(FakePairPreferences()),
        )
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals(DEFAULT_BASE_CURRENCY, state.baseCurrency)
        assertEquals(DEFAULT_QUOTE_CURRENCY, state.quoteCurrency)
    }

    @Test
    fun selectingQuotePersistsThePair() = runTest(dispatcher) {
        val preferences = FakePairPreferences()
        val viewModel = ExchangeRatesViewModel(FakeExchangeRatesRepository(), SelectedPair(preferences))
        advanceUntilIdle()

        viewModel.selectQuote("PLN")
        advanceUntilIdle()

        assertEquals(CurrencyPair(DEFAULT_BASE_CURRENCY, "PLN"), preferences.saved)
    }

    @Test
    fun selectingBasePersistsThePair() = runTest(dispatcher) {
        val preferences = FakePairPreferences()
        val viewModel = ExchangeRatesViewModel(FakeExchangeRatesRepository(), SelectedPair(preferences))
        advanceUntilIdle()

        viewModel.selectBaseCurrency("PLN")
        advanceUntilIdle()

        assertEquals(CurrencyPair("PLN", DEFAULT_QUOTE_CURRENCY), preferences.saved)
    }

    @Test
    fun swappingPersistsThePair() = runTest(dispatcher) {
        val preferences = FakePairPreferences()
        val viewModel = ExchangeRatesViewModel(FakeExchangeRatesRepository(), SelectedPair(preferences))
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
            selectedPair = SelectedPair(StoredPairPreferences(store)),
        )
        advanceUntilIdle()

        first.selectPair(base = "GBP", quote = "JPY")

        // The save is synchronous, so a fresh instance (the next launch) sees it immediately.
        val repository = FakeExchangeRatesRepository(
            boardResult = Result.success(
                testBoard(base = "GBP", rows = listOf("JPY" to 188.4, "USD" to 1.27)),
            ),
        )
        val second = ExchangeRatesViewModel(
            repository = repository,
            selectedPair = SelectedPair(StoredPairPreferences(store)),
        )
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(second.state.value)
        assertEquals("GBP", state.baseCurrency)
        assertEquals("JPY", state.quoteCurrency)
        assertEquals(listOf("GBP"), repository.requestedBases)
    }

    @Test
    fun externalPairSelectionUpdatesTheBoard() = runTest(dispatcher) {
        val repository = FakeExchangeRatesRepository()
        val selectedPair = SelectedPair(FakePairPreferences())
        val viewModel = ExchangeRatesViewModel(repository, selectedPair)
        advanceUntilIdle()

        selectedPair.select(CurrencyPair("PLN", "USD"))
        advanceUntilIdle()

        val state = assertIs<ExchangeRatesUiState.Data>(viewModel.state.value)
        assertEquals("PLN", state.baseCurrency)
        assertEquals("USD", state.quoteCurrency)
        assertEquals(listOf(DEFAULT_BASE_CURRENCY, "PLN"), repository.requestedBases)
    }

    @Test
    fun pickingTheCurrentPairDoesNotPersist() = runTest(dispatcher) {
        val preferences = FakePairPreferences()
        val viewModel = ExchangeRatesViewModel(FakeExchangeRatesRepository(), SelectedPair(preferences))
        advanceUntilIdle()

        viewModel.selectBaseCurrency(DEFAULT_BASE_CURRENCY)
        advanceUntilIdle()

        assertNull(preferences.saved)
    }
}
