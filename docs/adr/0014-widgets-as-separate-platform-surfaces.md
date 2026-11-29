# ADR-0014: Ship widgets as separate platform surfaces over a shared facade

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-13
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

Home-screen widgets are part of the product on both mobile platforms. A widget must render before
any network call completes, show the latest rate and the day-over-day change for a pair the user
chose, refresh in the background, and keep a useful value when a refresh fails. Tapping it opens
the detail screen for that pair.

The two platforms provide different widget systems:

- Android: Glance (Compose-style) with `AppWidgetProvider`, remote views, and WorkManager.
- iOS: WidgetKit with timeline providers and App Intents.

There is no shared widget runtime. The shared code can provide the data and formatting, but each
platform must own its UI, refresh scheduling, and configuration UI.

## Decision

We will build each widget natively and share only a Compose-free data facade.

**Shared**

- `WidgetRates` lives in `shared:networking` and exposes `snapshot(base, quote)`,
  `snapshotResult(base, quote)`, and the curated `currencies()` list. It uses the same repository
  and `BoardBuilder` as the app, so rates and deltas agree.
- The widget snapshot uses the one-week window and returns whether a failure is retryable.
- `WidgetCurrency`/`WidgetCurrencies` define the curated picker list.

**Android**

- `androidWidget` is a separate Android library with Glance, WorkManager, the receiver, the
  configuration activity, per-widget preferences, and a per-pair snapshot cache.
- The widget uses `SizeMode.Exact` and switches between compact, small, and medium arrangements
  based on `LocalSize`.
- `WidgetUpdateWorker` owns the network call so the receiver returns within the broadcast budget.
  It fetches each distinct pair once, writes snapshots into Glance state, and recomposes all
  instances.
- A 30-minute freshness window prevents repeated foreground refreshes; a periodic worker runs
  roughly every three hours. Work is constrained to a connected network and uses exponential
  backoff.
- Permanent failures (for example `NotFound`) do not retry; transient failures do. The last good
  snapshot stays visible.
- The app only calls `WidgetRefreshScheduler` on foreground; it does not know about WorkManager or
  the worker class.
- A composition failure falls back to a simple `RemoteViews` message instead of a blank cell.

**iOS**

- The WidgetKit extension uses `AppIntentConfiguration` with `PairSelectionIntent`, so each widget
  instance stores its own pair and no App Group is required.
- `WidgetRateClient` bridges the Kotlin `WidgetRates.snapshot` callback API into Swift async.
- The extension caches the last good `WidgetRate` in its own `UserDefaults`.
- The timeline refreshes roughly every three hours and reloads when the app becomes active.
- Tapping opens `pairwise://pair/<base>/<quote>?screen=detail`; the SwiftUI host handles the URL
  and passes the pair into `MainViewController`.

## Considered alternatives

- **No widgets.** Removes a shipped feature and the background-refresh complexity.
- **Android `RemoteViews` instead of Glance.** Glance lets the widget share Compose idioms and the
  project's formatting, and has a testing story. `RemoteViews` would mean hand-built XML layouts.
- **Render the shared Compose UI in the widget.** Neither Glance nor WidgetKit can host the shared
  Compose UI; the widget systems have their own composition models and memory limits.
- **Use an App Group on iOS.** Only needed if the app and extension must share stored data. The
  App Intent configuration stores the pair per instance, and the extension caches its own value, so
  the group and its entitlement are unnecessary.
- **Server push for refreshes.** No backend exists; the app reads a public API. WorkManager and
  WidgetKit timelines are the platform-native scheduling mechanisms.
- **One widget configuration shared by all instances.** The platforms support per-instance
  configuration, and users expect to place different pairs side by side.

## Consequences

**Positive**

- Each widget uses the platform's native lifecycle, layout, and configuration UI.
- The app and widgets agree on the latest rate and delta because they share `BoardBuilder`.
- The iOS extension does not link Compose; it depends only on the `Networking` framework.
- The widget renders immediately from cache and keeps a last-good value when offline.
- The Android receiver stays within its broadcast budget because the worker owns the network.
- The Android app depends on the widget module through a small public surface
  (`WidgetRefreshScheduler` and `WidgetDeepLink`), not its internals.

**Negative**

- Two widget implementations to maintain, with duplicated formatting, caching, and deep-link
  handling.
- Background refresh is best-effort on both platforms; the three-hour cadence is not guaranteed.
- Android stores widget preferences in the app's preferences file and the snapshot cache in
  `SharedPreferences`, adding keys that must be kept compatible.
- The iOS cache is separate from the app and the Android cache; the three stores can disagree
  temporarily.
- Deep-link handling is asymmetric: Android uses intent extras on the launcher activity, while iOS
  uses a `pairwise://` URL handled by the SwiftUI host.

**Neutral / follow-ups**

- If the widgets need app-owned data beyond a snapshot, the iOS App Group decision returns.
- If a third widget platform appears, the `WidgetRates` facade is the reusable part; the UI and
  scheduling will still be platform-specific.

## Confirmation

- `WidgetRatesTest` covers the facade's success, retryable failure, and curated currency list.
- `PairwiseWidgetContentTest` and `WidgetPreferencesTest` cover the Android content and
  preferences; `WidgetSnapshotCacheTest` covers cache encoding, legacy values, and freshness.
- `WidgetConfigScreenTest`, `WidgetDeepLinkTest`, and `MainActivityWidgetLaunchTest` cover the
  Android configuration and launch paths.
- The iOS `PairwiseWidgetTests` scheme covers the widget formatter.
- The Android manifest declares the receiver and configuration activity; the iOS project declares
  the widget extension.

## References

- [ADR-0007](0007-ktor-networking-and-typed-errors.md),
  [ADR-0008](0008-no-application-level-cache.md),
  [ADR-0015](0015-separate-ios-networking-framework.md)
- `shared/networking/src/commonMain/kotlin/uk/org/tomek/pairwise/networking/widget/WidgetRates.kt`
- `androidWidget/src/main/kotlin/uk/org/tomek/pairwise/widget/`
- `iosApp/PairwiseWidget/`
- `androidApp/src/main/kotlin/uk/org/tomek/pairwise/MainActivity.kt`
