package com.example

import com.example.data.CommunityMentorStats
import com.example.data.DeadlineUrgency
import com.example.data.DocumentReadinessState
import com.example.data.SchemeCatalog
import com.example.data.SchemeDeadlineHelper
import com.example.data.rag.ScholarshipRagPipeline
import com.example.model.DiscoverFilterGroup
import com.example.model.PeerSolutionDoc
import com.example.model.PostType
import com.example.model.SchemeUpdateDoc
import com.example.model.SchemeUpdateType
import com.example.model.SituationTag
import com.example.model.StudentProfileInput
import com.example.ui.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class NewFeaturesTest {

    @Test
    fun `loans always produce rolling deadline window and DBT disbursal estimate`() {
        val arivu = SchemeCatalog.getSchemeById("arivu_loan")!!
        val deadline = SchemeDeadlineHelper.computeDeadline(arivu)
        assertEquals(DeadlineUrgency.ROLLING, deadline.urgency)
        assertEquals("Rolling Open", deadline.shortBadge)
        assertTrue(deadline.estimatedDisbursalNote.contains("KMDC", ignoreCase = true))
    }

    @Test
    fun `state scholarship deadline returns valid future date and closing soon urgency inside 30 days`() {
        val ssp = SchemeCatalog.getSchemeById("ssp_obc_bcwd")!!
        val marchTenCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.MARCH)
            set(Calendar.DAY_OF_MONTH, 10)
            set(Calendar.HOUR_OF_DAY, 10)
        }
        val window = SchemeDeadlineHelper.computeDeadline(ssp, nowMillis = marchTenCal.timeInMillis)
        assertEquals(DeadlineUrgency.CLOSING_SOON, window.urgency)
        assertTrue(window.daysRemaining <= 30L)
        assertTrue(window.shortBadge.startsWith("Closes in"))
    }

    @Test
    fun `document readiness vault computes percentage and detects 5-year RD income expiry`() {
        val freshState = DocumentReadinessState(
            rdCasteReady = true,
            rdIncomeReady = true,
            rdIncomeIssuedYear = 2020,
            aadhaarNpciSeeded = true,
            collegeEAttestationDone = false,
            nspOtrDone = true
        )
        assertEquals(4, freshState.completedCheckpointsCount())
        assertEquals(80, freshState.readinessPercent())
        assertEquals(2025, freshState.incomeExpiryYear())
        assertTrue(freshState.isIncomeExpired(currentYear = 2026))
        assertFalse(freshState.isIncomeExpiringSoon(currentYear = 2026))
        assertTrue(freshState.nextActionHint(currentYear = 2026).contains("expired", ignoreCase = true))

        val expiringSoonState = freshState.copy(rdIncomeIssuedYear = 2021)
        assertFalse(expiringSoonState.isIncomeExpired(currentYear = 2026))
        assertTrue(expiringSoonState.isIncomeExpiringSoon(currentYear = 2026))
    }

    @Test
    fun `community mentor stats awards verified badge and orders leaderboard`() {
        val posts = listOf(
            PeerSolutionDoc(
                id = "p1",
                authorId = "u1",
                authorName = "Ananya R",
                postType = PostType.EXPERIENCE.name,
                situationTag = SituationTag.MISSED_FIRST_YEAR.name,
                helpfulCount = 7L
            ),
            PeerSolutionDoc(
                id = "p2",
                authorId = "u2",
                authorName = "Karthik K",
                postType = PostType.EXPERIENCE.name,
                situationTag = SituationTag.RENEWAL_TRAP.name,
                helpfulCount = 1L
            ),
            PeerSolutionDoc(
                id = "p3",
                authorId = "u2",
                authorName = "Karthik K",
                postType = PostType.EXPERIENCE.name,
                situationTag = SituationTag.RENEWAL_TRAP.name,
                helpfulCount = 0L
            ),
            PeerSolutionDoc(
                id = "p4",
                authorId = "u3",
                authorName = "New Student",
                postType = PostType.QUESTION.name,
                situationTag = SituationTag.PORTAL_GLITCH.name,
                helpfulCount = 0L
            )
        )

        val leaderboard = CommunityMentorStats.computeLeaderboard(posts)
        assertEquals(2, leaderboard.size)
        assertEquals("u1", leaderboard[0].authorId)
        assertEquals("Verified Senior Mentor", leaderboard[0].badgeTitle)
        assertEquals("Renewal Guide", CommunityMentorStats.badgeForAuthor("u2", posts))
        assertNull(CommunityMentorStats.badgeForAuthor("u3", posts))
    }

    @Test
    fun `rag pipeline indexes remote live scheme updates for retrieval and builds multimodal notice prompt`() {
        val pipeline = ScholarshipRagPipeline()
        val initialChunks = pipeline.getMetrics().totalChunksIndexed
        val updates = listOf(
            SchemeUpdateDoc(
                id = "upd1",
                authorId = "u1",
                authorName = "Moderator",
                schemeTitle = "SSP Post-Matric 2026 Special Extension",
                portalName = "SSP Karnataka",
                portalUrl = "https://ssp.postmatric.karnataka.gov.in",
                updateType = SchemeUpdateType.DEADLINE_EXTENDED.name,
                deadlineLabel = "Extended to 15 April 2026",
                summary = "BCWD extended last date for biometric e-KYC and hostel verification on SSP portal."
            )
        )
        pipeline.syncLiveUpdates(updates)
        assertTrue(pipeline.getMetrics().totalChunksIndexed > initialChunks)

        val retrieval = pipeline.retrieve(
            query = "SSP biometric e-KYC extended date April 2026",
            profile = StudentProfileInput(),
            topK = 4
        )
        assertTrue(
            retrieval.citedSources.any { it.schemeId == null && it.title.contains("SSP", ignoreCase = true) }
        )

        val noticePrompt = pipeline.buildMultimodalNoticePrompt(
            profile = StudentProfileInput(),
            language = AppLanguage.KANNADA
        )
        assertTrue(noticePrompt.contains("Kannada", ignoreCase = true))
        assertTrue(noticePrompt.contains("Portal Trap", ignoreCase = true))
    }

    @Test
    fun `discover filter groups partition all 100 schemes and count girls-only schemes accurately`() {
        val all = SchemeCatalog.allSchemes
        assertEquals(100, all.size)

        val govtSchl = all.count { DiscoverFilterGroup.GOVT_SCHOLARSHIPS.matches(it) }
        val privateSchl = all.count { DiscoverFilterGroup.PRIVATE_CSR.matches(it) }
        val govtLoans = all.count { DiscoverFilterGroup.GOVT_LOAN.matches(it) }
        val pvtLoans = all.count { DiscoverFilterGroup.BANK_NBFC_LOAN.matches(it) }
        val stateGovt = all.count { DiscoverFilterGroup.STATE_GOVT.matches(it) }
        val centralGovt = all.count { DiscoverFilterGroup.CENTRAL_GOVT.matches(it) }
        val girls = all.count { it.eligibility.girlsOnly }

        assertEquals(govtSchl, stateGovt + centralGovt)
        assertEquals(all.size, govtSchl + privateSchl + govtLoans + pvtLoans)
        assertTrue(girls > 0)
    }
}
