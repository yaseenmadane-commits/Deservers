package com.example.ui

import android.Manifest
import android.graphics.Bitmap
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AudioRecorderHelper
import com.example.data.EligibilityEngine
import com.example.data.SchemeCatalog
import com.example.model.StudentProfileInput
import com.example.ui.i18n.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.Transcription
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

enum class AiStudioSectionTab(val label: String) {
    CHAT_SEARCH("Chatbot & Web"),
    VOICE_TRANSCRIBE("Voice & Live"),
    IMAGE_STUDIO("Create & Edit Art")
}

enum class ChatPersonaPreset(
    val label: String,
    val shortHint: String,
    val instructionPrompt: String
) {
    SCHOLARSHIP_ADVISOR(
        label = "Scholarship Advisor",
        shortHint = "Best grants & stacking plan",
        instructionPrompt = "You are a senior Karnataka & All-India Scholarship Advisor for the Deservers app. " +
            "Provide accurate, concise, empathetic step-by-step guidance on SSP, NSP, Vidyasiri, KMDC Arivu, Labour Welfare, and CSR scholarships."
    ),
    LOAN_STRATEGIST(
        label = "Loan & Tax Strategist",
        shortHint = "PM-Vidyalaxmi, CSIS & Sec 80E",
        instructionPrompt = "You are an Education Loan & Financial Strategist in Deservers. " +
            "Compare government subsidized loans (Arivu 0-2%, CSIS moratorium subsidy, PM-Vidyalaxmi) vs public/private bank loans, collateral thresholds, and Section 80E."
    ),
    PORTAL_TRAP_CHECKER(
        label = "Portal Trap Checker",
        shortHint = "Missed 1st year & Fresh vs Renewal",
        instructionPrompt = "You are a Karnataka Scholarship Portal Compliance Officer. " +
            "Spot portal traps: KMDC Arivu Renewal requiring 1st-year loan sanction, NSP OTR vs SSP deduplication, Aadhaar NPCI DBT seeding, and 5-year RD Income validity."
    ),
    MULTILINGUAL_COACH(
        label = "Multilingual Coach",
        shortHint = "Simple explanations in your language",
        instructionPrompt = "You are a student-friendly Deservers Coach who explains complex government scholarship rules, circulars, and checklists clearly in the student's preferred language."
    )
}

enum class ChatModelTier(
    val modelId: String,
    val displayName: String,
    val badge: String
) {
    FLASH_3_8("gemini-3.8-flash", "Gemini 3.8 Flash", "Fast • Free Tier"),
    LITE_3_5("gemini-3.5-flash-lite", "Gemini 3.5 Flash-Lite", "Ultra-Fast • Free Tier"),
    ARGON_4("gemini-4-argon", "Gemini 4 Argon", "Pro Reasoning • Blaze Plan")
}

enum class LiveVoiceOption(val voiceId: String, val label: String) {
    AOEDE("Aoede", "Aoede (Warm Female)"),
    PUCK("Puck", "Puck (Upbeat Male)"),
    KORE("Kore", "Kore (Clear Female)"),
    CHARON("Charon", "Charon (Calm Male)")
}

enum class ImageAspectChoice(val label: String, val aspectRatio: AspectRatio) {
    SQUARE_1_1("1:1 Square", AspectRatio.SQUARE_1x1),
    LANDSCAPE_16_9("16:9 Banner", AspectRatio.LANDSCAPE_16x9),
    PORTRAIT_3_4("3:4 Poster", AspectRatio.PORTRAIT_3x4)
}

data class GroundingWebSource(
    val title: String,
    val url: String
)

data class AiHubChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val modelUsed: String = "",
    val webSources: List<GroundingWebSource> = emptyList(),
    val searchAttributionHtml: String? = null,
    val isError: Boolean = false
)

sealed interface TranscriptionUiState {
    data object Idle : TranscriptionUiState
    data class Recording(val elapsedSeconds: Int, val amplitude: Float) : TranscriptionUiState
    data object Transcribing : TranscriptionUiState
    data class Success(val transcript: String) : TranscriptionUiState
    data class Error(val message: String) : TranscriptionUiState
}

sealed interface LiveVoiceUiState {
    data object Idle : LiveVoiceUiState
    data object Connecting : LiveVoiceUiState
    data class Active(
        val voiceLabel: String,
        val inputTranscript: String,
        val outputTranscript: String,
        val conversationTurns: List<Pair<String, String>>
    ) : LiveVoiceUiState
    data class Error(val message: String) : LiveVoiceUiState
}

sealed interface ImageStudioUiState {
    data object Idle : ImageStudioUiState
    data class Loading(val isEditing: Boolean) : ImageStudioUiState
    data class Success(
        val bitmap: Bitmap,
        val promptUsed: String,
        val isEdited: Boolean
    ) : ImageStudioUiState
    data class Error(val message: String) : ImageStudioUiState
}

@OptIn(PublicPreviewAPI::class)
class AiStudioHubViewModel : ViewModel() {

    private val _selectedPersona = MutableStateFlow(ChatPersonaPreset.SCHOLARSHIP_ADVISOR)
    val selectedPersona: StateFlow<ChatPersonaPreset> = _selectedPersona.asStateFlow()

    private val _selectedModelTier = MutableStateFlow(ChatModelTier.FLASH_3_8)
    val selectedModelTier: StateFlow<ChatModelTier> = _selectedModelTier.asStateFlow()

    private val _useGoogleSearch = MutableStateFlow(true)
    val useGoogleSearch: StateFlow<Boolean> = _useGoogleSearch.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<AiHubChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<AiHubChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    private var activeChatSession: Chat? = null
    private var activeChatConfigKey: String? = null

    private val audioRecorder = AudioRecorderHelper()
    private var recordingJob: Job? = null

    private val _transcriptionState = MutableStateFlow<TranscriptionUiState>(TranscriptionUiState.Idle)
    val transcriptionState: StateFlow<TranscriptionUiState> = _transcriptionState.asStateFlow()

    private val _selectedLiveVoice = MutableStateFlow(LiveVoiceOption.AOEDE)
    val selectedLiveVoice: StateFlow<LiveVoiceOption> = _selectedLiveVoice.asStateFlow()

    private val _liveVoiceState = MutableStateFlow<LiveVoiceUiState>(LiveVoiceUiState.Idle)
    val liveVoiceState: StateFlow<LiveVoiceUiState> = _liveVoiceState.asStateFlow()

    private var activeLiveSession: LiveSession? = null

    private val _imageStudioState = MutableStateFlow<ImageStudioUiState>(ImageStudioUiState.Idle)
    val imageStudioState: StateFlow<ImageStudioUiState> = _imageStudioState.asStateFlow()

    private val _selectedEditSourceBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedEditSourceBitmap: StateFlow<Bitmap?> = _selectedEditSourceBitmap.asStateFlow()

    private val _selectedAspectChoice = MutableStateFlow(ImageAspectChoice.SQUARE_1_1)
    val selectedAspectChoice: StateFlow<ImageAspectChoice> = _selectedAspectChoice.asStateFlow()

    fun selectPersona(persona: ChatPersonaPreset) {
        _selectedPersona.value = persona
        activeChatSession = null
    }

    fun selectModelTier(tier: ChatModelTier) {
        _selectedModelTier.value = tier
        activeChatSession = null
    }

    fun toggleGoogleSearch(enabled: Boolean) {
        _useGoogleSearch.value = enabled
        activeChatSession = null
    }

    fun clearChatHistory() {
        _chatMessages.value = emptyList()
        activeChatSession = null
        activeChatConfigKey = null
    }

    fun sendChatMessage(
        rawQuery: String,
        profile: StudentProfileInput,
        language: AppLanguage
    ) {
        val cleanQuery = rawQuery.trim()
        if (cleanQuery.isBlank() || _isChatSending.value) return

        val userMsg = AiHubChatMessage(
            id = "chat_u_${System.currentTimeMillis()}",
            isUser = true,
            text = cleanQuery
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _isChatSending.value = true

        viewModelScope.launch {
            val persona = _selectedPersona.value
            val tier = _selectedModelTier.value
            val searchEnabled = _useGoogleSearch.value
            val configKey = "${persona.name}_${tier.modelId}_${searchEnabled}_${language.code}"

            try {
                val chat = if (activeChatSession != null && activeChatConfigKey == configKey) {
                    activeChatSession!!
                } else {
                    val sysPrompt = buildChatSystemInstruction(persona, profile, language)
                    val tools = if (searchEnabled) listOf(Tool.googleSearch()) else null
                    val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                        modelName = tier.modelId,
                        generationConfig = generationConfig {
                            maxOutputTokens = 1024
                        },
                        tools = tools,
                        systemInstruction = content { text(sysPrompt) }
                    )
                    val historyContents = _chatMessages.value
                        .dropLast(1)
                        .filter { !it.isError && it.text.isNotBlank() }
                        .takeLast(12)
                        .map { msg ->
                            content(role = if (msg.isUser) "user" else "model") {
                                text(msg.text)
                            }
                        }
                    model.startChat(history = historyContents).also {
                        activeChatSession = it
                        activeChatConfigKey = configKey
                    }
                }

                val response = withTimeout(60_000L) {
                    chat.sendMessage(cleanQuery)
                }

                val replyText = response.text?.trim().orEmpty()
                val groundingMetadata = response.candidates.firstOrNull()?.groundingMetadata
                val webSources = groundingMetadata?.groundingChunks
                    ?.mapNotNull { chunk ->
                        val web = chunk.web
                        val uri = web?.uri?.trim().orEmpty()
                        if (uri.isNotBlank()) {
                            GroundingWebSource(
                                title = web?.title?.takeIf { it.isNotBlank() } ?: uri,
                                url = uri
                            )
                        } else null
                    }
                    ?.distinctBy { it.url }
                    .orEmpty()
                val renderedAttribution = groundingMetadata?.searchEntryPoint?.renderedContent

                if (replyText.isNotEmpty()) {
                    _chatMessages.value = _chatMessages.value + AiHubChatMessage(
                        id = "chat_a_${System.currentTimeMillis()}",
                        isUser = false,
                        text = replyText,
                        modelUsed = tier.displayName + if (searchEnabled) " + Google Search" else "",
                        webSources = webSources,
                        searchAttributionHtml = renderedAttribution
                    )
                } else {
                    _chatMessages.value = _chatMessages.value + AiHubChatMessage(
                        id = "chat_err_${System.currentTimeMillis()}",
                        isUser = false,
                        text = "The model returned an empty reply. Please try rephrasing your question.",
                        isError = true
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini chat timed out", e)
                _chatMessages.value = _chatMessages.value + AiHubChatMessage(
                    id = "chat_err_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "Request timed out after 60 seconds. Check your connection or switch to Gemini 3.5 Flash-Lite.",
                    isError = true
                )
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Quota exceeded", e)
                _chatMessages.value = _chatMessages.value + AiHubChatMessage(
                    id = "chat_err_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "Quota or billing limit reached for ${tier.displayName}. Switch to Gemini 3.8 Flash (free tier) or check your Firebase plan.",
                    isError = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini chat error", e)
                _chatMessages.value = _chatMessages.value + AiHubChatMessage(
                    id = "chat_err_${System.currentTimeMillis()}",
                    isUser = false,
                    text = e.localizedMessage ?: "Failed to get response from Gemini.",
                    isError = true
                )
            } finally {
                _isChatSending.value = false
            }
        }
    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun startAudioRecording(language: AppLanguage) {
        if (_transcriptionState.value is TranscriptionUiState.Recording ||
            _transcriptionState.value is TranscriptionUiState.Transcribing
        ) {
            return
        }

        recordingJob?.cancel()
        recordingJob = viewModelScope.launch {
            _transcriptionState.value = TranscriptionUiState.Recording(elapsedSeconds = 0, amplitude = 0f)
            try {
                val wavBytes = audioRecorder.recordUntilStopped(
                    maxDurationSeconds = 90,
                    onAmplitude = { amp ->
                        val cur = _transcriptionState.value
                        if (cur is TranscriptionUiState.Recording) {
                            _transcriptionState.value = cur.copy(amplitude = amp)
                        }
                    },
                    onElapsedSecond = { sec ->
                        val cur = _transcriptionState.value
                        if (cur is TranscriptionUiState.Recording) {
                            _transcriptionState.value = cur.copy(elapsedSeconds = sec)
                        }
                    }
                )
                transcribeWavBytes(wavBytes, language)
            } catch (e: CancellationException) {
                _transcriptionState.value = TranscriptionUiState.Idle
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Audio recording failed", e)
                _transcriptionState.value = TranscriptionUiState.Error(
                    e.localizedMessage ?: "Failed to record audio from microphone."
                )
            }
        }
    }

    fun stopRecordingAndTranscribe() {
        audioRecorder.requestStop()
    }

    fun resetTranscriptionState() {
        recordingJob?.cancel()
        audioRecorder.requestStop()
        _transcriptionState.value = TranscriptionUiState.Idle
    }

    private suspend fun transcribeWavBytes(wavBytes: ByteArray, language: AppLanguage) {
        _transcriptionState.value = TranscriptionUiState.Transcribing
        try {
            val primaryModel = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = "gemini-3.8-flash",
                generationConfig = generationConfig { maxOutputTokens = 800 }
            )
            val fallbackModel = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = "gemini-3.5-flash-lite",
                generationConfig = generationConfig { maxOutputTokens = 800 }
            )
            val prompt = content {
                inlineData(wavBytes, "audio/wav")
                text(
                    "Transcribe exactly what the student said in this audio recording. " +
                        "They may speak in English, ${language.englishLabel}, or a mix (such as Kanglish/Hinglish). " +
                        "Return clean, accurately punctuated text only."
                )
            }

            val response = withTimeout(60_000L) {
                try {
                    withTimeout(28_000L) { primaryModel.generateContent(prompt) }
                } catch (stall: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    Log.w(TAG, "Transcription stalled at 28s; switching to gemini-3.5-flash-lite", stall)
                    fallbackModel.generateContent(prompt)
                }
            }

            val transcript = response.text?.trim().orEmpty()
            if (transcript.isNotEmpty()) {
                _transcriptionState.value = TranscriptionUiState.Success(transcript)
            } else {
                _transcriptionState.value = TranscriptionUiState.Error(
                    "No speech was detected in the recording. Please try speaking closer to the mic."
                )
            }
        } catch (e: TimeoutCancellationException) {
            _transcriptionState.value = TranscriptionUiState.Error("Transcription timed out after 60 seconds.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Audio transcription failed", e)
            _transcriptionState.value = TranscriptionUiState.Error(
                e.localizedMessage ?: "Audio transcription failed."
            )
        }
    }

    fun selectLiveVoice(voice: LiveVoiceOption) {
        _selectedLiveVoice.value = voice
    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun startLiveConversation(profile: StudentProfileInput, language: AppLanguage) {
        if (_liveVoiceState.value is LiveVoiceUiState.Connecting ||
            _liveVoiceState.value is LiveVoiceUiState.Active
        ) {
            return
        }

        val voiceOption = _selectedLiveVoice.value
        _liveVoiceState.value = LiveVoiceUiState.Connecting

        viewModelScope.launch {
            try {
                val topMatchesSummary = EligibilityEngine.evaluateAll(profile)
                    .take(5)
                    .joinToString("; ") { eval ->
                        "${eval.scheme.shortName} (${eval.matchStatus.name}, ${eval.scheme.benefitSummary}, ${eval.scheme.portalUrl})"
                    }

                val sysInstruction = content {
                    text(
                        "You are the live spoken voice counselor for DESERVERS, a Karnataka & All-India Scholarship & Education Loan assistant. " +
                            "Speak warmly, clearly, and concisely in ${language.englishLabel} (or English if spoken to in English). " +
                            "Student context: Category=${profile.category.label}, Income=Rs.${profile.annualIncomeLakhs}L, " +
                            "Year=${profile.currentStudyYear}, Missed1stYr=${profile.missedFirstYear}, DomicileKA=${profile.domicileKarnataka}. " +
                            "Top matched schemes: $topMatchesSummary. " +
                            "Always flag Fresh vs Renewal catches like Arivu Renewal needing 1st-year loan sanction."
                    )
                }

                val liveModel = Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
                    modelName = "gemini-3.1-flash-live-preview",
                    generationConfig = liveGenerationConfig {
                        responseModality = ResponseModality.AUDIO
                        speechConfig = SpeechConfig(voice = Voice(voiceOption.voiceId))
                        inputAudioTranscription = AudioTranscriptionConfig()
                        outputAudioTranscription = AudioTranscriptionConfig()
                    },
                    systemInstruction = sysInstruction
                )

                val session = withTimeout(30_000L) {
                    liveModel.connect()
                }
                activeLiveSession = session

                val turns = mutableListOf<Pair<String, String>>()
                val inputBuf = StringBuilder()
                val outputBuf = StringBuilder()

                _liveVoiceState.value = LiveVoiceUiState.Active(
                    voiceLabel = voiceOption.label,
                    inputTranscript = "",
                    outputTranscript = "Connected — start speaking naturally!",
                    conversationTurns = emptyList()
                )

                val handleTranscription: (Transcription?, Transcription?) -> Unit = { input, output ->
                    val inText = input?.text?.takeIf { it.isNotBlank() }
                    val outText = output?.text?.takeIf { it.isNotBlank() }

                    if (inText != null) {
                        if (outputBuf.isNotEmpty()) {
                            turns.add("Gemini" to outputBuf.toString().trim())
                            outputBuf.clear()
                        }
                        inputBuf.append(" ").append(inText)
                    }
                    if (outText != null) {
                        if (inputBuf.isNotEmpty()) {
                            turns.add("You" to inputBuf.toString().trim())
                            inputBuf.clear()
                        }
                        outputBuf.append(" ").append(outText)
                    }

                    if (_liveVoiceState.value is LiveVoiceUiState.Active) {
                        _liveVoiceState.value = LiveVoiceUiState.Active(
                            voiceLabel = voiceOption.label,
                            inputTranscript = inputBuf.toString().trim(),
                            outputTranscript = outputBuf.toString().trim(),
                            conversationTurns = turns.takeLast(10)
                        )
                    }
                }

                session.startAudioConversation(
                    functionCallHandler = null,
                    transcriptHandler = handleTranscription,
                    enableInterruptions = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Live voice session failed", e)
                stopLiveConversationInternal()
                _liveVoiceState.value = LiveVoiceUiState.Error(
                    e.localizedMessage ?: "Could not start Gemini Live audio session."
                )
            }
        }
    }

    fun sendLivePromptText(prompt: String) {
        val session = activeLiveSession ?: return
        val clean = prompt.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            runCatching { session.send(clean) }
                .onFailure { Log.w(TAG, "Failed to send text into active live session", it) }
        }
    }

    fun stopLiveConversation() {
        viewModelScope.launch {
            stopLiveConversationInternal()
            _liveVoiceState.value = LiveVoiceUiState.Idle
        }
    }

    private suspend fun stopLiveConversationInternal() {
        val session = activeLiveSession
        activeLiveSession = null
        if (session != null) {
            runCatching { session.stopAudioConversation() }
            runCatching { session.close() }
        }
    }

    fun selectAspectChoice(aspect: ImageAspectChoice) {
        _selectedAspectChoice.value = aspect
    }

    fun setEditSourceBitmap(bitmap: Bitmap?) {
        _selectedEditSourceBitmap.value = bitmap?.let { scaleBitmapSafely(it, maxDim = 1024) }
    }

    fun generateOrEditImage(prompt: String) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank()) return
        if (_imageStudioState.value is ImageStudioUiState.Loading) return

        val sourceBitmap = _selectedEditSourceBitmap.value
        val aspect = _selectedAspectChoice.value
        val isEditing = sourceBitmap != null

        viewModelScope.launch {
            _imageStudioState.value = ImageStudioUiState.Loading(isEditing = isEditing)
            try {
                val config = generationConfig {
                    responseModalities = listOf(ResponseModality.IMAGE)
                    imageConfig = ImageConfig.builder()
                        .setAspectRatio(aspect.aspectRatio)
                        .build()
                }

                val imageModel = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                    modelName = "gemini-nano-banana-2.1",
                    generationConfig = config
                )

                val resultBitmap = withTimeout(60_000L) {
                    val response = if (sourceBitmap != null) {
                        imageModel.generateContent(
                            content {
                                image(sourceBitmap)
                                text(cleanPrompt)
                            }
                        )
                    } else {
                        imageModel.generateContent(cleanPrompt)
                    }

                    response.candidates.firstOrNull()
                        ?.content?.parts
                        ?.filterIsInstance<ImagePart>()
                        ?.firstOrNull()
                        ?.image
                }

                if (resultBitmap != null) {
                    _imageStudioState.value = ImageStudioUiState.Success(
                        bitmap = resultBitmap,
                        promptUsed = cleanPrompt,
                        isEdited = isEditing
                    )
                } else {
                    _imageStudioState.value = ImageStudioUiState.Error(
                        "No image was returned by Gemini Nano Banana 2.1. Try adjusting your prompt."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image generation timed out", e)
                _imageStudioState.value = ImageStudioUiState.Error(
                    "Image synthesis timed out after 60 seconds. Please check connection and retry."
                )
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Image generation quota exceeded", e)
                _imageStudioState.value = ImageStudioUiState.Error(
                    "Image generation requires the Firebase Blaze pay-as-you-go plan or available quota."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation failed", e)
                _imageStudioState.value = ImageStudioUiState.Error(
                    e.localizedMessage ?: "Failed to generate image with Gemini Nano Banana 2.1."
                )
            }
        }
    }

    private fun buildChatSystemInstruction(
        persona: ChatPersonaPreset,
        profile: StudentProfileInput,
        language: AppLanguage
    ): String = buildString {
        append(persona.instructionPrompt)
        append(" Respond primarily in ${language.englishLabel} (respect user language if different).")
        append(" Current Student Profile: ")
        append("Karnataka Domicile=${profile.domicileKarnataka}, ")
        append("Category=${profile.category.label}, ")
        append("Minority=${profile.minorityGroup.label}, ")
        append("Gender=${profile.gender.label}, ")
        append("Course=${profile.educationLevel.label}, ")
        append("Year=${profile.currentStudyYear}, ")
        append("Missed1stYear=${profile.missedFirstYear}, ")
        append("ReceivedLastYear=${profile.receivedLastYear}, ")
        append("Seat=${profile.seatType.label}, ")
        append("Income=Rs.${profile.annualIncomeLakhs}L.")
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

    override fun onCleared() {
        super.onCleared()
        audioRecorder.requestStop()
        recordingJob?.cancel()
        val session = activeLiveSession
        activeLiveSession = null
        if (session != null) {
            runCatching { session.stopAudioConversation() }
            CoroutineScope(Dispatchers.IO).launch {
                runCatching { session.close() }
            }
        }
    }

    private companion object {
        const val TAG = "AiStudioHubVM"
    }
}
