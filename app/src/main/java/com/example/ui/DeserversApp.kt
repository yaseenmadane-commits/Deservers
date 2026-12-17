package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.automirrored.outlined.Rule
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.DocumentReadinessState
import com.example.data.EligibilityEngine
import com.example.data.ReadinessVaultPreferences
import com.example.data.SchemeCatalog
import com.example.data.firebase.DeserversRepository
import com.example.data.firebase.signOutUser
import com.example.model.*
import com.example.ui.components.DeserversBrandWordmark
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.ThemePickerDialog
import com.example.ui.i18n.*
import com.example.ui.screens.*
import com.example.ui.theme.AppThemeMode
import com.google.firebase.firestore.FirebaseFirestore

enum class DeserversTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    EXPLORE(Icons.Filled.Explore, Icons.Outlined.Explore),
    MANAGEMENT(Icons.Filled.BusinessCenter, Icons.Outlined.BusinessCenter),
    SOLVER(Icons.AutoMirrored.Filled.Rule, Icons.AutoMirrored.Outlined.Rule),
    LOANS(Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance),
    SOLUTIONS(Icons.Filled.Forum, Icons.Outlined.Forum),
    TRACKER(Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks);

    fun localizedLabel(strings: AppStrings): String = when (this) {
        EXPLORE -> strings.tabExplore
        MANAGEMENT -> strings.tabManagement
        SOLVER -> strings.tabSolver
        LOANS -> strings.tabLoans
        SOLUTIONS -> strings.tabDiscuss
        TRACKER -> strings.tabTracker
    }
}

@Composable
fun GuestBrowseApp(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeModeChange: (AppThemeMode) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<DiscoverFilterGroup?>(null) }
    var onlyKarnataka by remember { mutableStateOf(false) }
    var onlyMissedFriendly by remember { mutableStateOf(false) }
    var onlyGirlsOnly by remember { mutableStateOf(false) }

    var studentProfile by remember {
        mutableStateOf(
            StudentProfileInput(
                domicileKarnataka = true,
                category = StudentCategory.OBC_2A_3A_3B,
                minorityGroup = MinorityGroup.MUSLIM,
                gender = StudentGender.MALE,
                educationLevel = EducationLevel.UG_ENGINEERING,
                currentStudyYear = 2,
                missedFirstYear = true,
                receivedLastYear = false,
                annualIncomeLakhs = 3.5,
                seatType = SeatType.GOVT_KCET_NEET,
                previousExamPercent = 78
            )
        )
    }

    var stackSelectedIds by remember {
        mutableStateOf(setOf("ssp_obc_bcwd", "vidyasiri_vfas", "arivu_loan"))
    }
    var guestCompareIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var guestDisplayName by remember { mutableStateOf("Karnataka Student") }
    var signInPromptReason by remember { mutableStateOf<String?>(null) }

    val filteredSchemes = remember(searchQuery, selectedCategory, onlyKarnataka, onlyMissedFriendly, onlyGirlsOnly) {
        SchemeCatalog.allSchemes.filter { scheme ->
            val matchesQuery = SchemeCatalog.matchesSearchQuery(scheme, searchQuery)
            val matchesCat = selectedCategory == null || selectedCategory!!.matches(scheme)
            val matchesKa = !onlyKarnataka || scheme.eligibility.karnatakaDomicileRequired
            val matchesMissed = !onlyMissedFriendly ||
                scheme.yearPathRule.missedFirstYearMode != ApplicationMode.INELIGIBLE
            val matchesGirls = !onlyGirlsOnly || scheme.eligibility.girlsOnly
            matchesQuery && matchesCat && matchesKa && matchesMissed && matchesGirls
        }
    }

    val eligibilityResults = remember(studentProfile) {
        EligibilityEngine.evaluateAll(studentProfile)
    }

    val stackAnalysis = remember(stackSelectedIds) {
        EligibilityEngine.analyzeStack(stackSelectedIds.mapNotNull { SchemeCatalog.getSchemeById(it) })
    }

    DeserversScaffoldShell(
        themeMode = themeMode,
        onThemeModeChange = onThemeModeChange,
        isAuthenticated = false,
        userDisplayName = guestDisplayName,
        userEmail = null,
        searchQuery = searchQuery,
        selectedCategory = selectedCategory,
        onlyKarnataka = onlyKarnataka,
        onlyMissedFriendly = onlyMissedFriendly,
        onlyGirlsOnly = onlyGirlsOnly,
        filteredSchemes = filteredSchemes,
        studentProfile = studentProfile,
        eligibilityResults = eligibilityResults,
        stackSelectedIds = stackSelectedIds,
        stackAnalysis = stackAnalysis,
        compareSchemeIds = guestCompareIds,
        schemeUpdatesState = null,
        trackedIds = emptySet(),
        trackedSchemesState = null,
        peerSolutionsState = null,
        votedSolutionIds = emptySet(),
        currentUserId = "",
        selectedSolutionTag = null,
        selectedPostType = null,
        discussionSearchQuery = "",
        activeThreadPostId = null,
        activeThreadRepliesState = UiState.Success(emptyList()),
        actionMessage = null,
        onClearActionMessage = {},
        onSearchChange = { searchQuery = it },
        onCategorySelect = { selectedCategory = it },
        onToggleKarnataka = { onlyKarnataka = !onlyKarnataka },
        onToggleMissedFriendly = { onlyMissedFriendly = !onlyMissedFriendly },
        onToggleGirlsOnly = { onlyGirlsOnly = !onlyGirlsOnly },
        onDisplayNameChange = { guestDisplayName = it.take(80) },
        onProfileUpdate = { transform -> studentProfile = transform(studentProfile) },
        onSyncProfile = {
            signInPromptReason = "Sign in with Google to save your academic profile and sync across devices."
        },
        onToggleStackScheme = { id ->
            val next = stackSelectedIds.toMutableSet()
            if (!next.add(id)) next.remove(id)
            stackSelectedIds = next
        },
        onToggleCompareScheme = { id ->
            val next = guestCompareIds.toMutableList()
            if (next.contains(id)) {
                next.remove(id)
            } else {
                if (next.size >= 2) next.removeAt(0)
                next.add(id)
            }
            guestCompareIds = next
        },
        onClearCompareSchemes = { guestCompareIds = emptyList() },
        onPublishSchemeUpdate = { _, _, _, _, _, _ ->
            signInPromptReason = "Sign in with Google to publish live portal or circular deadline updates."
        },
        onDeleteSchemeUpdate = {},
        onSignInPromptForUpdates = {
            signInPromptReason = "Sign in with Google to publish live portal or circular deadline updates."
        },
        onBookmarkClick = { scheme ->
            signInPromptReason = "Sign in with Google to save '${scheme.shortName}' and sync its Fresh/Renewal document checklist."
        },
        onTrackFromDetail = { scheme, _ ->
            signInPromptReason = "Sign in with Google to track '${scheme.shortName}' and save your checklist progress."
        },
        onShareExperienceFromDetail = {
            signInPromptReason = "Sign in with Google to join the community discussion board, ask questions, or share solutions."
        },
        onSignInClick = {
            signInPromptReason = "Sign in with Google to save academic details, track applications, and join community discussions."
        },
        onSignOutClick = {},
        onDeleteAccountClick = {},
        onToggleDoc = { _, _ -> },
        onUpdateStatus = { _, _, _ -> },
        onRemoveTracked = {},
        onSelectSolutionTag = {},
        onSelectPostType = {},
        onDiscussionSearchChange = {},
        onOpenThread = {},
        onCloseThread = {},
        onPostReply = { _, _ -> },
        onDeleteReply = { _, _ -> },
        onUpvoteSolution = {},
        onDeleteSolution = {},
        onPublishPost = { _, _, _, _, _, _ -> }
    )

    signInPromptReason?.let { reason ->
        SignInPromptDialog(
            reason = reason,
            onDismiss = { signInPromptReason = null }
        )
    }
}

@Composable
fun AuthenticatedDeserversApp(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String?,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeModeChange: (AppThemeMode) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: DeserversViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                DeserversViewModel(
                    repository = DeserversRepository(db),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName
                )
            }
        }
    )

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val onlyKarnataka by viewModel.onlyKarnatakaDomicile.collectAsStateWithLifecycle()
    val onlyMissedFriendly by viewModel.onlyMissedFirstYearFriendly.collectAsStateWithLifecycle()
    val onlyGirlsOnly by viewModel.onlyGirlsOnly.collectAsStateWithLifecycle()
    val filteredSchemes by viewModel.filteredSchemes.collectAsStateWithLifecycle()
    val studentProfile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val profileDisplayName by viewModel.profileDisplayName.collectAsStateWithLifecycle()
    val eligibilityResults by viewModel.eligibilityResults.collectAsStateWithLifecycle()
    val stackSelectedIds by viewModel.stackSelectedIds.collectAsStateWithLifecycle()
    val stackAnalysis by viewModel.stackAnalysis.collectAsStateWithLifecycle()
    val trackedSchemesState by viewModel.trackedSchemesState.collectAsStateWithLifecycle()
    val peerSolutionsState by viewModel.peerSolutionsState.collectAsStateWithLifecycle()
    val votedSolutionIds by viewModel.votedSolutionIds.collectAsStateWithLifecycle()
    val selectedSolutionTag by viewModel.selectedSolutionTag.collectAsStateWithLifecycle()
    val selectedPostType by viewModel.selectedPostType.collectAsStateWithLifecycle()
    val discussionSearchQuery by viewModel.discussionSearchQuery.collectAsStateWithLifecycle()
    val activeThreadPostId by viewModel.activeThreadPostId.collectAsStateWithLifecycle()
    val activeThreadRepliesState by viewModel.activeThreadRepliesState.collectAsStateWithLifecycle()
    val compareSchemeIds by viewModel.compareSchemeIds.collectAsStateWithLifecycle()
    val schemeUpdatesState by viewModel.schemeUpdatesState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    val trackedIds = remember(trackedSchemesState) {
        (trackedSchemesState as? UiState.Success)?.data?.map { it.schemeId }?.toSet() ?: emptySet()
    }

    DeserversScaffoldShell(
        themeMode = themeMode,
        onThemeModeChange = onThemeModeChange,
        isAuthenticated = true,
        userDisplayName = profileDisplayName,
        userEmail = userEmail,
        searchQuery = searchQuery,
        selectedCategory = selectedCategory,
        onlyKarnataka = onlyKarnataka,
        onlyMissedFriendly = onlyMissedFriendly,
        onlyGirlsOnly = onlyGirlsOnly,
        filteredSchemes = filteredSchemes,
        studentProfile = studentProfile,
        eligibilityResults = eligibilityResults,
        stackSelectedIds = stackSelectedIds,
        stackAnalysis = stackAnalysis,
        compareSchemeIds = compareSchemeIds,
        schemeUpdatesState = schemeUpdatesState,
        trackedIds = trackedIds,
        trackedSchemesState = trackedSchemesState,
        peerSolutionsState = peerSolutionsState,
        votedSolutionIds = votedSolutionIds,
        currentUserId = currentUserId,
        selectedSolutionTag = selectedSolutionTag,
        selectedPostType = selectedPostType,
        discussionSearchQuery = discussionSearchQuery,
        activeThreadPostId = activeThreadPostId,
        activeThreadRepliesState = activeThreadRepliesState,
        actionMessage = actionMessage,
        onClearActionMessage = viewModel::clearActionMessage,
        onSearchChange = viewModel::updateSearchQuery,
        onCategorySelect = viewModel::selectCategory,
        onToggleKarnataka = viewModel::toggleKarnatakaOnly,
        onToggleMissedFriendly = viewModel::toggleMissedFriendlyOnly,
        onToggleGirlsOnly = viewModel::toggleGirlsOnly,
        onDisplayNameChange = viewModel::updateDisplayName,
        onProfileUpdate = viewModel::updateProfile,
        onSyncProfile = viewModel::saveProfileToCloud,
        onToggleStackScheme = viewModel::toggleStackScheme,
        onToggleCompareScheme = viewModel::toggleCompareScheme,
        onClearCompareSchemes = viewModel::clearCompareSchemes,
        onPublishSchemeUpdate = viewModel::publishSchemeUpdate,
        onDeleteSchemeUpdate = viewModel::deleteSchemeUpdate,
        onSignInPromptForUpdates = {},
        onBookmarkClick = { scheme ->
            if (scheme.id in trackedIds) {
                viewModel.removeTrackedScheme(scheme.id)
            } else {
                val eval = EligibilityEngine.evaluateScheme(scheme, studentProfile)
                viewModel.trackOrUpdateScheme(scheme, eval.recommendedMode)
            }
        },
        onTrackFromDetail = { scheme, mode ->
            if (scheme.id in trackedIds) {
                viewModel.removeTrackedScheme(scheme.id)
            } else {
                viewModel.trackOrUpdateScheme(scheme, mode, TrackingStatus.SAVED)
            }
        },
        onShareExperienceFromDetail = null,
        onSignInClick = {},
        onSignOutClick = { signOutUser(credentialManager, scope) },
        onDeleteAccountClick = {
            val trackedList = (trackedSchemesState as? UiState.Success)?.data ?: emptyList()
            viewModel.deleteAccountAndCloudData {
                com.example.data.DeadlineNotificationHelper.cancelAllTrackedReminders(context, trackedList)
                ReadinessVaultPreferences.clearAll(context)
                signOutUser(credentialManager, scope)
            }
        },
        onToggleDoc = viewModel::toggleDocumentChecked,
        onUpdateStatus = viewModel::updateTrackedStatus,
        onRemoveTracked = viewModel::removeTrackedScheme,
        onSelectSolutionTag = viewModel::selectSolutionTag,
        onSelectPostType = viewModel::selectPostType,
        onDiscussionSearchChange = viewModel::updateDiscussionSearchQuery,
        onOpenThread = viewModel::openDiscussionThread,
        onCloseThread = viewModel::closeDiscussionThread,
        onPostReply = viewModel::postDiscussionReply,
        onDeleteReply = viewModel::deleteDiscussionReply,
        onUpvoteSolution = viewModel::upvotePeerSolution,
        onDeleteSolution = viewModel::deletePeerSolution,
        onPublishPost = viewModel::publishPeerSolution
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeserversScaffoldShell(
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    isAuthenticated: Boolean,
    userDisplayName: String,
    userEmail: String?,
    searchQuery: String,
    selectedCategory: DiscoverFilterGroup?,
    onlyKarnataka: Boolean,
    onlyMissedFriendly: Boolean,
    onlyGirlsOnly: Boolean,
    filteredSchemes: List<Scheme>,
    studentProfile: StudentProfileInput,
    eligibilityResults: List<EligibilityResult>,
    stackSelectedIds: Set<String>,
    stackAnalysis: EligibilityEngine.StackAnalysis,
    compareSchemeIds: List<String>,
    schemeUpdatesState: UiState<List<SchemeUpdateDoc>>?,
    trackedIds: Set<String>,
    trackedSchemesState: UiState<List<TrackedSchemeDoc>>?,
    peerSolutionsState: UiState<List<PeerSolutionDoc>>?,
    votedSolutionIds: Set<String>,
    currentUserId: String,
    selectedSolutionTag: SituationTag?,
    selectedPostType: PostType?,
    discussionSearchQuery: String,
    activeThreadPostId: String?,
    activeThreadRepliesState: UiState<List<DiscussionReplyDoc>>,
    actionMessage: String?,
    onClearActionMessage: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (DiscoverFilterGroup?) -> Unit,
    onToggleKarnataka: () -> Unit,
    onToggleMissedFriendly: () -> Unit,
    onToggleGirlsOnly: () -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onProfileUpdate: ((StudentProfileInput) -> StudentProfileInput) -> Unit,
    onSyncProfile: () -> Unit,
    onToggleStackScheme: (String) -> Unit,
    onToggleCompareScheme: (String) -> Unit,
    onClearCompareSchemes: () -> Unit,
    onPublishSchemeUpdate: (String, String, String, SchemeUpdateType, String, String) -> Unit,
    onDeleteSchemeUpdate: (String) -> Unit,
    onSignInPromptForUpdates: () -> Unit,
    onBookmarkClick: (Scheme) -> Unit,
    onTrackFromDetail: (Scheme, ApplicationMode) -> Unit,
    onShareExperienceFromDetail: (() -> Unit)?,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    onToggleDoc: (TrackedSchemeDoc, String) -> Unit,
    onUpdateStatus: (TrackedSchemeDoc, TrackingStatus, String?) -> Unit,
    onRemoveTracked: (String) -> Unit,
    onSelectSolutionTag: (SituationTag?) -> Unit,
    onSelectPostType: (PostType?) -> Unit,
    onDiscussionSearchChange: (String) -> Unit,
    onOpenThread: (String) -> Unit,
    onCloseThread: () -> Unit,
    onPostReply: (String, String) -> Unit,
    onDeleteReply: (String, String) -> Unit,
    onUpvoteSolution: (String) -> Unit,
    onDeleteSolution: (String) -> Unit,
    onPublishPost: (Scheme, PostType, SituationTag, String, String, String?) -> Unit
) {
    val context = LocalContext.current
    var currentLanguage by remember { mutableStateOf(LanguagePreferences.load(context)) }
    val appStrings = remember(currentLanguage) { stringsForLanguage(currentLanguage) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }

    var readinessState by remember { mutableStateOf(ReadinessVaultPreferences.load(context)) }
    val onUpdateReadiness: (DocumentReadinessState) -> Unit = { updated ->
        readinessState = updated
        ReadinessVaultPreferences.save(context, updated)
    }

    val ragViewModel: RagViewModel = viewModel()
    val ragMessages by ragViewModel.messages.collectAsStateWithLifecycle()
    val ragInferenceState by ragViewModel.inferenceState.collectAsStateWithLifecycle()
    val ragMetrics by ragViewModel.pipelineMetrics.collectAsStateWithLifecycle()
    val ragCirculars by ragViewModel.customCirculars.collectAsStateWithLifecycle()
    val ragStatusNote by ragViewModel.pipelineStatusNote.collectAsStateWithLifecycle()

    LaunchedEffect(schemeUpdatesState) {
        val updates = (schemeUpdatesState as? UiState.Success)?.data
        if (updates != null) {
            ragViewModel.syncRemoteUpdates(updates)
        }
    }

    var activeTab by remember { mutableStateOf(DeserversTab.EXPLORE) }
    var showProfileScreen by remember { mutableStateOf(false) }
    var selectedSchemeForDetail by remember { mutableStateOf<Scheme?>(null) }
    var shareSchemePrefill by remember { mutableStateOf<Scheme?>(null) }
    var showRagAssistant by remember { mutableStateOf(false) }
    var ragFocusScheme by remember { mutableStateOf<Scheme?>(null) }
    var showAiStudioHub by remember { mutableStateOf(false) }
    var aiStudioInitialTab by remember { mutableStateOf(AiStudioSectionTab.CHAT_SEARCH) }
    var showCentersMapSheet by remember { mutableStateOf(false) }
    var showLiveUpdatesSheet by remember { mutableStateOf(false) }
    var showCompareSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onClearActionMessage()
        }
    }

    BackHandler(
        enabled = showAiStudioHub || showCentersMapSheet || showRagAssistant ||
            showLiveUpdatesSheet || showCompareSheet || showProfileScreen || activeTab != DeserversTab.EXPLORE
    ) {
        when {
            showAiStudioHub -> showAiStudioHub = false
            showCentersMapSheet -> showCentersMapSheet = false
            showRagAssistant -> {
                showRagAssistant = false
                ragFocusScheme = null
            }
            showLiveUpdatesSheet -> showLiveUpdatesSheet = false
            showCompareSheet -> showCompareSheet = false
            showProfileScreen -> showProfileScreen = false
            else -> activeTab = DeserversTab.EXPLORE
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides currentLanguage,
        LocalAppStrings provides appStrings
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        navigationIcon = {
                            if (showProfileScreen) {
                                IconButton(
                                    onClick = { showProfileScreen = false },
                                    modifier = Modifier.testTag("profile_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        },
                        title = {
                            if (showProfileScreen) {
                                Text(
                                    text = appStrings.studentProfileTitle,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            } else {
                                DeserversBrandWordmark(compact = true)
                            }
                        },
                        actions = {
                            var showTopBarOverflow by remember { mutableStateOf(false) }

                            Surface(
                                onClick = { showLanguageDialog = true },
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .padding(end = 2.dp)
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("topbar_language_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Translate,
                                        contentDescription = appStrings.chooseLanguageTitle,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = currentLanguage.shortBadge,
                                        maxLines = 1,
                                        softWrap = false,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    aiStudioInitialTab = AiStudioSectionTab.CHAT_SEARCH
                                    showAiStudioHub = true
                                },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("topbar_rag_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "Deservers Gemini Studio",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            IconButton(
                                onClick = { showProfileScreen = !showProfileScreen },
                                modifier = Modifier.testTag("topbar_profile_button")
                            ) {
                                Icon(
                                    imageVector = if (showProfileScreen) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle,
                                    contentDescription = appStrings.studentProfileTitle,
                                    tint = if (showProfileScreen || isAuthenticated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Box {
                                IconButton(
                                    onClick = { showTopBarOverflow = true },
                                    modifier = Modifier.testTag("topbar_more_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = "More options"
                                    )
                                }
                                DropdownMenu(
                                    expanded = showTopBarOverflow,
                                    onDismissRequest = { showTopBarOverflow = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Karnataka Centers Map") },
                                        leadingIcon = { Icon(Icons.Filled.Map, contentDescription = null) },
                                        onClick = {
                                            showTopBarOverflow = false
                                            showCentersMapSheet = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("App Theme (${themeMode.shortLabel})") },
                                        leadingIcon = { Icon(Icons.Filled.Contrast, contentDescription = null) },
                                        onClick = {
                                            showTopBarOverflow = false
                                            showThemeDialog = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Share Deservers App") },
                                        leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                                        onClick = {
                                            showTopBarOverflow = false
                                            val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(android.content.Intent.EXTRA_SUBJECT, "Check out Deservers")
                                                putExtra(
                                                    android.content.Intent.EXTRA_TEXT,
                                                    "Check out DESERVERS — Karnataka & All-India Scholarships, Loans, and Fresh vs Renewal Rule Solver: https://ais-pre-ca4ttyhk5gghavldb2pjzx-1012557423521.asia-southeast1.run.app"
                                                )
                                            }
                                            context.startActivity(android.content.Intent.createChooser(sendIntent, "Share Deservers via"))
                                        }
                                    )
                                }
                            }
                        }
                    )
                },
                floatingActionButton = {
                    if (!showProfileScreen && activeTab != DeserversTab.SOLUTIONS) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                ragFocusScheme = null
                                showRagAssistant = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null
                                )
                            },
                            text = {
                                Text(
                                    text = appStrings.ragAskAiChip,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("rag_assistant_fab")
                        )
                    }
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            DeserversTab.entries.forEach { tab ->
                                val selected = !showProfileScreen && activeTab == tab
                                val tabLabel = tab.localizedLabel(appStrings)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        showProfileScreen = false
                                        activeTab = tab
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tabLabel
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tabLabel,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail {
                        DeserversTab.entries.forEach { tab ->
                            val selected = !showProfileScreen && activeTab == tab
                            val tabLabel = tab.localizedLabel(appStrings)
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    showProfileScreen = false
                                    activeTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel
                                    )
                                },
                                label = { Text(tabLabel) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (showProfileScreen) {
                        ProfileScreen(
                            isAuthenticated = isAuthenticated,
                            displayName = userDisplayName,
                            userEmail = userEmail,
                            profile = studentProfile,
                            trackedState = trackedSchemesState,
                            readinessState = readinessState,
                            onUpdateReadiness = onUpdateReadiness,
                            onDisplayNameChange = onDisplayNameChange,
                            onProfileUpdate = onProfileUpdate,
                            onSaveProfile = onSyncProfile,
                            onAddSchemeToApplying = { scheme, mode ->
                                onTrackFromDetail(scheme, mode)
                            },
                            onUpdateTrackedStatus = onUpdateStatus,
                            onRemoveTracked = onRemoveTracked,
                            onOpenSchemeDetail = { selectedSchemeForDetail = it },
                            onOpenFullTracker = {
                                showProfileScreen = false
                                activeTab = DeserversTab.TRACKER
                            },
                            onOpenLanguagePicker = { showLanguageDialog = true },
                            themeMode = themeMode,
                            onThemeModeSelect = onThemeModeChange,
                            onOpenThemePicker = { showThemeDialog = true },
                            onSignInClick = onSignInClick,
                            onSignOutClick = onSignOutClick,
                            onDeleteAccountClick = onDeleteAccountClick
                        )
                    } else {
                    when (activeTab) {
                        DeserversTab.EXPLORE -> {
                            DiscoverScreen(
                                schemes = filteredSchemes,
                                trackedIds = trackedIds,
                                compareIds = compareSchemeIds,
                                liveUpdatesCount = (schemeUpdatesState as? UiState.Success)?.data?.size ?: 0,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                onlyKarnataka = onlyKarnataka,
                                onlyMissedFriendly = onlyMissedFriendly,
                                onlyGirlsOnly = onlyGirlsOnly,
                                onSearchChange = onSearchChange,
                                onCategorySelect = onCategorySelect,
                                onToggleKarnataka = onToggleKarnataka,
                                onToggleMissedFriendly = onToggleMissedFriendly,
                                onToggleGirlsOnly = onToggleGirlsOnly,
                                onSchemeClick = { selectedSchemeForDetail = it },
                                onBookmarkClick = onBookmarkClick,
                                onToggleCompare = { onToggleCompareScheme(it.id) },
                                onOpenCompareSheet = { showCompareSheet = true },
                                onOpenLiveUpdatesSheet = { showLiveUpdatesSheet = true },
                                onOpenSolverTab = { activeTab = DeserversTab.SOLVER },
                                onOpenAiStudioTab = { tab ->
                                    aiStudioInitialTab = tab
                                    showAiStudioHub = true
                                },
                                onOpenCentersMap = { showCentersMapSheet = true },
                                themeMode = themeMode,
                                onOpenThemePicker = { showThemeDialog = true }
                            )
                        }

                        DeserversTab.MANAGEMENT -> {
                            ManagementStudentsScreen(
                                profile = studentProfile,
                                trackedIds = trackedIds,
                                onSchemeClick = { selectedSchemeForDetail = it },
                                onBookmarkClick = onBookmarkClick
                            )
                        }

                        DeserversTab.SOLVER -> {
                            RuleSolverScreen(
                                profile = studentProfile,
                                results = eligibilityResults,
                                stackSelectedIds = stackSelectedIds,
                                stackAnalysis = stackAnalysis,
                                onProfileUpdate = onProfileUpdate,
                                onSyncProfile = onSyncProfile,
                                onToggleStackScheme = onToggleStackScheme,
                                onOpenSchemeDetail = { selectedSchemeForDetail = it }
                            )
                        }

                        DeserversTab.LOANS -> {
                            LoansAndCalcScreen(
                                trackedIds = trackedIds,
                                onSchemeClick = { selectedSchemeForDetail = it },
                                onBookmarkClick = onBookmarkClick
                            )
                        }

                        DeserversTab.SOLUTIONS -> {
                            if (!isAuthenticated || peerSolutionsState == null) {
                                SignInGateScreen(
                                    title = appStrings.discussBoardTitle,
                                    subtitle = "Sign in with Google to ask scholarship or renewal questions, read peer answers, and share solutions with fellow students.",
                                    showCommunityArt = true
                                )
                            } else {
                                PeerSolutionsScreen(
                                    solutionsState = peerSolutionsState,
                                    votedIds = votedSolutionIds,
                                    currentUserId = currentUserId,
                                    selectedTag = selectedSolutionTag,
                                    selectedPostType = selectedPostType,
                                    searchQuery = discussionSearchQuery,
                                    activeThreadPostId = activeThreadPostId,
                                    activeThreadRepliesState = activeThreadRepliesState,
                                    initialShareScheme = shareSchemePrefill,
                                    onClearInitialShareScheme = { shareSchemePrefill = null },
                                    onSelectTag = onSelectSolutionTag,
                                    onSelectPostType = onSelectPostType,
                                    onSearchQueryChange = onDiscussionSearchChange,
                                    onOpenThread = onOpenThread,
                                    onCloseThread = onCloseThread,
                                    onPostReply = onPostReply,
                                    onDeleteReply = onDeleteReply,
                                    onUpvote = onUpvoteSolution,
                                    onDeleteOwnSolution = onDeleteSolution,
                                    onPublishPost = onPublishPost
                                )
                            }
                        }

                        DeserversTab.TRACKER -> {
                            if (!isAuthenticated || trackedSchemesState == null) {
                                SignInGateScreen(
                                    title = "Sync Your Document Checklists",
                                    subtitle = "Sign in with Google to save scholarships & loans, track Fresh vs Renewal documents, and keep your RD & acknowledgment notes backed up.",
                                    showCommunityArt = false
                                )
                            } else {
                                TrackerScreen(
                                    trackedState = trackedSchemesState,
                                    readinessState = readinessState,
                                    onUpdateReadiness = onUpdateReadiness,
                                    onToggleDoc = onToggleDoc,
                                    onUpdateStatus = onUpdateStatus,
                                    onRemove = onRemoveTracked,
                                    onOpenScheme = { selectedSchemeForDetail = it },
                                    onExploreClick = { activeTab = DeserversTab.EXPLORE }
                                )
                            }
                        }
                    }
                    }
                }
            }
        }
    }

    selectedSchemeForDetail?.let { scheme ->
        val evalResult = remember(scheme, studentProfile) {
            EligibilityEngine.evaluateScheme(scheme, studentProfile)
        }
        SchemeDetailSheet(
            scheme = scheme,
            eligibilityResult = evalResult,
            isTracked = scheme.id in trackedIds,
            isCompared = scheme.id in compareSchemeIds,
            onDismiss = { selectedSchemeForDetail = null },
            onTrackClick = { mode -> onTrackFromDetail(scheme, mode) },
            onCompareToggle = { onToggleCompareScheme(scheme.id) },
            onShareExperienceClick = { targetScheme ->
                if (!isAuthenticated && onShareExperienceFromDetail != null) {
                    onShareExperienceFromDetail()
                } else {
                    selectedSchemeForDetail = null
                    shareSchemePrefill = targetScheme
                    activeTab = DeserversTab.SOLUTIONS
                }
            },
            onAskAiClick = { targetScheme ->
                selectedSchemeForDetail = null
                ragFocusScheme = targetScheme
                showRagAssistant = true
            }
        )
    }

    if (showRagAssistant) {
        RagAssistantSheet(
            messages = ragMessages,
            inferenceState = ragInferenceState,
            metrics = ragMetrics,
            customCirculars = ragCirculars,
            statusNote = ragStatusNote,
            profile = studentProfile,
            initialFocusScheme = ragFocusScheme,
            onAskQuestion = { query, focusSchemeId ->
                ragViewModel.askQuestion(
                    query = query,
                    profile = studentProfile,
                    language = currentLanguage,
                    focusSchemeId = focusSchemeId
                )
            },
            onScanNoticePhoto = { bitmap ->
                ragViewModel.scanNoticeImage(
                    bitmap = bitmap,
                    profile = studentProfile,
                    language = currentLanguage
                )
            },
            onIngestCircular = { title, body, autoSummarize ->
                ragViewModel.ingestCircular(
                    title = title,
                    rawText = body,
                    profile = studentProfile,
                    language = currentLanguage,
                    autoSummarize = autoSummarize
                )
            },
            onRemoveCircular = ragViewModel::removeCircular,
            onRetryLast = { ragViewModel.retryLastQuestion(studentProfile, currentLanguage) },
            onClearChat = ragViewModel::clearChat,
            onClearStatusNote = ragViewModel::clearStatusNote,
            onOpenSchemeDetail = { scheme ->
                showRagAssistant = false
                ragFocusScheme = null
                selectedSchemeForDetail = scheme
            },
            onDismiss = {
                showRagAssistant = false
                ragFocusScheme = null
            }
        )
    }

    if (showLiveUpdatesSheet) {
        LiveUpdatesSheet(
            isAuthenticated = isAuthenticated,
            currentUserId = currentUserId,
            updatesState = schemeUpdatesState,
            onPublishUpdate = onPublishSchemeUpdate,
            onDeleteUpdate = onDeleteSchemeUpdate,
            onOpenSchemeDetail = { scheme ->
                showLiveUpdatesSheet = false
                selectedSchemeForDetail = scheme
            },
            onSignInPrompt = {
                showLiveUpdatesSheet = false
                onSignInPromptForUpdates()
            },
            onDismiss = { showLiveUpdatesSheet = false }
        )
    }

    if (showCompareSheet) {
        val comparedSchemes = remember(compareSchemeIds) {
            compareSchemeIds.mapNotNull { SchemeCatalog.getSchemeById(it) }
        }
        SchemeCompareSheet(
            schemes = comparedSchemes,
            onRemoveScheme = onToggleCompareScheme,
            onClearAll = {
                onClearCompareSchemes()
                showCompareSheet = false
            },
            onOpenDetail = { scheme ->
                showCompareSheet = false
                selectedSchemeForDetail = scheme
            },
            onDismiss = { showCompareSheet = false }
        )
    }

    if (showAiStudioHub) {
        AiStudioHubSheet(
            profile = studentProfile,
            initialTab = aiStudioInitialTab,
            onOpenRagAssistant = {
                ragFocusScheme = null
                showRagAssistant = true
            },
            onDismiss = { showAiStudioHub = false }
        )
    }

    if (showCentersMapSheet) {
        KarnatakaCentersMapSheet(
            onDismiss = { showCentersMapSheet = false }
        )
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            selectedLanguage = currentLanguage,
            onSelectLanguage = { newLang ->
                currentLanguage = newLang
                LanguagePreferences.save(context, newLang)
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showThemeDialog) {
        ThemePickerDialog(
            selectedMode = themeMode,
            onSelectMode = onThemeModeChange,
            onDismiss = { showThemeDialog = false }
        )
    }
    }
}
