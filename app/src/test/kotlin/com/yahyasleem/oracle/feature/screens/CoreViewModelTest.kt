package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import com.yahyasleem.oracle.ai.FakeAiProvider
import com.yahyasleem.oracle.ai.InMemoryApiKeyStore
import com.yahyasleem.oracle.ai.InMemorySelectedModelStore
import com.yahyasleem.oracle.domain.ai.AiErrorKind
import com.yahyasleem.oracle.domain.ai.AiProviderException
import com.yahyasleem.oracle.domain.ai.ChatStreamEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CoreViewModelTest {

    @Before
    fun setUpMainDispatcher() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        provider: FakeAiProvider = FakeAiProvider(),
        apiKeyStore: InMemoryApiKeyStore = InMemoryApiKeyStore(),
        selectedModelStore: InMemorySelectedModelStore = InMemorySelectedModelStore(),
    ): CoreViewModel = CoreViewModel(
        provider = provider,
        apiKeyStore = apiKeyStore,
        selectedModelStore = selectedModelStore,
        savedStateHandle = savedStateHandle,
    )

    private fun configuredViewModel(
        provider: FakeAiProvider = FakeAiProvider(),
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): CoreViewModel = createViewModel(
        savedStateHandle = savedStateHandle,
        provider = provider,
        apiKeyStore = InMemoryApiKeyStore("test-key-value"),
        selectedModelStore = InMemorySelectedModelStore("test/model-a"),
    )

    @Test
    fun initialState_hasEmptyDraft() {
        val viewModel = createViewModel()

        assertEquals(CoreUiState(draft = ""), viewModel.uiState.value)
    }

    @Test
    fun onDraftChange_updatesStateWithNewDraft() {
        val viewModel = createViewModel()
        val initialState = viewModel.uiState.value

        viewModel.onDraftChange("Draft message")

        assertEquals("Draft message", viewModel.uiState.value.draft)
        assertEquals("", initialState.draft)
    }

    @Test
    fun onDraftChange_preservesMultilineDraftText() {
        val viewModel = createViewModel()
        val draft = "Line one\nLine two"

        viewModel.onDraftChange(draft)

        assertEquals(draft, viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_acceptsDraftAtMaximumLength() {
        val viewModel = createViewModel()
        val draft = "x".repeat(CORE_MAX_DRAFT_LENGTH)

        viewModel.onDraftChange(draft)

        assertEquals(CORE_MAX_DRAFT_LENGTH, viewModel.uiState.value.draft.length)
        assertEquals(draft, viewModel.uiState.value.draft)
    }

    @Test
    fun onDraftChange_truncatesDraftOverMaximumLength() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = createViewModel(savedStateHandle = savedStateHandle)
        val oversizedDraft = "x".repeat(CORE_MAX_DRAFT_LENGTH + 50)

        viewModel.onDraftChange(oversizedDraft)

        assertEquals(CORE_MAX_DRAFT_LENGTH, viewModel.uiState.value.draft.length)
        assertEquals(oversizedDraft.take(CORE_MAX_DRAFT_LENGTH), viewModel.uiState.value.draft)
        val restored = createViewModel(savedStateHandle = savedStateHandle)
        assertEquals(viewModel.uiState.value.draft, restored.uiState.value.draft)
    }

    @Test
    fun draft_isRestoredFromSavedStateHandle() {
        val savedStateHandle = SavedStateHandle()
        val original = createViewModel(savedStateHandle = savedStateHandle)

        original.onDraftChange("Keep this draft")
        val restored = createViewModel(savedStateHandle = savedStateHandle)

        assertEquals("Keep this draft", restored.uiState.value.draft)
    }

    @Test
    fun restoredDraft_isBoundedToMaximumLength() {
        val oversizedDraft = "y".repeat(CORE_MAX_DRAFT_LENGTH + 25)
        val restored = createViewModel(
            savedStateHandle = SavedStateHandle(mapOf("core_draft" to oversizedDraft)),
        )

        assertEquals(CORE_MAX_DRAFT_LENGTH, restored.uiState.value.draft.length)
        assertEquals(oversizedDraft.take(CORE_MAX_DRAFT_LENGTH), restored.uiState.value.draft)
    }

    @Test
    fun onSend_withoutApiKey_setsErrorAndDoesNotCallProvider() = runTest {
        val provider = FakeAiProvider()
        val viewModel = createViewModel(
            provider = provider,
            selectedModelStore = InMemorySelectedModelStore("test/model-a"),
        )
        viewModel.onDraftChange("hello")

        viewModel.onSend()
        advanceUntilIdle()

        assertTrue(provider.chatRequests.isEmpty())
        assertFalse(viewModel.uiState.value.isSending)
        assertEquals("hello", viewModel.uiState.value.draft)
        assertTrue(viewModel.uiState.value.messages.isEmpty())
        assertTrue(viewModel.uiState.value.errorMessage!!.contains("API key"))
    }

    @Test
    fun onSend_withoutSelectedModel_setsErrorAndDoesNotCallProvider() = runTest {
        val provider = FakeAiProvider()
        val viewModel = createViewModel(
            provider = provider,
            apiKeyStore = InMemoryApiKeyStore("test-key-value"),
        )
        viewModel.onDraftChange("hello")

        viewModel.onSend()
        advanceUntilIdle()

        assertTrue(provider.chatRequests.isEmpty())
        assertFalse(viewModel.uiState.value.isSending)
        assertTrue(viewModel.uiState.value.errorMessage!!.contains("Select a model"))
    }

    @Test
    fun onSend_streamsAssistantResponseAndClearsDraft() = runTest {
        val provider = FakeAiProvider()
        val viewModel = configuredViewModel(provider = provider)
        viewModel.onDraftChange("Say hello")

        viewModel.onSend()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSending)
        assertEquals("", state.draft)
        assertNull(state.errorMessage)
        assertEquals(2, state.messages.size)
        assertEquals(ChatUiRole.USER, state.messages[0].role)
        assertEquals("Say hello", state.messages[0].content)
        assertEquals(ChatUiRole.ASSISTANT, state.messages[1].role)
        assertEquals("Hello world", state.messages[1].content)
        assertFalse(state.messages[1].isStreaming)

        val request = provider.chatRequests.single()
        assertEquals("test/model-a", request.modelId)
        assertEquals(1, request.messages.size)
        assertEquals("Say hello", request.messages.single().content)
    }

    @Test
    fun onSend_secondMessageIncludesPriorHistory() = runTest {
        val provider = FakeAiProvider()
        val viewModel = configuredViewModel(provider = provider)

        viewModel.onDraftChange("first")
        viewModel.onSend()
        advanceUntilIdle()
        viewModel.onDraftChange("second")
        viewModel.onSend()
        advanceUntilIdle()

        val secondRequest = provider.chatRequests[1]
        assertEquals(
            listOf("first", "Hello world", "second"),
            secondRequest.messages.map { it.content },
        )
        assertEquals(4, viewModel.uiState.value.messages.size)
    }

    @Test
    fun onSend_providerError_showsErrorAndRetainsUserMessage() = runTest {
        val provider = FakeAiProvider().apply {
            streamHandler = {
                flow {
                    throw AiProviderException(
                        AiErrorKind.RATE_LIMITED,
                        httpStatus = 429,
                        retryAfterSeconds = 7,
                    )
                }
            }
        }
        val viewModel = configuredViewModel(provider = provider)
        viewModel.onDraftChange("hello")

        viewModel.onSend()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSending)
        assertTrue(state.errorMessage!!.contains("rate-limited"))
        assertEquals("hello", state.messages.first().content)
        val last = state.messages.last()
        assertTrue(last.isError)
        assertFalse(last.isStreaming)
    }

    @Test
    fun onCancel_retainsPartialAssistantContent() = runTest {
        val provider = FakeAiProvider().apply {
            streamHandler = {
                flow {
                    emit(ChatStreamEvent.Delta("partial"))
                    awaitCancellation()
                }
            }
        }
        val viewModel = configuredViewModel(provider = provider)
        viewModel.onDraftChange("hello")

        viewModel.onSend()
        runCurrent()

        assertTrue(viewModel.uiState.value.isSending)
        viewModel.onCancel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSending)
        assertEquals("partial", state.messages.last().content)
        assertFalse(state.messages.last().isStreaming)
        assertNull(state.errorMessage)
    }

    @Test
    fun conversation_isBoundedToMaximumMessages() = runTest {
        val provider = FakeAiProvider().apply {
            streamHandler = { flowOf(ChatStreamEvent.Completed("stop")) }
        }
        val viewModel = configuredViewModel(provider = provider)

        repeat(60) { index ->
            viewModel.onDraftChange("m$index")
            viewModel.onSend()
            advanceUntilIdle()
        }

        val messages = viewModel.uiState.value.messages
        assertEquals(CORE_MAX_MESSAGES, messages.size)
        assertEquals("m10", messages.first().content)
    }

    @Test
    fun refreshConfiguration_picksUpSavedKeyAndModel() {
        val apiKeyStore = InMemoryApiKeyStore()
        val selectedModelStore = InMemorySelectedModelStore()
        val viewModel = createViewModel(
            apiKeyStore = apiKeyStore,
            selectedModelStore = selectedModelStore,
        )
        assertFalse(viewModel.uiState.value.hasApiKey)
        assertNull(viewModel.uiState.value.selectedModelId)

        apiKeyStore.saveApiKey("test-key-value")
        selectedModelStore.setSelectedModelId("test/model-b")
        viewModel.refreshConfiguration()

        assertTrue(viewModel.uiState.value.hasApiKey)
        assertEquals("test/model-b", viewModel.uiState.value.selectedModelId)
    }

    @Test
    fun onDraftChange_afterError_clearsErrorMessage() = runTest {
        val provider = FakeAiProvider()
        val viewModel = createViewModel(provider = provider)
        viewModel.onDraftChange("hello")
        viewModel.onSend()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.errorMessage != null)

        viewModel.onDraftChange("hello again")

        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun onSend_blankDraft_doesNotCallProvider() = runTest {
        val provider = FakeAiProvider()
        val viewModel = configuredViewModel(provider = provider)
        viewModel.onDraftChange("   ")

        viewModel.onSend()
        advanceUntilIdle()

        assertTrue(provider.chatRequests.isEmpty())
        assertTrue(viewModel.uiState.value.messages.isEmpty())
    }
}
