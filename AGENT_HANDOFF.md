# ORACLE — Active Agent Handoff

## Current assignment

**Assignment ID:** ORACLE-P1-IMPL-08  
**Milestone:** Phase 1 — Core draft restoration and consolidated verification  
**Coordinator:** ChatGPT  
**Primary agent:** OpenCode  
**Status:** QUEUED — assignment prepared; implementation not yet started  
**Branch:** `feature/oracle-phase-1-foundation`  
**Required starting HEAD:** `d0bdc4f17cba345385855ea4f05a04b1abd5b52d`  
**Previous milestone:** P1-IMPL-07 implementation at the required HEAD passed CI run [#51570879727](https://github.com/yahyasleem404/oracle-ai/actions/runs/51570879727); artifact [#17762635072](https://github.com/yahyasleem404/oracle-ai/actions/runs/51570879727/artifacts/17762635072) was verified. The owner installed and tested it. All reported checks passed except Core composer draft text was lost on device rotation. P1-IMPL-07 therefore remains IN REVIEW until this defect is resolved and owner-verified.  
**Approved identity:** `com.yahyasleem.oracle` / display name `ORACLE`.

## Read first

1. `AGENTS.md`
2. `PROJECT_STATUS.md`
3. `DECISIONS.md` — especially D-012, D-016, and D-017
4. `TASKS.md`
5. `docs/phase-1-technical-blueprint.md`
6. `README.md`

## Context and objective

P1-IMPL-02 through P1-IMPL-06 are complete and owner-accepted. P1-IMPL-07 implemented lifecycle, keyboard, responsive-layout, and accessibility polish. Its source, tests, lint, CI, and APK artifact were independently reviewed; the owner tested the APK and reported the UI behavior good except that a typed Core draft does not survive rotation.

The owner explicitly requested that the draft-restoration correction be bundled with meaningful additional work rather than handled as a standalone tiny update. This assignment therefore combines:
1. Root-cause diagnosis and correction of Core draft loss on rotation.
2. Focused tests for the actual production state/restoration path where the existing toolchain makes this feasible.
3. Consolidated Phase 1 verification, including existing test gaps, lint, debug build, CI, and a fresh APK artifact.

Do not invent new product features or broaden the design scope. The additional work in this batch is verification and reliability, not feature expansion.

## Mandatory preflight

1. Verify branch is `feature/oracle-phase-1-foundation`.
2. Verify HEAD is exactly `d0bdc4f17cba345385855ea4f05a04b1abd5b52d` or a direct descendant.
3. Verify working tree is clean.
4. If any condition fails, stop and report; do not reset, rebase, cherry-pick, or overwrite work.
5. Read the current Core screen, state owner/ViewModel (if any), navigation host, activity configuration handling, manifest, theme/configuration resources, and all relevant tests before editing.

## Allowed scope

### A. Diagnose and fix Core draft restoration

- Reproduce or trace why Core composer text is lost on an ordinary device rotation despite the current saveable-state implementation.
- Identify the actual root cause. Inspect state ownership and lifetime, navigation destination composition, activity recreation/configuration handling, saveable-state registry ownership, and any parent-level content replacement as relevant.
- Fix the underlying issue using the simplest architecture-consistent mechanism.
- Preserve the intended Phase 1 contract: the unsent Core draft survives ordinary activity recreation/rotation. Do not promise durable persistence after force-stop, app-data loss, or arbitrary process death.
- Do not merely add another superficial `rememberSaveable` call without proving the owning saveable state survives the relevant lifecycle.
- Do not silently clear the draft on navigation or unrelated UI events.

### B. Testing and verification improvements

- Add the strongest reliable regression test available for the production draft-state/restoration path.
- Prefer existing dependencies and the configured test stack. Do not reintroduce Robolectric/navigation-testing or add a new test framework solely to chase coverage; explain any concrete need before proposing a dependency.
- Clearly distinguish production UI/state tests from helper-only policy tests.
- Revisit the P1-IMPL-05 helper-only test limitation and add meaningful production-path coverage where feasible with the existing project setup. Do not claim that helper-only tests prove Compose or Navigation Compose behavior.
- Run the complete existing unit-test suite and configured lint.
- Run the debug APK assembly and ensure the CI workflow performs the required checks and uploads the APK. Change CI only if a concrete gap is found; avoid unrelated workflow refactors.

### C. Regression protection

- Preserve the P1-IMPL-07 keyboard/IME behavior, adaptive navigation, accessibility semantics, scroll behavior, and API-specific theme resource fix.
- Preserve the bounded Terminal saved-state codec and all terminal safety boundaries.
- Do not regress navigation or any previously accepted screen behavior.
- Provide a concise manual owner-device checklist, especially rotation with a non-empty multiline Core draft.

## Explicit exclusions and safety boundaries

- No new product features, redesign, theme selector, light theme, or broad design-system rewrite.
- No AI/provider connectivity, conversation persistence, memory, skills, integrations, Obsidian, voice, web search, or background jobs.
- No shell/process execution, arbitrary file access, model-generated command execution, or unrestricted Android system mutation.
- No new dependencies or test frameworks without a demonstrated need and prior approval.
- Do not change application ID, namespace, display name, SDK/toolchain, navigation architecture, command grammar, terminal safety model, or project license.
- Do not weaken or bypass `TerminalSavedStateCodec`.
- Do not refactor unrelated features or alter unrelated command-engine behavior.
- Do not merge, release, push to `main`, or begin Phase 2.

## Implementation and branch discipline

1. Complete the mandatory preflight and inspect before editing.
2. Report the draft-loss root cause before or alongside the implementation summary.
3. Make focused changes justified by the root cause and verification findings.
4. Run:
   ```bash
   ./gradlew --no-daemon testDebugUnitTest assembleDebug
   ./gradlew --no-daemon :app:lintDebug
   ```
   If lint task naming differs, inspect available tasks and report the exact equivalent. Run any existing production UI/instrumentation checks that are practical without unapproved dependencies.
5. Commit and push only to `feature/oracle-phase-1-foundation`.
6. Verify successful CI for the exact final commit and a fresh downloadable debug APK artifact.
7. Do not begin Phase 2 or make any merge/release changes.

## Acceptance criteria

1. Root cause of Core draft loss on rotation is identified and documented.
2. A non-empty Core draft, including multiline text, survives ordinary device rotation/activity recreation.
3. Regression coverage exercises the production state/restoration path as directly as the available test stack permits; limitations are explicit.
4. No draft is silently lost during ordinary navigation or unrelated UI events covered by the intended contract.
5. P1-IMPL-07 keyboard, responsive layout, and accessibility behavior remains intact.
6. Terminal transcript/input saved-state bounds and command safety remain intact.
7. Relevant tests pass; no tests are weakened or deleted to obtain a green build.
8. Lint passes, or any remaining warnings are enumerated and classified with evidence.
9. Debug APK assembles successfully.
10. CI passes and uploads an artifact tied to the exact final feature-branch commit.
11. No excluded feature, dependency, architecture, safety, identity, merge, or release change is introduced.

## Required completion report

Return:
1. Verdict, exact branch/commit, parent commit, and clean-tree confirmation.
2. Draft-loss root cause and why the correction addresses it.
3. Changed files and purpose.
4. State-restoration behavior and its exact durability boundary.
5. Regression tests added; identify which exercise production behavior and which are helper-only.
6. Exact test, lint, and build commands/results.
7. CI run URL and fresh APK artifact URL/ID/size, with exact commit SHA.
8. Manual owner-device checklist and any remaining limitations.
9. Explicit confirmation that exclusions and safety boundaries were respected.

**Owner authority:** This assignment authorizes only the bounded P1-IMPL-08 work above on the existing feature branch. It does not authorize dependency/toolchain changes, consequential architecture/security changes, merging, or release. Ask before any such change.
