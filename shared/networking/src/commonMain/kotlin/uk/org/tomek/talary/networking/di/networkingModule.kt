package uk.org.tomek.talary.networking.di

import org.koin.core.module.Module
import org.koin.dsl.module
import uk.org.tomek.talary.domain.repository.ExchangeRatesRepository
import uk.org.tomek.talary.networking.api.remote.FrankfurterApi
import uk.org.tomek.talary.networking.api.remote.FrankfurterApiImpl
import uk.org.tomek.talary.networking.createHttpClient
import uk.org.tomek.talary.networking.repository.ExchangeRatesRepositoryImpl

val networkingModule: Module = module {
    single { createHttpClient() }
    single<FrankfurterApi> { FrankfurterApiImpl(get()) }
    single<ExchangeRatesRepository> { ExchangeRatesRepositoryImpl(get()) }
}
