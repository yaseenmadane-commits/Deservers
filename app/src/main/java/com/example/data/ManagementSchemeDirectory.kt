package com.example.data

import com.example.model.EducationLevel
import com.example.model.MatchStatus
import com.example.model.Scheme
import com.example.model.SchemeCategory
import com.example.model.SeatType
import com.example.model.StudentProfileInput

enum class ManagementTrack {
    MANAGEMENT_QUOTA,
    BBA_MBA_COURSES
}

data class ManagementPartitionedSchemes(
    val governmentSchemes: List<Scheme>,
    val privateSchemes: List<Scheme>,
    val eligibleIdsForProfile: Set<String>
)

object ManagementSchemeDirectory {

    private val managementCourseExclusions = listOf(
        "mba excluded",
        "professional degrees (mba",
        "excludes engineering/cs/mbbs/mba",
        "not applicable for professional courses like mba",
        "basic & natural sciences (physics, chem, math, bio, stats) — not engineering/mbbs"
    )

    private val managementCoursePositiveKeywords = listOf(
        "mba", "bba", "bms", "pgdm", "management", "commerce", "business", "finance", "iim"
    )

    fun isGovernmentSector(scheme: Scheme): Boolean = when (scheme.category) {
        SchemeCategory.STATE_GOVT,
        SchemeCategory.CENTRAL_GOVT,
        SchemeCategory.GOVT_LOAN -> true
        SchemeCategory.PRIVATE_CSR,
        SchemeCategory.BANK_NBFC_LOAN -> false
    }

    fun isManagementQuotaEligible(scheme: Scheme): Boolean =
        SeatType.MANAGEMENT in scheme.eligibility.allowedSeatTypes

    fun isManagementCourseEligible(scheme: Scheme): Boolean {
        val allowedLevels = scheme.eligibility.allowedLevels
        val supportsMgmtDegreeLevel = EducationLevel.PG_MASTERS in allowedLevels ||
            EducationLevel.UG_GENERAL in allowedLevels
        if (!supportsMgmtDegreeLevel) return false

        val combinedText = buildString {
            append(scheme.name).append(' ')
            append(scheme.shortName).append(' ')
            append(scheme.benefitSummary).append(' ')
            append(scheme.yearPathRule.portalTrapWarning).append(' ')
            scheme.eligibility.extraConditions.forEach { append(it).append(' ') }
            scheme.highlights.forEach { append(it).append(' ') }
        }.lowercase()

        if (managementCourseExclusions.any { it in combinedText }) {
            return false
        }

        val explicitlyMentionsMgmtOrCommerce = managementCoursePositiveKeywords.any { it in combinedText }
        val broadlyCoversAllStreams = (EducationLevel.UG_GENERAL in allowedLevels && EducationLevel.PG_MASTERS in allowedLevels) ||
            "all streams" in combinedText ||
            "all courses" in combinedText ||
            "professional" in combinedText

        return explicitlyMentionsMgmtOrCommerce || broadlyCoversAllStreams
    }

    fun partition(
        schemes: List<Scheme> = SchemeCatalog.allSchemes,
        track: ManagementTrack,
        searchQuery: String = "",
        onlyProfileMatches: Boolean = false,
        includeLoans: Boolean = true,
        profile: StudentProfileInput = StudentProfileInput()
    ): ManagementPartitionedSchemes {
        val effectiveProfile = when (track) {
            ManagementTrack.MANAGEMENT_QUOTA -> profile.copy(seatType = SeatType.MANAGEMENT)
            ManagementTrack.BBA_MBA_COURSES -> profile
        }

        val eligibleForTrack = schemes.filter { scheme ->
            val matchesTrack = when (track) {
                ManagementTrack.MANAGEMENT_QUOTA -> isManagementQuotaEligible(scheme)
                ManagementTrack.BBA_MBA_COURSES -> isManagementCourseEligible(scheme)
            }
            val matchesLoanToggle = includeLoans || !scheme.isLoan
            val matchesSearch = SchemeCatalog.matchesSearchQuery(scheme, searchQuery)
            matchesTrack && matchesLoanToggle && matchesSearch
        }

        val profileMatchedIds = eligibleForTrack
            .filter { EligibilityEngine.evaluateScheme(it, effectiveProfile).matchStatus == MatchStatus.ELIGIBLE }
            .map { it.id }
            .toSet()

        val displaySchemes = if (onlyProfileMatches) {
            eligibleForTrack.filter { it.id in profileMatchedIds }
        } else {
            eligibleForTrack
        }

        val comparator = compareBy<Scheme>(
            { it.isLoan },
            { if (it.id in profileMatchedIds) 0 else 1 }
        ).thenByDescending { it.maxAnnualValueRupees }

        val govt = displaySchemes.filter(::isGovernmentSector).sortedWith(comparator)
        val pvt = displaySchemes.filterNot(::isGovernmentSector).sortedWith(comparator)

        return ManagementPartitionedSchemes(
            governmentSchemes = govt,
            privateSchemes = pvt,
            eligibleIdsForProfile = profileMatchedIds
        )
    }
}
