# ADR-0018: Use one semantic version and a manual release process

- **Status:** Superseded by ADR-0022
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-14
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** [ADR-0022](0022-tag-driven-android-releases.md)

## Context

Pairwise ships to four platforms, but it is one product. The version should mean the same thing
everywhere: a user comparing an Android APK, an iOS build, a desktop bundle, and the web demo
should see the same release number.

Each platform has its own version mechanics:

- Android needs an integer `versionCode` and a string `versionName`.
- iOS reads `MARKETING_VERSION` and `CURRENT_PROJECT_VERSION` from the Xcode project or an
  `.xcconfig`.
- Desktop `jpackage` takes a package version and rejects versions whose first component is `0`.
- The web demo is deployed from `main` rather than packaged with a version, but the README and
  release notes still refer to the release.

The project started at `0.1.0` and follows semantic versioning. There is no CI release pipeline; a
release is a tag plus a GitHub Release carrying the Android APK, and the web demo is deployed from
`main` by a separate workflow.

## Decision

We will keep one human-readable semantic version in `gradle.properties` and derive the
platform-specific forms from it where the platform allows.

- The root build propagates `version` to every subproject.
- Android uses the version as `versionName` and derives `versionCode` as
  `major * 10_000 + minor * 100 + patch` (so `0.1.0` becomes `100`).
- iOS keeps `MARKETING_VERSION` and `CURRENT_PROJECT_VERSION` in
  `iosApp/Configuration/Config.xcconfig`. The Xcode build reads that file.
- Desktop passes the version to `jpackage`. Because `jpackage` rejects a leading `0`, the package
  version maps `0.x.y` to `1.x.y` while the app itself still reports `0.x.y`.
- Release builds enable R8 minification and resource shrinking. The release APK is unsigned by
  default; local screenshot capture signs it with the debug keystore, and a public release requires
  a signing step.
- The version starts at `0.1.0` and follows semantic versioning. A release is a Git tag plus a
  GitHub Release containing the APK. The web demo is deployed from `main` by a separate workflow,
  not from the release tag.

## Considered alternatives

- **Independent versions per platform.** Lets each store's version move on its own schedule, but it
  breaks the "one product" story and makes support and release notes ambiguous.
- **Derive everything from Git tags at build time.** Avoids a version file, but local builds without
  a tag need a fallback, CI must fetch tags, and the Xcode project still needs a value for archive
  builds.
- **Inject the version only in CI.** Keeps the repository clean, but local release builds become
  second-class and the Xcode/Gradle/desktop paths still need a default.
- **Calendar versioning.** Clear for a continuously deployed service, less meaningful for four
  installable apps.
- **Use a monotonically increasing build number for Android and a marketing version elsewhere.**
  Common in large mobile teams, but it adds a second number to maintain for a one-person project.

## Consequences

**Positive**

- One number describes a release across all platforms.
- Android's `versionCode` is deterministic and derived, not hand-maintained.
- Desktop's `jpackage` limitation is handled in one place with an explanatory comment.
- The release process is simple enough to run from a maintainer machine.

**Negative**

- The version is duplicated in `Config.xcconfig`. Nothing checks that it matches
  `gradle.properties`, so the two can drift silently.
- The `versionCode` formula assumes `minor` and `patch` stay below 100. A jump beyond that would
  collide with the next major version.
- Desktop bundles report a different package version (`1.x.y`) from the app version (`0.x.y`).
  Users and installers can see the mismatch.
- The release APK is unsigned, so a public release depends on a manual signing step outside Gradle.
- There is no automated release workflow; tagging and attaching the APK are manual.

**Neutral / follow-ups**

- Add a Gradle verification task or CI step that parses `gradle.properties` and `Config.xcconfig`
  and fails on a mismatch. This is the highest-value follow-up from the KMP audit.
- Decide explicitly whether release signing lives in CI (secrets) or on a maintainer machine, and
  document the chosen path.
- If the minor/patch range ever approaches 100, change the `versionCode` formula in a superseding
  ADR before it collides.

## Confirmation

- `gradle.properties` contains the single human version.
- The root `build.gradle.kts` sets `subprojects { version = rootProject.version }`.
- `androidApp/build.gradle.kts` derives `versionCode` and `versionName`.
- `desktopApp/build.gradle.kts` maps the leading `0` for `jpackage`.
- `iosApp/Configuration/Config.xcconfig` contains the iOS marketing and build versions.
- The README documents the versioning rules and the release shape.

## References

- [Semantic Versioning 2.0.0](https://semver.org/)
- [ADR-0002](0002-kotlin-multiplatform-shared-compose-ui.md),
  [ADR-0016](0016-jvm-first-testing-strategy.md)
- `gradle.properties`, `androidApp/build.gradle.kts`, `desktopApp/build.gradle.kts`,
  `iosApp/Configuration/Config.xcconfig`
- `README.md` — Versioning and releases
