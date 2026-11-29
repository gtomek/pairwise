# ADR-0001: Record architecture decisions in `docs/adr`

- **Status:** Accepted
- **Recorded:** 2026-11-29
- **Decided:** 2026-11-29
- **Deciders:** gtomek
- **Supersedes:** —
- **Superseded by:** —

## Context

Pairwise grew from a July 2026 scaffold into a four-platform app with a shared Compose UI, a
compile-time dependency graph, a hand-written networking layer, native widgets, and a release
pipeline. The reasons behind those choices are spread across code comments, commit messages, and
one architecture section in the README.

That is enough to understand *what* the code does, but not *why* it does it that way. A commit
message is only discoverable if you already know which commit to look at. The README explains the
current shape but has no room for rejected alternatives or for the cost of a choice. For a
solo-maintained project, the risk is not a handover meeting; it is re-litigating the same
decision months later without the original constraints.

The repository already has a `docs/` directory for screenshot capture notes, so documentation
has a natural home. The format needs to stay cheap enough to be used: long design documents would
not survive contact with a one-person release cadence.

## Decision

We will keep architecture decision records in `docs/adr/`, one Markdown file per decision, with:

- a four-digit number, a short title, and a status,
- the context and forces that led to the decision,
- the decision itself in active voice,
- the alternatives that were considered,
- positive, negative, and neutral consequences,
- a confirmation section pointing at tests, CI, or code,
- links to related records and the implementing commit.

`docs/adr/README.md` is the index and explains the process. `docs/adr/template.md` is the
starting point. Accepted records are immutable except for typo and link fixes; a changed decision
gets a new record that supersedes the old one. Decisions that predate this directory are recorded
retroactively and say so.

The process is deliberately lightweight: no CLI, no generated site, no required review ceremony.
A record is expected to be roughly one screen long.

## Considered alternatives

- **Keep the README architecture section only.** It is already good, but it documents the current
  state, not the alternatives or the costs. It would grow into an unreadable document if every
  decision were added.
- **Rely on commit messages.** They are precise at the moment of the change and effectively
  undiscoverable later. They also capture the diff, not the reasoning that was rejected.
- **Use a wiki or an external notes app.** Fast to write, but it drifts from the code, has no
  review trail, and is not versioned with the repository.
- **Adopt full MADR with front matter, decision-makers, consulted, and informed.** The extra
  metadata is useful for larger teams; here it would be mostly empty fields and extra maintenance.
- **Write no formal records.** This was the status quo and is the reason for this ADR.

## Consequences

**Positive**

- The rationale survives changes in context and is reviewable alongside the code.
- Rejected alternatives are written down, which makes future re-litigation cheaper and better
  informed.
- The negative consequences make trade-offs explicit instead of implicit.
- The records give a reviewer a checklist for changes that cross module or platform boundaries.

**Negative**

- Documentation is another artifact that can drift from the code. The confirmation section is the
  mitigation, not a guarantee.
- Retroactive records are a reconstruction. They may miss a constraint that mattered at the time.
- Eighteen records in one batch is a large initial read. The index and the audit are intended to
  make the set navigable.

**Neutral / follow-ups**

- Revisit the process at the next major Kotlin or AGP upgrade, not on a calendar schedule.
- If the project gains contributors, add a pull-request checklist item for decisions that meet
  the "what belongs here" criteria.

## Confirmation

- `docs/adr/README.md` indexes every record and links to the template.
- Every record has a status, a recorded date, and a decided date or an explicit `—`.
- Future changes that alter module boundaries, platform contracts, or delivery get a new record
  or supersede an existing one.
- The README links to the index from its architecture section.

## References

- Michael Nygard, [Documenting Architecture Decisions](https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions).
- [Architecture decision record](https://architecture-decision-record.github.io/en-001/).
- [ADR templates](https://adr.github.io/adr-templates/).
- [KMP best-practice review](../kmp-audit.md).
