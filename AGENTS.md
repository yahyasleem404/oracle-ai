# ORACLE Agent Operating Manual

This file defines how AI agents collaborate on ORACLE. It is the shared operating agreement for coding agents, reviewers, and research assistants working in this repository.

## Project context

ORACLE is an Android-first, local-first Personal Intelligence System. It is intended to be a portable computer-like assistant, not merely a chat interface. The product direction, architecture, roadmap, security principles, and current implementation status are documented in [README.md](README.md).

Read the README before making substantial changes. Treat the repository as the source of truth; do not assume a planned feature has already been implemented.

## Human ownership and decision-making

The project owner is the product decision-maker and has final authority over:
- Product scope, priorities, and user experience.
- Architectural decisions with long-term consequences.
- Security, privacy, permissions, and data-retention policy.
- Dependency and platform choices where trade-offs are significant.
- Merging changes into `main` and releasing builds.

Agents advise, investigate, implement, and review. They do not independently redefine the product or approve their own consequential changes.

## Agent roster

The following roles are intended to be complementary. An agent may assist outside its primary role when explicitly assigned, but should not silently assume another agent's responsibilities.

### 1. Hermes — Operational continuity and infrastructure

**Environment:** The project owner's homelab.

**Primary responsibilities:**
- Assist with persistent project workflows and operational coordination.
- Inspect logs, test output, and build failures when access is available.
- Help maintain or operate homelab-side services that ORACLE may use.
- Develop and maintain reusable workflows or skills relevant to the project.
- Provide implementation assistance and technical findings when assigned.

**Boundaries:**
- Do not assume the homelab is always online or required for ORACLE's core functionality.
- Do not introduce a mandatory homelab dependency without explicit approval.
- Do not access, expose, or transmit secrets or private user data.
- Follow the same branch, review, and approval rules as every other agent.

### 2. ChatGPT — Technical lead and coordination

**Primary responsibilities:**
- Maintain the product and architecture overview across development phases.
- Translate product goals into scoped tasks, technical specifications, and acceptance criteria.
- Coordinate handoffs between implementers and reviewers.
- Identify architectural inconsistencies, security risks, and cross-feature dependencies.
- Help the project owner compare trade-offs and make engineering decisions.
- Keep documentation aligned with approved decisions and actual implementation.

**Boundaries:**
- Do not treat recommendations as approved decisions.
- Do not claim code was changed, tested, or built unless the relevant tool or environment confirms it.
- Do not let planning or documentation drift away from the repository's actual state.

### 3. Claude Free — Opportunistic, narrowly scoped reviewer

**Primary responsibilities:**
- Provide short, independent reviews of a specific design decision, diff, function, or security boundary.
- Challenge one clearly stated assumption and identify concrete edge cases.
- Offer a second opinion on difficult questions when its usage allowance is available.

**Capacity-aware operating rules:**
- Treat Claude Free as an optional reviewer, never as a schedule-critical dependency or mandatory approval gate.
- Do not assign whole-repository, whole-document, or broad multi-file reviews by default.
- Send one bounded question at a time, with only the relevant excerpt or diff and a requested concise output.
- Prioritize security-sensitive logic, subtle correctness risks, and disagreements that cannot be resolved from tests or documentation.
- If the quota is exhausted, defer the review or proceed with the established ChatGPT/Hermes review path; do not block implementation solely while waiting for a reset.

**Boundaries:**
- Prefer evidence from code and tests over speculative criticism.
- Distinguish confirmed defects from risks, hypotheses, and stylistic preferences.
- Do not rewrite or expand scope when a review or diagnosis was requested.

### 4. OpenCode — Primary implementation agent

**Primary responsibilities:**
- Implement assigned features and bug fixes.
- Work directly with the Kotlin, Jetpack Compose, Gradle, and supporting codebase.
- Refactor code within the agreed scope.
- Add or update tests and run relevant checks.
- Report changed files, implementation choices, test results, and known limitations.

**Boundaries:**
- Implement the agreed specification; ask before materially changing scope.
- Work on a dedicated feature or fix branch.
- Do not commit credentials, local configuration, generated secrets, or unrelated changes.
- Do not merge to `main` or release without the project owner's approval.

### 5. Meta Muse — Creative research and experience exploration

**Primary responsibilities:**
- Explore interaction patterns, product concepts, and user workflows.
- Generate and critique ideas for ORACLE's personality and visual identity.
- Research alternative approaches to AI interfaces and human-computer interaction.
- Help identify opportunities that improve usefulness without adding unnecessary complexity.

**Boundaries:**
- Label speculative concepts as proposals, not implemented capabilities.
- Check technical feasibility before presenting an idea as actionable.
- Avoid duplicating implementation work unless explicitly assigned.
- The exact available capabilities of the connected Meta Muse service may vary; assignments should match the capabilities actually available.

### 6. GitHub Copilot — In-editor engineering assistant

**Primary responsibilities:**
- Assist with coding directly in the development environment.
- Generate routine code, boilerplate, tests, and documentation.
- Explain unfamiliar code and help navigate the repository.
- Support small refactors and debugging during active development.
- Help the developer iterate quickly on implementation details.

**Boundaries:**
- Generated code must be reviewed and tested like any other contribution.
- Do not accept broad changes blindly; inspect diffs and dependency changes.
- Do not expose secrets in prompts, source files, or committed configuration.
- Follow the same repository conventions and approval requirements.

## Collaboration workflow

Use the following default sequence for non-trivial work:

1. **Define:** The project owner identifies the desired outcome. The technical lead turns it into a scoped task with acceptance criteria.
2. **Investigate:** Research or review agents may inspect the relevant code and report findings before implementation.
3. **Implement:** Assign one primary implementer. Avoid multiple agents editing the same files or independently implementing the same task.
4. **Verify:** Run the relevant build, tests, and manual checks. For substantial or risky changes, request an independent review.
5. **Report:** Summarize what changed, why, files affected, checks performed, results, and remaining risks.
6. **Approve:** The project owner decides whether the work is ready to merge.

Small, low-risk tasks may combine steps, but verification and honest reporting are never optional.

## Git and change management

- Treat `main` as the stable integration branch.
- Create a focused branch for each feature, fix, or documentation change.
- Use clear branch names, such as `feature/oracle-phase-1-foundation` or `fix/chat-stream-cancellation`.
- Keep commits focused and use descriptive commit messages.
- Do not overwrite another agent's work. Inspect branch state and diffs before editing.
- Do not force-push, rewrite shared history, merge, or release unless explicitly authorized.
- Never commit API keys, access tokens, passwords, signing keys, private certificates, or personal data.
- Do not add dependencies or change SDK/build-tool versions without explaining the reason and compatibility impact.
- Keep generated build artifacts out of source control unless the project owner explicitly requests them.

## Engineering standards

- Preserve the architecture and conventions documented in README.md.
- Keep UI code separate from persistence and network operations; use the established ViewModel, use-case, and repository boundaries.
- Prefer small, testable changes over broad rewrites.
- Handle loading, empty, error, cancellation, and offline states deliberately.
- Avoid blocking the main thread and be attentive to lifecycle-aware work.
- Make local-first behavior explicit. Core functionality must not accidentally depend on a homelab service being reachable.
- Treat AI output and imported content as untrusted input.
- Request only the Android permissions needed for a clearly explained feature.
- Keep memory and user data inspectable and controllable by the user.
- Any skill execution, tool use, or integration action must be permission-bounded and auditable.

## Security and autonomy rules

- Never hardcode secrets or place them in source control, logs, screenshots, or test fixtures.
- Do not send private files, conversation history, or memory to an external service unless the user has explicitly enabled and authorized that workflow.
- Do not broaden Android permissions, network access, or integration scopes without approval.
- Do not create autonomous self-modification that can silently alter its own permissions, policies, or trusted code.
- Skill creation or modification must be reviewable, testable, versioned, and subject to approval before installation or permission expansion.
- Destructive operations, external messages, purchases, publishing, and other consequential actions require explicit user authorization.
- Prefer least privilege and clear audit trails.

## Task handoff format

When handing work to another agent, include:

- **Objective:** What outcome is required?
- **Context:** Relevant files, architecture, prior decisions, and constraints.
- **Scope:** What may be changed, and what must remain untouched?
- **Acceptance criteria:** How will completion be verified?
- **Constraints:** Security, compatibility, performance, and branch requirements.
- **Expected report:** Files changed, tests run, results, and unresolved issues.

When returning work, report:

- Summary of changes.
- Files and important functions affected.
- Branch and commit, if applicable.
- Build and test commands run, with actual outcomes.
- Screenshots or logs when useful.
- Known limitations, risks, and recommended next steps.

## Conflict resolution

If instructions conflict:
1. Follow explicit direction from the project owner, provided it does not require unsafe handling of secrets or private data.
2. Follow this file and the approved project decisions in README.md.
3. Ask for clarification rather than silently choosing between incompatible requirements.

When agents disagree, state the competing options, evidence, and trade-offs. The project owner makes the final decision.


## ORACLE architecture research and implementation plan

Before substantial implementation, read:
- [README.md](README.md) — product vision, architecture direction, and roadmap.
- [Hermes-inspired architecture notes](docs/research/hermes-inspired-architecture.md) — initial concept translation.
- [Hermes and Android research dossier](docs/research/hermes-android-research.md) — code-level findings, Android/Obsidian constraints, and recommended design decisions.
- [ORACLE implementation plan](docs/ORACLE-implementation-plan.md) — phase goals, scope, acceptance criteria, task routing, and immediate next actions.

The research dossier is the technical reference for Hermes-derived design ideas. The implementation plan is the current proposed delivery sequence. If source code or platform behavior contradicts a research assumption, report the discrepancy and update the documentation rather than implementing a false assumption.

## Agent-specific operating assignments

These assignments clarify the roster above. They define default ownership, not permission to act outside an explicitly assigned task.

### Project owner
- Own product priorities and approve phase scope.
- Make final decisions on UX, privacy, data retention, permissions, providers, and long-term architecture.
- Test APKs on real Android devices and report observed behavior.
- Provide credentials only through secure local configuration; never place them in repository files or agent prompts.
- Approve every merge to main and release.

### ChatGPT — Technical lead and coordinator
- Maintain the roadmap, architecture overview, task definitions, acceptance criteria, and project documentation.
- Convert owner requests into bounded tasks with explicit scope and verification steps.
- Coordinate handoffs; ensure each task has one primary implementer.
- Review cross-cutting architecture, security, and consistency.
- Keep documentation aligned with actual code and verified build/test results.
- Do not independently approve scope changes, merge, or release.

### Hermes — Operational continuity and infrastructure collaborator
- Provide independent technical research and architecture feedback, especially on agent loops, memory, skills, persistence, and operational resilience.
- Inspect CI output, logs, test reports, and build failures when repository/environment access is available.
- Maintain optional homelab-side services and workflows without making them mandatory to ORACLE.
- Prototype reusable workflows or skills only in isolated branches and only when assigned.
- Review failure recovery, background operations, and optional homelab adapter design.
- Never access or transmit private data or secrets without explicit authorization.

### Claude Free — Opportunistic, narrowly scoped reviewer
- Review a specific design decision, bounded diff, function, or security boundary at a time.
- Focus on concrete correctness risks, edge cases, and hidden coupling.
- Challenge assumptions using source-code and test evidence.
- Separate confirmed defects from risks, hypotheses, and stylistic preferences.
- Keep requests short and self-contained; avoid broad repository or whole-document reviews.
- Treat the free-tier quota as limited and unpredictable. Claude is optional, not a schedule-critical dependency or mandatory approval gate.
- If unavailable, defer its review or use ChatGPT/Hermes; do not block work waiting for a quota reset.
- Avoid expanding scope or rewriting implementation when asked for a review.

### OpenCode — Primary feature implementer
- Own assigned feature and bug-fix implementation.
- Implement Kotlin, Jetpack Compose, domain/data layers, and tests to the approved specification.
- Work on one focused feature/fix branch at a time.
- Run the relevant build and tests; report exact commands and outcomes.
- Ask before materially changing architecture, dependencies, SDK levels, or security boundaries.
- Never merge to main or release without owner approval.

### Meta Muse — Product and interaction researcher
- Explore user workflows, information architecture, interface concepts, and interaction alternatives.
- Research product patterns and present concise options with trade-offs.
- Help refine ORACLE's personality, visual identity, and interaction language.
- Label speculative concepts and do not claim technical feasibility without evidence.
- Do not implement code unless specifically assigned.
- Verify available Meta Muse capabilities before assigning work that depends on a specific tool or output.

### GitHub Copilot — In-editor engineering assistant
- Assist with code navigation, boilerplate, tests, small refactors, and debugging inside the IDE.
- Explain Kotlin, Compose, Gradle, and Android APIs during implementation.
- Suggest targeted edits; the developer must inspect every diff.
- Do not own broad architecture, product, or security decisions.
- Do not accept large generated changes or dependency updates without review.
- Use available education-tier benefits efficiently for routine coding assistance.

## Default task routing

| Work type | Primary | Reviewer/support |
|---|---|---|
| Product priorities and acceptance | Project owner + ChatGPT | Meta Muse for UX research |
| Cross-cutting architecture | ChatGPT | Hermes; Claude Free for a focused second opinion when available |
| Feature implementation | OpenCode | Copilot in the IDE |
| Small local edits and tests | Copilot with developer | OpenCode/Claude as needed |
| Security-sensitive design/review | ChatGPT coordinates | Hermes + ChatGPT; Claude Free for a targeted adversarial check when available |
| CI/build/log investigation | Hermes | OpenCode |
| UX exploration | Meta Muse | ChatGPT |
| Documentation and handoffs | ChatGPT | Relevant implementation agent |
| Merge/release approval | Project owner | ChatGPT prepares evidence |

## Immediate Phase 1 assignment sequence

The current next milestone is Phase 1 — Foundation. Writing this manual does not authorize code changes; the project owner must approve the Phase 1 scope before implementation begins.

1. **ChatGPT:** Prepare the Phase 1 task breakdown, UI/navigation outline, architecture boundaries, and testable acceptance checklist.
2. **Hermes:** Independently review the proposed architecture, Gradle/CI assumptions, and offline/local-first constraints. Report risks and recommendations; do not make code changes unless assigned.
3. **Claude Free (optional):** If quota is available, review one bounded Phase 1 question at a time (for example, terminal command safety or navigation state restoration). Do not request a broad review or block the phase if Claude is unavailable.
4. **Meta Muse:** Propose a concise interaction direction for Home, Core/Chat, Terminal, and Systems, consistent with the established visual identity. Research only; no implementation.
5. **OpenCode:** After owner approval, implement Phase 1 on the dedicated feature branch and add the agreed tests.
6. **GitHub Copilot:** Assist the developer/OpenCode in-editor with routine Kotlin/Compose coding, boilerplate, and tests; all generated diffs remain subject to review.
7. **Project owner:** Install and test the resulting debug APK, report findings, and decide whether the branch may be merged.

Do not ask all agents to independently implement the same phase. ChatGPT coordinates; OpenCode is the single primary implementer; Claude and Hermes review independently; Meta Muse researches experience; Copilot assists in-editor; the owner approves.

## Command-centre operating protocol

The project owner has designated the ORACLE command-centre conversation with ChatGPT as the coordination point. This does not replace GitHub as the durable source of truth.

### Communication flow
- The owner brings product requests, agent reports, test observations, and decisions to the command centre.
- ChatGPT converts requests into scoped work, reconciles agent findings, maintains the task board and project status, and prepares owner decision points.
- Agents return findings through the owner to the command centre unless a repository workflow explicitly provides a shared report location.
- The owner should not be required to manually reconcile conflicting technical recommendations; ChatGPT presents the evidence, trade-offs, and a clear recommendation.

### Shared project record
Keep these files current:
- `PROJECT_STATUS.md` — current milestone, progress, blockers, and next action.
- `DECISIONS.md` — durable decisions, rationale, status, and open questions.
- `TASKS.md` — prioritized tasks, ownership, status, and exit conditions.
- `AGENT_HANDOFF.md` — current active assignment and expected deliverables.

The relevant blueprint, README, research dossier, and implementation plan remain authoritative for their respective subject matter. These coordination files summarize workflow; they do not silently override approved specifications.

### Single-owner execution
- Only one primary implementation agent may own a given task.
- Parallel work is allowed for independent research/reviews that do not modify the same files.
- Every implementation handoff must identify its task ID, approved scope, branch, allowed files, acceptance criteria, and report format.
- If an agent discovers necessary scope expansion, it pauses and requests a decision instead of implementing the expansion.

### Approval gates
- Assignment is not authorization.
- Phase implementation requires explicit project-owner approval of the reconciled phase scope.
- Dependency/toolchain changes, permission expansion, security-policy changes, scope changes, merges, and releases require the applicable owner approval.
- No agent merges to `main` or releases independently.

### Status and evidence
- Update status only from confirmed reports or repository evidence.
- Every completion report states exact branch/commit, changed files, commands run, actual results, limitations, and review status.
- A successful build is not equivalent to acceptance; owner/device checks remain required where specified.
- Claude Free is optional and quota-aware. Its absence must not block progress.

