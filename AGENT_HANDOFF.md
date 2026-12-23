# ORACLE — Active Agent Handoff

## Current assignment

**Assignment ID:** ORACLE-P1-IMPL-05  
**Milestone:** Phase 1 — screen skeletons  
**Coordinator:** ChatGPT  
**Primary agent:** OpenCode  
**Status:** IN REVIEW — implementation report received; awaiting owner/device acceptance  
**Branch:** `feature/oracle-phase-1-foundation`  
**Implementation HEAD:** `e5d3e0dcdec0938ebc678346ad25bbbc46d7dcab` (implementation commit `16b520a9cac1230f6f8dc8fa53999bb495154e96`, followed by CI test-harness correction). CI run [#51430508621](https://github.com/yahyasleem404/oracle-ai/actions/runs/51430508621) succeeded; artifact [#17705140474](https://github.com/yahyasleem404/oracle-ai/actions/runs/51430508621/artifacts/17705140474). Do not add more implementation commits unless the coordinator assigns a specific review correction.  
**Approved identity:** `com.yahyasleem.oracle` / display name `ORACLE`.

## Read first

1. `AGENTS.md`
2. `PROJECT_STATUS.md`
3. `DECISIONS.md` — especially D-012, D-016, and D-017
4. `TASKS.md`
5. `docs/phase-1-technical-blueprint.md`, especially sections 3–5 and the Phase 1 acceptance criteria
6. `README.md`

## Context and completed work

- P1-IMPL-02: Android/Gradle foundation complete and physically installed/launched by owner.
- P1-IMPL-03: green-on-black design foundation complete and visually accepted by owner.
- P1-IMPL-04: four-destination adaptive navigation complete and owner-accepted. Commit: `b8e28f5db1c1ec7c8772f40180730e05930c5701`. CI run: [#51417896447](https://github.com/yahyasleem404/oracle-ai/actions/runs/51417896447).
- The feature branch is intentionally unmerged. Do not merge or release.

ORACLE is a portable, local-first personal-computing companion and coding agent, not a generic chatbot. Its accepted interface is deep black/near-black with restrained phosphor-green accents, minimal persistent chrome, selective monospace, and progressive disclosure. Natural-language interaction remains first-class.

The owner has also established the intended distribution direction: open-source Android application for the official F-Droid repository (D-017). The exact license is not yet decided. Prefer FOSS-compatible dependencies; do not introduce proprietary tracking or analytics.

## Review status and outstanding owner checks

OpenCode's completion report was received and the pushed branch, changed files, final commit, and successful CI job were independently verified. Code review found that `OracleScreenSkeletonTest` and the revised `OracleNavigationTest` primarily exercise standalone policy/helper objects, not the production Compose UI or real NavController behavior. This limitation is disclosed in the report and must not be represented as direct UI/restoration coverage. Owner should install the APK and verify the four screens, Home shortcuts, Core draft retention across ordinary activity recreation, disabled send behavior/semantics, Terminal unavailable state, Systems device facts, font scaling, keyboard/insets, and compact/wide layouts. The task remains IN REVIEW until owner acceptance or a scoped correction.

## Objective

Implement the first useful, truthful screen layouts for all four existing destinations—Home, Core, Terminal, and Systems—according to sections 4 and 5 of the Phase 1 technical blueprint.

This task builds screen presentation and the minimal UI state required by those layouts. It does not implement the terminal command engine or connect ORACLE to an AI provider.

## Allowed scope

### Home
- Present ORACLE identity and a concise, non-personalized greeting/status line.
- Show a readiness state derived only from facts actually available in the app; do not invent an overall health score.
- Provide working navigation shortcuts to Core, Terminal, and Systems, using the existing navigation source of truth.
- Include a compact local-capabilities/available-now section describing only what is genuinely implemented at this point.
- Keep the page calm, sparse, and useful offline.

### Core
- Build the initial conversation workspace and intentional empty state.
- Provide a multiline composer that accepts and retains draft text.
- Show a clear, persistent “AI not connected” state and explain that provider connectivity belongs to a later phase.
- Keep the send/submit action disabled and semantically disabled. Do not discard drafts, fabricate assistant responses, or imply a message was sent.
- Preserve the draft through ordinary activity recreation using an appropriate saveable mechanism; do not add durable chat persistence.

### Terminal
- Build the visual terminal screen skeleton and a truthful initial/empty state.
- Clearly identify that the local command interface is not implemented yet, if that remains true.
- Do not present a working-looking command submission control that has no behavior. If an input affordance is included, it must be explicitly and accessibly disabled with an explanation.
- Do not implement command parsing, dispatch, handlers, or execution; those belong to P1-IMPL-06.

### Systems
- Build a compact subsystem register covering:
  - Device: only app/build/device information genuinely available.
  - Intelligence: provider/model access, memory, and skills accurately labelled unavailable or not configured.
  - Integrations: Obsidian and other integrations labelled planned/not available in this phase.
  - Appearance: display the current accepted appearance; no theme selector.
  - About: app identity, version, and concise project information.
- Only genuinely functional controls may appear interactive. Do not add fake connection buttons, inert toggles, API-key fields, or pretend settings.

### Shared implementation
- Apply the existing D-016 design tokens and reusable components; do not redesign the theme or navigation.
- Use the existing four-destination Navigation Compose shell. Do not create a second navigation system.
- Keep Composables declarative; use immutable UI state and ViewModels where the current architecture warrants them. Avoid unnecessary abstraction or empty framework layers.
- Support font scaling, screen-reader semantics, focus/disabled states, comfortable touch targets, edge-to-edge/system insets, and sensible scrolling on compact devices.
- Add focused tests for screen rendering, truthful disconnected/unavailable states, disabled Core submission, draft state where practical, Home shortcuts, and Systems content.
- Keep all work on `feature/oracle-phase-1-foundation`.

## Explicit exclusions

- No OpenRouter or other AI-provider connection, model catalogue, streaming, or fabricated assistant responses.
- No persistent conversations, database, long-term memory, retrieval, or embeddings.
- No terminal parser, command registry, command handlers, shell, process execution, or arbitrary file access; P1-IMPL-06 owns the local terminal engine.
- No Obsidian, Android app integrations, share-sheet integration, skills, autonomous tool calling, background workers, voice, web search, or homelab connectivity.
- No theme selector or light theme in Phase 1.
- No API-key fields or secret storage.
- No new dependency without a concrete demonstrated need. If one is needed, stop and report the reason and F-Droid/FOSS implications before adding it.
- Do not change application ID, namespace, display name, SDK/toolchain, existing navigation architecture, or accepted D-016 visual direction without approval.
- Do not change the F-Droid distribution decision or choose a project license; the license remains an owner decision.
- Do not merge, release, or push to `main`.

## Branch and change control

- Inspect current branch, HEAD, working tree, current screen placeholders, navigation shell, and design-system APIs before editing.
- Continue from the latest feature-branch commit; preserve all P1-IMPL-02, P1-IMPL-03, and P1-IMPL-04 work.
- Keep the diff limited to the four screen layouts, their minimal state/view-model support, resources, and focused tests.
- Do not opportunistically refactor navigation or the design system.
- If the blueprint conflicts with the implementation or a consequential architecture/security choice is required, report it before proceeding.

## Acceptance criteria

1. Home, Core, Terminal, and Systems each have a deliberate, useful Phase 1 layout—not merely a route title and placeholder sentence.
2. Home shows only truthful app state and working shortcuts to the other destinations.
3. Core has an intentional empty conversation state, editable multiline draft composer, visible “AI not connected” status, and disabled submission; no response is fabricated.
4. Core draft survives ordinary activity recreation where supported; no durable conversation persistence is introduced.
5. Terminal has a clear terminal-inspired visual skeleton and honest not-yet-implemented state; no command execution or inert fake controls.
6. Systems accurately presents Device, Intelligence, Integrations, Appearance, and About information; no fake functional controls.
7. Existing adaptive navigation and D-016 design system remain intact.
8. Layouts scroll/resize appropriately and remain usable with font scaling, accessibility services, keyboard, and system insets.
9. Focused tests pass; existing tests remain green; debug APK builds.
10. No unapproved dependencies or out-of-scope capabilities are introduced.
11. CI succeeds and uploads a fresh debug APK artifact.
12. Report includes exact branch/commit, changed files, tests/build/CI evidence, device-verification status, deviations, and explicit scope/security confirmation.

## Required report

Return:
1. Completion verdict.
2. Branch and exact commit.
3. Changed files and purpose.
4. Screen-by-screen implementation summary.
5. State handling and restoration behavior, including limitations.
6. Accessibility, font scaling, keyboard, and responsive-layout considerations.
7. Tests/build commands and actual results.
8. CI run and APK artifact link.
9. Screenshots/device verification if available.
10. Deviations, risks, and unresolved issues.
11. Explicit confirmation that no AI connectivity, terminal execution, persistence, integrations, secrets, production signing material, or other excluded capabilities were added.

Stop after the report and wait for review. Do not merge.
