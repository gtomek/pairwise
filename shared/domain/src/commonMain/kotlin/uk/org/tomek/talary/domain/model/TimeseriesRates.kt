package uk.org.tomek.talary.domain.model

data class TimeseriesRates(
    val amount: Double = 1.0,
    val baseCurrency: String,
    val startDate: String,
    val endDate: String,
    val ratesByDate: Map<String, Map<String, Double>>,
)
