# ORACLE — Project Status

**Last updated:** 2026-12-23  
**Project owner:** Repository owner  
**Coordination lead:** ChatGPT  
**Primary implementation agent:** OpenCode  
**Primary branch:** `main`

## Current state

- **Overall status:** Phase 1 implementation underway; Android foundation, design system, adaptive navigation, and screen skeletons are accepted.
- **Current phase:** Phase 1 — Foundation.
- **Implementation authorization:** Phase 1 scope approved; P1-IMPL-05 accepted by the owner; P1-IMPL-06 local terminal engine has been submitted and is IN REVIEW.
- **Active implementation branch:** `feature/oracle-phase-1-foundation`.
- **Current implementation task:** P1-IMPL-06 — review submitted local terminal parser, registry, handlers, bounded transcript, and terminal UI.
- **Current blocker:** P1-IMPL-06 review findings remain open: status terminology calls the app interpreter a “local shell”; transcript-bound test does not test actual engine accumulation; handler catches `Throwable`; saved transcript can exceed Android saved-state/Binder budget at configured maximum. P1-IMPL-05 is owner-accepted at `e5d3e0dcdec0938ebc678346ad25bbbc46d7dcab`; CI run [#51430508621](https://github.com/yahyasleem404/oracle-ai/actions/runs/51430508621) passed and artifact [#17705140474](https://github.com/yahyasleem404/oracle-ai/actions/runs/51430508621/artifacts/17705140474) is available. The owner accepted the disclosed limitation that screen-skeleton JVM tests primarily exercise helper/policy objects rather than production Compose/NavController behavior; retain this as a verification gap for P1-IMPL-07/08. P1-IMPL-06 submission commit `82f1009d6d87db89027833b9692322c1bec35f80` is on the feature branch; CI run [#51439498829](https://github.com/yahyasleem404/oracle-ai/actions/runs/51439498829) passed and artifact [#17708275702](https://github.com/yahyasleem404/oracle-ai/actions/runs/51439498829/artifacts/17708275702) is available. The feature branch remains unmerged.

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
| Screen skeletons (P1-IMPL-05) | Complete; CI passed and owner accepted on-device | OpenCode; project owner |

## Next action

Resolve the P1-IMPL-06 review findings on `feature/oracle-phase-1-foundation`, rerun tests/build/CI, and return an updated report. Do not begin P1-IMPL-07 until this review and owner acceptance are complete. No shell/process execution, arbitrary file access, model-generated command execution, or speculative plugin framework. Do not merge or release without explicit owner approval.

## Distribution direction

ORACLE is intended to be open-source and distributed through the official F-Droid repository (D-017). Prefer FOSS-compatible dependencies and avoid proprietary tracking. The specific open-source license remains undecided and requires owner approval before public release.

## Update discipline

After every meaningful milestone, the technical lead updates this file and the relevant task/handoff/decision records. Report only verified branch names, commits, test results, builds, and review completion. Include links to evidence where possible.
