package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AuthorMentorBadge
import com.example.data.CommunityMentorStats
import com.example.model.*
import com.example.ui.UiState
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenBg
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavySecondary

@Composable
fun PeerSolutionsScreen(
    solutionsState: UiState<List<PeerSolutionDoc>>,
    votedIds: Set<String>,
    currentUserId: String,
    selectedTag: SituationTag?,
    selectedPostType: PostType?,
    searchQuery: String,
    activeThreadPostId: String?,
    activeThreadRepliesState: UiState<List<DiscussionReplyDoc>>,
    initialShareScheme: Scheme? = null,
    onClearInitialShareScheme: () -> Unit = {},
    onSelectTag: (SituationTag?) -> Unit,
    onSelectPostType: (PostType?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenThread: (String) -> Unit,
    onCloseThread: () -> Unit,
    onPostReply: (String, String) -> Unit,
    onDeleteReply: (String, String) -> Unit,
    onUpvote: (String) -> Unit,
    onDeleteOwnSolution: (String) -> Unit,
    onPublishPost: (Scheme, PostType, SituationTag, String, String, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var dialogInitialPostType by remember { mutableStateOf(PostType.EXPERIENCE) }

    LaunchedEffect(initialShareScheme) {
        if (initialShareScheme != null) {
            dialogInitialPostType = PostType.QUESTION
            showCreateDialog = true
        }
    }

    val allPosts = (solutionsState as? UiState.Success)?.data.orEmpty()
    val leaderboard = remember(allPosts) { CommunityMentorStats.computeLeaderboard(allPosts) }
    val activeThreadPost = remember(allPosts, activeThreadPostId) {
        activeThreadPostId?.let { id -> allPosts.firstOrNull { it.id == id } }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("peer_solutions_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_community_bridge),
                        contentDescription = "Students helping peers with scholarship hurdles",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(NavySecondary.copy(alpha = 0.15f), NavySecondary.copy(alpha = 0.92f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.discussBoardTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = strings.discussBoardSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldAccent
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    dialogInitialPostType = PostType.QUESTION
                                    showCreateDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = NavySecondary
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("ask_question_cta")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.askQuestionCta, style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = {
                                    dialogInitialPostType = PostType.EXPERIENCE
                                    showCreateDialog = true
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("share_experience_cta")
                            ) {
                                Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.shareExperienceCta, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(strings.discussSearchPlaceholder) },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search discussions")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discussion_search_input")
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedPostType == null,
                            onClick = { onSelectPostType(null) },
                            label = { Text(strings.allPostsChip) },
                            modifier = Modifier.testTag("filter_type_all")
                        )
                        FilterChip(
                            selected = selectedPostType == PostType.QUESTION,
                            onClick = {
                                onSelectPostType(if (selectedPostType == PostType.QUESTION) null else PostType.QUESTION)
                            },
                            leadingIcon = {
                                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(strings.questionsChip) },
                            modifier = Modifier.testTag("filter_type_question")
                        )
                        FilterChip(
                            selected = selectedPostType == PostType.EXPERIENCE,
                            onClick = {
                                onSelectPostType(if (selectedPostType == PostType.EXPERIENCE) null else PostType.EXPERIENCE)
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(strings.experiencesChip) },
                            modifier = Modifier.testTag("filter_type_experience")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedTag == null,
                            onClick = { onSelectTag(null) },
                            label = { Text(strings.allTopicsChip) }
                        )
                        SituationTag.entries.forEach { tag ->
                            FilterChip(
                                selected = selectedTag == tag,
                                onClick = { onSelectTag(if (selectedTag == tag) null else tag) },
                                label = { Text(tag.label) }
                            )
                        }
                    }
                }
            }

            if (leaderboard.isNotEmpty()) {
                item {
                    TopStudentMentorsStrip(
                        mentors = leaderboard,
                        onMentorClick = { mentor -> onSearchQueryChange(mentor.authorName) }
                    )
                }
            }

            when (solutionsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = solutionsState.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val trimmedQuery = searchQuery.trim().lowercase()
                    val filtered = solutionsState.data.filter { sol ->
                        val matchesTag = selectedTag == null || sol.situationTag == selectedTag.name
                        val matchesType = selectedPostType == null ||
                            PostType.fromRaw(sol.postType) == selectedPostType
                        val matchesSearch = trimmedQuery.isBlank() ||
                            sol.schemeName.lowercase().contains(trimmedQuery) ||
                            sol.problemTitle.lowercase().contains(trimmedQuery) ||
                            sol.solutionSteps.lowercase().contains(trimmedQuery) ||
                            sol.authorName.lowercase().contains(trimmedQuery)
                        matchesTag && matchesType && matchesSearch
                    }

                    if (filtered.isEmpty()) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Forum,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = if (trimmedQuery.isNotBlank() || selectedTag != null || selectedPostType != null) {
                                            "No Matching Discussions"
                                        } else {
                                            "Start the First Discussion"
                                        },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Ask a question about an application hurdle or share the exact steps that got your scholarship or loan approved.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                dialogInitialPostType = PostType.QUESTION
                                                showCreateDialog = true
                                            },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text("Ask a Question")
                                        }
                                        Button(
                                            onClick = {
                                                dialogInitialPostType = PostType.EXPERIENCE
                                                showCreateDialog = true
                                            },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text("Share Experience")
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { sol ->
                            val badge = remember(sol.authorId, allPosts) {
                                CommunityMentorStats.badgeForAuthor(sol.authorId, allPosts)
                            }
                            DiscussionPostCard(
                                solution = sol,
                                mentorBadge = badge,
                                isVoted = sol.id in votedIds,
                                isAuthor = sol.authorId == currentUserId,
                                onOpenThread = { onOpenThread(sol.id) },
                                onUpvote = { onUpvote(sol.id) },
                                onDelete = { onDeleteOwnSolution(sol.id) }
                            )
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = {
                dialogInitialPostType = if (selectedPostType == PostType.QUESTION) PostType.QUESTION else PostType.EXPERIENCE
                showCreateDialog = true
            },
            icon = { Icon(Icons.Filled.AddComment, contentDescription = strings.newPostFab) },
            text = { Text(strings.newPostFab) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("share_solution_fab")
        )
    }

    if (showCreateDialog) {
        CreateDiscussionPostDialog(
            initialPostType = dialogInitialPostType,
            preselectedScheme = initialShareScheme,
            onDismiss = {
                showCreateDialog = false
                onClearInitialShareScheme()
            },
            onSubmit = { scheme, type, tag, title, details, outcome ->
                onPublishPost(scheme, type, tag, title, details, outcome)
                showCreateDialog = false
                onClearInitialShareScheme()
            }
        )
    }

    if (activeThreadPost != null) {
        DiscussionThreadSheet(
            post = activeThreadPost,
            repliesState = activeThreadRepliesState,
            isVoted = activeThreadPost.id in votedIds,
            currentUserId = currentUserId,
            onDismiss = onCloseThread,
            onUpvote = { onUpvote(activeThreadPost.id) },
            onDeletePost = { onDeleteOwnSolution(activeThreadPost.id) },
            onPostReply = { body -> onPostReply(activeThreadPost.id, body) },
            onDeleteReply = { replyId -> onDeleteReply(activeThreadPost.id, replyId) }
        )
    }
}

@Composable
private fun TopStudentMentorsStrip(
    mentors: List<AuthorMentorBadge>,
    onMentorClick: (AuthorMentorBadge) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mentor_leaderboard_strip"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Top Student Mentors",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            mentors.forEach { mentor ->
                Surface(
                    onClick = { onMentorClick(mentor) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = null,
                                tint = EligibleGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = mentor.authorName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "${mentor.badgeTitle} • ${mentor.totalHelpfulVotes} helpful",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscussionPostCard(
    solution: PeerSolutionDoc,
    mentorBadge: String? = null,
    isVoted: Boolean,
    isAuthor: Boolean,
    onOpenThread: () -> Unit,
    onUpvote: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalAppStrings.current
    val postType = PostType.fromRaw(solution.postType)
    val isQuestion = postType == PostType.QUESTION
    val tag = SituationTag.fromRaw(solution.situationTag)

    ElevatedCard(
        onClick = onOpenThread,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("peer_solution_card_${solution.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                ) {
                    PostTypeBadge(postType = postType)
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = solution.schemeName,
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
                if (isAuthor) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete your post",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = solution.problemTitle,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = solution.solutionSteps,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
            )
            if (!solution.outcomeNote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Outcome: ${solution.outcomeNote}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isQuestion) "Asked by ${solution.authorName}" else "Shared by ${solution.authorName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (mentorBadge != null) {
                    Surface(
                        color = EligibleGreenBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = mentorBadge,
                                tint = EligibleGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = mentorBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EligibleGreen
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onOpenThread,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("open_thread_button_${solution.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "Open replies",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            solution.replyCount == 0L && isQuestion -> strings.answerButton
                            else -> "${solution.replyCount} ${strings.repliesCountSuffix}"
                        },
                        maxLines = 1
                    )
                }

                FilledTonalButton(
                    onClick = onUpvote,
                    enabled = !isVoted,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = if (isVoted) Icons.Filled.ThumbUp else Icons.Filled.ThumbUpOffAlt,
                        contentDescription = "Mark helpful",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isQuestion -> "${strings.sameIssueLabel} (${solution.helpfulCount})"
                            else -> "${strings.workedLabel} (${solution.helpfulCount})"
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}
