package uk.org.tomek.pairwise.domain.repository

import uk.org.tomek.pairwise.domain.model.BoardRate
import uk.org.tomek.pairwise.domain.model.Currency
import uk.org.tomek.pairwise.domain.model.ExchangeRates
import uk.org.tomek.pairwise.domain.model.TimeseriesRates

interface ExchangeRatesRepository {
    suspend fun getCurrencies(): Result<List<Currency>>

    /**
     * One row per quote for [base], using the last nine calendar days so a seven-day
     * change can be calculated without a second user-visible request.
     */
    suspend fun getBoard(base: String): Result<List<BoardRate>>

    suspend fun getLatestRates(
        baseCurrency: String? = null,
        symbols: List<String>? = null,
    ): Result<ExchangeRates>

    suspend fun getHistoricalRates(
        date: String,
        baseCurrency: String? = null,
        symbols: List<String>? = null,
    ): Result<ExchangeRates>

    suspend fun getTimeseriesRates(
        startDate: String,
        endDate: String? = null,
        baseCurrency: String? = null,
        symbols: List<String>? = null,
    ): Result<TimeseriesRates>
}
