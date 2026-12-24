# ORACLE — Active Agent Handoff

## Current state

**Implementation task authorized:** None. P1-IMPL-10B implementation and verification are complete; independent review and owner acceptance are pending.
**Branch:** `feature/oracle-phase-1-foundation`
**Latest CI-verified implementation commit:** `5d2c1089b7a121f38cb4dede17004813dfa4bdd2` — P1-IMPL-10B architecture compliance.
**Stable branch status:** `main` has not been merged with the feature branch; no release has been made.
**Proposed next step:** Independent read-only review of P1-IMPL-10B and owner acceptance. P1-IMPL-10C — quality and verification — is planned, not started, and not authorized.

## Completed implementation and closure

- **P1-IMPL-10A — design compliance and documentation reconciliation:** COMPLETE at `5b5177b40f068e1e36c6bc1a2a43e090c1390e0f`. Restored progressive disclosure on Systems, reconciled D-016/D-017 documentation, and corrected stale Phase 1 documentation.
- **P1-IMPL-10A.1 — verification and documentation closure:** COMPLETE at `d962fb2ab1fc42c144e4e8dac20661760e05484d`, with documentation/report closure at `6c018deee54b8aa9d09d5cea6ba749d0563c7df7`. Reconciled coordination documentation, resolved Systems Overview duplication and overview-title resources, remembered package-version lookup locally, removed the misleading helper-only disclosure test, and added an explicit CI lint step.
- **P1-IMPL-10B — architecture compliance:** IMPLEMENTATION COMPLETE — IN REVIEW at `5d2c1089b7a121f38cb4dede17004813dfa4bdd2`. Added `OracleApplication` + manual `OracleAppContainer`, moved Core draft and Terminal state/command coordination into `CoreViewModel` and `TerminalViewModel` with immutable `StateFlow` UI state, wired lifecycle-aware collection through the existing single NavHost, preserved bounded saved-state restoration, and added focused JVM tests. Report: `P1-IMPL-10B-oracle-architecture-compliance-report.md`.

## Verification

- **Latest verified CI run:** [#51645499156](https://github.com/yahyasleem404/oracle-ai/actions/runs/51645499156) — succeeded for exact implementation commit `5d2c1089b7a121f38cb4dede17004813dfa4bdd2`. Unit tests, lint, debug APK assembly, and artifact upload all succeeded.
- **Latest verified artifact:** [#17792122908](https://github.com/yahyasleem404/oracle-ai/actions/runs/51645499156/artifacts/17792122908), `oracle-debug-apk`, 9,580,106 bytes.
- **Unit tests:** 47 JVM tests passing (15 terminal engine, 6 screen skeleton, 2 foundation smoke, 7 navigation, 6 design tokens, 4 Core ViewModel, 6 Terminal ViewModel, 1 container wiring).
- **Lint:** 0 errors, 24 warnings (18 prior warnings plus 6 Lifecycle dependency-update notices); unrelated warnings were not suppressed.
- **Build:** debug APK assembly succeeded locally and in CI.
- **CI steps:** unit tests, lint, debug APK assembly, and artifact upload.

### Verification limits

The repository has JUnit-only tests and no Compose UI-test/instrumentation setup. The 47 JVM tests do not constitute automated proof of Compose interaction, NavBackStackEntry ViewModel ownership, activity-recreation restoration, focus/keyboard behavior, or TalkBack behavior. Physical-device verification of P1-IMPL-10B and the merge decision remain separate owner acceptance steps; do not mark device verification complete without explicit owner confirmation.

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
