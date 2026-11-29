# ADR-0012: Draw the rate chart with Compose `Canvas`

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-13
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The detail screen needs a rate chart across five ranges (1W, 1M, 3M, 1Y, 5Y). It is not a generic
chart: the design calls for a filled area under the line, four horizontal grid lines with padding,
a crosshair that follows a drag, a tap, or the arrow keys, and a tooltip painted inside the chart
card and clamped to its bounds. The chart also has to work with touch, mouse, and keyboard input on
four platforms.

KMP chart libraries exist (Vico, KoalaPlot, and others), but their feature sets, styling hooks, and
platform support vary. The app's chart is one screen with a specific visual language; adopting a
library would mean adapting its theming and interaction model to the design, and depending on its
KMP coverage.

The series statistics (high, low, average, spread) are domain logic and can be tested separately
from the drawing.

## Decision

We will draw the chart directly with Compose `Canvas`.

- `RateChart` computes the plot bounds from the series, pads the vertical span by 8% for the grid,
  draws the grid, the area, and the line, and overlays a crosshair and tooltip.
- Text is drawn with `rememberTextMeasurer` and `drawText`, so labels and the tooltip stay in the
  same canvas and no second layout pass is needed.
- Pointer input uses `detectDragGestures` and `detectTapGestures`; keyboard input uses
  `onKeyEvent` with the arrow keys. The chart is focusable.
- Semantics expose a content description and a state description that includes the selected point,
  so the chart is not an opaque canvas to accessibility services.
- Period selection and window computation live in `ChartPeriod`; statistics live in
  `SeriesStatsCalculator`. Both are pure domain code with tests.
- The tooltip is localized through Compose resources and the shared formatters.

## Considered alternatives

- **Vico.** A capable Compose chart library with KMP support. It would provide axes, gestures, and
  animations, but the app would trade direct control of the design for configuration and would
  depend on the library's rendering and accessibility choices.
- **KoalaPlot.** Similar trade-off: a good general chart API, but the design-specific crosshair and
  tooltip would still need custom work.
- **MPAndroidChart.** Android-only, so it cannot back the shared screen.
- **A WebView or platform-native chart.** Would break the shared UI and require four
  implementations.
- **Skia directly.** Compose `Canvas` already sits on Skia; dropping to the lower-level API adds
  code without removing a dependency.
- **A sparkline with no interaction.** Much less code, but the crosshair, tooltip, and keyboard
  inspection are part of the feature.

## Consequences

**Positive**

- No chart dependency; the drawing matches the design exactly.
- The chart works on all four platforms with the same code.
- The interaction model is explicit: drag, tap, arrow keys, and a focusable chart.
- Domain calculations are separate and tested without rendering.
- Text and tooltip stay inside the canvas, avoiding a layout pass per pointer move.

**Negative**

- The chart is hand-maintained. Axis ticks, label collision, animation, zoom, and panning are the
  app's responsibility if they are added.
- The drawing code is one of the larger composables in the project and needs care when the design
  changes.
- Accessibility is limited to semantics on a canvas; a native chart with per-point nodes would
  expose more structure.
- Visual regressions are not caught by the current semantic UI tests. Screenshot tests or a
  dedicated chart test would be needed to protect the geometry.

**Neutral / follow-ups**

- If the chart grows into a general-purpose component or needs animations, evaluate Vico or
  KoalaPlot again with the design constraints in hand.
- If visual testing is added, the chart should be one of the first screenshot targets.

## Confirmation

- `RateChart.kt` contains the canvas drawing, gestures, keyboard handling, and semantics.
- `ChartPeriod` and `SeriesStatsCalculator` are pure domain code covered by
  `ChartPeriodTest` and `SeriesStatsTest`.
- `RateDetailScreen` selects the period and passes the series to `RateChart`.
- The chart's tooltip strings are in Compose resources and covered by the translation parity test.

## References

- [ADR-0007](0007-ktor-networking-and-typed-errors.md),
  [ADR-0009](0009-shared-viewmodels-immutable-state.md),
  [ADR-0013](0013-compose-resources-localization.md)
- `shared/src/commonMain/kotlin/uk/org/tomek/pairwise/ui/detail/RateChart.kt`
- `shared/domain/src/commonMain/kotlin/uk/org/tomek/pairwise/domain/rates/ChartPeriod.kt`
- `shared/domain/src/commonMain/kotlin/uk/org/tomek/pairwise/domain/rates/SeriesStats.kt`
