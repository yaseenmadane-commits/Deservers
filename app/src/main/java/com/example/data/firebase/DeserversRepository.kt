package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class DeserversRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    suspend fun saveUserProfile(profile: UserProfileDoc): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mapOf(
                    "displayName" to profile.displayName.take(80).ifBlank { "Student" },
                    "domicileState" to profile.domicileState.take(40).ifBlank { "Karnataka" },
                    "category" to profile.category,
                    "minorityGroup" to profile.minorityGroup,
                    "gender" to profile.gender,
                    "educationLevel" to profile.educationLevel,
                    "currentStudyYear" to profile.currentStudyYear.coerceIn(1L, 6L),
                    "missedFirstYear" to profile.missedFirstYear,
                    "incomeLakhs" to profile.incomeLakhs.coerceIn(0.0, 100.0),
                    "seatType" to profile.seatType,
                    "proUnlocked" to profile.proUnlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                docRef.set(profile.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeTrackedSchemes(userId: String): Flow<List<TrackedSchemeDoc>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/tracked_schemes"
        emitAll(
            db.collection("users").document(userId).collection("tracked_schemes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TrackedSchemeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun upsertTrackedScheme(
        schemeId: String,
        schemeName: String,
        applicationMode: ApplicationMode,
        status: TrackingStatus,
        checkedDocs: List<String>,
        personalNote: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tracked_schemes/$schemeId"
        return try {
            val uid = requireUserId()
            require(schemeId.isNotBlank()) { "Scheme ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("tracked_schemes").document(schemeId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "schemeName" to schemeName.take(160),
                    "applicationMode" to applicationMode.name,
                    "status" to status.name,
                    "checkedDocs" to checkedDocs.take(30).map { it.take(160) },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!personalNote.isNullOrBlank()) {
                    updates["personalNote"] = personalNote.take(500)
                }
                docRef.update(updates).await()
            } else {
                val doc = TrackedSchemeDoc(
                    schemeId = schemeId,
                    schemeName = schemeName,
                    applicationMode = applicationMode.name,
                    status = status.name,
                    checkedDocs = checkedDocs,
                    personalNote = personalNote
                )
                docRef.set(doc.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTrackedScheme(schemeId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tracked_schemes/$schemeId"
        return try {
            val uid = requireUserId()
            require(schemeId.isNotBlank()) { "Scheme ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("tracked_schemes").document(schemeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observePeerSolutions(userId: String): Flow<List<PeerSolutionDoc>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "peer_solutions"
        emitAll(
            db.collection("peer_solutions")
                .whereEqualTo("visibility", "PUBLISHED")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PeerSolutionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.helpfulCount }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeVotedSolutionIds(userId: String): Flow<Set<String>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/voted_solutions"
        emitAll(
            db.collection("users").document(userId).collection("voted_solutions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(VotedSolutionRefDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.solutionId.ifBlank { it.id } }
                        .toSet()
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun publishPeerSolution(
        authorName: String,
        schemeId: String,
        schemeName: String,
        postType: PostType = PostType.EXPERIENCE,
        situationTag: SituationTag,
        problemTitle: String,
        solutionSteps: String,
        outcomeNote: String?
    ): Result<Unit> {
        val solId = "sol_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docPath = "peer_solutions/$solId"
        return try {
            val uid = requireUserId()
            require(problemTitle.trim().length in 5..140) { "Title must be 5 to 140 characters." }
            require(solutionSteps.trim().length in 10..2000) { "Details must be 10 to 2000 characters." }
            val doc = PeerSolutionDoc(
                authorId = uid,
                authorName = authorName.trim().ifBlank { "Karnataka Student" },
                schemeId = schemeId,
                schemeName = schemeName,
                postType = postType.name,
                situationTag = situationTag.name,
                problemTitle = problemTitle.trim(),
                solutionSteps = solutionSteps.trim(),
                outcomeNote = outcomeNote?.trim()?.takeIf { it.isNotBlank() }
            )
            db.collection("peer_solutions").document(solId).set(doc.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeDiscussionReplies(userId: String, solutionId: String): Flow<List<DiscussionReplyDoc>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        require(solutionId.isNotBlank()) { "Solution ID must not be blank" }
        val path = "peer_solutions/$solutionId/replies"
        emitAll(
            db.collection("peer_solutions").document(solutionId).collection("replies")
                .whereEqualTo("solutionId", solutionId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DiscussionReplyDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun addDiscussionReply(
        solutionId: String,
        authorName: String,
        body: String
    ): Result<Unit> {
        val replyId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docPath = "peer_solutions/$solutionId/replies/$replyId"
        return try {
            val uid = requireUserId()
            require(solutionId.isNotBlank()) { "Post ID cannot be blank." }
            val trimmedBody = body.trim()
            require(trimmedBody.length in 3..1500) { "Reply must be 3 to 1500 characters." }

            val parentRef = db.collection("peer_solutions").document(solutionId)
            val replyRef = parentRef.collection("replies").document(replyId)
            val replyDoc = DiscussionReplyDoc(
                solutionId = solutionId,
                authorId = uid,
                authorName = authorName.trim().ifBlank { "Karnataka Student" },
                body = trimmedBody
            )

            val batch = db.batch()
            batch.set(replyRef, replyDoc.toCreateMap(uid, solutionId))
            batch.update(
                parentRef,
                mapOf(
                    "replyCount" to FieldValue.increment(1L),
                    "lastReplyId" to replyId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteDiscussionReply(solutionId: String, replyId: String): Result<Unit> {
        val docPath = "peer_solutions/$solutionId/replies/$replyId"
        return try {
            requireUserId()
            require(solutionId.isNotBlank() && replyId.isNotBlank()) { "IDs cannot be blank" }
            db.collection("peer_solutions").document(solutionId).collection("replies").document(replyId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upvotePeerSolution(solutionId: String): Result<Unit> {
        val docPath = "peer_solutions/$solutionId"
        return try {
            val uid = requireUserId()
            require(solutionId.isNotBlank()) { "Solution ID cannot be blank" }
            val solutionRef = db.collection("peer_solutions").document(solutionId)
            val voteLockRef = solutionRef.collection("helpful_votes").document(uid)
            val userVoteRef = db.collection("users").document(uid).collection("voted_solutions").document(solutionId)

            val batch = db.batch()
            batch.update(
                solutionRef,
                mapOf(
                    "helpfulCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                voteLockRef,
                mapOf(
                    "voterId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userVoteRef,
                mapOf(
                    "solutionId" to solutionId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePeerSolution(solutionId: String): Result<Unit> {
        val docPath = "peer_solutions/$solutionId"
        return try {
            requireUserId()
            require(solutionId.isNotBlank()) { "Solution ID cannot be blank" }
            db.collection("peer_solutions").document(solutionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeSchemeUpdates(userId: String): Flow<List<SchemeUpdateDoc>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "scheme_updates"
        emitAll(
            db.collection("scheme_updates")
                .whereEqualTo("visibility", "PUBLISHED")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SchemeUpdateDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun publishSchemeUpdate(
        authorName: String,
        schemeTitle: String,
        portalName: String,
        portalUrl: String,
        updateType: SchemeUpdateType,
        deadlineLabel: String,
        summary: String
    ): Result<Unit> {
        val updateId = "upd_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docPath = "scheme_updates/$updateId"
        return try {
            val uid = requireUserId()
            val cleanTitle = schemeTitle.trim()
            val cleanPortal = portalName.trim()
            val cleanUrl = portalUrl.trim()
            val cleanDeadline = deadlineLabel.trim()
            val cleanSummary = summary.trim()
            require(cleanTitle.length in 4..140) { "Scheme title must be 4 to 140 characters." }
            require(cleanPortal.length in 2..80) { "Portal name must be 2 to 80 characters." }
            require(cleanUrl.startsWith("https://") && cleanUrl.length in 10..300) { "Official portal URL must start with https://" }
            require(cleanDeadline.length in 3..60) { "Deadline label must be 3 to 60 characters." }
            require(cleanSummary.length in 10..1000) { "Update summary must be 10 to 1000 characters." }

            val doc = SchemeUpdateDoc(
                authorId = uid,
                authorName = authorName.trim().ifBlank { "Karnataka Student" },
                schemeTitle = cleanTitle,
                portalName = cleanPortal,
                portalUrl = cleanUrl,
                updateType = updateType.name,
                deadlineLabel = cleanDeadline,
                summary = cleanSummary
            )
            db.collection("scheme_updates").document(updateId).set(doc.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSchemeUpdate(updateId: String): Result<Unit> {
        val docPath = "scheme_updates/$updateId"
        return try {
            requireUserId()
            require(updateId.isNotBlank()) { "Update ID cannot be blank" }
            db.collection("scheme_updates").document(updateId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(userId: String): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            require(uid == userId) { "Can only delete the signed-in user's own data." }

            val userDocRef = db.collection("users").document(uid)
            val refsToDelete = mutableListOf<com.google.firebase.firestore.DocumentReference>()

            refsToDelete += userDocRef.collection("tracked_schemes").get().await().documents.map { it.reference }
            refsToDelete += userDocRef.collection("voted_solutions").get().await().documents.map { it.reference }
            refsToDelete += db.collection("peer_solutions")
                .whereEqualTo("authorId", uid)
                .get()
                .await()
                .documents
                .map { it.reference }
            refsToDelete += db.collection("scheme_updates")
                .whereEqualTo("authorId", uid)
                .get()
                .await()
                .documents
                .map { it.reference }
            refsToDelete += userDocRef

            refsToDelete.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { ref -> batch.delete(ref) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
