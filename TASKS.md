# ORACLE — Task Board

**Rule:** One active implementation task and one primary implementer at a time. Review and research tasks may run in parallel when they do not edit the same files.

Statuses: `QUEUED`, `IN PROGRESS`, `BLOCKED`, `IN REVIEW`, `DONE`, `CANCELLED`.

## Current milestone — Phase 1 implementation

| Priority | ID | Task | Owner | Status | Exit condition |
|---|---|---|---|---|---|
| P0 | P1-SPEC-01 | Review Phase 1 architecture, build assumptions, and local-first constraints | Hermes | DONE | Written technical review received and reconciled |
| P0 | P1-UX-01 | Recommend navigation and screen interaction direction | Meta Muse | DONE | UX review received and reconciled |
| P1 | P1-SEC-01 | Focused second opinion on one high-risk Phase 1 boundary, if quota permits | Claude Free | OPTIONAL / NOT SCHEDULED | May be requested if available; not a gate |
| P0 | P1-SPEC-02 | Reconcile reviews; resolve contradictions and update blueprint/decision log | ChatGPT | DONE | Reconciled documents committed to main and fetched back for verification |
| P0 | P1-APPROVAL-01 | Approve final Phase 1 scope | Project owner | DONE | Explicit approval given in ORACLE command-centre conversation, 2026-12-23 |

## Phase 1 implementation — project/build foundation active

Phase 1 scope is approved. P1-IMPL-01 is complete. The report was reviewed; its claims that coordination files were missing were based on an older repository snapshot and were verified as false against current `main`. P1-IMPL-02 is now active. The owner confirmed `com.yahyasleem.oracle` as both application ID and Kotlin namespace. The bootstrap task must document stable compatible SDK/toolchain selections before implementation.

| Priority | ID | Task | Owner | Status | Exit condition |
|---|---|---|---|---|---|
| P0 | P1-IMPL-01 | Repository reconnaissance: Gradle, SDK, app identity, existing code, CI | OpenCode | DONE | Report reviewed; greenfield Android baseline confirmed against current `main` |
| P0 | P1-IMPL-02 | Bootstrap Android/Gradle project, minimal launchable app, and reproducible CI debug build | OpenCode | IN PROGRESS | Clean wrapper-based debug build and CI artifact; pinned compatible toolchain; correct app identity; no out-of-scope features |
| P0 | P1-IMPL-03 | Design foundation and app theme | OpenCode | BLOCKED | Reusable tokens/primitives used by actual screens |
| P0 | P1-IMPL-04 | Four-destination navigation shell and state restoration | OpenCode | BLOCKED | Navigation and restoration tests pass |
| P0 | P1-IMPL-05 | Home, Core, Terminal, Systems screen skeletons | OpenCode | BLOCKED | Truthful, accessible screens and empty/disconnected states |
| P0 | P1-IMPL-06 | Local terminal parser, registry, handlers, bounded transcript | OpenCode | BLOCKED | Required command and safety tests pass |
| P1 | P1-IMPL-07 | Lifecycle, keyboard, responsive layout, accessibility polish | OpenCode | BLOCKED | Test checklist and device review evidence |
| P0 | P1-IMPL-08 | Unit/UI tests, lint, CI debug APK artifact | OpenCode | BLOCKED | Successful CI run with downloadable artifact |
| P0 | P1-IMPL-09 | Independent implementation review and fixes | Hermes; Claude Free optional | BLOCKED | Findings resolved or explicitly accepted by owner |
| P0 | P1-IMPL-10A | Design compliance and documentation reconciliation | OpenCode | DONE | Systems uses progressive disclosure; D-016/D-017 and relevant handoff docs are reconciled; tests, lint, and debug APK verified |
| P0 | P1-IMPL-10A.1 | Verification and documentation closure | OpenCode | IMPLEMENTATION COMPLETE | Coordination docs reconciled; Systems refinements complete; CI lint added; unit tests/lint/build pass; Compose UI-test infrastructure gap explicitly reported; commit/report pending |
| P0 | P1-IMPL-10 | Physical-device acceptance and merge decision | Project owner | BLOCKED | Owner confirms acceptance and explicitly authorizes merge |

## Task rules

Every implementation task must specify objective, context, scope, exclusions, files/components likely affected, dependencies, acceptance criteria, branch, and required report. Split work when a task cannot be reviewed or verified independently.

The task board is a status summary, not permission. A task marked queued or in progress does not override the owner's approval requirements.

Update statuses only when supported by a report or repository evidence. Include issue/PR links when tasks are tracked in GitHub Issues.
