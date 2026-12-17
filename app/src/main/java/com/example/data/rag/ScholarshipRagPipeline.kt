package com.example.data.rag

import com.example.data.EligibilityEngine
import com.example.data.SchemeCatalog
import com.example.model.MatchStatus
import com.example.model.Scheme
import com.example.model.SchemeUpdateDoc
import com.example.model.SchemeUpdateType
import com.example.model.StudentProfileInput
import com.example.ui.formatInrCompact
import com.example.ui.i18n.AppLanguage
import kotlin.math.ln

enum class RagDocumentSource(val label: String) {
    VERIFIED_CATALOG("Verified Scheme Rule"),
    PORTAL_GUIDE("Official Portal Guide"),
    TAX_RULE("Tax & Loan Rule"),
    CUSTOM_CIRCULAR("Ingested Circular")
}

data class RagKnowledgeChunk(
    val id: String,
    val schemeId: String?,
    val title: String,
    val department: String,
    val sourceType: RagDocumentSource,
    val portalUrl: String,
    val content: String,
    val searchableTerms: Set<String>
)

data class CustomCircularDoc(
    val id: String,
    val title: String,
    val content: String,
    val chunkCount: Int,
    val addedAtEpochMs: Long
)

data class RetrievedChunk(
    val chunk: RagKnowledgeChunk,
    val score: Double,
    val eligibilityBadge: String?
)

data class RagCitedSource(
    val schemeId: String?,
    val title: String,
    val portalUrl: String,
    val eligibilityBadge: String?,
    val isCustomCircular: Boolean = false
)

data class RagRetrievalResult(
    val chunks: List<RetrievedChunk>,
    val citedSources: List<RagCitedSource>,
    val profileContextSummary: String,
    val retrievalLatencyMs: Long
)

data class RagPipelineMetrics(
    val totalSchemesIndexed: Int,
    val totalChunksIndexed: Int,
    val customCircularsCount: Int,
    val lastIndexedEpochMs: Long,
    val lastRetrievalMs: Long = 0L,
    val lastMatchedChunksCount: Int = 0
)

class ScholarshipRagPipeline(
    private val schemesProvider: () -> List<Scheme> = { SchemeCatalog.allSchemes }
) {
    private val baseChunks: List<RagKnowledgeChunk> by lazy { buildBaseCorpusChunks() }
    private val customCirculars = mutableListOf<CustomCircularDoc>()
    private var customChunks: List<RagKnowledgeChunk> = emptyList()
    private var liveUpdateChunks: List<RagKnowledgeChunk> = emptyList()
    private var lastIndexedEpochMs: Long = System.currentTimeMillis()
    private var lastRetrievalMs: Long = 0L
    private var lastMatchedCount: Int = 0

    @Synchronized
    fun getMetrics(): RagPipelineMetrics {
        val allChunks = baseChunks.size + customChunks.size + liveUpdateChunks.size
        return RagPipelineMetrics(
            totalSchemesIndexed = schemesProvider().size,
            totalChunksIndexed = allChunks,
            customCircularsCount = customCirculars.size,
            lastIndexedEpochMs = lastIndexedEpochMs,
            lastRetrievalMs = lastRetrievalMs,
            lastMatchedChunksCount = lastMatchedCount
        )
    }

    @Synchronized
    fun getCustomCirculars(): List<CustomCircularDoc> = customCirculars.toList()

    @Synchronized
    fun syncLiveUpdates(updates: List<SchemeUpdateDoc>) {
        liveUpdateChunks = updates.map { upd ->
            val typeLabel = SchemeUpdateType.fromRaw(upd.updateType).label
            val content = "LIVE UPDATE ($typeLabel): ${upd.schemeTitle} | Portal: ${upd.portalName} (${upd.portalUrl}) | Deadline: ${upd.deadlineLabel}\n${upd.summary}"
            RagKnowledgeChunk(
                id = "live_${upd.id}",
                schemeId = null,
                title = upd.schemeTitle,
                department = "${upd.portalName} • Live Feed",
                sourceType = RagDocumentSource.CUSTOM_CIRCULAR,
                portalUrl = upd.portalUrl,
                content = content,
                searchableTerms = tokenize("$content deadline extension update notice")
            )
        }
        if (updates.isNotEmpty()) {
            lastIndexedEpochMs = System.currentTimeMillis()
        }
    }

    @Synchronized
    fun ingestCustomCircular(title: String, rawText: String): CustomCircularDoc {
        val cleanTitle = title.trim().ifBlank { "Uploaded Circular ${customCirculars.size + 1}" }.take(100)
        val cleanBody = rawText.trim().replace(Regex("\\s+"), " ").take(12000)
        require(cleanBody.length >= 15) { "Circular text must be at least 15 characters to index." }

        val id = "circ_${System.currentTimeMillis()}_${customCirculars.size}"
        val textSlices = sliceTextWithOverlap(cleanBody, chunkSize = 550, overlap = 90)
        val newChunks = textSlices.mapIndexed { idx, slice ->
            val chunkContent = "Circular: $cleanTitle (Part ${idx + 1}/${textSlices.size})\n$slice"
            RagKnowledgeChunk(
                id = "${id}_$idx",
                schemeId = null,
                title = cleanTitle,
                department = "User-Ingested Official Notice",
                sourceType = RagDocumentSource.CUSTOM_CIRCULAR,
                portalUrl = "",
                content = chunkContent,
                searchableTerms = tokenize("$cleanTitle $slice")
            )
        }

        val doc = CustomCircularDoc(
            id = id,
            title = cleanTitle,
            content = cleanBody,
            chunkCount = newChunks.size,
            addedAtEpochMs = System.currentTimeMillis()
        )
        customCirculars.add(0, doc)
        customChunks = customChunks + newChunks
        lastIndexedEpochMs = System.currentTimeMillis()
        return doc
    }

    @Synchronized
    fun removeCustomCircular(circularId: String) {
        customCirculars.removeAll { it.id == circularId }
        customChunks = customChunks.filterNot { it.id.startsWith("${circularId}_") }
        lastIndexedEpochMs = System.currentTimeMillis()
    }

    @Synchronized
    fun retrieve(
        query: String,
        profile: StudentProfileInput,
        focusSchemeId: String? = null,
        topK: Int = 6
    ): RagRetrievalResult {
        val startNs = System.nanoTime()
        val corpus = baseChunks + customChunks + liveUpdateChunks
        val expandedTokens = expandQueryTokens(query)
        val requiresGirlsOnly = expandedTokens.any { it in GIRLS_ONLY_QUERY_TOKENS }

        val profileResultsById = EligibilityEngine.evaluateAll(profile)
            .associateBy { it.scheme.id }

        val schemeById = schemesProvider().associateBy { it.id }

        val scored = corpus.mapNotNull { chunk ->
            val scheme = chunk.schemeId?.let { schemeById[it] }
            if (requiresGirlsOnly && scheme != null && !scheme.eligibility.girlsOnly) {
                return@mapNotNull null
            }

            var score = 0.0
            val titleLower = chunk.title.lowercase()
            val deptLower = chunk.department.lowercase()
            val contentLower = chunk.content.lowercase()
            val queryLower = query.trim().lowercase()

            if (focusSchemeId != null && chunk.schemeId == focusSchemeId) {
                score += 45.0
            }
            if (queryLower.length >= 3 && titleLower.contains(queryLower)) {
                score += 18.0
            }

            expandedTokens.forEach { token ->
                if (token in chunk.searchableTerms) {
                    val tfWeight = if (titleLower.contains(token)) 5.5
                    else if (deptLower.contains(token)) 4.0
                    else if (contentLower.contains(token)) 2.2
                    else 1.2
                    score += tfWeight
                }
            }

            // Custom circulars get a contextual boost so newly ingested notices are prioritized when relevant
            if (chunk.sourceType == RagDocumentSource.CUSTOM_CIRCULAR) {
                if (score > 0.0) {
                    score += 8.0
                } else if (queryLower.contains("circular") || queryLower.contains("notice") || queryLower.contains("pdf")) {
                    score += 12.0
                }
            }

            val eval = chunk.schemeId?.let { profileResultsById[it] }
            val badge = when {
                chunk.sourceType == RagDocumentSource.CUSTOM_CIRCULAR -> "Ingested Notice"
                eval == null -> null
                eval.matchStatus == MatchStatus.ELIGIBLE -> "ELIGIBLE (${eval.recommendedMode.badgeLabel})"
                eval.matchStatus == MatchStatus.MISSED_WINDOW -> "Missed 1st-Yr Window"
                else -> "Profile Mismatch"
            }

            if (eval != null && eval.matchStatus == MatchStatus.ELIGIBLE && score > 0.0) {
                score += 2.5
            }

            if (score > 0.0) RetrievedChunk(chunk, score, badge) else null
        }

        val ranked = if (scored.isNotEmpty()) {
            scored.sortedByDescending { it.score }.take(topK)
        } else {
            // Fallback: surface top profile-eligible schemes + any custom circulars when query is broad
            val circularFallback = customChunks.take(2).map {
                RetrievedChunk(it, 5.0, "Ingested Notice")
            }
            val eligibleFallback = profileResultsById.values
                .filter { it.matchStatus == MatchStatus.ELIGIBLE }
                .take((topK - circularFallback.size).coerceAtLeast(2))
                .mapNotNull { res ->
                    baseChunks.firstOrNull { it.schemeId == res.scheme.id }?.let { chunk ->
                        RetrievedChunk(chunk, 3.0, "ELIGIBLE (${res.recommendedMode.badgeLabel})")
                    }
                }
            (circularFallback + eligibleFallback).take(topK)
        }

        val citedSources = ranked
            .distinctBy { it.chunk.schemeId ?: it.chunk.title }
            .map { item ->
                RagCitedSource(
                    schemeId = item.chunk.schemeId,
                    title = item.chunk.title,
                    portalUrl = item.chunk.portalUrl,
                    eligibilityBadge = item.eligibilityBadge,
                    isCustomCircular = item.chunk.sourceType == RagDocumentSource.CUSTOM_CIRCULAR
                )
            }

        val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
        lastRetrievalMs = elapsedMs
        lastMatchedCount = ranked.size

        return RagRetrievalResult(
            chunks = ranked,
            citedSources = citedSources,
            profileContextSummary = buildProfileSummary(profile),
            retrievalLatencyMs = elapsedMs
        )
    }

    fun buildGroundedPrompt(
        userQuery: String,
        retrieval: RagRetrievalResult,
        language: AppLanguage,
        isCircularSummaryTask: Boolean = false
    ): String {
        val contextBlocks = retrieval.chunks.mapIndexed { index, item ->
            val c = item.chunk
            buildString {
                appendLine("[SOURCE ${index + 1}] ${c.title} (${c.sourceType.label})")
                appendLine("Provider: ${c.department}")
                if (c.portalUrl.isNotBlank()) {
                    appendLine("Official URL: ${c.portalUrl}")
                }
                item.eligibilityBadge?.let {
                    appendLine("Profile Check: $it")
                }
                appendLine(c.content.trim().take(550))
            }
        }.joinToString("\n---\n")

        val taskDirective = if (isCircularSummaryTask) {
            "Summarize this circular: deadlines, eligibility changes, required docs, and impact on the student profile."
        } else {
            "Answer accurately using the retrieved sources above."
        }

        return buildString {
            appendLine("Respond in ${language.englishLabel} (${language.nativeLabel}). Keep SSP, KMDC, Arivu, NSP, Fresh, Renewal, CSIS, and official URLs exact.")
            appendLine("STUDENT PROFILE:")
            appendLine(retrieval.profileContextSummary)
            appendLine()
            appendLine("RETRIEVED SOURCES:")
            appendLine(contextBlocks)
            appendLine()
            appendLine("TASK: $taskDirective")
            appendLine("Question: $userQuery")
        }
    }

    fun buildMultimodalNoticePrompt(
        profile: StudentProfileInput,
        language: AppLanguage
    ): String {
        return buildString {
            appendLine("Respond in ${language.englishLabel} (${language.nativeLabel}).")
            appendLine("STUDENT PROFILE:")
            appendLine(buildProfileSummary(profile))
            appendLine()
            appendLine("TASK: Carefully read this scholarship/loan circular or notice photo. Extract:")
            appendLine("1. Scheme / Notice Title & Provider")
            appendLine("2. Deadline & Fresh/Renewal rule")
            appendLine("3. Eligibility (Domicile, Category, Income cap, Marks, Course)")
            appendLine("4. Required Documents & Official URL (if shown)")
            appendLine("5. Direct verdict and any Portal Trap risks for the student profile above.")
        }
    }

    private fun buildBaseCorpusChunks(): List<RagKnowledgeChunk> {
        val list = mutableListOf<RagKnowledgeChunk>()
        schemesProvider().forEach { scheme ->
            val overviewText = buildString {
                appendLine("Scheme: ${scheme.name} (${scheme.shortName})")
                appendLine("Category: ${scheme.category.label} | Max Benefit: ${formatInrCompact(scheme.maxAnnualValueRupees)}/yr")
                appendLine("Department/Provider: ${scheme.provider}")
                appendLine("Official Portal: ${scheme.portalName} (${scheme.portalUrl})")
                appendLine("Summary: ${scheme.benefitSummary}")
                if (scheme.isLoan) {
                    scheme.interestRateLabel?.let { appendLine("Interest Rate: $it") }
                    scheme.collateralInfo?.let { appendLine("Collateral: $it") }
                    scheme.repaymentInfo?.let { appendLine("Repayment: $it") }
                }
                appendLine("Domicile Required: ${if (scheme.eligibility.karnatakaDomicileRequired) "Permanent Karnataka Resident" else "All-India (Karnataka Students Eligible)"}")
                appendLine("Girls Only: ${if (scheme.eligibility.girlsOnly) "YES — Strictly Women/Girls Only" else "No (Co-ed / Open)"}")
                scheme.eligibility.maxIncomeLakhs?.let { appendLine("Income Limit: <= Rs $it LPA") }
                scheme.eligibility.minMarksPercent?.let { appendLine("Minimum Marks: $it%") }
                appendLine("Eligible Categories: ${scheme.eligibility.allowedCategories.joinToString { it.label }}")
                appendLine("Eligible Levels: ${scheme.eligibility.allowedLevels.joinToString { it.label }}")
                if (scheme.eligibility.extraConditions.isNotEmpty()) {
                    appendLine("Conditions: ${scheme.eligibility.extraConditions.joinToString("; ")}")
                }
            }
            list += RagKnowledgeChunk(
                id = "${scheme.id}_overview",
                schemeId = scheme.id,
                title = scheme.name,
                department = scheme.provider,
                sourceType = RagDocumentSource.VERIFIED_CATALOG,
                portalUrl = scheme.portalUrl,
                content = overviewText,
                searchableTerms = tokenize("$overviewText ${scheme.highlights.joinToString(" ")}")
            )

            val rulesText = buildString {
                appendLine("Scheme: ${scheme.name} — Fresh vs Renewal & Documents")
                appendLine("Official URL: ${scheme.portalUrl}")
                appendLine("1st Year Rule: ${scheme.yearPathRule.firstYearRule}")
                appendLine("Missed 1st Year Status: ${scheme.yearPathRule.missedFirstYearMode.badgeLabel}")
                appendLine("Missed 1st Year Answer: ${scheme.yearPathRule.missedFirstYearSimpleAnswer}")
                appendLine("Action Steps: ${scheme.yearPathRule.missedFirstYearSteps.joinToString(" | ")}")
                appendLine("Portal Trap Warning: ${scheme.yearPathRule.portalTrapWarning}")
                appendLine("Lateral Entry (DCET): ${scheme.yearPathRule.lateralEntryNote}")
                appendLine("Fresh Documents: ${scheme.freshDocuments.joinToString(", ")}")
                appendLine("Renewal Documents: ${scheme.renewalDocuments.joinToString(", ")}")
            }
            list += RagKnowledgeChunk(
                id = "${scheme.id}_rules",
                schemeId = scheme.id,
                title = "${scheme.shortName} — Rules & Docs",
                department = scheme.provider,
                sourceType = RagDocumentSource.VERIFIED_CATALOG,
                portalUrl = scheme.portalUrl,
                content = rulesText,
                searchableTerms = tokenize(rulesText)
            )
        }

        SchemeCatalog.essentialPortals.forEachIndexed { idx, portal ->
            val portalText = buildString {
                appendLine("Official Portal: ${portal.name} (${portal.url})")
                appendLine("Schemes Covered: ${portal.schemesCovered}")
                appendLine("Key Documents: ${portal.keyDocuments.joinToString(", ")}")
                appendLine("Karnataka Tip: ${portal.karnatakaTip}")
            }
            list += RagKnowledgeChunk(
                id = "portal_guide_$idx",
                schemeId = null,
                title = portal.name,
                department = "Official Government / CSR Portal",
                sourceType = RagDocumentSource.PORTAL_GUIDE,
                portalUrl = portal.url,
                content = portalText,
                searchableTerms = tokenize(portalText)
            )
        }

        SchemeCatalog.taxBenefits.forEachIndexed { idx, tax ->
            val taxText = buildString {
                appendLine("${tax.title} (${tax.sectionCode})")
                appendLine("Benefit: ${tax.benefitSummary}")
                appendLine("Details: ${tax.details}")
            }
            list += RagKnowledgeChunk(
                id = "tax_rule_$idx",
                schemeId = null,
                title = tax.title,
                department = "Income Tax & Education Loan Rules",
                sourceType = RagDocumentSource.TAX_RULE,
                portalUrl = "https://pmvidyalaxmi.co.in",
                content = taxText,
                searchableTerms = tokenize(taxText)
            )
        }

        return list
    }

    private fun buildProfileSummary(profile: StudentProfileInput): String {
        return buildString {
            append("Domicile: ${if (profile.domicileKarnataka) "Karnataka" else "Other Indian State"}")
            append(" | Category: ${profile.category.label}")
            append(" | Minority: ${profile.minorityGroup.label}")
            append(" | Gender: ${profile.gender.label}")
            append(" | Level: ${profile.educationLevel.label}")
            append(" | Study Year: ${profile.currentStudyYear}")
            append(" | Missed 1st Yr: ${profile.missedFirstYear}")
            append(" | Received Last Yr: ${profile.receivedLastYear}")
            append(" | Lateral Entry DCET: ${profile.isLateralEntry}")
            append(" | Income: Rs ${profile.annualIncomeLakhs} LPA")
            append(" | Seat: ${profile.seatType.label}")
            append(" | Prev Marks: ${profile.previousExamPercent}%")
            if (profile.isDifferentlyAbled) append(" | UDID >=40%: true")
        }
    }

    private fun expandQueryTokens(rawQuery: String): Set<String> {
        val base = tokenize(rawQuery).toMutableSet()
        val lower = rawQuery.lowercase()
        if ("arivu" in base || "kmdc" in base) base += setOf("kmdc", "minority", "minorities", "arivu", "renewal")
        if ("ssp" in base) base += setOf("karnataka", "postmatric", "e-attestation", "npci", "ssp")
        if ("bcwd" in base || "obc" in base) base += setOf("backward", "classes", "obc", "2a", "3a", "3b", "cat-1", "vidyasiri")
        if ("swd" in base || "sc" in base || "st" in base) base += setOf("social", "welfare", "tribal", "sc", "st")
        if ("dcet" in base || "lateral" in base || "diploma" in base) base += setOf("lateral", "dcet", "2nd", "engineering")
        if ("loan" in base || "emi" in base || "csis" in base || "interest" in base) base += setOf("loan", "vidyalaxmi", "csis", "sbi", "canara", "arivu", "80e")
        if ("abroad" in base || "foreign" in base || "overseas" in base || "uk" in base || "usa" in base) base += setOf("abroad", "foreign", "overseas", "prabuddha", "nos", "inlaks", "tata")
        if ("backlog" in lower || "fail" in lower) base += setOf("backlogs", "promotion", "renewal", "marks")
        if (base.any { it in GIRLS_ONLY_QUERY_TOKENS }) base += setOf("girls", "women", "female", "pragati", "kanya")
        // Simple BM25-like safeguard: ignore tiny 1-char noise
        return base.filter { it.length >= 2 || it == "sc" || it == "st" }.toSet()
    }

    private fun tokenize(text: String): Set<String> {
        return text.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 2 && it !in STOP_WORDS }
            .toSet()
    }

    private fun sliceTextWithOverlap(text: String, chunkSize: Int, overlap: Int): List<String> {
        if (text.length <= chunkSize) return listOf(text)
        val slices = mutableListOf<String>()
        var start = 0
        while (start < text.length) {
            val end = (start + chunkSize).coerceAtMost(text.length)
            slices += text.substring(start, end)
            if (end == text.length) break
            start = (end - overlap).coerceAtLeast(start + 1)
        }
        return slices
    }

    private companion object {
        val GIRLS_ONLY_QUERY_TOKENS = setOf("girl", "girls", "woman", "women", "female", "kanya", "mahila")
        val STOP_WORDS = setOf(
            "the", "and", "for", "with", "that", "this", "from", "are", "was", "were",
            "can", "how", "what", "which", "when", "where", "who", "will", "you", "your",
            "not", "all", "any", "into", "have", "has", "had", "but", "about", "get"
        )
    }
}
