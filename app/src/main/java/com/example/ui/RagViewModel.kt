package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.rag.CustomCircularDoc
import com.example.data.rag.RagCitedSource
import com.example.data.rag.RagPipelineMetrics
import com.example.data.rag.ScholarshipRagPipeline
import com.example.model.SchemeUpdateDoc
import com.example.model.StudentProfileInput
import com.example.ui.i18n.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

data class RagChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val citedSources: List<RagCitedSource> = emptyList(),
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)

sealed interface RagInferenceState {
    data object Idle : RagInferenceState
    data object Retrieving : RagInferenceState
    data class Streaming(val messageId: String) : RagInferenceState
    data class Error(val message: String) : RagInferenceState
}

class RagViewModel(
    private val pipeline: ScholarshipRagPipeline = ScholarshipRagPipeline()
) : ViewModel() {

    private val ragSystemInstruction by lazy {
        content {
            text(
                "You are the DESERVERS Scholarship & Education Loan RAG Assistant for Karnataka & All-India students. " +
                    "Base eligibility, income caps, Fresh vs Renewal rules, and official URLs strictly on the retrieved [SOURCE] blocks and Deterministic Profile Check. " +
                    "Never claim a co-ed scheme is 'Girls Only'. Never contradict a Deterministic Profile Check. " +
                    "Always include exact official portal URL(s) and flag portal traps (such as Arivu Renewal when 1st year was missed, or NSP OTR deduplication with SSP). " +
                    "Keep answers concise, structured with short bullet points, and actionable."
            )
        }
    }

    private val model by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                maxOutputTokens = 900
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = ragSystemInstruction
        )
    }

    private val fastFallbackModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                maxOutputTokens = 900
            },
            systemInstruction = ragSystemInstruction
        )
    }

    private val _messages = MutableStateFlow<List<RagChatMessage>>(emptyList())
    val messages: StateFlow<List<RagChatMessage>> = _messages.asStateFlow()

    private val _inferenceState = MutableStateFlow<RagInferenceState>(RagInferenceState.Idle)
    val inferenceState: StateFlow<RagInferenceState> = _inferenceState.asStateFlow()

    private val _pipelineMetrics = MutableStateFlow(pipeline.getMetrics())
    val pipelineMetrics: StateFlow<RagPipelineMetrics> = _pipelineMetrics.asStateFlow()

    private val _customCirculars = MutableStateFlow<List<CustomCircularDoc>>(emptyList())
    val customCirculars: StateFlow<List<CustomCircularDoc>> = _customCirculars.asStateFlow()

    private val _pipelineStatusNote = MutableStateFlow<String?>(null)
    val pipelineStatusNote: StateFlow<String?> = _pipelineStatusNote.asStateFlow()

    private var lastQuestionAsked: String? = null
    private var lastFocusSchemeId: String? = null

    fun askQuestion(
        query: String,
        profile: StudentProfileInput,
        language: AppLanguage,
        focusSchemeId: String? = null
    ) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) return
        if (_inferenceState.value is RagInferenceState.Retrieving ||
            _inferenceState.value is RagInferenceState.Streaming
        ) {
            return
        }

        lastQuestionAsked = cleanQuery
        lastFocusSchemeId = focusSchemeId

        val userMsg = RagChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = cleanQuery
        )
        val assistantMsgId = "a_${System.currentTimeMillis() + 1}"

        _messages.value = _messages.value + userMsg + RagChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true
        )

        runGroundedGeneration(
            assistantMsgId = assistantMsgId,
            userQuery = cleanQuery,
            profile = profile,
            language = language,
            focusSchemeId = focusSchemeId,
            isCircularSummaryTask = false
        )
    }

    fun ingestCircular(
        title: String,
        rawText: String,
        profile: StudentProfileInput,
        language: AppLanguage,
        autoSummarize: Boolean
    ) {
        try {
            val doc = pipeline.ingestCustomCircular(title, rawText)
            _customCirculars.value = pipeline.getCustomCirculars()
            _pipelineMetrics.value = pipeline.getMetrics()
            _pipelineStatusNote.value = "Indexed '${doc.title}' (${doc.chunkCount} chunks) into RAG knowledge base."

            if (autoSummarize) {
                val promptQuestion = "Summarize the circular '${doc.title}' and check how it affects my profile."
                val userMsg = RagChatMessage(
                    id = "u_${System.currentTimeMillis()}",
                    isUser = true,
                    text = promptQuestion
                )
                val assistantMsgId = "a_${System.currentTimeMillis() + 1}"
                _messages.value = _messages.value + userMsg + RagChatMessage(
                    id = assistantMsgId,
                    isUser = false,
                    text = "",
                    isStreaming = true
                )
                runGroundedGeneration(
                    assistantMsgId = assistantMsgId,
                    userQuery = "${doc.title} ${doc.content.take(300)}",
                    profile = profile,
                    language = language,
                    focusSchemeId = null,
                    isCircularSummaryTask = true
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to ingest circular", e)
            _pipelineStatusNote.value = e.localizedMessage ?: "Circular text is too short to index."
        }
    }

    fun removeCircular(circularId: String) {
        pipeline.removeCustomCircular(circularId)
        _customCirculars.value = pipeline.getCustomCirculars()
        _pipelineMetrics.value = pipeline.getMetrics()
        _pipelineStatusNote.value = "Removed circular from RAG index."
    }

    fun syncRemoteUpdates(updates: List<SchemeUpdateDoc>) {
        pipeline.syncLiveUpdates(updates)
        _pipelineMetrics.value = pipeline.getMetrics()
    }

    fun scanNoticeImage(
        bitmap: Bitmap,
        profile: StudentProfileInput,
        language: AppLanguage
    ) {
        if (_inferenceState.value is RagInferenceState.Retrieving ||
            _inferenceState.value is RagInferenceState.Streaming
        ) {
            return
        }

        val userMsg = RagChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = "Scan & analyze uploaded scholarship notice photo against my profile"
        )
        val assistantMsgId = "a_${System.currentTimeMillis() + 1}"
        _messages.value = _messages.value + userMsg + RagChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true
        )

        viewModelScope.launch {
            _inferenceState.value = RagInferenceState.Retrieving
            val (scaledBitmap, prompt) = withContext(Dispatchers.Default) {
                val scaled = scaleBitmapSafely(bitmap, maxDim = 1280)
                val p = pipeline.buildMultimodalNoticePrompt(profile, language)
                scaled to p
            }

            val multimodalInput = content {
                image(scaledBitmap)
                text(prompt)
            }

            _inferenceState.value = RagInferenceState.Streaming(assistantMsgId)
            val accumulated = StringBuilder()

            try {
                withTimeout(60_000L) {
                    val timedOutBeforeFirstToken = try {
                        withTimeout(28_000L) {
                            model.generateContentStream(multimodalInput).collect { chunk ->
                                val piece = chunk.text.orEmpty()
                                if (piece.isNotEmpty()) {
                                    accumulated.append(piece)
                                    updateAssistantMessage(
                                        messageId = assistantMsgId,
                                        text = accumulated.toString(),
                                        citedSources = emptyList(),
                                        isStreaming = true,
                                        isError = false
                                    )
                                }
                            }
                        }
                        false
                    } catch (innerTimeout: TimeoutCancellationException) {
                        currentCoroutineContext().ensureActive()
                        if (accumulated.isBlank()) {
                            Log.w(TAG, "Multimodal scan stalled at 28s; switching to gemini-3.5-flash-lite", innerTimeout)
                            true
                        } else {
                            throw innerTimeout
                        }
                    }

                    if (timedOutBeforeFirstToken) {
                        fastFallbackModel.generateContentStream(multimodalInput).collect { chunk ->
                            val piece = chunk.text.orEmpty()
                            if (piece.isNotEmpty()) {
                                accumulated.append(piece)
                                updateAssistantMessage(
                                    messageId = assistantMsgId,
                                    text = accumulated.toString(),
                                    citedSources = emptyList(),
                                    isStreaming = true,
                                    isError = false
                                )
                            }
                        }
                    }
                }

                val finalText = accumulated.toString().trim()
                if (finalText.isNotEmpty()) {
                    if (finalText.length >= 15) {
                        runCatching {
                            pipeline.ingestCustomCircular("Scanned Notice Photo", finalText)
                        }.onSuccess {
                            _customCirculars.value = pipeline.getCustomCirculars()
                            _pipelineMetrics.value = pipeline.getMetrics()
                            _pipelineStatusNote.value = "Scanned photo notice & indexed summary into RAG knowledge base."
                        }
                    }
                    updateAssistantMessage(
                        messageId = assistantMsgId,
                        text = finalText,
                        citedSources = emptyList(),
                        isStreaming = false,
                        isError = false
                    )
                    _inferenceState.value = RagInferenceState.Idle
                } else {
                    val emptyMsg = "Could not extract text from this notice image. Please try a clearer photo."
                    updateAssistantMessage(
                        messageId = assistantMsgId,
                        text = emptyMsg,
                        citedSources = emptyList(),
                        isStreaming = false,
                        isError = true
                    )
                    _inferenceState.value = RagInferenceState.Error(emptyMsg)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Notice photo scan timed out", e)
                val errMsg = "Image scan timed out after 60 seconds. Check connection and try again."
                updateAssistantMessage(
                    messageId = assistantMsgId,
                    text = errMsg,
                    citedSources = emptyList(),
                    isStreaming = false,
                    isError = true
                )
                _inferenceState.value = RagInferenceState.Error(errMsg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Notice photo scan failed", e)
                val errMsg = e.localizedMessage ?: "Failed to scan notice photo."
                updateAssistantMessage(
                    messageId = assistantMsgId,
                    text = errMsg,
                    citedSources = emptyList(),
                    isStreaming = false,
                    isError = true
                )
                _inferenceState.value = RagInferenceState.Error(errMsg)
            }
        }
    }

    private fun scaleBitmapSafely(bitmap: Bitmap, maxDim: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDim && height <= maxDim) return bitmap
        val ratio = width.toFloat() / height.toFloat()
        val (targetW, targetH) = if (width >= height) {
            maxDim to (maxDim / ratio).toInt().coerceAtLeast(1)
        } else {
            (maxDim * ratio).toInt().coerceAtLeast(1) to maxDim
        }
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    fun clearStatusNote() {
        _pipelineStatusNote.value = null
    }

    fun clearChat() {
        _messages.value = emptyList()
        _inferenceState.value = RagInferenceState.Idle
    }

    fun retryLastQuestion(profile: StudentProfileInput, language: AppLanguage) {
        val last = lastQuestionAsked ?: return
        askQuestion(last, profile, language, lastFocusSchemeId)
    }

    private fun runGroundedGeneration(
        assistantMsgId: String,
        userQuery: String,
        profile: StudentProfileInput,
        language: AppLanguage,
        focusSchemeId: String?,
        isCircularSummaryTask: Boolean
    ) {
        viewModelScope.launch {
            _inferenceState.value = RagInferenceState.Retrieving
            val (retrieval, groundedPrompt) = withContext(Dispatchers.Default) {
                val res = pipeline.retrieve(
                    query = userQuery,
                    profile = profile,
                    focusSchemeId = focusSchemeId,
                    topK = 4
                )
                val prompt = pipeline.buildGroundedPrompt(
                    userQuery = userQuery,
                    retrieval = res,
                    language = language,
                    isCircularSummaryTask = isCircularSummaryTask
                )
                res to prompt
            }
            _pipelineMetrics.value = pipeline.getMetrics()

            _inferenceState.value = RagInferenceState.Streaming(assistantMsgId)
            val accumulated = StringBuilder()

            try {
                withTimeout(60_000L) {
                    val timedOutBeforeFirstToken = try {
                        withTimeout(28_000L) {
                            model.generateContentStream(groundedPrompt).collect { chunk ->
                                val piece = chunk.text.orEmpty()
                                if (piece.isNotEmpty()) {
                                    accumulated.append(piece)
                                    updateAssistantMessage(
                                        messageId = assistantMsgId,
                                        text = accumulated.toString(),
                                        citedSources = retrieval.citedSources,
                                        isStreaming = true,
                                        isError = false
                                    )
                                }
                            }
                        }
                        false
                    } catch (innerTimeout: TimeoutCancellationException) {
                        currentCoroutineContext().ensureActive()
                        if (accumulated.isBlank()) {
                            Log.w(TAG, "Primary model stalled at 28s; switching to gemini-3.5-flash-lite", innerTimeout)
                            true
                        } else {
                            throw innerTimeout
                        }
                    }

                    if (timedOutBeforeFirstToken) {
                        fastFallbackModel.generateContentStream(groundedPrompt).collect { chunk ->
                            val piece = chunk.text.orEmpty()
                            if (piece.isNotEmpty()) {
                                accumulated.append(piece)
                                updateAssistantMessage(
                                    messageId = assistantMsgId,
                                    text = accumulated.toString(),
                                    citedSources = retrieval.citedSources,
                                    isStreaming = true,
                                    isError = false
                                )
                            }
                        }
                    }
                }
                val finalText = accumulated.toString().trim()
                if (finalText.isNotEmpty()) {
                    updateAssistantMessage(
                        messageId = assistantMsgId,
                        text = finalText,
                        citedSources = retrieval.citedSources,
                        isStreaming = false,
                        isError = false
                    )
                    _inferenceState.value = RagInferenceState.Idle
                } else {
                    val emptyMsg = "AI returned an empty response. Please try rephrasing your question."
                    updateAssistantMessage(
                        messageId = assistantMsgId,
                        text = emptyMsg,
                        citedSources = retrieval.citedSources,
                        isStreaming = false,
                        isError = true
                    )
                    _inferenceState.value = RagInferenceState.Error(emptyMsg)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "RAG generation timed out", e)
                val errMsg = "Request timed out after 60 seconds. Check connection and try again."
                updateAssistantMessage(
                    messageId = assistantMsgId,
                    text = errMsg,
                    citedSources = retrieval.citedSources,
                    isStreaming = false,
                    isError = true
                )
                _inferenceState.value = RagInferenceState.Error(errMsg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI Logic RAG generation failed", e)
                val errMsg = e.localizedMessage ?: "Failed to generate grounded response."
                updateAssistantMessage(
                    messageId = assistantMsgId,
                    text = errMsg,
                    citedSources = retrieval.citedSources,
                    isStreaming = false,
                    isError = true
                )
                _inferenceState.value = RagInferenceState.Error(errMsg)
            }
        }
    }

    private fun updateAssistantMessage(
        messageId: String,
        text: String,
        citedSources: List<RagCitedSource>,
        isStreaming: Boolean,
        isError: Boolean
    ) {
        _messages.value = _messages.value.map { msg ->
            if (msg.id == messageId) {
                msg.copy(
                    text = text,
                    citedSources = citedSources,
                    isStreaming = isStreaming,
                    isError = isError
                )
            } else {
                msg
            }
        }
    }

    private companion object {
        const val TAG = "DeserversRagVM"
    }
}
