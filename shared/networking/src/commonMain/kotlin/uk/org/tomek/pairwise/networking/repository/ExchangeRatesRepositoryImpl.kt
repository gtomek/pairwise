package uk.org.tomek.pairwise.networking.repository

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.datetime.LocalDate
import kotlinx.io.IOException
import uk.org.tomek.pairwise.domain.model.BoardRate
import uk.org.tomek.pairwise.domain.model.Currency
import uk.org.tomek.pairwise.domain.model.ExchangeRates
import uk.org.tomek.pairwise.domain.model.PairRate
import uk.org.tomek.pairwise.domain.model.PairSnapshot
import uk.org.tomek.pairwise.domain.model.RatePoint
import uk.org.tomek.pairwise.domain.model.TimeseriesRates
import uk.org.tomek.pairwise.domain.rates.BoardBuilder
import uk.org.tomek.pairwise.domain.rates.ChartPeriod
import uk.org.tomek.pairwise.domain.rates.RatesError
import uk.org.tomek.pairwise.domain.rates.RatesException
import uk.org.tomek.pairwise.domain.rates.windowEndingAt
import uk.org.tomek.pairwise.domain.repository.ExchangeRatesRepository
import uk.org.tomek.pairwise.networking.api.remote.FrankfurterApi
import uk.org.tomek.pairwise.networking.model.FrankfurterRateResponse
import kotlin.coroutines.cancellation.CancellationException

/** Frankfurter's default base currency when the caller does not pick one. */
private const val FRANKFURTER_DEFAULT_BASE_CURRENCY = "EUR"

/** Seven calendar days are enough to include the previous trading day around a weekend. */
private const val BOARD_WINDOW_DAYS = 7

/**
 * How far back to look when the requested date has no observation. Providers can skip
 * weekends and holidays, so the newest earlier rate is the closest useful answer.
 */
private const val HISTORY_LOOKBACK_DAYS = 7

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class ExchangeRatesRepositoryImpl(private val api: FrankfurterApi) : ExchangeRatesRepository {

    override suspend fun getCurrencies(): Result<List<Currency>> = runCatchingCancelable {
        api.getCurrencies().map { currency ->
            Currency(
                code = currency.isoCode,
                name = currency.name.ifBlank { currency.isoCode },
            )
        }
    }

    override suspend fun getRate(base: String, quote: String): Result<PairRate> = runCatchingCancelable {
        val dto = api.getRate(base, quote)
        PairRate(
            base = dto.base,
            quote = dto.quote,
            date = LocalDate.parse(dto.date),
            rate = dto.rate,
        )
    }

    override suspend fun getSeries(
        base: String,
        quote: String,
        period: ChartPeriod,
        endDate: LocalDate,
    ): Result<List<RatePoint>> = runCatchingCancelable {
        val window = period.windowEndingAt(endDate)
        api.getRates(
            from = window.start.toString(),
            to = window.end.toString(),
            base = base,
            quotes = listOf(quote),
            group = window.group?.apiValue,
        ).mapNotNull { row ->
            if (row.quote != quote) return@mapNotNull null
            val parsed = row.toPairRate(base) ?: return@mapNotNull null
            RatePoint(date = parsed.date, rate = parsed.rate)
        }
            .sortedBy { it.date }
            .distinctBy { it.date }
    }

    override suspend fun getLatestRates(baseCurrency: String?, symbols: List<String>?): Result<ExchangeRates> =
        runCatchingCancelable {
            val base = baseCurrency ?: FRANKFURTER_DEFAULT_BASE_CURRENCY
            api.getRates(base = base, quotes = symbols).toExchangeRates(base)
        }

    /**
     * Builds the rates board for [base] from a seven-day window ending at the service's
     * latest published date.
     *
     * The latest date is read from the service rather than the device clock, so the window
     * stays correct regardless of time zone and the repository stays deterministic in tests.
     */
    override suspend fun getBoard(base: String): Result<List<BoardRate>> = runCatchingCancelable {
        val latestRates = api.getRates(base = base)
        val end = latestRates.maxOfOrNull { it.date }
            ?: return@runCatchingCancelable emptyList()
        val start = isoDateMinusDays(end, BOARD_WINDOW_DAYS - 1)
            ?: return@runCatchingCancelable emptyList()

        val rows = api.getRates(from = start, to = end, base = base)
        BoardBuilder.build(rows.mapNotNull { it.toPairRate(base) })
    }

    /**
     * One pair, one window.
     *
     * The window matches the detail chart's week view, so a pair published on Friday still
     * gets a Thursday comparison after a weekend. The board's builder supplies the delta, which
     * keeps widget and app percentages identical.
     */
    override suspend fun getSnapshot(base: String, quote: String, endDate: LocalDate): Result<PairSnapshot> =
        runCatchingCancelable {
            if (base == quote) {
                return@runCatchingCancelable PairSnapshot(
                    base = base,
                    quote = quote,
                    rate = 1.0,
                    deltaPct = 0.0,
                    date = endDate,
                )
            }

            val window = ChartPeriod.W1.windowEndingAt(endDate)
            val rows = api.getRates(
                from = window.start.toString(),
                to = window.end.toString(),
                base = base,
                quotes = listOf(quote),
            ).mapNotNull { it.toPairRate(base) }
                .filter { it.quote == quote }

            val snapshot = BoardBuilder.build(rows).firstOrNull()
                ?: throw RatesException(RatesError.NotFound)

            PairSnapshot(
                base = base,
                quote = quote,
                rate = snapshot.rate,
                deltaPct = snapshot.deltaPct,
                date = snapshot.date,
            )
        }

    override suspend fun getHistoricalRates(
        date: String,
        baseCurrency: String?,
        symbols: List<String>?,
    ): Result<ExchangeRates> = runCatchingCancelable {
        val base = baseCurrency ?: FRANKFURTER_DEFAULT_BASE_CURRENCY
        val exact = api.getRates(date = date, base = base, quotes = symbols)
        val rows = exact.ifEmpty {
            // The requested date may be a weekend or holiday for every provider.
            // Widen the window backwards and keep the newest observation on or
            // before the requested date.
            val windowStart = isoDateMinusDays(date, HISTORY_LOOKBACK_DAYS)
            if (windowStart == null) {
                emptyList()
            } else {
                api.getRates(from = windowStart, to = date, base = base, quotes = symbols)
                    .filter { it.date <= date }
            }
        }
        rows.toExchangeRates(base)
    }

    override suspend fun getTimeseriesRates(
        startDate: String,
        endDate: String?,
        baseCurrency: String?,
        symbols: List<String>?,
    ): Result<TimeseriesRates> = runCatchingCancelable {
        val base = baseCurrency ?: FRANKFURTER_DEFAULT_BASE_CURRENCY
        val rows = api.getRates(
            from = startDate,
            to = endDate,
            base = base,
            quotes = symbols,
        )
        TimeseriesRates(
            baseCurrency = base,
            startDate = startDate,
            endDate = endDate ?: rows.maxOfOrNull { it.date } ?: startDate,
            ratesByDate = rows
                .filter { it.rate.isFinite() }
                .groupBy { it.date }
                .mapValues { (_, dayRows) -> dayRows.associate { it.quote to it.rate } },
        )
    }
}

private fun FrankfurterRateResponse.toPairRate(base: String): PairRate? {
    val parsed = runCatching { LocalDate.parse(date) }.getOrNull() ?: return null
    return PairRate(
        base = base,
        quote = quote,
        date = parsed,
        rate = rate,
    )
}

/**
 * Collapses v2's flat rows into the latest observation per quote, keeping the newest date.
 */
private fun List<FrankfurterRateResponse>.toExchangeRates(base: String): ExchangeRates {
    val latestByQuote = filter { it.rate.isFinite() }
        .groupBy { it.quote }
        .mapValues { (_, rows) -> rows.maxBy { it.date } }
    return ExchangeRates(
        baseCurrency = base,
        date = latestByQuote.values.maxOfOrNull { it.date }.orEmpty(),
        rates = latestByQuote.mapValues { (_, row) -> row.rate },
    )
}

/**
 * Subtracts [days] from an ISO `yyyy-MM-dd` [date], returning null when it cannot be parsed.
 *
 * Only used to widen a historical lookup; the API itself accepts ISO dates.
 */
// Calendar arithmetic and fixed ISO field widths; see daysInMonth/isLeapYear.
@Suppress("MagicNumber")
internal fun isoDateMinusDays(date: String, days: Int): String? {
    val parts = date.split('-')
    if (parts.size != 3) return null

    var year = parts[0].toIntOrNull() ?: return null
    var month = parts[1].toIntOrNull() ?: return null
    var day = parts[2].toIntOrNull() ?: return null
    if (month !in 1..12 || day !in 1..daysInMonth(year, month)) return null

    repeat(days) {
        day -= 1
        if (day == 0) {
            month -= 1
            if (month == 0) {
                month = 12
                year -= 1
            }
            day = daysInMonth(year, month)
        }
    }

    return buildString {
        append(year.toString().padStart(4, '0'))
        append('-')
        append(month.toString().padStart(2, '0'))
        append('-')
        append(day.toString().padStart(2, '0'))
    }
}

@Suppress("MagicNumber") // Calendar data: month lengths and the leap-year rule.
private fun daysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if (isLeapYear(year)) 29 else 28
    else -> 0
}

@Suppress("MagicNumber") // Calendar data: month lengths and the leap-year rule.
private fun isLeapYear(year: Int): Boolean = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

// Deliberately catches every remaining exception: cancelation and typed errors are
// handled above, and anything else becomes a RatesError for the screens to localize.
@Suppress("TooGenericExceptionCaught")
private inline fun <T> runCatchingCancelable(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: RatesException) {
    // Already a typed repository error; wrapping it would erase the original reason.
    Result.failure(e)
} catch (e: Exception) {
    Result.failure(RatesException(e.toRatesError(), e))
}

/** Maps transport failures to the typed errors the screens localize. */
private fun Throwable.toRatesError(): RatesError = when (this) {
    is ClientRequestException ->
        if (response.status == HttpStatusCode.NotFound) {
            RatesError.NotFound
        } else {
            RatesError.Http(response.status.value)
        }

    is ServerResponseException -> RatesError.Http(response.status.value)

    is HttpRequestTimeoutException, is ConnectTimeoutException -> RatesError.Network

    is IOException -> RatesError.Network

    else -> RatesError.Unknown
}
