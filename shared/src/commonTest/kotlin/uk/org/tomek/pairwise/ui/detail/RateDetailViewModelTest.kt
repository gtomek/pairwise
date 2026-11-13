package uk.org.tomek.pairwise.ui.detail

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import uk.org.tomek.pairwise.domain.model.BoardRate
import uk.org.tomek.pairwise.domain.model.Currency
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.ExchangeRates
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.model.TimeseriesRates
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.domain.rates.RatesException
import uk.org.tomek.pairwise.domain.repository.ExchangeRatesRepository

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

    private fun viewModel(repository: FakeDetailRepository) = RateDetailViewModel(repository)

    @Test
    fun openLoadsLatestAndSeries() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        )
        val model = viewModel(repository)

        model.open(pair)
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
        assertEquals(listOf(Triple("EUR", "USD", ChartPeriod.M1)), repository.seriesCalls)
    }

    @Test
    fun seriesWindowEndsAtTheLatestObservation() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        )
        val model = viewModel(repository)

        model.open(pair)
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

        model.open(pair)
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
    fun sameCurrencyUsesAFlatSyntheticSeries() = runTest(dispatcher) {
        val repository = FakeDetailRepository()
        val model = viewModel(repository)
        val same = CurrencyPair("CHF", "CHF")

        model.open(same)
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
    fun updatePairKeepsControlsButClearsTheData() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        )
        val model = viewModel(repository)

        model.open(pair)
        advanceUntilIdle()

        model.onAmountChange("250")
        model.selectPeriod(ChartPeriod.W1)
        model.toggleTable()
        advanceUntilIdle()

        val next = CurrencyPair("EUR", "GBP")
        model.updatePair(next)
        advanceUntilIdle()

        val state = model.state.value
        assertEquals(next, state.pair)
        assertEquals("250", state.amount)
        assertEquals(ChartPeriod.W1, state.period)
        assertTrue(state.tableOpen)
        assertEquals(ChartPeriod.W1, repository.seriesCalls.last().third)
    }

    @Test
    fun updatePairIgnoresAnUnchangedPair() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        )
        val model = viewModel(repository)

        model.open(pair)
        advanceUntilIdle()
        val callsAfterOpen = repository.rateCalls.size

        model.updatePair(pair)
        advanceUntilIdle()

        assertEquals(callsAfterOpen, repository.rateCalls.size)
    }

    @Test
    fun openResetsTheTransientControls() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.success(PairRate(pair.base, pair.quote, latestDate, 1.10)),
            series = Result.success(series),
        )
        val model = viewModel(repository)

        model.open(pair)
        advanceUntilIdle()

        model.onAmountChange("999")
        model.selectPeriod(ChartPeriod.Y1)
        model.toggleTable()
        advanceUntilIdle()

        model.open(CurrencyPair("EUR", "JPY"))
        advanceUntilIdle()

        val state = model.state.value
        assertEquals(DEFAULT_AMOUNT, state.amount)
        assertEquals(ChartPeriod.M1, state.period)
        assertTrue(!state.tableOpen)
    }

    @Test
    fun latestFailureProducesTypedFailure() = runTest(dispatcher) {
        val repository = FakeDetailRepository(
            rate = Result.failure(RatesException(RatesError.NotFound)),
            series = Result.failure(RatesException(RatesError.NotFound)),
        )
        val model = viewModel(repository)

        model.open(pair)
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

        model.open(pair)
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

        model.open(pair)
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

        model.open(pair)
        advanceUntilIdle()

        val state = model.state.value
        assertTrue(!state.hasChart)
        assertTrue(state.seriesEmpty)
        assertNull(state.stats)
    }
}

private class FakeDetailRepository(
    var rate: Result<PairRate> = Result.success(PairRate("EUR", "USD", LocalDate(2026, 11, 6), 1.10)),
    var series: Result<List<RatePoint>> = Result.success(emptyList()),
) : ExchangeRatesRepository {

    val rateCalls = mutableListOf<Pair<String, String>>()
    val seriesCalls = mutableListOf<Triple<String, String, ChartPeriod>>()
    val seriesEndDates = mutableListOf<LocalDate>()

    override suspend fun getCurrencies(): Result<List<Currency>> =
        Result.success(emptyList())

    override suspend fun getRate(base: String, quote: String): Result<PairRate> {
        rateCalls += base to quote
        return rate
    }

    override suspend fun getBoard(base: String): Result<List<BoardRate>> =
        Result.success(emptyList())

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
    ): Result<List<RatePoint>> {
        seriesCalls += Triple(base, quote, period)
        seriesEndDates += endDate
        return series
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
