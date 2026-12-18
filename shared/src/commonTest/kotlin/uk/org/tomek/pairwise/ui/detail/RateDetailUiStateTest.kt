package uk.org.tomek.pairwise.ui.detail

import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.SeriesStatsCalculator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class RateDetailUiStateTest {

    private val requested = CurrencyPair("GBP", "CHF")
    private val previous = CurrencyPair("EUR", "USD")

    @Test
    fun defaultStateProjectsToTheRequestedPairAsLoading() {
        val projected = RateDetailUiState().forPair(requested)

        assertEquals(requested, projected.pair)
        assertNull(projected.latest)
        assertNull(projected.stats)
        assertTrue(projected.series.isEmpty())
        assertIs<DetailLoad.Loading>(projected.latestStatus)
        assertIs<DetailLoad.Loading>(projected.seriesStatus)
        assertEquals(DEFAULT_AMOUNT, projected.amount)
        assertEquals(ChartPeriod.W1, projected.period)
        assertTrue(!projected.tableOpen)
    }

    @Test
    fun matchingStateIsReturnedUnchanged() {
        val series = listOf(
            RatePoint(LocalDate(2026, 11, 5), 1.10),
            RatePoint(LocalDate(2026, 11, 6), 1.15),
        )
        val state = RateDetailUiState(
            pair = requested,
            latest = PairRate(base = "GBP", quote = "CHF", date = LocalDate(2026, 11, 6), rate = 1.15),
            latestStatus = DetailLoad.Loaded,
            period = ChartPeriod.M3,
            series = series,
            stats = SeriesStatsCalculator.calculate(series),
            seriesStatus = DetailLoad.Loaded,
            amount = "250",
            tableOpen = true,
        )

        assertSame(state, state.forPair(requested))
    }

    @Test
    fun projectingAnotherPairClearsDataAndKeepsTransientControls() {
        val series = listOf(
            RatePoint(LocalDate(2026, 11, 5), 1.10),
            RatePoint(LocalDate(2026, 11, 6), 1.15),
        )
        val state = RateDetailUiState(
            pair = previous,
            latest = PairRate(base = "EUR", quote = "USD", date = LocalDate(2026, 11, 6), rate = 1.10),
            latestStatus = DetailLoad.Loaded,
            period = ChartPeriod.Y1,
            series = series,
            stats = SeriesStatsCalculator.calculate(series),
            seriesStatus = DetailLoad.Loaded,
            amount = "250",
            tableOpen = true,
        )

        val projected = state.forPair(requested)

        assertEquals(requested, projected.pair)
        assertNull(projected.latest)
        assertNull(projected.stats)
        assertTrue(projected.series.isEmpty())
        assertIs<DetailLoad.Loading>(projected.latestStatus)
        assertIs<DetailLoad.Loading>(projected.seriesStatus)
        assertEquals(ChartPeriod.Y1, projected.period)
        assertEquals("250", projected.amount)
        assertTrue(projected.tableOpen)
    }
}
