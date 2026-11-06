package uk.org.tomek.talary.networking.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FrankfurterRatesResponse(
    val amount: Double = 1.0,
    val base: String,
    val date: String,
    val rates: Map<String, Double> = emptyMap(),
)

@Serializable
data class FrankfurterTimeseriesResponse(
    val amount: Double = 1.0,
    val base: String,
    @SerialName("start_date") val startDate: String,
    @SerialName("end_date") val endDate: String,
    val rates: Map<String, Map<String, Double>> = emptyMap(),
)
