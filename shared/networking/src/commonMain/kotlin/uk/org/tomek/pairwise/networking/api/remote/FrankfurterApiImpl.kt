package uk.org.tomek.pairwise.networking.api.remote

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import uk.org.tomek.pairwise.networking.model.FrankfurterCurrencyResponse
import uk.org.tomek.pairwise.networking.model.FrankfurterRateResponse

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class FrankfurterApiImpl(
    private val client: HttpClient,
    private val baseUrl: String = "https://api.frankfurter.dev/v2",
) : FrankfurterApi {

    override suspend fun getCurrencies(): List<FrankfurterCurrencyResponse> =
        client.get("$baseUrl/currencies").body()

    override suspend fun getRate(base: String, quote: String): FrankfurterRateResponse =
        client.get("$baseUrl/rate/$base/$quote").body()

    override suspend fun getRates(
        date: String?,
        from: String?,
        to: String?,
        base: String,
        quotes: List<String>?,
        group: String?,
    ): List<FrankfurterRateResponse> =
        client.get("$baseUrl/rates") {
            date?.let { parameter("date", it) }
            from?.let { parameter("from", it) }
            to?.let { parameter("to", it) }
            parameter("base", base)
            quotes?.takeIf { it.isNotEmpty() }?.let { parameter("quotes", it.joinToString(",")) }
            group?.let { parameter("group", it) }
        }.body()
}
