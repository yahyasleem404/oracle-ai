# P3-IMPL-01 — Persistent Conversations (Room)

## Summary

Durable conversation history is implemented on `feature/phase-3-persistent-conversations`
(starting from Phase 2 head `f65101720dbc044b920b2fb49d6f8cbb30afd04c`) in draft
PR [#3](https://github.com/yahyasleem404/oracle-ai/pull/3) targeting
`feature/phase-2-openrouter-chat`. A user can create multiple conversations,
send messages, terminate the process, reopen the app, and continue any previous
conversation with its correct history and provider context. No merge or release
has occurred; Phase 1/2 branches and `main` were not modified, and PR #2 was
not used.

- **Implementation commit:** `0a0e3e8a8be005a9c09a1a5efdb84340109fb721` — `feat(data): persist conversations with Room`
- **Documentation closure:** this report plus coordination updates in a following
  documentation-only commit; its SHA/CI are reported in the completion handoff.

## Architecture and database design

Boundaries are unchanged in style — manual container DI, MVVM/unidirectional
state, coroutines/Flow, existing `AiProvider` abstraction — with one new
persistence slice:

- **Domain** (`domain.conversation`): `Conversation`, `ConversationMessage`,
  `MessageStatus {COMPLETED, STREAMING, CANCELLED, FAILED}`,
  `ConversationSearchResult`, the `ConversationRepository` contract, and
  `deriveConversationTitle` (first user message, whitespace-collapsed, ≤60
  UTF-16 units, no generation service). Room types never appear here.
- **Data** (`data.conversation`):
  - `ConversationEntity` (`id` PK, title, created/updated timestamps,
    `isArchived`; index on `updatedAtMillis`).
  - `MessageEntity` (`id` PK, `conversationId` FK → `conversations.id`
    **ON DELETE CASCADE**, role/content/status strings, timestamp; indexes on
    `conversationId` and `(conversationId, createdAtMillis, id)`).
  - `ConversationDao`: Flow-observed lists/messages (newest conversation first;
    messages by `createdAtMillis, id`), surgical updates, LIKE search with
    `ESCAPE '\'` over titles + `EXISTS` message content, and `@Transaction`
    composites (save-user-message-with-title, assistant-update-with-touch,
    streaming normalisation, retry reset).
  - `ConversationRepositoryImpl`: entity↔domain mapping, injectable clock/IDs,
    title derivation on the first user message only, snippet extraction
    (±40 chars around the match), and leftover-`STREAMING` → `CANCELLED`
    normalisation on load (process died mid-generation). Message contents and
    credentials are never logged; no credential columns exist.
  - `OracleDatabase` (Room, `exportSchema = true`, schema JSON committed under
    `app/schemas/…/2.json`).

### Chat integration (`CoreViewModel`)

- The user message is **saved before the provider request begins** (creating
  the conversation first when needed, with derived title applied from that
  first message).
- Assistant rows are created as `STREAMING` placeholders; streamed content is
  persisted at most every 500 ms (no per-token writes) and always on
  completion, cancellation, and failure.
- Cancellation persists partial content as `CANCELLED` (empty placeholders are
  discarded); failures persist as `FAILED` (partial content kept, otherwise
  the friendly error text), with the existing categorised error banner.
- **Retry** regenerates a failed assistant message **in place** (same row/id/
  position, content cleared to `STREAMING`) using the completed context; no
  unrelated messages are duplicated.
- Provider context is rebuilt from persisted `COMPLETED` messages on every
  send/retry (failed/cancelled/streaming excluded), so reopened conversations
  continue with correct history. UI state remains bounded to the latest 100
  messages; the database retains everything.
- On fresh ViewModel creation the most recently updated non-archived
  conversation is auto-resumed (guarded against racing a new send).

### Conversation management UI (minimum)

Core gains New chat / Conversations buttons. The history dialog provides local
search (titles + message content with snippets), one-tap open/resume, inline
rename, archive/unarchive, and delete with confirmation. Current-conversation
and archived markers are shown. Existing navigation, Terminal, Systems
configuration, theming, and the provider/key flows are unchanged.

## Migration strategy

No Room database existed before this task. The database ships at **version 2**
with an explicit, tested `MIGRATION_1_2` (adds the composite message-ordering
index); fresh installs are created directly at v2, and the v1→v2 path is
exercised by a test that seeds a v1-schema file (tables + single-column index,
user-version 1), migrates via Room, and verifies data survival, schema
validation, and the new index. Future bumps must add explicit `Migration`
objects (no destructive fallback is configured anywhere) and commit the newly
exported schema JSON.

## Files changed (implementation `0a0e3e8` vs `f651017`)

New: `domain/conversation/Conversation.kt`, `data/conversation/OracleDatabase.kt`,
`data/conversation/ConversationRepositoryImpl.kt`,
`app/schemas/com.yahyasleem.oracle.data.conversation.OracleDatabase/2.json`,
`data/conversation/ConversationRepositoryTest.kt` (test).
Modified: `app/build.gradle.kts` (Room + KSP + schema location),
`gradle/libs.versions.toml` (Room 2.6.1, KSP 2.1.0-1.0.29),
`.github/workflows/android-ci.yml` (PRs targeting Phase 1/Phase 2 branches now
trigger CI), `AndroidManifest.xml` unchanged, `app/OracleAppContainer.kt`
(database + repository wiring), `feature/screens/CoreViewModel.kt`,
`CoreScreen.kt`, `res/values/strings.xml`, tests `ai/TestAiFakes.kt`
(in-memory fake repository), `CoreViewModelTest.kt`,
`OracleAppContainerTest.kt`.
Docs commit: this report + `PROJECT_STATUS.md`, `TASKS.md`, `AGENT_HANDOFF.md`,
`README.md`.

Dependencies justified: `androidx.room:room-runtime/room-ktx:2.6.1` and the
Room compiler via KSP `2.1.0-1.0.29` (all Apache-2.0/AndroidX) — Room is the
mandated persistence layer for this milestone. No Hilt, second database,
analytics, or agent framework added.

## Tests and exact results

Local (Android Docker image, exact tree `0a0e3e8`):

- `./gradlew testDebugUnitTest` — **94 passed, 0 failures/errors/skipped**
  (baseline 77 + 17 new: `ConversationRepositoryTest` 11 covering create/retrieve,
  ordered messages + title derivation, rename/archive/unarchive, cascade delete,
  title/content search with snippets, streaming normalisation, in-place retry
  reset, latest-conversation selection, file-DB recreation survival, and the
  1→2 migration; `CoreViewModelTest` +6 covering persisted send/title, failed +
  retry-in-place, restart resume with correct provider history, new-conversation
  isolation, open/switch, and history search/rename/archive/delete actions).
- `./gradlew lint` — **passed, 0 errors, 36 warnings** (24 dependency-update
  notices incl. new Room artifacts, 3 ApplySharedPref from Phase 2 credential
  `commit()` calls, 3 AGP, 3 obsolete-lint, 1 redundant label, 2 unused
  resources; nothing suppressed, no unrelated cleanup).
- `./gradlew assembleDebug` — **passed**; local APK 11,021,798 bytes,
  SHA-256 `d5689558bc767f9e157e4a56258fa87bba7bff4791c0bbebf1ab8b436dd9d3ec`.

## Known limitations

- History UI is a dialog on Core (minimum viable per scope), not a dedicated
  destination; timestamps in the list are locale-formatted dates, message
  counts are not shown.
- UI state retains the latest 100 messages; older messages remain in the
  database and are included in provider context only within that bound
  (context is `COMPLETED` messages, last 100). Very long histories are not
  summarised or windowed server-side.
- Failed-message retry regenerates the whole response in place (prior partial
  content is replaced, not continued); cancelled partials are kept in history
  but excluded from provider context.
- LIKE search is substring/case-insensitive for ASCII (SQLite default) with
  snippet windows; no FTS/embeddings. Title derivation is the first-message
  heuristic only.
- Room tests run under Robolectric (real SQLite via Robolectric, migrations
  exercised against a hand-seeded v1 file); on-device Room/Keystore/backup
  behaviour still needs device verification.
- Pre-existing UI defects were not addressed (out of scope, recorded for a
  later pass): e.g. Core screen layout when the conversation list is empty
  leaves the composer directly under the empty-state card rather than pinned
  to the bottom.

## Manual device acceptance steps

1. Install the CI debug APK; configure an OpenRouter key + model (Systems → Intelligence).
2. Core: start a chat, exchange several streamed messages; confirm the conversation title derives from the first message.
3. Force-stop the app, relaunch: the latest conversation and its history are restored; send a follow-up and confirm the model still has context.
4. Conversations dialog: search by title word and by a word only inside a message (snippet shown); open the other conversation; rename it; archive it (still listed, marked Archived); unarchive it.
5. New chat: start a second conversation without disturbing the first; switch back and forth.
6. Failure/retry: send with network disabled (error shown, failed row), reconnect, Retry — the same bubble regenerates in place with no duplicated user message.
7. Cancel a long generation mid-stream (partial text remains after force-stop/relaunch as a cancelled partial).
8. Delete a conversation (confirmation dialog): it and its messages never reappear after relaunch; archived conversations delete the same way.
9. Terminal destination and navigation still behave as before; TalkBack through the history dialog actions.
