# ORACLE — Active Agent Handoff

## Current assignment

**Assignment ID:** ORACLE-P1-IMPL-07  
**Milestone:** Phase 1 — lifecycle, keyboard, responsive layout, and accessibility polish  
**Coordinator:** ChatGPT  
**Primary agent:** OpenCode  
**Status:** QUEUED — assignment prepared; implementation not yet started  
**Branch:** `feature/oracle-phase-1-foundation`  
**Required starting HEAD:** `c5ff984b50a93eda4111c4e7bc40fad23d3d27e5`  
**Previous milestone:** P1-IMPL-06 accepted by the owner on 2026-12-24 after independent source review, successful CI, and physical-device testing. CI run [#51557970867](https://github.com/yahyasleem404/oracle-ai/actions/runs/51557970867) succeeded; artifact [#17755837706](https://github.com/yahyasleem404/oracle-ai/actions/runs/51557970867/artifacts/17755837706) is available.  
**Approved identity:** `com.yahyasleem.oracle` / display name `ORACLE`.

## Read first

1. `AGENTS.md`
2. `PROJECT_STATUS.md`
3. `DECISIONS.md` — especially D-012, D-016, and D-017
4. `TASKS.md`
5. `docs/phase-1-technical-blueprint.md`, especially sections 3.3, 3.4, 4, 5, 6, 8, and 9
6. `README.md`

## Context

P1-IMPL-02 through P1-IMPL-06 are complete on the existing feature branch. The owner has accepted the four-screen skeletons and local terminal engine on a physical device. P1-IMPL-06's final implementation commit is `c5ff984b50a93eda4111c4e7bc40fad23d3d27e5`.

A known testing gap remains from P1-IMPL-05: several JVM guardrail tests exercise helper/policy objects rather than production Compose UI or Navigation Compose behavior. Address the gap where practical within this task without adding a fragile test stack or broad testing infrastructure. The previous attempt to use Robolectric/navigation-testing failed due to runtime dependency download constraints; do not reintroduce those dependencies without a concrete, verified need and prior approval.

The feature branch is intentionally unmerged. Do not merge or release.

## Objective

Harden the existing four-screen experience for ordinary Android lifecycle changes, keyboard/IME use, adaptive window sizes, font scaling, and accessibility. This is a focused polish and verification task, not a redesign or feature expansion.

## Allowed scope

1. Inspect the current implementation and identify actual lifecycle, keyboard, layout, and accessibility risks before editing.
2. Verify and improve ordinary activity recreation behavior for:
   - selected top-level destination and Navigation Compose state;
   - Core composer draft;
   - Terminal input and bounded transcript (using the existing bounded saved-state codec);
   - relevant transient screen state where already intended to be saveable.
3. Verify keyboard/IME behavior in Core and Terminal:
   - composer/input remains visible and usable when the keyboard opens;
   - submit/Done behavior is predictable;
   - scrolling and insets do not obscure the active field or latest output;
   - multiline Core draft remains usable.
4. Verify compact and wider window layouts:
   - compact phone uses the approved bottom navigation;
   - wider layouts use the approved navigation rail;
   - content does not overflow or become cramped at supported widths;
   - navigation remains a single host/source of truth.
5. Audit accessibility:
   - meaningful semantics/content descriptions for interactive controls;
   - selected/disabled states exposed correctly;
   - adequate touch targets;
   - readable contrast and no color-only status encoding;
   - font scaling does not clip essential content or controls;
   - focus order and screen-reader behavior are coherent.
6. Fix only concrete issues found in these areas. Preserve D-016 green-on-black identity and progressive disclosure.
7. Improve tests where feasible. Prefer existing JUnit/pure-JVM policy tests for deterministic logic; if Compose UI/instrumentation tests can be run with the already-configured toolchain, add focused tests for real production behavior. Do not claim helper-only tests prove actual Compose/NavController behavior.
8. Keep a concise manual test checklist in the completion report, identifying anything that still requires owner device verification.

## Explicit exclusions and safety boundaries

- No new product features, visual redesign, theme selector, light theme, or broad design-system rewrite.
- No AI/provider connectivity, conversation persistence, memory, skills, integrations, Obsidian, voice, web search, or background jobs.
- No shell/process execution, arbitrary file access, model-generated command execution, or unrestricted Android system mutation.
- No new dependency or test framework without a demonstrated need and prior rationale; no reintroduction of Robolectric/navigation-testing solely to chase coverage.
- Do not change application ID, namespace, display name, SDK/toolchain, navigation architecture, command grammar, terminal safety model, or project license.
- Do not weaken the terminal saved-state limits or bypass `TerminalSavedStateCodec`.
- Do not alter unrelated command-engine behavior or refactor unrelated features.
- Do not merge, release, or push to `main`.

## Implementation and branch discipline

1. Verify current branch is `feature/oracle-phase-1-foundation`, HEAD is exactly the required starting commit or a direct descendant, and working tree is clean. If not, stop and report.
2. Inspect current production code and tests before editing; report any discrepancy from this assignment.
3. Make only focused changes justified by concrete findings.
4. Run:
   ```bash
   ./gradlew --no-daemon testDebugUnitTest assembleDebug
   ```
   Also run any additional configured lint or UI/instrumentation checks that are practical and do not require introducing unapproved dependencies.
5. Commit and push only to the feature branch.
6. Verify the CI run and fresh debug APK artifact for the exact commit.
7. Do not begin P1-IMPL-08; return the completion report for independent review first.

## Acceptance criteria

1. Navigation destination and supported saveable state survive ordinary activity recreation without crashes or unexpected resets.
2. Core draft and Terminal input/transcript restoration remain bounded and behave consistently with the existing save-state design.
3. Core and Terminal remain usable with the software keyboard open; focused input and relevant content are not obscured.
4. Compact and wider navigation layouts remain correct and content remains usable without horizontal/vertical clipping caused by layout constraints.
5. Primary interactive controls have meaningful semantics, selected/disabled state, and usable touch targets.
6. Font scaling does not clip essential controls or make primary workflows unusable.
7. Any added tests exercise production behavior where the available test stack permits; test limitations are explicitly documented.
8. Existing unit tests pass and debug APK assembles.
9. CI succeeds and uploads a fresh artifact associated with the exact feature-branch commit.
10. No excluded feature, dependency, architecture, safety, or identity change is introduced.

## Required completion report

Return:
1. Verdict and exact branch/commit; confirm clean working tree.
2. Findings discovered before editing and the concrete fixes made.
3. Changed files and purpose.
4. Lifecycle/state-restoration behavior verified and remaining caveats.
5. Keyboard/IME behavior and responsive-layout changes.
6. Accessibility audit findings and fixes (semantics, touch targets, contrast, font scaling, focus).
7. Tests and exact commands/results; distinguish production UI tests from helper-only tests.
8. CI run URL and fresh APK artifact URL/ID/size.
9. Manual owner-device checklist and known risks.
10. Explicit confirmation that all exclusions and safety boundaries were respected.

**Owner authority:** This assignment authorizes only P1-IMPL-07 within the scope above. It does not authorize merging, release, dependency/toolchain changes, or consequential architecture/security changes.
