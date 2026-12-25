# P2-IMPL-01 — OpenRouter Integration and Working Chat

## Verdict

**Implementation complete and CI-verified; awaiting independent review and owner acceptance, including on-device verification with a real OpenRouter key.** This is the first functional Phase 2 milestone: a user can configure an OpenRouter API key under Systems → Intelligence, validate it, browse/search/select a model, send a message from Core, receive a genuinely streamed response, and cancel generation. No merge or release has occurred; the starting branch (`feature/oracle-phase-1-foundation` @ `4a618ae…`) and `main` were not modified, and PR #2 was not used or reviewed.

## Commits

- **Starting HEAD:** `4a618aea2cf4850be7888319bd2e5f16d6f2d28c` (branch `feature/oracle-phase-1-foundation`)
- **Implementation branch:** `feature/phase-2-openrouter-chat`
- **Implementation commit:** `d25233d89723ed2894b3aa47a1483494bd1ab24b` — `feat(ai): add OpenRouter-powered Core chat`
- **Documentation closure:** this report plus coordination updates in a following documentation-only commit; its SHA/CI are reported in the completion handoff.

## Implementation outline (as executed)

1. Provider-neutral domain contracts (`domain.ai`): `AiProvider` (validate key / list models / stream chat), `AiModel`, `ApiKeyInfo`, `ChatMessage`/`ChatRequest`/`ChatStreamEvent`, categorised `AiProviderException`, and `ApiKeyStore`/`SelectedModelStore` interfaces. OpenRouter types stay in the adapter.
2. OpenRouter adapter (`data.ai.OpenRouterProvider`) over OkHttp + kotlinx-serialization, verifying contracts against the official docs (below), with SSE parsing, mid-stream error mapping, timeouts, no automatic retries, and cancellation propagated to the OkHttp call via `callbackFlow`/`awaitClose`.
3. Encrypted key storage (`data.ai.AndroidAiSettingsStore`): Android Keystore AES-256-GCM key, ciphertext+IV in app-private preferences (`oracle_ai_secure_prefs`), excluded from backup and device transfer via `backup_rules.xml` + `data_extraction_rules.xml` wired in the manifest. Selected model id persists separately. Keys are never logged or placed in UI state (only a boolean reflects presence); error messages are categorised generics with no provider bodies or credentials.
4. Systems intelligence configuration (`SystemsViewModel`/`SystemsScreen` Intelligence disclosure): password-style key field with Save (encrypts locally), Validate (calls `GET /api/v1/key`; a successfully validated entered key is also saved; failures never overwrite stored credentials), and Delete; validation summary (masked label, usage, limit remaining, free/paid) shown only when the provider returns it; model catalogue loaded from `GET /api/v1/models?limit=1000`, searchable, selectable (persisted), with loading/error/retry and no-match states; overview/model lines reflect real configuration.
5. Core chat (`CoreViewModel`/`CoreScreen`): draft composer retained; sending requires a stored key and a selected model (honest inline errors otherwise, no provider call); user/assistant messages render incrementally as deltas stream in; Cancel stops generation retaining partial text; provider failures surface as a visible error message (partial text retained when present) and are recoverable by sending again; conversation is bounded in memory (100 messages retained, 32,000 UTF-16 units per assistant message) and preserved across destination switches within the process via the destination-scoped ViewModel. **Durable conversation history is Phase 3 and is not claimed.**
6. Container wiring: `OracleAppContainer` now owns the `AiProvider`, key/model stores, and Core/Systems ViewModel factories in the existing manual-DI style. Terminal and navigation behaviour are unchanged.

## OpenRouter contracts verified (official docs, 2026-12-25)

- **Auth:** `Authorization: Bearer <key>`; keys are `sk-or-v1-…`; whitespace/invisible characters break auth, so keys are trimmed at input. Optional `HTTP-Referer`/`X-Title` app headers sent with truthful values.
- **Key validation:** `GET /api/v1/key` returns `data{label, limit, limit_remaining, usage, is_free_tier, …}`; 401 means invalid/expired/deleted.
- **Models:** `GET /api/v1/models` supports `limit` (max 1000), `q`, sorting and filters; entries carry `id`, `name`, `context_length`, and string per-token `pricing` (`"-1"` = variable/router pricing is preserved as reported rather than fabricated).
- **Chat streaming:** `POST /api/v1/chat/completions` with `stream:true`; SSE `data:` lines with `choices[0].delta.content`, `:` keep-alive comments (`: OPENROUTER PROCESSING`) to skip, `[DONE]` terminator, a final usage chunk repeating `finish_reason`, pre-stream JSON errors on non-2xx (400/401/402/429/502/503), and mid-stream top-level `error{code,message}` chunks with `finish_reason:"error"` on an already-committed 200. Cancellation aborts the connection (provider support varies upstream; the client always cancels its HTTP call).

## Dependencies (justified, licenses reviewed)

- `com.squareup.okhttp3:okhttp:4.12.0` (Apache-2.0) — cancellable streaming HTTP, explicit timeouts, SSE line reading. F-Droid-compatible.
- `org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.0` + serialization compiler plugin (Apache-2.0) — type-safe JSON; avoids hand-rolled parsing of model/SSE payloads.
- `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0` — explicit coroutine/Flow dependency for the adapter/ViewModels (was only transitive before).
- Test-only: `mockwebserver:4.12.0` (genuine local HTTP/SSE contract tests) and `kotlinx-coroutines-test:1.9.0`.

No Hilt/Koin, Room/database, analytics, or other product dependencies were added. Providers/models/pricing/usage in UI come only from live API responses or stored configuration; nothing is fabricated when unavailable.

## Exact files changed (`4a618ae..d25233d`)

New: `domain/ai/AiProvider.kt`, `data/ai/OpenRouterProvider.kt`, `data/ai/AndroidAiSettingsStore.kt`, `feature/screens/SystemsViewModel.kt`, `feature/screens/AiErrorMessages.kt`, `res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml`, tests `ai/TestAiFakes.kt`, `data/ai/OpenRouterProviderTest.kt`, `data/ai/AndroidAiSettingsStoreTest.kt`, `feature/screens/SystemsViewModelTest.kt`.
Modified: `app/build.gradle.kts`, `gradle/libs.versions.toml`, `AndroidManifest.xml`, `app/OracleAppContainer.kt`, `feature/screens/CoreViewModel.kt`, `feature/screens/CoreScreen.kt`, `feature/screens/SystemsScreen.kt`, `navigation/OracleAppShell.kt`, `res/values/strings.xml`, tests `OracleAppContainerTest.kt`, `CoreViewModelTest.kt`.
Docs commit: this report + `PROJECT_STATUS.md`, `TASKS.md`, `AGENT_HANDOFF.md`, `README.md`.

## Verification

Local (Android Docker image, exact tree `d25233d`):

- `./gradlew testDebugUnitTest` — **77 passed, 0 failures/errors/skipped** (baseline 44 + 33 new: OpenRouterProvider 9 incl. SSE streaming, comments, mid-stream/pre-stream errors, cancellation of the underlying call; AndroidAiSettingsStore 4; SystemsViewModel 10; CoreViewModel 17 incl. no-key/no-model guards, streamed send, history, error, cancel-retains-partial, bounds, config refresh).
- `./gradlew lint` — **passed, 0 errors, 27 warnings** (15 dependency-update, 3 AGP-version, 3 obsolete third-party lint checks, 3 `ApplySharedPref` — deliberate `commit()` for synchronous credential persistence, 1 redundant label, 2 unused resources; nothing suppressed).
- `./gradlew assembleDebug` — **passed**; local APK 11,220,252 bytes, SHA-256 `184770dcfaf36d5b0a85a77d9907ce12851b1ab5b931fdce53706240bd33be6e`.

CI for exact implementation head `d25233d`:

- **push run** [#51765570051](https://github.com/yahyasleem404/oracle-ai/actions/runs/51765570051) — success (unit tests, lint, assemble, upload). Artifact `oracle-debug-apk` ID `17841191339`, 10,329,887 bytes, digest `sha256:e925b7d7a5e62ca1b380bdf1a827d00a7ad1327cdd5f84d0a67be9eddcdb1534`.

Two bugs were caught by the new tests during development and fixed before commit: kotlinx-serialization omitting `"stream":true` (encode-defaults off) would have made requests non-streaming, and the first streaming-cancellation design did not interrupt the blocking read under `flowOn` (rewritten with `callbackFlow`/`awaitClose`). A diff secret scan found no real credentials — only clearly fake test strings (`test-key-value` etc.) and the `sk-or-v1-…` UI placeholder.

## Remaining limitations and manual verification

- **No on-device verification with a real key:** Android Keystore behaviour, backup exclusion, real OpenRouter streaming/cancellation, TalkBack, keyboard/focus, and visual layout need owner device checks. JVM tests use a fake AES-GCM cipher with the same contract for the store, and MockWebServer for HTTP.
- **Process death:** conversation exists only in memory (plus the saved draft); durable history is Phase 3. Key/model selections and the encrypted key persist across process death.
- **Catalogue:** loaded in one `limit=1000` request and filtered locally; display caps rendered rows at 50 with a "refine search" hint. Pricing strings pass through as reported (`-1` variable pricing is not interpreted).
- **Errors:** provider response bodies/messages are intentionally not shown (categorised generics only); 402/insufficient-credit, rate-limit (`Retry-After` parsed but not auto-retried), malformed, connectivity and mid-stream failures are visible and recoverable by resending. Generation requests are never silently retried.
- **Known approximation:** assistant-message cap truncates by UTF-16 units (inherited Phase 1 draft behaviour); grapheme-safe truncation is tracked separately by PR #2 and was not brought into this branch.

Green CI is not owner acceptance. No merge, release, Phase 3 persistence, tools/agent loop, memory/retrieval, Obsidian, voice, or background execution was introduced.
