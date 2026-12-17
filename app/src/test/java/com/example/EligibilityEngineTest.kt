package com.example

import com.example.data.EligibilityEngine
import com.example.data.SchemeCatalog
import com.example.model.*
import org.junit.Assert.*
import org.junit.Test

class EligibilityEngineTest {

    @Test
    fun arivuLoan_missedFirstYear_returnsRenewalMode() {
        val arivu = SchemeCatalog.getSchemeById("arivu_loan")!!
        val profile = StudentProfileInput(
            domicileKarnataka = true,
            category = StudentCategory.OBC_2A_3A_3B,
            minorityGroup = MinorityGroup.MUSLIM,
            educationLevel = EducationLevel.UG_ENGINEERING,
            currentStudyYear = 2,
            missedFirstYear = true,
            receivedLastYear = false,
            annualIncomeLakhs = 3.5,
            seatType = SeatType.GOVT_KCET_NEET
        )

        val result = EligibilityEngine.evaluateScheme(arivu, profile)
        assertEquals(MatchStatus.ELIGIBLE, result.matchStatus)
        assertEquals(ApplicationMode.RENEWAL, result.recommendedMode)
        assertTrue(result.simpleAnswer.contains("RENEWAL", ignoreCase = true))
    }

    @Test
    fun sspPostMatric_missedFirstYear_returnsFreshMode() {
        val ssp = SchemeCatalog.getSchemeById("ssp_sc_st")!!
        val profile = StudentProfileInput(
            domicileKarnataka = true,
            category = StudentCategory.SC,
            educationLevel = EducationLevel.UG_ENGINEERING,
            currentStudyYear = 2,
            missedFirstYear = true,
            receivedLastYear = false,
            annualIncomeLakhs = 2.0,
            seatType = SeatType.GOVT_KCET_NEET
        )

        val result = EligibilityEngine.evaluateScheme(ssp, profile)
        assertEquals(MatchStatus.ELIGIBLE, result.matchStatus)
        assertEquals(ApplicationMode.FRESH, result.recommendedMode)
    }

    @Test
    fun csssNsp_missedFirstYear_returnsMissedWindow() {
        val csss = SchemeCatalog.getSchemeById("csss_nsp")!!
        val profile = StudentProfileInput(
            domicileKarnataka = true,
            category = StudentCategory.GM,
            educationLevel = EducationLevel.UG_ENGINEERING,
            currentStudyYear = 2,
            missedFirstYear = true,
            receivedLastYear = false,
            annualIncomeLakhs = 3.0,
            seatType = SeatType.GOVT_KCET_NEET,
            previousExamPercent = 90
        )

        val result = EligibilityEngine.evaluateScheme(csss, profile)
        assertEquals(MatchStatus.MISSED_WINDOW, result.matchStatus)
        assertEquals(ApplicationMode.INELIGIBLE, result.recommendedMode)
    }

    @Test
    fun aictePragati_lateralEntrySecondYear_returnsFreshMode() {
        val pragati = SchemeCatalog.getSchemeById("aicte_pragati")!!
        val profile = StudentProfileInput(
            domicileKarnataka = true,
            gender = StudentGender.FEMALE,
            educationLevel = EducationLevel.UG_ENGINEERING,
            currentStudyYear = 2,
            missedFirstYear = true,
            isLateralEntry = true,
            annualIncomeLakhs = 4.0,
            seatType = SeatType.GOVT_KCET_NEET
        )

        val result = EligibilityEngine.evaluateScheme(pragati, profile)
        assertEquals(MatchStatus.ELIGIBLE, result.matchStatus)
        assertEquals(ApplicationMode.FRESH, result.recommendedMode)
    }

    @Test
    fun stackAnalysis_detectsDualNspConflict() {
        val selected = listOfNotNull(
            SchemeCatalog.getSchemeById("csss_nsp"),
            SchemeCatalog.getSchemeById("aicte_pragati")
        )
        val stack = EligibilityEngine.analyzeStack(selected)
        assertTrue(stack.conflictWarnings.any { it.contains("ONE Central NSP", ignoreCase = true) })
    }

    @Test
    fun schemeCatalog_keywordSearch_matchesNameAndAttributes() {
        val arivuMatches = SchemeCatalog.allSchemes.filter {
            SchemeCatalog.matchesSearchQuery(it, "arivu minority loan")
        }
        assertTrue(arivuMatches.any { it.id == "arivu_loan" })

        val girlEngineeringMatches = SchemeCatalog.allSchemes.filter {
            SchemeCatalog.matchesSearchQuery(it, "girl engineering")
        }
        assertTrue(girlEngineeringMatches.any { it.id == "aicte_pragati" })
    }

    @Test
    fun schemeCatalog_buddy4StudyKarnatakaSchemesPresent() {
        assertEquals(100, SchemeCatalog.allSchemes.size)
        assertNotNull(SchemeCatalog.getSchemeById("federal_bank_hormis"))
        assertNotNull(SchemeCatalog.getSchemeById("vidyadhan_karnataka"))
        assertNotNull(SchemeCatalog.getSchemeById("rolls_royce_wings4her"))
        assertNotNull(SchemeCatalog.getSchemeById("google_generation_apac"))
        assertNotNull(SchemeCatalog.getSchemeById("amazon_future_engineer"))
        assertNotNull(SchemeCatalog.getSchemeById("aicte_pg_gate"))
        assertNotNull(SchemeCatalog.getSchemeById("pmrf_fellowship"))
        assertNotNull(SchemeCatalog.getSchemeById("ka_disability_welfare_ssp"))
    }

    @Test
    fun schemeCatalog_departmentSearch_filtersByDepartmentNameAndAcronym() {
        val swdMatches = SchemeCatalog.allSchemes.filter {
            SchemeCatalog.matchesSearchQuery(it, "Social Welfare")
        }
        assertTrue(swdMatches.any { it.id == "ssp_sc_st" })

        val kmdcMatches = SchemeCatalog.allSchemes.filter {
            SchemeCatalog.matchesSearchQuery(it, "KMDC")
        }
        assertTrue(kmdcMatches.any { it.id == "arivu_loan" })

        val bcwdMatches = SchemeCatalog.allSchemes.filter {
            SchemeCatalog.matchesSearchQuery(it, "BCWD")
        }
        assertTrue(bcwdMatches.any { it.id == "ssp_obc_bcwd" })

        val labourMatches = SchemeCatalog.allSchemes.filter {
            SchemeCatalog.matchesSearchQuery(it, "Labour Department")
        }
        assertTrue(labourMatches.isNotEmpty())
    }

    @Test
    fun schemeCatalog_girlsFilter_strictlyExcludesCoEdSchemes() {
        val girlsMatches = SchemeCatalog.allSchemes.filter {
            SchemeCatalog.matchesSearchQuery(it, "Girls")
        }
        assertTrue(girlsMatches.isNotEmpty())
        assertTrue(girlsMatches.all { it.eligibility.girlsOnly })

        // Ensure co-ed schemes that merely mention girls/50% reservation do NOT appear under Girls
        val ids = girlsMatches.map { it.id }.toSet()
        assertFalse("csss_nsp" in ids)
        assertFalse("pmss_ex_servicemen" in ids)
        assertFalse("lic_golden_jubilee" in ids)
        assertFalse("sitaram_jindal" in ids)
        assertFalse("siemens_india" in ids)
        assertFalse("bob_edu_loan" in ids)
        assertFalse("ongc_scholarship" in ids)
        assertFalse("sbi_asha_scholarship" in ids)
        assertFalse("aditya_birla_capital" in ids)
        assertFalse("iocl_scholarship" in ids)

        // Ensure genuine girls-only schemes ARE included
        assertTrue("aicte_pragati" in ids)
        assertTrue("aicte_saraswati" in ids)
        assertTrue("amazon_future_engineer" in ids)
        assertTrue("kotak_kanya" in ids)
        assertTrue("rolls_royce_wings4her" in ids)
        assertTrue("nsp_begum_hazrat_mahal" in ids)
    }

    @Test
    fun schemeCatalog_allSchemesHaveValidOfficialPortalUrls() {
        assertEquals(100, SchemeCatalog.allSchemes.size)
        SchemeCatalog.allSchemes.forEach { scheme ->
            val url = scheme.portalUrl.trim()
            assertTrue("Missing or non-https portalUrl for ${scheme.id}: $url", url.startsWith("https://"))
            assertTrue("Missing portalName for ${scheme.id}", scheme.portalName.isNotBlank())
        }
        SchemeCatalog.essentialPortals.forEach { portal ->
            assertTrue("Invalid portal guide URL: ${portal.url}", portal.url.startsWith("https://"))
        }

        // Verify upgraded dedicated official scholarship & loan URLs
        assertEquals("https://pmvidyalaxmi.co.in", SchemeCatalog.getSchemeById("pm_vidyalaxmi")?.portalUrl)
        assertEquals("https://www.sbiashascholarship.co.in", SchemeCatalog.getSchemeById("sbi_asha_scholarship")?.portalUrl)
        assertEquals("https://www.parivartanecss.com", SchemeCatalog.getSchemeById("hdfc_parivartan")?.portalUrl)
        assertEquals("https://www.legrandscholarship.co.in", SchemeCatalog.getSchemeById("legrand_empowering")?.portalUrl)
        assertEquals("https://www.ey.com/en_in/careers/ey-scholarship", SchemeCatalog.getSchemeById("ey_nextgen_business")?.portalUrl)
        assertEquals("https://www.rkmfoundation.org", SchemeCatalog.getSchemeById("raman_kant_munjal")?.portalUrl)
        assertEquals(
            "https://india.miraeasset.org/foundation/foundation-overview.jsp",
            SchemeCatalog.getSchemeById("mirae_asset_foundation")?.portalUrl
        )
        assertEquals(
            "https://www.tatatrusts.org/our-work/individual-grants-programme/education-grants",
            SchemeCatalog.getSchemeById("lady_meherbai_tata")?.portalUrl
        )
    }
}
