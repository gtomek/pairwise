# Architecture decision records

This directory records the architecturally significant decisions behind Pairwise, the currency
rates app in this repository. An ADR explains **why** a choice was made, what alternatives were
rejected, and what the choice costs. The code explains what the choice looks like today.

## What belongs here

Record a decision when it affects one of these:

- the shape of the project or its modules,
- the contract between shared code and a platform,
- a dependency that is hard to replace,
- a non-functional requirement such as offline behavior, performance, or release process,
- a convention that reviewers are expected to enforce.

Do not record routine implementation details, library patch upgrades, or decisions that are
fully explained by a single code comment.

## Statuses

- **Proposed** — written and under discussion; not yet binding.
- **Accepted** — in force. Accepted records are immutable except for typo and link fixes.
- **Rejected** — considered and declined; kept so the reasoning is visible.
- **Deprecated** — no longer applies, with no replacement.
- **Superseded by ADR-NNNN** — replaced by a newer record.

When a decision changes, add a new ADR. Do not rewrite the accepted one. The value of the log
is that both the old and the new rationale remain visible.

Substantive corrections to a record that has not yet been merged are applied in place. After merge,
accepted records are immutable; change them by superseding.

## Numbering and naming

- Numbers are four digits, monotonic, and never reused.
- Files are named `NNNN-short-kebab-title.md`; dates live in the record's metadata header, not the
  filename.
- One decision per record. Link related records instead of bundling them.

## Adding an ADR

1. Copy [`template.md`](template.md) to the next free number.
2. Fill in the context, decision, alternatives, and consequences. Include at least one negative
   consequence; a record with only benefits is advocacy, not a decision record.
3. Link the code paths, commits, or tests that implement and confirm the decision.
4. Add the record to the index below and set its status.
5. If the record supersedes an older one, update the older record's `Superseded by` field.

Before merging, check the record: one decision, at least one rejected alternative, at least one
negative consequence, a testable confirmation, and a date that traces to a commit or an explicit
decision.

## Index

| # | Decision | Status | Decided |
|---|---|---|---|
| [0001](0001-record-architecture-decisions.md) | Record architecture decisions in `docs/adr` | Accepted | 2026-11-29 |
| [0002](0002-kotlin-multiplatform-shared-compose-ui.md) | Build one KMP app with a shared Compose Multiplatform UI | Accepted | 2026-07-11 |
| [0003](0003-shared-module-layout.md) | Split shared code into UI, domain, networking, and persistence modules | Accepted | 2026-08-31 |
| [0004](0004-agp9-kmp-android-library-plugin.md) | Use AGP 9's Kotlin Multiplatform Android library plugin | Accepted | 2026-07-11 |
| [0005](0005-metro-compile-time-di.md) | Use Metro for compile-time dependency injection | Accepted | 2026-11-11 |
| [0006](0006-key-value-storage-boundary.md) | Abstract platform storage behind `KeyValueStore` | Accepted | 2026-11-12 |
| [0007](0007-ktor-networking-and-typed-errors.md) | Use Ktor with per-platform engines and typed repository errors | Accepted | 2026-11-06 |
| [0008](0008-no-application-level-cache.md) | Keep no application-level data cache | Accepted | 2026-11-12 |
| [0009](0009-shared-viewmodels-immutable-state.md) | Use shared ViewModels with immutable `StateFlow` UI state | Accepted | 2026-11-06 |
| [0010](0010-hand-rolled-navigation.md) | Hand-roll navigation and back handling | Accepted | 2026-11-13 |
| [0011](0011-local-adaptive-width-classes.md) | Use local adaptive width classes instead of `material3.adaptive` | Accepted | 2026-11-12 |
| [0012](0012-canvas-rate-chart.md) | Draw the rate chart with Compose `Canvas` | Accepted | 2026-11-13 |
| [0013](0013-compose-resources-localization.md) | Keep user-facing text in Compose resources with parity tests | Accepted | 2026-11-06 |
| [0014](0014-widgets-as-separate-platform-surfaces.md) | Ship widgets as separate platform surfaces over a shared facade | Accepted | 2026-11-13 |
| [0015](0015-separate-ios-networking-framework.md) | Build a separate static `Networking` framework for the iOS widget | Accepted | 2026-11-13 |
| [0016](0016-jvm-first-testing-strategy.md) | Use a JVM-first test strategy with thin device suites | Accepted | 2026-11-14 |
| [0017](0017-detekt-ktlint-quality-gate.md) | Gate quality with detekt and the ktlint ruleset | Accepted | 2026-11-14 |
| [0018](0018-single-semantic-version.md) | Use one semantic version and a manual release process | Superseded by ADR-0022 | 2026-11-14 |
| [0019](0019-web-wasm-primary-js-fallback.md) | Ship the web build as Wasm with a JS fallback | Superseded by ADR-0021 | 2026-07-11 |
| [0020](0020-curated-widget-currency-list.md) | Offer a curated currency list in widget configuration | Accepted | 2026-11-13 |
| [0021](0021-web-compatibility-distribution.md) | Publish the Compose compatibility browser distribution | Accepted | 2026-11-29 |
| [0022](0022-tag-driven-android-releases.md) | Automate Android releases with disposable test signing | Superseded by ADR-0023 | 2026-11-29 |
| [0023](0023-durable-android-release-key.md) | Use a durable Android release signing key | Accepted | 2026-12-11 |
| [0024](0024-pairwise-url-deep-links.md) | Use one `pairwise://` URL contract for deep links | Accepted | 2026-12-15 |

## Retroactive records

Records 0002–0020 describe decisions that were already implemented before this directory
existed. They are marked **Accepted** and carry a `Decided` date taken from the commit that
introduced the decision where one exists. The `Recorded` date is 2026-11-29 for all of them.
If a decision cannot be dated from history, use `—` and explain it in Context.

`Decided` is the commit date that introduced the decision. For 0002, 0004, and 0019 it is the
initial scaffold commit; for 0003 it is the first module split. The Context explains the nuance.

Retroactive records are a reconstruction, not a transcript. If one misstates the original
reasoning, correct it with a new ADR rather than editing history.

## KMP alignment review

The decisions were compared against current Kotlin Multiplatform guidance. The review, its
verdicts, and the follow-up backlog live in [docs/kmp-audit.md](../kmp-audit.md).

## Sources

- Michael Nygard, [Documenting Architecture Decisions](https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions) (2011).
- [Architecture decision record](https://architecture-decision-record.github.io/) and
  [ADR templates](https://adr.github.io/adr-templates/).
- [MADR](https://adr.github.io/madr/) — the source of the status lifecycle and the
  "considered options" emphasis.
