# ORACLE — Active Agent Handoff

## Current assignment

**Assignment ID:** ORACLE-P1-IMPL-06  
**Milestone:** Phase 1 — local terminal engine  
**Coordinator:** ChatGPT  
**Primary agent:** OpenCode  
**Status:** IN REVIEW — implementation submitted; independent review has open findings  
**Branch:** `feature/oracle-phase-1-foundation`  
**Starting branch HEAD:** `e5d3e0dcdec0938ebc678346ad25bbbc46d7dcab`  
**Previous milestone:** P1-IMPL-05 accepted by the owner; CI run [#51430508621](https://github.com/yahyasleem404/oracle-ai/actions/runs/51430508621) succeeded and artifact [#17705140474](https://github.com/yahyasleem404/oracle-ai/actions/runs/51430508621/artifacts/17705140474) is available.  
**Approved identity:** `com.yahyasleem.oracle` / display name `ORACLE`.

## Read first

1. `AGENTS.md`
2. `PROJECT_STATUS.md`
3. `DECISIONS.md` — especially D-012, D-016, and D-017
4. `TASKS.md`
5. `docs/phase-1-technical-blueprint.md`, especially sections 3, 4.3, 6, 8, and 9
6. `README.md`

## Context

P1-IMPL-02 through P1-IMPL-05 are complete on the existing feature branch. The owner accepted P1-IMPL-05 after device review. The disclosed limitation that some P1-IMPL-05 JVM tests exercise standalone helpers rather than production Compose/NavController behavior is accepted for that milestone, but remains a verification gap to address in the later lifecycle/testing tasks.

The feature branch is intentionally unmerged. Do not merge or release.

ORACLE is a portable, local-first personal-computing companion and coding agent, not a generic chatbot. Its accepted interface is deep black/near-black with restrained phosphor-green accents, minimal persistent chrome, selective monospace, and progressive disclosure. Natural-language interaction remains first-class.

## Objective

Implement the first genuinely functional local terminal command engine. This is an application-level command interpreter for a fixed set of safe ORACLE commands, **not** a Linux/Android shell.

Supported commands:
- `help`: list supported commands and concise descriptions.
- `status`: report actual app readiness and currently available local capabilities.
- `about`: report app identity and build/version information available at runtime.
- `clear`: clear the visible terminal transcript only.

## Allowed scope

- Inspect the current terminal screen skeleton, package structure, design-system APIs, navigation shell, and existing test setup before editing.
- Introduce a small command model, explicit fixed registry, parser, typed command result, and handlers appropriate to the current architecture.
- Keep parsing/dispatch platform-independent where practical; inject runtime app/build information into handlers rather than hardcoding mutable facts.
- One command per submitted line. Trim surrounding whitespace; normalize command names case-insensitively using locale-independent rules.
- Commands accept no arguments. Extra tokens produce a concise usage error.
- Empty/whitespace-only input does not execute and does not create a fake result.
- Unknown commands return a stable, useful error with a `help` hint.
- Keep transcript and input bounded. Use documented constants; suggested initial limits are 200 transcript entries, 4,000 characters per entry, and 256 characters per command input.
- `clear` removes visible transcript entries and leaves input behavior predictable.
- Add a functional terminal input/submit interaction and render input/output distinctly and accessibly.
- Use immutable UI state and ViewModel/state-flow patterns consistent with the existing app; composables must not own command execution logic.
- Convert handler exceptions into bounded, user-safe error output. Do not expose stack traces or secrets.
- Add focused unit tests for parsing, registry, handlers, unknown/empty/extra-argument behavior, transcript bounds, and clear behavior.
- Preserve D-016 visual direction and existing adaptive navigation. No broad redesign.

## Explicit exclusions and safety boundaries

- No `Runtime.exec`, `ProcessBuilder`, shell, subprocess, terminal emulator, or arbitrary command execution.
- No reflection, dynamic class loading, name-to-method dispatch, pipelines, chaining, redirection, quoting/escaping language, variables, flags, or argument syntax.
- No arbitrary filesystem access, unrestricted activity launching, or Android system mutation.
- Never interpret AI/model-generated text as a terminal command.
- No AI provider connectivity, conversation persistence, memory, integrations, skills, background workers, or voice.
- No speculative plugin/tool framework; keep the registry small and explicit.
- Do not change application ID, namespace, display name, SDK/toolchain, navigation architecture, design tokens, F-Droid direction, or project license.
- No new dependency without a demonstrated need and prior report of its rationale and F-Droid/FOSS implications.
- Do not modify unrelated screens or opportunistically refactor the app.
- Do not merge, release, or push to `main`.

## Implementation and branch discipline

1. Verify current branch is `feature/oracle-phase-1-foundation`, current HEAD matches or descends from the starting HEAD above, and working tree is clean. If not, stop and report.
2. Inspect existing code and tests; adapt to actual repository conventions rather than creating duplicate abstractions.
3. Implement only the objective and allowed scope.
4. Run the full available unit-test suite and debug APK build.
5. Commit and push only to the feature branch.
6. Do not begin P1-IMPL-07; return the report for review first.

## Acceptance criteria

1. Only the four approved commands are registered and discoverable through `help`.
2. Parser trims whitespace and normalizes command names case-insensitively using locale-independent rules.
3. Empty input is a no-op; unknown commands return a stable error and `help` hint.
4. All commands reject extra arguments with concise usage errors.
5. `status` and `about` report truthful injected/runtime values, not fabricated state.
6. `clear` clears the visible transcript without unrelated side effects.
7. Input length, transcript entry count, and per-entry output length are bounded.
8. Handler failures produce bounded safe errors without stack traces/secrets.
9. UI supports command entry/submission; input and output are distinguishable and accessible; clear behavior is understandable.
10. Command logic is testable independently of Compose; focused tests cover parser, handlers, registry, errors, and bounds.
11. No shell/process execution, arbitrary file access, model-generated execution, or excluded later-phase feature is introduced.
12. Existing tests pass; debug APK assembles; CI runs and uploads a fresh artifact.

## Required completion report

Return:
1. Verdict and exact branch/commit.
2. Changed files and purpose.
3. Command grammar and registry behavior.
4. Handler behavior and source of runtime values.
5. Transcript/input bounds and error handling.
6. Terminal UI/ViewModel state flow and accessibility considerations.
7. Tests/build commands and exact results.
8. CI run and APK artifact URL.
9. Explicit confirmation of all safety boundaries and exclusions.
10. Deviations, risks, and remaining manual device checks.

**Owner authority:** This assignment authorizes only P1-IMPL-06 within the scope above. It does not authorize merging, release, dependency/toolchain changes, or consequential architecture/security changes.


## Implementation submission — review pending

- Submitted commit: `82f1009d6d87db89027833b9692322c1bec35f80` (`terminal: add safe local command engine and UI`).
- Branch comparison confirms exactly one commit beyond starting HEAD `e5d3e0dcdec0938ebc678346ad25bbbc46d7dcab`, with five changed files matching the report.
- CI run [#51439498829](https://github.com/yahyasleem404/oracle-ai/actions/runs/51439498829) succeeded; debug APK artifact [#17708275702](https://github.com/yahyasleem404/oracle-ai/actions/runs/51439498829/artifacts/17708275702) is available.
- Independent review findings to resolve: replace misleading “local shell” status wording with “local terminal”/“application command interpreter”; correct the transcript-bound test so it drives `TerminalEngine` through enough submissions to prove tail-bounding and per-entry bounds; catch ordinary `Exception` rather than `Throwable`; constrain the serialized `rememberSaveable` transcript payload so the saved-state bundle cannot approach/exceed Android's Binder transaction budget.
- Do not start P1-IMPL-07 until these findings are resolved, the revised commit/CI are verified, and the owner completes device acceptance.
- No merge or release is authorized.
