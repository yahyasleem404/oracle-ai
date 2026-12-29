# P4.7 — Phase 4 acceptance and migration verification

## Scope

P4.7 closes Phase 4 with regression coverage and a documented acceptance record. It does not merge the feature branch.

## Acceptance checklist

- [x] Memory records are approval-gated; pending and rejected records are excluded from retrieval.
- [x] Pending records can be edited; approved/rejected transitions are restricted to pending records.
- [x] Approved memory is supplied to chat as bounded reference context, not as instructions.
- [x] Conversation history search is implemented and covered by ViewModel tests.
- [x] Memory provenance is visible in Systems.
- [x] JSON export includes all statuses and provenance, including records beyond the UI list limit.
- [x] Export is available through Android's document picker.
- [x] Deletion is persisted and reflected by repository observation.
- [ ] Room 2→3 migration preserves existing conversation and message data while creating the memory table.
- [ ] Final CI run passes tests, lint, and debug APK assembly.

## Migration verification

A dedicated Robolectric migration test creates a version-2 database with existing conversation and message rows, opens it using the registered 2→3 migration, and verifies that the history remains intact and the new memory store is empty.

## Final verification

To be completed after the migration test and final CI run pass.

## Scope boundary

This acceptance covers the local memory subsystem and its integration with chat. Automatic memory extraction, cloud sync, and cross-device synchronization are not included. No merge to the default branch is authorized by this report.
