package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class TrackingStatus(val label: String) {
    SAVED("Saved"),
    PREPARING("Docs Ready"),
    APPLIED("Applied"),
    SANCTIONED("Sanctioned");

    companion object {
        fun fromRaw(raw: String?): TrackingStatus =
            entries.firstOrNull { it.name == raw } ?: SAVED
    }
}

enum class SituationTag(val label: String) {
    MISSED_FIRST_YEAR("Missed 1st Year"),
    RENEWAL_TRAP("Renewal Trap"),
    RD_CERTIFICATE("RD / Income Cert"),
    BANK_SEEDING("Bank / NPCI DBT"),
    PORTAL_GLITCH("Portal Glitch"),
    LOAN_SUBSIDY("Loan / CSIS Subsidy");

    companion object {
        fun fromRaw(raw: String?): SituationTag =
            entries.firstOrNull { it.name == raw } ?: MISSED_FIRST_YEAR
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Student",
    val domicileState: String = "Karnataka",
    val category: String = StudentCategory.OBC_2A_3A_3B.name,
    val minorityGroup: String = MinorityGroup.NONE.name,
    val gender: String = StudentGender.MALE.name,
    val educationLevel: String = EducationLevel.UG_ENGINEERING.name,
    val currentStudyYear: Long = 2L,
    val missedFirstYear: Boolean = true,
    val incomeLakhs: Double = 3.5,
    val seatType: String = SeatType.GOVT_KCET_NEET.name,
    val proUnlocked: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toProfileInput(receivedLastYear: Boolean = false, isLateralEntry: Boolean = false, isDifferentlyAbled: Boolean = false, prevPercent: Int = 78): StudentProfileInput {
        return StudentProfileInput(
            domicileKarnataka = domicileState.equals("Karnataka", ignoreCase = true),
            category = StudentCategory.entries.firstOrNull { it.name == category } ?: StudentCategory.OBC_2A_3A_3B,
            minorityGroup = MinorityGroup.entries.firstOrNull { it.name == minorityGroup } ?: MinorityGroup.NONE,
            gender = StudentGender.entries.firstOrNull { it.name == gender } ?: StudentGender.MALE,
            educationLevel = EducationLevel.entries.firstOrNull { it.name == educationLevel } ?: EducationLevel.UG_ENGINEERING,
            currentStudyYear = currentStudyYear.toInt().coerceIn(1, 6),
            missedFirstYear = missedFirstYear,
            receivedLastYear = receivedLastYear,
            isLateralEntry = isLateralEntry,
            isDifferentlyAbled = isDifferentlyAbled,
            annualIncomeLakhs = incomeLakhs,
            seatType = SeatType.entries.firstOrNull { it.name == seatType } ?: SeatType.GOVT_KCET_NEET,
            previousExamPercent = prevPercent
        )
    }

    @Suppress("UNCHECKED_CAST")
    fun toCreateMap(uid: String): Map<String, Any> {
        return mapOf(
            "userId" to uid,
            "displayName" to displayName.take(80).ifBlank { "Student" },
            "domicileState" to domicileState.take(40).ifBlank { "Karnataka" },
            "category" to category,
            "minorityGroup" to minorityGroup,
            "gender" to gender,
            "educationLevel" to educationLevel,
            "currentStudyYear" to currentStudyYear.coerceIn(1L, 6L),
            "missedFirstYear" to missedFirstYear,
            "incomeLakhs" to incomeLakhs.coerceIn(0.0, 100.0),
            "seatType" to seatType,
            "proUnlocked" to proUnlocked,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class TrackedSchemeDoc(
    @DocumentId val id: String = "",
    val schemeId: String = "",
    val schemeName: String = "",
    val applicationMode: String = ApplicationMode.FRESH.name,
    val status: String = TrackingStatus.SAVED.name,
    val checkedDocs: List<String> = emptyList(),
    val personalNote: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    @Suppress("UNCHECKED_CAST")
    fun toCreateMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "schemeId" to schemeId.take(80),
            "schemeName" to schemeName.take(160),
            "applicationMode" to applicationMode,
            "status" to status,
            "checkedDocs" to checkedDocs.take(30).map { it.take(160) },
            "personalNote" to personalNote?.takeIf { it.isNotBlank() }?.take(500),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

enum class PostType(val label: String) {
    QUESTION("Question"),
    EXPERIENCE("Experience");

    companion object {
        fun fromRaw(raw: String?): PostType =
            entries.firstOrNull { it.name == raw } ?: EXPERIENCE
    }
}

@Keep
@IgnoreExtraProperties
data class PeerSolutionDoc(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "Student",
    val schemeId: String = "",
    val schemeName: String = "",
    val postType: String = PostType.EXPERIENCE.name,
    val situationTag: String = SituationTag.MISSED_FIRST_YEAR.name,
    val problemTitle: String = "",
    val solutionSteps: String = "",
    val outcomeNote: String? = null,
    val visibility: String = "PUBLISHED",
    val helpfulCount: Long = 0L,
    val replyCount: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    @Suppress("UNCHECKED_CAST")
    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "authorId" to uid,
            "authorName" to authorName.take(80).ifBlank { "Karnataka Student" },
            "schemeId" to schemeId.take(80),
            "schemeName" to schemeName.take(160),
            "postType" to postType,
            "situationTag" to situationTag,
            "problemTitle" to problemTitle.trim().take(140),
            "solutionSteps" to solutionSteps.trim().take(2000),
            "outcomeNote" to outcomeNote?.trim()?.takeIf { it.isNotBlank() }?.take(300),
            "visibility" to "PUBLISHED",
            "helpfulCount" to 0L,
            "replyCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class DiscussionReplyDoc(
    @DocumentId val id: String = "",
    val solutionId: String = "",
    val authorId: String = "",
    val authorName: String = "Karnataka Student",
    val body: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String, targetSolutionId: String): Map<String, Any> {
        return mapOf(
            "solutionId" to targetSolutionId.take(128),
            "authorId" to uid,
            "authorName" to authorName.trim().take(80).ifBlank { "Karnataka Student" },
            "body" to body.trim().take(1500),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class VotedSolutionRefDoc(
    @DocumentId val id: String = "",
    val solutionId: String = "",
    val createdAt: Timestamp? = null
)

enum class SchemeUpdateType(val label: String) {
    DEADLINE_EXTENDED("Deadline Extended"),
    NEW_SCHEME("New Scheme"),
    PORTAL_NOTICE("Portal Notice"),
    CIRCULAR_ALERT("Circular Alert");

    companion object {
        fun fromRaw(raw: String?): SchemeUpdateType =
            entries.firstOrNull { it.name == raw } ?: PORTAL_NOTICE
    }
}

@Keep
@IgnoreExtraProperties
data class SchemeUpdateDoc(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "Karnataka Student",
    val schemeTitle: String = "",
    val portalName: String = "",
    val portalUrl: String = "",
    val updateType: String = SchemeUpdateType.DEADLINE_EXTENDED.name,
    val deadlineLabel: String = "",
    val summary: String = "",
    val visibility: String = "PUBLISHED",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        return mapOf(
            "authorId" to uid,
            "authorName" to authorName.trim().take(80).ifBlank { "Karnataka Student" },
            "schemeTitle" to schemeTitle.trim().take(140),
            "portalName" to portalName.trim().take(80),
            "portalUrl" to portalUrl.trim().take(300),
            "updateType" to updateType,
            "deadlineLabel" to deadlineLabel.trim().take(60),
            "summary" to summary.trim().take(1000),
            "visibility" to "PUBLISHED",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}
