# ADR-0009: Use shared ViewModels with immutable `StateFlow` UI state

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-06
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The shared Compose UI needs state that survives configuration changes on Android and window
resizes on desktop, and it needs a place to run request work that is cancelled when the screen is
gone. The two destinations have different shapes:

- the rates board has three meaningful modes (loading, error, data) and a refresh that keeps the
  current data visible,
- the detail screen has a pair, a selected chart period, a latest rate, a series, statistics, a
  converter amount, and a table toggle, with independent load statuses.

Putting that state directly in composables would make it hard to test and would duplicate the
lifecycle rules in every screen. A full MVI/Redux library would add concepts the app does not
need. The project already uses AndroidX Lifecycle on Android, and the JetBrains multiplatform
artifacts make `ViewModel` and `viewModelScope` available in common code.

## Decision

We will use `androidx.lifecycle.ViewModel` in `commonMain`, expose state as
`StateFlow<UiState>`, and keep screens stateless.

- `ExchangeRatesViewModel` exposes `StateFlow<ExchangeRatesUiState>`, where the state is a sealed
  interface with `Loading`, `Error`, and `Data`. The type is the source of truth: rates exist only
  in `Data`, so there is no legal "loading plus stale rates plus error" combination.
- `RateDetailViewModel` exposes `StateFlow<RateDetailUiState>`, a data class with `DetailLoad`
  statuses for the latest rate and the series.
- UI state types are annotated `@Immutable` and contain only immutable values.
- View models are constructed by Metro and resolved in Compose with `metroViewModel()`.
- Screens collect with `collectAsStateWithLifecycle()` and receive plain state, callbacks, and
  preview data. The stateless screen functions are what the Compose UI tests and previews drive.
- Transient navigation state (route, sheet visibility) stays in `rememberSaveable` in `App.kt`,
  not in a view model, because it is UI state rather than screen data.

## Considered alternatives

- **Compose-only state holders (`remember` + `rememberCoroutineScope`).** Fine for small screens,
  but the state would be lost on configuration change and the request logic would be harder to
  unit test without a composition.
- **A presenter/controller with a custom lifecycle.** More control, but it reimplements what
  `ViewModel` and `viewModelScope` already provide and still needs a platform lifecycle bridge.
- **moko-mvvm or another KMP view-model library.** Similar surface with an extra dependency and a
  different lifecycle model. The AndroidX artifacts are already used by Compose and are the path
  JetBrains supports.
- **Voyager or Decompose.** These bundle navigation and screen models. The app has two destinations
  and does not need a navigation framework (see [ADR-0010](0010-hand-rolled-navigation.md)).
- **A full MVI library (Orbit, Mavericks, etc.).** The app has two destinations and one sheet,
  with simple request flows; intents, reducers, and effects would be ceremony.

## Consequences

**Positive**

- Request work is scoped to `viewModelScope` and cancelled when the screen is cleared.
- State survives Android configuration changes.
- State transitions are testable without a Compose runtime; the view-model tests use
  `kotlinx-coroutines-test`.
- The sealed state makes impossible combinations unrepresentable and keeps the screen's `when`
  exhaustive.
- The same view models run on all four platforms, so behavior is consistent.

**Negative**

- `shared` depends on the JetBrains AndroidX Lifecycle artifacts, which are not part of the Kotlin
  standard library and follow their own release cadence.
- `ViewModel` retention semantics are not identical on every platform. On Android it is tied to
  the activity/fragment store; on desktop and web it is tied to the composition's store. The app
  avoids relying on retention beyond the screen lifetime.
- The app does not use `SavedStateHandle`, so process death loses in-memory screen state and the
  screen reloads on restore.
- Sealed state plus copy helpers produce some boilerplate (`startLoading`, `withCurrencies`,
  `withPair`).

**Neutral / follow-ups**

- If the app needs to restore a detail screen after process death, add `SavedStateHandle` or move
  the route into a saved-state-aware holder. That would be a new decision.
- If a third screen appears, keep the same state-per-screen pattern rather than introducing a
  global app state object.

## Confirmation

- `ExchangeRatesViewModelTest` and `RateDetailViewModelTest` cover the state transitions.
- `ExchangeRatesUiState` is a sealed interface; `RateDetailUiState` is a data class with
  `DetailLoad`.
- `App.kt` collects with `collectAsStateWithLifecycle` and calls `metroViewModel()`.
- `AppNavigationTest`, `ExchangeRatesScreenTest`, `RateDetailScreenTest`, and
  `PairSheetContentTest` drive the stateless screens.

## References

- [ADR-0005](0005-metro-compile-time-di.md),
  [ADR-0010](0010-hand-rolled-navigation.md)
- `ExchangeRatesViewModel.kt`, `RateDetailViewModel.kt`, `ExchangeRatesUiState.kt`,
  `RateDetailUiState.kt`
- `shared/src/commonTest/kotlin/uk/org/tomek/pairwise/ui/`
