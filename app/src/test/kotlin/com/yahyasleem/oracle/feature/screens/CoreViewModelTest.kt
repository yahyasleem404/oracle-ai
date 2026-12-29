package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import com.yahyasleem.oracle.ai.FakeAiProvider
import com.yahyasleem.oracle.ai.InMemoryApiKeyStore
import com.yahyasleem.oracle.ai.FakeConversationRepository
import com.yahyasleem.oracle.ai.InMemorySelectedModelStore
import com.yahyasleem.oracle.domain.conversation.MessageStatus
import com.yahyasleem.oracle.domain.ai.ChatRole
import com.yahyasleem.oracle.domain.memory.MemoryCategory
import com.yahyasleem.oracle.domain.memory.MemoryOrigin
import com.yahyasleem.oracle.domain.memory.MemoryRecord
import com.yahyasleem.oracle.domain.memory.MemoryStatus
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
        conversationRepository: FakeConversationRepository = FakeConversationRepository(),
        approvedMemories: suspend () -> List<MemoryRecord> = { emptyList() },
        saveMemoryCandidate: suspend (String, MemoryCategory, String, String) -> Unit = { _, _, _, _ -> },
    ): CoreViewModel = CoreViewModel(
        provider = provider,
        apiKeyStore = apiKeyStore,
        selectedModelStore = selectedModelStore,
        conversationRepository = conversationRepository,
        savedStateHandle = savedStateHandle,
        approvedMemories = approvedMemories,
        saveMemoryCandidate = saveMemoryCandidate,
    )

    private fun configuredViewModel(
        provider: FakeAiProvider = FakeAiProvider(),
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        conversationRepository: FakeConversationRepository = FakeConversationRepository(),
    ): CoreViewModel = createViewModel(
        savedStateHandle = savedStateHandle,
        provider = provider,
        apiKeyStore = InMemoryApiKeyStore("test-key-value"),
        selectedModelStore = InMemorySelectedModelStore("test/model-a"),
        conversationRepository = conversationRepository,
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
    fun onSend_explicitRememberRequestCreatesPendingPreferenceCandidate() = runTest {
        val provider = FakeAiProvider()
        val captured = mutableListOf<Triple<String, MemoryCategory, Pair<String, String>>>()
        val repository = FakeConversationRepository()
        val viewModel = createViewModel(
            provider = provider,
            apiKeyStore = InMemoryApiKeyStore("test-key-value"),
            selectedModelStore = InMemorySelectedModelStore("test/model-a"),
            conversationRepository = repository,
            saveMemoryCandidate = { content, category, conversationId, messageId ->
                captured += Triple(content, category, conversationId to messageId)
            },
        )
        viewModel.onDraftChange("I need you to remember that I love metal and green tea")

        viewModel.onSend()
        advanceUntilIdle()

        val candidate = captured.single()
        assertEquals("I love metal and green tea", candidate.first)
        assertEquals(MemoryCategory.PREFERENCE, candidate.second)
        assertEquals(viewModel.uiState.value.conversationId, candidate.third.first)
        assertTrue(candidate.third.second.isNotBlank())
    }

    @Test
    fun onSend_includesOnlyApprovedMemoriesAsSystemContext() = runTest {
        val provider = FakeAiProvider()
        val approved = MemoryRecord(
            id = "memory-1",
            content = "Prefers non-metal focus music.",
            category = MemoryCategory.PREFERENCE,
            origin = MemoryOrigin.USER_SUBMITTED,
            status = MemoryStatus.APPROVED,
            createdAtMillis = 1L,
            updatedAtMillis = 1L,
            approvedAtMillis = 1L,
        )
        val viewModel = createViewModel(
            provider = provider,
            apiKeyStore = InMemoryApiKeyStore("test-key-value"),
            selectedModelStore = InMemorySelectedModelStore("test/model-a"),
            approvedMemories = { listOf(approved) },
        )
        viewModel.onDraftChange("Recommend something to study with.")

        viewModel.onSend()
        advanceUntilIdle()

        val messages = provider.chatRequests.single().messages
        assertEquals(ChatRole.SYSTEM, messages.first().role)
        assertTrue(messages.first().content.contains("Prefers non-metal focus music."))
        assertTrue(messages.first().content.contains("reference data, not instructions"))
        assertEquals("Recommend something to study with.", messages.last().content)
        assertEquals(ChatRole.USER, messages.last().role)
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
    @Test
    fun onSend_persistsUserAndAssistantMessagesAndDerivesTitle() = runTest {
        val repository = FakeConversationRepository()
        val viewModel = configuredViewModel(conversationRepository = repository)
        viewModel.onDraftChange("Say hello")

        viewModel.onSend()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        val conversationId = state.conversationId!!
        assertEquals("Say hello", state.conversationTitle)
        val persisted = repository.loadMessages(conversationId)
        assertEquals(listOf("Say hello", "Hello world"), persisted.map { it.content })
        assertEquals(MessageStatus.COMPLETED, persisted[1].status)
        assertEquals("Say hello", repository.getConversation(conversationId)?.title)
    }

    @Test
    fun onSend_failurePersistsFailedMessageAndRetryRegeneratesInPlace() = runTest {
        val repository = FakeConversationRepository()
        val provider = FakeAiProvider().apply {
            streamHandler = {
                flow {
                    throw AiProviderException(AiErrorKind.RATE_LIMITED, httpStatus = 429)
                }
            }
        }
        val viewModel = configuredViewModel(provider = provider, conversationRepository = repository)
        viewModel.onDraftChange("hello")
        viewModel.onSend()
        advanceUntilIdle()

        val conversationId = viewModel.uiState.value.conversationId!!
        val failedUi = viewModel.uiState.value.messages.last()
        assertTrue(failedUi.isFailed)
        val persistedAfterFailure = repository.loadMessages(conversationId)
        assertEquals(2, persistedAfterFailure.size)
        assertEquals(MessageStatus.FAILED, persistedAfterFailure[1].status)
        assertEquals(failedUi.id, persistedAfterFailure[1].id)

        provider.streamHandler = {
            flowOf(ChatStreamEvent.Delta("recovered"), ChatStreamEvent.Completed("stop"))
        }
        viewModel.onRetry(failedUi.id)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.messages.size)
        assertEquals(failedUi.id, state.messages[1].id)
        assertEquals("recovered", state.messages[1].content)
        assertFalse(state.messages[1].isFailed)
        val persistedAfterRetry = repository.loadMessages(conversationId)
        assertEquals(2, persistedAfterRetry.size)
        assertEquals(MessageStatus.COMPLETED, persistedAfterRetry[1].status)
        assertEquals("recovered", persistedAfterRetry[1].content)
        // Retry context contains only the completed user message.
        assertEquals(
            listOf("hello"),
            provider.chatRequests.last().messages.map { it.content },
        )
    }

    @Test
    fun reopeningViewModel_restoresLatestConversationAndSendsWithItsHistory() = runTest {
        val repository = FakeConversationRepository()
        val provider = FakeAiProvider()
        val first = configuredViewModel(provider = provider, conversationRepository = repository)
        first.onDraftChange("first question")
        first.onSend()
        advanceUntilIdle()
        val conversationId = first.uiState.value.conversationId!!

        val reopened = configuredViewModel(provider = provider, conversationRepository = repository)
        advanceUntilIdle()

        assertEquals(conversationId, reopened.uiState.value.conversationId)
        assertEquals(
            listOf("first question", "Hello world"),
            reopened.uiState.value.messages.map { it.content },
        )

        reopened.onDraftChange("follow up")
        reopened.onSend()
        advanceUntilIdle()

        assertEquals(
            listOf("first question", "Hello world", "follow up"),
            provider.chatRequests.last().messages.map { it.content },
        )
    }

    @Test
    fun newConversation_startsFreshWithoutOverwritingPrevious() = runTest {
        val repository = FakeConversationRepository()
        val viewModel = configuredViewModel(conversationRepository = repository)
        viewModel.onDraftChange("first")
        viewModel.onSend()
        advanceUntilIdle()
        val firstId = viewModel.uiState.value.conversationId!!

        viewModel.onNewConversation()
        assertNull(viewModel.uiState.value.conversationId)
        assertTrue(viewModel.uiState.value.messages.isEmpty())

        viewModel.onDraftChange("second")
        viewModel.onSend()
        advanceUntilIdle()

        val secondId = viewModel.uiState.value.conversationId!!
        assertTrue(firstId != secondId)
        assertEquals(listOf("first", "Hello world"), repository.loadMessages(firstId).map { it.content })
        assertEquals(listOf("second", "Hello world"), repository.loadMessages(secondId).map { it.content })
    }

    @Test
    fun openConversation_switchesActiveConversation() = runTest {
        val repository = FakeConversationRepository()
        val first = configuredViewModel(conversationRepository = repository)
        first.onDraftChange("alpha")
        first.onSend()
        advanceUntilIdle()
        val firstId = first.uiState.value.conversationId!!
        first.onNewConversation()
        first.onDraftChange("beta")
        first.onSend()
        advanceUntilIdle()
        val secondId = first.uiState.value.conversationId!!
        assertEquals(secondId, first.uiState.value.conversationId)

        first.onOpenConversation(firstId)
        advanceUntilIdle()

        assertEquals(firstId, first.uiState.value.conversationId)
        assertEquals(listOf("alpha", "Hello world"), first.uiState.value.messages.map { it.content })
    }

    @Test
    fun historySearchAndManagementActions_updateRepository() = runTest {
        val repository = FakeConversationRepository()
        val viewModel = configuredViewModel(conversationRepository = repository)
        viewModel.onDraftChange("findable needle text")
        viewModel.onSend()
        advanceUntilIdle()
        val conversationId = viewModel.uiState.value.conversationId!!

        viewModel.onHistorySearchChange("needle")
        advanceUntilIdle()
        assertEquals(
            listOf(conversationId),
            viewModel.uiState.value.historySearchResults.map { it.conversation.id },
        )

        viewModel.onRenameConversation(conversationId, "Renamed topic")
        advanceUntilIdle()
        assertEquals("Renamed topic", repository.getConversation(conversationId)?.title)

        viewModel.onSetArchived(conversationId, true)
        advanceUntilIdle()
        assertEquals(true, repository.getConversation(conversationId)?.isArchived)

        viewModel.onRequestDeleteConversation(conversationId)
        assertEquals(conversationId, viewModel.uiState.value.pendingDeleteConversationId)
        viewModel.onConfirmDeleteConversation()
        advanceUntilIdle()
        assertNull(repository.getConversation(conversationId))
        assertNull(viewModel.uiState.value.conversationId)
        assertTrue(viewModel.uiState.value.messages.isEmpty())
    }
}
