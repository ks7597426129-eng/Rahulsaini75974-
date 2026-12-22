package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.VideoItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "StreamFreeAiVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface AiInsightUiState {
    data object Idle : AiInsightUiState
    data object Loading : AiInsightUiState
    data class Streaming(val text: String) : AiInsightUiState
    data class Success(val text: String) : AiInsightUiState
    data class Error(val message: String) : AiInsightUiState
}

class StreamFreeAiViewModel : ViewModel() {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (MINIMAL throws HTTP 400).
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val _statesByVideo = MutableStateFlow<Map<String, AiInsightUiState>>(emptyMap())
    val statesByVideo: StateFlow<Map<String, AiInsightUiState>> = _statesByVideo.asStateFlow()

    private fun setVideoState(videoId: String, state: AiInsightUiState) {
        _statesByVideo.update { it + (videoId to state) }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun summarizeVideo(video: VideoItem) {
        val prompt = """
            You are a concise, helpful video assistant inside an ad-free streaming app.
            Based on this video's metadata, write a crisp 3-bullet summary highlighting what viewers will learn or experience, followed by one suggested follow-up question. Keep it brief and clean (plain text, no markdown tables).

            Title: ${video.title}
            Channel: ${video.channel.name}
            Category: ${video.category.label}
            Duration: ${video.durationLabel}
            Description: ${video.description}
        """.trimIndent()
        streamPrompt(video.id, prompt)
    }

    fun askAboutVideo(video: VideoItem, question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return
        val prompt = """
            Answer the viewer's question clearly and concisely based on this video's context and general knowledge. Keep it under 120 words.

            Title: ${video.title}
            Channel: ${video.channel.name}
            Category: ${video.category.label}
            Description: ${video.description}

            Viewer question: $trimmed
        """.trimIndent()
        streamPrompt(video.id, prompt)
    }

    fun resetVideo(videoId: String) {
        setVideoState(videoId, AiInsightUiState.Idle)
    }

    private fun streamPrompt(videoId: String, prompt: String) {
        viewModelScope.launch {
            setVideoState(videoId, AiInsightUiState.Loading)
            try {
                val fullText = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            setVideoState(videoId, AiInsightUiState.Streaming(buffer.toString()))
                        }
                    }
                    buffer.toString()
                }
                if (fullText.isNotBlank()) {
                    setVideoState(videoId, AiInsightUiState.Success(fullText))
                } else {
                    setVideoState(videoId, AiInsightUiState.Error("Gemini returned an empty response."))
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini streaming timed out after fallback attempt", e)
                setVideoState(videoId, AiInsightUiState.Error("Request timed out. Please try again."))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini request failed", e)
                setVideoState(
                    videoId,
                    AiInsightUiState.Error(e.localizedMessage ?: "Unable to generate AI insight right now.")
                )
            }
        }
    }
}
