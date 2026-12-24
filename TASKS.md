# ORACLE — Task Board

**Rule:** One active implementation task and one primary implementer at a time. Review and research tasks may run in parallel when they do not edit the same files.

Statuses: `QUEUED`, `IN PROGRESS`, `BLOCKED`, `IN REVIEW`, `DONE`, `CANCELLED`.

## Current milestone — Phase 1 implementation

| Priority | ID | Task | Owner | Status | Exit condition |
|---|---|---|---|---|---|
| P0 | P1-SPEC-01 | Review Phase 1 architecture, build assumptions, and local-first constraints | Hermes | DONE | Written technical review received and reconciled |
| P0 | P1-UX-01 | Recommend navigation and screen interaction direction | Meta Muse | DONE | UX review received and reconciled |
| P1 | P1-SEC-01 | Focused second opinion on one high-risk Phase 1 boundary, if quota permits | Claude Free | OPTIONAL / NOT SCHEDULED | May be requested if available; not a gate |
| P0 | P1-SPEC-02 | Reconcile reviews; resolve contradictions and update blueprint/decision log | ChatGPT | DONE | Reconciled documents committed to main and fetched back for verification |
| P0 | P1-APPROVAL-01 | Approve final Phase 1 scope | Project owner | DONE | Explicit approval given in ORACLE command-centre conversation, 2026-12-23 |

## Phase 1 implementation — P1-IMPL-07/08 owner-accepted; independent review next

Phase 1 scope is approved. P1-IMPL-01 is complete. The report was reviewed; its claims that coordination files were missing were based on an older repository snapshot and were verified as false against current `main`. P1-IMPL-02 is complete: CI tests and debug APK assembly passed, artifact upload was verified, and the owner confirmed successful installation and launch on a physical Android phone. P1-IMPL-03 is complete: the owner installed the design-foundation APK, visually reviewed it, and confirmed the technical-details disclosure was intentionally expanded by tapping it. P1-IMPL-04 is complete and owner-accepted: commit `b8e28f5db1c1ec7c8772f40180730e05930c5701` adds the adaptive four-destination navigation shell; CI run [#51417896447](https://github.com/yahyasleem404/oracle-ai/actions/runs/51417896447) passed and the owner confirmed the app was working on-device. The feature branch remains unmerged. P1-IMPL-05 was implemented in commits `16b520a9cac1230f6f8dc8fa53999bb495154e96` and `e5d3e0dcdec0938ebc678346ad25bbbc46d7dcab`; CI run [#51430508621](https://github.com/yahyasleem404/oracle-ai/actions/runs/51430508621) passed and uploaded artifact [#17705140474](https://github.com/yahyasleem404/oracle-ai/actions/runs/51430508621/artifacts/17705140474). The owner has now accepted the four screens after device review. The disclosed helper-only JVM test limitation is accepted for this screen-skeleton milestone; deeper Compose/NavController behavior coverage remains part of later verification. P1-IMPL-05 is DONE. P1-IMPL-06 is now DONE: the revised implementation commit `c5ff984b50a93eda4111c4e7bc40fad23d3d27e5` resolved all four independent review findings; source/diff and CI were independently verified; CI run [#51557970867](https://github.com/yahyasleem404/oracle-ai/actions/runs/51557970867) passed and artifact [#17755837706](https://github.com/yahyasleem404/oracle-ai/actions/runs/51557970867/artifacts/17755837706) was verified; the owner confirmed device acceptance on 2026-12-24. The feature branch remains unmerged. The owner confirmed `com.yahyasleem.oracle` as both application ID and Kotlin namespace. P1-IMPL-07 was implemented at `d0bdc4f17cba345385855ea4f05a04b1abd5b52d`; CI run [#51570879727](https://github.com/yahyasleem404/oracle-ai/actions/runs/51570879727) succeeded and artifact [#17762635072](https://github.com/yahyasleem404/oracle-ai/actions/runs/51570879727/artifacts/17762635072) was verified. The owner installed and tested the APK: all reported checks passed except the Core draft was lost on rotation. P1-IMPL-07's device review identified Core draft loss on rotation. P1-IMPL-08 addressed the suspected adaptive-host composition-identity cause in commit `5d4e8a49c471e3b264e7c01a6160f370c4d98439`; independent source/diff review confirmed one stable NavHost call site and exactly one changed file. CI run [#51578652629](https://github.com/yahyasleem404/oracle-ai/actions/runs/51578652629) succeeded for that exact SHA and uploaded artifact [#17764108600](https://github.com/yahyasleem404/oracle-ai/actions/runs/51578652629/artifacts/17764108600) (9,570,313 bytes). OpenCode reports 36 passing JVM tests and lint success with 18 warnings. No production rotation test or emulator reproduction was available. The owner installed and tested artifact [#17764108600](https://github.com/yahyasleem404/oracle-ai/actions/runs/51578652629/artifacts/17764108600) on 2026-12-24 and confirmed “Good to go,” accepting the Core draft rotation fix and consolidated lifecycle/accessibility pass. P1-IMPL-07 and P1-IMPL-08 are DONE and owner-accepted. Their automated-test limitation remains explicit: the 36 tests are JVM tests and do not constitute production Compose/NavController rotation tests; physical-device acceptance supplies the missing owner-level check. The feature branch remains unmerged.

| Priority | ID | Task | Owner | Status | Exit condition |
|---|---|---|---|---|---|
| P0 | P1-IMPL-01 | Repository reconnaissance: Gradle, SDK, app identity, existing code, CI | OpenCode | DONE | Report reviewed; greenfield Android baseline confirmed against current `main` |
| P0 | P1-IMPL-02 | Bootstrap Android/Gradle project, minimal launchable app, and reproducible CI debug build | OpenCode | DONE | CI tests/build/artifact verified; owner confirmed physical-device installation and launch |
| P0 | P1-IMPL-03 | Green-on-black design foundation and app theme | OpenCode | DONE | Reusable tokens/primitives implemented and applied to the existing launch screen; tests/build pass |
| P0 | P1-IMPL-04 | Four-destination navigation shell and state restoration | OpenCode | DONE | Navigation/restoration tests and CI pass; owner device acceptance received |
| P0 | P1-IMPL-05 | Home, Core, Terminal, Systems screen skeletons | OpenCode | DONE | Owner device acceptance received; helper-only JVM test limitation explicitly accepted and retained as a later verification gap |
| P0 | P1-IMPL-06 | Local terminal parser, registry, handlers, bounded transcript | OpenCode | DONE | Four review findings resolved; source, tests, CI, artifact, and owner device acceptance verified |
| P1 | P1-IMPL-07 | Lifecycle, keyboard, responsive layout, accessibility polish | OpenCode | DONE | Owner accepted the consolidated lifecycle/accessibility behavior after device verification of the rotation fix |
| P0 | P1-IMPL-08 | Core draft restoration fix and consolidated Phase 1 verification | OpenCode | DONE | Stable NavHost fix independently source/CI-verified; owner confirmed multiline draft rotation behavior on-device |
| P0 | P1-IMPL-09 | Independent read-only review of the complete Phase 1 feature branch | Hermes; Claude Free optional | QUEUED | Findings documented; any required fixes separately authorized and completed by OpenCode or explicitly accepted by owner |
| P0 | P1-IMPL-10 | Physical-device acceptance and merge decision | Project owner | QUEUED | Owner confirms acceptance and explicitly authorizes merge |

## Task rules

Every implementation task must specify objective, context, scope, exclusions, files/components likely affected, dependencies, acceptance criteria, branch, and required report. Split work when a task cannot be reviewed or verified independently.

The task board is a status summary, not permission. A task marked queued or in progress does not override the owner's approval requirements.

Update statuses only when supported by a report or repository evidence. Include issue/PR links when tasks are tracked in GitHub Issues.
