# ORACLE Phase 1 — Technical Blueprint and Acceptance Specification

**Status:** Phase 1 scope approved by project owner — 2026-12-23  
**Phase:** 1 — Foundation and identity  
**Repository:** `yahyasleem404/oracle-ai`  
**Prepared by:** ChatGPT, technical lead  
**Implementation authorization:** Not granted by this document

## 1. Purpose and outcome

Phase 1 establishes a reliable native Android application foundation and the first recognizable ORACLE experience. It is not an AI demonstration and must not simulate capabilities that do not exist.

At completion, ORACLE should:
- Install and launch as a native Android app.
- Present a coherent Home, Core, Terminal, and Systems experience.
- Navigate reliably between those areas.
- Provide a useful, deliberately limited local command interface.
- Present a chat interface that is ready for a later provider connection but honestly reports that AI is not connected.
- Establish consistent design, state-management, testing, and build conventions.
- Build a debug APK reproducibly through the repository's CI workflow.

The application must remain useful for navigation, local interface inspection, and basic commands when offline. No homelab or remote service may be required.

## 2. Scope boundary

### In scope
- Android project and Gradle foundation.
- Kotlin and Jetpack Compose application shell.
- Material 3-based ORACLE design system.
- Four primary destinations: Home, Core, Terminal, Systems.
- Navigation and state restoration.
- Local-only terminal command parser and command registry.
- Initial screen layouts, empty states, and disconnected states.
- Basic app preferences only where needed by the shell (for example, theme selection if included in the approved UX).
- Unit/UI tests and GitHub Actions debug build.

### Explicitly out of scope
- OpenRouter API configuration or network calls.
- Model catalogue, model selection, streaming, or AI responses.
- Persistent conversation history or database-backed chat.
- Long-term memory, retrieval, embeddings, or memory editing.
- Skills, autonomous tool calling, or self-modifying behavior.
- Arbitrary shell/process execution, filesystem browsing, or command passthrough.
- Obsidian or other Android app integrations.
- Voice, web search, background AI jobs, and homelab connectivity.
- Release signing, Play Store publication, or production distribution.

A screen may communicate that a later capability is planned, but it must not imply that the capability is active.

## 3. Architectural decisions

### 3.1 Application shape

Use a **modular monolith with one Gradle application module initially**. Enforce boundaries through packages and dependency direction. Do not create multiple Gradle modules in Phase 1 unless the repository already has a justified structure or a concrete build constraint requires it.

Use:
- Kotlin.
- Jetpack Compose.
- Material 3.
- MVVM with unidirectional UI state.
- Navigation Compose.
- Manual dependency injection through a small, explicit application-level dependency container. Do not add Hilt or another DI framework in Phase 1; revisit only when concrete complexity justifies it.
- Coroutines and Flow for asynchronous/state APIs.
- DataStore only if a real Phase 1 preference needs persistence.
- JUnit and Compose UI testing (plus the existing project test stack, if present).

Do not add Room, Retrofit, an AI SDK, or WorkManager solely in anticipation of later phases. Introduce them when a scoped feature needs them.

### 3.2 Package boundaries

Recommended starting structure (adapt names to the actual repository conventions):

```text
com.yahyasleem.oracle
├── app
│   ├── OracleApplication
│   ├── MainActivity
│   └── navigation
├── core
│   ├── common
│   └── designsystem
├── domain
│   ├── model
│   └── terminal
├── feature
│   ├── home
│   ├── core
│   ├── terminal
│   └── systems
└── data
    └── preferences        # only if a real persisted preference is included
```

This is a starting boundary, not a requirement to create empty packages. Keep code close to the feature that owns it until a genuinely shared abstraction emerges.

Dependency direction:
- Composables render state and emit user actions.
- ViewModels own screen state and coordinate domain operations.
- Domain code contains platform-independent models and command behavior.
- Platform-specific implementations are injected behind interfaces where useful.
- UI code must not directly instantiate repositories, access DataStore, or perform network/file/process operations.
- Avoid global mutable state and service locators.

### 3.3 State model

Each destination should expose an immutable UI state and explicit user events. Use `StateFlow` for ViewModel state.

Use Navigation Compose's supported save/restore behavior for the top-level destination and per-destination state. Use `SavedStateHandle` or Compose saveable state for small transient values that should survive ordinary activity recreation: Core composer draft text; terminal input and visible transcript within a strict output bound; and relevant UI expansion/selection state.

This is configuration/activity recreation support, not durable storage. Do not promise recovery after process death, force-stop, or app-data loss unless the specific value is deliberately persisted. Phase 1 does not add a database for drafts or terminal history.

Navigation state must be restored through Navigation Compose mechanisms rather than a second, competing custom navigation stack. Test rotation and activity recreation; document any state that the framework cannot reliably restore.

### 3.4 Navigation

Use four top-level destinations:
- Home
- Core
- Terminal
- Systems

Use a single navigation host and a single source of truth for the selected destination. Top-level navigation should preserve each destination's expected back-stack/state behavior where supported by the chosen Navigation Compose version.

Use adaptive top-level navigation: a labelled bottom navigation bar on compact phone widths and a navigation rail on wider layouts where the available window size makes it appropriate. Use one navigation host and one selected-destination source of truth; do not implement competing navigation systems.

Requirements:
- Every destination is reachable from the primary navigation.
- Current destination is visibly indicated and accessible to assistive technology.
- Back behavior is predictable.
- Re-selecting a top-level destination does not create an unbounded stack of duplicate copies.
- Rotation/activity recreation does not unexpectedly return the user to the wrong screen.

## 4. Screen specifications

### 4.1 Home

**Purpose:** Give the operator an immediate, honest overview of ORACLE.

Minimum content:
- ORACLE identity and a concise greeting/status line.
- A system readiness indicator based only on facts the app can actually determine.
- Clear shortcuts to Core, Terminal, and Systems.
- A small "available now" or "local capabilities" section describing only Phase 1 functionality.

Do not display invented telemetry, fake model status, simulated memory usage, fabricated activity, or decorative metrics that imply a real subsystem exists.

Empty/initial state must look intentional. Home must remain useful without network access.

### 4.2 Core

**Purpose:** Establish the future conversational workspace.

Minimum content:
- Conversation surface with a clear initial/empty state.
- Message composer with multiline input and sensible keyboard behavior.
- A visible provider state such as **AI not connected**.
- A short explanation that provider connectivity arrives in a later phase.

Phase 1 must not fabricate assistant replies. Allow drafting, but keep submission visibly disabled and explain persistently that AI is not connected. Do not silently discard text or pretend that a request was processed. Preserve the draft through ordinary activity recreation where supported.

No conversation history persistence is required in this phase.

### 4.3 Terminal

**Purpose:** Provide a real local command interface for inspecting ORACLE's Phase 1 capabilities.

The terminal is an application command interpreter, **not** a Linux/Android shell.

Initial command registry:

| Command | Behavior | Side effect |
|---|---|---|
| `help` | Lists supported commands and concise descriptions | None |
| `status` | Reports app readiness and currently available local capabilities | Read-only |
| `about` | Shows app identity and build/version information available at runtime | Read-only |
| `clear` | Clears the visible terminal transcript | UI-local only |

Command grammar and dispatch:
- One command per submitted line; no pipelines, chaining, redirection, quoting/escaping language, variables, flags, or argument syntax in Phase 1.
- Trim surrounding whitespace and normalize command names case-insensitively using locale-independent rules.
- Resolve the single command token against an explicit, fixed command registry. Do not use reflection, dynamic class loading, or name-to-method dispatch.
- `help`, `status`, `about`, and `clear` take no arguments. Extra tokens produce a concise usage error.
- Empty/whitespace-only input does not execute and does not create a fake result.
- Unknown commands return a stable error and a `help` hint.
- Each handler returns a typed result; the ViewModel adds output only after the handler completes. Exceptions become bounded, user-safe error output; do not expose stack traces or secrets.

Transcript and safety limits:
- Bound transcript by both entry count and per-entry character count; document constants in code (suggested starting limits: 200 entries and 4,000 characters per entry).
- Bound accepted command input (suggested maximum: 256 characters).
- `clear` removes visible transcript entries and leaves input behavior predictable.
- Input and output are visually and accessibly distinguishable.
- No arbitrary shell execution, `Runtime.exec`, `ProcessBuilder`, reflection-based dispatch, unrestricted file access, or arbitrary activity launching.
- Never interpret model-generated text as a command.
- Do not report a command as successful until its handler returns a result.

The command registry should be extensible for later phases, but Phase 1 should not implement a speculative plugin/tool framework.

### 4.4 Systems

**Purpose:** A clear home for ORACLE configuration and subsystem status, not a gallery of inactive settings.

Organize the page into a compact subsystem register:
- **Device:** app version/build and local device/app information genuinely available.
- **Intelligence:** AI provider, model access, memory, and skills, labelled accurately as unavailable in Phase 1 or not configured.
- **Integrations:** Obsidian and other integrations, labelled planned/not available in this phase.
- **Appearance:** show the current graphite appearance; no theme selector in Phase 1.
- **About:** app identity, version, and concise project information.

Only functional controls should appear interactive. Do not include API-key fields, fake connection buttons, nonfunctional toggles, or settings that appear to change capabilities but do nothing.

## 5. Design system and interaction quality

Visual direction — **green-on-black, terminal-inspired, minimal, with progressive disclosure** (D-016 supersedes D-010):
- Use deep black / near-black surfaces and restrained phosphor green as the primary accent. The design-system implementer should choose and document exact accessible token values rather than assume a palette beyond this direction.
- Keep secondary actions, settings, and advanced options hidden until relevant; prioritize the primary task and a calm, uncluttered workspace.
- Use modern, readable typography; reserve monospaced typography for terminal-like data and selected technical details rather than rendering the entire app as a terminal.
- ORACLE should feel like a polished portable personal-computing companion and coding agent, not a generic chatbot or a decorative hacker-terminal simulation. Natural-language interaction remains first-class.
- Avoid scanlines behind text, fake telemetry, simulated boot sequences, glowing orbs, and gratuitous animations.
- Define consistent spacing, shapes, iconography, component states, and restrained motion.
- No light theme or theme selector in Phase 1.
- Preserve accessible contrast, font scaling, semantic labels, focus/selected/disabled states, comfortable touch targets, system-bar handling, edge-to-edge behavior, and keyboard insets.

Create reusable tokens/components only where there is actual reuse. Avoid building a large design-system framework before the first screens exist.

Required states:
- Default.
- Pressed/focused/selected.
- Disabled.
- Empty.
- Error where an operation can fail.
- Loading only where actual asynchronous work exists.

Motion should be restrained and should not delay navigation or make the interface feel sluggish. Respect system animation/transition preferences where practical.

Accessibility:
- Touch targets should meet Android accessibility guidance.
- Interactive elements must have meaningful labels.
- Text/background contrast must remain readable.
- Do not encode status through color alone.
- Support font scaling without clipping essential controls.
- Keyboard navigation and screen-reader semantics should be considered for primary controls.

## 6. Reliability, lifecycle, and performance

- Cold launch must not crash or block on network access.
- All four destinations must render without requiring remote services.
- Handle activity recreation without losing the current destination or unexpectedly clearing in-progress drafts where saveable state is used.
- Avoid blocking the main thread.
- Use lazy Compose containers for potentially growing lists such as terminal output.
- Keep terminal transcript memory bounded.
- Avoid unnecessary recomposition and unstable state patterns.
- No continuous animation or polling when the app is idle.
- No background service or worker is required in Phase 1.

Performance should be evaluated on a representative physical Android device, not only an emulator. Record device/OS and test conditions when reporting performance observations. Do not claim a universal frame-rate or startup-time guarantee from a single test.

## 7. Build, repository, and CI requirements

Before implementation, inspect the repository and report:
- Current default branch and working tree state.
- Existing Gradle wrapper and Android Gradle Plugin/Kotlin versions, if any.
- Current application ID, namespace, min/target SDK, and Java toolchain.
- Existing workflows and available test tasks.

Do not upgrade toolchains or SDK levels without a compatibility reason and a concise explanation. Prefer stable, mutually compatible versions confirmed at implementation time.

CI should:
- Use the repository's Gradle wrapper.
- Run the available unit tests.
- Run lint/static checks that are configured and practical.
- Assemble a debug APK.
- Upload the APK as a workflow artifact.
- Fail visibly if any required step fails.

Never place API keys, signing credentials, or local machine configuration in the repository or workflow logs. Phase 1 requires only a debug build; do not create production signing secrets.

## 8. Test strategy

### Unit tests
- Terminal parser handles supported commands, whitespace, case normalization, and empty input.
- Command registry returns help output for all registered commands.
- Status/about handlers report truthful values from injected app/build state.
- Unknown command returns a stable, useful error.
- Clear behavior removes the displayed transcript without affecting unrelated state.
- ViewModel state transitions are deterministic and do not fabricate successful AI responses.

### UI/instrumentation tests
- App launches into Home.
- Each top-level destination can be opened.
- Selected navigation state is correct.
- Core displays disconnected status and preserves a typed draft through ordinary recreation where supported.
- Terminal accepts a command and renders its result.
- Unknown terminal command renders an error.
- Systems displays actual settings/status without fake active controls.
- Primary controls expose accessible labels/semantics.

### Manual device checks
- Install and cold-launch the debug APK on a physical device.
- Navigate repeatedly among all four destinations.
- Rotate/recreate activity and verify expected state restoration.
- Open the keyboard in Core and Terminal; verify no obscured composer/input or unusable layout.
- Test long terminal output and clear behavior.
- Test with network disabled.
- Verify graphite palette contrast, font scaling, focus/selected/disabled states, and system-bar/keyboard inset behavior.
- Inspect visual consistency, touch targets, text scaling, and scrolling.

## 9. Acceptance criteria — release gate for Phase 1

Phase 1 is complete only when all mandatory criteria below pass.

| ID | Acceptance criterion | Verification |
|---|---|---|
| P1-01 | Debug APK installs and cold-launches without crashing. | Physical-device install and launch |
| P1-02 | Home is the initial destination and shows only truthful system information. | Manual UI inspection |
| P1-03 | Home, Core, Terminal, and Systems are all reachable through primary navigation. | UI test + manual navigation |
| P1-04 | Navigation selection and back behavior are predictable; no duplicate-stack growth on repeated tab selection. | UI/navigation tests |
| P1-05 | Core provides a usable composer and clearly states that no AI provider is connected. | UI test + manual check |
| P1-06 | Core never fabricates assistant responses or reports a message as sent to an AI service. | ViewModel/unit test |
| P1-07 | Terminal supports `help`, `status`, `about`, and `clear` as specified. | Unit tests + UI test |
| P1-08 | Unknown and empty terminal commands are handled safely and clearly. | Unit tests |
| P1-09 | Terminal cannot execute arbitrary shell commands or launch arbitrary processes. | Code review/search + tests |
| P1-10 | Systems accurately labels unavailable/unconfigured subsystems and contains no fake functional controls. | Manual review |
| P1-11 | App remains navigable and all Phase 1 local functions work with network disabled. | Airplane-mode test |
| P1-12 | Ordinary activity recreation does not crash or unexpectedly reset navigation and saveable drafts. | Instrumentation/manual test |
| P1-13 | Primary UI is readable, responsive to font scaling, and has accessible labels and adequate touch targets. | Accessibility review |
| P1-14 | No blocking disk/network work or unbounded terminal transcript exists on the main thread. | Code review + stress check |
| P1-15 | CI runs tests and successfully assembles a debug APK artifact. | Successful GitHub Actions run |
| P1-16 | Implementation report lists branch, commit, changed files, exact checks, results, and known limitations. | Owner review |

### Definition of done

- All mandatory acceptance criteria pass.
- No known crash or data-loss defect remains in Phase 1 scope.
- Build and test evidence is available.
- Claude and Hermes have reviewed the implementation or explicitly reported that they could not.
- OpenCode has addressed or documented review findings.
- The project owner has manually tested the APK and explicitly approved the merge.

A successful build alone does not constitute completion.

## 10. Implementation task breakdown

Recommended order for the primary implementer:

1. **Repository reconnaissance:** inspect existing code, branch, Gradle, SDK, and CI. Report before changing architecture.
2. **Project foundation:** establish or repair the application entry point, dependencies, package structure, and build configuration.
3. **Design foundation:** implement theme, color/type/spacing tokens, and reusable primitives actually needed by the screens.
4. **Navigation shell:** implement four destinations, selected state, back behavior, and restoration.
5. **Screen skeletons:** build Home, Core, Terminal, and Systems with honest states and accessible semantics.
6. **Terminal engine:** implement command model, registry, parser, handlers, bounded transcript, and tests.
7. **Lifecycle and polish:** keyboard behavior, state restoration, responsive layouts, scrolling, and accessibility fixes.
8. **Verification:** unit/UI tests, lint, physical-device checks, offline test, and CI APK artifact.
9. **Review and handoff:** request independent review, resolve findings, and provide the completion report.

Keep each task in focused commits on a dedicated Phase 1 feature branch. Do not merge to `main` without explicit project-owner approval.

## 11. Reconciled review outcomes and remaining owner checks

### Decisions resolved from review

- **Navigation:** adaptive labelled bottom navigation on compact phone widths and a navigation rail on wider layouts; one Navigation Compose host.
- **Theme:** green-on-black, terminal-inspired, minimal, with progressive disclosure (D-016); no light theme or selector in Phase 1.
- **Dependency injection:** manual dependency injection; defer Hilt.
- **State restoration:** preserve small transient UI state through ordinary activity recreation where supported; do not promise process-death durability without persistence.
- **Terminal:** fixed command registry and deliberately narrow single-command grammar; no shell, process execution, arbitrary dispatch, or speculative plugin framework.
- **UX:** Home stays sparse and factual; Core supports drafting but not sending; Systems is a truthful subsystem register; no fake telemetry or inert controls.

### Remaining implementation checks

1. **Minimum Android version and toolchain:** OpenCode must select stable, mutually compatible Gradle wrapper, AGP/Kotlin, min/target/compile SDK, and Java toolchain versions and document evidence and rationale.
2. **Application identity:** the owner approved `com.yahyasleem.oracle` as both `applicationId` and Kotlin namespace; display name is `ORACLE`. Preserve these values.
3. **Physical-device coverage:** identify the available test device/OS in the implementation report; emulator checks do not replace device verification.

Home information density is resolved conservatively: show only real app state and useful local capabilities, with no fabricated activity/telemetry.

## 12. Reviewer response format

Hermes and Claude should each return:
- Verdict: ready / ready with changes / not ready.
- Findings ranked as blocker, high, medium, or low.
- Evidence or scenario for each finding.
- Specific proposed correction.
- Any disagreement with this blueprint and the trade-off behind it.

Meta Muse should return:
- Recommended navigation pattern.
- Screen-by-screen interaction direction.
- Essential design tokens/components.
- Accessibility and usability risks.
- Clear separation of essential decisions from optional enhancements.

The technical lead will reconcile the reviews and produce a final approved specification before implementation begins.

---

**Current decision:** Phase 1 scope was explicitly approved by the project owner on 2026-12-23. Application ID and Kotlin namespace `com.yahyasleem.oracle` were explicitly approved on 2026-12-23. Implementation proceeds only through bounded assignments; this blueprint does not authorize scope expansion, consequential unapproved changes, or merging.