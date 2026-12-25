package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreViewModelTest {

    @Test
    fun initialState_hasEmptyDraft() {
        val viewModel = CoreViewModel(SavedStateHandle())

        assertEquals(CoreUiState(draft = ""), viewModel.uiState.value)
    }

    @Test
    fun onDraftChange_updatesStateWithNewDraft() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val initialState = viewModel.uiState.value

        viewModel.onDraftChange("Draft message")

        assertEquals("Draft message", viewModel.uiState.value.draft)
        assertEquals("", initialState.draft)
    }

    @Test
    fun onDraftChange_preservesMultilineDraftText() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val draft = "Line one\nLine two"

        viewModel.onDraftChange(draft)

        assertEquals(draft, viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_acceptsDraftAtMaximumLength() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val draft = "x".repeat(CORE_MAX_DRAFT_LENGTH)

        viewModel.onDraftChange(draft)

        assertEquals(CORE_MAX_DRAFT_LENGTH, viewModel.uiState.value.draft.length)
        assertEquals(draft, viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_truncatesDraftOverMaximumLength() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = CoreViewModel(savedStateHandle)
        val oversizedDraft = "x".repeat(CORE_MAX_DRAFT_LENGTH + 50)

        viewModel.onDraftChange(oversizedDraft)

        assertEquals(CORE_MAX_DRAFT_LENGTH, viewModel.uiState.value.draft.length)
        assertEquals(oversizedDraft.take(CORE_MAX_DRAFT_LENGTH), viewModel.uiState.value.draft)
        val restored = CoreViewModel(savedStateHandle)
        assertEquals(viewModel.uiState.value.draft, restored.uiState.value.draft)
    }

    @Test
    fun onDraftChange_doesNotSplitEmojiAtMaximumLength() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val prefix = "x".repeat(CORE_MAX_DRAFT_LENGTH - 1)

        viewModel.onDraftChange(prefix + "😀tail")

        assertEquals(prefix, viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_doesNotSplitCombiningCharacterAtMaximumLength() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val prefix = "x".repeat(CORE_MAX_DRAFT_LENGTH - 1)

        viewModel.onDraftChange(prefix + "e\u0301tail")

        assertEquals(prefix, viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_atExactLimitWithEmoji_isNotTruncated() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val draft = "x".repeat(CORE_MAX_DRAFT_LENGTH - 2) + "😀"

        viewModel.onDraftChange(draft)

        assertEquals(draft, viewModel.uiState.value.draft)
        assertFalse(viewModel.uiState.value.isDraftTruncated)
        assertWellFormedUtf16(viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_flagsTruncationWhenEmojiStraddlesLimit() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val prefix = "x".repeat(CORE_MAX_DRAFT_LENGTH - 1)

        viewModel.onDraftChange(prefix + "😀tail")

        assertEquals(prefix, viewModel.uiState.value.draft)
        assertTrue(viewModel.uiState.value.isDraftTruncated)
    }

    @Test
    fun onDraftChange_attemptBeyondExactLimit_flagsTruncationWithoutChangingDraft() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val draft = "x".repeat(CORE_MAX_DRAFT_LENGTH)
        viewModel.onDraftChange(draft)
        assertFalse(viewModel.uiState.value.isDraftTruncated)

        viewModel.onDraftChange(draft + "x")

        assertEquals(draft, viewModel.uiState.value.draft)
        assertTrue(viewModel.uiState.value.isDraftTruncated)

        viewModel.onDraftChange("x".repeat(CORE_MAX_DRAFT_LENGTH - 1))
        assertFalse(viewModel.uiState.value.isDraftTruncated)
    }

    @Test
    fun onDraftChange_preservesCombiningSequenceThatFitsExactly() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val draft = "x".repeat(CORE_MAX_DRAFT_LENGTH - 2) + "e\u0301"

        viewModel.onDraftChange(draft)

        assertEquals(draft, viewModel.uiState.value.draft)
        assertFalse(viewModel.uiState.value.isDraftTruncated)
    }

    @Test
    fun onDraftChange_doesNotSplitZwjEmojiSequenceAtLimit() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val family = "👨\u200D👩\u200D👧\u200D👦"
        val fitting = "x".repeat(CORE_MAX_DRAFT_LENGTH - family.length) + family
        viewModel.onDraftChange(fitting)
        assertEquals(fitting, viewModel.uiState.value.draft)
        assertFalse(viewModel.uiState.value.isDraftTruncated)

        val prefix = "x".repeat(CORE_MAX_DRAFT_LENGTH - 1)
        viewModel.onDraftChange(prefix + family)
        assertEquals(prefix, viewModel.uiState.value.draft)
        assertTrue(viewModel.uiState.value.isDraftTruncated)
        assertWellFormedUtf16(viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_doesNotSplitRegionalIndicatorFlagAtLimit() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val flag = "🇺🇸"
        val fitting = "x".repeat(CORE_MAX_DRAFT_LENGTH - flag.length) + flag
        viewModel.onDraftChange(fitting)
        assertEquals(fitting, viewModel.uiState.value.draft)

        val prefix = "x".repeat(CORE_MAX_DRAFT_LENGTH - 3)
        viewModel.onDraftChange(prefix + flag + "tail")
        assertEquals(prefix, viewModel.uiState.value.draft)
        assertTrue(viewModel.uiState.value.isDraftTruncated)
        assertWellFormedUtf16(viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_dropsUnpairedSurrogates() {
        val viewModel = CoreViewModel(SavedStateHandle())

        viewModel.onDraftChange("a\uD800b\uDC00c")

        assertEquals("abc", viewModel.uiState.value.draft)
        assertFalse(viewModel.uiState.value.isDraftTruncated)
        assertWellFormedUtf16(viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_unpairedHighSurrogateAtLimitIsNotKept() {
        val viewModel = CoreViewModel(SavedStateHandle())
        val prefix = "x".repeat(CORE_MAX_DRAFT_LENGTH - 1)

        viewModel.onDraftChange(prefix + "\uD800tail")

        // The lone surrogate is dropped during sanitisation, so the first
        // following ASCII character is the one that fills the final slot.
        assertEquals(prefix + "t", viewModel.uiState.value.draft)
        assertTrue(viewModel.uiState.value.isDraftTruncated)
        assertWellFormedUtf16(viewModel.uiState.value.draft)
    }

    @Test
    fun truncateCoreDraft_smallLimitsKeepClustersWhole() {
        assertEquals("ab", truncateCoreDraft("ab\r\ncd", maxLength = 3))
        assertEquals("ab\r\n", truncateCoreDraft("ab\r\ncd", maxLength = 4))
        assertEquals("x👍🏽", truncateCoreDraft("x👍🏽y", maxLength = 5))
        assertEquals("x", truncateCoreDraft("x👍🏽y", maxLength = 4))
        assertEquals("x✈️", truncateCoreDraft("x✈️y", maxLength = 3))
        assertEquals("x", truncateCoreDraft("x✈️y", maxLength = 2))
        // Hangul Jamo L + V + T form one syllable cluster.
        assertEquals("x\u1100\u1161\u11A8", truncateCoreDraft("x\u1100\u1161\u11A8y", maxLength = 4))
        assertEquals("x", truncateCoreDraft("x\u1100\u1161\u11A8y", maxLength = 3))
        // Devanagari conjunct: consonant + virama + consonant.
        assertEquals("x\u0915\u094D\u0937", truncateCoreDraft("x\u0915\u094D\u0937y", maxLength = 4))
        assertEquals("x", truncateCoreDraft("x\u0915\u094D\u0937y", maxLength = 3))
    }

    @Test
    fun restoredDraft_overLimitEmoji_isBoundedAndFlagged() {
        val prefix = "x".repeat(CORE_MAX_DRAFT_LENGTH - 1)
        val restored = CoreViewModel(
            SavedStateHandle(mapOf("core_draft" to prefix + "😀tail")),
        )

        assertEquals(prefix, restored.uiState.value.draft)
        assertTrue(restored.uiState.value.isDraftTruncated)
        assertWellFormedUtf16(restored.uiState.value.draft)
    }

    @Test
    fun restoredDraft_atExactLimitWithFlag_isNotTruncated() {
        val draft = "x".repeat(CORE_MAX_DRAFT_LENGTH - 2) + "😀"
        val restored = CoreViewModel(SavedStateHandle(mapOf("core_draft" to draft)))

        assertEquals(draft, restored.uiState.value.draft)
        assertFalse(restored.uiState.value.isDraftTruncated)
    }

    private fun assertWellFormedUtf16(text: String) {
        var index = 0
        while (index < text.length) {
            val char = text[index]
            when {
                char.isHighSurrogate() -> {
                    assertTrue(
                        "Unpaired high surrogate at $index",
                        index + 1 < text.length && text[index + 1].isLowSurrogate(),
                    )
                    index += 2
                }
                char.isLowSurrogate() -> {
                    assertTrue("Unpaired low surrogate at $index", false)
                }
                else -> index++
            }
        }
    }

    @Test
    fun truncateCoreDraft_doesNotGroupHangulJamoWithOrdinaryText() {
        // GB6-GB8: a vowel jamo after ordinary Latin starts its own cluster,
        // and a trailing jamo after an initial jamo is not grouped with it.
        assertEquals("a", truncateCoreDraft("a\u1161b", maxLength = 1))
        assertEquals("a\u1161", truncateCoreDraft("a\u1161b", maxLength = 2))
        assertEquals("\u1100", truncateCoreDraft("\u1100\u11A8x", maxLength = 1))
        // A valid L+V+T syllable is still kept whole and never split.
        assertEquals("", truncateCoreDraft("\u1100\u1161\u11A8", maxLength = 2))
        assertEquals("\u1100\u1161\u11A8", truncateCoreDraft("\u1100\u1161\u11A8", maxLength = 3))
    }

    @Test
    fun truncateCoreDraft_viramaLinkageRequiresIndicContext() {
        // Virama after ordinary Latin, or before ordinary Latin, must not
        // pull the neighbouring ordinary text into the cluster.
        assertEquals("a\u094D", truncateCoreDraft("a\u094Db", maxLength = 2))
        assertEquals("\u0915\u094D", truncateCoreDraft("\u0915\u094Da", maxLength = 2))
        // A genuine Indic consonant + virama + consonant conjunct stays whole.
        assertEquals("\u0915\u094D\u0937", truncateCoreDraft("\u0915\u094D\u0937y", maxLength = 3))
        assertEquals("", truncateCoreDraft("\u0915\u094D\u0937y", maxLength = 2))
    }

    @Test
    fun draft_isRestoredFromSavedStateHandle() {
        val savedStateHandle = SavedStateHandle()
        val original = CoreViewModel(savedStateHandle)

        original.onDraftChange("Keep this draft")
        val restored = CoreViewModel(savedStateHandle)

        assertEquals("Keep this draft", restored.uiState.value.draft)
    }

    @Test
    fun restoredDraft_isBoundedToMaximumLength() {
        val oversizedDraft = "y".repeat(CORE_MAX_DRAFT_LENGTH + 25)
        val restored = CoreViewModel(
            SavedStateHandle(mapOf("core_draft" to oversizedDraft)),
        )

        assertEquals(CORE_MAX_DRAFT_LENGTH, restored.uiState.value.draft.length)
        assertEquals(oversizedDraft.take(CORE_MAX_DRAFT_LENGTH), restored.uiState.value.draft)
    }
}
