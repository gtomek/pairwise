package uk.org.tomek.pairwise.domain.rates

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ChartPeriodTest {

    private val end = LocalDate(2026, 11, 6)

    @Test
    fun oneWeekIsEightDaysEndingToday() {
        val window = ChartPeriod.W1.windowEndingAt(end)

        assertEquals(LocalDate(2026, 10, 29), window.start)
        assertEquals(end, window.end)
        assertNull(window.group)
    }

    @Test
    fun oneMonthUsesCalendarMonths() {
        val window = ChartPeriod.M1.windowEndingAt(end)

        assertEquals(LocalDate(2026, 10, 6), window.start)
        assertNull(window.group)
    }

    @Test
    fun threeMonthsUsesCalendarMonths() {
        val window = ChartPeriod.M3.windowEndingAt(end)

        assertEquals(LocalDate(2026, 8, 6), window.start)
        assertNull(window.group)
    }

    @Test
    fun monthEndIsClampedInsteadOfOverflowing() {
        val window = ChartPeriod.M1.windowEndingAt(LocalDate(2026, 3, 31))

        assertEquals(LocalDate(2026, 2, 28), window.start)
    }

    @Test
    fun oneYearIsGroupedWeekly() {
        val window = ChartPeriod.Y1.windowEndingAt(end)

        assertEquals(LocalDate(2025, 11, 6), window.start)
        assertEquals(RateGroup.Week, window.group)
    }

    @Test
    fun fiveYearsAreGroupedMonthly() {
        val window = ChartPeriod.Y5.windowEndingAt(end)

        assertEquals(LocalDate(2021, 11, 6), window.start)
        assertEquals(RateGroup.Month, window.group)
    }
}
