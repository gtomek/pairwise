package uk.org.tomek.talary.di

import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.mp.KoinPlatformTools
import uk.org.tomek.talary.domain.di.domainModule
import uk.org.tomek.talary.networking.di.networkingModule
import uk.org.tomek.talary.ui.rates.di.ratesModule

/**
 * Starts Koin with the app's modules.
 *
 * Safe to call more than once: if Koin is already running (for example when an iOS
 * view controller is recreated), the existing container is kept instead of throwing.
 *
 * Deliberately returns `Unit` and exposes no Koin types, so host apps can call it
 * without depending on the DI library themselves.
 */
fun initKoin() {
    if (KoinPlatformTools.defaultContext().getOrNull() != null) return

    startKoin {
        modules(domainModule, networkingModule, ratesModule)
    }
}

/**
 * Accessor for the global Koin instance, used by tests and any shared code that needs the
 * container without depending on Koin types itself.
 *
 * Fails loudly if [initKoin] was never called, instead of letting callers silently
 * fail to resolve their dependencies.
 */
internal fun getKoin(): Koin = KoinPlatformTools.defaultContext().getOrNull()
    ?: error("Koin has not been initialised. Call initKoin() from your platform entry point.")
