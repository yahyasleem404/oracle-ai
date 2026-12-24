# ORACLE — Active Agent Handoff

## Current state

**Last implementation task:** ORACLE-P1-IMPL-08  
**Implementation commit:** `5d4e8a49c471e3b264e7c01a6160f370c4d98439`  
**Parent:** `d0bdc4f17cba345385855ea4f05a04b1abd5b52d`  
**Branch:** `feature/oracle-phase-1-foundation`  
**Implementation status:** IN REVIEW — source and CI independently verified; owner device acceptance pending.  
**CI:** [Run #51578652629](https://github.com/yahyasleem404/oracle-ai/actions/runs/51578652629) succeeded for the exact commit.  
**Artifact:** [#17764108600](https://github.com/yahyasleem404/oracle-ai/actions/runs/51578652629/artifacts/17764108600), 9,570,313 bytes.

## P1-IMPL-08 summary

The owner reported that the Core composer draft was lost on rotation. The diagnosed structural cause was two separate `OracleNavHost` composition call sites in the compact and wide branches of `OracleAppShell`. P1-IMPL-08 changed only that file: one stable NavHost call site now remains while the bottom bar and navigation rail adapt around it.

Independent review confirmed:
- The feature branch is exactly one commit ahead of the P1-IMPL-07 starting commit.
- The commit changes exactly `OracleAppShell.kt`.
- The single NavHost call site remains stable across the compact/wide branch switch.
- CI run #51578652629 completed successfully; unit-test, APK assembly, and artifact-upload steps all passed.
- The artifact is tied to the exact commit SHA.

OpenCode reports 36 passing JVM tests and lint success with 18 warnings. No production Compose/NavController rotation test or emulator reproduction was available. Do not claim automated proof of the rotation fix.

## Immediate owner verification gate

The owner should install artifact #17764108600 and verify:
1. Enter a non-empty multiline draft in Core.
2. Rotate portrait → landscape and landscape → portrait, including transitions across compact/wide window classes.
3. Confirm the draft remains intact and editable.
4. Navigate away and back; confirm draft behavior remains correct.
5. Confirm adaptive bottom navigation/rail and selected destination remain correct.
6. Recheck keyboard/IME and accessibility behavior.

Until the owner confirms the rotation test, P1-IMPL-07 and P1-IMPL-08 remain IN REVIEW. Do not mark either DONE.

## Next planned milestone

**P1-IMPL-09 — independent implementation review and fixes.**

After owner verification, arrange a read-only review of the complete Phase 1 feature branch against `main`, focusing on architecture, lifecycle/state restoration, navigation, terminal safety, accessibility, tests, and F-Droid/FOSS constraints. Hermes is the planned primary reviewer; Claude Free is optional and not a gate. Any review findings requiring edits must be handled by OpenCode in a bounded follow-up task. Do not have reviewers edit the branch.

## Read first

1. `AGENTS.md`
2. `PROJECT_STATUS.md`
3. `DECISIONS.md`
4. `TASKS.md`
5. `docs/phase-1-technical-blueprint.md`
6. `README.md`

No Phase 2 work, merge, or release is authorized. Owner approval remains mandatory.
