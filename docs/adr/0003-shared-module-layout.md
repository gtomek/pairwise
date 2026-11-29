# ADR-0003: Split shared code into UI, domain, networking, and persistence modules

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-08-31
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The first shared module was a single KMP module. As the app grew, that module accumulated four
different kinds of code: Compose screens and view models, pure rate calculations, Ktor clients and
DTOs, and platform storage abstractions. They have different dependency needs and different
testing stories:

- domain rules can be tested with plain Kotlin and should not depend on Compose or Ktor,
- networking needs Ktor and serialization but not the UI,
- persistence needs platform APIs but not networking,
- the UI needs everything and is the only layer that should depend on Compose.

The Android widget also needs rate access without becoming part of the app module. On iOS, the
WidgetKit extension must load a rate without linking the Compose framework, because an extension
has a tight memory budget and no reason to carry the UI.

Domain and networking were split out on 2026-08-31; persistence followed with pair persistence on
2026-11-12. This record describes the resulting layout rather than the date of each individual
split.

AGP 9 adds a separate constraint: the Android application entry point cannot live in the
multiplatform module, so the application module is separate regardless of how the shared code is
split.

## Decision

We will keep four shared modules with explicit dependency directions:

| Module | Responsibility | Internal dependencies |
|---|---|---|
| `shared` | Compose UI, theme, view models, formatting, composition root | `shared:domain`, `shared:networking`, `shared:persistence` |
| `shared:domain` | Models, board builder, chart windows, statistics, repository contract | Kotlin and kotlinx-datetime only |
| `shared:networking` | Ktor client, API, DTOs, repository implementation, `WidgetRates` facade | `shared:domain` |
| `shared:persistence` | `KeyValueStore`, `PairPreferences`, platform stores | `shared:domain` |

`androidWidget` is a separate Android library that depends on `shared` and `shared:networking`. It
owns the Glance UI, the receiver, the configuration activity, WorkManager, Android widget
preferences, and the snapshot cache. The iOS widget extension links only the `Networking`
framework, not `Shared`.

Feature modules are intentionally not introduced yet. The app has two screens and one sheet; a
feature module per screen would add ceremony without a boundary that needs enforcing. The
domain/networking/persistence split is the part that has a real reason to exist.

## Considered alternatives

- **Keep one `shared` module.** Simpler Gradle configuration, but it lets Compose leak into domain
  tests, lets Ktor leak into the UI, and forces the iOS widget to link Compose or duplicate
  networking in Swift.
- **Create feature modules per screen.** More scalable for a large app, but the screens share one
  small design system and one repository. The extra modules would mostly re-export the same
  dependencies.
- **Split `sharedLogic` and `sharedUI` without further layers.** This is the JetBrains
  recommendation when some platforms use native UI. Pairwise uses Compose on every platform, so
  the split would create a UI module and a logic module that immediately needs its own
  domain/networking split to stay clean.
- **Put persistence inside the UI module.** Convenient, but the widget modules and the graph
  factory both need storage concepts, and the UI module should not be the owner of platform
  preferences.
- **Put the Android widget inside `androidApp`.** It would make the widget's manifest, receiver,
  and WorkManager configuration part of the app module and prevent the app from depending on a
  narrow refresh API. The separate module keeps the app's dependency on the widget to one public
  object.

## Consequences

**Positive**

- Domain rules are pure Kotlin and can be tested without Compose, Ktor, or Android.
- Networking can be consumed by the iOS widget without pulling in the UI framework.
- Persistence has one small contract and four trivial implementations.
- Dependency direction is visible in the build files and easy to review.
- The app module depends on the widget through `WidgetRefreshScheduler` and `WidgetDeepLink`, not
  on its internals.

**Negative**

- More Gradle modules, more build files, and more source-set declarations to maintain.
- Each KMP module declares its own iOS targets and framework configuration, which increases
  Kotlin/Native build work. Two of those framework declarations are currently unused (see
  [ADR-0015](0015-separate-ios-networking-framework.md)).
- The `api`/`implementation` split needs care: `shared` exposes `shared:persistence` as `api`
  because `AppGraph.Factory` takes a `KeyValueStore`, and `shared:networking` exposes Ktor as
  `api` because its public types mention the client.
- The UI module is still a single module and will need feature extraction if it grows much
  further.

**Neutral / follow-ups**

- Remove the unused `Domain` and `Persistence` framework blocks as build hygiene; they are not
  part of the architectural boundary.
- If the UI gains more screens, introduce feature modules under `shared` rather than growing
  `shared` indefinitely.

## Confirmation

- `shared:domain` has no Compose, Ktor, Android, or persistence dependencies.
- `shared:networking` depends only on `shared:domain` plus Ktor and serialization.
- `androidWidget` imports `WidgetRates`/`WidgetRefreshScheduler` rather than app internals.
- The iOS extension imports `Networking`, not `Shared`.
- Module dependencies are declared in the four `build.gradle.kts` files under `shared/` and in
  `androidWidget/build.gradle.kts`.

## References

- [Recommended Kotlin Multiplatform project structure](https://kotlinlang.org/docs/multiplatform/multiplatform-project-recommended-structure.html)
- [ADR-0002](0002-kotlin-multiplatform-shared-compose-ui.md),
  [ADR-0004](0004-agp9-kmp-android-library-plugin.md),
  [ADR-0006](0006-key-value-storage-boundary.md),
  [ADR-0014](0014-widgets-as-separate-platform-surfaces.md),
  [ADR-0015](0015-separate-ios-networking-framework.md)
- `settings.gradle.kts`, `shared/*/build.gradle.kts`, `androidWidget/build.gradle.kts`
