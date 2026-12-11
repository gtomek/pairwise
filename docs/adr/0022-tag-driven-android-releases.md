# ADR-0022: Automate Android releases with disposable test signing

- **Status:** Superseded by ADR-0023
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-29
- **Deciders:** gtomek
- **Supersedes:** [ADR-0018](0018-single-semantic-version.md)
- **Superseded by:** [ADR-0023](0023-durable-android-release-key.md)

## Context

Pairwise needs a repeatable way to publish an Android test release without maintaining signing
infrastructure. The previous process was manual: build an unsigned release APK, sign it locally,
tag the commit, and create a GitHub Release.

Versioning also had a silent drift risk. `gradle.properties` supplies the Android semantic version
and build number, while `Config.xcconfig` duplicates the iOS marketing and build versions. Nothing
failed when those values disagreed. The existing `v0.1.0` tag predates the current `main`, so the
next release must use `0.1.1` and build number `101`.

The first CI-published release is explicitly a disposable test artifact. A long-term signing
identity is not yet required, but the APK still has to be signed before Android will install it.

The web demo remains continuously deployed from `main`. Desktop packaging retains its documented
`jpackage` leading-zero mapping and is outside this Android release decision.

## Decision

We will create Android releases from explicit version tags and use a fresh debug key for each
workflow run.

- `gradle.properties` remains the human-readable semantic-version source. The next release is
  `0.1.1`.
- A root `verifyVersion` task checks semantic-version syntax, the Android/iOS build-number
  formula, `Config.xcconfig` parity, and—during release—that the tag is `v$version`.
- Normal CI runs `verifyVersion` so version drift fails before a release is attempted.
- `.github/workflows/release-android.yml` triggers on `v*.*.*`, requires the tagged commit to be
  on `main`, runs the relevant tests and static analysis, and builds the release APK.
- The release job generates a new debug keystore in the runner's temporary directory and uses it
  only for that build. No signing secrets, cache, or reusable keystore are retained.
- `apksigner` verifies the APK signature. `aapt` verifies its package name, `versionName`, and
  `versionCode` before publication.
- The workflow creates a GitHub Release containing the signed APK and its SHA-256 checksum, with
  release notes that identify it as a disposable-debug-signed test build.
- Local release builds remain unsigned when no signing environment variables are supplied.

## Considered alternatives

- **Generate a production upload key now.** The correct choice for a durable public release, but it
  requires secret management and an explicit publisher identity that this test release does not
  need yet.
- **Reuse one debug keystore through a secret or cache.** Makes debug-signed upgrades possible,
  but retains key material and suggests an upgrade guarantee the project is not ready to support.
- **Publish an unsigned APK.** Simpler, but Android cannot install it normally and the release
  would need manual signing instructions.
- **Keep the manual release process.** Avoids workflow maintenance, but keeps version checks,
  signing, and publication inconsistent and dependent on one machine.
- **Let CI choose versions and create tags.** Convenient for continuous delivery, but it makes
  releases implicit and risks publishing from an unintended commit. Version bumps remain explicit.

## Consequences

**Positive**

- A tagged commit produces the same checked test release on any run.
- Android and iOS version drift fails in normal CI and again during release.
- The APK is installable without storing production or reusable debug credentials.
- Signature and version checks inspect the built artifact rather than trusting build scripts alone.

**Negative**

- Each workflow run may produce a different signing identity. Upgrades over installations signed
  with another key are not supported.
- Debug signing provides no meaningful publisher authentication and is not a production signing
  strategy. A durable release key will be required before public distribution is treated as
  supported.
- Desktop's `jpackage` version mapping still differs from the semantic app version; this decision
  does not attempt to change it.
- The web demo remains independent of the Android tag and does not acquire a packaged version.

**Neutral / follow-ups**

- Before promising upgrades or distributing through a store, supersede this record with a durable
  release-signing decision and protected keystore secrets.
- Change the Android build-number formula before minor or patch reaches 100.

## Confirmation

- `gradle.properties` contains `version=0.1.1`.
- `iosApp/Configuration/Config.xcconfig` contains `MARKETING_VERSION=0.1.1` and
  `CURRENT_PROJECT_VERSION=101`.
- The root `verifyVersion` task checks the semantic version, build number, and optional tag.
- `androidApp/build.gradle.kts` configures release signing only when the four
  `PAIRWISE_RELEASE_*` environment variables are present.
- `.github/workflows/release-android.yml` generates, uses, and removes a disposable debug
  keystore, verifies the APK, and publishes it with a checksum.

## References

- [ADR-0018](0018-single-semantic-version.md),
  [ADR-0021](0021-web-compatibility-distribution.md)
- [Semantic Versioning 2.0.0](https://semver.org/)
- [Android app signing](https://developer.android.com/studio/publish/app-signing)
- `gradle.properties`, `build.gradle.kts`, `androidApp/build.gradle.kts`,
  `iosApp/Configuration/Config.xcconfig`, `.github/workflows/release-android.yml`
