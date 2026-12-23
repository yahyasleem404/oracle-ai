# ORACLE — Project Status

**Last updated:** 2026-12-23  
**Project owner:** Repository owner  
**Coordination lead:** ChatGPT  
**Primary implementation agent:** OpenCode  
**Primary branch:** `main`

## Current state

- **Overall status:** Planning and Phase 1 specification review.
- **Current phase:** Phase 1 — Foundation.
- **Implementation authorization:** Not granted.
- **Active implementation branch:** None confirmed.
- **Active implementation task:** None.
- **Current blocker:** Reconcile independent architecture and UX reviews, then obtain owner approval of the final Phase 1 scope.

The repository documentation describes intended functionality. Do not treat planned capabilities as implemented.

## Current source of truth

Read these in order when beginning substantial work:

1. [README.md](README.md) — product vision, principles, architecture direction, roadmap.
2. [AGENTS.md](AGENTS.md) — operating rules, agent roles, permissions, handoff requirements.
3. [PROJECT_STATUS.md](PROJECT_STATUS.md) — current project state and next action.
4. [DECISIONS.md](DECISIONS.md) — approved decisions and rationale.
5. [TASKS.md](TASKS.md) — prioritized work and ownership.
6. [AGENT_HANDOFF.md](AGENT_HANDOFF.md) — current active assignment.
7. Relevant phase blueprint and research documents.

If documents conflict, do not silently choose. Identify the conflict and ask the technical lead; owner approval governs product and consequential architecture decisions.

## Phase 1 status

| Workstream | Status | Owner |
|---|---|---|
| Product and architecture baseline | Documented | ChatGPT |
| Phase 1 technical blueprint | Draft prepared; awaiting review reconciliation and owner approval | ChatGPT |
| Independent technical review | Awaiting reports | Hermes; Claude Free optional |
| UX recommendation | Awaiting report | Meta Muse |
| Implementation | Not started; not authorized | OpenCode after approval |
| Physical-device verification | Pending implementation | Project owner |

## Next action

Collect Hermes' technical review and Meta Muse's UX recommendation. Request a narrowly scoped Claude Free second opinion only if available and useful. ChatGPT reconciles findings, updates the blueprint and decision log, and presents the final Phase 1 scope for owner approval.

## Update discipline

After every meaningful milestone, the technical lead updates this file and the relevant task/handoff/decision records. Report only verified branch names, commits, test results, builds, and review completion. Include links to evidence where possible.
