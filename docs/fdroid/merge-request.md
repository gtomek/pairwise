# F-Droid merge request: Pairwise

## Title

```text
New app: Pairwise
```

## Description

Copy the section below into the GitLab merge request description.

---

## Abstract for new app inclusion

### Summary and usage

Pairwise is a lightweight currency-rate viewer for Android, built with Kotlin
Multiplatform and Compose. It shows current exchange rates, historical charts,
series statistics and conversion, plus a home-screen widget for a selected pair.

Typical use:

- Choose a base and quote currency on the rates board.
- Open a pair to see its latest rate, daily change, chart ranges from one week
  to five years, statistics and a converter.
- Add the home-screen widget and configure its pair from the launcher.

The app declares `INTERNET` plus the standard permissions needed for its network and widget
features (`ACCESS_NETWORK_STATE`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`). It
contains no advertising, analytics, crash reporting, Play Services or Firebase. Rates come from the
open-source, MIT-licensed Frankfurter API.

### Screenshots

![Rates board](https://raw.githubusercontent.com/gtomek/pairwise/v0.1.6/fastlane/metadata/android/en-US/images/phoneScreenshots/1.png)

![Rate detail and chart](https://raw.githubusercontent.com/gtomek/pairwise/v0.1.6/fastlane/metadata/android/en-US/images/phoneScreenshots/2.png)

![Pair picker](https://raw.githubusercontent.com/gtomek/pairwise/v0.1.6/fastlane/metadata/android/en-US/images/phoneScreenshots/3.png)

### Why this app

I wanted a compact, privacy-respecting currency-rate viewer with a home-screen
widget and a consistent interface across platforms. Pairwise shares its UI and
business logic across Android, iOS, desktop and the web from one Kotlin
Multiplatform codebase. The Android app keeps the same board and chart logic as
the widget, so both surfaces agree on the latest rate and daily change.

Compared with simpler converters, the app combines a searchable rates board,
historical charts, series statistics, a converter and a configurable widget
without accounts, ads, analytics or an API key.

The metadata declares `TetheredNet` because the Frankfurter endpoint is
currently fixed in code. Frankfurter is open source and self-hostable, but the
app does not yet expose an API-server setting.

## Checklist

### Policy

- [x] The app complies with the inclusion policy. It has been publicly
  developed since July 2026, so the three-month quality requirement is met.
- [x] The original app author has been notified and does not oppose inclusion.
  I am the author.
- [x] The upstream repository contains Fastlane metadata in
  `fastlane/metadata/android/en-US/`, including summary, description, icon,
  screenshots and the changelog for version code 106.

### Docs

- [x] I have read the fdroiddata contributing guide.
- [x] The metadata follows the project templates and the F-Droid metadata
  reference.
- [x] I have read the Quick Start Guide.

### Merge Request Setup

- [x] The title follows the requested format.
- [x] The fork is public and the source branch is unprotected.
- [x] I have read the Git guide. No rebase was performed.
- [x] There is no related RFP or fdroiddata issue to reference.
- [x] This MR contains one app only.

### Metadata

- [x] Metadata is at `metadata/uk.org.tomek.pairwise.yml`.
- [x] The metadata is valid YAML and uses LF line endings.
- [x] No upstream descriptions, screenshots or images were added to this MR;
  those are provided by the upstream Fastlane metadata.
- [x] Version 0.1.6 is tagged `v0.1.6`, and auto-update is enabled with
  `AutoUpdateMode: Version` and `UpdateCheckMode: Tags`.
- [x] The upstream issue tracker and author contact information are provided.
- [x] `AuthorName` is set.
- [x] There are no external repositories requiring submodules.
- [x] Reproducible builds are enabled. `Binaries` points at the signed GitHub
  release, and `AllowedAPKSigningKeys` pins the durable release certificate
  (`edde5bef35edd51383d049816a542a5f729823c97d48893d9a09c0876b3c9af3`). I
  compared the unsigned F-Droid rebuild with the GitHub APK using
  `apksigcopier compare --unsigned`.
- [x] ABI splits are not needed; the universal APK is approximately 4.5 MB.
- [x] Only the latest version is present in the metadata.
- [x] There are no disabled versions.
- [x] The build commit is the full 40-character hash.

### Pipeline

- [x] The complete pipeline passes:
  https://gitlab.com/gtomek/fdroiddata/-/pipelines/3186809032
- [x] No unresolved warnings or errors remain. The recipe removes the Foojay
  toolchain resolver in `prebuild` because the F-Droid scanner flags it; the
  build server provides JDK 21.
- [x] No CI payment or phone verification is required.

/label ~"New App"

---

## Notes before submitting

- Remove the template's final `Closes rfp#...` line because there is no RFP
  issue.
- Keep the source branch `uk.org.tomek.pairwise` and target `fdroid/fdroiddata:master`.
- Do not add this file, screenshots or any other unrelated files to the
  fdroiddata MR. The MR should contain only
  `metadata/uk.org.tomek.pairwise.yml`.
- Version 0.1.4 was a rebuild of 0.1.3 that disabled AGP's Play-only dependency
  metadata signing block, which `fdroid scanner` rejected in the upstream APK.
  Version 0.1.5 added Android `pairwise://` deep links. Version 0.1.6 keeps that recipe and adds the system-aware dark theme with a remembered light/dark toggle.
- The fdroiddata branch ends at the commit that updates the recipe to 0.1.6.
