# ADR-0015: Build a separate static `Networking` framework for the iOS widget

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-13
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The iOS app consumes the `Shared` Kotlin framework, which contains the Compose UI, the view models,
the graph, and statically links `domain`, `networking`, and `persistence` plus Ktor and Compose.

The WidgetKit extension needs one thing from Kotlin: `WidgetRates.snapshot`, which fetches a pair
and returns a snapshot. It does not need Compose, the app graph, or the UI. Linking `Shared` into
the extension would pull all of that into a memory-constrained process and blur the boundary
between the app and the extension.

JetBrains' guidance prefers a single umbrella framework when an iOS app consumes several shared
modules, because separate frameworks duplicate dependencies and can create incompatible copies of
the same Kotlin runtime. The guidance assumes the frameworks are loaded into the same app; here the
second framework is consumed by a separate extension process.

## Decision

We will build and link two static Kotlin frameworks:

- `Shared` for the app, built with `:shared:embedAndSignAppleFrameworkForXcode` and imported by
  `ContentView.swift`.
- `Networking` for the widget extension, built with
  `:shared:networking:link<Configuration>Framework<IosArm64|IosSimulatorArm64>` and imported by
  `WidgetRateClient.swift`.

Both frameworks use `isStatic = true`. The Xcode project has a build phase for each one and adds
the corresponding `build/bin` directory to `FRAMEWORK_SEARCH_PATHS`; the extension links
`-framework Networking`.

`WidgetRates` is the public facade the extension sees. It exposes a callback-shaped API that Swift
can bridge to async, and it does not expose the repository, DTOs, or Compose types.

The extension does not use an umbrella framework and does not use an App Group.

## Considered alternatives

- **Link `Shared` into the extension.** Simplest Xcode configuration, but it carries Compose, the
  app graph, and the UI into the extension. The memory and startup cost is unnecessary.
- **Create a Compose-free umbrella module (`sharedWidget` or `sharedLogic`) that exports one
  framework.** This is the closest match to JetBrains' umbrella guidance and would remove the
  second framework while keeping Compose out. It adds a module whose only job is to re-export three
  others, and it is not worth it while the extension needs a single facade.
- **Duplicate the networking call in Swift.** Avoids a second Kotlin framework but reimplements
  URLSession handling, JSON decoding, the rate window, and the delta calculation. The widget and
  app would drift.
- **Use CocoaPods or SPM for the shared code.** Neither is needed; the Xcode build phase invokes
  Gradle directly, and the frameworks are local build products.
- **One framework for both app and extension via a shared scheme.** The framework would still
  contain Compose unless the UI is split out, which is the umbrella option above.

## Consequences

**Positive**

- The extension links only the `Networking` framework (which statically includes domain, coroutines,
  Ktor, and Metro), not Compose or the app graph.
- The app keeps a single `Shared` framework and does not need to know how the widget is built.
- `WidgetRates` is a small, stable Swift-facing API.
- The framework split makes the app/extension dependency boundary explicit.

**Negative**

- Kotlin/Native compiles `domain` and `networking` twice: once into `Shared`, once into
  `Networking`. That duplicates code in the app and extension binaries and adds a link step.
- The Xcode project has two Gradle build phases and two sets of framework search paths, which is
  more configuration to keep correct across configurations and architectures.
- If the app and extension ever loaded both frameworks in the same process, the duplicate Kotlin
  runtime would be a real problem. They are separate processes today, but the constraint should be
  remembered.
- `shared:domain` and `shared:persistence` also declare iOS frameworks that nothing links, adding
  build work for no consumer.

**Neutral / follow-ups**

- Remove the unused `Domain` and `Persistence` framework blocks as build hygiene.
- Revisit the umbrella option if the extension needs more than `WidgetRates`, because at that point
  the `sharedWidget` module would start to pay for itself.

## Confirmation

- `shared/build.gradle.kts` declares the `Shared` framework; `shared/networking/build.gradle.kts`
  declares `Networking`.
- `iosApp/iosApp.xcodeproj/project.pbxproj` contains the two Gradle build phases, the framework
  search paths, and `-framework Networking` in the extension target.
- `WidgetRateClient.swift` imports `Networking`; `ContentView.swift` imports `Shared`.
- The extension does not import Compose.

## References

- [Choosing a configuration for a KMP project — umbrella frameworks](https://kotlinlang.org/docs/multiplatform/multiplatform-project-configuration.html)
- [ADR-0003](0003-shared-module-layout.md),
  [ADR-0014](0014-widgets-as-separate-platform-surfaces.md)
- `shared/build.gradle.kts`, `shared/networking/build.gradle.kts`
- `iosApp/iosApp.xcodeproj/project.pbxproj`
- `iosApp/PairwiseWidget/WidgetRateClient.swift`
