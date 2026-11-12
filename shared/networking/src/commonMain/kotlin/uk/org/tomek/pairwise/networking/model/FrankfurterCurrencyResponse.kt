package uk.org.tomek.pairwise.networking.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A row in the response from `GET /v2/currencies`. */
@Serializable
data class FrankfurterCurrencyResponse(
    @SerialName("iso_code") val isoCode: String,
    val name: String = "",
    val symbol: String? = null,
    val type: String? = null,
)
