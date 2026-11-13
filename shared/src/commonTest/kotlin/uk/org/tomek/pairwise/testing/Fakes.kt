package uk.org.tomek.pairwise.testing

import kotlinx.coroutines.CompletableDeferred
import kotlinx.datetime.LocalDate
import uk.org.tomek.pairwise.domain.model.BoardRate
import uk.org.tomek.pairwise.domain.model.Currency
import uk.org.tomek.pairwise.domain.model.CurrencyPair
import uk.org.tomek.pairwise.domain.model.DEFAULT_BASE_CURRENCY
import uk.org.tomek.pairwise.domain.model.DEFAULT_QUOTE_CURRENCY
import uk.org.tomek.pairwise.domain.model.ExchangeRates
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.model.TimeseriesRates
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.repository.ExchangeRatesRepository
import uk.org.tomek.pairwise.persistence.PairPreferences

/**
 * An in-memory [PairPreferences] that records writes, so tests can assert what a view model
 * persisted without touching a platform store.
 */
internal class FakePairPreferences(
    private val stored: CurrencyPair? = null,
) : PairPreferences {

    /** The last pair written, or `null` when nothing was persisted. */
    var saved: CurrencyPair? = null
        private set

    override fun load(): CurrencyPair? = stored

    override fun save(pair: CurrencyPair) {
        saved = pair
    }
}

/** A board for [base] with one row per quote, including the base itself. */
internal fun testBoard(
    base: String = DEFAULT_BASE_CURRENCY,
    date: LocalDate = LocalDate(2026, 11, 6),
    rows: List<Pair<String, Double>> = listOf(
        "USD" to 1.0874,
        DEFAULT_QUOTE_CURRENCY to 0.9412,
        "PLN" to 4.3121,
    ),
    deltas: Map<String, Double> = emptyMap(),
): List<BoardRate> = buildList {
    add(BoardRate(code = base, rate = 1.0, date = date, deltaPct = null))
    rows.forEach { (code, rate) ->
        add(BoardRate(code = code, rate = rate, date = date, deltaPct = deltas[code]))
    }
}

/** Repository fake for the rates board view model. */
internal class FakeExchangeRatesRepository(
    var currenciesResult: Result<List<Currency>> = Result.success(
        listOf(
            Currency(code = "EUR", name = "Euro"),
            Currency(code = DEFAULT_QUOTE_CURRENCY, name = "Swiss Franc"),
            Currency(code = "PLN", name = "Polish Złoty"),
            Currency(code = "USD", name = "United States Dollar"),
        ),
    ),
    var boardResult: Result<List<BoardRate>> = Result.success(testBoard()),
    var rateResult: Result<PairRate> = Result.success(
        PairRate(DEFAULT_BASE_CURRENCY, DEFAULT_QUOTE_CURRENCY, LocalDate(2026, 11, 6), 0.9412),
    ),
    var seriesResult: Result<List<RatePoint>> = Result.success(emptyList()),
) : ExchangeRatesRepository {

    val requestedBases = mutableListOf<String>()
    var currenciesRequests = 0

    /** When set, `getBoard` suspends until completed, exposing the in-flight state. */
    var boardGate: CompletableDeferred<Unit>? = null

    override suspend fun getCurrencies(): Result<List<Currency>> {
        currenciesRequests += 1
        return currenciesResult
    }

    override suspend fun getRate(base: String, quote: String): Result<PairRate> =
        rateResult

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
    ): Result<List<RatePoint>> = seriesResult

    override suspend fun getBoard(base: String): Result<List<BoardRate>> {
        requestedBases += base
        boardGate?.await()
        return boardResult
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

/** Repository fake for the detail view model. */
internal class FakeDetailRepository(
    var rate: Result<PairRate> = Result.success(
        PairRate("EUR", "USD", LocalDate(2026, 11, 6), 1.10),
    ),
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
