package uk.org.tomek.pairwise.domain.repository

import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import uk.org.tomek.pairwise.domain.model.BoardRate
import uk.org.tomek.pairwise.domain.model.Currency
import uk.org.tomek.pairwise.domain.model.ExchangeRates
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.PairSnapshot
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

    /**
     * The latest rate for [base]/[quote] and its change since the previous observation.
     *
     * Widgets need one pair rather than the whole board, so this fetches a single quote. The
     * window and delta rules are the same as [getBoard]'s: the previous trading day is used
     * even around a weekend or holiday, and a pair with only one observation has no delta.
     */
    suspend fun getSnapshot(
        base: String,
        quote: String,
        endDate: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
    ): Result<PairSnapshot>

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
