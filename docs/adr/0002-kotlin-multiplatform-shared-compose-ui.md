# ADR-0002: Build one KMP app with a shared Compose Multiplatform UI

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-07-11
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

Pairwise targets Android, iOS, desktop (JVM), and the browser. The app is small but not trivial:
a rates board, a detail screen with an interactive chart and converter, a currency-pair sheet, and
home-screen widgets. The same domain rules and the same network data feed every platform, and the
project is maintained by one developer.

Four independent UIs would multiply the work for every screen, every bug fix, and every
translation. The platforms also differ in ways that matter: Android and iOS need native widget
surfaces and platform storage, the browser needs a web-compatible networking engine, and the
desktop app needs a real window with a minimum size. None of those differences require a separate
UI implementation for the screens themselves.

Compose Multiplatform 1.12.2 supports the four targets, including iOS through a
`ComposeUIViewController` and the browser through `ComposeViewport`. The project already depends
on Kotlin, coroutines, and kotlinx-datetime, so the language and toolchain are shared regardless
of the UI choice.

The decision dates from the initial scaffold (`17be154`, 2026-07-11) and is recorded
retroactively.

## Decision

We will build one Kotlin Multiplatform application with a shared Compose Multiplatform UI.

The shared module owns the screens, theme, view models, formatting, and composition root. Each
platform has a thin host that does only what the platform requires:

- `androidApp` creates the graph in `Application`, hosts `App` in a `ComponentActivity`, and
  forwards widget launch extras.
- `iosApp` is a SwiftUI shell around `MainViewController`.
- `desktopApp` creates the graph, opens a `Window`, and calls `App`.
- `webApp` creates the graph and mounts `App` in a `ComposeViewport`.

Platform-specific capabilities stay at the edges: storage implementations, HTTP engines, the
Android back handler, the Android widget, and the WidgetKit extension. Widgets are native
surfaces and are not rendered with the shared Compose UI.

## Considered alternatives

- **Native UI per platform with shared business logic.** This is the standard KMP "shared logic,
  native UI" arrangement. It gives the best platform feel and the smallest UI risk on iOS, but it
  triples the screen work, splits the design system, and makes the chart and converter
  platform-specific. For a one-person project it would slow every UI change by a factor of three.
- **Flutter or React Native.** Both share UI across platforms, but they introduce a second
  language/runtime and abandon the Kotlin domain and networking code already in place. The web
  target would also be a different runtime rather than the same Kotlin code.
- **Separate codebases per platform.** The most platform-native option and the most expensive. It
  repeats the domain and networking logic four times and makes consistency a manual process.
- **Compose on Android and desktop, SwiftUI on iOS, and a separate web UI.** This avoids the
  newest Compose iOS surface but gives up the single UI that is the main reason for the project's
  structure. It also means the chart, sheet, and detail screen exist twice.
- **Compose on Android and desktop only, with no iOS or web app.** Smaller scope, but it removes
  two of the four platforms the product is meant to demonstrate.

## Consequences

**Positive**

- One implementation of each screen, one theme, one shared UI test suite (JVM), and one place to
  fix a layout bug.
- The design system (`PairwiseTheme`, colors, type, icons) is shared, so the platforms look the
  same and stay in step.
- Domain rules and formatting are reused, including the locale-aware number and date formatting.
- The platform hosts stay small enough to audit in one sitting.

**Negative**

- The iOS app uses Compose-rendered UI rather than native UIKit/SwiftUI controls. It does not
  automatically inherit every platform interaction or accessibility behavior.
- The team depends on Compose Multiplatform's iOS and web maturity, including its release cadence
  and its rendering differences from Android.
- The web build is a Wasm/JS bundle rather than a normal DOM application, with a larger initial
  download and different startup characteristics.
- Platform-specific UI work still has to be written natively (widgets, host chrome, deep-link
  handling).

**Neutral / follow-ups**

- Platform integrations remain native by design; "shared UI" does not mean "no platform code".
- The iOS host deliberately keeps a SwiftUI shell so future native surfaces can be added without
  rewriting the app.
- If iOS platform fidelity becomes a requirement, the [sharedLogic/sharedUI split](https://kotlinlang.org/docs/multiplatform/multiplatform-project-recommended-structure.html)
  is the migration path; the current module boundaries already point in that direction.

## Confirmation

- `shared/src/commonMain/kotlin/uk/org/tomek/pairwise/App.kt` is the single composition root.
- `androidApp`, `desktopApp`, `webApp`, and `iosApp` contain only host wiring.
- The same screens are exercised by the JVM Compose UI tests in `shared/src/jvmTest`.
- The README platform table describes the four targets and their host-specific pieces.

## References

- [Recommended Kotlin Multiplatform project structure](https://kotlinlang.org/docs/multiplatform/multiplatform-project-recommended-structure.html)
- [A new default project structure for Kotlin Multiplatform](https://blog.jetbrains.com/kotlin/2026/05/new-kmp-default-structure/)
- [ADR-0003](0003-shared-module-layout.md), [ADR-0014](0014-widgets-as-separate-platform-surfaces.md)
- `settings.gradle.kts`, `shared/build.gradle.kts`, `App.kt`
