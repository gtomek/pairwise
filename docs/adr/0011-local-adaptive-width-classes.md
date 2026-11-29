# ADR-0011: Use local adaptive width classes instead of `material3.adaptive`

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-12
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The same Compose UI runs on a phone, a tablet, a desktop window, and a browser tab. The design is
phone-first, but the wide layouts should not be a 360 dp strip in the middle of a 1440 px window.
The rates board has a natural two-pane arrangement at wide widths: summary and search on the left,
the scrolling rate list on the right.

Material 3 defines window width classes with compact below 600 dp, medium from 600 to 839 dp, and
expanded at 840 dp and above. The app can either take `androidx.compose.material3.adaptive`, use a
platform window-size API, or implement the same thresholds locally.

The app does not otherwise need adaptive navigation, pane scaffolds, or foldable posture APIs. The
desktop window is also capped by a minimum size so the design never collapses below 360 dp.

## Decision

We will derive a local width class from the composition's available width and provide it through a
`CompositionLocal`.

- `PairwiseWidthClass` is an enum with `Compact`, `Medium`, and `Expanded`, using the Material 3
  cut-offs.
- `PairwiseAppFrame` uses `BoxWithConstraints`, computes the class from `maxWidth`, and caps the
  content at 520 dp (compact), 720 dp (medium), or 1080 dp (expanded).
- The class is provided through `LocalPairwiseWidthClass`, a `staticCompositionLocalOf` that
  defaults to `Compact` for previews and tests.
- `ExchangeRatesScreen` switches to a two-pane row when the class is `Expanded`; compact and medium
  use the single scrolling column with pull-to-refresh.
- The desktop window enforces a 360 × 480 minimum so the app bar and rows keep their design width.

## Considered alternatives

- **Use `androidx.compose.material3.adaptive`.** The official adaptive library, with window size
  classes and pane scaffolds. It would remove the local thresholds, but it adds a dependency and a
  second layout model for a single two-pane breakpoint. The current thresholds are copied from the
  same source, so a later migration does not require re-measuring the design.
- **Use Navigation 3 scenes for list-detail.** A strong fit if navigation were library-driven, but
  the app has two destinations and no navigation library
  ([ADR-0010](0010-hand-rolled-navigation.md)). Adopting scenes would pull in the navigation
  decision.
- **Use `WindowSizeClass` from the platform.** Android has `calculateWindowSizeClass`, but the
  shared UI also runs on desktop, iOS, and web. A common width-based class avoids four platform
  implementations.
- **Write separate phone and tablet layouts.** More design control, but it duplicates screens and
  state wiring. The two-pane branch is a layout variation, not a separate screen.

## Consequences

**Positive**

- One code path for all four platforms, with a predictable breakpoint.
- No additional dependency and no platform-specific window-size APIs.
- Previews can force a width class (`CompositionLocalProvider`) without resizing a window.
- Content width caps keep long desktop lines readable and preserve the phone design at large sizes.

**Negative**

- `BoxWithConstraints` creates a subcomposition. At the app frame this happens once, so the cost is
  bounded, but nesting another one inside a scrolling list would be a performance mistake.
- The thresholds are duplicated from Material 3. If the design system changes them, this file must
  be updated manually.
- The class is width-only. It does not know about foldable posture, hinges, or height, so a
  foldable in tabletop mode still gets the width-based layout.
- The two-pane layout is a branch inside the rates screen rather than a reusable pane scaffold, so
  a second list-detail screen would repeat the pattern.

**Neutral / follow-ups**

- The `PairwiseWidthClass` comment already records the migration path to `material3.adaptive`:
  the thresholds match, so switching later is a dependency and API change, not a redesign.
- Revisit if the app gains foldable-specific layouts, more than one adaptive screen, or a
  navigation library with scenes.

## Confirmation

- `PairwiseWidthClass.kt` defines the classes and the Material 3 threshold intent.
- `Layout.kt` computes the class, caps the content, and provides the `CompositionLocal`.
- `ExchangeRatesScreen.kt` branches on `Expanded` and has a wide preview that forces the class.
- `desktopApp/Main.kt` sets the minimum window size.

## References

- [Material 3 window size classes](https://m3.material.io/foundations/layout/applying-layout/window-size-classes)
- [ADR-0010](0010-hand-rolled-navigation.md)
- `shared/src/commonMain/kotlin/uk/org/tomek/pairwise/ui/components/PairwiseWidthClass.kt`
- `shared/src/commonMain/kotlin/uk/org/tomek/pairwise/ui/components/Layout.kt`
- `shared/src/commonMain/kotlin/uk/org/tomek/pairwise/ui/rates/ExchangeRatesScreen.kt`
