# ORACLE — Active Agent Handoff

## Current state

**Implementation task authorized:** None. P1-IMPL-10B.1 implementation and verification are complete; independent review and owner acceptance are pending.
**Branch:** `feature/oracle-phase-1-foundation`
**Latest CI-verified implementation commit:** `cd7a6a303cb25c66380a77fd49169ca81dbc6a53` — P1-IMPL-10B.1 review-findings correction and verification hardening.
**Stable branch status:** `main` has not been merged with the feature branch; no release has been made.
**Proposed next step:** Independent read-only review of P1-IMPL-10B.1 and owner acceptance. P1-IMPL-10C — quality and verification — is planned, not started, and not authorized.

## Completed implementation and closure

- **P1-IMPL-10A — design compliance and documentation reconciliation:** COMPLETE at `5b5177b40f068e1e36c6bc1a2a43e090c1390e0f`. Restored progressive disclosure on Systems, reconciled D-016/D-017 documentation, and corrected stale Phase 1 documentation.
- **P1-IMPL-10A.1 — verification and documentation closure:** COMPLETE at `d962fb2ab1fc42c144e4e8dac20661760e05484d`, with documentation/report closure at `6c018deee54b8aa9d09d5cea6ba749d0563c7df7`. Reconciled coordination documentation, resolved Systems Overview duplication and overview-title resources, remembered package-version lookup locally, removed the misleading helper-only disclosure test, and added an explicit CI lint step.
- **P1-IMPL-10B — architecture compliance:** IMPLEMENTATION COMPLETE — IN REVIEW at `5d2c1089b7a121f38cb4dede17004813dfa4bdd2`. Added `OracleApplication` + manual `OracleAppContainer`, moved Core draft and Terminal state/command coordination into `CoreViewModel` and `TerminalViewModel` with immutable `StateFlow` UI state, wired lifecycle-aware collection through the existing single NavHost, preserved bounded saved-state restoration, and added focused JVM tests. Report: `P1-IMPL-10B-oracle-architecture-compliance-report.md`.
- **P3-IMPL-01 — Persistent conversations (Room):** IMPLEMENTATION COMPLETE — IN REVIEW as draft PR #3 (`feature/phase-3-persistent-conversations` → `feature/phase-2-openrouter-chat`, unmerged) at `0a0e3e8a8be005a9c09a1a5efdb84340109fb721`, starting from Phase 2 head `f651017`. Room entities/DAO/database (v2, exported schema, tested 1→2 migration adding the message-ordering index, cascade delete, transactional writes) behind a domain `ConversationRepository`; Core chat saves user messages before sending, persists streamed assistant content throttled (500 ms) plus on complete/cancel/fail, retries failed messages in place, and rebuilds provider context from persisted completed messages; minimal history dialog (search titles/content, open/resume, rename, archive/unarchive, confirmed delete, new chat). Report: `docs/reports/P3-IMPL-01-persistent-conversations-report.md`. Do not merge PR #3 without owner approval.
- **P2-IMPL-01 — OpenRouter integration and working chat:** IMPLEMENTATION COMPLETE — IN REVIEW (unmerged `feature/phase-2-openrouter-chat`) at `d25233d89723ed2894b3aa47a1483494bd1ab24b`, starting from `4a618ae` (PR #2-independent). Provider-neutral `AiProvider` with an OpenRouter adapter (OkHttp SSE streaming, mid-stream/pre-stream error mapping, no silent retries, cancellation cancels the call); Android Keystore AES-GCM encrypted API key in backup-excluded private preferences with save/validate/delete; searchable persisted model catalogue; real Core chat (streamed incremental rendering, cancel retains partials, visible recoverable errors, 100-message in-memory bound; durable history deferred to Phase 3). Report: `P2-IMPL-01-openrouter-chat-report.md`.
- **P1-IMPL-10B.1 — review-findings correction and verification hardening:** IMPLEMENTATION COMPLETE — IN REVIEW at `cd7a6a303cb25c66380a77fd49169ca81dbc6a53`. Split Terminal input/transcript persistence with equality guards (input-only and no-op events do not encode/write transcript); bounded Core drafts at `CORE_MAX_DRAFT_LENGTH = 4_000` on change and restoration with restoration-vs-durability documentation; replaced the tautological container assertion with Robolectric `ComponentActivity`-backed factory ownership and real saved-state restoration tests; removed helper-only `OracleScreenSkeletonTest` and fake `NavigationPolicy` tests; corrected misleading navigation comments; documented the genuine `OracleNavHost` Compose UI-test gap and required infrastructure; deferred the main-thread package metadata lookup pending startup measurement. Report: `P1-IMPL-10B.1-review-findings-report.md`.

## Verification

- **Latest verified CI run:** [#51660112563](https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563) — succeeded for exact implementation commit `cd7a6a303cb25c66380a77fd49169ca81dbc6a53`. Unit tests, lint, debug APK assembly, and artifact upload all succeeded.
- **Latest verified artifact:** [#17798486736](https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563/artifacts/17798486736), `oracle-debug-apk`, 9,580,441 bytes.
- **Unit tests:** 44 JVM tests passing (15 terminal engine, 2 foundation smoke, 6 design tokens, 7 Core ViewModel, 10 Terminal ViewModel, 3 container/factory/Robolectric saved-state wiring, 1 navigation destination model); 9 meaningful tests added and 12 misleading helper-only/fake tests removed from the prior 47.
- **Lint:** 0 errors, 24 warnings (15 dependency-update notices including 6 Lifecycle notices, 3 AGP version notices, 3 obsolete third-party lint custom checks, 1 redundant label, 2 unused resources); no new warning from the Robolectric test dependency and warnings were not suppressed.
- **Build:** debug APK assembly succeeded locally and in CI (CI artifact 9,580,441 bytes).
- **CI steps:** unit tests, lint, debug APK assembly, and artifact upload.
- **Dependencies:** only `org.robolectric:robolectric:4.15.1` added as `testImplementation`; no production dependency or DI framework added.

### Verification limits

The repository still has no Compose UI-test dependency, instrumentation suite, emulator, or device test. P1-IMPL-10B.1 adds Robolectric-backed JVM tests for Android `ComponentActivity` saved-state/factory wiring, but the 44 tests do not constitute automated proof of production `OracleNavHost` composition, `NavBackStackEntry` ViewModel ownership, Compose interaction, focus/keyboard behavior, or TalkBack behavior. The genuine Navigation Compose test gap and required infrastructure are recorded in `P1-IMPL-10B.1-review-findings-report.md`. The package metadata lookup remains synchronous and deferred pending startup measurement. Physical-device verification of P1-IMPL-10B/P1-IMPL-10B.1 and the merge decision remain separate owner acceptance steps; do not mark device verification complete without explicit owner confirmation.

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
