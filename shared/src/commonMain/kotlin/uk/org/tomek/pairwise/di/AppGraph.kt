package uk.org.tomek.pairwise.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metrox.viewmodel.ViewModelGraph
import uk.org.tomek.pairwise.persistence.KeyValueStore

/**
 * The app's dependency graph.
 *
 * Every binding is common, so a single graph is declared here rather than one variant per
 * platform. The one thing the graph cannot build for itself is storage: Android needs a
 * `Context` to reach shared preferences, and each platform has its own way of remembering
 * things. Platforms therefore hand their [KeyValueStore] in through [Factory], which keeps the
 * composition root in charge of platform details without global state or per-platform graphs.
 */
@DependencyGraph(AppScope::class)
@SingleIn(AppScope::class)
interface AppGraph : ViewModelGraph {

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides store: KeyValueStore): AppGraph
    }
}
