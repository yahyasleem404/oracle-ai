package com.yahyasleem.oracle.feature.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yahyasleem.oracle.domain.ai.AiProvider
import com.yahyasleem.oracle.domain.ai.AiProviderException
import com.yahyasleem.oracle.domain.ai.ApiKeyStore
import com.yahyasleem.oracle.domain.ai.ChatMessage
import com.yahyasleem.oracle.domain.ai.ChatRequest
import com.yahyasleem.oracle.domain.ai.ChatRole
import com.yahyasleem.oracle.domain.ai.ChatStreamEvent
import com.yahyasleem.oracle.domain.ai.SelectedModelStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Maximum Core draft length in UTF-16 code units.
 *
 * 4,000 matches the terminal's per-entry bound and keeps the draft comfortably
 * within Android saved-state limits without introducing durable document
 * storage. [SavedStateHandle] exists only for activity-recreation/restoration;
 * it is not durable document storage.
 */
const val CORE_MAX_DRAFT_LENGTH = 4_000

/** Upper bound on retained in-memory conversation messages. */
const val CORE_MAX_MESSAGES = 100

/** Upper bound on a single streamed assistant message, in UTF-16 units. */
const val CORE_MAX_ASSISTANT_CHARS = 32_000

enum class ChatUiRole {
    USER,
    ASSISTANT,
}

data class ChatUiMessage(
    val role: ChatUiRole,
    val content: String,
    val isError: Boolean = false,
    val isStreaming: Boolean = false,
)

/**
 * Immutable Core state. Note there is deliberately no durable conversation
 * history in Phase 2: messages live in memory for this process (draft text
 * additionally survives activity recreation via [SavedStateHandle]);
 * durable history belongs to Phase 3.
 */
data class CoreUiState(
    val draft: String = "",
    val messages: List<ChatUiMessage> = emptyList(),
    val isSending: Boolean = false,
    val hasApiKey: Boolean = false,
    val selectedModelId: String? = null,
    val errorMessage: String? = null,
)

class CoreViewModel(
    private val provider: AiProvider,
    private val apiKeyStore: ApiKeyStore,
    private val selectedModelStore: SelectedModelStore,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        CoreUiState(
            draft = savedStateHandle.get<String>(KEY_DRAFT).orEmpty()
                .take(CORE_MAX_DRAFT_LENGTH),
            hasApiKey = apiKeyStore.hasApiKey(),
            selectedModelId = selectedModelStore.selectedModelId(),
        ),
    )
    val uiState: StateFlow<CoreUiState> = _uiState.asStateFlow()

    private var sendJob: Job? = null

    fun onDraftChange(draft: String) {
        val boundedDraft = draft.take(CORE_MAX_DRAFT_LENGTH)
        val current = _uiState.value
        if (current.draft == boundedDraft) return
        savedStateHandle[KEY_DRAFT] = boundedDraft
        _uiState.value = current.copy(draft = boundedDraft, errorMessage = null)
    }

    /** Re-reads key/model configuration (e.g. after visiting Systems). */
    fun refreshConfiguration() {
        _uiState.update { current ->
            current.copy(
                hasApiKey = apiKeyStore.hasApiKey(),
                selectedModelId = selectedModelStore.selectedModelId(),
            )
        }
    }

    fun onSend() {
        val current = _uiState.value
        val text = current.draft.trim()
        if (text.isEmpty() || current.isSending) return

        val apiKey = apiKeyStore.loadApiKey()
        if (apiKey.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    hasApiKey = false,
                    errorMessage = "Add your OpenRouter API key in Systems → Intelligence " +
                        "to send messages.",
                )
            }
            return
        }
        val modelId = selectedModelStore.selectedModelId()
        if (modelId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    hasApiKey = true,
                    selectedModelId = null,
                    errorMessage = "Select a model in Systems → Intelligence before sending.",
                )
            }
            return
        }

        val history = (current.messages
            .filter { !it.isError && !it.isStreaming }
            .map { message ->
                ChatMessage(
                    role = if (message.role == ChatUiRole.USER) ChatRole.USER else ChatRole.ASSISTANT,
                    content = message.content,
                )
            } + ChatMessage(ChatRole.USER, text))
            .takeLast(CORE_MAX_MESSAGES)

        val withUserMessage = (current.messages +
            ChatUiMessage(ChatUiRole.USER, text) +
            ChatUiMessage(ChatUiRole.ASSISTANT, content = "", isStreaming = true))
            .takeLast(CORE_MAX_MESSAGES)
        savedStateHandle[KEY_DRAFT] = ""
        _uiState.value = current.copy(
            draft = "",
            messages = withUserMessage,
            isSending = true,
            hasApiKey = true,
            selectedModelId = modelId,
            errorMessage = null,
        )

        sendJob = viewModelScope.launch {
            val assistantText = StringBuilder()
            try {
                provider.streamChat(ChatRequest(modelId, history), apiKey).collect { event ->
                    when (event) {
                        is ChatStreamEvent.Delta -> {
                            assistantText.append(event.text)
                            if (assistantText.length > CORE_MAX_ASSISTANT_CHARS) {
                                assistantText.setLength(CORE_MAX_ASSISTANT_CHARS)
                            }
                            updateStreamingMessage(assistantText.toString())
                        }
                        is ChatStreamEvent.Completed -> Unit
                    }
                }
                finishStreamingMessage()
            } catch (e: CancellationException) {
                finishCancelledMessage(assistantText.toString())
                throw e
            } catch (e: AiProviderException) {
                finishWithError(assistantText.toString(), friendlyAiErrorMessage(e))
            } catch (e: Exception) {
                finishWithError(
                    assistantText.toString(),
                    "The chat request failed. Try again.",
                )
            }
        }
    }

    fun onCancel() {
        sendJob?.cancel()
    }

    override fun onCleared() {
        sendJob?.cancel()
        super.onCleared()
    }

    private fun updateStreamingMessage(content: String) {
        _uiState.update { current ->
            current.copy(messages = current.messages.replaceStreaming(content))
        }
    }

    private fun finishStreamingMessage() {
        _uiState.update { current ->
            current.copy(
                messages = current.messages.replaceStreaming(
                    current.messages.lastStreamingContent(),
                    isStreaming = false,
                ),
                isSending = false,
            )
        }
    }

    private fun finishCancelledMessage(partialContent: String) {
        _uiState.update { current ->
            val messages = if (partialContent.isBlank()) {
                current.messages.filter { !it.isStreaming }
            } else {
                current.messages.replaceStreaming(partialContent, isStreaming = false)
            }
            current.copy(messages = messages, isSending = false)
        }
    }

    private fun finishWithError(partialContent: String, friendlyMessage: String) {
        _uiState.update { current ->
            val messages = if (partialContent.isBlank()) {
                current.messages.replaceStreaming(
                    friendlyMessage,
                    isError = true,
                    isStreaming = false,
                )
            } else {
                current.messages.replaceStreaming(partialContent, isStreaming = false)
            }
            current.copy(messages = messages, isSending = false, errorMessage = friendlyMessage)
        }
    }

    private fun List<ChatUiMessage>.replaceStreaming(
        content: String,
        isError: Boolean = false,
        isStreaming: Boolean = true,
    ): List<ChatUiMessage> {
        val index = indexOfLast { it.isStreaming }
        if (index < 0) return this
        return toMutableList().apply {
            this[index] = this[index].copy(
                content = content,
                isError = isError,
                isStreaming = isStreaming,
            )
        }
    }

    private fun List<ChatUiMessage>.lastStreamingContent(): String =
        lastOrNull { it.isStreaming }?.content.orEmpty()

    private companion object {
        const val KEY_DRAFT = "core_draft"
    }
}
