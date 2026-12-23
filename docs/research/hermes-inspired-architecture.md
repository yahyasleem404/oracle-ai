# ORACLE: Hermes-Inspired Architecture Notes

**Status:** Research notes and proposed design  
**Reference project:** [NousResearch/hermes-agent](https://github.com/NousResearch/hermes-agent)  
**Official documentation:** https://hermesagent.com/docs  
**Last reviewed:** 2026-12-23

These notes translate useful ideas from Hermes Agent into an Android-first, local-first design for ORACLE. They are not a mandate to copy Hermes' implementation, nor do they mean any proposed capability is already implemented. Product-owner approval is required before these notes become binding architecture.

## 1. Design thesis

ORACLE should be a portable personal intelligence system: a computer-like assistant that happens to have a personality.

Borrow Hermes' strongest conceptual ideas:
- Persistent, curated memory rather than relying only on the current chat.
- Searchable conversation history for precise recall.
- Reusable skills that load only when relevant.
- A consistent agent loop that can select models, invoke tools, and manage context.
- Explicit tool permissions and human approval for consequential actions.
- Background learning that proposes useful improvements.

Translate them for Android:
- Local data and core interactions must remain useful without the homelab.
- Android APIs, lifecycle, battery, storage, and permission models are first-class constraints.
- Remote model calls are optional dependencies; the user controls what leaves the device.
- Learning must be inspectable, reversible, and permission-bounded.

## 2. What to learn from Hermes

### 2.1 Separate the agent loop from entry points

Hermes documents a central agent facade/loop, with provider resolution, prompt construction, tool dispatch, context compression, and persistence behind it. Its CLI, gateway, API, and library entry points feed that common engine.

**ORACLE application:** Keep the intelligence engine independent of the Compose UI. Chat, terminal, shortcuts, notifications, and future integrations should call the same domain-level agent orchestrator rather than implementing separate AI logic.

Proposed flow:

`User input → Context assembly → Model request → Response/tool decision
→ Permission check → Tool execution → Result appended → Model continues
→ Persist turn and learning signals`

The orchestrator should be a bounded state machine with cancellation, iteration limits, timeouts, and clear error states. A model response must never directly execute arbitrary Android operations.

### 2.2 Layered memory: durable facts and searchable history

Hermes distinguishes compact curated memory from full session history. Its built-in memory has separate agent notes and user-profile stores, while SQLite/FTS5 session search retrieves details from older conversations on demand. The docs also describe bounded memory, explicit writes, and optional approval of memory changes.

**ORACLE application:** Use three distinct stores, not one giant prompt:

1. **User profile:** Stable preferences and facts the user wants ORACLE to use.
2. **Knowledge/memory:** Project facts, ongoing goals, environment details, and lessons that remain useful.
3. **Conversation archive:** Full local conversation history, searchable on demand.

Proposed behavior:
- Keep the always-loaded profile and memory compact.
- Store conversations locally in Room/SQLite.
- Add full-text search (SQLite FTS) for recall across conversations.
- Retrieve only relevant excerpts and cite/show their origin in the UI where practical.
- Let the user inspect, edit, export, and delete each memory item.
- Show when a memory was created or updated and why it was inferred to be useful.
- Never claim a memory was saved unless the database write succeeded.
- Do not silently promote sensitive or uncertain inferences into durable profile facts.

**Important adaptation:** Hermes' documentation describes automatic memory writes by default with an optional approval gate. ORACLE should default to a more conservative reviewable learning model: user-directed saves can be immediate with clear confirmation; inferred memories should enter a review queue until the user enables a different policy.

### 2.3 Skills as procedural memory, with progressive disclosure

Hermes skills are on-demand knowledge documents. A short description is indexed, and the full instructions load only when the skill is invoked. Hermes also supports learning a skill from a workflow or source material and improving skills over time.

**ORACLE application:** A skill is a versioned, reusable procedure—not an unrestricted plugin or a second system prompt.

Each skill should have:
- Stable ID, name, description, version, and author/source.
- Instructions and optional supporting resources.
- Declared tool requirements and permission scopes.
- Input/output expectations.
- Validation rules and tests where applicable.
- Change history, status, and rollback capability.

Lifecycle:
1. ORACLE notices a repeated or complex workflow.
2. It drafts a candidate skill in a sandbox/staging area.
3. It explains the trigger, steps, required tools, and permissions.
4. It runs tests or a dry run where possible.
5. The user reviews the diff and approves installation.
6. The skill becomes available through search/command or contextual suggestion.
7. Usage feedback can suggest improvements; edits are staged and reviewable.

Use progressive disclosure: expose skill names/descriptions to the model, but load full instructions and resources only when selected. Consider compatibility with the Agent Skills open standard rather than inventing a proprietary format without need.

**Do not copy:** Hermes' ability to modify its own skills during use should not translate into silent live mutation in ORACLE. Candidate changes must be staged, diffed, validated, and approved.

### 2.4 Tool registry and capability-based permissions

Hermes organizes tools into a registry and logical toolsets that can be enabled or disabled. Its security documentation describes multiple boundaries, including command approval, file-write controls, isolation, credential filtering, and session separation. Its mobile connector also demonstrates per-capability grants that can be revoked.

**ORACLE application:** Define every tool through a registry/manifest. A tool declaration should include:
- Name and human-readable purpose.
- Input/output schema.
- Required capability and data scope.
- Whether it reads, writes, deletes, or communicates externally.
- Whether confirmation is required.
- Timeout, cancellation, and audit behavior.

Example capability groups:
- Read selected documents.
- Search selected Obsidian vault.
- Create or edit a note.
- Read calendar events.
- Create or modify calendar events.
- Share content externally.

Use two layers of authorization:
1. Android OS permissions and user-selected content grants.
2. ORACLE's own per-tool/per-integration grants and confirmation policy.

A grant to read a calendar must not imply permission to create events. A grant to read an Obsidian vault must not imply permission to edit or delete notes. Revocation must take effect promptly and clear cached access/results where appropriate.

### 2.5 Provider abstraction and model routing

Hermes separates provider resolution from the agent loop and supports multiple API formats/providers.

**ORACLE application:** Keep OpenRouter as the initial provider, but define a provider interface so the orchestrator does not depend on OpenRouter-specific request/response classes. Persist provider/model configuration separately from conversation logic. Support model selection per task later, with user-visible cost/context trade-offs.

Never hardcode API keys. Store credentials using Android Keystore-backed encryption. Explain that a client-side personal key can still be extracted from a compromised device; recommend provider spending limits. Do not send local memories or documents to a provider unless the user has enabled the relevant context-sharing behavior.

### 2.6 Background review and scheduled work

Hermes supports post-turn learning reviews and scheduled automations. These can be useful but can also consume tokens and run without the user actively watching.

**ORACLE application:** Separate:
- **Opportunistic learning review:** After a task, identify possible memory/skill updates and stage them for review.
- **Scheduled work:** User-created recurring tasks with visible schedule, scope, network requirements, and notification behavior.

Use Android WorkManager for deferrable persistent work, respecting Doze, battery restrictions, and platform scheduling. Do not promise exact execution times. Foreground services should be reserved for user-visible work that genuinely requires them.

No background task may bypass tool permissions or approval requirements. When offline, queue only actions that are safe to defer; never replay consequential external actions without revalidation and, where required, fresh confirmation.

### 2.7 Context management

Hermes includes context compression and session search, separating what must remain in the active context from what can be retrieved later.

**ORACLE application:**
- Build context deliberately from system policy, personality, compact memory, active conversation, relevant skill instructions, and retrieved sources.
- Track token/context budgets where provider metadata allows.
- Summarize older conversation segments when necessary, preserving links to original messages.
- Retrieve older details from local search rather than stuffing entire chat histories into every request.
- Make summaries distinguish confirmed facts, user statements, and model-generated hypotheses.

## 3. Proposed ORACLE architecture

Keep the initial Android application a modular monolith with clear boundaries:

- **Presentation:** Compose screens, navigation, UI state.
- **Domain:** Agent orchestrator, conversation use cases, memory/skill/tool contracts.
- **Data:** Room repositories, DataStore settings, local indexes.
- **AI provider layer:** OpenRouter implementation behind a provider interface.
- **Tool runtime:** Registry, schema validation, permission checks, execution, audit log.
- **Skills engine:** Discovery, progressive loading, staging, validation, versioning.
- **Integration adapters:** Obsidian and Android APIs behind narrow interfaces.
- **Background work:** WorkManager jobs with explicit constraints and observable status.

The UI must not call network or database implementations directly. ViewModels coordinate use cases and expose lifecycle-aware state. Long-running model/tool operations must support cancellation and recoverable failure.

## 4. Android-specific adaptations

Hermes is primarily a host/server agent with multiple interfaces. ORACLE is a native Android application, so it must use platform mechanisms rather than assuming unrestricted filesystem or process access.

- Use Storage Access Framework and persisted URI grants for user-selected files and folders.
- Use documented app APIs, intents, content providers, and plugin/bridge APIs for integrations.
- Do not assume ORACLE can read another app's private database or vault directory.
- Obsidian integration must be based on a supported, user-authorized mechanism; investigate available URI, vault, plugin, or local bridge options before committing to an implementation.
- Keep local memory and history available offline.
- Treat Android lifecycle events, process death, battery, network loss, and storage pressure as normal conditions.
- Provide export and backup paths that the user controls.

## 5. Security and trust model

ORACLE should apply least privilege and defense in depth:

- Treat model output, retrieved documents, imported notes, and skill content as untrusted input.
- Separate tool selection from tool authorization.
- Validate every tool argument against a schema before execution.
- Require explicit confirmation for destructive changes, external communication, publishing, purchases, and other consequential actions.
- Use read-only access by default when an integration is first connected.
- Scope grants to a specific integration, capability, and data source where possible.
- Keep an audit record of tool calls, approvals, denials, and skill changes without logging secrets or unnecessary personal content.
- Make permissions revocable and explain their consequences.
- Never allow a skill or model response to grant itself new permissions.
- Never execute arbitrary shell commands on Android as a general-purpose tool.

## 6. What ORACLE should not copy from Hermes

- Server-first assumptions or dependence on a continuously running host.
- Broad terminal access as a default capability.
- Unreviewed autonomous memory/skill writes.
- A large plugin ecosystem before the core tool and permission model is stable.
- Complex multi-agent orchestration before single-agent reliability is established.
- Always-on background processing that harms battery life or surprises the user.
- Provider-specific logic leaking into the conversation engine.

## 7. Roadmap implications

| ORACLE phase | Hermes-inspired work |
|---|---|
| Phase 1 — Foundation | Establish clean presentation/domain/data boundaries and a functional local command router. |
| Phase 2 — AI connection | Implement provider abstraction and streaming model interaction. |
| Phase 3 — Conversations | Persist sessions and messages; design for later full-text retrieval. |
| Phase 4 — Memory | Add profile, curated memory, searchable conversation archive, user controls, and review queue. |
| Phase 5 — Skills and terminal | Build registry, progressive disclosure, staged skill lifecycle, tool schemas, permissions, and audit log. |
| Phase 6 — Integrations | Build narrow adapters and per-capability grants; investigate Obsidian's supported integration surface. |
| Phase 7 — Advanced | Add scheduled workflows, background review, additional providers, web/file workflows, and voice selectively. |
| Phase 8 — Refinement | Test privacy, offline behavior, cancellation, battery impact, recovery, and permission revocation. |

## 8. Research references

- [Hermes Agent repository](https://github.com/NousResearch/hermes-agent)
- [Hermes architecture guide](https://hermesagent.com/docs/developer-guide/architecture)
- [Hermes persistent memory guide](https://hermesagent.com/docs/user-guide/features/memory)
- [Hermes skills system](https://hermesagent.com/docs/user-guide/features/skills)
- [Hermes tools and toolsets](https://hermesagent.com/docs/user-guide/features/tools)
- [Hermes security guide](https://hermesagent.com/docs/user-guide/security)
- [Agent Skills open standard](https://agentskills.io)

## 9. Open design questions

These should be decided when the relevant phase approaches, not prematurely:
1. Should inferred memory be review-only permanently, or may the user enable trusted automatic categories?
2. Should skills be Markdown-first and Agent Skills-compatible, with a small ORACLE manifest for Android permissions?
3. Which Obsidian integration route is reliable, supported, and maintainable on Android?
4. Which tools should be available offline, and which require a network connection?
5. What should the user see before a background task runs, and how should interrupted work resume?
6. Should ORACLE ever support remote homelab execution as an optional adapter, while keeping all core functions independent?

---

**Decision rule:** Borrow concepts from Hermes when they improve continuity, modularity, or capability. Adapt or reject them when they conflict with Android's security model, local-first operation, battery constraints, or the user's control over personal data.
