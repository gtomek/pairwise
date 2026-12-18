package uk.org.tomek.pairwise.ui.detail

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
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.domain.rates.RatesException
import uk.org.tomek.pairwise.domain.rates.windowEndingAt
import uk.org.tomek.pairwise.testing.FakeDetailRepository
import uk.org.tomek.pairwise.testing.FakePairPreferences
import uk.org.tomek.pairwise.testing.FakeTimeProvider
import uk.org.tomek.pairwise.time.TimeProvider
import uk.org.tomek.pairwise.ui.selection.SelectedPair
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RateDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val latestDate = LocalDate(2026, 11, 5)
    private val pair = CurrencyPair("EUR", "USD")

    private val series = listOf(
        RatePoint(LocalDate(2026, 10, 6), 1.05),
        RatePoint(LocalDate(2026, 10, 20), 1.12),
        RatePoint(LocalDate(2026, 11, 5), 1.08),
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(
        repository: FakeDetailRepository,
        selectedPair: SelectedPair = SelectedPair(FakePairPreferences(stored = pair)),
        timeProvider: TimeProvider = FakeTimeProvider(today = latestDate),
    ) = RateDetailViewModel(repository, selectedPair, timeProvider)

    @Test
    fun openLoadsLatestAndSeries() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        )
        val model = viewModel(repository)

        model.setActive(true)
        advanceUntilIdle()

        val state = model.state.value
        assertEquals(pair, state.pair)
        assertEquals(1.10, state.rate)
        assertIs<DetailLoad.Loaded>(state.latestStatus)
        assertIs<DetailLoad.Loaded>(state.seriesStatus)
        assertEquals(series, state.series)
        assertTrue(state.hasChart)
        assertEquals(1.12, state.stats?.high?.rate)
        assertEquals(1.05, state.stats?.low?.rate)
        assertEquals(listOf(Triple("EUR", "USD", ChartPeriod.W1)), repository.seriesCalls)
    }

    @Test
    fun seriesWindowEndsAtTheLatestObservation() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        )
        val model = viewModel(repository)

        model.setActive(true)
        advanceUntilIdle()

        assertEquals(latestDate, repository.seriesEndDates.single())
    }

    @Test
    fun changingPeriodReloadsTheSeries() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        )
        val model = viewModel(repository)

        model.setActive(true)
        advanceUntilIdle()

        model.selectPeriod(ChartPeriod.Y5)
        advanceUntilIdle()

        val state = model.state.value
        assertEquals(ChartPeriod.Y5, state.period)
        assertEquals(ChartPeriod.Y5, repository.seriesCalls.last().third)
        assertEquals(1, repository.rateCalls.size, "switching the period must not refetch the latest rate")
        assertIs<DetailLoad.Loaded>(state.seriesStatus)
    }

    @Test
    fun changingPeriodWhileLatestLoadsStillCompletesTheLatestRequest() = runTest(dispatcher) {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        ).apply { rateGate = gate }
        val model = viewModel(repository)

        model.setActive(true)
        runCurrent()
        assertIs<DetailLoad.Loading>(model.state.value.latestStatus)

        model.selectPeriod(ChartPeriod.Y5)
        runCurrent()
        assertIs<DetailLoad.Loading>(model.state.value.latestStatus)

        gate.complete(Unit)
        advanceUntilIdle()

        val state = model.state.value
        assertEquals(ChartPeriod.Y5, state.period)
        assertEquals(1.10, state.rate)
        assertIs<DetailLoad.Loaded>(state.latestStatus)
        assertIs<DetailLoad.Loaded>(state.seriesStatus)
        assertEquals(1, repository.rateCalls.size)
    }

    @Test
    fun reopeningTheSamePairKeepsControlsAndDoesNotReload() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        )
        val model = viewModel(repository)

        model.setActive(true)
        advanceUntilIdle()
        model.onAmountChange("250")
        model.selectPeriod(ChartPeriod.Y1)
        model.toggleTable()
        advanceUntilIdle()
        val rateCalls = repository.rateCalls.size
        val seriesCalls = repository.seriesCalls.size

        // A composition recreation closes and reopens the same pair.
        model.setActive(false)
        model.setActive(true)
        advanceUntilIdle()

        val state = model.state.value
        assertEquals("250", state.amount)
        assertEquals(ChartPeriod.Y1, state.period)
        assertTrue(state.tableOpen)
        assertEquals(rateCalls, repository.rateCalls.size)
        assertEquals(seriesCalls, repository.seriesCalls.size)
    }

    @Test
    fun sameCurrencyUsesAFlatSyntheticSeries() = runTest(dispatcher) {
        val repository = FakeDetailRepository()
        val same = CurrencyPair("CHF", "CHF")
        val model = viewModel(repository, SelectedPair(FakePairPreferences(stored = same)))

        model.setActive(true)
        advanceUntilIdle()

        val state = model.state.value
        assertEquals(1.0, state.rate)
        assertEquals(2, state.series.size)
        assertTrue(state.series.all { it.rate == 1.0 })
        assertEquals(0.0, state.stats?.spread)
        assertTrue(repository.rateCalls.isEmpty())
        assertTrue(repository.seriesCalls.isEmpty())
    }

    @Test
    fun switchingPairKeepsControlsButClearsTheData() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        )
        val selectedPair = SelectedPair(FakePairPreferences(stored = pair))
        val model = viewModel(repository, selectedPair)

        model.setActive(true)
        advanceUntilIdle()

        model.onAmountChange("250")
        model.selectPeriod(ChartPeriod.W1)
        model.toggleTable()
        advanceUntilIdle()

        val next = CurrencyPair("EUR", "GBP")
        selectedPair.select(next)
        advanceUntilIdle()

        val state = model.state.value
        assertEquals(next, state.pair)
        assertEquals("250", state.amount)
        assertEquals(ChartPeriod.W1, state.period)
        assertTrue(state.tableOpen)
        assertEquals(ChartPeriod.W1, repository.seriesCalls.last().third)
    }

    @Test
    fun selectingTheSamePairDoesNotReload() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        )
        val selectedPair = SelectedPair(FakePairPreferences(stored = pair))
        val model = viewModel(repository, selectedPair)

        model.setActive(true)
        advanceUntilIdle()
        val callsAfterOpen = repository.rateCalls.size

        selectedPair.select(pair)
        advanceUntilIdle()

        assertEquals(callsAfterOpen, repository.rateCalls.size)
    }

    @Test
    fun latestFailureProducesTypedFailure() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.failure(RatesException(RatesError.NotFound)),
            series = Result.failure(RatesException(RatesError.NotFound)),
        )
        val model = viewModel(repository)

        model.setActive(true)
        advanceUntilIdle()

        val state = model.state.value
        assertNull(state.rate)
        val latest = assertIs<DetailLoad.Failed>(state.latestStatus)
        assertEquals(RatesError.NotFound, latest.error)
        val seriesStatus = assertIs<DetailLoad.Failed>(state.seriesStatus)
        assertEquals(RatesError.NotFound, seriesStatus.error)
        assertTrue(!state.hasChart)
        assertTrue(repository.seriesCalls.isEmpty(), "a failed latest rate skips the chart request")
    }

    @Test
    fun seriesFailureKeepsTheLatestRate() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.failure(RatesException(RatesError.Http(503))),
        )
        val model = viewModel(repository)

        model.setActive(true)
        advanceUntilIdle()

        val state = model.state.value
        assertEquals(1.10, state.rate)
        assertIs<DetailLoad.Loaded>(state.latestStatus)
        val seriesStatus = assertIs<DetailLoad.Failed>(state.seriesStatus)
        assertEquals(RatesError.Http(503), seriesStatus.error)
        assertNull(state.stats)
    }

    @Test
    fun retryReloadsBothTheLatestRateAndSeries() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.failure(RatesException(RatesError.Network)),
            series = Result.failure(RatesException(RatesError.Network)),
        )
        val model = viewModel(repository)

        model.setActive(true)
        advanceUntilIdle()
        assertIs<DetailLoad.Failed>(model.state.value.latestStatus)

        repository.rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10))
        repository.series = Result.success(series)

        model.retry()
        advanceUntilIdle()

        val state = model.state.value
        assertIs<DetailLoad.Loaded>(state.latestStatus)
        assertIs<DetailLoad.Loaded>(state.seriesStatus)
        assertEquals(1.10, state.rate)
        assertEquals(2, repository.rateCalls.size)
    }

    @Test
    fun emptySeriesIsReportedSeparatelyFromLoading() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(emptyList()),
        )
        val model = viewModel(repository)

        model.setActive(true)
        advanceUntilIdle()

        val state = model.state.value
        assertTrue(!state.hasChart)
        assertTrue(state.seriesEmpty)
        assertNull(state.stats)
    }

    @Test
    fun initialStateUsesSelectedPairWithoutLoading() = runTest(dispatcher) {
        val repository = FakeDetailRepository()
        val model = viewModel(repository)

        assertEquals(pair, model.state.value.pair)
        assertIs<DetailLoad.Loading>(model.state.value.latestStatus)
        assertTrue(repository.rateCalls.isEmpty())
        assertTrue(repository.seriesCalls.isEmpty())
    }

    @Test
    fun selectedPairChangeWhileDetailClosedUpdatesStateWithoutLoading() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate("GBP", "CHF", latestDate, 1.10)),
            series = Result.success(series),
        )
        val selectedPair = SelectedPair(FakePairPreferences(stored = pair))
        val model = viewModel(repository, selectedPair)
        val next = CurrencyPair("GBP", "CHF")

        selectedPair.select(next)

        val closedState = model.state.value
        assertEquals(next, closedState.pair)
        assertIs<DetailLoad.Loading>(closedState.latestStatus)
        assertIs<DetailLoad.Loading>(closedState.seriesStatus)
        assertTrue(repository.rateCalls.isEmpty())
        assertTrue(repository.seriesCalls.isEmpty())

        model.setActive(true)
        advanceUntilIdle()

        assertEquals(listOf("GBP" to "CHF"), repository.rateCalls)
        assertEquals(listOf(Triple("GBP", "CHF", ChartPeriod.W1)), repository.seriesCalls)
    }

    @Test
    fun sameCurrencyUsesInjectedTodayForLatestAndSeries() = runTest(dispatcher) {
        val today = LocalDate(2026, 12, 18)
        val repository = FakeDetailRepository()
        val same = CurrencyPair("CHF", "CHF")
        val model = viewModel(
            repository = repository,
            selectedPair = SelectedPair(FakePairPreferences(stored = same)),
            timeProvider = FakeTimeProvider(today = today),
        )

        model.setActive(true)
        advanceUntilIdle()

        val state = model.state.value
        assertEquals(today, state.latest?.date)
        assertEquals(2, state.series.size)
        assertEquals(ChartPeriod.W1.windowEndingAt(today).start, state.series.first().date)
        assertEquals(today, state.series.last().date)
    }

    @Test
    fun failedLatestUsesInjectedTodayAsSeriesFallback() = runTest(dispatcher) {
        val today = LocalDate(2026, 12, 18)
        val repository = FakeDetailRepository(
            rate = Result.failure(RatesException(RatesError.Network)),
            series = Result.success(series),
        )
        val model = viewModel(
            repository = repository,
            timeProvider = FakeTimeProvider(today = today),
        )

        model.setActive(true)
        advanceUntilIdle()
        model.selectPeriod(ChartPeriod.M1)
        advanceUntilIdle()

        assertEquals(today, repository.seriesEndDates.single())
        assertIs<DetailLoad.Loaded>(model.state.value.seriesStatus)
    }
}
