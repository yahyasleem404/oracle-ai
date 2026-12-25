# ORACLE Phase 1 — Hermes review handoff

**Date:** 2026-12-23  
**Reviewed commit:** `6f50e9b` (`main`)  
**Scope:** `AGENTS.md`, `README.md`, `docs/phase-1-technical-blueprint.md`, `docs/research/hermes-android-research.md`, `docs/ORACLE-implementation-plan.md`  
**Status:** Documentation-only review. No application code changes, no `main` changes, no merge, no GitHub write access used.

## Verdict

**Not ready to begin Phase 1 implementation as written.** The blueprint’s architecture is largely sound and is **ready with changes**; the repository is documentation-only and has no Android project, Gradle wrapper, CI workflow, or app module. The first implementation task is therefore project bootstrap, not foundation.

## Repository evidence

- Tracked files: `AGENTS.md`, `README.md`, `docs/ORACLE-implementation-plan.md`, `docs/phase-1-technical-blueprint.md`, and two research notes.
- No `gradlew`, `settings.gradle.kts`, `app/`, `.github/workflows/`, or `.gitignore`.
- Single documentation commit; no build artifacts or test stack.

## Key findings

### Blocker
1. **No Android project, Gradle wrapper, or CI.** The blueprint assumes inspection and a build; there is nothing to build. Bootstrap the project before calling Phase 1 foundation. Add `gradlew`, settings/module build files, app manifest/dependencies, `.gitignore`, and a CI workflow.

### High
2. **Toolchain/SDK matrix unspecified.** Decide and document application ID/namespace, `minSdk`, `targetSdk`, `compileSdk`, JDK (17 is a safe baseline for AGP 8.x), Gradle, AGP, Kotlin, Compose plugin, and testing libraries. Use a version catalog; verify compatibility; set the wrapper distribution checksum if possible. “Preserve existing SDK/application identity” is impossible until the project exists.
3. **CI is required but absent.** Add a workflow using the Gradle wrapper, Android SDK setup, JDK 17, unit tests, `assembleDebug`, optional lint only if configured, and artifact upload. Use a unique artifact name and short retention. A build-only CI is weak without terminal-parser tests.
4. **Hilt is not justified at Phase 1.** Defer; use manual DI/container. Add Hilt later only when a concrete need appears, with KSP and pinned versions. Remove the vague “provided the current project setup supports it cleanly” condition.

### Medium
5. **State-restoration scope is ambiguous.** Define what must survive ordinary recreation vs process death. `SavedStateHandle`/`rememberSaveable` for selected destination and small drafts; terminal transcript may reset; do not promise full process-death recovery for unpersisted data. Chat drafts in Bundles can hit size limits.
6. **Offline/local-first needs explicit checks.** No network/startup work, WorkManager/foreground services, analytics, or remote config in Phase 1. Add an airplane-mode test and code-review checklist. The homelab must remain optional; no mandatory Hermes/homelab dependency.
7. **Artifact retrieval and physical-device testing need specifics.** Define artifact name/retention/download path, debug-only (no release signing), and a device matrix: at least one minSdk device and one newer OS; test offline, rotation/background, keyboard, long output, font scaling, dark/light, touch targets, and screen-reader basics. CI/emulator is not a substitute.
8. **Terminal/transcript bounds need definition.** Specify max transcript entries/bytes and overflow policy; `clear` is UI-local and should not imply deleting persisted data. Keep the terminal a command interpreter, not a shell; no `Runtime.exec`, `ProcessBuilder`, or reflection-based dispatch. Later agent tools/skills must share explicit authorization.

### Low
9. **Package structure/design tokens are reasonable; build lazily.** The smaller Phase 1 tree is appropriate. Avoid empty packages and a large design-system framework; extract shared tokens/components only when reuse appears.
10. **No `.gitignore` or build docs.** Add `.gitignore` for build outputs, IDE files, `local.properties`, and signing material; add a short build/development README with prerequisites, commands, CI artifact retrieval, and limitations.

## Recommended next actions by agent

- **OpenCode / bootstrap:** create the Gradle wrapper, app module, `.gitignore`, and minimal CI workflow; no feature code. Then `assembleDebug` must succeed.
- **ChatGPT:** resolve open decisions before implementation: navigation pattern, theme scope, minSdk/application ID, Home content density; update the blueprint with a toolchain matrix and CI steps.
- **Hermes:** this note is the independent review; continue to challenge operational assumptions. Keep the homelab optional.
- **Claude Free:** optional focused review of one bounded question (terminal command safety or state restoration); do not block the phase.
- **Meta Muse:** UX/navigation direction only; no implementation.
- **GitHub Copilot:** assist only after implementation is approved; review every diff.

## Acceptance reminders

- Critical: no homelab dependency; offline operation; no arbitrary shell execution; CI builds a debug APK artifact; physical-device install/launch; state restoration; honest “AI not connected” state; no fake capabilities.
- Open decisions: navigation pattern, theme scope, minSdk, application ID, Home content density.
- Full review details and evidence are in the review response; this note is the handoff summary.