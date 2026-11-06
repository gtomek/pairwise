package uk.org.tomek.talary.networking.repository

import kotlin.coroutines.cancellation.CancellationException
import uk.org.tomek.talary.domain.model.Currency
import uk.org.tomek.talary.domain.model.ExchangeRates
import uk.org.tomek.talary.domain.model.TimeseriesRates
import uk.org.tomek.talary.domain.repository.ExchangeRatesRepository
import uk.org.tomek.talary.networking.api.remote.FrankfurterApi

class ExchangeRatesRepositoryImpl(
    private val api: FrankfurterApi,
) : ExchangeRatesRepository {

    override suspend fun getCurrencies(): Result<List<Currency>> =
        runCatchingCancelable {
            api.getCurrencies().map { (code, name) ->
                Currency(code = code, name = name)
            }
        }

    override suspend fun getLatestRates(
        baseCurrency: String?,
        symbols: List<String>?,
    ): Result<ExchangeRates> =
        runCatchingCancelable {
            val response = api.getLatestRates(base = baseCurrency, symbols = symbols)
            ExchangeRates(
                amount = response.amount,
                baseCurrency = response.base,
                date = response.date,
                rates = response.rates,
            )
        }

    override suspend fun getHistoricalRates(
        date: String,
        baseCurrency: String?,
        symbols: List<String>?,
    ): Result<ExchangeRates> =
        runCatchingCancelable {
            val response = api.getHistoricalRates(date = date, base = baseCurrency, symbols = symbols)
            ExchangeRates(
                amount = response.amount,
                baseCurrency = response.base,
                date = response.date,
                rates = response.rates,
            )
        }

    override suspend fun getTimeseriesRates(
        startDate: String,
        endDate: String?,
        baseCurrency: String?,
        symbols: List<String>?,
    ): Result<TimeseriesRates> =
        runCatchingCancelable {
            val response = api.getTimeseriesRates(
                startDate = startDate,
                endDate = endDate,
                base = baseCurrency,
                symbols = symbols,
            )
            TimeseriesRates(
                amount = response.amount,
                baseCurrency = response.base,
                startDate = response.startDate,
                endDate = response.endDate,
                ratesByDate = response.rates,
            )
        }
}

private inline fun <T> runCatchingCancelable(block: () -> T): Result<T> {
    return try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }
}
