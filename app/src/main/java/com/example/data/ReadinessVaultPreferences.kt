package com.example.data

import android.content.Context
import java.util.Calendar

data class DocumentReadinessState(
    val rdCasteReady: Boolean = false,
    val rdIncomeReady: Boolean = false,
    val rdIncomeIssuedYear: Int = 2024,
    val aadhaarNpciSeeded: Boolean = false,
    val collegeEAttestationDone: Boolean = false,
    val nspOtrDone: Boolean = false,
    val sspStudentId: String = "",
    val nspOtrId: String = "",
    val rdCertNumber: String = "",
    val bankIfscLast4: String = "",
    val collegeEAttestId: String = "",
    val deadlineAlertsEnabled: Boolean = false
) {
    fun completedCheckpointsCount(): Int {
        var count = 0
        if (rdCasteReady) count++
        if (rdIncomeReady) count++
        if (aadhaarNpciSeeded) count++
        if (collegeEAttestationDone) count++
        if (nspOtrDone) count++
        return count
    }

    fun readinessPercent(): Int = (completedCheckpointsCount() * 100) / 5

    fun incomeExpiryYear(): Int = rdIncomeIssuedYear + 5

    fun isIncomeExpired(currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)): Boolean =
        rdIncomeReady && currentYear > incomeExpiryYear()

    fun isIncomeExpiringSoon(currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)): Boolean =
        rdIncomeReady && currentYear == incomeExpiryYear()

    fun savedIdEntries(): List<Pair<String, String>> = buildList {
        if (sspStudentId.isNotBlank()) add("SSP Student ID" to sspStudentId.trim())
        if (nspOtrId.isNotBlank()) add("NSP OTR ID" to nspOtrId.trim())
        if (rdCertNumber.isNotBlank()) add("RD Cert No." to rdCertNumber.trim())
        if (bankIfscLast4.isNotBlank()) add("Bank IFSC / Last 4" to bankIfscLast4.trim())
        if (collegeEAttestId.isNotBlank()) add("College e-Attest ID" to collegeEAttestId.trim())
    }

    fun hasAnySavedIds(): Boolean = savedIdEntries().isNotEmpty()

    fun nextActionHint(currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)): String = when {
        isIncomeExpired(currentYear) ->
            "RD Income Certificate (issued $rdIncomeIssuedYear) expired after 5 years. Renew at NadaKacheri before applying on SSP."
        isIncomeExpiringSoon(currentYear) ->
            "RD Income Certificate expires this year (${incomeExpiryYear()}). Renew at NadaKacheri soon."
        !aadhaarNpciSeeded ->
            "Next step: Verify bank Aadhaar-NPCI DBT seeding (required so SSP/NSP money reaches your account)."
        !rdIncomeReady ->
            "Next step: Get an RD-prefixed Income Certificate from NadaKacheri / Taluk office."
        !collegeEAttestationDone ->
            "Next step: Obtain College e-Attestation ID from your college nodal officer."
        !nspOtrDone ->
            "Next step: Complete NSP One-Time Registration (OTR) with face auth for Central & AICTE grants."
        !rdCasteReady ->
            "Next step: Keep your permanent RD Caste Certificate PDF ready for SSP auto-fetch."
        else ->
            "All 5 core Karnataka & India verification checkpoints are ready for instant Fresh/Renewal filing!"
    }
}

object ReadinessVaultPreferences {
    private const val PREFS_NAME = "deservers_readiness_vault"
    private const val KEY_RD_CASTE = "rd_caste"
    private const val KEY_RD_INCOME = "rd_income"
    private const val KEY_RD_INCOME_YEAR = "rd_income_year"
    private const val KEY_NPCI = "npci_seeded"
    private const val KEY_EATTEST = "college_eattest"
    private const val KEY_NSP_OTR = "nsp_otr"
    private const val KEY_SSP_ID = "ssp_student_id"
    private const val KEY_NSP_OTR_ID = "nsp_otr_id"
    private const val KEY_RD_CERT_NO = "rd_cert_number"
    private const val KEY_BANK_IFSC_LAST4 = "bank_ifsc_last4"
    private const val KEY_COLLEGE_EATTEST_ID = "college_eattest_id"
    private const val KEY_DEADLINE_ALERTS = "deadline_alerts_enabled"

    fun load(context: Context): DocumentReadinessState {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        return DocumentReadinessState(
            rdCasteReady = prefs.getBoolean(KEY_RD_CASTE, false),
            rdIncomeReady = prefs.getBoolean(KEY_RD_INCOME, false),
            rdIncomeIssuedYear = prefs.getInt(KEY_RD_INCOME_YEAR, (currentYear - 1).coerceAtLeast(2020)),
            aadhaarNpciSeeded = prefs.getBoolean(KEY_NPCI, false),
            collegeEAttestationDone = prefs.getBoolean(KEY_EATTEST, false),
            nspOtrDone = prefs.getBoolean(KEY_NSP_OTR, false),
            sspStudentId = prefs.getString(KEY_SSP_ID, "") ?: "",
            nspOtrId = prefs.getString(KEY_NSP_OTR_ID, "") ?: "",
            rdCertNumber = prefs.getString(KEY_RD_CERT_NO, "") ?: "",
            bankIfscLast4 = prefs.getString(KEY_BANK_IFSC_LAST4, "") ?: "",
            collegeEAttestId = prefs.getString(KEY_COLLEGE_EATTEST_ID, "") ?: "",
            deadlineAlertsEnabled = prefs.getBoolean(KEY_DEADLINE_ALERTS, false)
        )
    }

    fun save(context: Context, state: DocumentReadinessState) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_RD_CASTE, state.rdCasteReady)
            .putBoolean(KEY_RD_INCOME, state.rdIncomeReady)
            .putInt(KEY_RD_INCOME_YEAR, state.rdIncomeIssuedYear)
            .putBoolean(KEY_NPCI, state.aadhaarNpciSeeded)
            .putBoolean(KEY_EATTEST, state.collegeEAttestationDone)
            .putBoolean(KEY_NSP_OTR, state.nspOtrDone)
            .putString(KEY_SSP_ID, state.sspStudentId.trim().take(48))
            .putString(KEY_NSP_OTR_ID, state.nspOtrId.trim().take(48))
            .putString(KEY_RD_CERT_NO, state.rdCertNumber.trim().take(48))
            .putString(KEY_BANK_IFSC_LAST4, state.bankIfscLast4.trim().take(48))
            .putString(KEY_COLLEGE_EATTEST_ID, state.collegeEAttestId.trim().take(48))
            .putBoolean(KEY_DEADLINE_ALERTS, state.deadlineAlertsEnabled)
            .apply()
    }

    fun clearAll(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}
