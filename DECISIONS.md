# ORACLE — Decision Log

This file records durable decisions. Proposals and unresolved questions belong in the relevant blueprint until approved. New entries are appended; do not silently rewrite historical decisions.

## Decision status

- **Accepted:** Approved by the project owner or explicitly established in the project baseline.
- **Provisional:** Current engineering default; subject to owner approval where noted.
- **Superseded:** Replaced by a later decision. Preserve the historical entry and link the replacement.

## Baseline decisions

### D-001 — Android-first, local-first product
- **Status:** Accepted project direction
- **Decision:** ORACLE is a portable Android personal intelligence system. Core app functionality must not depend on the owner's homelab being online.
- **Rationale:** Portability and dependable local operation are central product requirements.
- **Source:** README.md; Hermes-inspired architecture research.

### D-002 — Kotlin and Jetpack Compose
- **Status:** Accepted project direction
- **Decision:** Use Kotlin, Jetpack Compose, and Material 3 for the Android application.
- **Rationale:** Native Android development and a declarative UI provide a coherent foundation.
- **Source:** README.md; Phase 1 technical blueprint.

### D-003 — Modular monolith initially
- **Status:** Provisional engineering baseline
- **Decision:** Begin with one Gradle application module and clear package boundaries. Add modules only when a concrete need justifies them.
- **Rationale:** Avoid premature build and dependency complexity during foundation work.
- **Source:** Phase 1 technical blueprint.

### D-004 — MVVM and unidirectional UI state
- **Status:** Provisional engineering baseline
- **Decision:** Composables render state and emit events; ViewModels coordinate use cases/repositories; UI does not directly perform persistence or network operations.
- **Rationale:** Testability, lifecycle-aware state, and separation of concerns.
- **Source:** README.md; Phase 1 technical blueprint.

### D-005 — OpenCode is the single primary implementation agent
- **Status:** Accepted workflow
- **Decision:** OpenCode owns assigned implementation tasks. Other agents do not concurrently implement the same task or edit the same files without explicit coordination.
- **Rationale:** Reduce conflicting changes and unclear ownership.
- **Source:** AGENTS.md.

### D-006 — ChatGPT is the coordination and technical-lead point
- **Status:** Accepted workflow
- **Decision:** Agent assignments, findings, reconciliation, technical task breakdowns, and project status flow through the ORACLE command-centre conversation and are recorded in GitHub.
- **Rationale:** The owner should not have to manually reconcile multiple independent agent conversations.
- **Authority:** Explicit project-owner instruction, 2026-12-23.

### D-007 — Owner controls scope, merges, and releases
- **Status:** Accepted workflow
- **Decision:** The project owner approves phase scope, consequential product/architecture/security changes, merges to `main`, and releases. Agents do not self-approve or self-merge.
- **Rationale:** Preserve clear human authority and accountability.
- **Source:** AGENTS.md.

### D-008 — Claude Free is optional, not a gate
- **Status:** Accepted workflow
- **Decision:** Claude Free receives short, bounded review requests when available. Its quota must never block progress.
- **Rationale:** Free-tier availability is limited and unpredictable.
- **Source:** AGENTS.md; implementation plan.

### D-009 — Phase 1 is foundation-only
- **Status:** Accepted by explicit project-owner approval, 2026-12-23
- **Decision:** Phase 1 covers app foundation, four-screen shell, local command terminal, truthful disconnected chat state, accessibility, tests, and debug CI build. It excludes live AI, persistent chat/memory, skills, integrations, arbitrary shell execution, voice, web search, and homelab connectivity.
- **Rationale:** Establish a reliable shell without pulling later-phase complexity forward.
- **Source:** docs/phase-1-technical-blueprint.md.

## Open decisions

- Minimum Android SDK/toolchain must be selected and justified by the implementer during project bootstrap.
- Physical-device verification target must be recorded by the implementer.
- Amber accent ownership and use in the D-016 visual system remain unresolved. Amber is not recorded as an accepted ongoing accent policy and must not be assumed approved or implemented.
- Any new consequential architecture, security, or product decision requires owner approval.

## Decision entry template

### D-XXX — Short title
- **Status:** Proposed / Accepted / Rejected / Superseded
- **Date:**
- **Decision:**
- **Alternatives considered:**
- **Rationale and trade-offs:**
- **Consequences:**
- **Approval/evidence:**


### D-010 — Graphite-only Phase 1 visual foundation
- **Status:** Superseded by D-016
- **Date:** 2026-12-23
- **Decision:** Phase 1 originally used a graphite-only interface with phosphor green and amber as restrained functional accents.
- **Rationale and trade-offs:** Prioritize a coherent, polished essential interface. Accessibility remains mandatory through contrast, typography, font scaling, semantic labels, focus states, and non-color status cues.
- **Supersession details:** D-016 supersedes D-010's graphite-only visual direction. The owner's explicit Phase 1 direction is that a light-theme selector is not required in Phase 1. Amber accent ownership remains unresolved and is not an accepted ongoing accent policy; it must not be assumed approved or implemented.
- **Approval/evidence:** Explicit project-owner direction establishing D-010, 2026-12-23; superseded by explicit D-016 direction in the owner-approved ORACLE command-centre conversation.

### D-011 — Manual dependency injection in Phase 1
- **Status:** Accepted engineering decision
- **Date:** 2026-12-23
- **Decision:** Use a small explicit manual dependency container; do not introduce Hilt in the foundation phase.
- **Rationale and trade-offs:** The single-module Phase 1 app does not justify DI framework complexity. Revisit if real graph complexity emerges.
- **Approval/evidence:** Hermes technical review, reconciled by technical lead.

### D-012 — Adaptive top-level navigation
- **Status:** Accepted UX direction
- **Date:** 2026-12-23
- **Decision:** Use a labelled bottom navigation bar on compact phone layouts and a navigation rail on wider layouts, backed by one Navigation Compose host.
- **Rationale and trade-offs:** Retains familiar phone navigation while using wider screens efficiently without maintaining competing navigation systems.
- **Approval/evidence:** Meta Muse UX review, reconciled by technical lead.

### D-013 — Narrow local terminal grammar
- **Status:** Accepted technical boundary
- **Date:** 2026-12-23
- **Decision:** Phase 1 terminal accepts only one registered command per line, with no shell syntax, chaining, flags, redirection, arbitrary process execution, or reflection-based dispatch. Commands are `help`, `status`, `about`, and `clear`.
- **Rationale and trade-offs:** A predictable local command interface is useful without inheriting the security and complexity of a general-purpose shell.
- **Approval/evidence:** Hermes review and Phase 1 scope reconciliation.


### D-014 — Phase 1 scope approval
- **Status:** Accepted
- **Date:** 2026-12-23
- **Decision:** The project owner approved the reconciled Phase 1 scope in the ORACLE command-centre conversation. The approval authorizes Phase 1 as documented, with work proceeding through bounded tasks and review gates.
- **Rationale and trade-offs:** Establishes a clear implementation mandate while preserving owner authority over consequential changes, scope expansion, merges, and releases.
- **Approval/evidence:** Explicit user message: “Approve Phase 1 scope.”


### D-015 — Android application identity
- **Status:** Accepted
- **Date:** 2026-12-23
- **Decision:** Set the Android `applicationId` and Kotlin namespace to `com.yahyasleem.oracle`.
- **Rationale and trade-offs:** Establishes a stable, project-specific package identity for installation, future distribution, and source organization.
- **Consequences:** Use `com.yahyasleem.oracle` consistently for the initial Android app namespace and application ID. Do not substitute another package identity during bootstrap.
- **Approval/evidence:** Explicit project-owner confirmation in the ORACLE command-centre conversation, 2026-12-23.

### D-016 — ORACLE green-on-black progressive-disclosure interface
- **Status:** Accepted
- **Date:** 2026-12-23
- **Decision:** The ORACLE interface uses a clean green-on-black terminal-inspired visual language: deep black surfaces, restrained phosphor-green accents, minimal persistent chrome, and progressive disclosure so secondary options remain hidden until relevant. It should feel like a polished portable personal-computing companion and coding agent, not a generic chatbot or decorative hacker-terminal simulation. Natural-language interaction remains first-class alongside terminal-style commands. The owner's explicit Phase 1 direction is that a light-theme selector is not required in Phase 1.
- **Rationale and trade-offs:** Establishes a distinctive, legible mobile workspace that supports frequent daily use without overwhelming the user. Accessibility, readable contrast, scalable typography, semantic labels, focus states, and usable touch targets remain mandatory. Avoid scanlines behind text, fake telemetry, decorative boot sequences, and gratuitous glow/animation.
- **Consequences:** This decision supersedes D-010's graphite palette direction for the design foundation. Phase 1 remains foundation-only; no AI execution, integrations, or other later-phase capabilities are authorized by this visual decision. Amber accent ownership remains unresolved.
- **Approval/evidence:** Explicit project-owner direction in the ORACLE command-centre conversation, 2026-12-23.

### D-017 — Open-source distribution through F-Droid
- **Status:** Accepted project direction
- **Date:** 2026-12-23
- **Decision:** ORACLE is intended to be an open-source Android application distributed through the official F-Droid repository. New dependencies, build tooling, integrations, and release practices must be evaluated for compatibility with this distribution goal. The application should remain useful locally when optional external AI services are unavailable.
- **Alternatives considered:** Proprietary app-store-first distribution; private/personal-only distribution.
- **Rationale and trade-offs:** Public source, user control, inspectability, and a FOSS-oriented distribution model align with ORACLE's local-first identity. F-Droid compatibility must be considered throughout development rather than retrofitted at release time.
- **Consequences:** Prefer FOSS dependencies; avoid proprietary tracking/analytics; keep optional external services clearly disclosed; plan public source releases and build verification. The specific open-source license is **not yet decided** and requires owner approval before public release.
- **Approval/evidence:** Explicit project-owner statement in the ORACLE command-centre conversation, 2026-12-23: “It will be open-source on F-Droid.”
