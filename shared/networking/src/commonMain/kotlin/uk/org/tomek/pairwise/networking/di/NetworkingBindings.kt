package uk.org.tomek.pairwise.networking.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import uk.org.tomek.pairwise.networking.createHttpClient

/**
 * Bindings for the networking layer.
 *
 * The Ktor engine itself is resolved by [createHttpClient] through an `expect`/`actual`
 * declaration, so this provider is plain common code.
 */
@BindingContainer
@ContributesTo(AppScope::class)
object NetworkingBindings {

    @Provides
    @SingleIn(AppScope::class)
    fun provideHttpClient(): HttpClient = createHttpClient()
}
