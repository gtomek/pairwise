This is a Kotlin Multiplatform project targeting Android, iOS, Web, Desktop (JVM).

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- Desktop app:
  - Hot reload: `./gradlew :desktopApp:hotRun --auto`
  - Standard run: `./gradlew :desktopApp:run`
- Web app:
  - Wasm target (faster, modern browsers): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
  - JS target (slower, supports older browsers): `./gradlew :webApp:jsBrowserDevelopmentRun`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Home screen widgets

The Android and iOS apps each ship a home screen widget showing the latest rate for one pair
and its change since the previous observation.

- Android uses Glance and WorkManager. The widget is added at 1x1 and can be resized up to a
  square or wide layout. Choose the pair when adding it; WorkManager refreshes it roughly every
  three hours and whenever the app comes to the foreground. The last good value is cached per
  pair. The Android widget lives in its own [`androidWidget`](./androidWidget) module; the app
  only depends on its public refresh scheduler.
- iOS uses a WidgetKit extension with an AppIntent configuration. Set your Apple development
  team on both the `iosApp` and `PairwiseWidget` targets before running on a device; the
  simulator works without one. Each widget stores its own pair, so no App Group is required.
- Tapping a widget opens the rate detail screen and chart for that widget's configured pair.
  Back returns to the rates board.
- Both platforms use the same shared rate snapshot (`WidgetRates` in `shared/networking`). The
  flag images come from [flagcdn.com](https://flagcdn.com) and are attributed in
  [assets/flag-attribution.md](./assets/flag-attribution.md).
- Widget configuration offers a curated set of common currencies, while the main rates board
  continues to show the full service catalogue.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Shared Compose UI tests (desktop runner): `./gradlew :shared:jvmTest`
- Android host tests: `./gradlew :shared:testAndroidHostTest`
- Android widget unit tests, including Glance content tests:
  `./gradlew :androidWidget:testDebugUnitTest`
- Android app instrumentation tests (requires a device or emulator):
  `./gradlew :androidApp:connectedDebugAndroidTest`
- Android widget instrumentation tests (requires a device or emulator):
  `./gradlew :androidWidget:connectedDebugAndroidTest`
- Web tests:
  - Wasm target: `./gradlew :shared:wasmJsTest`
  - JS target: `./gradlew :shared:jsTest`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`
- iOS widget formatter tests: run the `PairwiseWidgetTests` scheme in Xcode

When more than one Android device is attached, set `ANDROID_SERIAL` for the instrumentation
tasks, for example `ANDROID_SERIAL=emulator-5554 ./gradlew :androidApp:connectedDebugAndroidTest`.

### Code style (detekt)

detekt (with the ktlint formatting ruleset) runs on every Gradle module and every Kotlin
source set, including tests. It is a normal failing Gradle task, so it also drops straight
into CI and pre-commit hooks:

- Check: `./gradlew detekt` (add `--continue` to see violations from all modules at once)
- Fix formatting in place: `./gradlew detekt -PdetektAutoCorrect=true`
  (re-run without the flag afterwards to confirm nothing unfixable remains)

Configuration lives in `config/detekt/detekt.yml`, layered on detekt's defaults.
Pre-existing findings are recorded in the per-module baselines under `config/detekt/`, so
only new issues fail the build. Regenerate a baseline with `./gradlew detektBaseline` after
deliberately accepting new findings.

---

### Localization

User-facing text lives in Compose Multiplatform resources under
[/shared/src/commonMain/composeResources](./shared/src/commonMain/composeResources):

- `values/strings.xml` — English, and the fallback for any locale without a translation.
- `values-fr/strings.xml` — French.
- `values-de/strings.xml` — German.

The app follows the device language. On Android 13+ users can also pick a language for
Pairwise alone under *Settings → Apps → Pairwise → Language*, which is driven by
`androidApp/src/main/res/xml/locales_config.xml`.

To add a language:

1. Copy `values/strings.xml` to `values-<language>/strings.xml` (for example `values-es`).
2. Translate the values, keeping the `name` attributes and `%1$s` placeholders unchanged.
3. Add the language code to `androidApp/src/main/res/xml/locales_config.xml`.

`TranslationParityTest` fails the build if a locale is missing a key, drops a
placeholder, or defines a blank string.

A few strings intentionally live outside these files: the desktop window title and the
web `<title>` are the brand name, the Android launcher label is
`androidApp/src/main/res/values/strings.xml`, and the iOS display name is set through
`INFOPLIST_KEY_CFBundleDisplayName` in the Xcode project.

Not localized yet: decimal separators (`4,31` in French and German) and the ISO date
returned by the rates API. Both need platform number/date formatters.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform/#compose-multiplatform),
[Kotlin/Wasm](https://kotl.in/wasm/)…

We would appreciate your feedback on Compose/Web and Kotlin/Wasm in the public Slack channel [#compose-web](https://slack-chats.kotlinlang.org/c/compose-web).
If you face any issues, please report them on [YouTrack](https://youtrack.jetbrains.com/newIssue?project=CMP).