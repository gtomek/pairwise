package uk.org.tomek.pairwise.domain.model

data class ExchangeRates(
    val amount: Double = 1.0,
    val baseCurrency: String,
    val date: String,
    val rates: Map<String, Double>,
)
