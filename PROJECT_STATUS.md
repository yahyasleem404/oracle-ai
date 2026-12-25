# ORACLE — Project Status

**Last updated:** 2026-12-24
**Project owner:** Repository owner
**Coordination lead:** ChatGPT
**Primary implementation agent:** OpenCode
**Primary branch:** `main`

## Current state

- **Overall status:** Phase 1 implementation is on `feature/oracle-phase-1-foundation`; P1-IMPL-10A, P1-IMPL-10A.1, and P1-IMPL-10A.3 are complete, and P1-IMPL-10B architecture compliance plus its P1-IMPL-10B.1 review-findings correction are implementation-complete and CI-verified, awaiting independent review and owner acceptance. The feature branch has not been merged into `main`, and no release has been made.
- **Current phase:** Phase 1 — Foundation.
- **Implementation authorization:** No implementation task is currently authorized. P1-IMPL-10B.1 implementation is complete and under review; P1-IMPL-10C (quality and verification) is planned but not started or authorized.
- **Active implementation branch:** `feature/oracle-phase-1-foundation`.
- **Active implementation task:** None. P1-IMPL-10B.1 implementation is complete; independent review is pending.
- **Current blocker:** None in implementation. Independent review of P1-IMPL-10B.1, physical-device verification, and the owner's merge decision remain outstanding review/acceptance steps.
- **Latest CI-verified implementation commit:** `cd7a6a303cb25c66380a77fd49169ca81dbc6a53` — P1-IMPL-10B.1 review-findings correction and verification hardening.
- **Latest verified CI run:** [#51660112563](https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563) — succeeded for exact implementation commit `cd7a6a303cb25c66380a77fd49169ca81dbc6a53`. Unit tests, lint, debug APK assembly, and artifact upload all succeeded.
- **Latest verified artifact:** [#17798486736](https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563/artifacts/17798486736), `oracle-debug-apk`, 9,580,441 bytes.
- **Latest verified checks:** 44 JVM unit tests passed (including Robolectric-backed container factory/saved-state tests; 12 misleading helper-only/fake tests removed, 9 meaningful tests added); lint succeeded with 0 errors and 24 warnings; debug APK assembly succeeded. Genuine `OracleNavHost` Compose UI coverage remains a documented gap.
- **P2-IMPL-01 (Phase 2, on `feature/phase-2-openrouter-chat`, unmerged):** OpenRouter-powered Core chat is implementation-complete and CI-verified at `d25233d89723ed2894b3aa47a1483494bd1ab24b` ([run #51765570051](https://github.com/yahyasleem404/oracle-ai/actions/runs/51765570051), artifact [#17841191339](https://github.com/yahyasleem404/oracle-ai/actions/runs/51765570051/artifacts/17841191339), 10,329,887 bytes): 77 tests passed including OpenRouter SSE contract tests (MockWebServer), encrypted key-store and ViewModel chat/config tests; lint 0 errors/27 warnings. API key is Keystore-encrypted and backup-excluded; model catalogue/selection persist locally. On-device verification with a real key remains outstanding. See `P2-IMPL-01-openrouter-chat-report.md`.
- **P3-IMPL-01 (Phase 3, draft PR #3, unmerged):** Persistent conversations are implemented on `feature/phase-3-persistent-conversations` targeting `feature/phase-2-openrouter-chat`, CI-verified at implementation commit `0a0e3e8a8be005a9c09a1a5efdb84340109fb721`: Room-backed conversations/messages (cascade delete, transactions, exported schema, tested 1→2 migration), save-before-send and throttled streaming persistence, cancel/fail persistence with in-place retry, restart resume with correct provider context, and a minimal history UI (search, open, rename, archive/unarchive, delete). 94 tests passed; lint 0 errors/36 warnings; debug APK assembled. See `docs/reports/P3-IMPL-01-persistent-conversations-report.md`. PR #3 is a draft awaiting independent review and owner acceptance; not merged.

The repository documentation describes intended functionality. Do not treat planned capabilities as implemented. P1-IMPL-10C has not started.

## Current source of truth

Read these in order when beginning substantial work:

1. [README.md](README.md) — product vision, principles, architecture direction, roadmap.
2. [AGENTS.md](AGENTS.md) — operating rules, agent roles, permissions, handoff requirements.
3. [PROJECT_STATUS.md](PROJECT_STATUS.md) — current project state and next action.
4. [DECISIONS.md](DECISIONS.md) — approved decisions and rationale.
5. [TASKS.md](TASKS.md) — prioritized work and ownership.
6. [AGENT_HANDOFF.md](AGENT_HANDOFF.md) — current active assignment.
7. Relevant phase blueprint and research documents.

If documents conflict, do not silently choose. Identify the conflict and ask the technical lead; owner approval governs product and consequential architecture/security decisions.

## Phase 1 status

| Workstream | Status | Owner |
|---|---|---|
| Product and architecture baseline | Documented | ChatGPT |
| Phase 1 technical blueprint | Reconciled and approved for Phase 1 scope | ChatGPT; project owner |
| Independent technical review | Hermes report received and reconciled; Claude optional, not a gate | Hermes; ChatGPT |
| UX recommendation | Meta Muse report received and reconciled | Meta Muse; ChatGPT |
| Repository reconnaissance (P1-IMPL-01) | Complete; report reviewed. OpenCode inspected an older snapshot, so coordination-file absence claims were corrected against current `main`. | OpenCode; ChatGPT |
| Android foundation (P1-IMPL-02) | Complete; CI and physical installation/launch verified | OpenCode; project owner |
| Green-on-black design foundation (P1-IMPL-03) | Complete; CI and visual device review accepted | OpenCode; project owner |
| Adaptive navigation shell (P1-IMPL-04) | Complete; CI passed and owner device acceptance received | OpenCode; ChatGPT; project owner |
| Screen skeletons (P1-IMPL-05) | Complete; CI passed and owner accepted on-device; helper-only JVM test limitation retained | OpenCode; project owner |
| Local terminal engine (P1-IMPL-06) | Complete; review findings resolved, CI/artifact verified, owner accepted on-device | OpenCode; ChatGPT; project owner |
| Lifecycle, keyboard, responsive layout, accessibility polish (P1-IMPL-07) | Complete; owner accepted after device verification | OpenCode; ChatGPT; project owner |
| Core draft rotation fix and consolidated verification (P1-IMPL-08) | Complete; CI/artifact verified and owner accepted on-device | OpenCode; ChatGPT; project owner |
| Independent implementation review (P1-IMPL-09) | Complete; findings addressed through P1-IMPL-10A and P1-IMPL-10A.1 | Hermes; Claude Free optional; ChatGPT |
| Design compliance and documentation reconciliation (P1-IMPL-10A) | Complete at `5b5177b40f068e1e36c6bc1a2a43e090c1390e0f`; Systems progressive disclosure restored and verified | OpenCode; project owner |
| Verification and documentation closure (P1-IMPL-10A.1) | Complete at `d962fb2ab1fc42c144e4e8dac20661760e05484d` with report closure at `6c018deee54b8aa9d09d5cea6ba749d0563c7df7`; lint added to CI, documentation reconciled, 36 tests/lint/debug APK verified | OpenCode; project owner |
| Final documentation consistency fix (P1-IMPL-10A.3) | Complete at `338ee447a232734c5f763450ca609f297a344022`; documentation-only correction | OpenCode; project owner |
| Architecture compliance (P1-IMPL-10B) | Implementation complete at `5d2c1089b7a121f38cb4dede17004813dfa4bdd2`; review findings addressed through P1-IMPL-10B.1 at `cd7a6a303cb25c66380a77fd49169ca81dbc6a53`; awaiting independent review and owner acceptance | OpenCode; review pending |
| Review-findings correction and verification hardening (P1-IMPL-10B.1) | Complete and CI-verified at `cd7a6a303cb25c66380a77fd49169ca81dbc6a53`; 44 JVM tests, lint 0 errors/24 warnings, debug APK/artifact verified; independent review and owner acceptance pending | OpenCode; review pending |
| OpenRouter integration and working chat (P2-IMPL-01) | Implementation complete and CI-verified on unmerged `feature/phase-2-openrouter-chat` at `d25233d89723ed2894b3aa47a1483494bd1ab24b`; 77 tests incl. provider SSE/store/ViewModel tests, lint 0 errors/27 warnings; independent review, on-device verification with a real key, and owner acceptance pending | OpenCode; review pending |
| Persistent conversations (P3-IMPL-01) | Implementation complete and CI-verified on draft PR #3 (`feature/phase-3-persistent-conversations` → `feature/phase-2-openrouter-chat`) at `0a0e3e8a8be005a9c09a1a5efdb84340109fb721`; 94 tests incl. Room repository/migration/ViewModel persistence tests, lint 0 errors/36 warnings; independent review and owner acceptance pending; do not merge without owner approval | OpenCode; review pending |
| Quality and verification (P1-IMPL-10C) | Planned; not started or authorized | TBD after owner authorization |
| Physical-device acceptance and merge decision (P1-IMPL-10) | Outstanding owner acceptance step | Project owner |

## P1-IMPL-10A — design compliance and documentation reconciliation

- **Status:** COMPLETE
- **Implementation commit:** `5b5177b40f068e1e36c6bc1a2a43e090c1390e0f`
- **Scope:** Restored progressive disclosure on Systems using `OracleDisclosure`, preserved essential overview information, reconciled D-016/D-017 decisions, and updated relevant implementation-branch documentation.
- **Exclusions:** No MVVM, DI, dependency, product-feature, merge, release, license, or Phase 2 changes.

## P1-IMPL-10A.1 — verification and documentation closure

- **Status:** COMPLETE
- **Implementation commit:** `d962fb2ab1fc42c144e4e8dac20661760e05484d`
- **Documentation/report closure commit:** `6c018deee54b8aa9d09d5cea6ba749d0563c7df7`
- **Scope:** Reconciled coordination documentation, resolved Systems Overview duplication and overview-title resources, remembered package-version lookup locally, removed the misleading helper-only disclosure test, and added an explicit `./gradlew lint` CI step.
- **Verification:** CI run [#51628315537](https://github.com/yahyasleem404/oracle-ai/actions/runs/51628315537) passed with unit tests, lint, debug APK assembly, and artifact upload. Latest reported results: 36 passing JVM tests; lint 0 errors and 18 existing warnings; debug APK 9,574,000 bytes.
- **Verification limitation:** Compose interaction and TalkBack behavior have not been proven by automated UI tests. The repository has JUnit-only tests and no Compose UI-test/instrumentation setup. Physical-device verification remains a separate owner acceptance step.

## P1-IMPL-10A.3 — final documentation consistency fix

- **Status:** COMPLETE
- **Commit:** `338ee447a232734c5f763450ca609f297a344022`
- **Scope:** Documentation-only correction to Phase 1 dependency-injection wording and commit/CI status references. No application source, dependencies, build configuration, or CI workflow changed.
- **Verification:** CI run [#51641158053](https://github.com/yahyasleem404/oracle-ai/actions/runs/51641158053) passed for the exact commit, including unit tests, lint, debug APK assembly, and artifact upload. Artifact [#17791350236](https://github.com/yahyasleem404/oracle-ai/actions/runs/51641158053/artifacts/17791350236) was produced successfully.

## P1-IMPL-10B — architecture compliance

- **Status:** IMPLEMENTATION COMPLETE — IN REVIEW (independent review and owner acceptance pending)
- **Implementation commit:** `5d2c1089b7a121f38cb4dede17004813dfa4bdd2`
- **Scope:** Added a small explicit application-level manual dependency container, moved Core draft state and Terminal state/command coordination into `CoreViewModel` and `TerminalViewModel` with immutable UI state and `StateFlow`, wired lifecycle-aware collection through the existing single NavHost, preserved bounded saved-state restoration, and added meaningful JVM ViewModel/container tests.
- **Dependencies:** AndroidX Lifecycle `2.8.7` (`lifecycle-viewmodel-compose` and `lifecycle-runtime-compose`) only; no Hilt, Koin, or later-phase libraries.
- **Verification:** CI run [#51645499156](https://github.com/yahyasleem404/oracle-ai/actions/runs/51645499156) passed for the exact implementation commit: 47 JVM tests, lint 0 errors/24 warnings, debug APK assembly, and artifact upload. Artifact [#17792122908](https://github.com/yahyasleem404/oracle-ai/actions/runs/51645499156/artifacts/17792122908), 9,580,106 bytes.
- **Report:** `P1-IMPL-10B-oracle-architecture-compliance-report.md`.
- **Limitation:** Compose UI, TalkBack, and physical-device behavior were not tested automatically; manual device verification remains an owner acceptance step. Existing unrelated lint warnings plus new Lifecycle version notices were not suppressed.
- **Follow-up:** TARS review findings were addressed in P1-IMPL-10B.1 below.

## P1-IMPL-10B.1 — review-findings correction and verification hardening

- **Status:** IMPLEMENTATION COMPLETE — IN REVIEW (independent review and owner acceptance pending)
- **Implementation commit:** `cd7a6a303cb25c66380a77fd49169ca81dbc6a53`
- **Scope:** Split Terminal input/transcript persistence with equality guards (no transcript encode/write on input-only or no-op events); added `CORE_MAX_DRAFT_LENGTH = 4_000` enforcement on Core changes/restoration with restoration-vs-durability documentation; replaced the tautological container assertion with a Robolectric Activity-backed factory ownership and saved-state restoration test; removed stale helper-only screen tests and fake `NavigationPolicy` tests; corrected misleading navigation comments; documented the genuine `OracleNavHost` Compose UI-test gap and required infrastructure; deferred the package-metadata main-thread lookup pending measurement.
- **Dependencies:** `org.robolectric:robolectric:4.15.1` as `testImplementation` only; no production dependency or DI framework added.
- **Verification:** CI run [#51660112563](https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563) passed for exact implementation commit `cd7a6a303cb25c66380a77fd49169ca81dbc6a53`: 44 JVM tests (0 failures), lint 0 errors/24 warnings, debug APK assembly, and artifact upload. Artifact [#17798486736](https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563/artifacts/17798486736), `oracle-debug-apk`, 9,580,441 bytes.
- **Report:** `P1-IMPL-10B.1-review-findings-report.md`.
- **Limitations:** Automated verification remains JVM/Robolectric only; there is no Compose UI test rendering production `OracleNavHost`, no emulator/instrumentation coverage, and no device/TalkBack verification. The main-thread package metadata lookup is deferred pending startup measurement. `SavedStateHandle` remains restoration state, not durable storage.

## Next action

No implementation task is currently authorized. Return the P1-IMPL-10B.1 report and branch state for independent read-only review and owner review before any merge decision. P1-IMPL-10C remains planned and is not authorized. Do not merge into `main`, create a release, or begin Phase 2 without explicit owner approval.

## Update discipline

After every meaningful milestone, the technical lead updates this file and the relevant task/handoff/decision records. Report only verified branch names, commits, test results, builds, and review completion. Include links to evidence where possible.
