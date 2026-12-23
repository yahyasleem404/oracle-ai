# ORACLE — Active Agent Handoff

## Current assignment

**Assignment ID:** ORACLE-P1-IMPL-04  
**Milestone:** Phase 1 — navigation shell  
**Coordinator:** ChatGPT  
**Primary agent:** OpenCode  
**Status:** IN PROGRESS  
**Branch:** `feature/oracle-phase-1-foundation`  
**Base:** Continue from the latest commit on this existing feature branch. Preserve all P1-IMPL-02 and P1-IMPL-03 work.  
**Approved identity:** `com.yahyasleem.oracle` / display name `ORACLE`.

## Objective

Implement the four-destination navigation shell for Home, Core, Terminal, and Systems, using one Navigation Compose host and the already accepted ORACLE design system. This task establishes navigation behavior and destination placeholders only; full screen content belongs to P1-IMPL-05.

## Read first

1. `AGENTS.md`
2. `PROJECT_STATUS.md`
3. `DECISIONS.md` — D-012 adaptive navigation and D-016 green-on-black progressive disclosure
4. `TASKS.md`
5. `docs/phase-1-technical-blueprint.md`
6. `README.md`

## Product and UX context

ORACLE is a portable personal-computing companion and coding agent, not a generic chatbot. The accepted visual foundation is deep black/near-black with restrained phosphor-green accents, minimal persistent chrome, selective monospace, and progressive disclosure. Natural-language interaction remains first-class.

## Allowed scope

- Inspect the latest branch HEAD, working tree, current theme, dependencies, and app entry point before editing.
- Implement exactly four top-level destinations: Home, Core, Terminal, Systems.
- Use a single Navigation Compose host and a single source of truth for selected destination.
- Use adaptive labelled bottom navigation on compact phone layouts and a navigation rail on wider layouts, following D-012 and available window-size APIs already in the project.
- Preserve each destination's expected state/back-stack behavior using supported Navigation Compose save/restore patterns; do not build a competing custom navigation stack.
- Ensure repeated selection of the current top-level destination does not grow duplicate back stacks.
- Provide minimal, truthful placeholder content for each destination, clearly identifying its name without implementing the full screen designs or implying unavailable functionality.
- Apply the accepted ORACLE theme and reusable components. Navigation controls must be legible, accessible, and visually consistent.
- Preserve the existing launch identity and design foundation.
- Add focused navigation/UI tests for reachability, selected state, back behavior, repeated selection, and state restoration where practical.
- Keep all work on the existing feature branch and preserve CI.

## Explicit exclusions

- Do not implement the full Home/Core/Terminal/Systems screen layouts or functionality; that is P1-IMPL-05.
- Do not implement terminal parsing/commands; that is P1-IMPL-06.
- Do not add AI/provider connectivity, chat persistence, memory, skills, Obsidian, integrations, background workers, voice, web search, or homelab connectivity.
- Do not add dependencies unless a concrete need is demonstrated; report and ask before introducing one.
- Do not introduce custom navigation infrastructure when Navigation Compose already supports the required behavior.
- Do not change application ID, namespace, display name, SDK/toolchain, or the accepted design direction without approval.
- Do not merge, release, or push to `main`.

## Branch and change control

- Inspect current HEAD and working tree first. Continue from the existing `feature/oracle-phase-1-foundation` branch.
- Do not reset, overwrite, or discard existing work.
- Keep the diff limited to navigation setup, destination placeholders, adaptive navigation UI, and relevant tests.
- If a required API/dependency is missing or a blueprint conflict appears, report it before making a consequential change.

## Acceptance criteria

1. Exactly four top-level destinations exist: Home, Core, Terminal, Systems.
2. All four destinations are reachable from the primary navigation.
3. Compact phone layout uses a labelled bottom navigation bar.
4. Wider layout uses a navigation rail at an appropriate window size.
5. One Navigation Compose host and one selected-destination source of truth are used.
6. Selected destination is visually and semantically exposed.
7. Repeated selection does not create duplicate destination stacks.
8. Back behavior is predictable and follows the documented navigation design.
9. Destination state/navigation restoration works through supported Navigation Compose mechanisms; limitations are documented accurately.
10. Placeholders are truthful and do not imply future capabilities are already active.
11. Accepted D-016 design system is consistently applied; accessibility and font scaling are preserved.
12. Tests and debug APK build pass; CI uploads a new artifact.
13. No later-phase features or unapproved dependencies are introduced.

## Required report

Return:
1. Completion verdict.
2. Branch and exact commit.
3. Changed files and purpose.
4. Navigation architecture and adaptive breakpoint/API rationale.
5. Back-stack and state-restoration behavior, including limitations.
6. Tests/build commands and actual results.
7. CI run and APK artifact link.
8. Screenshots/device verification if available.
9. Deviations, risks, and unresolved issues.
10. Explicit confirmation no out-of-scope capabilities, secrets, or production signing material were added.

Do not merge. Stop after the report and wait for review and the next assignment.
