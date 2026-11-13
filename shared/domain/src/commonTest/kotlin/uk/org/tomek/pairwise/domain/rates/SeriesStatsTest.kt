package uk.org.tomek.pairwise.domain.rates

import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.RatePoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SeriesStatsTest {

    @Test
    fun reportsHighLowAverageAndSpread() {
        val points = listOf(
            point("2026-11-01", 1.00),
            point("2026-11-02", 1.20),
            point("2026-11-03", 0.80),
            point("2026-11-04", 1.00),
        )

        val stats = checkNotNull(SeriesStatsCalculator.calculate(points))

        assertEquals(1.20, stats.high.rate)
        assertEquals(LocalDate(2026, 11, 2), stats.high.date)
        assertEquals(0.80, stats.low.rate)
        assertEquals(1.00, stats.average, absoluteTolerance = 0.0001)
        assertEquals(0.40, stats.spread, absoluteTolerance = 0.0001)
        assertEquals(50.0, stats.spreadPctOfLow, absoluteTolerance = 0.0001)
    }

    @Test
    fun ignoresNonFinitePoints() {
        val points = listOf(
            point("2026-11-01", 1.00),
            point("2026-11-02", Double.NaN),
        )

        assertEquals(
            1.00,
            checkNotNull(SeriesStatsCalculator.calculate(points)).average,
            absoluteTolerance = 0.0001,
        )
    }

    @Test
    fun returnsNullWithoutUsablePoints() {
        assertNull(SeriesStatsCalculator.calculate(emptyList()))
        assertNull(SeriesStatsCalculator.calculate(listOf(point("2026-11-01", Double.NaN))))
    }
}

private fun point(date: String, rate: Double) = RatePoint(LocalDate.parse(date), rate)
