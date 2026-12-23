# ORACLE — Active Agent Handoff

This file contains the current assignment only. The technical lead replaces the active assignment when work changes. Historical reports and decisions should be linked, not accumulated here.

## Current assignment

**Assignment ID:** ORACLE-P1-IMPL-02  
**Milestone:** Phase 1 foundation — Android/Gradle bootstrap  
**Coordinator:** ChatGPT  
**Primary agent:** OpenCode  
**Status:** IN PROGRESS  
**Branch:** `feature/oracle-phase-1-foundation`  
**Approved blueprint:** `docs/phase-1-technical-blueprint.md` on `main` (owner-approved scope; current revision)  
**Authorization:** Phase 1 scope is approved. The project owner has explicitly approved application ID and Kotlin namespace `com.yahyasleem.oracle`. This assignment authorizes only the bounded project/build foundation described below.

### OpenCode — P1-IMPL-02

**Objective:** Create the smallest reliable, reproducible native Android project foundation that can install, launch, build locally through the Gradle wrapper, and produce a debug APK through GitHub Actions.

**Read first:**
1. `AGENTS.md`
2. `PROJECT_STATUS.md`
3. `DECISIONS.md`
4. `TASKS.md`
5. `docs/phase-1-technical-blueprint.md`
6. `README.md`

**Approved identity — do not change:**
- Android `applicationId`: `com.yahyasleem.oracle`
- Kotlin/Gradle Android `namespace`: `com.yahyasleem.oracle`
- App display name: `ORACLE`

**Allowed scope:**
- Create the single-module Kotlin/Jetpack Compose Android application and Gradle wrapper.
- Select stable, mutually compatible Gradle, Android Gradle Plugin, Kotlin, Compose plugin/BOM, and Android SDK versions. Verify compatibility from authoritative release documentation or plugin metadata; record exact versions and rationale in the report. Do not use preview/canary releases.
- Select and configure a compatible Java toolchain; prefer the project's documented baseline and avoid unnecessary toolchain complexity.
- Configure the minimum required dependencies for a launchable Compose + Material 3 app and tests. Do not add dependencies for future features.
- Create the minimal application class/entry point and a single launchable Activity that displays a plain, truthful ORACLE foundation screen. Do not implement the four destination screens, final visual design, navigation, terminal, AI, persistence, or integrations in this task.
- Add the minimum unit-test setup and a GitHub Actions workflow that uses the Gradle wrapper, runs available unit tests, assembles the debug APK, and uploads the APK artifact.
- Add only essential project-level configuration and concise build instructions if needed.

**Explicitly out of scope:**
- Design system implementation beyond the minimum theme required to launch Compose.
- Home/Core/Terminal/Systems feature implementation or navigation.
- OpenRouter, network calls, Room, DataStore, memory, chat history, skills, Obsidian, other integrations, voice, web search, homelab.
- Arbitrary shell/process execution, background workers, analytics, remote config, production signing, secrets, or unrelated README/research rewrites.
- Hilt or any DI framework; Phase 1 uses a small manual dependency container if/when dependencies require one.
- Any change to the approved application ID, namespace, display name, or Phase 1 scope.

**Branch and change control:**
- Start from the latest `main`; create only `feature/oracle-phase-1-foundation`.
- Inspect branch and working tree before editing. Do not overwrite existing work.
- Keep changes focused. Do not merge, push directly to `main`, or release.
- Do not commit secrets, local SDK paths, machine-specific configuration, or generated APKs.
- If a required change falls outside this scope or materially changes architecture/security/product behavior, stop and report the issue before proceeding.

**Acceptance criteria:**
1. Gradle wrapper is committed and executable in CI.
2. `applicationId` and `namespace` are exactly `com.yahyasleem.oracle`; display name is `ORACLE`.
3. Stable, mutually compatible toolchain/dependency versions are pinned; no preview versions.
4. A clean checkout can build using the wrapper without relying on local machine configuration.
5. The app installs and launches to a minimal ORACLE screen on an available emulator or physical device; report the exact test environment.
6. Unit-test task executes successfully (include at least a minimal meaningful project smoke test where practical).
7. GitHub Actions runs wrapper-based tests and debug APK assembly and uploads the APK artifact.
8. No future-phase dependencies/features or forbidden capabilities are introduced.
9. Report exact branch, commit, changed files, versions, commands, test/build outcomes, CI run/artifact link, manual device/emulator checks, and known limitations.

**Required report format:**
1. Executive summary and completion verdict.
2. Branch and commit.
3. Exact toolchain/dependency/SDK versions with compatibility rationale and evidence.
4. Changed-file list and purpose of each.
5. Build/test/CI commands and exact outcomes.
6. APK artifact and workflow run link.
7. Device/emulator and OS used for launch verification.
8. Deviations, risks, and unresolved issues.
9. Explicit confirmation that no secrets, production signing material, or out-of-scope features were added.

Return the report to the project owner in the ORACLE command-centre conversation. Do not merge. Wait for review and the next assignment.

### ChatGPT — technical lead

Review the diff against the approved blueprint and this task boundary. Verify build configuration, dependency choices, workflow behavior, app identity, and test evidence. Update project status and task records only after evidence is supplied. Do not approve or merge on the owner's behalf.

### Project owner — approval gates

The owner retains approval over consequential architecture/security changes, scope expansion, deviations, merges, and releases. This task does not authorize any of those beyond the explicit bootstrap scope above.

## Return protocol

Each agent returns its report to the project owner, who brings it to the ORACLE command-centre conversation. Include the exact document/commit reviewed where possible. Do not report a task as complete merely because an agent was assigned.

## Next handoff gate

Phase 1 scope is already approved. Before P1-IMPL-02, confirm the application ID/package identity. Then issue a bounded bootstrap assignment identifying the current approved blueprint revision, feature branch, allowed files, toolchain-selection constraints, and acceptance evidence. SDK/toolchain choices must be evidence-based and reported before implementation; no consequential scope or security deviation is permitted.
