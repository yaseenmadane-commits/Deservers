package com.example

import com.example.data.ManagementSchemeDirectory
import com.example.data.ManagementTrack
import com.example.data.SchemeCatalog
import com.example.model.SeatType
import com.example.model.StudentProfileInput
import org.junit.Assert.*
import org.junit.Test

class ManagementSchemeDirectoryTest {

    @Test
    fun managementQuotaTrack_splitsIntoGovernmentAndPrivateWithEligibleOnly() {
        val partitioned = ManagementSchemeDirectory.partition(
            schemes = SchemeCatalog.allSchemes,
            track = ManagementTrack.MANAGEMENT_QUOTA,
            profile = StudentProfileInput(seatType = SeatType.MANAGEMENT)
        )

        assertTrue(partitioned.governmentSchemes.isNotEmpty())
        assertTrue(partitioned.privateSchemes.isNotEmpty())

        // Every scheme in both sections must genuinely allow SeatType.MANAGEMENT
        assertTrue(partitioned.governmentSchemes.all { SeatType.MANAGEMENT in it.eligibility.allowedSeatTypes })
        assertTrue(partitioned.privateSchemes.all { SeatType.MANAGEMENT in it.eligibility.allowedSeatTypes })

        // Verify strict Govt vs Private partitioning
        assertTrue(partitioned.governmentSchemes.all { ManagementSchemeDirectory.isGovernmentSector(it) })
        assertTrue(partitioned.privateSchemes.none { ManagementSchemeDirectory.isGovernmentSector(it) })

        val govtIds = partitioned.governmentSchemes.map { it.id }.toSet()
        val pvtIds = partitioned.privateSchemes.map { it.id }.toSet()

        // Management-quota eligible Govt schemes present
        assertTrue("raitha_vidya_nidhi" in govtIds)
        assertTrue("ka_labour_klwb" in govtIds)
        assertTrue("kbocwwb_construction" in govtIds)

        // KCET-only Govt schemes strictly excluded from Management Quota
        assertFalse("ssp_obc_bcwd" in govtIds)
        assertFalse("arivu_loan" in govtIds)

        // Management-quota eligible Private schemes / loans present
        assertTrue("sbi_student_loan" in pvtIds)
        assertTrue("hdfc_credila" in pvtIds)
        assertTrue("lic_hfl_vidyadhan" in pvtIds)
    }

    @Test
    fun managementCoursesTrack_excludesMbaExcludedSchemesAndIncludesBbaMbaSchemes() {
        val partitioned = ManagementSchemeDirectory.partition(
            schemes = SchemeCatalog.allSchemes,
            track = ManagementTrack.BBA_MBA_COURSES,
            profile = StudentProfileInput()
        )

        val allIds = (partitioned.governmentSchemes + partitioned.privateSchemes).map { it.id }.toSet()

        // BBA / MBA friendly schemes included
        assertTrue("aicte_saraswati" in allIds)
        assertTrue("raman_kant_munjal" in allIds)
        assertTrue("idfc_first_bank" in allIds)
        assertTrue("aditya_birla_scholar" in allIds)

        // Schemes explicitly excluding MBA / Management must NOT appear
        assertFalse("ugc_single_girl_child" in allIds)
        assertFalse("ugc_rank_holder" in allIds)
        assertFalse("inlaks_shivdasani" in allIds)
        assertFalse("inspire_she" in allIds)
    }
}
