# ORACLE Research Dossier: Hermes Internals, Skills, Android and Obsidian

**Status:** Initial architecture research completed  
**Date:** 2026-12-23  
**Scope:** Hermes Agent (Nous Research), Agent Skills, Android storage/background APIs, and Obsidian's documented Android integration surfaces.

This dossier records design-relevant findings and ORACLE decisions. It is research, not a claim that these features have been implemented.

## Executive conclusions

1. Separate durable facts from procedural knowledge. Hermes distinguishes compact persistent memory from skills that hold longer workflows.
2. Use a common agent runtime. Chat, terminal, and integrations should share context assembly, model calls, tool dispatch, policy checks, cancellation, and persistence.
3. Treat self-improvement as a proposal-and-approval pipeline. Every inferred memory or skill change should be inspectable, validated, and staged by default.
4. Adopt the Agent Skills format where practical. A directory with SKILL.md, metadata, instructions, and optional resources supports progressive disclosure and portability.
5. Use SQLite/Room with full-text search. Hermes' session store uses SQLite and FTS5 for message retrieval; ORACLE should retain source messages and index them.
6. Obsidian needs two integration paths. Its URI scheme is an automation surface; direct vault file access is a separate Android storage-permission problem.
7. Background work must be opportunistic. WorkManager persists deferrable jobs but does not promise exact start times.

## 1. Hermes skills: implementation lessons

Hermes describes skills as on-demand knowledge documents. It indexes concise descriptions, then loads full instructions and referenced resources only when relevant. This progressive disclosure reduces context overhead.

Hermes' /learn workflow can distill a procedure from a URL, local material, or a workflow completed in conversation. Its guidance emphasizes reusable procedures rather than raw transcripts or incident diaries.

The public skill_manager_tool.py implementation is more than a Markdown writer:
- Skills use a directory structure, normally SKILL.md plus optional references, templates, scripts, and assets.
- Mutations include create, targeted patch, supporting-file write/removal, and deletion.
- Operations can be grouped; the tool documents atomic rollback if an operation fails.
- Per-skill locking prevents concurrent writes colliding.
- Skill names and frontmatter are validated.
- Security scanning can block suspicious agent-created skill content. Foreground scanning is configurable; background-review writes are scanned.
- Guards protect pinned/bundled or restricted targets and track background-review provenance.

**ORACLE decision:** Skill lifecycle is a subsystem with validation, concurrency, provenance, and security—not a prompt telling the model to write a file.

A skill package should contain:
- SKILL.md: portable name, description, and instructions.
- Optional references, assets, and scripts where supported.
- ORACLE manifest metadata: ID/version/status, tool capabilities, data scopes, confirmation requirements, provenance, and test information.

Lifecycle:
1. Discover a candidate workflow.
2. Draft a skill in staging.
3. Validate metadata, structure, links, and capability declarations.
4. Scan content and bundled resources for risky instructions or operations.
5. Run deterministic tests or a dry run in a restricted environment.
6. Present diff, rationale, provenance, and requested permissions.
7. Install only after user approval.
8. Version every change and preserve rollback.
9. Gather usage signals and propose improvements; never silently rewrite the active skill.

**Security limitation:** Static text scanning cannot make arbitrary executable scripts safe. The initial skill engine should be instruction-only. Defer executable scripts and code execution until a robust sandbox and permission model exist.

## 2. Hermes memory: separate stores and staged writes

Hermes' built-in memory distinguishes:
- MEMORY.md: compact agent notes such as environment facts, project conventions, and lessons.
- USER.md: compact user profile such as stable preferences and communication expectations.

These stores are bounded and injected as a snapshot at session start. Hermes warns that a tool claiming a save is not proof that it happened; verify the persisted record.

Hermes also uses a separate SQLite session database. Its documented schema includes session metadata, full messages, model usage, and FTS5 indexes, including trigram search for substring/CJK cases.

The memory tool supports add, patch, remove, and atomic batches. Its approval module stages proposed writes for review. For staged destructive edits, it pins the exact target entry so approval cannot accidentally apply to a different entry that happens to match later. Background review has additional restrictions on destructive consolidation.

A crucial lesson: a confirmation gate is meaningful only if every mutation path is covered. Hermes' gate applies to memory/skill subsystem tools; generic filesystem writes are a separate path.

**ORACLE decision:** Use distinct local stores/tables for:
- User profile facts and preferences.
- Curated long-term knowledge.
- Conversation sessions and messages.
- Memory/skill proposals and approval state.
- Retrieval metadata and source references.

Keep always-loaded memory compact; retrieve task-specific details from search. Preserve links from summaries and extracted facts to original messages/documents. Make saves transactional and verify persistence before showing success. For staged edits, store exact target record ID and version, not just a text search string. Require confirmation for inferred profile facts and sensitive or uncertain information. User-directed saves may be immediate with visible confirmation and undo. Every write route—including tools, imports, background jobs, and skills—must pass through one policy layer.

Conceptual data model:
- Conversation(id, title, createdAt, updatedAt, archivedAt)
- Message(id, conversationId, role, content, createdAt, model, status)
- MemoryItem(id, category, content, sourceType, sourceId, confidence, version, timestamps)
- MemoryProposal(id, operation, targetId, expectedVersion, proposedContent, rationale, status)
- Skill(id, name, version, status, source, manifest, createdAt)
- SkillProposal(id, skillId, diff, requestedCapabilities, testReport, status)
- ToolAudit(id, conversationId, toolId, redactedArguments, decision, resultSummary, timestamp)

This is a conceptual starting point, not a finalized schema. Review migrations and indexing before implementation.

## 3. Agent Skills standard

The Agent Skills open format packages a skill as a directory containing at least SKILL.md. YAML frontmatter requires name and description; optional resources include scripts, references, and assets. Progressive disclosure is well suited to ORACLE.

**ORACLE decision:**
- Use the standard SKILL.md structure as the portable content layer.
- Keep Android tool permissions in a separate ORACLE manifest.
- Validate required fields and naming rules.
- Do not treat allowed-tools as a complete security boundary; support varies and it cannot replace runtime authorization.
- Never execute a script merely because it is bundled in a skill.

## 4. Obsidian on Android: two distinct capabilities

### Official Obsidian URI

Obsidian documents the obsidian:// URI scheme. Actions include open, new, daily, unique, search, and choose-vault. Parameters must be URI-encoded.

This is a useful handoff surface, but it is not a general read/list/search-results API and does not grant ORACLE direct vault access.

### Obsidian vault storage choices

Obsidian's Android documentation describes:
- Device storage: shared device location, accessible to other apps/services; Obsidian itself requests broad all-files access to operate reliably.
- App storage: private to Obsidian; other apps cannot directly access the vault through ordinary shared storage. Uninstalling Obsidian removes local app-storage vault data.

### Android Storage Access Framework

Android's Storage Access Framework lets the user select files or directories through a system picker. The app receives access to selected URI(s), and can persist grants when supported. This is preferable to requesting broad storage access for a narrowly scoped integration.

### ORACLE integration strategy

1. **Tier A — URI handoff:** launch documented Obsidian actions to open/create/search notes. Clearly indicate Obsidian performs the action.
2. **Tier B — User-selected vault access:** offer a SAF folder picker. If the chosen provider and vault location expose Markdown files through document URIs, ORACLE can read/write only within the granted tree.
3. **Tier C — Optional bridge/plugin:** investigate a user-installed Obsidian plugin or local bridge only if richer operations are required and explicitly enabled. Define authentication, local network boundaries, and a narrow API first.

Do not assume every vault location can be selected or traversed through SAF. Test actual Android devices, OS versions, and Obsidian device-storage/app-storage modes. Do not request MANAGE_EXTERNAL_STORAGE simply to make integration easier. If the vault is in Obsidian's private app storage, use URI handoff or an explicit supported bridge rather than bypassing the app sandbox.

## 5. Android background execution

Android recommends WorkManager for persistent work that should continue after the app leaves the foreground, exits, or the device restarts. It supports one-time and periodic work, constraints (network, charging, battery, idle, storage), unique work, observation, chaining, and retry/backoff.

It does not promise an exact execution time. Work runs when constraints and system conditions permit. Long-running work has additional foreground/notification requirements and platform limits.

**ORACLE decision:**
- Use WorkManager for deferrable memory indexing, optional post-session review, sync, and user-scheduled recurring tasks.
- Use in-process coroutines for work that can stop when the screen/process goes away.
- Use a foreground service only for a genuinely user-visible ongoing operation that meets Android policy.
- Require opt-in for background AI reviews; expose schedule, network/battery constraints, and estimated provider cost where possible.
- Use unique work names to avoid duplicate jobs.
- Make workers idempotent and persist job state so retries do not repeat external side effects.
- Revalidate permission and user intent when queued actions execute.
- Never promise exact execution times unless Android guarantees them.

## 6. Unified agent runtime: architectural synthesis

Hermes' multiple interfaces share a common agent engine. ORACLE should use the same principle while remaining native Android.

Proposed pipeline:

Entry point → Normalize request → Assemble context (profile, memory, conversation, retrieved sources, skill) → Resolve provider/model → Request model response → Parse proposed tool call → Validate schema → Authorize capability and scope → Ask for confirmation if required → Execute tool → Append tool result → Continue within bounded loop → Persist conversation and audit record → Offer staged memory/skill learning.

Required controls:
- Bounded model/tool iteration count.
- Cancellation propagated to HTTP requests and tool operations.
- Timeouts and retry policy distinguishing transient from permanent errors.
- Typed tool schemas and strict argument validation.
- Permission checks independent of model instructions.
- Redaction of secrets from logs and audit records.
- Explicit state while waiting for user confirmation.
- Durable recovery for interrupted operations without replaying consequential actions.

## 7. Recommended implementation decisions

| Area | Decision |
|---|---|
| Runtime | One domain-level orchestrator shared by chat and terminal. |
| Persistence | Room/SQLite; retain full messages; evaluate FTS5 retrieval early. |
| Memory | Separate user profile, curated knowledge, conversation archive. |
| Memory writes | User-directed saves supported; inferred writes staged by default. |
| Skills | Agent Skills-compatible SKILL.md plus ORACLE capability manifest. |
| Skill execution | Instruction-only first; no arbitrary scripts in initial release. |
| Skill changes | Staged, diffed, validated, versioned, approval-gated. |
| Tools | Registry with schema, scope, risk class, confirmation policy, audit. |
| Providers | OpenRouter first behind a provider abstraction. |
| Obsidian | URI handoff first; SAF-selected vault access next; bridge only if needed. |
| Background work | WorkManager for deferrable, idempotent, user-visible jobs. |
| Homelab | Optional adapter; never required for core app operation. |

## 8. Research limitations and validation still required

- Hermes evolves; re-check exact APIs and implementation details before adopting patterns.
- This is an architectural study, not a complete security audit of Hermes.
- Android SAF behavior depends on document provider and vault location; a device-level prototype is required.
- Test Obsidian URI behavior against installed Android versions, including encoding and app-not-installed paths.
- Verify FTS5 availability, Room integration, tokenizer behavior, and migrations on supported devices.
- Meta Muse's exact capabilities are not yet established; keep its role limited to research/experience exploration until verified.
- Provider costs, rate limits, and model tool-call compatibility need a separate OpenRouter study in Phase 2.

## 9. Primary references

### Hermes
- [Hermes Agent repository](https://github.com/NousResearch/hermes-agent)
- [Skills system](https://hermesagent.com/docs/user-guide/features/skills)
- [Skill manager implementation](https://github.com/NousResearch/hermes-agent/blob/main/tools/skill_manager_tool.py)
- [Persistent memory](https://hermesagent.com/docs/user-guide/features/memory)
- [Memory tool implementation](https://github.com/NousResearch/hermes-agent/blob/main/tools/memory_tool.py)
- [Write approval implementation](https://github.com/NousResearch/hermes-agent/blob/main/tools/write_approval.py)
- [Session storage architecture](https://github.com/NousResearch/hermes-agent/blob/main/apps/docs/content/en/developer-guide/session-storage.md)

### Standards and Android
- [Agent Skills overview](https://agentskills.io/home)
- [Agent Skills specification](https://agentskills.io/specification)
- [Obsidian URI documentation](https://obsidian.md/help/uri)
- [Obsidian Android documentation](https://obsidian.md/help/android)
- [Android Storage Access Framework](https://developer.android.com/training/data-storage/shared/documents-files)
- [Android WorkManager task scheduling](https://developer.android.com/develop/background-work/background-tasks/persistent)
- [Android WorkManager constraints and retries](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work)

---

**Bottom line:** Borrow Hermes' separation of memory, skills, sessions, and tools; progressive skill loading; and disciplined write lifecycle. Implement these ideas with Android's storage, permission, lifecycle, and scheduling primitives.
