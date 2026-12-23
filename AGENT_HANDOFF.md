# ORACLE — Active Agent Handoff

This file contains the current assignment only. The technical lead replaces the active assignment when work changes. Historical reports and decisions should be linked, not accumulated here.

## Current assignment

**Assignment ID:** ORACLE-P1-IMPL-01  
**Milestone:** Phase 1 foundation — repository reconnaissance  
**Coordinator:** ChatGPT  
**Primary agent:** OpenCode  
**Authorization:** The project owner explicitly approved the Phase 1 scope on 2026-12-23. This assignment is strictly read-only reconnaissance.

### OpenCode — P1-IMPL-01

**Objective:** Inspect the current main branch and report the repository's actual Android/build baseline so the first implementation task can be scoped safely.

**Read first:**
1. AGENTS.md
2. PROJECT_STATUS.md
3. DECISIONS.md
4. TASKS.md
5. docs/phase-1-technical-blueprint.md
6. README.md

**Inspect and report:**
- Current branch, HEAD commit, working-tree state, and repository top-level structure.
- Whether an Android/Gradle project already exists.
- Gradle wrapper version and wrapper files.
- Android Gradle Plugin, Kotlin, Compose BOM/compiler/plugin versions, and relevant dependency versions.
- minSdk, targetSdk, compileSdk, and Java/JDK toolchain.
- namespace, applicationId, app display name, and existing package structure.
- Existing app source, resources, tests, lint configuration, and build scripts.
- Existing GitHub Actions workflows, build/test jobs, artifact handling, and visible workflow failures.
- Existing architecture or implementation that conflicts with the approved blueprint.
- Build reproducibility or compatibility risks, with exact file paths and line references.
- A recommended minimal sequence of implementation tasks, identifying the smallest safe first code change.

**Hard constraints:**
- READ-ONLY. Do not edit, create, delete, format, or generate repository files.
- Do not create or switch branches.
- Do not change dependencies, Gradle/AGP/Kotlin versions, SDK levels, namespace, or application ID.
- Do not run migrations or implementation work.
- Do not start P1-IMPL-02 or any later task.
- Do not merge, commit, or open a pull request.
- Mark unverifiable facts unknown; do not guess.

**Required report format:**
1. Executive summary and readiness verdict.
2. Verified baseline table (value, evidence path/line, notes).
3. Existing build/CI state.
4. Conflicts or gaps against the approved blueprint.
5. Risks ranked blocker/high/medium/low.
6. Recommended first implementation task and exact likely file scope.
7. Commands/checks inspected or run and outcomes.
8. Explicit confirmation that no files, branches, commits, or dependencies were changed.

Return the report to the project owner for this ORACLE command-centre conversation. Wait for the next assignment.

### ChatGPT — technical lead

Review the reconnaissance report against the blueprint, identify required owner decisions, update PROJECT_STATUS.md and TASKS.md, and prepare one bounded implementation assignment. Do not silently expand scope.

### Project owner — approval gates

The Phase 1 scope is approved. The owner retains approval over consequential architecture/security changes, scope expansion, deviations from the blueprint, merges, and releases. Reconnaissance does not authorize code implementation.
## Return protocol

Each agent returns its report to the project owner, who brings it to the ORACLE command-centre conversation. Include the exact document/commit reviewed where possible. Do not report a task as complete merely because an agent was assigned.

## Next handoff gate

OpenCode receives an implementation assignment only after the project owner explicitly approves the reconciled Phase 1 scope. That assignment must identify the approved blueprint revision, feature branch, first bounded task, allowed files, and acceptance evidence.
