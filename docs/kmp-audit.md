# KMP best-practice review

- **Date:** 2026-11-29
- **Revised:** 2026-12-15 (eighth pass: aligned deep links across the Android and iOS hosts)
- **Scope:** the Kotlin Multiplatform structure, platform boundaries, and delivery choices in
  this repository, compared with current Kotlin and JetBrains guidance.
- **Out of scope:** UI design quality, API choice, product scope, and line-level code review.

This is a point-in-time review, not a living checklist. It records where the project follows
KMP guidance, where it deliberately trades something away, and where a follow-up is warranted.
Each finding points at the ADR that owns the decision.

## Summary

The project is in good shape structurally. It already follows the module layout that JetBrains
made the default for new KMP projects in 2026: a `shared` library plus one application module
per platform, with shared business logic split into separate modules. The Android KMP library
plugin is the current AGP 9 path, platform services use interfaces and DI rather than
`expect`/`actual` classes, and the iOS widget is kept off the Compose framework.

The findings below are mostly trade-offs that should be explicit rather than violations. The
remaining item worth fixing independently of this documentation is the network-dependent
instrumentation test.

This revision fixed the findings it could address directly: all shared-module test targets run in
CI, the deployed browser package now selects Wasm or JS automatically, unused iOS frameworks are
gone, browser-storage fallback semantics are shared and tested, `SharedPreferencesStore` has
Android host coverage, version parity is enforced, tagged commits produce signed releases with a
durable key, and the repository carries F-Droid listing metadata. The F-Droid recipe now publishes
the upstream-signed APK after verifying a reproducible build.

## Method and sources

The review compared build files, module boundaries, entry points, and the iOS Xcode project
against:

- [Recommended Kotlin Multiplatform project structure](https://kotlinlang.org/docs/multiplatform/multiplatform-project-recommended-structure.html)
- [Choosing a configuration for a KMP project](https://kotlinlang.org/docs/multiplatform/multiplatform-project-configuration.html)
  (single vs. several shared modules, umbrella frameworks)
- [Expected and actual declarations](https://kotlinlang.org/docs/multiplatform-expect-actual.html)
  (interfaces and DI over `expect`/`actual` classes)
- [A new default project structure for Kotlin Multiplatform](https://blog.jetbrains.com/kotlin/2026/05/new-kmp-default-structure/)
  (JetBrains, May 2026)
- The ADR sources listed in [`adr/README.md`](adr/README.md) for the record format itself.

## Verdicts

| Area | Verdict | Note |
|---|---|---|
| Project and module structure | ✅ Aligned | `shared` library plus per-platform application modules; matches the 2026 default |
| Android KMP plugin | ✅ Aligned | `com.android.kotlin.multiplatform.library`, not legacy `androidTarget()` |
| Platform abstractions | ✅ Aligned | Interfaces plus DI; `expect`/`actual` is limited to two small boundaries |
| Host thinness | ✅ Aligned | Application modules contain entry points, graph construction, and platform storage only |
| iOS framework strategy | ⚠️ Trade-off | `Shared` and `Networking` are separate frameworks with overlapping Kotlin dependencies |
| Unused iOS frameworks | ✅ Aligned | Only `Shared` and `Networking` declare frameworks; nothing else produces an unused artifact |
| Configuration seam | ⚠️ Trade-off | The API base URL is a default constructor argument in common code |
| Navigation | ⚠️ Trade-off | Hand-rolled; no iOS back gesture, URL routing, or Navigation 3 scenes |
| Adaptive layout | ⚠️ Trade-off | Custom width classes instead of `material3.adaptive`; one `BoxWithConstraints` |
| Versioning | ✅ Aligned | `verifyVersion` checks semantic syntax, Android/iOS parity, and the build-number range |
| Offline behavior | ⚠️ Trade-off | No app-level cache; only the pair and widget snapshots persist |
| Test coverage shape | ⚠️ Trade-off | Strong JVM coverage; Android host tests now cover the platform store; instrumentation depends on the real network |
| CI test coverage | ✅ Aligned | Every shared module runs on JVM, Android host, JS, Wasm, and the iOS simulator; desktop and Android release builds are checked |
| Release artifacts | ⚠️ Trade-off | Durable release key; F-Droid publishes the upstream-signed APK after verified reproducible builds |
| Build hygiene | ⚠️ Trade-off | Android resources/host-test setup in pure modules; no declared Java toolchain; Material 3 pinned to a pre-release |
| Web delivery | ✅ Aligned | The deployed compatibility package selects Wasm or JS automatically |
| Widget configuration | ⚠️ Trade-off | A curated 33-currency list with bundled flags, separate from the service catalogue |
| Static-analysis debt | ⚠️ Trade-off | Four findings are accepted in the `shared` detekt baseline |
| Documentation consistency | ✅ Aligned | README matches the ADRs; the web deploy source and Android host-test wording were corrected in `13a5b26` and `d48bb25` |
| Deep-link parity | ✅ Aligned | Both platforms register the same `pairwise://` scheme and parse it with one shared contract |
| Localization | ✅ Aligned | Compose resources, typed accessors, and a parity test |
| Dependency injection | ✅ Aligned | Compile-time Metro graph with no service locator |
| Networking engines | ✅ Aligned | Correct engine per target; the fetch engine is used for both web targets |
| Widget boundary | ✅ Aligned | Native widget surfaces over a Compose-free `WidgetRates` facade |

## Detailed findings

### 1. Project and module structure — aligned

`settings.gradle.kts` includes `androidApp`, `androidWidget`, `desktopApp`, `shared`,
`shared:domain`, `shared:networking`, `shared:persistence`, and `webApp`. The iOS application is
an Xcode project that consumes the `Shared` framework.

This matches the recommended arrangement:

- `shared` is a KMP library with the Compose UI, view models, and composition root.
- Each runnable application lives in its own module.
- Business logic, networking, and persistence are separate shared modules with narrower
  dependency lists than the UI module.

AGP 9 no longer supports applying the Android application plugin to a multiplatform module, so
the separate `androidApp` is mandatory as well as advisable. The layout is already compliant.

**ADR:** [0002](adr/0002-kotlin-multiplatform-shared-compose-ui.md),
[0003](adr/0003-shared-module-layout.md).

### 2. Android KMP plugin — aligned

The shared modules use `alias(libs.plugins.androidMultiplatformLibrary)`, which resolves to
`com.android.kotlin.multiplatform.library`, and configure an `androidLibrary { }` block. This is
the current AGP 9 path for an Android target inside a KMP module. `androidApp` uses
`com.android.application`; `androidWidget` uses `com.android.library` because it is an
Android-only module with a manifest, a receiver, and Glance.

No module applies the legacy `androidTarget()` API. There is no `com.android.application` plugin
inside a KMP module.

**ADR:** [0004](adr/0004-agp9-kmp-android-library-plugin.md).

### 3. Platform abstractions — aligned

The Kotlin documentation recommends interfaces and DI over `expect`/`actual` classes for
anything larger than a small function. The project does this:

- `KeyValueStore` is a three-method interface in `shared:persistence/commonMain`; each platform
  supplies an implementation (`SharedPreferencesStore`, `UserDefaultsStore`,
  `JavaPreferencesStore`, `LocalStorageStore`) at its entry point.
- The graph factory takes the store as a parameter, so the graph itself is common code.
- The project has exactly two `expect` declarations: `platformHttpClientEngine()`, a factory
  function, and `PlatformBackHandler`, a composable. Neither is an `expect class`; both are small
  boundaries where the platform genuinely differs.

This keeps common code free of platform types and makes the store fakeable in tests
(`InMemoryKeyValueStore`).

**ADR:** [0006](adr/0006-key-value-storage-boundary.md),
[0007](adr/0007-ktor-networking-and-typed-errors.md).

### 4. Host thinness — aligned

`androidApp` contains `MainActivity`, `PairwiseApplication`, the manifest, resources, and the
graph construction. `desktopApp` contains a `main` function and the window. `webApp` contains a
`main` function and `ComposeViewport`. The iOS host is a small SwiftUI shell around
`MainViewController`.

No business rules or networking live in the hosts. The Android widget is a platform surface with
its own module rather than code in the app module.

**ADR:** [0002](adr/0002-kotlin-multiplatform-shared-compose-ui.md),
[0014](adr/0014-widgets-as-separate-platform-surfaces.md).

### 5. iOS framework strategy — trade-off

The Xcode project links two Kotlin frameworks:

- `Shared` for the app, built with `:shared:embedAndSignAppleFrameworkForXcode`.
- `Networking` for the WidgetKit extension, built with
  `:shared:networking:link<Configuration>Framework<IosArm64|IosSimulatorArm64>`.

`Shared` statically includes `shared:domain`, `shared:networking`, and `shared:persistence`, so
`domain` and Ktor are compiled into both `Shared` and `Networking`. JetBrains' guidance prefers
one umbrella framework when several shared modules are exposed to iOS, because separate
frameworks duplicate dependencies, inflate the app, and can produce incompatible structures when
the same dependency is loaded twice.

The split here is deliberate: the widget extension must not link Compose or the app graph, and
`WidgetRates` is a small Compose-free facade. In practice the duplication is contained to two
separate binaries (app and extension), not two frameworks inside one binary. It still costs an
extra Kotlin/Native link step and a second copy of the domain and networking code.

The documented alternative is a Compose-free umbrella module (for example `sharedWidget`) that
depends on `domain`, `networking`, and `persistence` and exports a single framework. That would
preserve the boundary while removing the second framework. It is not worth doing while the
extension only needs `WidgetRates`.

One target choice is also worth recording: the shared modules declare `iosArm64` and
`iosSimulatorArm64` only. That covers Apple Silicon devices and simulators but not Intel-Mac
simulators. Adding `iosX64` is a support decision, not a structural one; it is listed under the
revisit triggers.

**ADR:** [0015](adr/0015-separate-ios-networking-framework.md).

### 6. Unused iOS frameworks — gap

`shared:domain` and `shared:persistence` each configure `iosTarget.binaries.framework {
baseName = ... }`, but the Xcode project never links `Domain` or `Persistence`. The framework
blocks cause Kotlin/Native to produce additional framework artifacts and lengthen builds for no
consumer.

This is build hygiene, not an architectural decision. The recommended fix is to delete the
`binaries.framework` blocks from those two modules and keep only `iosArm64()` and
`iosSimulatorArm64()` as targets. `shared:networking` keeps its framework because the widget
consumes it; `shared` keeps the app framework.

**Follow-up:** remove the unused framework blocks in a separate change.

### 7. Configuration seam — trade-off

`FrankfurterApiImpl` has `baseUrl: String = "https://api.frankfurter.dev/v2"` as a constructor
default. The parameter makes the class testable, but common code still hardcodes the production
service. There is no staging environment, no self-hosted endpoint, and no build-time switch.

For a single public read-only API this is proportionate. KMP projects usually solve it with a
generated config module (BuildKonfig), an `expect`/`actual` config object, or a Gradle-provided
constant. The trigger to revisit is a second environment or a second API host.

**ADR:** [0007](adr/0007-ktor-networking-and-typed-errors.md).

### 8. Navigation — trade-off

`App.kt` uses an `AppRoute` enum stored in `rememberSaveable`, a `sheetVisible` boolean, and a
`rememberSaveableStateHolder` keyed by route. `PlatformBackHandler` is an `expect` composable:
Android delegates to `BackHandler`, while iOS, JVM, JS, and Wasm are no-ops. Desktop and web
close the top overlay with Escape.

This is appropriate for two destinations and one modal sheet. The costs are explicit:

- iOS has no system back gesture or back button in the Compose host; the in-app back affordance
  is the only way out of the detail screen.
- There is no URL routing on the web, no deep-link graph, and no predictive back animation.
- Adding a third destination or nested flows means extending the enum and the saveable-state
  handling by hand.

Revisit when a third destination, nested navigation, or web URL routing is required. Navigation 3
scenes or a KMP navigation library would then earn their dependency.

**ADR:** [0010](adr/0010-hand-rolled-navigation.md).

### 9. Adaptive layout — trade-off

`PairwiseAppFrame` uses `BoxWithConstraints` to derive a local `PairwiseWidthClass` from Material
3 thresholds (compact below 600 dp, medium 600–839 dp, expanded at 840 dp and above) and caps the
content at 520, 720, and 1080 dp. The rates screen switches to a two-pane layout at the expanded
width.

This is a small, dependency-free implementation, and the threshold comment already records the
migration path to `material3.adaptive`. The costs are:

- `BoxWithConstraints` creates a subcomposition. At the app frame this happens once, so the cost
  is bounded; nesting another one per screen would not be.
- The thresholds are duplicated from Material 3 rather than sourced from it.
- There is no foldable posture or hinge awareness, and no list-detail scene.

Revisit if the app gains foldable-specific layouts or more than one adaptive screen.

**ADR:** [0011](adr/0011-local-adaptive-width-classes.md).

### 10. Versioning — aligned

`gradle.properties` is the human source of truth for the version. The root build propagates it to
every project; Android derives `versionCode`; desktop uses it for `jpackage`. iOS reads
`MARKETING_VERSION` and `CURRENT_PROJECT_VERSION` from `iosApp/Configuration/Config.xcconfig`,
which still duplicates the same values but no longer does so unchecked.

The root `verifyVersion` task fails if the semantic version is malformed, minor or patch exceeds
the range supported by the Android formula, or the explicit `versionCode` and iOS marketing/build
versions disagree. Normal CI runs the task, and the release workflow additionally requires the tag
to equal `v$version`. The current `0.1.6` release therefore maps consistently to Android
`versionCode=106` and iOS `CURRENT_PROJECT_VERSION=106`. Keeping `versionCode` literally in
`gradle.properties` also lets F-Droid’s update checker read it without running Gradle. Desktop's
documented leading-zero package mapping remains a separate platform exception.

**ADR:** [0023](adr/0023-durable-android-release-key.md), which supersedes
[0022](adr/0022-tag-driven-android-releases.md) and [0018](adr/0018-single-semantic-version.md).

### 11. Offline behavior — trade-off

The app has no board or detail cache. `ExchangeRatesViewModel` and `RateDetailViewModel` hold
network results in memory only. The persisted state is the selected pair (`PairPreferences`) and,
separately, the last successful widget snapshot per pair.

This is consistent with a rates viewer that expects fresh daily data. The costs are explicit:
every cold launch needs the network, there is no offline board or chart, and repeated visits
always show a loading path. The widget is the exception because it must render before a refresh
and keep a last-good value.

Revisit if offline viewing becomes a product requirement; SQLDelight or a DataStore snapshot
would be the likely direction.

**ADR:** [0008](adr/0008-no-application-level-cache.md).

### 12. Test coverage shape — trade-off

The shared Compose UI tests run on the JVM desktop target (`jvmTest`), which avoids an
emulator and gives fast, deterministic runs. Every shared module's tests run on the Android host
through `testAndroidHostTest`; the new Robolectric-backed `SharedPreferencesStoreTest` lives in
`shared:persistence`, while the Glance content test and plain JVM widget tests live in
`androidWidget`. Web tests run on JS and Wasm, and iOS tests run on the simulator. Instrumentation
suites are thin and cover the app/widget launch paths.

Three caveats:

- Compose rendering on the desktop JVM is not identical to Android or iOS rendering. The UI tests
  verify semantics and interaction, not pixel fidelity.
- `MainActivityWidgetLaunchTest` uses the real network, which is why the CI instrumentation job is
  `continue-on-error`. A `MockEngine`-backed repository or a local HTTP fixture would make the job
  blocking and trustworthy.
- `UserDefaultsStore` and the successful path of `LocalStorageStore` remain thin wrappers. Browser
  fallback coherence is covered by common tests, but the platform adapters themselves are not
  exercised against a real browser or `NSUserDefaults`.

**ADR:** [0016](adr/0016-jvm-first-testing-strategy.md).

### 13. Release artifacts — trade-off

The release build enables R8 minification and resource shrinking. `release-android.yml` builds it
from an annotated version tag after version checks, tests, detekt, and lint. The workflow decodes a
durable PKCS12 release keystore from the protected `release` environment, signs the APK, verifies
its signature and version metadata, publishes it with a SHA-256 checksum, and removes the temporary
key copy.

The release identity is now stable, so Android updates can share one signing key. The key and
passwords are stored outside the repository with offline backups. Losing them prevents future
updates with the same identity.

F-Droid publishes the upstream-signed APK. The recipe uses `Binaries` and `AllowedAPKSigningKeys`,
and the unsigned F-Droid rebuild was compared with the GitHub APK using
`apksigcopier compare --unsigned`. Release 0.1.2 used a disposable test key, so its installations
cannot upgrade in place to 0.1.3 or later.

**ADR:** [0023](adr/0023-durable-android-release-key.md), which supersedes
[0022](adr/0022-tag-driven-android-releases.md).

### 14. Build hygiene — trade-off

`shared:domain` and `shared:networking` enable `androidResources { enable = true }`, and all three
pure modules configure `withHostTest { isIncludeAndroidResources = true }`. None of them ships
Android resources, and none has dedicated Android host test sources. The settings are harmless
but add configuration and build work that the modules do not need.

`shared` needs resources for Compose Multiplatform resources; `androidWidget` needs them for
Glance and its layouts.

The build also sets `jvmTarget = JvmTarget.JVM_21` in each module but does not declare a Java
toolchain. It relies on the Gradle JVM being 21, which the README and CI both require. The Foojay
resolver is already applied, so declaring `jvmToolchain(21)` would make the requirement explicit
and let Gradle provision a matching JDK instead of inheriting whichever JDK runs the build.

**Follow-up:** remove the unused settings from the pure modules and re-run the affected host
tests. Declare the Java toolchain in the root build or a convention plugin.

### 15. Localization — aligned

User-facing text lives in `shared/src/commonMain/composeResources`, with `values`,
`values-fr`, `values-de`, and `values-it`. The resource class is generated into an app-owned package.
`TranslationParityTest` checks key parity, placeholder parity, and blank strings across locales.
`AppLocale`, `RateFormatter`, `MonthNames`, and `DateFormatter` keep number and date formatting
locale-aware. Android exposes per-app language selection through `locales_config.xml`.

The documented exceptions (desktop window title, web `<title>`, Android launcher label, iOS
display name) are platform-owned strings and are called out in the README rather than hidden.

**ADR:** [0013](adr/0013-compose-resources-localization.md).

### 16. Dependency injection — aligned

Metro generates the graph at compile time. `AppGraph` is declared once in common code, is
`@SingleIn(AppScope::class)`, and extends `ViewModelGraph`. View models are contributed into a map
with `@ContributesIntoMap` and `@ViewModelKey`; `PairwiseViewModelFactory` bridges Metro's map to
`androidx.lifecycle.ViewModelProvider.Factory`; screens resolve view models with
`metroViewModel()`.

There is no service locator, no static graph, and no per-platform graph. The one platform input,
the `KeyValueStore`, is a factory parameter. Missing bindings fail compilation rather than at
runtime.

**ADR:** [0005](adr/0005-metro-compile-time-di.md).

### 17. Networking engines — aligned

`shared:networking` declares `expect fun platformHttpClientEngine()` and supplies OkHttp for
Android, Darwin for iOS, CIO for the JVM, and the Ktor fetch engine for both `js` and `wasmJs`.
The web source sets deliberately do not depend on CIO, which is a socket engine and cannot work in
a browser. Timeouts, JSON negotiation, and `expectSuccess` are configured once in
`createHttpClient`.

The repository returns `Result<T>` and maps transport failures to `RatesError`, preserving
cancellation. Tests use `ktor-client-mock`, so the mapping is verified without the network.

**ADR:** [0007](adr/0007-ktor-networking-and-typed-errors.md).

### 18. Widget boundary — aligned

Widgets are native surfaces, not shared Compose:

- Android lives in `androidWidget`, with Glance, WorkManager, a receiver, a configuration
  activity, per-instance preferences, and a per-pair snapshot cache.
- iOS is a WidgetKit extension with `AppIntentConfiguration`, its own timeline provider, and a
  local cache.
- Both use `WidgetRates` and `BoardBuilder`, so the app and the widgets agree on the latest rate
  and the day-over-day delta.

The iOS extension links only `Networking`, which statically includes domain, coroutines, Ktor, and
Metro; Compose and the app graph stay out of the extension. The Android
worker owns the network call so the receiver can return within the broadcast budget. A failed
refresh keeps the last good value, and permanent errors do not keep WorkManager retrying.

**ADR:** [0014](adr/0014-widgets-as-separate-platform-surfaces.md).

### 19. Web delivery — aligned

`shared` and `webApp` declare both `js` and `wasmJs` browser targets. The deployed demo is the
Compose compatibility package: `deploy-web.yml` builds
`:webApp:composeCompatibilityBrowserDistribution`, which contains both applications and selects
Wasm or JS when the page loads. CI builds and tests the same package on pull requests.

The cost is the largest single multiplier in the build: the browser code is compiled twice, two
web test suites exist, and `PlatformBackHandler` and `LocalStorageStore` exist once per target.
The platform wrappers are now small adapters over a shared `WebStorageKeyValueStore`; the Wasm
`localStorage` calls remain hand-written `@JsFun` bindings because the Wasm target has no browser
bindings library.

The trade is deliberate: a public demo should run on the fast path without excluding older
browsers. Revisit if Wasm support becomes universal or the JS fallback goes unused.

**ADR:** [0021](adr/0021-web-compatibility-distribution.md), which supersedes
[0019](adr/0019-web-wasm-primary-js-fallback.md).

### 20. Widget configuration — trade-off

Widgets are configured in a platform surface outside the app, often before the app has run or the
service has been contacted. The picker therefore uses a built-in list, `WidgetCurrencies`: 33
currencies, each with a bundled flag, ordered with `CurrencyPriority`. The rates board keeps
showing the full service catalogue.

This keeps configuration offline and instant and guarantees every entry has a flag. It also
creates a second currency catalogue that can drift from the service, and the curated names are
English-only. A currency the service adds is unavailable in a widget until the list and the flag
assets are updated.

**ADR:** [0020](adr/0020-curated-widget-currency-list.md).

### 21. CI test coverage — aligned

Earlier revisions invoked only the umbrella `shared` tasks for the web and iOS targets, and later
only the four JVM module tasks. That covered less than it appeared to: the domain, networking, and
persistence modules have their own Android host, JS, Wasm, and iOS test tasks, and none of those
ran in CI. The iOS job built the app and ran the Swift widget tests but never the shared Kotlin
tests for the iOS target. The only web workflow built the Wasm distribution without running tests
or a JS application.

**Fixed:** `ci.yml` now selects tasks by name across every module (`jvmTest`,
`testAndroidHostTest`, `jsTest`, `wasmJsTest`, `iosSimulatorArm64Test`). The JVM job also compiles
the desktop entry point, the Android job assembles the minified release variant, and the web job
builds the compatibility package. `deploy-web.yml` runs the web tests before building and
publishing it. All affected suites and builds passed locally before the workflow change.

**ADR:** [0016](adr/0016-jvm-first-testing-strategy.md),
[0021](adr/0021-web-compatibility-distribution.md).

### 22. Documentation consistency — resolved

Correcting the ADRs exposed two places where the README repeated the old claims:

- the release section said the web demo "redeploys from the same commit", while `deploy-web.yml`
  deploys from `main` on path changes;
- the testing table listed `:shared:testAndroidHostTest` as a suite without noting that it had no
  test sources.

Both were corrected in `13a5b26` and refined in `d48bb25`. The README now states that the web demo
is deployed from `main` by a separate workflow, and the testing table describes the module-wide
`testAndroidHostTest` command including the Robolectric store test. The lesson remains: the README
and the ADR index must be updated together when a decision changes a documented fact.

**ADR:** [0016](adr/0016-jvm-first-testing-strategy.md),
[0021](adr/0021-web-compatibility-distribution.md),
[0023](adr/0023-durable-android-release-key.md).

### 23. Static-analysis debt — trade-off

Detekt runs with `buildUponDefaultConfig` and per-source-set baselines. Most baselines are empty,
but `config/detekt/baseline-shared-commonmain.xml` accepts four findings:

- `LongMethod` in `ExchangeRatesScreen.kt` (`bodyItems`);
- `TooManyFunctions` in `ExchangeRatesScreen.kt`;
- `TooManyFunctions` in `PairSheet.kt`;
- `TooManyFunctions` in `RateDetailScreen.kt`.

These are real, known debt rather than noise: the three screen files have grown into the largest
files in the module. The baseline keeps the build green, which is the right default, but the
findings should be paid down rather than left indefinitely.

**ADR:** [0017](adr/0017-detekt-ktlint-quality-gate.md).

### 24. Deep-link parity — aligned

The two widget platforms used to deliver a tapped pair differently:

- iOS registered the `pairwise` URL scheme in `Info.plist` and routed
  `pairwise://pair/BASE/QUOTE` through `onOpenURL` in the SwiftUI host.
- Android had no `VIEW` intent filter and passed the pair as intent extras on the package launch
  intent.

Both mobile hosts now register `pairwise://pair/<BASE>/<QUOTE>` and parse it with the shared
`PairwiseDeepLink` contract. The Android widget opens the URL instead of an extras-only intent, so
a widget tap and an external link follow one path. The old Android extras remain readable for
widgets placed before the migration and are removed in a later release.

The app still has no deep-link graph: this is a URL contract over the hand-rolled routes
([ADR-0010](adr/0010-hand-rolled-navigation.md)), not a navigation library. The web and desktop
hosts still do not route URLs, which remains an ADR-0010 follow-up.

**ADR:** [0010](adr/0010-hand-rolled-navigation.md),
[0014](adr/0014-widgets-as-separate-platform-surfaces.md),
[0024](adr/0024-pairwise-url-deep-links.md).

### 25. Dependency versions — trade-off

Most dependencies are current and aligned through the version catalog. One stands out: Material 3
is pinned to `1.12.0-alpha03` while Compose Multiplatform is `1.12.2`. Compose Multiplatform
versions Material 3 separately from the core artifacts, so the pin is not automatically wrong, but
it does put a pre-release in the dependency graph of a released app.

The follow-up is to move to the stable Material 3 line when it exists, and to re-check the pin on
each Compose Multiplatform upgrade. The build already centralises versions in
`gradle/libs.versions.toml`, so the change is a one-line edit.

**ADR:** [0002](adr/0002-kotlin-multiplatform-shared-compose-ui.md).

## Follow-up backlog

These are code or CI changes, not documentation changes. None of them blocks the ADR set.
Priority reflects value and risk, not effort.

Completed in this revision: unused iOS frameworks, the CI module/target matrix, the compatibility
web package, browser-storage fallback coherence and tests, `SharedPreferencesStore` host tests,
version parity checks, tag-driven Android releases, a durable release signing key, F-Droid listing
metadata, verified reproducible F-Droid builds with upstream-signature publishing, the
documentation-consistency finding now marked resolved, and deep-link parity across the mobile
hosts.

- **P1 — Make the instrumentation job blocking.** Replace the real network in
  `MainActivityWidgetLaunchTest` with a `MockEngine` or a local fixture, then remove
  `continue-on-error` from the CI job.
- **P2 — Split the three screen files carrying accepted findings.** `ExchangeRatesScreen`,
  `PairSheet`, and `RateDetailScreen` are the largest files in `shared`; extracting their sections
  would clear the `shared` detekt baseline.
- **P2 — Declare the Java toolchain.** Add `jvmToolchain(21)` to the root build or a convention
  plugin; the Foojay resolver is already configured.
- **P3 — Remove Android resource settings from pure modules.** Drop `androidResources` and the
  host-test resource flag where the module has neither. Cosmetic build hygiene.
- **P3 — Add a configuration seam for the API base URL.** A generated config module or a small
  `expect`/`actual` value, when a second environment actually appears.
- **P3 — Move Material 3 off the pre-release pin.** Switch to the stable Material 3 line when it
  exists, and re-check the pin on each Compose Multiplatform upgrade.
- **P3 — Consider a Compose-free umbrella framework for the iOS widget.** Only if the extension
  starts needing more than the `WidgetRates` facade.
- **P3 — Consider baseline profiles and a Compose stability configuration.** Performance work,
  not a structural KMP issue; would deserve its own ADR if adopted.

## Revisit triggers

Review this audit when any of the following happens:

- a major Kotlin, AGP, Compose Multiplatform, or Metro upgrade,
- a third navigation destination or nested navigation flow,
- an offline-mode requirement,
- a second API environment or a second backend,
- widgets needing app-owned data (which would force an App Group decision on iOS),
- adding Intel-Mac simulator support (`iosX64`),
- the JS fallback going unused or Wasm support becoming universal (which would collapse the web
  targets),
- the shared module gaining feature-sized sections that warrant feature modules.

## What this review does not claim

The project is not "fully compliant" with every recommendation in the KMP documentation, and it
does not need to be. Several recommendations assume a larger team, a published SDK, or a
multi-module feature architecture. The value of this review is that the deviations are now named,
owned by an ADR, and given a trigger for reconsideration.
