package uk.org.tomek.pairwise.domain.repository

import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.BoardRate
import uk.org.tomek.pairwise.domain.model.Currency
import uk.org.tomek.pairwise.domain.model.ExchangeRates
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.model.TimeseriesRates
import uk.org.tomek.pairwise.domain.rates.ChartPeriod

interface ExchangeRatesRepository {
    suspend fun getCurrencies(): Result<List<Currency>>

    /** Latest published rate for one pair. */
    suspend fun getRate(base: String, quote: String): Result<PairRate>

    /**
     * One row per quote for [base], using the last seven calendar days so the previous
     * trading day is included even around a weekend or a two-day holiday.
     */
    suspend fun getBoard(base: String): Result<List<BoardRate>>

    /** History for [base]/[quote] over [period], ending at [endDate]. */
    suspend fun getSeries(
        base: String,
        quote: String,
        period: ChartPeriod,
        endDate: LocalDate,
    ): Result<List<RatePoint>>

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
