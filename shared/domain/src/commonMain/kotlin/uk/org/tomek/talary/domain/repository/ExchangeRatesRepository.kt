package uk.org.tomek.talary.domain.repository

import uk.org.tomek.talary.domain.model.Currency
import uk.org.tomek.talary.domain.model.ExchangeRates
import uk.org.tomek.talary.domain.model.TimeseriesRates

interface ExchangeRatesRepository {
    suspend fun getCurrencies(): Result<List<Currency>>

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
