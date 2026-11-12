package uk.org.tomek.pairwise.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metrox.viewmodel.ViewModelGraph

/**
 * The app's dependency graph.
 *
 * Every binding is common, so a single graph is declared here rather than one variant per
 * platform. If a platform-specific binding is ever needed, split this into an un-annotated
 * `AppGraph` plus `@DependencyGraph` subtypes in the platform source sets.
 */
@DependencyGraph(AppScope::class)
@SingleIn(AppScope::class)
interface AppGraph : ViewModelGraph
