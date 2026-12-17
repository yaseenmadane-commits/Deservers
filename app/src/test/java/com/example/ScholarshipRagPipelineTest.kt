package com.example

import com.example.data.rag.RagDocumentSource
import com.example.data.rag.ScholarshipRagPipeline
import com.example.model.*
import com.example.ui.i18n.AppLanguage
import org.junit.Assert.*
import org.junit.Test

class ScholarshipRagPipelineTest {

    @Test
    fun pipeline_indexesAll100SchemesAndPortals() {
        val pipeline = ScholarshipRagPipeline()
        val metrics = pipeline.getMetrics()

        assertEquals(100, metrics.totalSchemesIndexed)
        // 100 * 2 scheme chunks + 8 portals + 3 tax rules = 211 chunks
        assertTrue("Expected >= 210 chunks, got ${metrics.totalChunksIndexed}", metrics.totalChunksIndexed >= 210)
        assertEquals(0, metrics.customCircularsCount)
    }

    @Test
    fun pipeline_ingestCustomCircular_chunksRetrievesAndRemovesCleanly() {
        val pipeline = ScholarshipRagPipeline()
        val initialChunks = pipeline.getMetrics().totalChunksIndexed

        val circular = pipeline.ingestCustomCircular(
            title = "SSP Karnataka 2026 Extension Notice",
            rawText = "Department of Minorities & BCWD extended SSP Post-Matric e-Attestation deadline to 31 December 2026 for all Karnataka Degree and Engineering renewals."
        )
        assertTrue(circular.chunkCount >= 1)
        assertEquals(1, pipeline.getCustomCirculars().size)
        assertEquals(initialChunks + circular.chunkCount, pipeline.getMetrics().totalChunksIndexed)

        val retrieval = pipeline.retrieve(
            query = "SSP extension deadline e-attestation",
            profile = StudentProfileInput()
        )
        assertTrue(
            retrieval.chunks.any { it.chunk.sourceType == RagDocumentSource.CUSTOM_CIRCULAR && it.chunk.title.contains("SSP Karnataka 2026") }
        )

        pipeline.removeCustomCircular(circular.id)
        assertEquals(0, pipeline.getCustomCirculars().size)
        assertEquals(initialChunks, pipeline.getMetrics().totalChunksIndexed)
    }

    @Test
    fun pipeline_retrieveGirlsQuery_strictlyExcludesCoEdSchemes() {
        val pipeline = ScholarshipRagPipeline()
        val femaleProfile = StudentProfileInput(
            gender = StudentGender.FEMALE,
            educationLevel = EducationLevel.UG_ENGINEERING,
            annualIncomeLakhs = 3.0
        )

        val retrieval = pipeline.retrieve(
            query = "girls engineering scholarship",
            profile = femaleProfile,
            topK = 8
        )

        val schemeChunks = retrieval.chunks.filter { it.chunk.schemeId != null }
        assertTrue(schemeChunks.isNotEmpty())
        schemeChunks.forEach { hit ->
            val scheme = com.example.data.SchemeCatalog.getSchemeById(hit.chunk.schemeId!!)!!
            assertTrue(
                "Co-ed scheme ${scheme.id} should not appear for a Girls query",
                scheme.eligibility.girlsOnly
            )
        }
    }

    @Test
    fun pipeline_buildGroundedPrompt_includesProfileUrlsAndLanguage() {
        val pipeline = ScholarshipRagPipeline()
        val profile = StudentProfileInput(
            category = StudentCategory.OBC_2A_3A_3B,
            minorityGroup = MinorityGroup.MUSLIM,
            currentStudyYear = 2,
            missedFirstYear = true
        )
        val retrieval = pipeline.retrieve(
            query = "Arivu loan missed first year",
            profile = profile,
            focusSchemeId = "arivu_loan"
        )
        val prompt = pipeline.buildGroundedPrompt(
            userQuery = "Arivu loan missed first year",
            retrieval = retrieval,
            language = AppLanguage.KANNADA
        )

        assertTrue(prompt.contains("https://kmdconline.karnataka.gov.in"))
        assertTrue(prompt.contains("Kannada"))
        assertTrue(prompt.contains("STUDENT PROFILE:"))
        assertTrue(prompt.contains("Missed 1st Yr: true"))
    }
}
