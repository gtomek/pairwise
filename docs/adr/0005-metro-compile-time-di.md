# ADR-0005: Use Metro for compile-time dependency injection

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-11
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The app needs dependency injection across four platforms. The graph has to provide the repository,
the HTTP client, the preference facade, and the screen view models, and it has to accept one
platform-owned value: the `KeyValueStore`. The UI resolves view models from Compose, Android
resolves the graph from `Application`, and iOS/desktop/web construct it at their entry points.

The first implementation used Koin. Koin is pleasant to set up and works on KMP, but its graph is
resolved at runtime: a missing binding or a wrong scope fails when the screen is first opened, not
when the project is compiled. It also relies on a service-locator-style API, which makes it easy
for code to reach into the global graph instead of receiving dependencies through constructors.

The Koin setup predates this directory and was never recorded as an ADR, so there is no record to
supersede.

The project values fast feedback and has no need for runtime module swapping. A compile-time graph
is a better fit: if a binding is missing, the build should fail.

## Decision

We will use Metro (`dev.zacsweers.metro`) for compile-time dependency injection.

- The app has one graph, `AppGraph`, declared in `shared/commonMain` with
  `@DependencyGraph(AppScope::class)` and `@SingleIn(AppScope::class)`.
- `AppGraph` extends `ViewModelGraph`, so Metro generates the view-model provider map.
- The graph declares a `@DependencyGraph.Factory` that takes `@Provides store: KeyValueStore`.
  This is the only platform value the graph cannot construct itself.
- Bindings are contributed with `@Inject`, `@ContributesBinding`, and `@ContributesIntoMap` plus
  `@ViewModelKey`.
- `PairwiseViewModelFactory` contributes Metro's `MetroViewModelFactory`; `App` provides it through
  `LocalMetroViewModelFactory`, and screens call `metroViewModel()`.
- The graph is built once per process: in `PairwiseApplication` on Android, at `main` on desktop and
  web, and lazily in `MainViewController` on iOS.

There is no service locator, no global mutable container, and no per-platform graph.

## Considered alternatives

- **Keep Koin.** It works on KMP and has a large community, but runtime resolution moves binding
  errors from the compiler to the first navigation. The global `get()` API also encourages
  reaching for dependencies instead of passing them.
- **Use Hilt.** Hilt is the standard Android answer, but it is Android-only and depends on KSP and
  the Android build. It cannot own the common graph for iOS, desktop, and web.
- **Use kotlin-inject.** A solid compile-time KMP option. Metro was chosen for its ViewModel
  integration (`metrox-viewmodel`), its scope model, and its graph diagnostics.
- **Use manual constructor injection.** Viable for a small app, but the graph would be assembled
  by hand in four entry points, and adding a dependency would touch every construction site. It
  also makes it harder to keep one graph as the composition root.
- **Use Kodein or another runtime container.** Same objection as Koin: runtime resolution and a
  service-locator surface.

## Consequences

**Positive**

- Missing bindings, duplicate bindings, and scope mistakes fail the build.
- No reflection and no runtime graph traversal, which matters on iOS and in the browser.
- Constructor injection is the default, so dependencies stay visible in signatures.
- One graph is shared by all platforms; the only platform input is the storage implementation.
- `metrox-viewmodel` removes the need to hand-write a view-model factory for each screen.

**Negative**

- Metro is younger than Koin or Hilt. Its API can change, and the generated code and diagnostics
  take some getting used to.
- Compile-time generation adds build work and makes the build configuration part of the graph's
  contract.
- The project depends on `metro-runtime`, `metro-viewmodel`, and `metro-viewmodel-compose`, and
  `shared` exposes the first two as `api` because they appear in public graph types.
- Adding a new platform still requires constructing the graph and supplying a `KeyValueStore`.

**Neutral / follow-ups**

- The Koin dependency was removed in commit `b3ab86e`. The graph test (`AppGraphTest`) is the
  smallest guard that the generated factory still works.
- If the graph grows scopes beyond `AppScope`, revisit the scope boundaries and record the new
  model in a superseding ADR.

## Confirmation

- `shared/src/commonMain/kotlin/uk/org/tomek/pairwise/di/AppGraph.kt` declares the graph and its
  factory.
- `PairwiseViewModelFactory` contributes the view-model factory; `App.kt` installs it in
  `LocalMetroViewModelFactory`.
- `AppGraphTest` builds the graph with `InMemoryKeyValueStore` and asserts that the view-model
  factory exists.
- The `metro` Gradle plugin is applied in `shared`, `shared:networking`, `shared:persistence`, and
  the platform application modules that construct the graph.

## References

- [Metro](https://github.com/ZacSweers/metro)
- Commit `b3ab86e` — migrate dependency injection from Koin to Metro
- [ADR-0006](0006-key-value-storage-boundary.md),
  [ADR-0009](0009-shared-viewmodels-immutable-state.md)
- `AppGraph.kt`, `PairwiseViewModelFactory.kt`, `AppGraphTest.kt`
