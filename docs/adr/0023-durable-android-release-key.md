# ADR-0023: Use a durable Android release signing key

- **Status:** Accepted
- **Recorded:** 2026-12-11
- **Decided:** 2026-12-11
- **Deciders:** gtomek
- **Supersedes:** [ADR-0022](0022-tag-driven-android-releases.md)
- **Superseded by:** —

## Context

ADR-0022 introduced tag-driven Android releases signed with a fresh disposable debug key per
workflow run. That was adequate for testing the release pipeline, but it cannot support app
updates, a stable publisher identity, or F-Droid's upstream-signature verification.

Android ties updates to the signing certificate. Once users install a build, every later update
must be signed by the same key. F-Droid normally signs its own builds, but it can publish an
upstream APK after verifying that its rebuild matches and copying the upstream signature. That
path requires a durable upstream key and reproducible builds.

Release `0.1.2` used the disposable test key. A durable key was generated on 2026-12-11 and
stored outside the repository with offline backups. The GitHub `release` environment holds the
keystore, alias, and passwords as secrets. Release `0.1.4` also disables AGP's Play-only dependency
metadata signing block, which F-Droid's binary scanner rejects and which is not reproducible.

## Decision

We will sign every Android release with one durable release key.

- The key is a 4096-bit RSA key in a PKCS12 keystore with alias `pairwise`, valid for 10000 days.
- The keystore and passwords live outside the repository and are backed up offline.
- GitHub Actions stores the base64 keystore, alias, and passwords as secrets in the protected
  `release` environment.
- `.github/workflows/release-android.yml` decodes the keystore into runner-local temporary
  storage, signs the release APK, verifies its signature and embedded version, and deletes the
  temporary copy.
- Release `0.1.3` is the first build signed with this key. The `0.1.2` test build must be
  uninstalled before installing `0.1.3` or later because the signature changed.
- Release `0.1.4` is the first F-Droid submission. Its metadata uses `Binaries` and
  `AllowedAPKSigningKeys` with this certificate's SHA-256 fingerprint, so F-Droid publishes the
  upstream-signed APK after verifying the reproducible build.

## Considered alternatives

- **Continue using disposable debug keys.** No secret management, but no supported updates and no
  stable publisher identity.
- **Let F-Droid sign the app permanently.** Simplest F-Droid path, but it makes F-Droid the
  signing identity for all users and prevents moving to an upstream-signed build without a
  reinstall.
- **Use Play App Signing.** Requires Google Play and a different distribution relationship; the
  app is currently distributed through GitHub Releases and F-Droid.
- **Generate a key per release.** Makes every update incompatible and is not a release strategy.

## Consequences

**Positive**

- Android updates can share one stable publisher identity.
- F-Droid publishes the upstream-signed APK after reproducibility verification.
- The signing material is not in the repository or workflow logs.

**Negative**

- Losing the keystore or passwords permanently prevents updates with the same identity.
- The key must be backed up securely and handled outside normal source control.
- The `0.1.2` test installations cannot upgrade in place to `0.1.3`.

**Neutral / follow-ups**

- Reproducibility is verified with `apksigcopier compare --unsigned` against the F-Droid buildserver.
  Keep `Binaries` and `AllowedAPKSigningKeys` in sync with the release certificate.
- `androidApp/build.gradle.kts` disables AGP's Play-only dependency metadata block because F-Droid's
  binary scanner rejects it and the block is not reproducible.
- Rotate only by accepting a new signing identity and requiring users to reinstall.

## Confirmation

- `.github/workflows/release-android.yml` decodes `ANDROID_KEYSTORE_BASE64` and uses
  `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` from the
  `release` environment.
- `androidApp/build.gradle.kts` configures release signing when the `PAIRWISE_RELEASE_*`
  environment variables are present.
- `gradle.properties` and `Config.xcconfig` contain the `0.1.4` / `104` release values.
- `fastlane/metadata/android/en-US/changelogs/104.txt` explains the F-Droid rebuild.
- `androidApp/build.gradle.kts` disables `dependenciesInfo` for APKs and bundles.

## References

- [ADR-0022](0022-tag-driven-android-releases.md)
- [F-Droid reproducible builds](https://f-droid.org/en/docs/Reproducible_Builds/)
- [Android app signing](https://developer.android.com/studio/publish/app-signing)
- `.github/workflows/release-android.yml`, `androidApp/build.gradle.kts`,
  `gradle.properties`, `iosApp/Configuration/Config.xcconfig`
