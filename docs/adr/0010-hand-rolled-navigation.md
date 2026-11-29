# ADR-0010: Hand-roll navigation and back handling

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-13
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The app has two destinations and one overlay:

- the rates board is the root,
- tapping a row opens the detail screen for a pair,
- the pair picker is a bottom sheet over either destination,
- a widget tap can open the app directly on a pair, optionally on the detail screen.

Android supplies a system back gesture. Desktop and web have no system back gesture but do have a
keyboard, and the design expects Escape to close the top overlay. iOS has no system back
affordance for a Compose-rendered screen; the in-app back button is the only way back.

The sheet and `PlatformBackHandler` landed in `38e666a` (2026-11-08); the `AppRoute` enum and
saveable-state holder landed with the detail screen in `a5c749b` (2026-11-13).

The project could adopt Navigation 3, Voyager, Decompose, or AndroidX Navigation. Those libraries
provide graphs, deep links, saved back stacks, and scene support. They also add a dependency and a
programming model that the app does not otherwise need. With two destinations, the navigation
state is small enough to keep in `App.kt`.

## Decision

We will hand-roll navigation in the shared composition root.

- `AppRoute` is a private enum with `Rates` and `Detail`.
- The active route name is stored in `rememberSaveable`, so it survives configuration changes and
  process recreation on Android. The sheet visibility is a separate `rememberSaveable` boolean.
- A `rememberSaveableStateHolder` wraps each destination in a `SaveableStateProvider` keyed by the
  route name, so the rates board keeps its search query and scroll position while the detail
  screen is open.
- `PlatformBackHandler` is an `expect` composable. Android delegates to `BackHandler`; iOS, JVM,
  JS, and Wasm are no-ops.
- Desktop and web handle Escape with a root `FocusRequester`, a `focusable` modifier, and
  `onPreviewKeyEvent`; the same handler closes the sheet first and then the detail screen.
- Widget launches pass `initialPair`, `initialPairToken`, and `initialOpenDetail` into `App`. The
  token lets a repeated tap select the same pair again.
- The detail screen has an explicit back arrow. That is the iOS back path.

## Considered alternatives

- **Navigation 3.** The current AndroidX direction for Compose navigation, with scenes for
  multi-pane and dialog content. It is a good fit for a larger app, but it is a new API surface and
  the app has one destination transition.
- **Voyager.** KMP-friendly and popular, with screen models and transitions. It would replace the
  hand-rolled route state and the saveable-state holder, but it also brings a second lifecycle
  model alongside the view models.
- **Decompose.** Component-based navigation with strong lifecycle and back handling. It is more
  machinery than two screens justify.
- **AndroidX Navigation Compose.** Mature on Android, but the KMP story and the desktop/web back
  behavior would still need work, and the app would gain a dependency for one transition.
- **No navigation at all (single screen).** Would remove the detail screen, which is a core
  feature.

## Consequences

**Positive**

- No navigation dependency, no graph DSL, and no route serialization.
- The entire navigation model is visible in `App.kt`.
- Saveable state keeps the board's search and scroll position across the detail transition.
- Escape and Android back share one `closeOverlay` function, so the two paths cannot diverge.

**Negative**

- iOS has no system back gesture or back button. The detail screen relies on the in-app arrow.
- There is no predictive back animation on Android.
- The web app has no URL routing: the browser back button and deep links to a pair are not
  supported.
- There is no deep-link graph. Widget launches are a bespoke parameter path on Android and a
  `pairwise://` URL handled by the SwiftUI host on iOS.
- The saveable-state holder only covers the two known routes. A third destination or a nested flow
  would require more manual state and likely a real navigation library.

**Neutral / follow-ups**

- Revisit when a third destination, nested navigation, web URL routing, or predictive back becomes
  a requirement. Navigation 3 scenes are the first candidate at that point.
- If iOS back gestures become important, a native gesture recognizer in the SwiftUI host or a
  navigation library with an iOS back implementation would be needed.

## Confirmation

- `App.kt` contains the route enum, the saveable state, the back handler, and the Escape handler.
- `PlatformBackHandler.android.kt` delegates to `BackHandler`; the other actuals are no-ops.
- `AppNavigationTest` covers opening the detail screen and returning to the board.
- The README documents that `Esc` closes the detail screen or the pair sheet on desktop.

## References

- [ADR-0002](0002-kotlin-multiplatform-shared-compose-ui.md),
  [ADR-0009](0009-shared-viewmodels-immutable-state.md),
  [ADR-0011](0011-local-adaptive-width-classes.md)
- `shared/src/commonMain/kotlin/uk/org/tomek/pairwise/App.kt`
- `shared/src/*/kotlin/uk/org/tomek/pairwise/ui/PlatformBackHandler.*.kt`
- `shared/src/jvmTest/kotlin/uk/org/tomek/pairwise/AppNavigationTest.kt`
