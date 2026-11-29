# ADR-0008: Keep no application-level data cache

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-12
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

The app displays daily reference rates. The board, the detail chart, and the converter all read
from the Frankfurter service. The data changes on working days and the product is a viewer, not an
editor: there is no user-generated data and no write path to reconcile.

There is still a persistence requirement, but it is narrow:

- the selected currency pair should survive a restart,
- the widgets must render before a background refresh and keep a useful value when offline.

The first requirement is solved by `PairPreferences` ([ADR-0006](0006-key-value-storage-boundary.md)).
The second is solved inside the widget modules by a per-pair snapshot cache. Neither requires the
shared app to own a database or an offline store.

The question is whether the app should also cache the board and detail series. Caching would make
launches faster and enable offline viewing, but it adds schema, invalidation, and staleness rules.
For daily rates, a stale board can be worse than a visible loading state because the user cannot
tell how old the number is.

The no-cache policy was implicit from the first implementation. The 2026-11-12 date marks pair
persistence making the persistence boundary explicit, not the introduction of the policy.

## Decision

We will not keep an application-level data cache.

- The board and detail results live in the view-model state only. They are discarded when the
  process dies or the request is superseded.
- The selected pair is persisted through `PairPreferences`.
- Widgets keep a last-successful `PairSnapshot` per pair, with a 30-minute freshness window for
  foreground refreshes and a roughly three-hour periodic refresh. That cache belongs to the widget
  modules, not to the shared app.
- A manual refresh keeps the current `Data` state visible and marks `isRefreshing`/`refreshFailed`
  instead of flashing a full-screen loading state.
- Switching the base currency discards the old board because rates quoted in the previous base must
  not be shown under the new one.

## Considered alternatives

- **SQLDelight or Room cache for the board and series.** The standard offline-first approach. It
  would enable offline viewing and instant repeat visits, but it adds a database, a schema, and
  invalidation logic for data that is only valid for a day.
- **HTTP cache through Ktor's cache plugin or cache headers.** Cheap to add, but it caches
  transport responses rather than domain state. The UI would still need a policy for showing stale
  data, and the cache would be invisible to the view models.
- **A DataStore snapshot of the last board.** Simpler than a database, but it needs the same
  staleness decision and encoding work as the widget cache, in a module that currently has no
  serialization dependency.
- **Offline-first by default.** A larger product change: every screen would need a "last updated"
  affordance and a sync policy. The current product promise is current rates, not offline rates.
- **No persistence at all.** This would drop the pair restoration and the widget's last-good
  behavior, both of which are visible quality features.

## Consequences

**Positive**

- The app has no schema, migration, or cache-invalidation surface.
- The displayed rate is always the result of a request made in this session, so there is no
  ambiguity about freshness.
- The code paths are small: a repository call, a `Result`, and a state update.
- The widget cache is isolated to the surface that actually needs to render before the network.

**Negative**

- Every cold launch needs the network for the board. On a slow or offline connection the user sees
  a loading state or an error, not yesterday's rates.
- Repeated visits re-fetch data that has not changed since the last visit.
- The detail screen re-fetches its series when reopened, and switching chart periods issues a new
  request each time.
- There is no offline mode at all outside the widgets.

**Neutral / follow-ups**

- If offline viewing becomes a product requirement, the likely direction is SQLDelight with a
  "last updated" timestamp and an explicit stale-data affordance. That would be a new ADR.
- The widget cache is deliberately not shared with the app; the app does not read it.

## Confirmation

- `ExchangeRatesViewModel` and `RateDetailViewModel` hold results in `MutableStateFlow` only.
- No repository implementation writes board or series data to storage.
- `WidgetSnapshotCache` and `WidgetPreferences` are internal to `androidWidget`; the iOS extension
  has its own `WidgetRateCache`.
- `PairPreferences` is the only shared persistence contract used by the app.

## References

- [ADR-0006](0006-key-value-storage-boundary.md),
  [ADR-0007](0007-ktor-networking-and-typed-errors.md),
  [ADR-0014](0014-widgets-as-separate-platform-surfaces.md)
- `ExchangeRatesViewModel.kt`, `RateDetailViewModel.kt`, `WidgetSnapshotCache.kt`
