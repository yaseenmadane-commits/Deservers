package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SchemeCatalog
import com.example.model.*
import com.example.ui.UiState
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscussionThreadSheet(
    post: PeerSolutionDoc,
    repliesState: UiState<List<DiscussionReplyDoc>>,
    isVoted: Boolean,
    currentUserId: String,
    onDismiss: () -> Unit,
    onUpvote: () -> Unit,
    onDeletePost: () -> Unit,
    onPostReply: (String) -> Unit,
    onDeleteReply: (String) -> Unit
) {
    var replyText by remember { mutableStateOf("") }
    val trimmedReply = replyText.trim()
    val canSendReply = trimmedReply.length >= 3 && trimmedReply.length <= 1500
    val postType = PostType.fromRaw(post.postType)
    val tag = SituationTag.fromRaw(post.situationTag)
    val isQuestion = postType == PostType.QUESTION

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = Modifier.testTag("discussion_thread_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .navigationBarsPadding()
        ) {
            // Post header summary
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        PostTypeBadge(postType = postType)
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = post.schemeName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = tag.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (post.authorId == currentUserId) {
                        IconButton(
                            onClick = onDeletePost,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete your post",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                Text(
                    text = post.problemTitle,
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = post.solutionSteps,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )

                if (!post.outcomeNote.isNullOrBlank()) {
                    Surface(
                        color = EligibleGreenBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Outcome: ${post.outcomeNote}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = EligibleGreen,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Posted by ${post.authorName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalButton(
                        onClick = onUpvote,
                        enabled = !isVoted,
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Icon(
                            imageVector = if (isVoted) Icons.Filled.ThumbUp else Icons.Filled.ThumbUpOffAlt,
                            contentDescription = "Mark helpful",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isQuestion && isVoted -> "Same (${post.helpfulCount})"
                                isQuestion -> "Same Issue (${post.helpfulCount})"
                                isVoted -> "Worked (${post.helpfulCount})"
                                else -> "Worked (${post.helpfulCount})"
                            }
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Thread replies list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("thread_replies_list"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    val countText = when (repliesState) {
                        is UiState.Success -> "${repliesState.data.size} ${if (repliesState.data.size == 1) "Reply" else "Replies"}"
                        else -> "Replies (${post.replyCount})"
                    }
                    Text(
                        text = countText,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                when (repliesState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = repliesState.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        if (repliesState.data.isEmpty()) {
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (isQuestion) {
                                            "No answers yet. Know how SSP, NSP, or bank verification handles this? Share a reply below!"
                                        } else {
                                            "No follow-up comments yet. Ask a clarifying question or add a tip below."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        } else {
                            items(repliesState.data, key = { it.id }) { reply ->
                                ReplyCard(
                                    reply = reply,
                                    isAuthor = reply.authorId == currentUserId,
                                    onDelete = { onDeleteReply(reply.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Reply composer bar
            Surface(
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { if (it.length <= 1500) replyText = it },
                        placeholder = {
                            Text(
                                if (isQuestion) "Write your answer (min 3 chars)..."
                                else "Add a comment or follow-up question..."
                            )
                        },
                        maxLines = 4,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("thread_reply_input")
                    )
                    FilledIconButton(
                        onClick = {
                            onPostReply(trimmedReply)
                            replyText = ""
                        },
                        enabled = canSendReply,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("thread_reply_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send reply"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReplyCard(
    reply: DiscussionReplyDoc,
    isAuthor: Boolean,
    onDelete: () -> Unit
) {
    val dateLabel = remember(reply.createdAt) {
        reply.createdAt?.toDate()?.let { date ->
            SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(date)
        } ?: "Just now"
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reply_card_${reply.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = reply.authorName,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isAuthor) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete reply",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = reply.body,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun PostTypeBadge(postType: PostType) {
    val isQuestion = postType == PostType.QUESTION
    Surface(
        color = if (isQuestion) FreshBlueBg else EligibleGreenBg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isQuestion) Icons.AutoMirrored.Filled.HelpOutline else Icons.Filled.Verified,
                contentDescription = null,
                tint = if (isQuestion) FreshBlue else EligibleGreen,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (isQuestion) "Question" else "Experience",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isQuestion) FreshBlue else EligibleGreen
            )
        }
    }
}

@Composable
fun CreateDiscussionPostDialog(
    initialPostType: PostType,
    preselectedScheme: Scheme?,
    onDismiss: () -> Unit,
    onSubmit: (Scheme, PostType, SituationTag, String, String, String?) -> Unit
) {
    var postType by remember(initialPostType) { mutableStateOf(initialPostType) }
    var selectedScheme by remember {
        mutableStateOf(preselectedScheme ?: SchemeCatalog.allSchemes.first { it.id == "arivu_loan" })
    }
    var schemeExpanded by remember { mutableStateOf(false) }
    var schemeFilter by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf(SituationTag.MISSED_FIRST_YEAR) }
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var outcome by remember { mutableStateOf("") }

    val isQuestion = postType == PostType.QUESTION
    val canSubmit = title.trim().length >= 5 && details.trim().length >= 10

    val schemeOptions = remember(schemeFilter) {
        if (schemeFilter.isBlank()) SchemeCatalog.allSchemes
        else SchemeCatalog.allSchemes.filter { SchemeCatalog.matchesSearchQuery(it, schemeFilter) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isQuestion) "Ask the Community" else "Share Application Experience")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isQuestion,
                        onClick = { postType = PostType.QUESTION },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Ask Question") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !isQuestion,
                        onClick = { postType = PostType.EXPERIENCE },
                        leadingIcon = {
                            Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Share Solution") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Box {
                    OutlinedButton(
                        onClick = { schemeExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(selectedScheme.shortName, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choose scheme")
                    }
                    DropdownMenu(
                        expanded = schemeExpanded,
                        onDismissRequest = { schemeExpanded = false },
                        modifier = Modifier
                            .widthIn(min = 260.dp, max = 340.dp)
                            .heightIn(max = 320.dp)
                    ) {
                        OutlinedTextField(
                            value = schemeFilter,
                            onValueChange = { schemeFilter = it },
                            placeholder = { Text("Filter scheme...") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        schemeOptions.forEach { scheme ->
                            DropdownMenuItem(
                                text = { Text(scheme.shortName) },
                                onClick = {
                                    selectedScheme = scheme
                                    schemeExpanded = false
                                    schemeFilter = ""
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SituationTag.entries.forEach { tag ->
                        FilterChip(
                            selected = selectedTag == tag,
                            onClick = { selectedTag = tag },
                            label = { Text(tag.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 140) title = it },
                    label = {
                        Text(
                            if (isQuestion) "Question summary (min 5 chars)"
                            else "Issue you resolved (min 5 chars)"
                        )
                    },
                    placeholder = {
                        Text(
                            if (isQuestion) "e.g., SSP Fresh vs Renewal for 2nd yr lateral entry?"
                            else "e.g., Missed Arivu in 1st yr, portal rejected Fresh"
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_title_input")
                )

                OutlinedTextField(
                    value = details,
                    onValueChange = { if (it.length <= 2000) details = it },
                    label = {
                        Text(
                            if (isQuestion) "Describe your error, category, or renewal issue (min 10 chars)"
                            else "Exact steps that worked for you (min 10 chars)"
                        )
                    },
                    placeholder = {
                        Text(
                            if (isQuestion) "Mention portal error code, RD mismatch, or institution verification step..."
                            else "Selected Renewal, attached 1st-yr marks card & visited District KMDC..."
                        )
                    },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_steps_input")
                )

                if (!isQuestion) {
                    OutlinedTextField(
                        value = outcome,
                        onValueChange = { if (it.length <= 300) outcome = it },
                        label = { Text("Outcome / timeline (optional)") },
                        placeholder = { Text("e.g., Sanctioned in 3 weeks") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val outcomeVal = if (isQuestion) null else outcome.trim().takeIf { it.isNotBlank() }
                    onSubmit(selectedScheme, postType, selectedTag, title.trim(), details.trim(), outcomeVal)
                },
                enabled = canSubmit,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("submit_solution_button")
            ) {
                Text(if (isQuestion) "Post Question" else "Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
