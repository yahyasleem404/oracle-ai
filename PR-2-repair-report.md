# PR #2 Repair Report — Genuine Compose Coverage and Phase 1 Hardening

## Verdict

**READY WITH REMAINING LIMITATIONS.** PR #2 compiles and passes genuine
Compose/Robolectric UI tests, Unicode-safe truncation is covered for Core and
Terminal, CI runs for the PR head, and the debug APK artifact uploads. It is
not owner device acceptance and does not authorise merging. PR #2 remains an
unmerged draft.

## Branches and commits

- **Repository:** `yahyasleem404/oracle-ai`
- **PR:** [#2 “test(ui): genuine Compose coverage and Phase 1 hardening”](https://github.com/yahyasleem404/oracle-ai/pull/2) — draft, open, mergeable, not merged
- **Target branch:** `feature/oracle-phase-1-foundation` (not modified by this repair)
- **Target baseline:** `4a618aea2cf4850be7888319bd2e5f16d6f2d28c`
- **Implementation branch:** `feature/muse-overnight-phase1-hardening`
- **Starting PR head:** `bbdb1660dee0d7f33beb3e766dca33bee4f733b7`
- **Repair implementation commits:**
  - `204d69734f40b01d6df46e7567c1ae93f8870f64` — `test(ui): repair Compose test APIs and strengthen UI coverage`
  - `ae6bdf30348bea2cc739d896e83911ea500c407b` — `fix(text): make Core and Terminal truncation grapheme-safe`
  - `6df765e34720f53930bf3572ff95150d8e664022` — `ci: run checks for PRs targeting the Phase 1 feature branch`
  - `348477d23f016e7f4f94d0ff2fa7b2a258a24f3d` — `fix(text): stop regional indicators grouping ordinary text` (Unicode boundary correction: regional indicators now consume a following code point only when it is also a regional indicator; Hangul Jamo grouping restricted to GB6–GB8 syllable rules; virama linkage restricted to a plausible same-block Indic context)
- **Documentation closure:** this report plus coordination-document updates in a
  following documentation-only commit on the implementation branch; its SHA and
  CI result are reported in the completion handoff (a commit cannot record its
  own SHA/run).

## 1. Compose test compilation repair

Previous CI run `51688687247` failed compiling `OracleComposeUiTest.kt`. The
four reported symbols had three distinct causes, verified against the actual
Compose BOM `2024.12.01` / ui-test `1.7.6` artifacts on the classpath
(`javap` inspection of `ui-test-release.aar` and `ui-test-junit4-release.aar`):

- `createAndroidComposeRule` is in `androidx.compose.ui.test.junit4`
  (artifact `ui-test-junit4`), not `androidx.compose.ui.test`. Import fixed.
- `assertExists` / `assertDoesNotExist` are **member functions** of
  `SemanticsNodeInteraction` in 1.7.6, not top-level functions, so they need
  (and must not have) an import. Imports removed; calls unchanged.
- `assertStateDescriptionEquals` does **not exist** in ui-test 1.7.6
  (`AssertionsKt` has no such function). State descriptions are now asserted
  with the generic `assert(hasStateDescription(...))` semantics-matcher
  assertion, via a small private test helper `assertDisclosureState`. This is
  the same matcher Foundation semantics use; no assertion was weakened.

The cascading `@Composable invocation` errors disappeared once the rule type
resolved. No Compose test was removed and no Robolectric/Compose setting was
changed (still `RobolectricTestRunner`, `@GraphicsMode(NATIVE)`, SDK 34,
`w800dp-h1280dp`). The only dependency change on this branch remains the
pre-existing `ui-test-junit4`/`ui-test-manifest 1.7.6` test/debug wiring from
the original PR commits; this repair added no dependency.

## 2. Compose coverage after strengthening

`OracleComposeUiTest` now has three genuine tests composing production UI:

1. **`systemsDisclosures_beginCollapsedAndToggleIndependently`** — renders
   production `SystemsScreen`; asserts all five disclosures (Device,
   Intelligence, Integrations, Appearance, About) start with the `Collapsed`
   state description, are headings, and have click actions; expands Device,
   then Intelligence (Device stays expanded), collapses Device (Intelligence
   stays expanded), expands Integrations, collapses Intelligence under it,
   then expands Appearance and About. Hidden merged-semantics content
   (`Package: …`, `Model: …`, `Obsidian: …`, `Theme selector: …`, About text)
   is asserted absent/present at each step, proving the disclosures operate
   independently rather than merely toggling.
2. **`appShellRailNavigation_preservesCoreDraftAndRunsTerminalHelp`** —
   renders the production `OracleAppShell` (NavHost + rail, explicit
   `WindowWidthSizeClass.Medium`): Home shortcut click → Core; types a draft;
   clicks the rail “Terminal” item; types `help` and clicks “Run command”;
   asserts the `Supported commands:` output; clicks rail “Core”; asserts the
   editable draft is preserved and the Core rail item is selected.
3. **`appShellBottomNavigation_preservesDraftAndTerminalTranscript`** —
   renders production `OracleAppShell` (explicit `Compact`): Home shortcut
   click → Terminal; runs `status`; clicks bottom-bar “Core”; types a draft;
   clicks bottom-bar “Terminal” and asserts the earlier `status` output is
   still shown; clicks bottom-bar “Core” and asserts the draft is preserved.

Navigation is driven by visible UI clicks (Home shortcuts, rail items,
bottom-bar items), not exclusively by `NavController` calls;
`navController.currentDestination` is used only to await transitions.
Text-field values are asserted via the `EditableText` semantics property,
because the merged text-field node also carries label/supporting text in its
`Text` property, which makes `assertTextEquals` the wrong assertion there.

**Not claimed:** computed window size class (both tests pass an explicit size
class), rotation, activity recreation/process-death restoration, on-device
rendering, TalkBack, or keyboard/focus behaviour. Those remain manual/device
checks (section 8).

## 3. Unicode-safe Core draft limit

`truncateCoreDraft` previously used `BreakIterator.getCharacterInstance`.
Probe results:

- On the host JDK (21) and the Docker JDK, `BreakIterator` handled ZWJ
  sequences, regional-indicator pairs, skin tones and combining marks, but
  it **preserved a lone surrogate at the truncation boundary**
  (`trunc(…,4)` ended in `\uD800`), so malformed output was possible.
- Under Robolectric/JVM tests the iterator is the host JDK implementation;
  on a device `java.text.BreakIterator` is the Android ICU implementation.
  Behaviour is therefore not guaranteed identical between test runtime and
  shipped app, and varies by Android/API/ICU version.

Decision: replaced `BreakIterator` with the deterministic, dependency-free
`truncateTextToLimit` in
`domain/terminal/TextTruncation.kt` (shared with Terminal, section 4). It is
a conservative subset of UAX #29 extended grapheme clusters — combining,
spacing and enclosing marks; variation selectors; emoji modifiers; tag
characters; ZWJ sequences; regional-indicator pairs (an indicator pairs only
with a following indicator, never with ordinary text); Hangul Jamo syllables
(GB6–GB8 rules only, never grouped with ordinary text); virama-linked Indic
conjuncts (explicit linker set plus a same-block letter context check, because
`Character.getCombiningClass` is unavailable on Android); selected prepend
characters; CRLF — and it **drops isolated surrogates instead of ever
emitting them**. Trade-off: it is not a complete UAX #29 implementation
(e.g. only a subset of prepend characters and virama linkers, and the
virama consonant check is a same-block letter approximation), and it may
drop a whole cluster at the boundary where a full implementation might keep
part of it; that only ever shortens a capped field, never splits a cluster,
exceeds the limit, or emits malformed UTF-16. No heavyweight dependency
(e.g. ICU4J) was added.

Tests (Core, at the real 4,000-unit limit and at small limits through
`truncateCoreDraft(text, maxLength)`): ASCII at/beyond the limit;
supplementary emoji fitting exactly and straddling; combining sequences
fitting and straddling; ZWJ family emoji fitting and straddling;
regional-indicator flags; skin-tone and variation-selector clusters
(small-limit helper tests); CRLF; Hangul Jamo syllables; a Devanagari
virama conjunct; unpaired surrogates within the limit and at the limit;
regional-indicator regressions (indicator + ordinary ASCII kept separate, flag
pair kept whole with following text, limits inside a pair dropping the whole
flag, three indicators pairing as pair + single, and a limit/well-formedness
sweep) and Hangul/virama guard tests (Jamo not grouped with ordinary text,
virama not grouping ordinary neighbours, genuine conjuncts still whole).
restoration of oversized drafts (ASCII and emoji) and of an exactly-at-limit
draft.

Limit feedback now reflects actual truncation: `CoreUiState` gained
`isDraftTruncated`, set from the *attempted* input (`draft.length > 4_000`)
rather than inferred from the resulting length — grapheme-safe truncation
can leave 3,995 units after dropping an 11-unit ZWJ cluster, and typing one
more character at exactly 4,000 must still show the limit message.
`CoreScreen` supporting text uses this flag. The flag is persisted with the
draft in `SavedStateHandle` and re-derived when restoring an oversized
saved draft. Exact-limit input that fits rings no truncation.

## 4. Terminal input and transcript boundaries

All UTF-16 `.take()` truncations in the terminal path were replaced with
`truncateTextToLimit`; remaining `.take()` calls are list-count limits only:

- `TerminalParser.parse` input bound (256) and `TerminalRegistry.safeName`
  (64);
- `TerminalEngine.submit/updateInput` input bound (256), command-entry and
  output-entry bounds (4,000) via `bounded()`;
- `TerminalResult.bounded()` line/message bounds (4,000);
- `TerminalSavedStateCodec.save/restore/record/decode` input, entry-text and
  decoded-text bounds (256 / 4,000), preserving the existing framing,
  10,000-char saved-transcript cap, newest-entry retention and defensive
  malformed-payload rejection.

Command grammar, approved commands, and the absence of shell execution are
unchanged. `TerminalViewModel` persistence behaviour is unchanged (input-only
changes still do not encode/write the transcript; no-op events still write
nothing); the grapheme-safe bound now happens inside the engine/codec, so a
patched emoji at the 256-unit input limit is persisted whole or not at all.

Tests added: supplementary emoji, ZWJ family, regional-indicator flag and
combining clusters at/exactly-beyond the 256-unit input limit; unpaired
surrogates in input (including at the limit) and in restored saved
input/transcript; 4,000-unit entry/error bounds; codec save/restore across
a straddling emoji; malformed input submitted through the engine
(`"\uD800help"` sanitises to the `help` command) and a supplementary-char
unknown command producing well-formed output; ViewModel-level emoji input
persistence without transcript writes, oversized-attempt no-op behaviour,
and malformed restored-input sanitisation.

## 5. CI workflow triggers

`.github/workflows/android-ci.yml` `pull_request.branches` now lists
`[main, "feature/oracle-phase-1-foundation"]` (was `[main]` only), so PRs
targeting the Phase 1 feature branch — including PR #2 — receive checks.
Push behaviour is preserved verbatim (`main`, `feature/**`) and
`workflow_dispatch` is unchanged. No other broadening: PRs to arbitrary
branches still do not trigger via the PR event, and the job steps are
exactly as before (unit tests → lint → `assembleDebug` → artifact upload
with `if-no-files-found: error`). YAML was parsed locally to confirm the
trigger map.

Resulting triggers for a commit on this branch: `push` (head branch matches
`feature/**`) **and** `pull_request` (base matches
`feature/oracle-phase-1-foundation`) run the workflow — both were observed
for `6df765e` below.

## 6. Exact files changed by this repair

Implementation commits (`bbdb166..348477d`):

| Commit | Files |
|---|---|
| `204d697` | `app/src/test/kotlin/com/yahyasleem/oracle/OracleComposeUiTest.kt` |
| `ae6bdf3` | `app/src/main/kotlin/com/yahyasleem/oracle/domain/terminal/TextTruncation.kt` (new), `…/domain/terminal/Terminal.kt`, `…/domain/terminal/TerminalSavedState.kt`, `…/domain/terminal/TerminalState.kt`, `…/feature/screens/CoreViewModel.kt`, `…/feature/screens/CoreScreen.kt`, `app/src/test/kotlin/com/yahyasleem/oracle/domain/terminal/TerminalTest.kt`, `…/feature/screens/CoreViewModelTest.kt`, `…/feature/screens/TerminalViewModelTest.kt` |
| `6df765e` | `.github/workflows/android-ci.yml` |
| `348477d` | `app/src/main/kotlin/com/yahyasleem/oracle/domain/terminal/TextTruncation.kt`, `app/src/test/kotlin/com/yahyasleem/oracle/domain/terminal/TerminalTest.kt`, `app/src/test/kotlin/com/yahyasleem/oracle/feature/screens/CoreViewModelTest.kt` |

Documentation changes (following commit): this report,
`PROJECT_STATUS.md`, `TASKS.md`, `AGENT_HANDOFF.md`, `README.md` (PR-branch
status only; the target branch and `main` are untouched).

## 7. Verification results

Local (Android Docker image `cimg/android:2024.11.1`, against `348477d`):

- `./gradlew testDebugUnitTest` — **passed: 77 tests, 0 failures, 0 errors,
  0 skipped** (FoundationSmoke 2, OracleComposeUiTest 3, DesignTokens 6,
  AppContainer 3, TerminalParser 26, CoreViewModel 22, TerminalViewModel 14,
  Navigation 1).
- `./gradlew lint` — **passed: 0 errors, 30 warnings** (21 Gradle
  dependency-update notices incl. the 6 from the PR branch’s ui-test
  dependencies, 3 AGP version, 3 obsolete lint custom checks, 1 redundant
  label, 2 unused resources; nothing suppressed). One `ModifierParameter`
  warning initially introduced by this repair’s `CoreScreenContent`
  signature was fixed by parameter reordering, hence 30 rather than 31.
- `./gradlew assembleDebug` — **passed**; local APK 10,066,460 bytes,
  SHA-256 `4c2dac84e5bfe876fd4cf0f328ab75e49116b8a5b3e819014d2fa1c6ce3aba0a`.

Local-environment note (not a product issue): Robolectric downloads its
`android-all-instrumented` jars at test time; this workstation’s Docker
network was rate-limited by Maven Central (HTTP 429) mid-verification, so
two early full-suite attempts failed only at artifact fetch
(`MavenArtifactFetcher`). The jars were seeded from the Google mirror of
Maven Central into a local cache and the suite then passed deterministically.
GitHub Actions fetched them normally (below).

CI for exact implementation head `348477d23f016e7f4f94d0ff2fa7b2a258a24f3d`
(superseding the earlier `6df765e` runs, which also passed):

- **pull_request run** [#51759435671](https://github.com/yahyasleem404/oracle-ai/actions/runs/51759435671)
  — success. Artifact `oracle-debug-apk` ID `17838740640`, 9,585,116 bytes,
  digest `sha256:87bd277cb22cedf3a87f5a7e65d402885d542dc611c858433c1f8cce72311079`.
- **push run** [#51759428241](https://github.com/yahyasleem404/oracle-ai/actions/runs/51759428241)
  — success. Artifact ID `17838945109`, 9,585,112 bytes.

Earlier CI for `6df765e34720f53930bf3572ff95150d8e664022`:

- **pull_request run** [#51757178684](https://github.com/yahyasleem404/oracle-ai/actions/runs/51757178684)
  — success; job `Test and Debug APK` 4m 9s (unit tests, lint, assemble,
  upload all succeeded). Artifact `oracle-debug-apk` ID `17837710979`,
  9,584,224 bytes, digest `sha256:e33c4fcf9bfa75748a12724df9638b3328f7276bbbc9c7213b0eef4570632f7d`.
- **push run** [#51757173231](https://github.com/yahyasleem404/oracle-ai/actions/runs/51757173231)
  — success; artifact ID `17837067839`, 9,584,223 bytes.
- PR #2 check rollup for `348477d`: both checks `SUCCESS`; PR still draft
  and mergeable.

The documentation-only closure commit on this branch triggers the same
workflow on push and PR; its run is reported in the completion handoff
rather than pre-recorded here.

## 8. Remaining limitations and manual verification

- **No physical-device or emulator verification.** Compose tests run in a
  Robolectric JVM host with native graphics; they prove production
  composition, semantics, UI-driven navigation and draft/transcript state
  retention across destination switches, but not device rendering,
  performance, or OEM text-layout differences.
- **Not covered:** computed window size class (explicit size classes are
  passed), rotation/configuration-change beyond destination-switch state
  retention, process death, TalkBack announcement quality, keyboard/focus
  traversal, IME behaviour, visual appearance, or PSS/startup performance.
- **Unicode:** the hand-rolled cluster subset is not full UAX #29
  (subset of prepend characters and virama linkers, with virama consonant
  linkage approximated by a same-block letter check; conservative ZWJ
  grouping). On-device ICU `BreakIterator` was not used and cannot be
  exercised from JVM tests; behaviour that matters (no split clusters, no
  malformed UTF-16, limits honoured) is asserted directly against the
  shared implementation.
- **Manual checks still needed before owner acceptance/merge:** install the
  CI debug APK on a device and verify launch; navigate all four destinations
  via rail and bottom bar; type/paste emoji, flags and combining text in
  Core and Terminal at/over the limits; rotate and background/restore the
  app; run Terminal `help/status/about/clear`; TalkBack through Systems
  disclosures and navigation; keyboard/focus and visual layout sanity.
- Green CI is necessary but is not owner device acceptance and does not
  authorise merging PR #2, modifying the target branch, or releasing.
