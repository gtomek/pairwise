package uk.org.tomek.pairwise.domain.rates

import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.PairRate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BoardBuilderTest {

    @Test
    fun keepsTheLatestObservationPerQuote() {
        val board = BoardBuilder.build(
            listOf(
                rate("USD", LocalDate(2026, 11, 5), 1.08),
                rate("USD", LocalDate(2026, 11, 6), 1.09),
            ),
        )

        assertEquals(1, board.size)
        assertEquals("USD", board.single().code)
        assertEquals(1.09, board.single().rate)
        assertEquals(LocalDate(2026, 11, 6), board.single().date)
    }

    @Test
    fun computesTheChangeAgainstThePreviousObservation() {
        val board = BoardBuilder.build(
            listOf(
                rate("USD", LocalDate(2026, 10, 30), 1.00),
                rate("USD", LocalDate(2026, 11, 4), 1.50),
                rate("USD", LocalDate(2026, 11, 6), 1.10),
            ),
        )

        // The change is measured against the observation before the latest one, not the
        // first rate in the window: (1.10 - 1.50) / 1.50.
        assertEquals(-26.6666666666, board.single().deltaPct!!, 1e-9)
    }

    @Test
    fun reportsTheChangeAsPositiveWhenTheRateRose() {
        val board = BoardBuilder.build(
            listOf(
                rate("USD", LocalDate(2026, 11, 5), 1.20),
                rate("USD", LocalDate(2026, 11, 6), 1.32),
            ),
        )

        assertEquals(10.0, board.single().deltaPct!!, 1e-9)
    }

    @Test
    fun usesThePreviousTradingDayAcrossAWeekendGap() {
        val board = BoardBuilder.build(
            listOf(
                rate("USD", LocalDate(2026, 11, 6), 1.00), // Friday
                rate("USD", LocalDate(2026, 11, 9), 1.10), // Monday
            ),
        )

        // The provider publishes on working days, so the previous observation is Friday.
        assertEquals(10.0, board.single().deltaPct!!, 1e-9)
    }

    @Test
    fun leavesTheChangeEmptyWithASingleObservation() {
        val board = BoardBuilder.build(listOf(rate("USD", LocalDate(2026, 11, 6), 1.09)))

        assertNull(board.single().deltaPct)
    }

    @Test
    fun leavesTheChangeEmptyWhenThePreviousRateIsZero() {
        val board = BoardBuilder.build(
            listOf(
                rate("USD", LocalDate(2026, 11, 5), 0.0),
                rate("USD", LocalDate(2026, 11, 6), 1.10),
            ),
        )

        assertNull(board.single().deltaPct)
    }

    @Test
    fun treatsDuplicateDatesAsASingleObservation() {
        val board = BoardBuilder.build(
            listOf(
                rate("USD", LocalDate(2026, 11, 6), 1.09),
                rate("USD", LocalDate(2026, 11, 6), 1.10),
            ),
        )

        // Two rows for the same day are one observation, so there is no previous day to
        // compare against.
        assertEquals(LocalDate(2026, 11, 6), board.single().date)
        assertNull(board.single().deltaPct)
    }

    @Test
    fun dropsRowsWithUnusableValues() {
        val board = BoardBuilder.build(
            listOf(
                rate("USD", LocalDate(2026, 11, 6), 1.09),
                rate("GBP", LocalDate(2026, 11, 6), Double.NaN),
                rate("", LocalDate(2026, 11, 6), 1.0),
            ),
        )

        assertEquals(listOf("USD"), board.map { it.code })
    }

    @Test
    fun ordersCurrenciesByPriority() {
        val board = BoardBuilder.build(
            listOf(
                rate("PLN", LocalDate(2026, 11, 6), 4.31),
                rate("JPY", LocalDate(2026, 11, 6), 165.0),
                rate("USD", LocalDate(2026, 11, 6), 1.09),
                rate("EUR", LocalDate(2026, 11, 6), 1.0),
                rate("GBP", LocalDate(2026, 11, 6), 0.85),
            ),
        )

        assertEquals(listOf("USD", "EUR", "GBP", "JPY", "PLN"), board.map { it.code })
    }

    @Test
    fun fallsBackToAlphabeticalOrderForUnknownCurrencies() {
        val board = BoardBuilder.build(
            listOf(
                rate("XYZ", LocalDate(2026, 11, 6), 1.0),
                rate("ABC", LocalDate(2026, 11, 6), 1.0),
            ),
        )

        assertEquals(listOf("ABC", "XYZ"), board.map { it.code })
    }

    @Test
    fun handlesAnEmptyWindow() {
        assertEquals(emptyList(), BoardBuilder.build(emptyList()))
    }
}

private fun rate(quote: String, date: LocalDate, value: Double) = PairRate(
    base = "EUR",
    quote = quote,
    date = date,
    rate = value,
)
