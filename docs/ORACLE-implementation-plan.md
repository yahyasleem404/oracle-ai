# ORACLE Implementation Plan

**Status:** Proposed baseline plan  
**Owner:** Project owner  
**Technical coordination:** ChatGPT  
**Planning basis:** README.md, AGENTS.md, and docs/research/hermes-android-research.md  
**Date:** 2026-12-23

This plan converts the approved product direction and initial research into an incremental Android implementation. It is intentionally conservative: prove the core application and agent loop before adding autonomous capabilities.

## Product outcome

ORACLE is a portable Android Personal Intelligence System: a computer-like assistant with conversational and terminal interfaces, local memory, reusable skills, and user-authorized Android integrations. It must remain useful without the owner's homelab. OpenRouter is the initial bring-your-own-key provider; voice and advanced autonomy are later capabilities.

## Non-negotiable engineering principles

1. Android-first and local-first. The homelab is an optional integration, never a core dependency.
2. One shared agent orchestrator for chat, terminal, and future entry points.
3. UI, domain logic, persistence, providers, and tool execution have explicit boundaries.
4. User data remains inspectable, exportable, and deletable.
5. Model output is untrusted. Tools validate inputs and independently enforce permissions.
6. Inferred memory and skill changes are staged for review by default.
7. No arbitrary code execution from skills in the initial implementation.
8. No secrets in source control, logs, screenshots, or prompts to other agents.
9. One primary implementer per task; independent review for substantial or security-sensitive work, using available reviewers without creating a single-model bottleneck.
10. No merge to main or release without project-owner approval.

## Phase roadmap

### Phase 1 — Foundation

**Goal:** Establish a stable Android application shell and design system.

Scope:
- Kotlin, Jetpack Compose, Material 3, Navigation Compose.
- Establish agreed Gradle/SDK/toolchain versions and build configuration.
- Create the Home, Core/Chat, Terminal, and Systems sections.
- Implement the visual system: D-016 green-on-black surfaces, restrained phosphor-green accents, progressive disclosure, and readable typography.
- Build the fixed local command registry: `help`, `status`, `about`, and `clear`, with no shell/process execution.
- Create disconnected chat UI states; do not imply AI is connected.
- Establish package boundaries and baseline diagnostics.
- Add basic unit/UI tests and GitHub Actions debug APK workflow.

Acceptance:
- Debug APK builds in CI.
- Cold launch and all primary navigation paths work.
- Terminal local commands return deterministic output.
- Chat clearly indicates provider is not configured.
- UI state survives normal recreation where appropriate.
- No network/API key requirement in Phase 1.
- No crash, obvious jank, or placeholder navigation dead ends.

### Phase 2 — AI connection

**Goal:** Connect ORACLE to OpenRouter safely.

Scope:
- Provider interface and OpenRouter adapter.
- Model catalogue and user-selectable model.
- API key entry, validation, encrypted local storage using Android Keystore-backed encryption.
- Streaming chat, cancellation, network errors, timeouts, rate-limit handling.
- Usage/cost visibility where provider data permits.
- Provider/model configuration UI.

Acceptance:
- User can configure and validate a key without it appearing in logs or repository.
- Streamed responses render incrementally.
- Cancellation stops the request.
- Errors are recoverable and clearly described.
- Provider-specific types do not leak into domain/UI layers.

### Phase 3 — Conversation engine

**Goal:** Make conversations durable and manageable.

Scope:
- Room persistence for conversations and messages.
- Create, rename, archive, delete, search, and resume conversations.
- Message status and failure persistence.
- Copy, regenerate, and appropriate retry behavior.
- Migration tests and backup/export design.

Acceptance:
- Conversations survive process death and app restart.
- Deletion and archive behavior are correct.
- Failed/interrupted turns are represented honestly.
- Database migrations are tested.

### Phase 4 — Memory and retrieval

**Goal:** Give ORACLE continuity without bloating every prompt.

Scope:
- Separate user profile, curated knowledge, and conversation archive.
- Memory CRUD and user-facing inspection.
- Source attribution from memory item to originating message/document.
- Full-text search over conversations; evaluate SQLite FTS5 and tokenizer support on target Android versions.
- Context retrieval and bounded prompt assembly.
- Staged proposals for inferred memories; approve/reject/edit.
- Export and deletion controls.

Acceptance:
- ORACLE can retrieve a relevant older conversation detail.
- Memory items show provenance and can be edited/deleted.
- No inferred profile fact silently becomes durable.
- A save is confirmed only after a successful persistent write.
- Search and migrations are tested with realistic data volumes.

### Phase 5 — Skills, tools, and terminal

**Goal:** Turn ORACLE from a chat interface into a controlled agent.

Scope:
- Tool registry with typed schemas and strict validation.
- Capability/permission model, risk classes, confirmation states, and audit events.
- Bounded agent loop, cancellation, timeouts, iteration limits, and recoverable errors.
- Agent Skills-compatible SKILL.md packages with ORACLE capability manifest.
- Skill discovery and progressive disclosure.
- Instruction-only skills initially; no bundled script execution.
- Skill proposal, validation, diff review, approval, versioning, and rollback.
- Terminal commands routed to the same domain services and authorization layer.

Acceptance:
- Model tool calls cannot bypass runtime authorization.
- Read and write permissions are separate.
- Consequential operations require confirmation.
- Skill changes are staged and reviewable.
- Rejected/failed tool calls are recorded without leaking sensitive data.
- No arbitrary shell execution.

### Phase 6 — Android integrations

**Goal:** Connect ORACLE to selected Android apps and data sources.

Order:
1. Obsidian URI handoff for open/create/search workflows.
2. SAF-selected vault/document access where the provider and vault location support it.
3. Optional Obsidian bridge/plugin only if richer capabilities are required.
4. Additional Android integrations chosen by the owner.

Scope:
- Integration adapter interface and per-integration capability grants.
- User-visible connection state and revocation.
- SAF persisted URI grants and scoped file operations.
- Obsidian URI encoding, failure paths, and installed-app checks.
- Read-only access first; write capability separately approved.
- Audit log for integration actions.

Acceptance:
- ORACLE never assumes access to another app's private storage.
- User can revoke integration access.
- URI-only actions are distinguished from direct file access.
- Tests cover app missing, vault inaccessible, permission revoked, and malformed URI cases.

### Phase 7 — Advanced capabilities

**Goal:** Add useful capabilities only after the core runtime is dependable.

Candidate scope:
- Web search and source-aware research.
- File/document analysis.
- Additional model providers and user-controlled routing.
- Optional homelab adapter.
- User-scheduled workflows and opt-in post-session learning review through WorkManager.
- Voice input/output after explicit design and privacy review.

Acceptance:
- Every capability has a defined permission and data-flow model.
- Background jobs are observable, idempotent, cancellable, and respect constraints.
- External side effects are not blindly replayed after retries.
- Provider costs and network use are visible where practical.

### Phase 8 — Hardening and release

**Goal:** Make ORACLE reliable, secure, and maintainable.

Scope:
- Performance and memory profiling.
- Accessibility and responsive layout review.
- Offline, process-death, cancellation, and low-storage testing.
- Security review of tool permissions, API key handling, local data, imports, and skills.
- Dependency/license review.
- Backup/export/restore tests.
- Release signing and distribution workflow.

Acceptance:
- No known critical/high-severity security issue left unresolved.
- Core local functions work offline.
- Data migration, export, and restore are verified.
- Release build and installation are tested on supported devices.
- Documentation matches actual shipped behavior.

## Cross-phase validation gates

- Every phase has a written scope and acceptance criteria before implementation.
- Every implementation task has one primary implementer.
- Build and relevant tests run before review.
- Hermes and/or ChatGPT provide the dependable review path for substantial changes. Claude Free may provide an additional narrowly scoped second opinion when available, but is optional and never a release gate.
- Security-sensitive changes require explicit review of permission and data-flow effects.
- Changes are committed to focused branches with clear messages.
- The project owner approves merges and releases.
- Documentation is updated alongside behavior, not retrospectively guessed.

## Agent assignments

### Project owner
- Set product priorities and approve scope.
- Decide UX, privacy, permission, provider, and architecture trade-offs.
- Supply credentials only through secure local configuration; never commit them.
- Test APKs on real devices and report observed behavior.
- Approve merges to main and releases.

### ChatGPT — Technical lead and coordinator
- Maintain roadmap, architecture, task definitions, and acceptance criteria.
- Translate owner requests into bounded implementation tickets.
- Coordinate handoffs and maintain repository documentation.
- Review cross-cutting design, security, and consistency.
- Do not claim builds/tests/actions occurred without evidence.
- Do not merge or redefine approved scope independently.

### Hermes — Operational continuity and infrastructure collaborator
- Provide independent technical research and architecture feedback.
- Help inspect CI output, logs, test reports, and build failures when access is available.
- Maintain optional homelab-side services and workflows, without making them mandatory.
- Prototype or validate reusable skills/workflows in isolated branches when assigned.
- Review operational resilience, persistence, and failure recovery.
- Never access or transmit private data/secrets without explicit authorization.

### Claude Free — Opportunistic, narrowly scoped reviewer
- Review one bounded design decision, diff, function, or security boundary at a time.
- Focus on concrete edge cases, correctness risks, and hidden coupling.
- Challenge assumptions with code/test evidence and distinguish defects from hypotheses or preferences.
- Keep prompts short and self-contained; do not assign broad repository or whole-document reviews by default.
- Treat free-tier availability as limited and unpredictable. Claude is optional, not a schedule-critical dependency or mandatory approval gate.
- If unavailable, proceed with ChatGPT/Hermes review and defer Claude feedback rather than blocking the phase.

### OpenCode — Primary feature implementer
- Own the main implementation tasks when assigned.
- Implement Kotlin/Compose, domain/data layers, and tests to the approved specification.
- Work on one focused feature/fix branch at a time.
- Run build/tests and report exact commands and outcomes.
- Keep diffs scoped; ask before changing architecture, dependencies, SDK levels, or security boundaries.
- Never merge or release without approval.

### Meta Muse — Product and interaction researcher
- Explore user workflows, interface concepts, information architecture, and interaction alternatives.
- Research product patterns and present concise options with trade-offs.
- Help refine ORACLE's voice, personality, and visual identity.
- Mark speculative concepts clearly and avoid claiming implementation feasibility without evidence.
- Do not implement code unless specifically assigned.
- Its exact tool/capability set must be verified before relying on it for tasks.

### GitHub Copilot — In-editor engineering assistant
- Assist with code navigation, boilerplate, tests, small refactors, and debugging inside the IDE.
- Help explain unfamiliar Kotlin, Compose, Gradle, and Android APIs.
- Suggest targeted edits; the developer reviews every diff.
- Do not independently own broad architecture or security decisions.
- Do not accept large generated changes or dependency updates without inspection.
- Use education-tier benefits efficiently for routine coding assistance.

## Default task routing

| Work type | Primary | Reviewer/support |
|---|---|---|
| Product direction and acceptance criteria | Project owner + ChatGPT | Meta Muse for experience research |
| Architecture and cross-cutting design | ChatGPT | Hermes; Claude Free for a focused second opinion when available |
| Feature implementation | OpenCode | Copilot for in-editor assistance |
| Small local edits and tests | Copilot with developer | OpenCode/Claude as needed |
| Security-sensitive design/review | ChatGPT coordinates | Hermes + ChatGPT; Claude Free for a targeted adversarial check when available |
| CI/build/log investigation | Hermes | OpenCode |
| UX exploration and product concepts | Meta Muse | ChatGPT |
| Documentation and handoffs | ChatGPT | Relevant implementation agent |
| Merge/release approval | Project owner | ChatGPT prepares evidence |

## Task handoff contract

Every non-trivial assignment must state:
- Objective and user value.
- Relevant files and prior decisions.
- In-scope and out-of-scope changes.
- Acceptance criteria and verification commands.
- Branch and commit expectations.
- Security/privacy constraints.
- Expected completion report.

Every completion report must state:
- What changed and why.
- Files changed.
- Branch and commit.
- Exact build/test commands and actual results.
- Screenshots/logs where useful.
- Known limitations and unresolved risks.

## Immediate next actions

1. Project owner reviews and approves this plan.
2. ChatGPT creates the Phase 1 task breakdown and acceptance checklist.
3. Hermes reviews the architecture and build/CI assumptions independently.
4. If Claude Free quota is available, request one narrowly scoped adversarial check (for example, terminal command safety or state restoration). This is optional and must not delay Phase 1.
5. Meta Muse proposes a concise Home/Chat/Terminal/Systems interaction direction; no implementation.
6. OpenCode implements Phase 1 on a feature branch.
7. Copilot assists with in-editor iteration and tests.
8. The team verifies the APK and reports evidence; owner decides whether to merge.

No Phase 1 code changes are authorized merely by writing this plan.
