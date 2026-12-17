package com.example

import com.example.data.ChecklistExportHelper
import com.example.data.DeadlineNotificationHelper
import com.example.data.DocumentReadinessState
import com.example.data.SchemeCatalog
import com.example.data.SchemeDeadlineHelper
import com.example.model.ApplicationMode
import com.example.model.TrackedSchemeDoc
import com.example.model.TrackingStatus
import com.example.ui.sanitizeHttpsUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class CompulsoryFeaturesTest {

    @Test
    fun sanitizeHttpsUrlBlocksDangerousSchemesAndEnforcesHttps() {
        assertEquals("https://ssp.postmatric.karnataka.gov.in", sanitizeHttpsUrl("https://ssp.postmatric.karnataka.gov.in"))
        assertEquals("https://scholarships.gov.in", sanitizeHttpsUrl("http://scholarships.gov.in"))
        assertEquals("https://kmdc.karnataka.gov.in", sanitizeHttpsUrl("kmdc.karnataka.gov.in"))
        assertNull(sanitizeHttpsUrl("javascript:alert(1)"))
        assertNull(sanitizeHttpsUrl("file:///etc/passwd"))
        assertNull(sanitizeHttpsUrl("content://com.example/secret"))
        assertNull(sanitizeHttpsUrl("intent://scan/#Intent;end"))
        assertNull(sanitizeHttpsUrl("data:text/html,<script>alert(1)</script>"))
        assertNull(sanitizeHttpsUrl("https://evil.com\nheader"))
    }

    @Test
    fun documentReadinessVaultIdsTrackAndTrimEntriesCleanly() {
        val empty = DocumentReadinessState()
        assertFalse(empty.hasAnySavedIds())
        assertTrue(empty.savedIdEntries().isEmpty())

        val populated = DocumentReadinessState(
            sspStudentId = "  24011234567  ",
            nspOtrId = "OTR2025009123",
            rdCertNumber = "RD0038192041234",
            bankIfscLast4 = "SBIN0004321 / 8842",
            collegeEAttestId = "EA-99102"
        )
        assertTrue(populated.hasAnySavedIds())
        val entries = populated.savedIdEntries().toMap()
        assertEquals(5, entries.size)
        assertEquals("24011234567", entries["SSP Student ID"])
        assertEquals("OTR2025009123", entries["NSP OTR ID"])
        assertEquals("RD0038192041234", entries["RD Cert No."])
    }

    @Test
    fun deadlineNotificationTriggersGenerate7DayAnd1DayReminders() {
        val scheme = SchemeCatalog.allSchemes.first { !it.isLoan }
        val baseNow = 1_700_000_000_000L
        val window = SchemeDeadlineHelper.computeDeadline(scheme, baseNow)

        // Pick a simulated "now" 20 days before the scheme's computed target closing timestamp
        val simulatedNow = window.targetEpochMs - TimeUnit.DAYS.toMillis(20)
        val triggers = DeadlineNotificationHelper.computeReminderTriggers(scheme, simulatedNow)

        assertEquals(2, triggers.size)
        assertEquals(7, triggers[0].daysBeforeDeadline)
        assertEquals(1, triggers[1].daysBeforeDeadline)
        assertTrue(triggers[0].triggerAtMillis < triggers[1].triggerAtMillis)
        assertTrue(triggers[0].requestCode != triggers[1].requestCode)
        assertTrue(triggers[0].title.contains("7 Days Left"))
        assertTrue(triggers[1].title.contains("Closes Tomorrow"))
    }

    @Test
    fun checklistExportIncludesCheckedItemsVaultIdsDisclaimerAndEscapesHtml() {
        val scheme = SchemeCatalog.allSchemes.first()
        val firstDoc = scheme.freshDocuments.firstOrNull() ?: "Aadhaar Card"
        val tracked = TrackedSchemeDoc(
            schemeId = scheme.id,
            schemeName = scheme.name,
            applicationMode = ApplicationMode.FRESH.name,
            status = TrackingStatus.PREPARING.name,
            checkedDocs = listOf(firstDoc),
            personalNote = "SSP-REQ-77 <script>alert(1)</script>"
        )
        val readiness = DocumentReadinessState(
            sspStudentId = "24099887766",
            collegeEAttestId = "EAT-441"
        )

        val plain = ChecklistExportHelper.buildPlainTextChecklist(tracked, scheme, readiness)
        assertTrue(plain.contains("[x] $firstDoc"))
        assertTrue(plain.contains("24099887766"))
        assertTrue(plain.contains("EAT-441"))
        assertTrue(plain.contains("not a government body"))

        val html = ChecklistExportHelper.buildPrintableHtml(tracked, scheme, readiness)
        assertTrue(html.contains("DESERVERS • STUDENT e-ATTESTATION CHECKLIST"))
        assertTrue(html.contains("24099887766"))
        assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt;"))
        assertFalse(html.contains("<script>alert(1)</script>"))
    }
}
