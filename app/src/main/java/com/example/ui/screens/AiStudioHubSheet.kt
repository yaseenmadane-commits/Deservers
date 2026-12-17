package com.example.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.StudentProfileInput
import com.example.ui.AiStudioHubViewModel
import com.example.ui.AiStudioSectionTab
import com.example.ui.i18n.LocalAppLanguage

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiStudioHubSheet(
    profile: StudentProfileInput,
    initialTab: AiStudioSectionTab,
    onOpenRagAssistant: () -> Unit,
    onDismiss: () -> Unit,
    hubViewModel: AiStudioHubViewModel = viewModel()
) {
    val language = LocalAppLanguage.current
    var activeSection by remember(initialTab) { mutableStateOf(initialTab) }
    var chatDraft by remember { mutableStateOf("") }

    val selectedPersona by hubViewModel.selectedPersona.collectAsStateWithLifecycle()
    val selectedTier by hubViewModel.selectedModelTier.collectAsStateWithLifecycle()
    val useGoogleSearch by hubViewModel.useGoogleSearch.collectAsStateWithLifecycle()
    val chatMessages by hubViewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatSending by hubViewModel.isChatSending.collectAsStateWithLifecycle()

    val transcriptionState by hubViewModel.transcriptionState.collectAsStateWithLifecycle()
    val selectedVoice by hubViewModel.selectedLiveVoice.collectAsStateWithLifecycle()
    val liveVoiceState by hubViewModel.liveVoiceState.collectAsStateWithLifecycle()

    val imageStudioState by hubViewModel.imageStudioState.collectAsStateWithLifecycle()
    val selectedEditBitmap by hubViewModel.selectedEditSourceBitmap.collectAsStateWithLifecycle()
    val selectedAspect by hubViewModel.selectedAspectChoice.collectAsStateWithLifecycle()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        modifier = Modifier.fillMaxHeight(0.94f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "Deservers Gemini Studio",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Chat • Search Grounding • Live Voice • Transcribe • Image Studio",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TextButton(
                            onClick = {
                                onDismiss()
                                onOpenRagAssistant()
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                        ) {
                            Text("RAG Mode")
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_ai_studio_hub_button")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close Gemini Studio")
                        }
                    }

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AiStudioSectionTab.entries.forEachIndexed { index, tab ->
                            SegmentedButton(
                                selected = activeSection == tab,
                                onClick = { activeSection = tab },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = AiStudioSectionTab.entries.size
                                ),
                                modifier = Modifier.testTag("ai_hub_tab_${tab.name.lowercase()}")
                            ) {
                                Text(
                                    text = tab.label,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeSection) {
                    AiStudioSectionTab.CHAT_SEARCH -> {
                        AiChatAndSearchSection(
                            messages = chatMessages,
                            isSending = isChatSending,
                            selectedPersona = selectedPersona,
                            selectedTier = selectedTier,
                            useGoogleSearch = useGoogleSearch,
                            draftInput = chatDraft,
                            onDraftChange = { chatDraft = it },
                            onSelectPersona = hubViewModel::selectPersona,
                            onSelectTier = hubViewModel::selectModelTier,
                            onToggleGoogleSearch = hubViewModel::toggleGoogleSearch,
                            onSendMessage = { q ->
                                hubViewModel.sendChatMessage(q, profile, language)
                            },
                            onClearHistory = hubViewModel::clearChatHistory
                        )
                    }

                    AiStudioSectionTab.VOICE_TRANSCRIBE -> {
                        VoiceAndLiveSection(
                            transcriptionState = transcriptionState,
                            liveVoiceState = liveVoiceState,
                            selectedVoice = selectedVoice,
                            onStartRecording = { hubViewModel.startAudioRecording(language) },
                            onStopAndTranscribe = hubViewModel::stopRecordingAndTranscribe,
                            onResetTranscription = hubViewModel::resetTranscriptionState,
                            onSendTranscriptToChat = { transcript ->
                                chatDraft = transcript
                                activeSection = AiStudioSectionTab.CHAT_SEARCH
                                hubViewModel.sendChatMessage(transcript, profile, language)
                            },
                            onSelectVoice = hubViewModel::selectLiveVoice,
                            onStartLiveSession = { hubViewModel.startLiveConversation(profile, language) },
                            onStopLiveSession = hubViewModel::stopLiveConversation,
                            onSendLiveTextTurn = hubViewModel::sendLivePromptText
                        )
                    }

                    AiStudioSectionTab.IMAGE_STUDIO -> {
                        ImageStudioSection(
                            uiState = imageStudioState,
                            selectedEditBitmap = selectedEditBitmap,
                            selectedAspect = selectedAspect,
                            onSelectAspect = hubViewModel::selectAspectChoice,
                            onPickSourceBitmap = hubViewModel::setEditSourceBitmap,
                            onGenerateOrEdit = hubViewModel::generateOrEditImage
                        )
                    }
                }
            }
        }
    }
}
