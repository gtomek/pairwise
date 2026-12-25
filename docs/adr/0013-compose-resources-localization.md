# ADR-0013: Keep user-facing text in Compose resources with parity tests

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-06
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The app ships in English, French, German, and Italian. The same screens run on four platforms, so text
could live in Android `strings.xml`, iOS `.strings`/`.xcstrings`, a JS resource bundle, and a
desktop properties file, or in one shared resource system.

The app also formats numbers, dates, and chart axis labels. A translated string with an
untranslated decimal separator looks worse than an untranslated sentence, so the formatting layer
has to be locale-aware as well.

Separate platform resource files would duplicate every key four times and make it easy for one
platform to lag behind. Compose Multiplatform resources provide one source of truth with typed
accessors, but they silently fall back to the default locale when a key is missing. That failure
mode is invisible in a normal build, which is the main risk of using them.

## Decision

We will keep all shared user-facing text in Compose Multiplatform resources.

- Strings live in `shared/src/commonMain/composeResources/values/strings.xml` (English and the
  fallback), `values-fr/strings.xml`, `values-de/strings.xml`, and `values-it/strings.xml`.
- Plurals and formatted strings use the resource system's plural and format support.
- The generated resource class is moved to the app's package with
  `compose.resources { packageOfResClass = "uk.org.tomek.pairwise.resources" }`.
- `TranslationParityTest` reads the XML files and fails when a locale is missing a key, drops or
  renames a placeholder, or defines a blank string.
- Locale-aware formatting lives in the shared formatting layer (`AppLocale`, `RateFormatter`,
  `DateFormatter`, `MonthNames`, `AmountParser`), not in the resource files.
- Android exposes per-app language selection through
  `androidApp/src/main/res/xml/locales_config.xml`; the app otherwise follows the device locale.
- A small, documented set of platform-owned strings stays outside the shared files: the desktop
  window title, the web `<title>`, the Android launcher label, and the iOS display name.

## Considered alternatives

- **Platform-native resources for each target.** The conventional choice, with the best platform
  tooling. It triples the key count, makes parity manual, and splits the translation review across
  four file formats.
- **moko-resources.** A mature KMP resource library. It solves the same problem, but Compose
  Multiplatform resources are already part of the Compose plugin the project uses, with typed
  accessors and no extra dependency.
- **A gettext/PO workflow.** Good translator tooling, but it adds a build step and a runtime
  library. The project has four locales and a small string set.
- **English only.** Removes the translation surface but drops a shipped feature.
- **A runtime translation service.** Network-dependent, adds latency and a backend, and is
  overkill for static UI strings.

## Consequences

**Positive**

- One source of truth for every shared string.
- Typed `Res.string.*` accessors make a key missing from the default resources a compile error; a
  missing translation still falls back silently, which is why the parity test exists.
- The parity test catches the silent-fallback failure that Compose resources otherwise hide.
- Locale-aware formatting is centralized and testable.
- Translators work with one XML format and one directory.

**Negative**

- The parity test verifies structure, not translation quality. A wrong but non-blank translation
  still passes.
- Compose resources have their own limitations and release cadence; some platform-specific
  formatting is easier with native APIs.
- The resource class package override is a build configuration detail that contributors need to
  know when importing generated symbols.
- A few strings remain platform-owned and are easy to forget during a brand change.

**Neutral / follow-ups**

- Adding a language means copying `values/strings.xml`, translating it, adding the locale to
  `locales_config.xml`, and running the parity test.
- If the string set grows enough to need translator tooling, an export/import step around the XML
  files is the likely next move.

## Confirmation

- `TranslationParityTest` runs in `:shared:jvmTest` and checks keys, placeholders, and blank
  values.
- `RateFormatterTest` covers locale-aware number formatting.
- The README documents the resource directories and the steps to add a language.
- Android's `locales_config.xml` lists the supported languages.

## References

- [Compose Multiplatform resources](https://www.jetbrains.com/help/kotlin-multiplatform-dev/compose-multiplatform-resources.html)
- [ADR-0002](0002-kotlin-multiplatform-shared-compose-ui.md),
  [ADR-0012](0012-canvas-rate-chart.md)
- `shared/src/commonMain/composeResources/`
- `shared/src/jvmTest/kotlin/uk/org/tomek/pairwise/i18n/TranslationParityTest.kt`
- `shared/src/commonMain/kotlin/uk/org/tomek/pairwise/ui/format/`
