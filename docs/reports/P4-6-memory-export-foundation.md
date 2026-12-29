# P4.6 — Memory export

## Acceptance status

P4.6 is implemented and CI-verified on the Phase 4 branch.

- Versioned JSON export format (`oracle-memory-export`, version 1).
- Exports every memory record, not only the visible review list.
- Preserves status, category, origin, creation/update/approval timestamps, and optional source conversation/message IDs.
- Escapes JSON quotes, backslashes, and control characters.
- Android Storage Access Framework document picker writes the export as a user-selected JSON file.
- Export does not mutate stored memory.
- Repository coverage verifies export retrieval beyond the 100-record UI review limit and deletion persistence.

## Verification

The full Android CI workflow passed on December 29, 2026:
- Unit tests
- Android lint
- Debug APK assembly
- Debug APK artifact upload

See [CI run #79](https://github.com/yahyasleem404/oracle-ai/actions/runs/52573669449).

P4.6 is closed. Phase 4 acceptance and migration verification are tracked separately in P4.7.
