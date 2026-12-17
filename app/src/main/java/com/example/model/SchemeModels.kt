package com.example.model

enum class SchemeCategory(val label: String, val shortLabel: String) {
    STATE_GOVT("Karnataka State Govt", "KA State"),
    CENTRAL_GOVT("Central Govt (NSP / AICTE)", "Central"),
    PRIVATE_CSR("Private & Corporate CSR", "Private CSR"),
    GOVT_LOAN("Government Education Loans", "Govt Loans"),
    BANK_NBFC_LOAN("Bank & NBFC Loans", "Banks / NBFC")
}

enum class DiscoverFilterGroup {
    GOVT_SCHOLARSHIPS,
    STATE_GOVT,
    CENTRAL_GOVT,
    PRIVATE_CSR,
    GOVT_LOAN,
    BANK_NBFC_LOAN;

    fun matches(scheme: Scheme): Boolean = when (this) {
        GOVT_SCHOLARSHIPS -> scheme.category == SchemeCategory.STATE_GOVT || scheme.category == SchemeCategory.CENTRAL_GOVT
        STATE_GOVT -> scheme.category == SchemeCategory.STATE_GOVT
        CENTRAL_GOVT -> scheme.category == SchemeCategory.CENTRAL_GOVT
        PRIVATE_CSR -> scheme.category == SchemeCategory.PRIVATE_CSR
        GOVT_LOAN -> scheme.category == SchemeCategory.GOVT_LOAN
        BANK_NBFC_LOAN -> scheme.category == SchemeCategory.BANK_NBFC_LOAN
    }
}

enum class StudentCategory(val label: String) {
    GM("General Merit (GM)"),
    OBC_CAT1("OBC Category-1"),
    OBC_2A_3A_3B("OBC 2A / 2B / 3A / 3B"),
    SC("Scheduled Caste (SC)"),
    ST("Scheduled Tribe (ST)"),
    EBC_EWS("EBC / EWS / DNT")
}

enum class MinorityGroup(val label: String) {
    NONE("Not Minority"),
    MUSLIM("Muslim"),
    CHRISTIAN("Christian"),
    JAIN("Jain"),
    SIKH("Sikh"),
    BUDDHIST("Buddhist"),
    PARSI("Parsi")
}

enum class StudentGender(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other")
}

enum class EducationLevel(val label: String) {
    PU_DIPLOMA("PUC / Class 11-12 / Diploma"),
    UG_ENGINEERING("B.E. / B.Tech / B.Arch"),
    UG_MEDICAL("MBBS / BDS / AYUSH"),
    UG_GENERAL("B.Sc / B.Com / B.A / Law / Degree"),
    PG_MASTERS("M.Tech / MBA / M.Sc / PG"),
    PHD_MPHIL("Ph.D / M.Phil Research"),
    ABROAD("Foreign University (MS / Ph.D)")
}

enum class SeatType(val label: String) {
    GOVT_KCET_NEET("Govt / KEA CET / NEET Quota"),
    AIDED("Govt-Aided Institution Seat"),
    PRIVATE_MERIT("Private Merit / Entrance Seat"),
    MANAGEMENT("Management / NRI Quota")
}

enum class ApplicationMode(val badgeLabel: String, val explanationTitle: String) {
    FRESH("APPLY AS FRESH", "Submit Fresh Application"),
    RENEWAL("APPLY AS RENEWAL", "Apply as Renewal Applicant (Even if Missed 1st Year)"),
    ELIGIBLE_ANY_YEAR("FRESH IN ANY YEAR", "Eligible to Apply Fresh in Current Year"),
    INELIGIBLE("1ST YEAR ONLY (MISSED)", "Missed 1st Year Window — Check Alternatives")
}

data class YearPathRule(
    val firstYearRule: String,
    val missedFirstYearMode: ApplicationMode,
    val missedFirstYearSimpleAnswer: String,
    val missedFirstYearSteps: List<String>,
    val portalTrapWarning: String,
    val lateralEntryNote: String
)

data class EligibilityCriteria(
    val karnatakaDomicileRequired: Boolean,
    val allowedCategories: Set<StudentCategory>,
    val minorityOnly: Boolean = false,
    val girlsOnly: Boolean = false,
    val disabilityMinPercent: Int? = null,
    val allowedLevels: Set<EducationLevel>,
    val maxIncomeLakhs: Double?,
    val cat1IncomeLakhs: Double? = null,
    val minMarksPercent: Int? = null,
    val allowedSeatTypes: Set<SeatType>,
    val extraConditions: List<String>
)

data class Scheme(
    val id: String,
    val name: String,
    val shortName: String,
    val provider: String,
    val category: SchemeCategory,
    val portalName: String,
    val portalUrl: String,
    val benefitSummary: String,
    val maxAnnualValueRupees: Int,
    val isLoan: Boolean = false,
    val interestRateLabel: String? = null,
    val collateralInfo: String? = null,
    val repaymentInfo: String? = null,
    val eligibility: EligibilityCriteria,
    val yearPathRule: YearPathRule,
    val freshDocuments: List<String>,
    val renewalDocuments: List<String>,
    val stackingGroup: String,
    val highlights: List<String>
)

data class PortalGuide(
    val name: String,
    val url: String,
    val schemesCovered: String,
    val keyDocuments: List<String>,
    val karnatakaTip: String
)

data class TaxLoanRule(
    val title: String,
    val sectionCode: String,
    val benefitSummary: String,
    val details: String
)

data class StudentProfileInput(
    val domicileKarnataka: Boolean = true,
    val category: StudentCategory = StudentCategory.OBC_2A_3A_3B,
    val minorityGroup: MinorityGroup = MinorityGroup.NONE,
    val gender: StudentGender = StudentGender.MALE,
    val educationLevel: EducationLevel = EducationLevel.UG_ENGINEERING,
    val currentStudyYear: Int = 2,
    val missedFirstYear: Boolean = true,
    val receivedLastYear: Boolean = false,
    val isLateralEntry: Boolean = false,
    val isDifferentlyAbled: Boolean = false,
    val annualIncomeLakhs: Double = 3.5,
    val seatType: SeatType = SeatType.GOVT_KCET_NEET,
    val previousExamPercent: Int = 78
)

enum class MatchStatus {
    ELIGIBLE,
    MISSED_WINDOW,
    INELIGIBLE
}

data class EligibilityResult(
    val scheme: Scheme,
    val matchStatus: MatchStatus,
    val recommendedMode: ApplicationMode,
    val simpleAnswer: String,
    val actionSteps: List<String>,
    val unmetCriteria: List<String>,
    val portalTrapWarning: String
)
