package com.example.data

enum class CenterCategory(val label: String) {
    SCHOLARSHIP_HELPDESK("Govt / SSP Desks"),
    MINORITY_KMDC("KMDC Arivu Offices"),
    LOAN_NODAL_BANK("Education Loan Banks")
}

data class KarnatakaFacilitationCenter(
    val id: String,
    val name: String,
    val district: String,
    val category: CenterCategory,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val timing: String,
    val services: List<String>,
    val portalUrl: String,
    val helplineNote: String
)

object KarnatakaCentersDirectory {
    val allCenters: List<KarnatakaFacilitationCenter> = listOf(
        KarnatakaFacilitationCenter(
            id = "kmdc_blr_hq",
            name = "KMDC State Head Office (Arivu & Abroad Loan)",
            district = "Bengaluru",
            category = CenterCategory.MINORITY_KMDC,
            address = "Visvesvaraya Main Tower, 12th Floor, Dr. B.R. Ambedkar Veedhi, Bengaluru 560001",
            latitude = 12.9784,
            longitude = 77.5906,
            timing = "Mon-Sat 10:00 AM - 5:30 PM (Closed 2nd Sat)",
            services = listOf("Arivu 0-2% Loan Helpdesk", "Minority Foreign Study Loan", "Ganga Kalyana / Shrama Shakthi"),
            portalUrl = "https://kmdconline.karnataka.gov.in/",
            helplineNote = "Carry CET/NEET allotment slip, RD Income Certificate & Minority certificate."
        ),
        KarnatakaFacilitationCenter(
            id = "bcwd_blr_hq",
            name = "BCWD Directorate (Vidyasiri & OBC SSP)",
            district = "Bengaluru",
            category = CenterCategory.SCHOLARSHIP_HELPDESK,
            address = "D. Devaraj Urs Bhavana, #16/D, Miller Tank Bed Area, Vasanthnagar, Bengaluru 560052",
            latitude = 12.9901,
            longitude = 77.5912,
            timing = "Mon-Sat 10:00 AM - 5:30 PM",
            services = listOf("Vidyasiri Hostel & Food Allowance", "Post-Matric OBC SSP", "Fee Concession Verification"),
            portalUrl = "https://bcwd.karnataka.gov.in/",
            helplineNote = "Best desk for Cat-1, 2A, 3A, 3B SSP mismatch & biometric e-KYC issues."
        ),
        KarnatakaFacilitationCenter(
            id = "swd_blr_hq",
            name = "Social Welfare Commissionerate (SC/ST SSP)",
            district = "Bengaluru",
            category = CenterCategory.SCHOLARSHIP_HELPDESK,
            address = "MS Building, 5th Floor, Dr. Ambedkar Veedhi, Bengaluru 560001",
            latitude = 12.9791,
            longitude = 77.5897,
            timing = "Mon-Sat 10:00 AM - 5:30 PM",
            services = listOf("SC/ST Post-Matric SSP", "Free Laptop & Prize Money", "Overseas PhD/PG Grants"),
            portalUrl = "https://swdservices.karnataka.gov.in/",
            helplineNote = "Ask for Taluk Social Welfare Officer escalation slip if DBT shows bank failure."
        ),
        KarnatakaFacilitationCenter(
            id = "canara_vidyalakshmi_blr",
            name = "Canara Bank Education Loan & CSIS Nodal Hub",
            district = "Bengaluru",
            category = CenterCategory.LOAN_NODAL_BANK,
            address = "Head Office Annex, JC Road, Bengaluru 560002",
            latitude = 12.9636,
            longitude = 77.5817,
            timing = "Mon-Fri & 1st/3rd/5th Sat 10:00 AM - 4:00 PM",
            services = listOf("PM-Vidyalaxmi & Vidya Lakshmi Loans", "CSIS 0% Moratorium Interest Subsidy", "Sec 80E Tax Certificates"),
            portalUrl = "https://pmvidyalaxmi.co.in/",
            helplineNote = "Apply online on PM-Vidyalaxmi first and carry your unique Application ID."
        ),
        KarnatakaFacilitationCenter(
            id = "sbi_eduloan_blr",
            name = "SBI Scholar & Abroad Education Loan Cell",
            district = "Bengaluru",
            category = CenterCategory.LOAN_NODAL_BANK,
            address = "Local Head Office, St. Mark's Road, Bengaluru 560001",
            latitude = 12.9734,
            longitude = 77.6005,
            timing = "Mon-Fri & 1st/3rd/5th Sat 10:00 AM - 4:00 PM",
            services = listOf("SBI Scholar Tier-1 No-Collateral Loan", "SBI Global Ed-Vantage", "NRI/Co-Applicant Loan Processing"),
            portalUrl = "https://sbi.co.in/web/personal-banking/loans/education-loans",
            helplineNote = "IIIT/NIT/IISc/IIM & top Karnataka engineering students get preferential rates."
        ),
        KarnatakaFacilitationCenter(
            id = "mysuru_bcwd_desk",
            name = "Mysuru District BCWD & SSP Facilitation Center",
            district = "Mysuru",
            category = CenterCategory.SCHOLARSHIP_HELPDESK,
            address = "District Backward Classes Welfare Office, Nazarbad, Mysuru 570010",
            latitude = 12.3072,
            longitude = 76.6630,
            timing = "Mon-Sat 10:00 AM - 5:30 PM",
            services = listOf("SSP Fresh & Renewal E-Attestation", "Vidyasiri Hostel Verification", "Minority Post-Matric Help"),
            portalUrl = "https://ssp.postmatric.karnataka.gov.in/",
            helplineNote = "Covers Mysuru, Mandya, Chamarajanagar & Kodagu students."
        ),
        KarnatakaFacilitationCenter(
            id = "mangaluru_kmdc_desk",
            name = "Dakshina Kannada KMDC & Minority Helpdesk",
            district = "Mangaluru",
            category = CenterCategory.MINORITY_KMDC,
            address = "Minority Welfare Bhavan, Pandeshwar, Mangaluru 575001",
            latitude = 12.8633,
            longitude = 74.8388,
            timing = "Mon-Sat 10:00 AM - 5:30 PM",
            services = listOf("KMDC Arivu Fresh & Renewal", "DOM Fee Reimbursement", "Coastline Student Hostel Support"),
            portalUrl = "https://dom.karnataka.gov.in/",
            helplineNote = "Regional hub for Mangaluru, Udupi, and Karwar college students."
        ),
        KarnatakaFacilitationCenter(
            id = "dharwad_hubballi_desk",
            name = "Hubballi-Dharwad District Scholarship & Loan Desk",
            district = "Hubballi-Dharwad",
            category = CenterCategory.SCHOLARSHIP_HELPDESK,
            address = "Mini Vidhana Soudha Campus, Dharwad 580001",
            latitude = 15.4589,
            longitude = 75.0078,
            timing = "Mon-Sat 10:00 AM - 5:30 PM",
            services = listOf("SSP Aadhaar Seeding Camp", "Raita Vidya Nidhi Support", "Labour Card Welfare Claims"),
            portalUrl = "https://ssp.postmatric.karnataka.gov.in/",
            helplineNote = "Supports North Karnataka engineering & agriculture university students."
        ),
        KarnatakaFacilitationCenter(
            id = "kalaburagi_kkrdb_desk",
            name = "Kalaburagi Social Welfare & KKRDB Student Desk",
            district = "Kalaburagi",
            category = CenterCategory.SCHOLARSHIP_HELPDESK,
            address = "DC Office & District Social Welfare Complex, Kalaburagi 585102",
            latitude = 17.3297,
            longitude = 76.8343,
            timing = "Mon-Sat 10:00 AM - 5:30 PM",
            services = listOf("371(J) Kalyana Karnataka Quotas", "SC/ST SSP DBT Tracing", "KMDC Arivu Renewal Desk"),
            portalUrl = "https://swdservices.karnataka.gov.in/",
            helplineNote = "Includes 371(J) Hyderabad-Karnataka Domicile scholarship verification."
        ),
        KarnatakaFacilitationCenter(
            id = "belagavi_nodal_desk",
            name = "Belagavi BCWD & SBI Nodal Loan Center",
            district = "Belagavi",
            category = CenterCategory.LOAN_NODAL_BANK,
            address = "College Road & DC Office Precinct, Belagavi 590001",
            latitude = 15.8576,
            longitude = 74.5082,
            timing = "Mon-Sat 10:00 AM - 4:30 PM",
            services = listOf("VTU Engineering Student Loans", "BCWD Fee Concession", "CSIS Income Certificate Desk"),
            portalUrl = "https://pmvidyalaxmi.co.in/",
            helplineNote = "Key regional hub for VTU Belagavi & medical/dental students."
        )
    )

    fun filterCenters(
        query: String,
        category: CenterCategory?
    ): List<KarnatakaFacilitationCenter> {
        val q = query.trim().lowercase()
        return allCenters.filter { center ->
            val catMatches = category == null || center.category == category
            val queryMatches = q.isBlank() ||
                center.name.lowercase().contains(q) ||
                center.district.lowercase().contains(q) ||
                center.address.lowercase().contains(q) ||
                center.services.any { it.lowercase().contains(q) }
            catMatches && queryMatches
        }
    }

    fun isMapsKeyConfigured(apiKey: String): Boolean {
        val trimmed = apiKey.trim()
        return trimmed.isNotBlank() &&
            !trimmed.equals("YOUR_GOOGLE_MAPS_API_KEY", ignoreCase = true) &&
            !trimmed.contains("PLACEHOLDER", ignoreCase = true)
    }
}
