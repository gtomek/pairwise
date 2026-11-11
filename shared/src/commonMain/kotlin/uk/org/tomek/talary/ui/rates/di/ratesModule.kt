package uk.org.tomek.talary.ui.rates.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import uk.org.tomek.talary.ui.rates.ExchangeRatesViewModel

val ratesModule = module {
    viewModelOf(::ExchangeRatesViewModel)
}
