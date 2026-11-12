package uk.org.tomek.pairwise.networking.model

import kotlinx.serialization.Serializable

/** A row in the response from `GET /v2/rate/{base}/{quote}` or `GET /v2/rates`. */
@Serializable
data class FrankfurterRateResponse(
    val date: String,
    val base: String,
    val quote: String,
    val rate: Double,
)
