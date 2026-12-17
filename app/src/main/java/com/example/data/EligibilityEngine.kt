package com.example.data

import com.example.model.*
import kotlin.math.pow

object EligibilityEngine {

    fun evaluateAll(profile: StudentProfileInput): List<EligibilityResult> {
        return SchemeCatalog.allSchemes
            .map { evaluateScheme(it, profile) }
            .sortedWith(
                compareBy<EligibilityResult> {
                    when (it.matchStatus) {
                        MatchStatus.ELIGIBLE -> 0
                        MatchStatus.MISSED_WINDOW -> 1
                        MatchStatus.INELIGIBLE -> 2
                    }
                }.thenByDescending { it.scheme.maxAnnualValueRupees }
            )
    }

    fun evaluateScheme(scheme: Scheme, profile: StudentProfileInput): EligibilityResult {
        val criteria = scheme.eligibility
        val unmet = mutableListOf<String>()

        if (criteria.karnatakaDomicileRequired && !profile.domicileKarnataka) {
            unmet.add("Requires permanent Karnataka domicile.")
        }

        if (profile.category !in criteria.allowedCategories) {
            unmet.add("Restricted to ${criteria.allowedCategories.joinToString { it.label }}.")
        }

        if (criteria.minorityOnly && profile.minorityGroup == MinorityGroup.NONE) {
            unmet.add("Requires Karnataka Religious Minority status (Muslim, Christian, Jain, Sikh, Buddhist, Parsi).")
        }

        if (criteria.girlsOnly && profile.gender != StudentGender.FEMALE) {
            unmet.add("Exclusively for girl students.")
        }

        if (criteria.disabilityMinPercent != null && !profile.isDifferentlyAbled) {
            unmet.add("Requires >=${criteria.disabilityMinPercent}% UDID disability certification.")
        }

        if (profile.educationLevel !in criteria.allowedLevels) {
            unmet.add("Not applicable for ${profile.educationLevel.label}.")
        }

        if (profile.seatType !in criteria.allowedSeatTypes) {
            unmet.add("Excludes ${profile.seatType.label} seats.")
        }

        val effectiveIncomeCap = if (profile.category == StudentCategory.OBC_CAT1 && criteria.cat1IncomeLakhs != null) {
            criteria.cat1IncomeLakhs
        } else {
            criteria.maxIncomeLakhs
        }
        if (effectiveIncomeCap != null && profile.annualIncomeLakhs > effectiveIncomeCap) {
            unmet.add("Income ${profile.annualIncomeLakhs} LPA exceeds cap of Rs $effectiveIncomeCap LPA.")
        }

        if (criteria.minMarksPercent != null && profile.previousExamPercent < criteria.minMarksPercent) {
            unmet.add("Requires >=${criteria.minMarksPercent}% in previous exam (yours: ${profile.previousExamPercent}%).")
        }

        // Compute Year Path / Fresh vs Renewal verdict
        val yearRule = scheme.yearPathRule
        val isContinuingYear = profile.currentStudyYear >= 2

        val (recommendedMode, simpleAnswer, steps) = when {
            profile.receivedLastYear -> {
                Triple(
                    ApplicationMode.RENEWAL,
                    "Apply as RENEWAL Applicant. Since you received ${scheme.shortName} previously, renew using your existing application ID and latest semester marks card.",
                    listOf(
                        "Log into ${scheme.portalName} with your existing student ID.",
                        "Upload your passed previous-year marks card and current year fee receipt.",
                        if (scheme.id == "arivu_loan") "Pay the mandatory 12% deposit of last year's disbursed loan before submitting renewal." else "Verify attendance and college e-Attestation."
                    )
                )
            }
            isContinuingYear && profile.missedFirstYear -> {
                // Check lateral entry exception for AICTE Pragati / Saksham
                if (profile.isLateralEntry && (scheme.id == "aicte_pragati" || scheme.id == "aicte_saksham")) {
                    Triple(
                        ApplicationMode.FRESH,
                        "Apply as FRESH Applicant (Lateral Entry Exception)! Diploma DCET students joining 2nd year B.E. directly ARE eligible for ${scheme.shortName}.",
                        listOf(
                            "Apply on NSP as Fresh 2nd-year Lateral Entry admission.",
                            "Upload your Diploma final marks card and DCET Allotment Order."
                        )
                    )
                } else {
                    Triple(
                        yearRule.missedFirstYearMode,
                        yearRule.missedFirstYearSimpleAnswer,
                        yearRule.missedFirstYearSteps
                    )
                }
            }
            else -> {
                Triple(
                    ApplicationMode.FRESH,
                    yearRule.firstYearRule,
                    listOf(
                        "Verify you hold all Fresh documents before portal deadline.",
                        "Apply on ${scheme.portalName} (${scheme.portalUrl})."
                    )
                )
            }
        }

        val matchStatus = when {
            unmet.isNotEmpty() -> MatchStatus.INELIGIBLE
            recommendedMode == ApplicationMode.INELIGIBLE -> MatchStatus.MISSED_WINDOW
            else -> MatchStatus.ELIGIBLE
        }

        return EligibilityResult(
            scheme = scheme,
            matchStatus = matchStatus,
            recommendedMode = recommendedMode,
            simpleAnswer = simpleAnswer,
            actionSteps = steps,
            unmetCriteria = unmet,
            portalTrapWarning = yearRule.portalTrapWarning
        )
    }

    data class StackAnalysis(
        val totalAnnualCoverageRupees: Int,
        val scholarshipPortionRupees: Int,
        val loanPortionRupees: Int,
        val conflictWarnings: List<String>
    )

    fun analyzeStack(selectedSchemes: List<Scheme>): StackAnalysis {
        val warnings = mutableListOf<String>()

        val centralNspCount = selectedSchemes.count { it.stackingGroup == "CENTRAL_NSP_MAIN" }
        if (centralNspCount > 1) {
            warnings.add("NSP Rule: You can receive only ONE Central NSP scholarship (CSSS / Pragati / Saksham) at a time.")
        }

        val statePostMatricCount = selectedSchemes.count { it.stackingGroup == "KA_STATE_POSTMATRIC" }
        if (statePostMatricCount > 1) {
            warnings.add("SSP Rule: Choose one primary Post-Matric tuition scheme (SC/ST or OBC/YASASVI). You CAN combine Vidyasiri or Raitha Vidya Nidhi alongside!")
        }

        val hasPmVidyalaxmi = selectedSchemes.any { it.id == "pm_vidyalaxmi" }
        val hasCsis = selectedSchemes.any { it.id == "pm_usp_csis" }
        if (hasPmVidyalaxmi && hasCsis) {
            warnings.add("Subvention Rule: You cannot claim both PM-Vidyalaxmi 3% subvention and PM-USP CSIS 100% subsidy on the same loan—CSIS (<=4.5 LPA) gives 100% moratorium interest relief, which is better!")
        }

        val hasGovtLoan = selectedSchemes.any { it.id == "arivu_loan" || it.id == "dbcdc_arivu_obc" }
        val hasCommercialLoan = selectedSchemes.any { it.category == SchemeCategory.BANK_NBFC_LOAN }
        if (hasGovtLoan && hasCommercialLoan) {
            warnings.add("Dual Loan Note: Banks verify whether your tuition is already covered by KMDC Arivu; disclose existing govt loan if taking a top-up bank loan for hostel/laptop.")
        }

        val scholarshipTotal = selectedSchemes.filter { !it.isLoan }.sumOf { it.maxAnnualValueRupees }
        val loanTotal = selectedSchemes.filter { it.isLoan }.sumOf { it.maxAnnualValueRupees }

        return StackAnalysis(
            totalAnnualCoverageRupees = scholarshipTotal + loanTotal,
            scholarshipPortionRupees = scholarshipTotal,
            loanPortionRupees = loanTotal,
            conflictWarnings = warnings
        )
    }

    data class LoanSimulation(
        val monthlyEmi: Int,
        val totalInterestPayable: Int,
        val moratoriumInterestSavedWithCsis: Int,
        val subventionSavingsPmVidyalaxmi: Int,
        val estimatedSection80ETaxSaved: Int
    )

    fun simulateLoan(
        principalRupees: Int,
        annualInterestPercent: Double,
        coursePlusMoratoriumYears: Int,
        repaymentYears: Int
    ): LoanSimulation {
        val p = principalRupees.toDouble()
        val monthlyRate = (annualInterestPercent / 100.0) / 12.0
        val months = repaymentYears * 12

        // Simple interest during moratorium (Course + 1 yr)
        val moratoriumInterest = p * (annualInterestPercent / 100.0) * coursePlusMoratoriumYears
        val csisEligiblePrincipal = minOf(p, 1000000.0)
        val csisSaved = (csisEligiblePrincipal * (annualInterestPercent / 100.0) * coursePlusMoratoriumYears).toInt()

        // 3% subvention under PM-Vidyalaxmi up to 10L
        val vidyalaxmiSaved = (csisEligiblePrincipal * 0.03 * coursePlusMoratoriumYears).toInt()

        val emi = if (monthlyRate <= 0.0 || months <= 0) {
            (p / maxOf(months, 1))
        } else {
            val factor = (1 + monthlyRate).pow(months)
            (p * monthlyRate * factor) / (factor - 1)
        }

        val totalRepaymentInterest = maxOf(0.0, (emi * months) - p)
        // Assume 20% tax bracket for Section 80E illustration (max 8 years of interest)
        val interestIn8Years = totalRepaymentInterest * minOf(1.0, 8.0 / repaymentYears.toDouble())
        val taxSaved80E = (interestIn8Years * 0.20).toInt()

        return LoanSimulation(
            monthlyEmi = emi.toInt(),
            totalInterestPayable = (totalRepaymentInterest + moratoriumInterest).toInt(),
            moratoriumInterestSavedWithCsis = csisSaved,
            subventionSavingsPmVidyalaxmi = vidyalaxmiSaved,
            estimatedSection80ETaxSaved = taxSaved80E
        )
    }
}
