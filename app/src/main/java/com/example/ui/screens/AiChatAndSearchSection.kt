package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.AiHubChatMessage
import com.example.ui.ChatModelTier
import com.example.ui.ChatPersonaPreset
import com.example.ui.openOfficialPortalUrl

private val chatQuickPrompts = listOf(
    "Latest 2026 SSP Karnataka scholarship deadline updates",
    "Current NSP OTR registration rules & Aadhaar seeding steps",
    "Compare PM-Vidyalaxmi vs KMDC Arivu 0-2% education loan",
    "Check 2026 private CSR scholarships open in India"
)

@Composable
fun AiChatAndSearchSection(
    messages: List<AiHubChatMessage>,
    isSending: Boolean,
    selectedPersona: ChatPersonaPreset,
    selectedTier: ChatModelTier,
    useGoogleSearch: Boolean,
    draftInput: String,
    onDraftChange: (String) -> Unit,
    onSelectPersona: (ChatPersonaPreset) -> Unit,
    onSelectTier: (ChatModelTier) -> Unit,
    onToggleGoogleSearch: (Boolean) -> Unit,
    onSendMessage: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Persona selector row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ChatPersonaPreset.entries.forEach { persona ->
                FilterChip(
                    selected = selectedPersona == persona,
                    onClick = { onSelectPersona(persona) },
                    label = { Text(persona.label, maxLines = 1) },
                    modifier = Modifier.testTag("persona_${persona.name.lowercase()}")
                )
            }
        }

        // Model tier + Google Search toggle bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = if (useGoogleSearch) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Google Search Grounding",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "Live web search & verified clickable sources",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = useGoogleSearch,
                        onCheckedChange = onToggleGoogleSearch,
                        modifier = Modifier.testTag("google_search_grounding_switch")
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChatModelTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { onSelectTier(tier) },
                            label = {
                                Text(
                                    text = "${tier.displayName} (${tier.badge.substringBefore(" •")})",
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("model_tier_${tier.name.lowercase()}")
                        )
                    }
                    if (messages.isNotEmpty()) {
                        TextButton(
                            onClick = onClearHistory,
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                        ) {
                            Text("Clear")
                        }
                    }
                }
            }
        }

        // Chat transcript area
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${selectedPersona.label} • ${selectedTier.displayName}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = selectedPersona.shortHint + ". Ask follow-ups across turns or enable Google Search Grounding for live circulars and portal dates.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            chatQuickPrompts.forEach { prompt ->
                                OutlinedCard(
                                    onClick = { onSendMessage(prompt) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = prompt,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                AiHubMessageBubble(
                    message = msg,
                    onOpenUrl = { url -> openOfficialPortalUrl(context, url) }
                )
            }

            if (isSending) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = if (useGoogleSearch) "Searching Google & drafting reply..." else "Thinking with ${selectedTier.displayName}...",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draftInput,
                onValueChange = onDraftChange,
                placeholder = {
                    Text(
                        text = if (useGoogleSearch) "Ask anything (live Google Search enabled)..." else "Ask Gemini Chatbot...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = false,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (draftInput.isNotBlank() && !isSending) {
                            onSendMessage(draftInput)
                            onDraftChange("")
                        }
                    }
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_hub_chat_input")
            )
            FilledIconButton(
                onClick = {
                    if (draftInput.isNotBlank() && !isSending) {
                        onSendMessage(draftInput)
                        onDraftChange("")
                    }
                },
                enabled = draftInput.isNotBlank() && !isSending,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ai_hub_chat_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send chat message"
                )
            }
        }
    }
}

@Composable
private fun AiHubMessageBubble(
    message: AiHubChatMessage,
    onOpenUrl: (String) -> Unit
) {
    val containerColor = when {
        message.isError -> MaterialTheme.colorScheme.errorContainer
        message.isUser -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = when {
        message.isError -> MaterialTheme.colorScheme.onErrorContainer
        message.isUser -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = containerColor,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!message.isUser && message.modelUsed.isNotBlank()) {
                    Text(
                        text = message.modelUsed,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor
                )

                if (message.webSources.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Text(
                        text = "Verified Web Sources",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        message.webSources.forEach { source ->
                            OutlinedButton(
                                onClick = { onOpenUrl(source.url) },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                            ) {
                                Text(
                                    text = source.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open web source",
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                if (!message.searchAttributionHtml.isNullOrBlank()) {
                    SearchAttributionWebView(htmlSnippet = message.searchAttributionHtml)
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SearchAttributionWebView(htmlSnippet: String) {
    val sanitizedSnippet = remember(htmlSnippet) {
        htmlSnippet
            .replace(Regex("(?is)<script[^>]*>.*?</script>"), "")
            .replace(Regex("(?i)javascript:"), "")
    }
    val wrappedHtml = remember(sanitizedSnippet) {
        """
        <html>
          <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
            <style>body { margin: 0; padding: 2px 0; background: transparent; }</style>
          </head>
          <body>$sanitizedSnippet</body>
        </html>
        """.trimIndent()
    }
    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(AndroidColor.TRANSPARENT)
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val target = request?.url?.toString().orEmpty()
                        if (target.isNotBlank()) {
                            openOfficialPortalUrl(ctx, target)
                        }
                        return true
                    }
                }
                loadDataWithBaseURL(null, wrappedHtml, "text/html", "utf-8", null)
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL(null, wrappedHtml, "text/html", "utf-8", null)
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp, max = 96.dp)
    )
}
