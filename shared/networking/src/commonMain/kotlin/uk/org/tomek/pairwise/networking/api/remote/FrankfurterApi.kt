package uk.org.tomek.pairwise.networking.api.remote

import uk.org.tomek.pairwise.networking.model.FrankfurterCurrencyResponse
import uk.org.tomek.pairwise.networking.model.FrankfurterRateResponse

interface FrankfurterApi {

    suspend fun getCurrencies(): List<FrankfurterCurrencyResponse>

    suspend fun getRate(base: String, quote: String): FrankfurterRateResponse

    /**
     * Rows for every requested quote, optionally for one [date] or between [from] and [to]
     * (ISO dates).
     *
     * Omitting all date parameters returns the latest rates. Omitting [quotes] asks the
     * service for every supported currency. [group] downsamples long ranges to weekly or
     * monthly closes.
     */
    suspend fun getRates(
        date: String? = null,
        from: String? = null,
        to: String? = null,
        base: String,
        quotes: List<String>? = null,
        group: String? = null,
    ): List<FrankfurterRateResponse>
}
