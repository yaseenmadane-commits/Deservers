package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EligibilityEngine
import com.example.data.SchemeCatalog
import com.example.data.firebase.DeserversRepository
import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class DeserversViewModel(
    private val repository: DeserversRepository,
    private val currentUserId: String,
    private val userDisplayName: String
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<DiscoverFilterGroup?>(null)
    val selectedCategory: StateFlow<DiscoverFilterGroup?> = _selectedCategory.asStateFlow()

    private val _onlyKarnatakaDomicile = MutableStateFlow(false)
    val onlyKarnatakaDomicile: StateFlow<Boolean> = _onlyKarnatakaDomicile.asStateFlow()

    private val _onlyMissedFirstYearFriendly = MutableStateFlow(false)
    val onlyMissedFirstYearFriendly: StateFlow<Boolean> = _onlyMissedFirstYearFriendly.asStateFlow()

    private val _onlyGirlsOnly = MutableStateFlow(false)
    val onlyGirlsOnly: StateFlow<Boolean> = _onlyGirlsOnly.asStateFlow()

    private val _studentProfile = MutableStateFlow(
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
    val studentProfile: StateFlow<StudentProfileInput> = _studentProfile.asStateFlow()

    private val _profileDisplayName = MutableStateFlow(userDisplayName.ifBlank { "Karnataka Student" })
    val profileDisplayName: StateFlow<String> = _profileDisplayName.asStateFlow()

    private val _stackSelectedIds = MutableStateFlow(setOf("ssp_obc_bcwd", "vidyasiri_vfas", "arivu_loan"))
    val stackSelectedIds: StateFlow<Set<String>> = _stackSelectedIds.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _selectedSolutionTag = MutableStateFlow<SituationTag?>(null)
    val selectedSolutionTag: StateFlow<SituationTag?> = _selectedSolutionTag.asStateFlow()

    private val _selectedPostType = MutableStateFlow<PostType?>(null)
    val selectedPostType: StateFlow<PostType?> = _selectedPostType.asStateFlow()

    private val _discussionSearchQuery = MutableStateFlow("")
    val discussionSearchQuery: StateFlow<String> = _discussionSearchQuery.asStateFlow()

    private val _activeThreadPostId = MutableStateFlow<String?>(null)
    val activeThreadPostId: StateFlow<String?> = _activeThreadPostId.asStateFlow()

    private val _compareSchemeIds = MutableStateFlow<List<String>>(emptyList())
    val compareSchemeIds: StateFlow<List<String>> = _compareSchemeIds.asStateFlow()

    // Real-time Firestore flows with two-tier CancellationException unwrapping
    val trackedSchemesState: StateFlow<UiState<List<TrackedSchemeDoc>>> =
        repository.observeTrackedSchemes(currentUserId)
            .map<List<TrackedSchemeDoc>, UiState<List<TrackedSchemeDoc>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing tracked schemes", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load saved schemes"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val peerSolutionsState: StateFlow<UiState<List<PeerSolutionDoc>>> =
        repository.observePeerSolutions(currentUserId)
            .map<List<PeerSolutionDoc>, UiState<List<PeerSolutionDoc>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing peer solutions", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load community solutions"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val votedSolutionIds: StateFlow<Set<String>> =
        repository.observeVotedSolutionIds(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(emptySet())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptySet()
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeThreadRepliesState: StateFlow<UiState<List<DiscussionReplyDoc>>> =
        _activeThreadPostId.flatMapLatest { postId ->
            if (postId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeDiscussionReplies(currentUserId, postId)
                    .map<List<DiscussionReplyDoc>, UiState<List<DiscussionReplyDoc>>> { UiState.Success(it) }
                    .onStart { emit(UiState.Loading) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing thread replies", rootError)
                        emit(UiState.Error(rootError.localizedMessage ?: "Failed to load replies"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(emptyList())
        )

    val schemeUpdatesState: StateFlow<UiState<List<SchemeUpdateDoc>>> =
        repository.observeSchemeUpdates(currentUserId)
            .map<List<SchemeUpdateDoc>, UiState<List<SchemeUpdateDoc>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing live scheme updates", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load live updates"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val filteredSchemes: StateFlow<List<Scheme>> = combine(
        _searchQuery,
        _selectedCategory,
        _onlyKarnatakaDomicile,
        _onlyMissedFirstYearFriendly,
        _onlyGirlsOnly
    ) { query, cat, kaOnly, missedFriendly, girlsOnly ->
        SchemeCatalog.allSchemes.filter { scheme ->
            val matchesQuery = SchemeCatalog.matchesSearchQuery(scheme, query)
            val matchesCat = cat == null || cat.matches(scheme)
            val matchesKa = !kaOnly || scheme.eligibility.karnatakaDomicileRequired
            val matchesMissed = !missedFriendly ||
                scheme.yearPathRule.missedFirstYearMode != ApplicationMode.INELIGIBLE
            val matchesGirls = !girlsOnly || scheme.eligibility.girlsOnly
            matchesQuery && matchesCat && matchesKa && matchesMissed && matchesGirls
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = SchemeCatalog.allSchemes
    )

    val eligibilityResults: StateFlow<List<EligibilityResult>> =
        _studentProfile.map { profile ->
            EligibilityEngine.evaluateAll(profile)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = EligibilityEngine.evaluateAll(_studentProfile.value)
        )

    val stackAnalysis: StateFlow<EligibilityEngine.StackAnalysis> =
        _stackSelectedIds.map { ids ->
            val selected = ids.mapNotNull { SchemeCatalog.getSchemeById(it) }
            EligibilityEngine.analyzeStack(selected)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = EligibilityEngine.analyzeStack(emptyList())
        )

    init {
        viewModelScope.launch {
            repository.observeUserProfile(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                }
                .collect { doc ->
                    if (doc != null) {
                        _studentProfile.value = doc.toProfileInput(
                            receivedLastYear = _studentProfile.value.receivedLastYear,
                            isLateralEntry = _studentProfile.value.isLateralEntry,
                            isDifferentlyAbled = _studentProfile.value.isDifferentlyAbled,
                            prevPercent = _studentProfile.value.previousExamPercent
                        )
                        if (doc.displayName.isNotBlank()) {
                            _profileDisplayName.value = doc.displayName
                        }
                    }
                }
        }
    }

    fun updateSearchQuery(q: String) { _searchQuery.value = q }
    fun selectCategory(cat: DiscoverFilterGroup?) { _selectedCategory.value = cat }
    fun toggleKarnatakaOnly() { _onlyKarnatakaDomicile.value = !_onlyKarnatakaDomicile.value }
    fun toggleMissedFriendlyOnly() { _onlyMissedFirstYearFriendly.value = !_onlyMissedFirstYearFriendly.value }
    fun toggleGirlsOnly() { _onlyGirlsOnly.value = !_onlyGirlsOnly.value }
    fun selectSolutionTag(tag: SituationTag?) { _selectedSolutionTag.value = tag }
    fun selectPostType(type: PostType?) { _selectedPostType.value = type }
    fun updateDiscussionSearchQuery(query: String) { _discussionSearchQuery.value = query }
    fun openDiscussionThread(solutionId: String) { _activeThreadPostId.value = solutionId }
    fun closeDiscussionThread() { _activeThreadPostId.value = null }
    fun clearActionMessage() { _actionMessage.value = null }

    fun updateDisplayName(name: String) {
        _profileDisplayName.value = name.take(80)
    }

    fun updateProfile(transform: (StudentProfileInput) -> StudentProfileInput) {
        val updated = transform(_studentProfile.value)
        _studentProfile.value = updated
    }

    fun saveProfileToCloud() {
        val p = _studentProfile.value
        val resolvedName = _profileDisplayName.value.trim().take(80).ifBlank { "Karnataka Student" }
        val doc = UserProfileDoc(
            userId = currentUserId,
            displayName = resolvedName,
            domicileState = if (p.domicileKarnataka) "Karnataka" else "Other State",
            category = p.category.name,
            minorityGroup = p.minorityGroup.name,
            gender = p.gender.name,
            educationLevel = p.educationLevel.name,
            currentStudyYear = p.currentStudyYear.toLong(),
            missedFirstYear = p.missedFirstYear,
            incomeLakhs = p.annualIncomeLakhs,
            seatType = p.seatType.name,
            proUnlocked = false
        )
        viewModelScope.launch {
            val result = repository.saveUserProfile(doc)
            _actionMessage.value = if (result.isSuccess) {
                "Academic profile saved to cloud."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Failed to save profile."
            }
        }
    }

    fun toggleStackScheme(schemeId: String) {
        val current = _stackSelectedIds.value.toMutableSet()
        if (!current.add(schemeId)) {
            current.remove(schemeId)
        }
        _stackSelectedIds.value = current
    }

    fun trackOrUpdateScheme(
        scheme: Scheme,
        mode: ApplicationMode,
        status: TrackingStatus = TrackingStatus.SAVED,
        checkedDocs: List<String> = emptyList(),
        note: String? = null
    ) {
        viewModelScope.launch {
            val result = repository.upsertTrackedScheme(
                schemeId = scheme.id,
                schemeName = scheme.name,
                applicationMode = mode,
                status = status,
                checkedDocs = checkedDocs,
                personalNote = note
            )
            _actionMessage.value = if (result.isSuccess) {
                "Saved '${scheme.shortName}' to My Tracker."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not save scheme."
            }
        }
    }

    fun toggleDocumentChecked(tracked: TrackedSchemeDoc, docName: String) {
        val nextDocs = tracked.checkedDocs.toMutableList()
        if (nextDocs.contains(docName)) nextDocs.remove(docName) else nextDocs.add(docName)
        val mode = ApplicationMode.entries.firstOrNull { it.name == tracked.applicationMode } ?: ApplicationMode.FRESH
        val currentStatus = TrackingStatus.fromRaw(tracked.status)
        val nextStatus = if (nextDocs.isNotEmpty() && currentStatus == TrackingStatus.SAVED) {
            TrackingStatus.PREPARING
        } else {
            currentStatus
        }
        viewModelScope.launch {
            val result = repository.upsertTrackedScheme(
                schemeId = tracked.schemeId,
                schemeName = tracked.schemeName,
                applicationMode = mode,
                status = nextStatus,
                checkedDocs = nextDocs,
                personalNote = tracked.personalNote
            )
            if (result.isFailure) {
                _actionMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to update checklist."
            }
        }
    }

    fun updateTrackedStatus(tracked: TrackedSchemeDoc, newStatus: TrackingStatus, note: String? = tracked.personalNote) {
        val mode = ApplicationMode.entries.firstOrNull { it.name == tracked.applicationMode } ?: ApplicationMode.FRESH
        viewModelScope.launch {
            val result = repository.upsertTrackedScheme(
                schemeId = tracked.schemeId,
                schemeName = tracked.schemeName,
                applicationMode = mode,
                status = newStatus,
                checkedDocs = tracked.checkedDocs,
                personalNote = note
            )
            _actionMessage.value = if (result.isSuccess) {
                "Updated status to ${newStatus.label}."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Update failed."
            }
        }
    }

    fun removeTrackedScheme(schemeId: String) {
        viewModelScope.launch {
            val result = repository.deleteTrackedScheme(schemeId)
            _actionMessage.value = if (result.isSuccess) "Removed from tracker." else "Failed to remove."
        }
    }

    fun publishPeerSolution(
        scheme: Scheme,
        postType: PostType,
        situationTag: SituationTag,
        problemTitle: String,
        solutionSteps: String,
        outcomeNote: String?
    ) {
        viewModelScope.launch {
            val author = _profileDisplayName.value.trim().ifBlank { userDisplayName.ifBlank { "Karnataka Student" } }
            val result = repository.publishPeerSolution(
                authorName = author,
                schemeId = scheme.id,
                schemeName = scheme.shortName,
                postType = postType,
                situationTag = situationTag,
                problemTitle = problemTitle,
                solutionSteps = solutionSteps,
                outcomeNote = outcomeNote
            )
            _actionMessage.value = if (result.isSuccess) {
                if (postType == PostType.QUESTION) {
                    "Your question is live on the discussion board!"
                } else {
                    "Thank you! Your experience is live to help fellow students."
                }
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not publish post."
            }
        }
    }

    fun postDiscussionReply(solutionId: String, body: String) {
        viewModelScope.launch {
            val author = _profileDisplayName.value.trim().ifBlank { userDisplayName.ifBlank { "Karnataka Student" } }
            val result = repository.addDiscussionReply(
                solutionId = solutionId,
                authorName = author,
                body = body
            )
            if (result.isFailure) {
                _actionMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to post reply."
            }
        }
    }

    fun deleteDiscussionReply(solutionId: String, replyId: String) {
        viewModelScope.launch {
            val result = repository.deleteDiscussionReply(solutionId, replyId)
            _actionMessage.value = if (result.isSuccess) "Reply removed." else "Could not remove reply."
        }
    }

    fun upvotePeerSolution(solutionId: String) {
        viewModelScope.launch {
            val result = repository.upvotePeerSolution(solutionId)
            if (result.isFailure) {
                _actionMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Already marked helpful."
            }
        }
    }

    fun deletePeerSolution(solutionId: String) {
        viewModelScope.launch {
            val result = repository.deletePeerSolution(solutionId)
            if (result.isSuccess && _activeThreadPostId.value == solutionId) {
                _activeThreadPostId.value = null
            }
            _actionMessage.value = if (result.isSuccess) "Post deleted." else "Could not delete post."
        }
    }

    fun toggleCompareScheme(schemeId: String) {
        val current = _compareSchemeIds.value.toMutableList()
        if (current.contains(schemeId)) {
            current.remove(schemeId)
        } else {
            if (current.size >= 2) {
                current.removeAt(0)
            }
            current.add(schemeId)
        }
        _compareSchemeIds.value = current
    }

    fun clearCompareSchemes() {
        _compareSchemeIds.value = emptyList()
    }

    fun publishSchemeUpdate(
        schemeTitle: String,
        portalName: String,
        portalUrl: String,
        updateType: SchemeUpdateType,
        deadlineLabel: String,
        summary: String
    ) {
        viewModelScope.launch {
            val author = _profileDisplayName.value.trim().ifBlank { userDisplayName.ifBlank { "Karnataka Student" } }
            val result = repository.publishSchemeUpdate(
                authorName = author,
                schemeTitle = schemeTitle,
                portalName = portalName,
                portalUrl = portalUrl,
                updateType = updateType,
                deadlineLabel = deadlineLabel,
                summary = summary
            )
            _actionMessage.value = if (result.isSuccess) {
                "Live update published to feed & RAG assistant!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not publish update."
            }
        }
    }

    fun deleteSchemeUpdate(updateId: String) {
        viewModelScope.launch {
            val result = repository.deleteSchemeUpdate(updateId)
            _actionMessage.value = if (result.isSuccess) "Update removed." else "Could not remove update."
        }
    }

    fun deleteAccountAndCloudData(
        onDeletedCleanup: () -> Unit
    ) {
        viewModelScope.launch {
            val dataResult = repository.deleteAllUserData(currentUserId)
            if (dataResult.isFailure) {
                _actionMessage.value = dataResult.exceptionOrNull()?.localizedMessage
                    ?: "Could not delete cloud data. Please try again."
                return@launch
            }

            var authNote = "Account and all cloud data permanently deleted."
            try {
                Firebase.auth.currentUser?.delete()?.await()
            } catch (_: FirebaseAuthRecentLoginRequiredException) {
                authNote = "All cloud profile & tracked data deleted. Signed out; sign in again if you also want to revoke the auth record."
            } catch (e: Exception) {
                Log.w(TAG, "Auth user deletion fell back to sign-out after data wipe", e)
                authNote = "All cloud data deleted and signed out."
            }
            _actionMessage.value = authNote
            onDeletedCleanup()
        }
    }

    private companion object {
        const val TAG = "DeserversVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
