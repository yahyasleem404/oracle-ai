# ORACLE — Task Board

**Rule:** One active implementation task and one primary implementer at a time. Review and research tasks may run in parallel when they do not edit the same files.

Statuses: `PLANNED`, `QUEUED`, `IN PROGRESS`, `BLOCKED`, `IN REVIEW`, `DONE`, `CANCELLED`.

## Current milestone — Phase 1 implementation

| Priority | ID | Task | Owner | Status | Exit condition |
|---|---|---|---|---|---|
| P0 | P1-SPEC-01 | Review Phase 1 architecture, build assumptions, and local-first constraints | Hermes | DONE | Written technical review received and reconciled |
| P0 | P1-UX-01 | Recommend navigation and screen interaction direction | Meta Muse | DONE | UX review received and reconciled |
| P1 | P1-SEC-01 | Focused second opinion on one high-risk Phase 1 boundary, if quota permits | Claude Free | OPTIONAL / NOT SCHEDULED | May be requested if available; not a gate |
| P0 | P1-SPEC-02 | Reconcile reviews; resolve contradictions and update blueprint/decision log | ChatGPT | DONE | Reconciled documents committed to main and fetched back for verification |
| P0 | P1-APPROVAL-01 | Approve final Phase 1 scope | Project owner | DONE | Explicit approval given in ORACLE command-centre conversation, 2026-12-23 |

## Phase 1 implementation — P1-IMPL-10B.1 implementation complete and in review; no implementation task authorized

Phase 1 scope is approved. P1-IMPL-01 through P1-IMPL-09 are complete against verified implementation milestones. P1-IMPL-02 through P1-IMPL-08 were owner-accepted during their milestones, with the recorded limitation that the automated tests are JVM tests and do not prove production Compose/NavController behavior. P1-IMPL-09's independent review findings were addressed through P1-IMPL-10A and P1-IMPL-10A.1. P1-IMPL-10A restored the Systems progressive-disclosure design at `5b5177b40f068e1e36c6bc1a2a43e090c1390e0f`. P1-IMPL-10A.1 added lint to CI and reconciled implementation details and verification claims at `d962fb2ab1fc42c144e4e8dac20661760e05484d`, with the closure report at `6c018deee54b8aa9d09d5cea6ba749d0563c7df7`; P1-IMPL-10A.3 resolved final status wording at `338ee447a232734c5f763450ca609f297a344022`. P1-IMPL-10B architecture compliance is implementation-complete at `5d2c1089b7a121f38cb4dede17004813dfa4bdd2`; TARS's review findings were addressed through P1-IMPL-10B.1 at `cd7a6a303cb25c66380a77fd49169ca81dbc6a53`: Terminal input/transcript persistence is split with equality guards, Core drafts are bounded at 4,000 UTF-16 code units with restoration documentation, the tautological container assertion is replaced by a Robolectric Activity-backed factory ownership/restoration test, stale helper-only and fake `NavigationPolicy` tests were removed, the genuine `OracleNavHost` Compose UI-test gap is documented, and the package metadata lookup is deferred pending measurement. Latest verified CI run [#51660112563](https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563) succeeded for exact implementation commit `cd7a6a303cb25c66380a77fd49169ca81dbc6a53` and uploaded artifact [#17798486736](https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563/artifacts/17798486736) (9,580,441 bytes). Reported verification: 44 passing JVM tests (including Robolectric-backed container tests; 9 meaningful tests added and 12 misleading tests removed), lint 0 errors with 24 warnings, and successful debug APK assembly. Compose interaction, genuine `OracleNavHost` ViewModel ownership, and TalkBack behavior have not been proven by automated UI tests; P1-IMPL-10B.1 awaits independent review and owner acceptance, and physical-device verification remains a separate owner acceptance step. P1-IMPL-10C is planned and has not started or been authorized. The feature branch remains unmerged.

| Priority | ID | Task | Owner | Status | Exit condition |
|---|---|---|---|---|---|
| P0 | P1-IMPL-01 | Repository reconnaissance: Gradle, SDK, app identity, existing code, CI | OpenCode | DONE | Report reviewed; greenfield Android baseline confirmed against current `main` |
| P0 | P1-IMPL-02 | Bootstrap Android/Gradle project, minimal launchable app, and reproducible CI debug build | OpenCode | DONE | CI tests/build/artifact verified; owner confirmed physical-device installation and launch |
| P0 | P1-IMPL-03 | Green-on-black design foundation and app theme | OpenCode | DONE | Reusable tokens/primitives implemented and applied; visual device review accepted |
| P0 | P1-IMPL-04 | Four-destination navigation shell and state restoration | OpenCode | DONE | Navigation/restoration tests and CI pass; owner device acceptance received |
| P0 | P1-IMPL-05 | Home, Core, Terminal, Systems screen skeletons | OpenCode | DONE | Owner device acceptance received; helper-only JVM test limitation retained as a later verification gap |
| P0 | P1-IMPL-06 | Local terminal parser, registry, handlers, bounded transcript | OpenCode | DONE | Review findings resolved; source, tests, CI, artifact, and owner device acceptance verified |
| P1 | P1-IMPL-07 | Lifecycle, keyboard, responsive layout, accessibility polish | OpenCode | DONE | Owner accepted consolidated lifecycle/accessibility behavior after device verification of the rotation fix |
| P0 | P1-IMPL-08 | Core draft restoration fix and consolidated Phase 1 verification | OpenCode | DONE | Stable NavHost fix verified; owner confirmed draft rotation behavior on-device |
| P0 | P1-IMPL-09 | Independent implementation review and fixes | Hermes; Claude Free optional | DONE | Independent review completed; findings addressed through P1-IMPL-10A and P1-IMPL-10A.1 |
| P0 | P1-IMPL-10A | Design compliance and documentation reconciliation | OpenCode | DONE | Systems uses progressive disclosure; D-016/D-017 and relevant handoff docs reconciled; tests, lint, and debug APK verified at `5b5177b` |
| P0 | P1-IMPL-10A.1 | Verification and documentation closure | OpenCode | DONE | Coordination docs reconciled; Systems refinements complete; CI lint added; 36 unit tests/lint/debug APK verified; Compose UI-test gap reported; commits `d962fb2` and `6c018de` pushed |
| P0 | P1-IMPL-10B | Architecture compliance | OpenCode | IN REVIEW | Manual container and StateFlow ViewModels implemented at `5d2c108`; TARS review findings addressed through P1-IMPL-10B.1; independent review and owner acceptance pending |
| P0 | P1-IMPL-10B.1 | Review-findings correction and verification hardening | OpenCode | IN REVIEW | Terminal persistence split, Core draft bound, genuine container factory/restoration test, test hygiene cleanup, and documented Navigation Compose gap; 44 JVM tests, lint 0 errors/24 warnings, debug APK/artifact/CI verified at `cd7a6a3`; independent review and owner acceptance pending |
| P0 | P2-IMPL-01 | OpenRouter integration and working chat | OpenCode | IN REVIEW (unmerged branch) | Provider-neutral AI contracts + OpenRouter adapter (streaming SSE, cancellation), Keystore-encrypted backup-excluded API key with validate/delete, searchable persisted model catalogue, real Core chat with bounded in-memory conversation; 77 tests, lint 0 errors/27 warnings, debug APK/CI verified at `d25233d` on `feature/phase-2-openrouter-chat`; independent review, device verification with a real key, and owner acceptance pending; durable conversation history remains Phase 3 |
| P0 | P3-IMPL-01 | Persistent conversations (Room) | OpenCode | IN REVIEW — DRAFT PR #3, UNMERGED | Durable Room conversations/messages with cascade delete, transactions, exported schema + tested 1→2 migration; history UI (search/open/rename/archive/delete), save-before-send, throttled streaming persistence, cancel/fail persistence with in-place retry, restart resume with correct provider context; 94 tests, lint 0 errors/36 warnings, debug APK/CI verified at `0a0e3e8`; PR #3 draft targeting `feature/phase-2-openrouter-chat`; independent review and owner acceptance pending; do not merge without owner approval |
| P0 | P1-IMPL-10C | Quality and verification | TBD after owner authorization | PLANNED — NOT AUTHORIZED | Not started; requires separate explicit owner authorization |
| P0 | P1-IMPL-10 | Physical-device acceptance and merge decision | Project owner | QUEUED | Owner confirms acceptance and explicitly authorizes merge; no merge or release has occurred |

## Task rules

Every implementation task must specify objective, context, scope, exclusions, files/components likely affected, dependencies, acceptance criteria, branch, and required report. Split work when a task cannot be reviewed or verified independently.

The task board is a status summary, not permission. A task marked planned, queued, or in progress does not override the owner's approval requirements.

Update statuses only when supported by a report or repository evidence. Include issue/PR links when tasks are tracked in GitHub Issues.
