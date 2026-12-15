# ADR-0024: Use one pairwise URL contract for deep links

- **Status:** Accepted
- **Recorded:** 2026-12-15
- **Decided:** 2026-12-15
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

Both mobile widgets open a pair in the app, but they reached the app differently:

- iOS registered the `pairwise` URL scheme in `Info.plist`, parsed
  `pairwise://pair/<BASE>/<QUOTE>?screen=detail` in the SwiftUI host, and passed the pair into the
  shared Compose controller.
- Android had no `VIEW` intent filter. Its widget put the pair in intent extras on the normal
  launch intent, and `MainActivity` read and consumed those extras.

Both paths worked, but only iOS accepted a link from an external source. The KMP review recorded
the asymmetry as finding 24: the same link could not be used on both platforms, and the two
mechanisms had to be maintained separately. The app still has hand-rolled navigation with no
deep-link graph, so the fix should be a URL contract over the existing routes, not a navigation
library.

## Decision

We will use one URL contract on both mobile platforms.

- The canonical link is `pairwise://pair/<BASE>/<QUOTE>?screen=detail`.
- `screen=detail` opens the pair's detail screen. Without it, the pair is selected and the detail
  screen is not opened.
- Both apps register the `pairwise` scheme. Android adds a `VIEW` intent filter for scheme
  `pairwise` and host `pair` to `MainActivity`.
- Both widgets open the URL. The Android widget no longer creates an extras-only launch intent for
  new taps.
- `PairwiseDeepLink` in `shared` is the app-side parser and builder. Android uses it directly; the
  iOS host calls it through the `Shared` framework.
- The iOS widget builds the same URL in a small Swift helper because the extension links
  `Networking`, not the full `Shared` framework. Its test asserts the canonical string.
- Android still reads the old `EXTRA_BASE`, `EXTRA_QUOTE`, and `EXTRA_OPEN_DETAIL` values so
  widgets placed before the migration keep working. The fallback is removed in a later release.
- A link accepts any three-letter currency code, not only the curated widget list. The app's normal
  load and error handling covers a code the service does not publish.

## Considered alternatives

- **Keep the intent-extras path and document the asymmetry.** The smallest change, but external
  links remain impossible on Android and the two platforms keep separate contracts.
- **Use HTTPS App Links and Universal Links.** Verified links are the right answer when the link
  must be owned by a domain or carry sensitive actions. They need a controlled domain, association
  files, and signing setup that this project does not have.
- **Keep separate Android and iOS parsers.** The platforms could share only the URL format in
  documentation, but validation and edge cases would drift.
- **Adopt Navigation 3 deep links.** The app has two destinations and no navigation graph; a
  navigation library is more machinery than this contract needs.
- **Support only widget taps.** Avoids a public URL surface but does not solve external links or
  parity.

## Consequences

**Positive**

- A widget tap and an external link follow one path on both platforms.
- The app-side parser and validation live in shared Kotlin and run in the existing multi-target
  test matrix.
- Android and iOS no longer need separate deep-link code paths in the app host.
- Existing Android widgets keep working through the extras fallback.

**Negative**

- A custom scheme is not verified. Another app can register `pairwise` and compete for the link.
  The link only selects a pair, so this is acceptable for now; move to verified links if the
  contract ever carries a sensitive action.
- iOS keeps a small URL builder in Swift, so the canonical string exists in both Kotlin and Swift.
  Tests on both sides assert the same literal.
- The legacy Android extras remain until placed widgets refresh.
- The web and desktop hosts still do not route URLs; that remains the ADR-0010 follow-up.
- A new iOS link recreates the Compose controller, so a link without `screen=detail` returns to
  the rates board and transient UI state is not preserved across links. Android delivers a new
  intent without recreating the activity, so a warm link without `screen=detail` keeps the current
  screen.

**Neutral / follow-ups**

- Remove the Android extras readers after a release in which widgets have refreshed.
- Revisit HTTPS App Links and Universal Links if the app gains a domain or a link that changes
  state beyond pair selection.
- If web routing is added later, it should reuse the same path and query shape.

## Confirmation

- `androidApp/src/main/AndroidManifest.xml` declares the `pairwise`/`pair` `VIEW` filter.
- `MainActivity` parses `intent.data` with `PairwiseDeepLink` before falling back to extras.
- `WidgetDeepLink.launchIntent` produces an `ACTION_VIEW` intent with the canonical URL.
- `iosApp/iosApp/ContentView.swift` parses links with `PairwiseDeepLink.shared.parse`.
- `iosApp/PairwiseWidget/WidgetDeepLink.swift` builds the widget URL.
- `PairwiseDeepLinkTest` covers parsing and building on every shared target.
- `MainActivityDeepLinkTest` covers URL launches, new intents, and manifest resolution.
- `WidgetDeepLinkTests.swift` asserts the iOS widget URL.
- Manual checks:
  `adb shell am start -a android.intent.action.VIEW -d "pairwise://pair/GBP/CHF?screen=detail"`
  and `xcrun simctl openurl booted "pairwise://pair/GBP/CHF?screen=detail"`.

## References

- [ADR-0010](0010-hand-rolled-navigation.md),
  [ADR-0014](0014-widgets-as-separate-platform-surfaces.md),
  [ADR-0016](0016-jvm-first-testing-strategy.md)
- `shared/src/commonMain/kotlin/uk/org/tomek/pairwise/deeplink/PairwiseDeepLink.kt`
- `androidApp/src/main/kotlin/uk/org/tomek/pairwise/MainActivity.kt`
- `androidWidget/src/main/kotlin/uk/org/tomek/pairwise/widget/WidgetDeepLink.kt`
- `iosApp/iosApp/ContentView.swift`, `iosApp/PairwiseWidget/WidgetDeepLink.swift`
- `docs/kmp-audit.md`, finding 24
