# P1-IMPL-10B.1 — Review-Findings Correction and Verification Hardening Report

## 1. Executive summary and verdict

**Verdict: implementation complete; all TARS findings dispositioned; CI-verified; awaiting independent review and owner acceptance.** P1-IMPL-10B.1 addresses the review findings against P1-IMPL-10B without adding product features, navigation changes, a DI framework, 10C work, a merge, or a release.

Key outcomes:

- Terminal saved-state writes are now split: input changes write only `terminal_input`; transcript encoding and writing occur only when the transcript changes; no-op events write nothing.
- Core drafts are bounded at the ViewModel boundary by `CORE_MAX_DRAFT_LENGTH = 4_000` (UTF-16 code units) on both input and restoration, and the documentation states that `SavedStateHandle` is restoration only, not durable document storage.
- The tautological container assertion is replaced by a genuine factory test using a Robolectric `ComponentActivity` owner: a `TerminalViewModel` created through the container factory executes commands with the container-owned engine/runtime and restores input and transcript through real Android saved-state save/restore.
- Stale helper-only tests and fake `NavigationPolicy` tests were removed; the navigation test now covers only the production destination model and explicitly records the Compose UI-test gap.
- A genuine `OracleNavHost` Compose test was evaluated and judged disproportionate for this corrective task; the gap and required infrastructure are explicitly documented below rather than faked.
- The synchronous `PackageManager.getPackageInfo` lookup in `OracleAppContainer.fromContext()` was reviewed; no concrete startup-concern evidence exists, so it is recorded as a low-priority optimization deferred pending measurement.
- No device, TalkBack, or Compose UI verification is claimed.

## 2. Starting and final commit SHAs

- **Repository:** `yahyasleem404/oracle-ai`
- **Branch:** `feature/oracle-phase-1-foundation`
- **Starting HEAD:** `eb87f6e6123d02917c503da0f3345a4b994736a1`
- **Implementation commit:** `cd7a6a303cb25c66380a77fd49169ca81dbc6a53` — `fix: address P1-IMPL-10B review findings`
- **Documentation/report closure:** this report and the coordination-file updates follow in a documentation-only commit on the same branch.
- **Preflight:** starting HEAD matched the requested commit, branch matched `origin/feature/oracle-phase-1-foundation`, and the worktree was clean.

## 3. TARS finding dispositions

| Ref | Finding | Disposition | Evidence |
|---|---|---|---|
| F1 | Terminal persistence was coupled: input-only edits re-encoded and rewrote the transcript key on every keystroke. | **FIXED** | `TerminalViewModel.updateState` now returns early when state is unchanged, writes `terminal_input` only when input changed, and calls `TerminalSavedStateCodec.encodeTranscript` / writes `terminal_transcript` only when transcript changed. Initialization/restoration performs no writes. |
| F2 | Test hygiene: helper-only screen tests implied production behavior, stale comments claimed nonexistent Robolectric/navigation tests, and `NavigationPolicy` tests faked navigation semantics. | **FIXED** | Deleted `OracleScreenSkeletonTest.kt` (test-local helper objects only; no production references). Removed the local `NavigationPolicy` object and its six tests from `OracleNavigationTest.kt`, retaining only the production destination-model test with truthful KDoc. Corrected the misleading `OracleNavHost` KDoc in `OracleAppShell.kt`. |
| F3 | Navigation verification did not genuinely test `OracleNavHost`, destination ViewModel ownership, or saved-state restoration. | **DOCUMENTED GAP** | No fake or helper-only navigation test was added. Feasibility, required infrastructure, and a concrete future test outline are documented in section 7. |
| F4 | Container wiring test contained the tautology `assertSame(container.terminalEngine, container.terminalEngine)`. | **FIXED** | Removed the tautology. `OracleAppContainerTest` now creates a `TerminalViewModel` through `container.terminalViewModelFactory` with a Robolectric `ComponentActivity` owner, verifies `about` output reflects the injected container runtime, and verifies save/restore of input and transcript through `SavedStateHandle`. |
| F5 | Core draft had no maximum bound and `SavedStateHandle` durability needed clarification. | **FIXED** | Added `CORE_MAX_DRAFT_LENGTH = 4_000`; `CoreViewModel` applies `.take(...)` on draft changes and restoration, avoids redundant writes/no-op state changes, and documents that `SavedStateHandle` is activity-recreation restoration, not durable document storage. Tests cover normal, boundary, oversized, restored, and restored-oversized drafts. |
| F6 | `OracleAppContainer.fromContext()` performs a synchronous package metadata lookup on the main thread. | **DEFERRED — LOW PRIORITY, PENDING MEASUREMENT** | Reviewed; no ANR, StrictMode, startup trace, or benchmark evidence exists showing a startup concern. Changing to async initialization would add lifecycle complexity without evidence. No code change; measurement plan recorded in section 8. |
| F7 | Verification and reporting needed to be exact, honest about limits, and consistent across coordination documents. | **FIXED** | Report records exact commits, files, test delta, local commands/results, CI run/artifact, limitations, and manual checks. `PROJECT_STATUS.md`, `TASKS.md`, `AGENT_HANDOFF.md`, and `README.md` are updated consistently. |

## 4. Detailed changes and rationale

### 4.1 Terminal persistence split

File: `app/src/main/kotlin/com/yahyasleem/oracle/feature/screens/TerminalViewModel.kt`

- `updateState(next)` first returns if `next == current`, so no-op events neither emit nor write saved state.
- Input persistence is isolated: `savedStateHandle[KEY_INPUT] = next.input` runs only when `next.input != current.input`.
- Transcript persistence is isolated: encoding via `TerminalSavedStateCodec.encodeTranscript` and writing `KEY_TRANSCRIPT` run only when `next.transcript != current.transcript`.
- `restoreState()` still restores through `TerminalSavedStateCodec.restore(input, transcript)` with its existing bounds unchanged.
- No restoration-time writes occur; `MutableStateFlow` already suppresses equal emissions, and the equality guard prevents useless save operations before it.

Tests added to `TerminalViewModelTest`:

- `inputOnlyChange_persistsInputWithoutWritingTranscript`
- `inputOnlyChange_afterSubmit_doesNotRewriteStoredTranscript` (uses a sentinel value in the transcript key to prove input-only edits do not re-encode/overwrite it)
- `submitAndClear_persistUpdatedInputAndTranscript`
- `noOpEvents_doNotWriteSavedState`

Existing injected-engine, unknown-command, clear, and restoration tests were retained.

### 4.2 Core draft bound

File: `app/src/main/kotlin/com/yahyasleem/oracle/feature/screens/CoreViewModel.kt`

- Public constant `CORE_MAX_DRAFT_LENGTH = 4_000` is documented as UTF-16 code units.
- `onDraftChange(draft)` stores `draft.take(CORE_MAX_DRAFT_LENGTH)` and skips the write/state update if the bounded draft equals current state.
- Restored draft text is also truncated with `.take(CORE_MAX_DRAFT_LENGTH)`, keeping restoration predictable even if saved state is oversized or hand-modified.
- Rationale for 4,000: it matches the existing terminal per-entry bound (`TERMINAL_MAX_ENTRY_CHARS = 4_000`) and keeps the Core draft tiny relative to Android saved-state/transaction limits while avoiding any durable document-storage feature. At the limit, input is accepted unchanged; over the limit, it is deterministically truncated to the first 4,000 UTF-16 code units.
- KDoc explicitly states that `SavedStateHandle` exists for activity-recreation restoration and is not durable document storage.

Tests added to `CoreViewModelTest` (4 total → 7):

- `onDraftChange_acceptsDraftAtMaximumLength`
- `onDraftChange_truncatesDraftOverMaximumLength` (also verifies restored state matches the truncated draft)
- `restoredDraft_isBoundedToMaximumLength`

New boundary tests plus existing initial/update/multiline/restoration tests cover normal, boundary, oversized, and restoration behavior. (`draft_isRestoredFromSavedStateHandle` already existed and is retained.)

### 4.3 Container factory wiring test

Files: `app/src/test/kotlin/com/yahyasleem/oracle/app/OracleAppContainerTest.kt`, `app/build.gradle.kts`, `gradle/libs.versions.toml`

- The previous `assertSame(container.terminalEngine, container.terminalEngine)` was removed; the remaining engine-runtime assertion still verifies the container-scoped engine executes with injected runtime values.
- Added `terminalViewModelFactory_createsViewModelWithContainerEngine`: obtains `container.terminalViewModelFactory` through `ViewModelProvider` with a Robolectric `ComponentActivity` (a real `SavedStateRegistryOwner`/`ViewModelStoreOwner`), submits `about`, and asserts the transcript output contains the container's injected app name, application ID, version name, and version code. This proves the factory-created ViewModel uses the container-owned engine/runtime rather than a separate engine.
- Added `terminalViewModelFactory_restoresStateThroughSavedStateHandle`: drives input/command/input state, saves instance state to a `Bundle` via `ComponentActivity.saveInstanceState`, destroys the activity, recreates it with the saved `Bundle`, obtains a new ViewModel through the same container factory, and asserts input and transcript restoration.
- Added `org.robolectric:robolectric:4.15.1` as **`testImplementation` only** (version catalog + app test dependency). No production abstraction or test-only hook was added to production code. Robolectric was already present in project history and the local Gradle cache; it is not packaged in the debug APK.

### 4.4 Test hygiene cleanup

- **Deleted** `app/src/test/kotlin/com/yahyasleem/oracle/feature/screens/OracleScreenSkeletonTest.kt`: it contained only test-local helper types (`CoreSubmissionPolicy`, `CoreDraftState`, `TerminalSkeletonPolicy`, `SystemsSkeletonPolicy`) with no production references, plus a destination assertion already covered elsewhere. Its comment falsely claimed Robolectric navigation tests existed.
- **Modified** `app/src/test/kotlin/com/yahyasleem/oracle/navigation/OracleNavigationTest.kt`: removed the test-local `NavigationPolicy` object and six tests that asserted the helper's own behavior; retained the single production destination-model uniqueness/route test and rewrote the class KDoc to state that this is not Navigation Compose/UI coverage.
- **Modified** `app/src/main/kotlin/com/yahyasleem/oracle/navigation/OracleAppShell.kt`: changed the `OracleNavHost` comment from claiming it is “used by navigation tests” to “The single production NavHost for all four top-level destinations.”

## 5. Exact changed files (implementation commit `cd7a6a3`)

| File | Change |
|---|---|
| `app/src/main/kotlin/com/yahyasleem/oracle/feature/screens/TerminalViewModel.kt` | Equality-guarded split input/transcript persistence; transcript encode/write only on transcript change; no writes on restore. |
| `app/src/main/kotlin/com/yahyasleem/oracle/feature/screens/CoreViewModel.kt` | `CORE_MAX_DRAFT_LENGTH = 4_000`, enforcement on change and restore, no-op guard, restoration-vs-durability KDoc. |
| `app/src/main/kotlin/com/yahyasleem/oracle/navigation/OracleAppShell.kt` | Corrected misleading `OracleNavHost` test comment. |
| `app/src/test/kotlin/com/yahyasleem/oracle/feature/screens/CoreViewModelTest.kt` | Added boundary, oversized, and restored-oversized draft tests. |
| `app/src/test/kotlin/com/yahyasleem/oracle/feature/screens/TerminalViewModelTest.kt` | Added input-only persistence, transcript non-rewrite sentinel, submit/clear persistence, and no-op write tests. |
| `app/src/test/kotlin/com/yahyasleem/oracle/app/OracleAppContainerTest.kt` | Removed tautology; added Robolectric Activity-backed factory engine/runtime and saved-state restoration tests. |
| `app/src/test/kotlin/com/yahyasleem/oracle/feature/screens/OracleScreenSkeletonTest.kt` | Deleted helper-only test and stale Robolectric comment. |
| `app/src/test/kotlin/com/yahyasleem/oracle/navigation/OracleNavigationTest.kt` | Removed fake `NavigationPolicy` tests; kept destination-model test; accurate KDoc. |
| `gradle/libs.versions.toml` | Added Robolectric `4.15.1` version and `robolectric` library alias. |
| `app/build.gradle.kts` | Added `testImplementation(libs.robolectric)`. |

Documentation files changed in the closure commit: `P1-IMPL-10B.1-review-findings-report.md` (new), `PROJECT_STATUS.md`, `TASKS.md`, `AGENT_HANDOFF.md`, and `README.md` current-state summary.

## 6. Test coverage delta

| Suite | Before | After | Difference |
|---|---:|---:|---|
| `FoundationSmokeTest` | 2 | 2 | 0 |
| `OracleDesignTokensTest` | 6 | 6 | 0 |
| `OracleAppContainerTest` | 1 | 3 | +2 (factory owns container engine/runtime; real saved-state restore) |
| `TerminalParserTest` | 15 | 15 | 0 |
| `CoreViewModelTest` | 4 | 7 | +3 (boundary, oversized, restored bound) |
| `TerminalViewModelTest` | 6 | 10 | +4 (input-only write, no transcript rewrite, submit/clear writes, no-op writes) |
| `OracleScreenSkeletonTest` | 6 | 0 | −6 (helper-only tests deleted) |
| `OracleNavigationTest` | 7 | 1 | −6 (fake `NavigationPolicy` tests removed; destination model test retained) |
| **Total** | **47** | **44** | **−3 net (+9 meaningful, −12 misleading)** |

Removed tests were not replaced with equivalent fake assertions. Remaining JVM tests exercise production ViewModels, the production `TerminalEngine`/`TerminalRegistry`, `TerminalSavedStateCodec`, the manual container factory (through real Android lifecycle/saved-state APIs under Robolectric), and the production destination model.

## 7. Navigation Compose verification feasibility and gap

**Investigation performed:** inspected `OracleAppShell.kt`, existing test setup, `app/build.gradle.kts`, version catalog, CI workflow, and prior history. The earlier Robolectric navigation test (`e5d3e0d^`) only invoked `oracleDestinations()` placeholder graph; it never rendered `OracleNavHost`, never composed a screen, and never exercised `NavBackStackEntry` ViewModel ownership or saved-state restoration. It was removed previously and its replacement `NavigationPolicy` tests were test-local helpers.

**Conclusion:** a genuine `OracleNavHost` Compose test is feasible in principle but disproportionate for P1-IMPL-10B.1 without adding a larger testing stack:

1. Rendering `OracleNavHost` requires Compose UI testing (`androidx.compose.ui:ui-test-junit4` aligned with BOM `2024.12.01`, plus a test activity/manifest or Robolectric Compose host setup). The repository currently has no `ui-test-junit4` dependency and those artifacts were not present in the local cache.
2. Verifying destination ViewModel ownership/restoration would also require navigation testing support (`navigation-testing` for `TestNavHostController` or a real `NavHostController` host) and a `SavedStateRegistryOwner`/ActivityScenario or Robolectric Activity recreation harness, plus assertions against production state.
3. CI has no emulator or instrumentation job; adding Compose UI test execution to CI would require a deliberate dependency and test-manifest/CI decision outside this corrective milestone. Adding only Robolectric for Android components was scoped narrowly to the container factory test.

**Gap retained:** automated proof of `OracleNavHost` composition, `NavBackStackEntry` ViewModel ownership/retention, Compose UI rendering, lifecycle-triggered recomposition, and real navigation back-stack/saved-state behavior remains absent. No helper test is presented as proof.

**Required future infrastructure / outline:** add Compose UI test artifacts compatible with the approved BOM (`ui-test-junit4`, test manifest/activity), a compatible `TestNavHostController` or ActivityScenario harness, and a CI-runnable JVM/Robolectric Compose test that renders production `OracleNavHost(navController, container)`, navigates to Core/Terminal, asserts destination-scoped ViewModel state retention across recomposition/navigation, saves and recreates the host, and verifies restoration. Alternatively, an instrumentation test task on an emulator/device could cover this; neither is authorized in this task.

## 8. Package metadata lookup review disposition

`OracleApplication.onCreate()` calls `OracleAppContainer.fromContext(this)`, which performs one synchronous `context.packageManager.getPackageInfo(context.packageName, 0)` plus constructor/engine setup. Review found no concrete evidence of a startup concern: there is no StrictMode violation trace, ANR report, Perfetto/Macrobenchmark startup measurement, or baseline profile analysis. The container is needed synchronously to construct ViewModels/factories, and moving metadata lookup to async initialization would introduce lifecycle/race complexity and behavior changes without measurement evidence.

**Disposition:** keep the current synchronous implementation; record as a low-priority optimization deferred pending measurement. If future startup measurement identifies package-manager cost, evaluate caching/measurement techniques (e.g., startup macrobenchmark or Perfetto trace) before changing initialization; do not introduce premature async container initialization. No code change in this task.

## 9. Verification commands and results

All local commands were run in the repository Docker environment (`cimg/android:2024.11.1`) against the implementation source (same tree as commit `cd7a6a3`):

### `./gradlew testDebugUnitTest`

- **Result:** `BUILD SUCCESSFUL`
- **Tests:** 44 passing, 0 failures, 0 errors, 0 skipped.
- Per suite: `FoundationSmokeTest` 2, `OracleDesignTokensTest` 6, `OracleAppContainerTest` 3 (Robolectric), `TerminalParserTest` 15, `CoreViewModelTest` 7, `TerminalViewModelTest` 10, `OracleNavigationTest` 1.

### `./gradlew lint`

- **Result:** `BUILD SUCCESSFUL`
- **Summary:** 0 errors, 24 warnings.
- Breakdown: 15 Gradle dependency-update notices (including the existing 6 Lifecycle notices), 3 Android Gradle Plugin version notices, 3 obsolete third-party lint custom-check notices, 1 redundant label, 2 unused resources. No new warning from the Robolectric test dependency; warnings were not suppressed.

### `./gradlew assembleDebug`

- **Result:** `BUILD SUCCESSFUL`
- Local APK: `app/build/outputs/apk/debug/app-debug.apk`, 10,008,324 bytes, SHA-256 `be2dc9c7952291443eeeab926df250a190a443808adefa251a3d53d92820c537` (local Docker SDK/build-tools environment).

### CI — exact implementation commit

- **Run:** [#51660112563](https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563)
- **Exact head SHA:** `cd7a6a303cb25c66380a77fd49169ca81dbc6a53`
- **Conclusion:** success (workflow run 2m42s)
- **Steps:** unit tests, lint, debug APK assembly, and artifact upload all succeeded.
- **Artifact:** `oracle-debug-apk`, ID `17798486736`, 9,580,441 bytes, digest `sha256:db926140708234fbad425bfb3c5a96c739ba9929a95a2269439647e76bb4f218`.
- **Artifact link:** https://github.com/yahyasleem404/oracle-ai/actions/runs/51660112563/artifacts/17798486736

The documentation-only closure commit on this branch is verified by the same Android CI workflow after push; its CI result is reported in the handoff response rather than pre-recorded here to avoid a self-referential commit.

## 10. Remaining manual checks and limitations

- **No device or emulator verification was performed.** Compose rendering, keyboard/focus behavior, scrolling, visual appearance, TalkBack semantics, and real activity recreation on a physical device remain unverified by automation.
- **Navigation Compose gap:** `OracleNavHost` composition, `NavBackStackEntry` ViewModel ownership, and real navigation saved-state restoration remain manual/future-test checks (section 7).
- **Manual device checks still recommended:** rotate/recreate on Core and Terminal to confirm draft, input, and transcript restoration with the 4,000-character limit; verify Terminal input-only typing does not corrupt transcript after submit; verify navigation between destinations and process/rotation restoration; confirm TalkBack and layout parity remain unchanged; verify the debug APK from CI installs and launches on the owner device.
- **Container test scope:** Robolectric tests real Android lifecycle/saved-state APIs in a JVM host, not on-device behavior; it proves factory ownership and `SavedStateHandle` path under that host.
- **Package metadata lookup:** deferred pending startup measurement (section 8).
- **Scope:** P1-IMPL-10C was not started; no merge, release, new product feature, navigation redesign, DI framework, database/network/AI/persistence addition, or unrelated cleanup occurred. `main` remains unmerged and no release was made.
