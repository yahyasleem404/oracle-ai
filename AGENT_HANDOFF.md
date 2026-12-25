# ORACLE — Active Agent Handoff

## Current state

**Implementation task authorized:** None. P1-IMPL-10B.1 implementation and verification are complete; independent review and owner acceptance are pending.
**Branch:** `feature/oracle-phase-1-foundation`
**Latest CI-verified implementation commit:** `cd7a6a303cb25c66380a77fd49169ca81dbc6a53` — P1-IMPL-10B.1 review-findings correction and verification hardening.
**Stable branch status:** `main` has not been merged with the feature branch; no release has been made.
**Proposed next step:** Independent read-only review of P1-IMPL-10B.1 and PR #2 (draft) and owner acceptance. P1-IMPL-10C — quality and verification — is planned, not started, and not authorized.

## Completed implementation and closure

- **P1-IMPL-10A — design compliance and documentation reconciliation:** COMPLETE at `5b5177b40f068e1e36c6bc1a2a43e090c1390e0f`. Restored progressive disclosure on Systems, reconciled D-016/D-017 documentation, and corrected stale Phase 1 documentation.
- **P1-IMPL-10A.1 — verification and documentation closure:** COMPLETE at `d962fb2ab1fc42c144e4e8dac20661760e05484d`, with documentation/report closure at `6c018deee54b8aa9d09d5cea6ba749d0563c7df7`. Reconciled coordination documentation, resolved Systems Overview duplication and overview-title resources, remembered package-version lookup locally, removed the misleading helper-only disclosure test, and added an explicit CI lint step.
- **P1-IMPL-10B — architecture compliance:** IMPLEMENTATION COMPLETE — IN REVIEW at `5d2c1089b7a121f38cb4dede17004813dfa4bdd2`. Added `OracleApplication` + manual `OracleAppContainer`, moved Core draft and Terminal state/command coordination into `CoreViewModel` and `TerminalViewModel` with immutable `StateFlow` UI state, wired lifecycle-aware collection through the existing single NavHost, preserved bounded saved-state restoration, and added focused JVM tests. Report: `P1-IMPL-10B-oracle-architecture-compliance-report.md`.
- **P1-IMPL-10B.1 — review-findings correction and verification hardening:** IMPLEMENTATION COMPLETE — IN REVIEW at `cd7a6a303cb25c66380a77fd49169ca81dbc6a53`. Split Terminal input/transcript persistence with equality guards (input-only and no-op events do not encode/write transcript); bounded Core drafts at `CORE_MAX_DRAFT_LENGTH = 4_000` on change and restoration with restoration-vs-durability documentation; replaced the tautological container assertion with Robolectric `ComponentActivity`-backed factory ownership and real saved-state restoration tests; removed helper-only `OracleScreenSkeletonTest` and fake `NavigationPolicy` tests; corrected misleading navigation comments; documented the genuine `OracleNavHost` Compose UI-test gap and required infrastructure; deferred the main-thread package metadata lookup pending startup measurement. Report: `P1-IMPL-10B.1-review-findings-report.md`.
- **PR #2 — genuine Compose coverage and Phase 1 hardening (draft, unmerged):** REPAIR COMPLETE — IN REVIEW at `6df765e34720f53930bf3572ff95150d8e664022` on `feature/muse-overnight-phase1-hardening` (starting PR head `bbdb1660dee0d7f33beb3e766dca33bee4f733b7`, baseline `4a618aea2cf4850be7888319bd2e5f16d6f2d28c`). Repaired Compose test compilation against BOM 1.7.6 APIs (`createAndroidComposeRule` in `androidx.compose.ui.test.junit4`; `assertExists`/`assertDoesNotExist` are member functions; no `assertStateDescriptionEquals` in 1.7.6, replaced by `hasStateDescription` matcher assertions); strengthened Systems disclosure independence and rail/bottom UI-driven navigation tests; replaced `BreakIterator` Core truncation and all Terminal `.take()` UTF-16 truncations with the shared deterministic grapheme-safe `truncateTextToLimit` (never splits clusters or emits unpaired surrogates; `CoreUiState.isDraftTruncated` reflects actual truncation attempts); added `feature/oracle-phase-1-foundation` to the workflow `pull_request` branches. Report: `PR-2-repair-report.md`.

## Verification

- **Latest verified CI run:** [#51660112563](https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563) — succeeded for exact implementation commit `cd7a6a303cb25c66380a77fd49169ca81dbc6a53`. Unit tests, lint, debug APK assembly, and artifact upload all succeeded.
- **Latest verified artifact:** [#17798486736](https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563/artifacts/17798486736), `oracle-debug-apk`, 9,580,441 bytes.
- **Unit tests:** 44 JVM tests passing (15 terminal engine, 2 foundation smoke, 6 design tokens, 7 Core ViewModel, 10 Terminal ViewModel, 3 container/factory/Robolectric saved-state wiring, 1 navigation destination model); 9 meaningful tests added and 12 misleading helper-only/fake tests removed from the prior 47.
- **Lint:** 0 errors, 24 warnings (15 dependency-update notices including 6 Lifecycle notices, 3 AGP version notices, 3 obsolete third-party lint custom checks, 1 redundant label, 2 unused resources); no new warning from the Robolectric test dependency and warnings were not suppressed.
- **Build:** debug APK assembly succeeded locally and in CI (CI artifact 9,580,441 bytes).
- **CI steps:** unit tests, lint, debug APK assembly, and artifact upload.
- **Dependencies:** only `org.robolectric:robolectric:4.15.1` added as `testImplementation`; no production dependency or DI framework added.

### Verification limits

On the feature branch (without PR #2) there is still no Compose UI-test dependency or instrumentation/emulator/device test, and the 44 tests do not prove production `OracleNavHost` composition or `NavBackStackEntry` ViewModel ownership (see `P1-IMPL-10B.1-review-findings-report.md`). On the unmerged PR #2 branch, `ui-test-junit4` 1.7.6 tests under Robolectric now compose production `SystemsScreen` and `OracleAppShell` and drive navigation solely through visible UI interactions (3 Compose tests; 70 tests total at `6df765e`), but they pass an explicit `WindowWidthSizeClass` and still do not prove computed window size class, rotation/activity recreation, on-device rendering, focus/keyboard behaviour, or TalkBack behaviour (see `PR-2-repair-report.md`). The package metadata lookup remains synchronous and deferred pending startup measurement. Physical-device verification of P1-IMPL-10B/P1-IMPL-10B.1/PR #2 and all merge decisions remain separate owner acceptance steps; do not mark device verification complete without explicit owner confirmation.

## Working rules

- One primary implementation writer per branch/task at a time; do not run concurrent implementations that edit the same files. Only one primary implementation agent may own a given task.
- Independent reviews are read-only. Reviewers must not edit the branch; any required changes must be handled by the primary implementer in a separately authorized bounded task.
- Assignment is not authorization. Dependency/toolchain changes, scope changes, merges, and releases require owner approval.
- No Phase 2 work, merge into `main`, or release is authorized.

## Read first

1. `AGENTS.md`
2. `PROJECT_STATUS.md`
3. `DECISIONS.md`
4. `TASKS.md`
5. `docs/phase-1-technical-blueprint.md`
6. `README.md`
