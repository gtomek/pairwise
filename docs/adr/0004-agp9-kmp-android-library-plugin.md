# ADR-0004: Use AGP 9's Kotlin Multiplatform Android library plugin

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-07-11
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The shared modules target Android as one of their Kotlin targets. Under AGP 8 and earlier, a KMP
module configured Android with `androidTarget()` and applied `com.android.library`. AGP 9 changes
both sides of that arrangement:

- the Android application plugin can no longer be applied to a multiplatform module, so the
  Android entry point must be a separate module;
- the supported way to give a KMP module an Android library variant is the
  `com.android.kotlin.multiplatform.library` plugin with an `androidLibrary { }` block.

The project needs more than a compile target from that block. `shared`, `shared:domain`, and
`shared:networking` enable Android resources; every shared module sets the JVM target to 21 and
configures host-test resources. A configuration that only produces a variant would not cover
those needs.

The project has used the plugin since the first commit (`17be154`, 2026-07-11), so the decision is
recorded retroactively.

## Decision

We will use `com.android.kotlin.multiplatform.library` for every shared KMP module and configure
Android through the `androidLibrary { }` DSL.

- `shared`, `shared:domain`, `shared:networking`, and `shared:persistence` apply the plugin.
- `androidApp` applies `com.android.application` and contains the Android entry point.
- `androidWidget` applies `com.android.library`, because it is an Android-only module with a
  manifest, a receiver, and a configuration activity.
- The plugin version is pinned in the version catalog as `androidMultiplatformLibrary`
  (`libs.plugins.androidMultiplatformLibrary`).

The `androidLibrary` block declares the namespace, `compileSdk`/`minSdk` from the catalog, JVM
21, Android resources where the module needs them, and host tests with resources where the module
has them.

## Considered alternatives

- **Continue with `androidTarget()` and `com.android.library`.** This was the previous path, but it
  is not the supported AGP 9 arrangement and it conflicts with the requirement to keep the app
  entry point separate.
- **Give each shared module a separate Android-only module.** This is the pre-AGP-9 way to keep an
  Android library variant. It doubles the module count and splits one logical module's source sets
  across two build files.
- **Stay on AGP 8.** It postpones the migration but also postpones Kotlin and Compose upgrades that
  depend on AGP 9. The project already uses Kotlin 2.4 and Compose Multiplatform 1.12, so staying
  behind would become increasingly expensive.
- **Use Amper instead of Gradle.** Amper's one-product-per-module model fits the structure, but it
  would replace the entire build system and the existing CI, version catalog, and detekt setup.

## Consequences

**Positive**

- The Android target is configured through the current, supported AGP 9 API.
- One module can hold common code and the Android variant without a second build file.
- Host tests and Android resources are declared in the same block as the target, which keeps the
  module's Android configuration in one place.
- The app/widget separation required by AGP 9 is explicit in `settings.gradle.kts`.

**Negative**

- The plugin is relatively new. Its DSL and behavior can change between AGP releases, and IDE
  support requires a recent Android Studio / Kotlin plugin.
- The plugin does not support everything the Android application plugin does, so Android-only
  features must live in `androidApp` or `androidWidget` rather than in a shared module.
- The build is pinned to an AGP version that moves quickly; upgrades need to be tested against
  all four platforms, not just Android.

**Neutral / follow-ups**

- `androidResources { enable = true }` and `withHostTest { isIncludeAndroidResources = true }` are
  currently set on modules that do not need them. That is configuration copied across modules,
  not a requirement of the plugin.
- When AGP changes the DSL again, update this record with a superseding ADR rather than editing
  this one.

## Confirmation

- `gradle/libs.versions.toml` declares `androidMultiplatformLibrary` as
  `com.android.kotlin.multiplatform.library` at the AGP version.
- `shared/build.gradle.kts` and the three shared submodule build files apply the alias and declare
  `androidLibrary { }`.
- `androidApp/build.gradle.kts` applies `androidApplication`; `androidWidget/build.gradle.kts`
  applies `androidLibrary`.
- CI builds the Android app and widget and runs the host tests.

## References

- [Recommended Kotlin Multiplatform project structure](https://kotlinlang.org/docs/multiplatform/multiplatform-project-recommended-structure.html)
- [A new default project structure for Kotlin Multiplatform](https://blog.jetbrains.com/kotlin/2026/05/new-kmp-default-structure/)
- [ADR-0002](0002-kotlin-multiplatform-shared-compose-ui.md),
  [ADR-0003](0003-shared-module-layout.md)
- `gradle/libs.versions.toml`, `shared/build.gradle.kts`, `androidApp/build.gradle.kts`
