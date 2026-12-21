<p align="center">
  <img src="assets/pairwise-icon.svg" width="88" height="88" alt="Pairwise app icon">
</p>

<h1 align="center">Pairwise</h1>

<p align="center">
  Currency rates, charts and home-screen widgets for Android, iOS, desktop and the web —
  built from one Kotlin Multiplatform codebase.
</p>

<p align="center">
  <a href="https://github.com/gtomek/pairwise/actions/workflows/ci.yml"><img src="https://github.com/gtomek/pairwise/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI status"></a>
  <a href="https://github.com/gtomek/pairwise/releases/latest"><img src="https://img.shields.io/github/v/release/gtomek/pairwise" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/gtomek/pairwise" alt="MIT license"></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.5.0">
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4" alt="Compose Multiplatform 1.13.0">
</p>

<p align="center">
  <a href="https://gtomek.github.io/pairwise/"><b>Try the web demo</b></a> ·
  <a href="https://github.com/gtomek/pairwise/releases/latest">Download the Android APK</a>
</p>

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/android-rates.png" width="210" alt="Android rates board with EUR to CHF and a list of currencies"></td>
    <td align="center"><img src="docs/screenshots/android-detail.png" width="210" alt="Android rate detail screen with a three month chart and series statistics"></td>
    <td align="center"><img src="docs/screenshots/android-sheet.png" width="210" alt="Android currency pair bottom sheet for picking the base and quote currency"></td>
  </tr>
  <tr>
    <td align="center"><sub>Rates board</sub></td>
    <td align="center"><sub>Detail, chart &amp; stats</sub></td>
    <td align="center"><sub>Pair picker</sub></td>
  </tr>
</table>

## Features

- **Rates board** — every currency the service publishes, quoted against a base currency you
  pick, with the change since the previous close. Search by ISO code or currency name, swap
  the pair in one tap, and page through the list 32 rows at a time.
- **Detail screen** — a 1W / 1M / 3M / 1Y / 5Y chart, high, low, average and spread for the
  selected window, a converter, and a data table of the underlying closes.
- **Home-screen widgets** — 1×1 and resizable 2×2+ widgets on Android, small and medium home
  widgets plus rectangular and circular lock-screen widgets on iOS. They show the latest rate
  and previous-day change for a pair you choose, with configurable appearance and an opt-in 7D
  change with a sparkline on large widgets; pair codes appear automatically on larger layouts.
  WorkManager and WidgetKit refresh them in the background, they keep their last good value
  when offline, and tapping one deep-links into the detail screen for that pair.
- **One UI for four platforms** — the same Compose Multiplatform screens run on Android, iOS,
  desktop and the browser, with width-aware layouts and a dark theme that follows the system
  until you override it with the remembered theme toggle; on desktop `Esc` closes the detail
  screen or the pair sheet.
- **Localized** — English, French and German, including number and date formatting.
- **Resilient** — a failed load shows a retryable error instead of a blank screen, and the
  widgets keep their last good value when a refresh fails.

## Screenshots

**Android** — dark theme and the converter with its data table:

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/android-dark.png" width="210" alt="Android rates board in dark theme"></td>
    <td align="center"><img src="docs/screenshots/android-convert.png" width="210" alt="Android converter showing 100 EUR equals 107.11 USD and a data table of daily closes"></td>
  </tr>
  <tr>
    <td align="center"><sub>Dark theme</sub></td>
    <td align="center"><sub>Converter &amp; data table</sub></td>
  </tr>
</table>

## Changes Table: Before and After Android Screenshots

| Feature | Before (Original) | After (Updated in PR 7) |
|---------|------------------|--------------------------|
| Android rates board (dark theme) | ![Android rates board in dark theme](docs/screenshots/android-dark-before.png) | ![Android rates board in dark theme](docs/screenshots/android-dark.png) |
| Android converter showing 100 EUR equals 107.11 USD | ![Android converter showing 100 EUR equals 107.09 USD](docs/screenshots/android-convert-before.png) | ![Android converter showing 100 EUR equals 107.11 USD](docs/screenshots/android-convert.png) |
| Android detail screen chart | ![Android detail screen with a three month chart](docs/screenshots/android-detail-before.png) | ![Android detail screen with a three month chart](docs/screenshots/android-detail.png) |
| Android rates board | ![Android rates board with EUR to CHF and a list of currencies](docs/screenshots/android-rates-before.png) | ![Android rates board](docs/screenshots/android-rates.png) |
| Android currency pair bottom sheet | ![Android currency pair bottom sheet for picking the base and quote currency](docs/screenshots/android-sheet-before.png) | ![Android currency pair bottom sheet](docs/screenshots/android-sheet.png) |

The screenshots above show the changes made in PR 7 (PAI-28 text scaling) to the Android screens. All images were regenerated according to the capture notes in [docs/screenshots/README.md](docs/screenshots/README.md).

**iPhone and browser:**

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/ios-rates.png" width="210" alt="Pairwise rates board on an iPhone"></td>
    <td align="center"><img src="docs/screenshots/web-rates.png" width="420" alt="Pairwise running in a desktop browser at 1440 by 900"></td>
  </tr>
  <tr>
    <td align="center"><sub>iPhone</sub></td>
    <td align="center"><sub>Browser (Wasm)</sub></td>
  </tr>
</table>

**Desktop** — the same screens in a resizable window, with an expanded layout:

<p align="center">
  <img src="docs/screenshots/desktop-rates.png" width="560" alt="Pairwise desktop app showing the rates board in a wide two-column layout">
</p>

**Home-screen widgets** — the Android wide and mini widgets and the iOS small and medium widgets:

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/android-widget.png" width="210" alt="Android home screen with a wide dark Pairwise widget showing the CHF to PLN rate, stretched weekly chart and daily change, plus light and dark mini widgets"></td>
    <td align="center"><img src="docs/screenshots/ios-widget.png" width="210" alt="iOS home screen with a medium dark Pairwise widget showing the GBP to PLN rate and weekly chart and a small light Pairwise widget showing the CHF to PLN rate"></td>
  </tr>
  <tr>
    <td align="center"><sub>Android widgets</sub></td>
    <td align="center"><sub>iOS widgets</sub></td>
  </tr>
</table>

The screenshots are regenerated from real builds; capture notes and commands live in
[docs/screenshots/README.md](docs/screenshots/README.md).

## Platforms

| Platform | Target | Notes |
|---|---|---|
| Android | min 28, compile/target 37 | Compose UI, Glance widget, WorkManager refresh |
| iOS | 18.2 | Shared Compose UI plus a SwiftUI host and a WidgetKit extension |
| Desktop | JVM 21 | Compose for Desktop; `jpackage` installers |
| Web | Wasm with automatic JS fallback | Compose for Web; GitHub Pages ships the compatibility package |

## Tech stack

| Area | Choice |
|---|---|
| Language / build | Kotlin 2.5.0, Gradle 9.9.4, AGP 9.5.3, version catalog |
| UI | Compose Multiplatform 1.13.0, Material 3, Compose resources |
| Presentation | Lifecycle ViewModels shared across platforms |
| DI | [Metro](https://github.com/ZacSweers/metro) 1.6.1 (compile-time, `metrox-viewmodel`) |
| Networking | Ktor 3.6.2 (OkHttp / Darwin / CIO clients), kotlinx.serialization 1.13.0 |
| Time & concurrency | kotlinx-datetime 0.8.0, kotlinx-coroutines 1.11.0 |
| Storage | Shared `KeyValueStore` interface over `SharedPreferences`, `UserDefaults`, `Preferences` and `localStorage` |
| Widgets | Glance 1.2.0 + WorkManager 2.12.0 (Android), WidgetKit + AppIntents (iOS) |
| Logging | Kermit 2.2.1 |
| Quality | detekt 2.0 + ktlint rules, JUnit 4, Robolectric 4.18.1, Compose UI tests |

## Architecture

The UI, view models, domain rules and networking live in `shared`; each platform only supplies
an entry point, a storage implementation and any native integrations.

```mermaid
flowchart LR
  subgraph apps[Platform apps]
    android[androidApp]
    widget[androidWidget]
    desktop[desktopApp]
    web[webApp]
    ios[iosApp + PairwiseWidget]
  end

  subgraph shared[shared]
    ui[Compose UI + ViewModels]
    di[AppGraph · Metro]
    domain[shared:domain<br/>models, board, chart windows, stats]
    networking[shared:networking<br/>Frankfurter client + repository]
    persistence[shared:persistence<br/>KeyValueStore + preferences]
  end

  api[(api.frankfurter.dev)]

  android --> ui
  widget --> networking
  desktop --> ui
  web --> ui
  ios --> ui
  ui --> domain
  ui --> di
  di --> networking
  di --> persistence
  networking --> domain
  networking --> api
```

- **Module map** — `androidApp`, `androidWidget`, `desktopApp`, `webApp` and `iosApp` are thin
  hosts. `shared` holds the composition root (`App.kt`), theme, screens and view models.
  `shared:domain` is pure Kotlin, `shared:networking` owns HTTP and mapping, and
  `shared:persistence` owns the key-value abstraction.
- **Dependency injection** — a single `AppGraph` is generated at compile time by Metro. Each
  platform builds it with its own `KeyValueStore`, so there is no service locator and no
  per-platform graph.
- **State** — view models expose immutable UI state; screens are stateless functions with
  preview data, which is what the Compose UI tests and previews drive.
- **Widgets** — both platforms read the same `WidgetRates` snapshot from `shared:networking`,
  so the widget and the app always agree on the last known rate.

The reasoning behind these choices is recorded in the [architecture decision records](docs/adr/README.md).
The [KMP best-practice review](docs/kmp-audit.md) compares the decisions with current Kotlin
Multiplatform guidance and lists follow-ups.

## Getting started

You need JDK 21 and Android Studio for the Android target, Xcode 16+ for iOS, and a modern
browser for the web targets. The Gradle wrapper downloads everything else.

```bash
# Android
./gradlew :androidApp:assembleDebug

# Desktop
./gradlew :desktopApp:run

# Web
./gradlew :webApp:wasmJsBrowserDevelopmentRun # Wasm, faster, modern browsers
./gradlew :webApp:jsBrowserDevelopmentRun     # JS, slower, older browsers
./gradlew :webApp:composeCompatibilityBrowserDistribution # deployable Wasm+JS package

# iOS
open iosApp/iosApp.xcodeproj       # run the iosApp scheme from Xcode
```

Run configurations for all of these are also available from the IDE's run widget.

### Home screen widgets

- **Android** — add the widget from the launcher, choose a pair (with a swap button), surface,
  theme, and 7D change (large widgets only), then resize it between the 1×1 mini widget and the
  regular square/wide layouts. Pair codes appear automatically on regular layouts and are
  omitted on the 1×1 mini layout. WorkManager refreshes it roughly every three hours and
  whenever the app comes to the foreground; the last good value is cached per pair. The widget
  lives in its own [`androidWidget`](androidWidget) module and the app only depends on its
  public refresh scheduler.
- **iOS** — the WidgetKit extension uses an AppIntent configuration, so each widget stores its
  own pair and no App Group is needed. Small and medium home widgets offer appearance and (on
  medium only) the 7D change; medium widgets show pair codes while small widgets keep arrow
  notation, and rectangular and circular lock-screen widgets always show pair codes and
  previous-day change in the system monochrome style. Set your Apple development team on both
  the `iosApp` and `PairwiseWidget` targets before running on a device; the simulator works
  without one.
- Tapping either widget opens the detail screen and chart for that widget's pair; back returns
  to the rates board.
- Widget configuration offers a curated set of common currencies, while the rates board shows
  the full catalogue from the service.

### Deep links

Both mobile apps register `pairwise://pair/<BASE>/<QUOTE>`. Add `?screen=detail` to open the detail
screen; without it, the pair is selected and the detail screen is not opened.

```bash
# Android
adb shell am start -a android.intent.action.VIEW -d "pairwise://pair/GBP/CHF?screen=detail"

# iOS
xcrun simctl openurl booted "pairwise://pair/GBP/CHF?screen=detail"
```

The scheme is a custom URL scheme, not a verified App Link or Universal Link. The web and desktop
hosts do not route URLs.

## Testing

Tests are plain Gradle tasks, so they run the same locally and in CI:

| Suite | Command |
|---|---|
| Shared JVM tests (Compose UI, domain, networking, persistence) | `./gradlew jvmTest` |
| Shared Android host tests (all modules, including the Robolectric store test) | `./gradlew testAndroidHostTest` |
| Android widget unit and Glance content tests | `./gradlew :androidWidget:testDebugUnitTest` |
| Android app instrumentation tests | `./gradlew :androidApp:connectedDebugAndroidTest` |
| Android widget instrumentation tests | `./gradlew :androidWidget:connectedDebugAndroidTest` |
| Web tests on every shared module | `./gradlew jsTest wasmJsTest` |
| iOS tests on every shared module (simulator) | `./gradlew iosSimulatorArm64Test` |
| iOS widget formatter tests | run the `PairwiseWidgetTests` scheme in Xcode |

With more than one Android device attached, set `ANDROID_SERIAL` for the instrumentation
tasks, for example
`ANDROID_SERIAL=emulator-5554 ./gradlew :androidApp:connectedDebugAndroidTest`.

## Code style

detekt, with the ktlint formatting ruleset, runs on every module and every Kotlin source set,
tests included. It is a normal failing Gradle task, so it drops straight into CI and
pre-commit hooks:

- Check: `./gradlew detekt` (add `--continue` to see violations from all modules at once)
- Fix formatting in place: `./gradlew detekt -PdetektAutoCorrect=true`, then re-run without the
  flag to confirm nothing unfixable remains

Configuration lives in [`config/detekt/detekt.yml`](config/detekt/detekt.yml), layered on
detekt's defaults. Pre-existing findings are recorded in the per-module baselines under
`config/detekt/`, so only new issues fail the build. Regenerate a baseline with
`./gradlew detektBaseline` after deliberately accepting new findings.

## Continuous integration

[`ci.yml`](.github/workflows/ci.yml) runs on every push to `main` and every pull request:

| Job | What it does |
|---|---|
| JVM, Android host & desktop build | `jvmTest`, `testAndroidHostTest`, and widget unit tests across every module, then `:desktopApp:compileKotlin`; uploads reports on failure |
| Web tests & compatibility build | `jsTest`, `wasmJsTest`, then `:webApp:composeCompatibilityBrowserDistribution` |
| detekt & lint | `./gradlew verifyVersion` and `./gradlew detekt` plus Android lint, with reports uploaded on failure |
| Android builds | Assembles debug and minified release app APKs plus the debug widget APK |
| Android instrumentation | Runs the Compose and Glance instrumentation suites on an API 35 emulator (non-blocking while the network-backed launch test is flaky) |
| iOS simulator build | `iosSimulatorArm64Test`, then `xcodebuild` for the simulator plus the `PairwiseWidgetTests` scheme |

[`deploy-web.yml`](.github/workflows/deploy-web.yml) runs the web tests, builds the Wasm+JS
compatibility package, and publishes it to GitHub Pages on every push to `main` that touches the
app or shared code.

## Versioning and releases

The version and integer build number live in one place, `version` and `versionCode` in
[`gradle.properties`](gradle.properties), and are used for every platform:

- Android reads them as `versionName` and `versionCode` (so `0.1.6` → `106`). The build number is
  explicit so tooling such as F-Droid’s update checker can read it without running Gradle.
- iOS keeps `MARKETING_VERSION` and `CURRENT_PROJECT_VERSION` in
  [`iosApp/Configuration/Config.xcconfig`](iosApp/Configuration/Config.xcconfig).
- Desktop passes the semantic version to `jpackage`, which rejects versions starting with `0`, so
  `0.x` bundles as its `1.x` equivalent while the app itself still reports `0.x`.

`./gradlew verifyVersion` checks the semantic version, that `versionCode` matches
`major * 10000 + minor * 100 + patch`, Android/iOS parity, and the optional release tag. It runs in
CI and in the release workflow.

## Android releases

Releases are tag-driven:

1. Wait for `main` to be green, then update `version`, `versionCode`, and `Config.xcconfig` to the
   new release values.
2. Commit and push that change to `main`, then create and push an annotated `vX.Y.Z` tag.
3. [`release-android.yml`](.github/workflows/release-android.yml) verifies that the tagged commit
   is on `main`, checks the tag and platform versions, runs tests and static analysis, and builds
   the release APK.
4. The workflow decodes the durable release keystore from the protected `release` environment,
   signs the APK, verifies its signature and version metadata, and publishes it with a SHA-256
   checksum to the GitHub Release.

The release key is stored outside the repository and must be backed up permanently. Losing it
prevents future updates signed with the same identity. The 0.1.2 test build used a disposable key,
so installations of that build must be uninstalled before installing 0.1.3 or later.

The web demo remains deployed from `main` by its separate workflow, not from the Android release
tag. Desktop packaging is not part of this release workflow. The F-Droid submission recipe and
review checklist are in [`docs/fdroid/README.md`](docs/fdroid/README.md). F-Droid publishes the
upstream-signed APK: the recipe uses `Binaries` and `AllowedAPKSigningKeys`, and the unsigned
F-Droid rebuild is compared with the GitHub APK using `apksigcopier`.

## Localization

User-facing text lives in Compose Multiplatform resources under
[`shared/src/commonMain/composeResources`](shared/src/commonMain/composeResources):

- `values/strings.xml` — English, and the fallback for any locale without a translation.
- `values-fr/strings.xml` — French.
- `values-de/strings.xml` — German.

The app follows the device language, and on Android 13+ users can pick a language for Pairwise
alone under *Settings → Apps → Pairwise → Language*, driven by
`androidApp/src/main/res/xml/locales_config.xml`. Number separators and chart month names are
localized in the shared formatting layer (`AppLocale`, `RateFormatter`, `MonthNames`).

To add a language:

1. Copy `values/strings.xml` to `values-<language>/strings.xml` (for example `values-es`).
2. Translate the values, keeping the `name` attributes and `%1$s` placeholders unchanged.
3. Add the language code to `androidApp/src/main/res/xml/locales_config.xml`.

`TranslationParityTest` fails the build if a locale is missing a key, drops a placeholder, or
defines a blank string.

A few strings intentionally live outside these files: the desktop window title and the web
`<title>` are the brand name, the Android launcher label is
`androidApp/src/main/res/values/strings.xml`, and the iOS display name is set through
`INFOPLIST_KEY_CFBundleDisplayName` in the Xcode project.

## Data and attribution

Rates come from [Frankfurter](https://frankfurter.dev), which blends reference rates published
by central banks and publishes them for working days, usually around 16:00 CET. Weekend and
holiday values repeat the previous close, and the numbers are indicative rather than tradeable.
Flag images come from [flagcdn.com](https://flagcdn.com) and are attributed in
[assets/flag-attribution.md](assets/flag-attribution.md).

## License

[MIT](LICENSE) © 2026 gtomek
