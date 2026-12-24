# ORACLE — Project Status

**Last updated:** 2026-12-24  
**Project owner:** Repository owner  
**Coordination lead:** ChatGPT  
**Primary implementation agent:** OpenCode  
**Primary branch:** `main`

## Current state

- **Overall status:** Phase 1 implementation underway; Android foundation, design system, adaptive navigation, screen skeletons, and local terminal engine are accepted.
- **Current phase:** Phase 1 — Foundation.
- **Implementation authorization:** Phase 1 scope approved; P1-IMPL-06 accepted after independent review, successful CI, and physical-device testing. P1-IMPL-07 and the P1-IMPL-08 correction are implemented and CI-verified; owner acceptance is pending confirmation that the new APK preserves Core drafts through rotation.
- **Active implementation branch:** `feature/oracle-phase-1-foundation`.
- **Current implementation task:** P1-IMPL-08 implementation is complete and independently source/CI-verified; owner device confirmation is pending. Next planned work is P1-IMPL-09 independent implementation review.
- **Current blocker:** Core composer draft is lost on device rotation in the P1-IMPL-07 APK. P1-IMPL-07 implementation commit `d0bdc4f17cba345385855ea4f05a04b1abd5b52d` passed CI run [#51570879727](https://github.com/yahyasleem404/oracle-ai/actions/runs/51570879727); artifact [#17762635072](https://github.com/yahyasleem404/oracle-ai/actions/runs/51570879727/artifacts/17762635072) was verified and installed by the owner. The owner reported all tested behavior good except Core draft restoration on rotation. P1-IMPL-08 commit `5d4e8a49c471e3b264e7c01a6160f370c4d98439` replaces the two adaptive NavHost call sites with one stable call site in `OracleAppShell.kt`. Independent compare confirmed exactly one commit and one changed file. CI run [#51578652629](https://github.com/yahyasleem404/oracle-ai/actions/runs/51578652629) succeeded for the exact SHA; artifact [#17764108600](https://github.com/yahyasleem404/oracle-ai/actions/runs/51578652629/artifacts/17764108600) was verified (9,570,313 bytes). OpenCode reports 36 JVM tests passing and lint passing with 18 warnings. No production UI rotation test or emulator reproduction was available. Owner must install the new artifact and confirm a multiline Core draft survives rotations across compact/wide window classes. P1-IMPL-07 and P1-IMPL-08 remain IN REVIEW pending owner device acceptance. P1-IMPL-06 remains accepted at `c5ff984b50a93eda4111c4e7bc40fad23d3d27e5`. P1-IMPL-05's helper-only JVM testing limitation remains a verification gap. The feature branch remains unmerged.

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
| Local terminal engine (P1-IMPL-06) | Complete; four review findings resolved, source independently reviewed, 36 tests reported passing, CI/artifact verified, owner accepted on-device | OpenCode; ChatGPT; project owner |
| Lifecycle/keyboard/responsive/accessibility polish (P1-IMPL-07) | Implemented and CI-verified; owner device review passed except Core draft lost on rotation; remains in review pending bundled fix | OpenCode; ChatGPT; project owner |

## Next action

Next: obtain owner device verification of the P1-IMPL-08 APK, especially multiline Core draft retention through compact↔wide rotation. Then perform P1-IMPL-09 independent read-only implementation review and resolve any findings through a separately authorized bounded task. P1-IMPL-07/08 remain in review until owner acceptance. The feature branch remains unmerged. Do not begin Phase 2, merge, or release without explicit owner approval.

## Distribution direction

ORACLE is intended to be open-source and distributed through the official F-Droid repository (D-017). Prefer FOSS-compatible dependencies and avoid proprietary tracking. The specific open-source license remains undecided and requires owner approval before public release.

## Update discipline

After every meaningful milestone, the technical lead updates this file and the relevant task/handoff/decision records. Report only verified branch names, commits, test results, builds, and review completion. Include links to evidence where possible.
