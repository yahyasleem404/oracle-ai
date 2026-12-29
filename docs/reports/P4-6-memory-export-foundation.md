# P4.6 — Memory export foundation

## Implemented
- Added a versioned JSON export formatter for memory records.
- Preserves every memory status, category, origin, creation/update timestamps, approval timestamp, and optional source conversation/message IDs.
- Escapes JSON control characters, quotes, and backslashes.
- Added unit coverage for mixed statuses, provenance, null approval timestamps, and escaped content.

## Remaining acceptance work
- Connect the formatter to an Android document-save/share action.
- Verify export includes the full memory collection, not only the visible UI subset.
- Verify deletion is reflected in persisted storage and disappears from the observed UI state.
- Run the full Android CI workflow and debug APK assembly.

This is an implementation checkpoint, not a Phase 4 acceptance declaration.
