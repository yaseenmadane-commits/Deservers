package com.example.ui.i18n

import android.content.Context
import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val englishLabel: String,
    val shortBadge: String
) {
    ENGLISH("en", "English", "English", "EN"),
    KANNADA("kn", "ಕನ್ನಡ", "Kannada", "ಕನ್ನಡ"),
    HINDI("hi", "हिन्दी", "Hindi", "हिन्दी"),
    TAMIL("ta", "தமிழ்", "Tamil", "தமிழ்"),
    TELUGU("te", "తెలుగు", "Telugu", "తెలుగు"),
    URDU("ur", "اردو", "Urdu", "اردو");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

object LanguagePreferences {
    private const val PREFS_NAME = "deservers_prefs"
    private const val KEY_LANGUAGE = "app_language"

    fun load(context: Context): AppLanguage {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code))
    }

    fun save(context: Context, language: AppLanguage) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }
}

data class AppStrings(
    // Tabs & Navigation
    val tabExplore: String,
    val tabManagement: String,
    val tabSolver: String,
    val tabLoans: String,
    val tabDiscuss: String,
    val tabTracker: String,
    // Top bar & Language Picker
    val studentProfileTitle: String,
    val chooseLanguageTitle: String,
    val chooseLanguageSubtitle: String,
    val appLanguageLabel: String,
    val closeLabel: String,
    // Discover / Home Screen
    val searchPlaceholder: String,
    val heroBadgeSuffix: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val allLabel: String,
    val kaDomicileOnly: String,
    val missedFirstYrFriendly: String,
    val girlsOnlyFilter: String,
    val showingCountPattern: String, // e.g. "Showing %1$d of %2$d schemes"
    val allSchemesCountPattern: String, // e.g. "All %d Scholarships & Loans"
    val resetLabel: String,
    val noMatchingSchemes: String,
    val noMatchingHint: String,
    // Management Students Section
    val managementTitle: String,
    val managementSubtitle: String,
    val managementQuotaTrack: String,
    val managementCoursesTrack: String,
    val governmentSectionLabel: String,
    val privateSectionLabel: String,
    val matchProfileFilter: String,
    // Solver Screen
    val solverTitle: String,
    val solverSubtitle: String,
    val syncButton: String,
    val studyYearLabel: String,
    val missedFirstYearQuestion: String,
    val receivedLastYearQuestion: String,
    val lateralEntryQuestion: String,
    val eligibleMatchesTitle: String,
    val missedWindowTitle: String,
    // Loans & Calculator Screen
    val loanCalcTitle: String,
    val loanAmountLabel: String,
    val officialPortalsTitle: String,
    val taxBenefitsTitle: String,
    // Discussion Board
    val discussBoardTitle: String,
    val discussBoardSubtitle: String,
    val askQuestionCta: String,
    val shareExperienceCta: String,
    val discussSearchPlaceholder: String,
    val allPostsChip: String,
    val questionsChip: String,
    val experiencesChip: String,
    val allTopicsChip: String,
    val newPostFab: String,
    val answerButton: String,
    val repliesCountSuffix: String,
    val sameIssueLabel: String,
    val workedLabel: String,
    // Tracker Screen
    val noTrackedTitle: String,
    val noTrackedSubtitle: String,
    val browseSchemesCta: String,
    val trackedPipelineLabel: String,
    val activeSchemesSuffix: String,
    val combinedCapLabel: String,
    // Profile Screen
    val academicDetailsTitle: String,
    val academicDetailsSubtitle: String,
    val studentNameLabel: String,
    val saveAcademicDetailsCta: String,
    val signInToSaveCta: String,
    val currentlyApplyingTitle: String,
    val addButton: String,
    val openFullTrackerLink: String,
    val signInButton: String,
    val signOutButton: String,
    // Detail Sheet
    val trackAndChecklistCta: String,
    val savedInTrackerCta: String,
    val officialPortalCta: String,
    val discussSchemeCta: String,
    val sendToFriendCta: String,
    val missedFirstYrAnswerTitle: String,
    val requiredDocsTitle: String,
    // RAG AI Assistant
    val ragAssistantTitle: String,
    val ragAskAiChip: String,
    val ragAskAboutSchemeCta: String,
    val ragInputPlaceholder: String
)

val EnglishStrings = AppStrings(
    tabExplore = "Explore",
    tabManagement = "Mgmt",
    tabSolver = "Solver",
    tabLoans = "Loans",
    tabDiscuss = "Discuss",
    tabTracker = "Tracker",
    studentProfileTitle = "Student Profile",
    chooseLanguageTitle = "Choose App Language",
    chooseLanguageSubtitle = "Switch anytime for easier reading in your preferred language.",
    appLanguageLabel = "App Language",
    closeLabel = "Done",
    searchPlaceholder = "Search by scholarship name or department...",
    heroBadgeSuffix = "VERIFIED KA & INDIA SCHEMES",
    heroTitle = "Missed 1st Year? Fresh or Renewal?",
    heroSubtitle = "Tap to run instant Arivu, SSP, NSP & CSR eligibility rules ->",
    allLabel = "All",
    kaDomicileOnly = "KA Domicile Only",
    missedFirstYrFriendly = "Missed 1st Yr? Still Eligible",
    girlsOnlyFilter = "Girls Only",
    showingCountPattern = "Showing %1\$d of %2\$d schemes",
    allSchemesCountPattern = "All %d Scholarships & Loans",
    resetLabel = "Reset",
    noMatchingSchemes = "No matching schemes",
    noMatchingHint = "Try clearing keywords/filters or use the Solver tab to check exact eligibility.",
    managementTitle = "Management Students Hub",
    managementSubtitle = "Eligible Government & Private schemes organized in two sections",
    managementQuotaTrack = "Management Quota",
    managementCoursesTrack = "BBA / MBA Studies",
    governmentSectionLabel = "Government",
    privateSectionLabel = "Private",
    matchProfileFilter = "Match Profile",
    solverTitle = "Fresh vs Renewal Rule Solver",
    solverSubtitle = "Tailored for Karnataka students — instant yes/no & portal path.",
    syncButton = "Sync",
    studyYearLabel = "Current Year of Study",
    missedFirstYearQuestion = "Missed applying in 1st year?",
    receivedLastYearQuestion = "Received scholarship last year (Renewing)?",
    lateralEntryQuestion = "Diploma Lateral Entry (DCET)?",
    eligibleMatchesTitle = "Eligible For You",
    missedWindowTitle = "Missed 1st-Yr Window",
    loanCalcTitle = "Loan, CSIS & Sec 80E Simulator",
    loanAmountLabel = "Loan Amount",
    officialPortalsTitle = "Essential Official Portals",
    taxBenefitsTitle = "Education Loan Tax Benefits",
    discussBoardTitle = "Community Discussion Board",
    discussBoardSubtitle = "Ask questions about portal errors & renewals, or share verified fixes for SSP, NSP & loans.",
    askQuestionCta = "Ask a Question",
    shareExperienceCta = "Share Experience",
    discussSearchPlaceholder = "Search scheme, renewal issue, RD error, or keyword...",
    allPostsChip = "All Posts",
    questionsChip = "Questions",
    experiencesChip = "Experiences",
    allTopicsChip = "All Topics",
    newPostFab = "New Post",
    answerButton = "Answer",
    repliesCountSuffix = "Replies",
    sameIssueLabel = "Same Issue",
    workedLabel = "Worked",
    noTrackedTitle = "No Tracked Scholarships or Loans Yet",
    noTrackedSubtitle = "Tap the Bookmark icon on any scheme to sync its Fresh/Renewal document checklist across your devices.",
    browseSchemesCta = "Browse Schemes",
    trackedPipelineLabel = "Tracked Aid Pipeline",
    activeSchemesSuffix = "Active Schemes",
    combinedCapLabel = "Combined Cap",
    academicDetailsTitle = "Academic & Eligibility Details",
    academicDetailsSubtitle = "Powers instant Fresh vs Renewal checks across all schemes.",
    studentNameLabel = "Student Name",
    saveAcademicDetailsCta = "Save Academic Details",
    signInToSaveCta = "Sign In to Save Academic Details",
    currentlyApplyingTitle = "Currently Applying For",
    addButton = "Add",
    openFullTrackerLink = "Open Full Document Checklists in Tracker ->",
    signInButton = "Sign In",
    signOutButton = "Sign Out",
    trackAndChecklistCta = "Track & Checklist",
    savedInTrackerCta = "Saved in Tracker",
    officialPortalCta = "Official Portal",
    discussSchemeCta = "Ask or Discuss in Community",
    sendToFriendCta = "Send Scheme & Rule to a Friend",
    missedFirstYrAnswerTitle = "Missed 1st Year? Fresh vs Renewal Answer",
    requiredDocsTitle = "Required Documents",
    ragAssistantTitle = "Deservers AI (RAG Pipeline)",
    ragAskAiChip = "Ask AI",
    ragAskAboutSchemeCta = "Ask AI (RAG) About This Scheme",
    ragInputPlaceholder = "Ask about SSP, Arivu, renewals, loans, or circulars..."
)

fun stringsForLanguage(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.KANNADA -> KannadaStrings
    AppLanguage.HINDI -> HindiStrings
    AppLanguage.TAMIL -> TamilStrings
    AppLanguage.TELUGU -> TeluguStrings
    AppLanguage.URDU -> UrduStrings
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }
val LocalAppStrings = compositionLocalOf { EnglishStrings }
