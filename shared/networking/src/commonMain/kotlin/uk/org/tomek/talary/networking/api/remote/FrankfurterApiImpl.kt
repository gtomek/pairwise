package uk.org.tomek.talary.networking.api.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import uk.org.tomek.talary.networking.dto.FrankfurterRatesResponse
import uk.org.tomek.talary.networking.dto.FrankfurterTimeseriesResponse

class FrankfurterApiImpl(
    private val client: HttpClient,
    private val baseUrl: String = "https://api.frankfurter.dev/v1",
) : FrankfurterApi {

    override suspend fun getCurrencies(): Map<String, String> {
        return client.get("$baseUrl/currencies").body()
    }

    override suspend fun getLatestRates(
        base: String?,
        symbols: List<String>?,
    ): FrankfurterRatesResponse {
        return client.get("$baseUrl/latest") {
            base?.let { parameter("base", it) }
            symbols?.takeIf { it.isNotEmpty() }?.let { parameter("symbols", it.joinToString(",")) }
        }.body()
    }

    override suspend fun getHistoricalRates(
        date: String,
        base: String?,
        symbols: List<String>?,
    ): FrankfurterRatesResponse {
        return client.get("$baseUrl/$date") {
            base?.let { parameter("base", it) }
            symbols?.takeIf { it.isNotEmpty() }?.let { parameter("symbols", it.joinToString(",")) }
        }.body()
    }

    override suspend fun getTimeseriesRates(
        startDate: String,
        endDate: String?,
        base: String?,
        symbols: List<String>?,
    ): FrankfurterTimeseriesResponse {
        val path = if (endDate.isNullOrBlank()) "$startDate.." else "$startDate..$endDate"
        return client.get("$baseUrl/$path") {
            base?.let { parameter("base", it) }
            symbols?.takeIf { it.isNotEmpty() }?.let { parameter("symbols", it.joinToString(",")) }
        }.body()
    }
}