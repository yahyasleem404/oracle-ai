# ORACLE — Project Status

**Last updated:** 2026-12-23  
**Project owner:** Repository owner  
**Coordination lead:** ChatGPT  
**Primary implementation agent:** OpenCode  
**Primary branch:** `main`

## Current state

- **Overall status:** Phase 1 implementation underway; Android foundation, design system, and adaptive navigation are accepted.
- **Current phase:** Phase 1 — Foundation.
- **Implementation authorization:** Phase 1 scope approved; P1-IMPL-05 screen skeletons assigned to OpenCode.
- **Active implementation branch:** `feature/oracle-phase-1-foundation`.
- **Active implementation task:** P1-IMPL-05 — Home, Core, Terminal, and Systems screen skeletons.
- **Current blocker:** None. P1-IMPL-04 passed implementation review, CI verification, and owner device acceptance. The feature branch remains unmerged.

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

If documents conflict, do not silently choose. Identify the conflict and ask the technical lead; owner approval governs product and consequential architecture/security decisions.

## Phase 1 status

| Workstream | Status | Owner |
|---|---|---|
| Product and architecture baseline | Documented | ChatGPT |
| Phase 1 technical blueprint | Reconciled and approved for Phase 1 scope | ChatGPT; project owner |
| Independent technical review | Hermes report received and reconciled; Claude optional, not a gate | Hermes; ChatGPT |
| UX recommendation | Meta Muse report received and reconciled | Meta Muse; ChatGPT |
| Repository reconnaissance | Complete | OpenCode; ChatGPT |
| Android foundation (P1-IMPL-02) | Complete; CI and physical installation/launch verified | OpenCode; project owner |
| Green-on-black design foundation (P1-IMPL-03) | Complete; CI and visual device review accepted | OpenCode; project owner |
| Adaptive navigation shell (P1-IMPL-04) | Complete; 15 unit tests pass, CI succeeds, owner reports device test “so far so good” | OpenCode; ChatGPT; project owner |
| Screen skeletons (P1-IMPL-05) | In progress | OpenCode |

## Next action

OpenCode is assigned P1-IMPL-05 on `feature/oracle-phase-1-foundation`, continuing from navigation commit [`b8e28f5`](https://github.com/yahyasleem404/oracle-ai/commit/b8e28f5db1c1ec7c8772f40180730e05930c5701). Implement the four Phase 1 screen layouts according to sections 4–5 of the technical blueprint. Keep the terminal engine, AI connectivity, persistence, integrations, and later-phase capabilities out of scope. Do not merge or release without explicit owner approval.

## Distribution direction

ORACLE is intended to be open-source and distributed through the official F-Droid repository (D-017). Prefer FOSS-compatible dependencies and avoid proprietary tracking. The specific open-source license remains undecided and requires owner approval before public release.

## Update discipline

After every meaningful milestone, the technical lead updates this file and the relevant task/handoff/decision records. Report only verified branch names, commits, test results, builds, and review completion. Include links to evidence where possible.
