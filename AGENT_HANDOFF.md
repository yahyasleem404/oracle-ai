# ORACLE — Active Agent Handoff

This file contains the current assignment only. The technical lead replaces the active assignment when work changes. Historical reports and decisions should be linked, not accumulated here.

## Current assignment

**Assignment ID:** ORACLE-P1-REVIEW-01  
**Milestone:** Phase 1 specification readiness  
**Coordinator:** ChatGPT  
**Implementation status:** Not authorized; no implementation branch should be created.

### Hermes — independent technical review
- **Objective:** Review `docs/phase-1-technical-blueprint.md` for architecture soundness, Android/Gradle/CI assumptions, local-first guarantees, lifecycle/state restoration, and security boundaries.
- **Scope:** Review and report only. Do not edit files, create branches, or implement.
- **Required output:** Verdict (ready / ready with changes / not ready); findings ranked blocker/high/medium/low; evidence/scenario; proposed correction; disagreements and trade-offs.
- **Constraints:** Compare with README.md, AGENTS.md, research dossier, and implementation plan. Distinguish verified defects from assumptions and preferences.

### Meta Muse — UX research
- **Objective:** Recommend an implementation-ready interaction direction for Home, Core, Terminal, and Systems.
- **Scope:** Research and recommendations only. No repository code or document edits.
- **Required output:** Navigation pattern and rationale; screen-by-screen interaction model; essential design tokens/components; accessibility/usability risks; must-have decisions versus optional polish.
- **Constraints:** Respect the local-first Phase 1 scope. Do not propose fake controls or imply future AI/memory/integration features are active.

### Claude Free — optional focused review
- **Objective:** If available, challenge one bounded technical/security assumption in the Phase 1 blueprint.
- **Scope:** A short review of terminal command safety and/or state restoration; do not request a full-repository review.
- **Required output:** Concrete edge cases, evidence, severity, and proposed mitigation.
- **Constraints:** Optional; never delay the review cycle or implementation schedule due to quota.

### ChatGPT — reconciliation
- **Objective:** Reconcile reports, identify contradictions/missing requirements/unnecessary complexity, update blueprint and decision log, and prepare the owner approval checkpoint.
- **Scope:** Documentation and coordination only until owner approval.
- **Required output:** Final reconciled Phase 1 specification, decision rationale, prioritized task breakdown, acceptance checklist, and OpenCode handoff.

## Return protocol

Each agent returns its report to the project owner, who brings it to the ORACLE command-centre conversation. Include the exact document/commit reviewed where possible. Do not report a task as complete merely because an agent was assigned.

## Next handoff gate

OpenCode receives an implementation assignment only after the project owner explicitly approves the reconciled Phase 1 scope. That assignment must identify the approved blueprint revision, feature branch, first bounded task, allowed files, and acceptance evidence.
