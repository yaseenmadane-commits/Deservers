package com.example.data

import com.example.model.PortalGuide
import com.example.model.Scheme
import com.example.model.TaxLoanRule

object SchemeCatalog {

    val allSchemes: List<Scheme> = stateAndCentralSchemes +
        privateAndLoanSchemes +
        additionalIndiaSchemes +
        buddy4StudyStateAndAbroadSchemes +
        buddy4StudyCsrPart1Schemes +
        buddy4StudyCsrPart2Schemes +
        nationalAndKarnatakaExtraSchemes

    fun getSchemeById(id: String): Scheme? = allSchemes.firstOrNull { it.id == id }

    private val strictGirlsTokens = setOf(
        "girl", "girls", "girlsonly", "woman", "women", "female", "kanya", "mahila"
    )

    fun matchesSearchQuery(scheme: Scheme, rawQuery: String): Boolean {
        val tokens = rawQuery.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return true

        val requiresGirlsOnly = tokens.any { it in strictGirlsTokens }
        if (requiresGirlsOnly && !scheme.eligibility.girlsOnly) {
            return false
        }

        val searchableCorpus = buildString {
            append(scheme.name).append(' ')
            append(scheme.shortName).append(' ')
            append(scheme.provider).append(' ')
            append(scheme.category.label).append(' ')
            append(scheme.category.shortLabel).append(' ')
            append(scheme.portalName).append(' ')
            append(scheme.benefitSummary).append(' ')
            append(scheme.yearPathRule.missedFirstYearSimpleAnswer).append(' ')
            scheme.highlights.forEach { append(it).append(' ') }
            scheme.eligibility.extraConditions.forEach { append(it).append(' ') }
            val providerLower = scheme.provider.lowercase()
            val portalLower = scheme.portalName.lowercase()
            if ("minorities" in providerLower || "minority" in providerLower || "kmdc" in providerLower || "kmdc" in portalLower) {
                append("department of minorities directorate of minorities kmdc minority dept ")
            }
            if ("backward classes" in providerLower || "bcwd" in providerLower) {
                append("backward classes welfare department bcwd obc dept ")
            }
            if ("social welfare" in providerLower || "swd" in providerLower) {
                append("social welfare department swd sc dept ")
            }
            if ("tribal" in providerLower) {
                append("tribal welfare department st dept ")
            }
            if ("technical education" in providerLower || "dte" in providerLower) {
                append("department of technical education dte ")
            }
            if ("medical education" in providerLower || "dme" in providerLower) {
                append("department of medical education dme ")
            }
            if ("labour" in providerLower || "klwb" in providerLower || "kbocwwb" in providerLower) {
                append("labour department klwb kbocwwb ")
            }
            if ("agriculture" in providerLower || "ksda" in providerLower || "raitha" in scheme.name.lowercase()) {
                append("agriculture department ksda ")
            }
            if ("higher education" in providerLower || "dce" in providerLower) {
                append("department of higher education dce ")
            }
            if ("aicte" in providerLower || "aicte" in scheme.name.lowercase()) {
                append("aicte all india council for technical education ")
            }
            if ("ugc" in providerLower || "ugc" in scheme.name.lowercase()) {
                append("ugc university grants commission ")
            }
            if (scheme.category == com.example.model.SchemeCategory.PRIVATE_CSR) {
                append("csr corporate foundation private department ")
            }
            scheme.eligibility.allowedLevels.forEach { level ->
                append(level.label).append(' ')
                when (level) {
                    com.example.model.EducationLevel.PU_DIPLOMA -> append("puc diploma polytechnic 11th 12th ")
                    com.example.model.EducationLevel.UG_ENGINEERING -> append("engineering btech be barch ")
                    com.example.model.EducationLevel.UG_MEDICAL -> append("medical mbbs bds ayush nursing ")
                    com.example.model.EducationLevel.UG_GENERAL -> append("degree bsc bcom ba law ug ")
                    com.example.model.EducationLevel.PG_MASTERS -> append("pg masters mtech mba mca msc ")
                    com.example.model.EducationLevel.PHD_MPHIL -> append("phd mphil research fellowship ")
                    com.example.model.EducationLevel.ABROAD -> append("abroad foreign overseas ")
                }
            }
            scheme.eligibility.allowedCategories.forEach { cat ->
                append(cat.label).append(' ').append(cat.name).append(' ')
            }
            if (scheme.isLoan) append("loan education loan emi ") else append("scholarship grant ")
            if (scheme.eligibility.girlsOnly) append("girl girls girlsonly woman women female kanya mahila ")
            if (scheme.eligibility.minorityOnly) append("minority muslim christian jain sikh buddhist parsi ")
            if (scheme.eligibility.karnatakaDomicileRequired) append("karnataka ka state ") else append("all india national ")
        }.lowercase()

        return tokens.all { token -> searchableCorpus.contains(token) }
    }

    val essentialPortals: List<PortalGuide> = listOf(
        PortalGuide(
            name = "State Scholarship Portal (SSP)",
            url = "https://ssp.karnataka.gov.in",
            schemesCovered = "SSP Post-Matric (SC/ST/OBC), Vidyasiri (VFAS), Raitha Vidya Nidhi, Fee Concessions",
            keyDocuments = listOf("Aadhaar e-KYC", "SATS ID", "SSLC Reg No.", "Caste/Income RD No.", "NPCI Seeded Bank A/c"),
            karnatakaTip = "Complete College e-Attestation first and verify NPCI Aadhaar-Bank mapping before submitting."
        ),
        PortalGuide(
            name = "Seva One / Seva Sindhu",
            url = "https://sevaone.karnataka.gov.in",
            schemesCovered = "Kittur Rani Chennamma Puraskar, KBOCWWB Labour, DBCDC, State Welfare Services",
            keyDocuments = listOf("II PUC Marks Card", "BPL / Labour Card", "KEA Admission Order", "Aadhaar"),
            karnatakaTip = "Keep Seva Sindhu acknowledgement slip PDF until DBT credit is confirmed."
        ),
        PortalGuide(
            name = "KMDC Online Portal",
            url = "https://kmdconline.karnataka.gov.in",
            schemesCovered = "Arivu Education Loan Scheme for Karnataka Religious Minorities",
            keyDocuments = listOf("Minority Caste/Income Cert", "KEA/NEET Admission Order", "SSLC/PUC Marks", "Indemnity Bond"),
            karnatakaTip = "Missed 1st year? Use Renewal workflow in 2nd/3rd year and verify with your District KMDC office."
        ),
        PortalGuide(
            name = "PM-Vidyalaxmi Portal",
            url = "https://pmvidyalaxmi.co.in",
            schemesCovered = "Collateral-free loans & 3% interest subvention in Top 860 QHEIs + CSIS",
            keyDocuments = listOf("QHEI Admission Offer", "Fee Structure", "Income Certificate", "Aadhaar & PAN"),
            karnatakaTip = "IISc, NITK Surathkal, IIT Dharwad & top NIRF Karnataka colleges qualify for 3% subvention."
        ),
        PortalGuide(
            name = "National Scholarship Portal (NSP)",
            url = "https://scholarships.gov.in",
            schemesCovered = "CSSS, AICTE Pragati, Saksham, Swanath, PM YASASVI, UGC Single Girl, Top Class SC/ST",
            keyDocuments = listOf("NSP OTR ID", "Aadhaar", "Previous Marks Card", "Family Income Certificate"),
            karnatakaTip = "Generate your 14-digit OTR (One-Time Registration) via NSP FaceAuth app before applying."
        ),
        PortalGuide(
            name = "Buddy4Study (All-India CSR Aggregator)",
            url = "https://www.buddy4study.com",
            schemesCovered = "HDFC Parivartan ECSS, Kotak Kanya, SBI Asha, Tata Capital Pankh, Colgate, Santoor",
            keyDocuments = listOf("Previous Marks Card", "Income Certificate", "Fee Receipt", "Bank Passbook"),
            karnatakaTip = "Set your State to Karnataka in Buddy4Study profile to surface KA-specific CSR grants."
        ),
        PortalGuide(
            name = "Vidyasaarathi (NSDL / Protean CSR)",
            url = "https://www.vidyasaarathi.co.in",
            schemesCovered = "Corporate CSR scholarships (JSW Udaan, ACC, Tata Housing, Sterling & Wilson)",
            keyDocuments = listOf("Aadhaar", "PAN", "College Fee Receipt", "Income & Marks Cards"),
            karnatakaTip = "JSW Udaan & Protean schemes regularly include Bellary, Vijayanagara & Karnataka colleges."
        ),
        PortalGuide(
            name = "KLWB Karnataka Labour Portal",
            url = "https://klwbapps.karnataka.gov.in",
            schemesCovered = "Karnataka Labour Welfare Board scholarships for factory/shop/firm workers' children",
            keyDocuments = listOf("Employer LWF Certificate", "Parent Salary Proof", "Marks Card", "Bank Details"),
            karnatakaTip = "Private factory/hotel/IT workers contributing to LWF can apply every year even if missed in 1st yr."
        )
    )

    val taxBenefits: List<TaxLoanRule> = listOf(
        TaxLoanRule(
            title = "Section 80E — Unlimited Interest Deduction",
            sectionCode = "Sec 80E (Income Tax Act)",
            benefitSummary = "100% of interest paid on education loans is tax-deductible with NO upper ceiling for up to 8 financial years.",
            details = "Applies to loans from Scheduled Commercial Banks, notified Financial Institutions, and HDFC Credila/approved NBFCs for self, spouse, or children (Domestic & Foreign)."
        ),
        TaxLoanRule(
            title = "Section 80C — Tuition Fee Benefit",
            sectionCode = "Sec 80C",
            benefitSummary = "Parent tuition fee deduction up to Rs 1.5 Lakhs/year under the old tax regime.",
            details = "Covers full-time tuition fees paid to Indian universities/colleges for up to 2 children."
        ),
        TaxLoanRule(
            title = "0% TCS on Loan-Funded Foreign Remittance",
            sectionCode = "LRS TCS Exemption",
            benefitSummary = "Foreign university remittances funded via bank education loans attract 0% TCS (Tax Collected at Source).",
            details = "Remittances above Rs 7L from personal savings attract 5% TCS, whereas education-loan-funded remittances enjoy 0% TCS (or 0.5% above Rs 7L under legacy slabs—check Section 206C(1G) bank certificate)."
        )
    )
}
