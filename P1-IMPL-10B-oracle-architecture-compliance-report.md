# P1-IMPL-10B — Oracle Architecture Compliance Report

## 1. Starting and final HEAD

- **Repository:** `yahyasleem404/oracle-ai`
- **Branch:** `feature/oracle-phase-1-foundation`
- **Starting HEAD:** `3c70f475a797631ef0ac11dbd0a56001d1845d22`
- **Final implementation HEAD:** `5d2c1089b7a121f38cb4dede17004813dfa4bdd2`
- **Implementation commit:** `5d2c1089b7a121f38cb4dede17004813dfa4bdd2` — `refactor: move Core and Terminal state into ViewModels`
- **Documentation/report closure:** this report and coordination-file updates follow in a documentation-only commit on the same branch.
- **Working tree before implementation:** clean; preflight matched the requested starting HEAD.

## 2. Changed files and purpose

### Application and dependency wiring

- `app/src/main/kotlin/com/yahyasleem/oracle/app/OracleApplication.kt` (new): Application entry point that constructs and owns the application container during `onCreate()`.
- `app/src/main/kotlin/com/yahyasleem/oracle/app/OracleAppContainer.kt` (new): explicit manual dependency container providing terminal runtime information, the application-scoped terminal engine, and ViewModel factories.
- `app/src/main/AndroidManifest.xml`: registers `.app.OracleApplication` as the Android application class.
- `app/src/main/kotlin/com/yahyasleem/oracle/MainActivity.kt`: obtains the container from `OracleApplication` outside composition and passes it explicitly to `OracleAppShell`.

### ViewModels and Compose integration

- `app/src/main/kotlin/com/yahyasleem/oracle/feature/screens/CoreViewModel.kt` (new): immutable `CoreUiState`, `StateFlow` exposure, draft-change event, and `SavedStateHandle` draft restoration.
- `app/src/main/kotlin/com/yahyasleem/oracle/feature/screens/TerminalViewModel.kt` (new): injected `TerminalEngine`, immutable `TerminalUiState` via `StateFlow`, input-change/submit/clear events, and `SavedStateHandle` restoration using the existing terminal saved-state codec.
- `app/src/main/kotlin/com/yahyasleem/oracle/feature/screens/CoreScreen.kt`: collects `CoreUiState` with `collectAsStateWithLifecycle()` and forwards draft events to the ViewModel; stateless content composable and preview remain intact.
- `app/src/main/kotlin/com/yahyasleem/oracle/feature/screens/TerminalScreen.kt`: collects state lifecycle-safely, forwards input/submit/clear events, removes composable-side runtime/engine construction and saved-state saver; focus, keyboard, scrolling, and stateless preview remain in Compose.
- `app/src/main/kotlin/com/yahyasleem/oracle/navigation/OracleAppShell.kt`: passes the container through the single NavHost and obtains destination-scoped ViewModels through the container's factories. Navigation structure and adaptive behavior are unchanged.

### Build dependencies

- `gradle/libs.versions.toml`: adds Lifecycle `2.8.7` and library aliases for `lifecycle-viewmodel-compose` and `lifecycle-runtime-compose`.
- `app/build.gradle.kts`: declares those two AndroidX Lifecycle dependencies.

### Tests

- `app/src/test/kotlin/com/yahyasleem/oracle/feature/screens/CoreViewModelTest.kt` (new): initial state, draft updates, multiline preservation, and saved-state restoration.
- `app/src/test/kotlin/com/yahyasleem/oracle/feature/screens/TerminalViewModelTest.kt` (new): initial state, input updates, command submission, injected-engine output, safe unknown-command error, clearing, and saved-state restoration.
- `app/src/test/kotlin/com/yahyasleem/oracle/app/OracleAppContainerTest.kt` (new): verifies the container owns one application-scoped terminal engine and constructs it with the injected runtime information.

### Documentation and coordination

- `P1-IMPL-10B-oracle-architecture-compliance-report.md` (new): this compliance and verification report.
- `PROJECT_STATUS.md`, `TASKS.md`, `AGENT_HANDOFF.md`, and `README.md`: record P1-IMPL-10B completion, verified commit/CI/artifact evidence, remaining review/device-verification limits, and that P1-IMPL-10C has not started. These updates are documentation-only and preserve the branch's unmerged status.

## 3. Dependency changes and rationale

### Added

- `androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7` — ViewModel ownership/factory integration in Compose.
- `androidx.lifecycle:lifecycle-runtime-compose:2.8.7` — lifecycle-aware `StateFlow` collection with `collectAsStateWithLifecycle()`.

`lifecycle-viewmodel-compose` transitively supplies Lifecycle ViewModel and SavedStateHandle support; no separate coroutines, serialization, Hilt, Koin, Room, DataStore, Retrofit, WorkManager, or AI library was added.

### Version inspection and compatibility

Google Maven metadata, POMs, and AAR metadata were inspected before selection. The latest stable line is newer than 2.8.7, but:

- Lifecycle `2.11.1` requires `compileSdk 37` and Android Gradle Plugin `9.1.0`, which are incompatible with this project's `compileSdk 35` and AGP `8.7.2`.
- Lifecycle `2.9.4` and `2.10.0` are compatible with the SDK/AGP levels, but their Compose artifacts depend on Compose runtime/UI `1.9.0`. The current Compose BOM (`2024.12.01`) pins runtime/UI `1.7.6`, so adopting them would force an unintended Compose upgrade beyond the approved BOM.
- Lifecycle `2.8.7` is stable, requires only `compileSdk 34` / AGP `1.0.0` minimum, and declares Compose runtime dependencies (`1.6.0`/`1.7.1`) that the existing BOM resolves at `1.7.6` without upgrading Compose or Kotlin.

## 4. Application dependency-container design

- `OracleApplication` is registered in the manifest and initializes `OracleAppContainer` in `onCreate()`.
- `OracleApplication` owns the container for the process lifetime; `MainActivity` retrieves it and passes it explicitly into `OracleAppShell`/`OracleNavHost`.
- `OracleAppContainer` constructs `TerminalRuntimeInfo` from application/package metadata once and owns a single `TerminalEngine` backed by `TerminalRegistry(terminalRuntimeInfo)`.
- Core and Terminal ViewModels are created through small explicit `viewModelFactory` factories provided by the container. Each factory receives `SavedStateHandle` through `createSavedStateHandle()`.
- There is no mutable global service locator, no dependency construction in screen composables, and no hidden static engine instance.

## 5. ViewModel and StateFlow design

### CoreViewModel

- Public state: `StateFlow<CoreUiState>` backed by `MutableStateFlow` and exposed as read-only.
- `CoreUiState` is an immutable data class containing `draft`.
- Explicit event: `onDraftChange(draft: String)`.
- Provider status remains the existing truthful disconnected UI; no send/chat/persistence/network behavior was added.

### TerminalViewModel

- Injected `TerminalEngine`; it does not construct a registry or engine.
- Public state: `StateFlow<TerminalUiState>` backed by `MutableStateFlow` and exposed as read-only.
- Explicit events: `onInputChange(input)`, `onSubmit()`, and `onClear()`.
- Delegates all command parsing, execution, transcript limits, error handling, and clearing to the existing production `TerminalEngine` and `TerminalRegistry` without grammar changes.
- Existing command/output limits and error behavior remain owned by the domain layer.

### Compose integration

- `CoreScreen` and `TerminalScreen` collect state using `collectAsStateWithLifecycle()` and forward explicit events.
- ViewModels are resolved inside each NavHost destination, so they are scoped to the corresponding `NavBackStackEntry` and retained consistently with the single NavHost/adaptive navigation design.
- `CoreScreenContent` and `TerminalScreenContent` remain stateless and independently renderable by previews.
- Home and Systems have no forced ViewModel; Systems disclosure state stays in Compose with saveable state.

## 6. State-restoration behavior

- **Core:** draft text is stored in `SavedStateHandle` on every change and restored when `CoreViewModel` is recreated with saved state. This preserves configuration-change/activity-recreation behavior without adding durable storage.
- **Terminal:** input and transcript are saved into `SavedStateHandle` using the existing `TerminalSavedStateCodec`, preserving its input/entry/saved-size bounds. On restoration, `TerminalViewModel` rebuilds `TerminalUiState` through that codec. Transcript and input therefore retain the existing bounded save/restore behavior.
- **Systems:** disclosure expansion remains in Compose `rememberSaveable`.
- **Not promised:** no database/DataStore persistence or process-durability beyond what Android saved-state/Navigation restoration provides.

## 7. Verification commands and results

All commands were run locally in the Android build environment against implementation commit `5d2c1089b7a121f38cb4dede17004813dfa4bdd2`:

### `./gradlew testDebugUnitTest`

- **Result:** `BUILD SUCCESSFUL in 1m 54s`
- **Tests:** 47 passing, 0 failures:
  - `OracleAppContainerTest`: 1
  - `TerminalParserTest`: 15
  - `CoreViewModelTest`: 4
  - `OracleScreenSkeletonTest`: 6
  - `TerminalViewModelTest`: 6
  - `FoundationSmokeTest`: 2
  - `OracleNavigationTest`: 7
  - `OracleDesignTokensTest`: 6

### `./gradlew lint`

- **Result:** `BUILD SUCCESSFUL in 2m 31s`
- **Summary:** 0 errors, 24 warnings.
- The prior baseline was 18 warnings; the six additional notices are Gradle dependency-update warnings for the newly added Lifecycle 2.8.7 libraries. Existing unrelated warnings were not suppressed or cleaned up.

### `./gradlew assembleDebug`

- **Result:** `BUILD SUCCESSFUL in 4m 56s`
- Debug APK produced at `app/build/outputs/apk/debug/app-debug.apk` (approximately 9.6 MB).

### Combined verification

```bash
./gradlew testDebugUnitTest lint assembleDebug
```

- **Result:** `BUILD SUCCESSFUL in 1m 8s` (incremental/up-to-date after the individual runs).

## 8. CI run and artifact

- **Run:** [#51645499156](https://github.com/yahyasleem404/oracle-ai/actions/runs/51645499156)
- **Exact head SHA:** `5d2c1089b7a121f38cb4dede17004813dfa4bdd2`
- **Conclusion:** success
- **Steps:** unit tests succeeded in 1m 22s; lint succeeded in 27s; debug APK assembly succeeded in 41s; artifact upload succeeded.
- **Artifact:** `oracle-debug-apk`, ID `17792122908`, 9,580,106 bytes
- **Artifact link:** https://github.com/yahyasleem404/oracle-ai/actions/runs/51645499156/artifacts/17792122908

## 9. Known limitations and manual verification still needed

- Automated verification remains JVM-only. There is no Compose UI/instrumentation test setup, emulator, or physical-device test in this environment.
- ViewModel state, event handling, dependency wiring, and `SavedStateHandle` restoration are unit-tested, but real Compose rendering, lifecycle-aware collection during activity recreation, NavBackStackEntry ViewModel ownership, focus/keyboard behavior, scrolling, and TalkBack behavior have not been verified on a device.
- Visual behavior was intentionally preserved; physical-device visual and interaction review remains an owner acceptance step.
- Lint has 24 warnings (up from the 18-warning baseline because of Lifecycle dependency-update notices); unrelated warnings were not modified.

## 10. Scope confirmation

- P1-IMPL-10C was not started.
- No merge into `main` and no release occurred.
- Manual dependency injection only; no Hilt, Koin, or other DI framework was added.
- No AI connectivity, chat sending, persistence, new product features, command-grammar changes, visual redesign, navigation changes, modularization, or unrelated warning cleanup was introduced.
- Application identity, SDK levels, and license were not changed.
