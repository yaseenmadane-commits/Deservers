package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DeadlineUrgency
import com.example.data.SchemeCatalog
import com.example.data.SchemeDeadlineHelper
import com.example.model.Scheme
import com.example.model.SchemeUpdateDoc
import com.example.model.SchemeUpdateType
import com.example.ui.UiState
import com.example.ui.displayPortalHost
import com.example.ui.openOfficialPortalUrl
import com.example.ui.theme.BlockedCoral
import com.example.ui.theme.BlockedCoralBg
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenBg
import com.example.ui.theme.RenewalAmber
import com.example.ui.theme.RenewalAmberBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveUpdatesSheet(
    isAuthenticated: Boolean,
    currentUserId: String,
    updatesState: UiState<List<SchemeUpdateDoc>>?,
    onPublishUpdate: (
        schemeTitle: String,
        portalName: String,
        portalUrl: String,
        updateType: SchemeUpdateType,
        deadlineLabel: String,
        summary: String
    ) -> Unit,
    onDeleteUpdate: (String) -> Unit,
    onOpenSchemeDetail: (Scheme) -> Unit,
    onSignInPrompt: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showPublishDialog by remember { mutableStateOf(false) }

    val upcomingLocalWindows = remember {
        SchemeCatalog.allSchemes
            .filter { !it.isLoan }
            .map { scheme -> scheme to SchemeDeadlineHelper.computeDeadline(scheme) }
            .sortedBy { it.second.daysRemaining }
            .take(8)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = Modifier.testTag("live_updates_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Portal & Deadline Updates",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Remote updates automatically sync into the AI Assistant",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                FilledTonalButton(
                    onClick = {
                        if (isAuthenticated) showPublishDialog = true else onSignInPrompt()
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("publish_live_update_button")
                ) {
                    Icon(Icons.Filled.AddAlert, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Post Update", maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    Text(
                        text = "Community & Official Portal Feed",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                when (updatesState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Text(
                                text = updatesState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    is UiState.Success -> {
                        if (updatesState.data.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No remote updates posted yet. Students can post verified SSP, NSP, or Buddy4Study circular extensions here — and the RAG AI indexes them immediately.",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        } else {
                            items(updatesState.data, key = { it.id }) { update ->
                                LiveUpdateCard(
                                    update = update,
                                    isAuthor = update.authorId == currentUserId,
                                    onDelete = { onDeleteUpdate(update.id) },
                                    onOpenPortal = { openOfficialPortalUrl(context, update.portalUrl) }
                                )
                            }
                        }
                    }
                    null -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Sign in with Google to view and publish live SSP/NSP/Buddy4Study circular extensions synced across all devices.",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Next Closing Scholarship Windows (${upcomingLocalWindows.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(upcomingLocalWindows, key = { "win_${it.first.id}" }) { (scheme, window) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = scheme.shortName,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = window.detailLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = when (window.urgency) {
                                    DeadlineUrgency.CLOSING_SOON -> BlockedCoralBg
                                    DeadlineUrgency.ACTIVE_WINDOW -> RenewalAmberBg
                                    else -> EligibleGreenBg
                                }
                            ) {
                                Text(
                                    text = window.shortBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = when (window.urgency) {
                                        DeadlineUrgency.CLOSING_SOON -> BlockedCoral
                                        DeadlineUrgency.ACTIVE_WINDOW -> RenewalAmber
                                        else -> EligibleGreen
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(
                                onClick = { SchemeDeadlineHelper.openCalendarReminderIntent(context, scheme) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationAdd,
                                    contentDescription = "Add calendar reminder for ${scheme.shortName}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPublishDialog) {
        PublishUpdateDialog(
            onDismiss = { showPublishDialog = false },
            onSubmit = { title, portalName, portalUrl, type, deadlineLabel, summary ->
                onPublishUpdate(title, portalName, portalUrl, type, deadlineLabel, summary)
                showPublishDialog = false
            }
        )
    }
}

@Composable
private fun LiveUpdateCard(
    update: SchemeUpdateDoc,
    isAuthor: Boolean,
    onDelete: () -> Unit,
    onOpenPortal: () -> Unit
) {
    val type = SchemeUpdateType.fromRaw(update.updateType)
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_update_card_${update.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = RenewalAmberBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = update.deadlineLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = RenewalAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (isAuthor) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete update",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Text(text = update.schemeTitle, style = MaterialTheme.typography.titleMedium)
            Text(text = update.summary, style = MaterialTheme.typography.bodySmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Posted by ${update.authorName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = onOpenPortal,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("${update.portalName} • ${displayPortalHost(update.portalUrl)}", maxLines = 1)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun PublishUpdateDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, SchemeUpdateType, String, String) -> Unit
) {
    var schemeTitle by remember { mutableStateOf("") }
    var portalName by remember { mutableStateOf("SSP Karnataka") }
    var portalUrl by remember { mutableStateOf("https://ssp.postmatric.karnataka.gov.in") }
    var selectedType by remember { mutableStateOf(SchemeUpdateType.DEADLINE_EXTENDED) }
    var deadlineLabel by remember { mutableStateOf("Extended to 31 Mar") }
    var summary by remember { mutableStateOf("") }

    val isValid = schemeTitle.trim().length >= 3 &&
        portalName.trim().length >= 2 &&
        portalUrl.trim().startsWith("https://") &&
        deadlineLabel.trim().length >= 3 &&
        summary.trim().length >= 10

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post Official / Portal Update") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SchemeUpdateType.entries.forEach { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = { selectedType = t },
                            label = { Text(t.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = schemeTitle,
                    onValueChange = { if (it.length <= 140) schemeTitle = it },
                    label = { Text("Scheme Name (e.g. SSP OBC / HDFC Parivartan)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = portalName,
                    onValueChange = { if (it.length <= 80) portalName = it },
                    label = { Text("Portal / Source (SSP, NSP, Buddy4Study)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = portalUrl,
                    onValueChange = { if (it.length <= 300) portalUrl = it },
                    label = { Text("Official https:// Portal URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deadlineLabel,
                    onValueChange = { if (it.length <= 60) deadlineLabel = it },
                    label = { Text("Deadline / Status Badge") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { if (it.length <= 1000) summary = it },
                    label = { Text("Update Details / Circular Note (min 10 chars)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    onSubmit(schemeTitle, portalName, portalUrl, selectedType, deadlineLabel, summary)
                }
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
