package uk.org.tomek.talary.networking.api.remote

import uk.org.tomek.talary.networking.dto.FrankfurterRatesResponse
import uk.org.tomek.talary.networking.dto.FrankfurterTimeseriesResponse

interface FrankfurterApi {
    suspend fun getCurrencies(): Map<String, String>

    suspend fun getLatestRates(
        base: String? = null,
        symbols: List<String>? = null,
    ): FrankfurterRatesResponse

    suspend fun getHistoricalRates(
        date: String,
        base: String? = null,
        symbols: List<String>? = null,
    ): FrankfurterRatesResponse

    suspend fun getTimeseriesRates(
        startDate: String,
        endDate: String? = null,
        base: String? = null,
        symbols: List<String>? = null,
    ): FrankfurterTimeseriesResponse
}

