package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SchemeCatalog
import com.example.data.rag.CustomCircularDoc
import com.example.data.rag.RagCitedSource
import com.example.data.rag.RagPipelineMetrics
import com.example.model.Scheme
import com.example.model.StudentProfileInput
import com.example.ui.RagChatMessage
import com.example.ui.RagInferenceState
import com.example.ui.displayPortalHost
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.openOfficialPortalUrl
import com.example.ui.theme.BlockedCoral
import com.example.ui.theme.BlockedCoralBg
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenBg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val starterRagPrompts = listOf(
    "I missed 1st year — Arivu Renewal or SSP Fresh?",
    "Compare scholarships for my current profile",
    "Best education loan with 0% CSIS subsidy?",
    "Show Girls-Only engineering & STEM grants",
    "What documents are needed for SSP renewal?"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RagAssistantSheet(
    messages: List<RagChatMessage>,
    inferenceState: RagInferenceState,
    metrics: RagPipelineMetrics,
    customCirculars: List<CustomCircularDoc>,
    statusNote: String?,
    profile: StudentProfileInput,
    initialFocusScheme: Scheme? = null,
    onAskQuestion: (query: String, focusSchemeId: String?) -> Unit,
    onScanNoticePhoto: (Bitmap) -> Unit = {},
    onIngestCircular: (title: String, body: String, autoSummarize: Boolean) -> Unit,
    onRemoveCircular: (String) -> Unit,
    onRetryLast: () -> Unit,
    onClearChat: () -> Unit,
    onClearStatusNote: () -> Unit,
    onOpenSchemeDetail: (Scheme) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val coroutineScope = rememberCoroutineScope()

    var inputText by remember(initialFocusScheme?.id) {
        mutableStateOf(
            if (initialFocusScheme != null) {
                "Explain eligibility, Fresh vs Renewal rule, and required docs for ${initialFocusScheme.shortName} based on my profile."
            } else {
                ""
            }
        )
    }
    var showPipelinePanel by remember { mutableStateOf(false) }
    var circularTitle by remember { mutableStateOf("") }
    var circularBody by remember { mutableStateOf("") }

    val listState = rememberLazyListState()
    val isBusy = inferenceState is RagInferenceState.Retrieving || inferenceState is RagInferenceState.Streaming

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    runCatching {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            val source = ImageDecoder.createSource(context.contentResolver, uri)
                            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                                decoder.isMutableRequired = false
                            }
                        } else {
                            @Suppress("DEPRECATION")
                            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                        }
                    }.getOrNull()
                }
                if (decoded != null) {
                    onScanNoticePhoto(decoded)
                } else {
                    Toast.makeText(context, "Could not read selected notice image.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = Modifier.testTag("rag_assistant_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = strings.ragAssistantTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${metrics.totalChunksIndexed} chunks • ${metrics.totalSchemesIndexed} schemes + ${metrics.customCircularsCount} circulars",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (!isBusy) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("rag_scan_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DocumentScanner,
                            contentDescription = "Scan circular or notice photo",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = onClearChat,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear chat")
                        }
                    }
                    IconButton(
                        onClick = { showPipelinePanel = !showPipelinePanel },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("rag_pipeline_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (showPipelinePanel) Icons.Filled.ExpandLess else Icons.Filled.Tune,
                            contentDescription = "RAG Pipeline & Circular Ingestor"
                        )
                    }
                }
            }

            // Expandable RAG Automation Pipeline Inspector & Circular Ingestor
            AnimatedVisibility(visible = showPipelinePanel) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RAG Pipeline: Index -> Retrieve -> Grounded Gemini",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (metrics.lastRetrievalMs > 0) {
                                Text(
                                    text = "${metrics.lastMatchedChunksCount} hits in ${metrics.lastRetrievalMs}ms",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EligibleGreen
                                )
                            }
                        }

                        OutlinedTextField(
                            value = circularTitle,
                            onValueChange = { if (it.length <= 100) circularTitle = it },
                            label = { Text("Circular / Notice Title (e.g., SSP 2026 Renewal)") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = circularBody,
                            onValueChange = { if (it.length <= 6000) circularBody = it },
                            label = { Text("Paste Official Notice / PDF Text to Index") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rag_circular_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onIngestCircular(circularTitle, circularBody, false)
                                    circularTitle = ""
                                    circularBody = ""
                                },
                                enabled = circularBody.trim().length >= 15 && !isBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Index Only", maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    onIngestCircular(circularTitle, circularBody, true)
                                    circularTitle = ""
                                    circularBody = ""
                                    showPipelinePanel = false
                                },
                                enabled = circularBody.trim().length >= 15 && !isBusy,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("rag_ingest_summarize_button")
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Index & Summarize", maxLines = 1)
                            }
                        }

                        if (customCirculars.isNotEmpty()) {
                            Text(
                                text = "Indexed Custom Circulars (${customCirculars.size})",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                customCirculars.forEach { doc ->
                                    InputChip(
                                        selected = true,
                                        onClick = { onRemoveCircular(doc.id) },
                                        label = { Text("${doc.title} (${doc.chunkCount})") },
                                        trailingIcon = {
                                            Icon(Icons.Filled.Close, contentDescription = "Remove circular", modifier = Modifier.size(14.dp))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            statusNote?.let { note ->
                Surface(
                    color = EligibleGreenBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = EligibleGreen,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onClearStatusNote, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp), tint = EligibleGreen)
                        }
                    }
                }
            }

            // Starter Prompts when chat is empty
            if (messages.isEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Profile Grounded: ${profile.category.label} • ${profile.educationLevel.label} • Yr ${profile.currentStudyYear} • ₹${profile.annualIncomeLakhs} LPA",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Every answer first retrieves verified rules from all ${metrics.totalSchemesIndexed} Karnataka & All-India schemes (plus any pasted notices) before generating guidance in ${language.nativeLabel}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Quick Questions",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    starterRagPrompts.forEach { prompt ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable(enabled = !isBusy) {
                                    onAskQuestion(prompt, initialFocusScheme?.id)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Filled.NorthEast,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        RagMessageBubble(
                            message = msg,
                            onRetry = onRetryLast,
                            onOpenCitedSource = { cited ->
                                val scheme = cited.schemeId?.let { SchemeCatalog.getSchemeById(it) }
                                if (scheme != null) {
                                    onOpenSchemeDetail(scheme)
                                } else if (cited.portalUrl.isNotBlank()) {
                                    openOfficialPortalUrl(context, cited.portalUrl)
                                }
                            },
                            onOpenUrl = { url -> openOfficialPortalUrl(context, url) }
                        )
                    }
                }
            }

            // Bottom Input Bar
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalIconButton(
                    onClick = {
                        if (!isBusy) {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("rag_input_scan_photo_button")
                ) {
                    Icon(Icons.Filled.AddAPhoto, contentDescription = "Scan Notice Photo")
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = strings.ragInputPlaceholder,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank() && !isBusy) {
                                val q = inputText
                                inputText = ""
                                onAskQuestion(q, initialFocusScheme?.id)
                            }
                        }
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rag_question_input")
                )
                FilledIconButton(
                    onClick = {
                        val q = inputText
                        inputText = ""
                        onAskQuestion(q, initialFocusScheme?.id)
                    },
                    enabled = inputText.isNotBlank() && !isBusy,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("rag_send_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send question")
                    }
                }
            }
        }
    }
}

@Composable
private fun RagMessageBubble(
    message: RagChatMessage,
    onRetry: () -> Unit,
    onOpenCitedSource: (RagCitedSource) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = when {
                message.isUser -> MaterialTheme.colorScheme.primary
                message.isError -> BlockedCoralBg
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            },
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (!message.isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (message.isError) Icons.Filled.ErrorOutline else Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = if (message.isError) BlockedCoral else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = when {
                                message.isError -> "AI Request Error"
                                message.isStreaming && message.text.isBlank() -> "Retrieving verified schemes & generating..."
                                message.isStreaming -> "Streaming grounded answer..."
                                else -> "Grounded in Deservers RAG"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (message.isError) BlockedCoral else MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                if (message.text.isNotBlank()) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = when {
                            message.isUser -> MaterialTheme.colorScheme.onPrimary
                            message.isError -> BlockedCoral
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                } else if (message.isStreaming) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp))
                }

                if (message.isError) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = onRetry,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Retry")
                    }
                }
            }
        }

        if (!message.isUser && message.citedSources.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                message.citedSources.forEach { src ->
                    AssistChip(
                        onClick = { onOpenCitedSource(src) },
                        label = {
                            Text(
                                text = buildString {
                                    append(src.title.take(26))
                                    if (src.portalUrl.isNotBlank()) {
                                        append(" • ${displayPortalHost(src.portalUrl)}")
                                    }
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        trailingIcon = {
                            if (src.portalUrl.isNotBlank()) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open ${src.portalUrl}",
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { onOpenUrl(src.portalUrl) }
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
