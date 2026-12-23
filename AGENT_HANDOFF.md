# ORACLE — Active Agent Handoff

## Current assignment

**Assignment ID:** ORACLE-P1-IMPL-03  
**Milestone:** Phase 1 — design foundation  
**Coordinator:** ChatGPT  
**Primary agent:** OpenCode  
**Status:** IN PROGRESS  
**Branch:** `feature/oracle-phase-1-foundation`  
**Base:** Existing P1-IMPL-02 foundation on this branch; preserve all existing work.  
**Approved identity:** `com.yahyasleem.oracle` / display name `ORACLE`.

### Objective

Implement ORACLE's reusable visual foundation and apply it to the existing launch screen. Establish the green-on-black, terminal-inspired, minimal interface direction with progressive disclosure. This task is design-system groundwork only, not the four-screen app shell.

### Read first

1. `AGENTS.md`
2. `PROJECT_STATUS.md`
3. `DECISIONS.md` — especially D-016 (which supersedes D-010)
4. `TASKS.md`
5. `docs/phase-1-technical-blueprint.md`
6. `README.md`

### Product and visual direction

- ORACLE is a portable personal-computing companion and coding agent, not a generic chatbot.
- Deep black / near-black surfaces with restrained phosphor-green as the primary accent.
- Minimal, polished terminal-inspired interface; readable modern typography, with monospaced type used selectively for terminal-like data.
- Progressive disclosure: keep secondary actions, settings, and advanced options hidden until relevant.
- Natural-language interaction remains first-class; terminal styling must not make the whole app feel like a shell.
- Avoid decorative hacker clichés: no scanlines behind text, fake telemetry, simulated boot sequences, glowing orbs, or gratuitous animations.
- Preserve strong contrast, font scaling, semantic accessibility, visible focus/selected/disabled states, and comfortable touch targets.
- Do not add a light theme or theme selector in this task.

### Allowed scope

- Inspect the existing app structure and current theme implementation before editing.
- Create a small, coherent set of design tokens for colors, typography, spacing, shapes, and relevant component states.
- Implement reusable Compose theme and primitives only where they have immediate use.
- Apply the new design foundation to the existing launch/foundation screen so the result is visible and testable.
- Keep the implementation compatible with the existing Kotlin, Compose, Material 3, Gradle, and SDK versions unless a necessary change is reported and approved first.
- Add/update focused unit or Compose UI tests for theme/token invariants and visible launch-screen semantics where practical.
- Update previews if useful.
- Keep all changes on the existing feature branch.

### Explicit exclusions

- Do not implement Home/Core/Terminal/Systems screens or navigation; those are later assignments.
- Do not implement AI/provider connectivity, memory, chat persistence, skills, Obsidian, integrations, background workers, voice, web search, or homelab connectivity.
- Do not add dependencies unless essential; ask before adding one.
- Do not add decorative animations, fake data, fake controls, or speculative design-system abstractions.
- Do not change application ID, namespace, display name, min/target/compile SDK, or toolchain without approval.
- Do not merge, release, or push to `main`.

### Branch and change control

- Continue from the current `feature/oracle-phase-1-foundation` branch and inspect its HEAD and working tree first.
- Preserve the existing P1-IMPL-02 implementation and CI workflow.
- Keep the diff focused on design tokens, theme, reusable primitives, launch-screen application, and relevant tests.
- If the current code conflicts with D-016 or the blueprint, report the exact conflict before making consequential changes.

### Acceptance criteria

1. A coherent green-on-black design foundation exists as reusable Compose theme/tokens.
2. The existing launch screen visibly uses the new design direction.
3. The result is minimal and polished, with no generic Material default appearance left unintentionally.
4. Typography remains readable; monospaced type is used selectively rather than everywhere.
5. Accessibility is preserved: contrast, font scaling, semantics, focus/disabled states, and touch targets.
6. No fake telemetry, fake functionality, scanlines behind text, or gratuitous animation.
7. No later-phase feature or dependency is introduced.
8. Existing application identity and build configuration remain unchanged.
9. Unit tests and debug APK assembly pass locally/CI; workflow continues to upload the artifact.
10. Report exact branch/commit, changed files, design tokens and rationale, tests/build commands and results, screenshots if available, and known limitations.

### Required report

Return:
1. Completion verdict.
2. Branch and exact commit.
3. Changed files and purpose.
4. Design token values and typography choices.
5. Tests/build commands and actual outcomes.
6. CI run and APK artifact link.
7. Screenshot or concise device/emulator visual verification, if available.
8. Deviations, risks, and unresolved issues.
9. Explicit confirmation that no out-of-scope capabilities, secrets, or production signing material were added.

Do not merge. Stop after the report and wait for review and the next assignment.
