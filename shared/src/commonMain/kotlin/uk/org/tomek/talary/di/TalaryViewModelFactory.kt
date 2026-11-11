package uk.org.tomek.talary.di

import androidx.lifecycle.ViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metrox.viewmodel.MetroViewModelFactory
import kotlin.reflect.KClass

/**
 * Turns Metro's ViewModel multibindings into a [androidx.lifecycle.ViewModelProvider.Factory].
 *
 * `metrox-viewmodel` intentionally ships no default binding, so the app contributes this one.
 */
@Inject
@SingleIn(AppScope::class)
class TalaryViewModelFactory(
    override val viewModelProviders: Map<KClass<out ViewModel>, () -> ViewModel>,
) : MetroViewModelFactory()

@BindingContainer
@ContributesTo(AppScope::class)
object ViewModelBindings {

    @Provides
    @SingleIn(AppScope::class)
    fun provideMetroViewModelFactory(factory: TalaryViewModelFactory): MetroViewModelFactory =
        factory
}
