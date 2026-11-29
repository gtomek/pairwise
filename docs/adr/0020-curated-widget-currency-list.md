# ADR-0020: Offer a curated currency list in widget configuration

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-13
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

A widget has to be configured before it can show a rate, and configuration happens in a platform
surface outside the app: the Android configuration activity launched from the launcher, and the
WidgetKit `AppIntentConfiguration` sheet on iOS.

At that moment the app may never have run, the service may be unreachable, and the system UI has
little patience for a spinner. The picker therefore cannot depend on a network call.

The rates board takes the opposite approach: it loads the full currency catalogue from
Frankfurter at runtime and shows every code the service publishes. That catalogue is not a good
fit for a widget picker either. Widgets render flags from bundled image assets, and the service
catalogue contains codes with no bundled flag, so the picker would show placeholders.

The widget also needs a stable ordering. The app orders currencies with `CurrencyPriority`; the
picker should match so the same currency is in the same place on both surfaces.

## Decision

We will ship a curated currency list for widget configuration instead of using the service
catalogue.

- `WidgetCurrencies` in `shared:domain` is the single source of truth: 33 currencies, each with an
  ISO 4217 code, an English display name, and an ISO 3166-1 alpha-2 flag code.
- The list is ordered with `CurrencyPriority`, so the picker matches the rates board.
- Both platforms read the same list: Android's `WidgetConfigScreen` uses it directly, and iOS
  reads it through `WidgetRates.currencies()` so the extension does not link the domain module
  directly.
- The rates board keeps showing the full service catalogue; the curated list is only for widget
  configuration.
- A currency is only in the list if a flag asset is bundled for it. Flags are platform assets
  (`androidWidget/src/main/res/drawable-nodpi` and
  `iosApp/PairwiseWidget/Assets.xcassets/Flags`), so the codes are shared but the images are not.

## Considered alternatives

- **Load the catalogue from the service in the picker.** Keeps one list and one source of truth,
  but adds a network dependency to a system configuration screen, fails when offline, and is slow
  on first use.
- **Reuse the board's full catalogue.** Removes the second list, but the picker would show
  currencies with no bundled flag, and it still needs a network call before the app has run.
- **Let the user type an arbitrary ISO code.** No network, but no validation, no flag, and a poor
  experience in a small configuration sheet.
- **Generate the curated list from the service at build time.** Keeps the list current and still
  ships it statically, but adds a generation step and a flag-bundling pipeline for a list that
  changes rarely.
- **Share one flag asset set across platforms.** Not practical: Android and iOS use different
  asset formats and catalogs.

## Consequences

**Positive**

- Widget configuration works offline and instantly, even before the app has ever run.
- Every offered currency has a flag, so the picker never shows a placeholder.
- Android and iOS offer the same list in the same order, and that order matches the app.
- The widget extension keeps its narrow dependency: it reads the list through `WidgetRates`
  rather than linking the domain module directly.

**Negative**

- There are two currency catalogues. A currency the service adds is unavailable in a widget until
  someone edits `WidgetCurrencies` and adds a flag asset.
- The curated names are hardcoded English and are not localized, unlike the rest of the widget
  chrome. Translating them would mean a localized name table per platform.
- The list is a product judgement. "Common currencies" is not a rule the code can enforce, so the
  set will drift as the product's audience changes.
- The flag assets add a small amount of binary size to the widget.

**Neutral / follow-ups**

- If widget configuration ever needs the full catalogue, generate `WidgetCurrencies` from the
  service and bundle flags with a script. That would be a new decision.
- Adding a currency means adding it to `WidgetCurrencies`, adding the flag on both platforms, and
  updating `WidgetCurrenciesTest`.

## Confirmation

- `shared/domain/src/commonMain/kotlin/uk/org/tomek/pairwise/domain/model/WidgetCurrency.kt`
  defines the list.
- `WidgetRates.currencies()` exposes it to the iOS extension.
- `androidWidget/src/main/kotlin/uk/org/tomek/pairwise/widget/WidgetConfigScreen.kt` and
  `iosApp/PairwiseWidget/PairSelectionIntent.swift` both consume it.
- `WidgetCurrenciesTest` covers lookup, flag resolution, and ordering.
- The README documents that widget configuration offers a curated set while the board shows the
  full catalogue.

## References

- [ADR-0014](0014-widgets-as-separate-platform-surfaces.md),
  [ADR-0015](0015-separate-ios-networking-framework.md)
- `WidgetCurrency.kt`, `WidgetRates.kt`, `WidgetConfigScreen.kt`, `PairSelectionIntent.swift`
- Commit `65a0f9a` — add home screen rate widgets for Android and iOS
