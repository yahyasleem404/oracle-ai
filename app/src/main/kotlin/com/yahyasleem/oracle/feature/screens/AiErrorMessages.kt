package com.yahyasleem.oracle.feature.screens

import com.yahyasleem.oracle.domain.ai.AiErrorKind
import com.yahyasleem.oracle.domain.ai.AiProviderException

/**
 * User-visible, credential-free rendering of provider failures. Provider
 * messages/bodies are deliberately not surfaced: they can be verbose,
 * misleading, or echo request details.
 */
internal fun friendlyAiErrorMessage(error: AiProviderException): String = when (error.kind) {
    AiErrorKind.AUTHENTICATION_FAILED ->
        "OpenRouter rejected the saved API key. Re-enter it in Systems → Intelligence."
    AiErrorKind.RATE_LIMITED ->
        "OpenRouter rate-limited this request. Wait a moment and try again."
    AiErrorKind.PAYMENT_REQUIRED ->
        "OpenRouter reports insufficient credits for this key or model."
    AiErrorKind.SERVER_ERROR ->
        "The model provider failed to complete the response. Try again."
    AiErrorKind.CLIENT_ERROR ->
        "OpenRouter rejected the request. Check the selected model in Systems → Intelligence."
    AiErrorKind.CONNECTIVITY_FAILED ->
        "Couldn't reach OpenRouter. Check your connection and try again."
    AiErrorKind.MALFORMED_RESPONSE ->
        "Received an unreadable response from OpenRouter. Try again."
    AiErrorKind.UNKNOWN ->
        "OpenRouter request failed. Try again."
}
