package com.example.data

import com.example.model.*

internal val additionalIndiaSchemes: List<Scheme> = listOf(
    Scheme(
        id = "ka_labour_klwb",
        name = "Karnataka Labour Welfare Board (KLWB) Scholarship",
        shortName = "KA Labour (KLWB)",
        provider = "Karnataka Labour Welfare Board",
        category = SchemeCategory.STATE_GOVT,
        portalName = "KLWB / Seva Sindhu",
        portalUrl = "https://klwbapps.karnataka.gov.in",
        benefitSummary = "Annual educational assistance (Rs 3,000 to Rs 11,000+) for children of organized-sector factory/shop/establishment workers in Karnataka.",
        maxAnnualValueRupees = 11000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 3.5,
            minMarksPercent = 50,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Parent must be a registered contributor to Karnataka Labour Welfare Fund (ESI/PF factory, shop, hotel, IT/private firm worker)",
                "Monthly parent salary <= Rs 35,000 (general slab) and >=50% marks (45% for SC/ST)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online on klwbapps.karnataka.gov.in with employer labour welfare contribution certificate.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR (Apply Fresh)! You can apply Fresh in 2nd, 3rd, or 4th year as long as your parent's employer contributes to KLWB.",
            missedFirstYearSteps = listOf(
                "Get Employer Certificate confirming Karnataka Labour Welfare Fund (LWF) deduction.",
                "Upload previous year passed marks card (>=50%), Aadhaar, and bank passbook on klwbapps.karnataka.gov.in."
            ),
            portalTrapWarning = "Annual application window usually closes in January—apply as soon as results are out.",
            lateralEntryNote = "Eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Employer LWF Contribution Certificate",
            "Previous Year Marks Card (>=50% / 45% SC-ST)",
            "Parent Salary Certificate & Student Aadhaar",
            "Bank Passbook & College Study Certificate"
        ),
        renewalDocuments = listOf(
            "Re-apply each academic year with fresh Employer Certificate & latest Marks Card"
        ),
        stackingGroup = "KA_LABOUR_WELFARE",
        highlights = listOf("For Children of Workers", "Eligible in Any Year", "All Courses Covered")
    ),
    Scheme(
        id = "kbocwwb_construction",
        name = "Karnataka Construction Workers Children Scholarship (KBOCWWB)",
        shortName = "KBOCWWB Labour Aid",
        provider = "Karnataka Building & Other Construction Workers Welfare Board",
        category = SchemeCategory.STATE_GOVT,
        portalName = "Seva Sindhu / SSP",
        portalUrl = "https://sevasindhu.karnataka.gov.in",
        benefitSummary = "Rs 5,000 to Rs 50,000/yr depending on course (PUC, ITI, Diploma, Degree, B.E., MBBS, PG) for registered construction workers' children.",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = null,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Parent must hold an active Karnataka Construction Worker Labour Card (renewed within validity)",
                "Max 2 children per registered worker family"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply via SSP / Seva Sindhu linking parent's KBOCWWB Labour Card ID.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "Apply as FRESH in 2nd/3rd/4th year by linking your parent's active Labour Card in SSP/Seva Sindhu.",
            missedFirstYearSteps = listOf(
                "Verify parent's Labour Card is active (not expired).",
                "Enter Labour Card number inside SSP / Seva Sindhu Student Portal."
            ),
            portalTrapWarning = "Expired Labour Cards cause automatic rejection—renew parent's card at Labour Office before applying.",
            lateralEntryNote = "Eligible in all years including lateral entry."
        ),
        freshDocuments = listOf(
            "Active KBOCWWB Labour Registration Card",
            "Student Aadhaar & Ration Card",
            "Previous Year Pass Marks Card",
            "College Bonafide & NPCI Bank Account"
        ),
        renewalDocuments = listOf(
            "Updated Labour Card Renewal Proof",
            "Current Year Study Certificate & Previous Marks Card"
        ),
        stackingGroup = "KA_LABOUR_WELFARE",
        highlights = listOf("Up to Rs 50k Professional Courses", "No Caste Restriction", "Uses Parent Labour Card")
    ),
    Scheme(
        id = "aicte_swanath",
        name = "AICTE Swanath Scholarship Scheme",
        shortName = "AICTE Swanath (Rs 50k)",
        provider = "AICTE, Govt of India",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "National Scholarship Portal",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Rs 50,000 per annum (up to 4 yrs Degree / 3 yrs Diploma) for orphans, Covid-affected parent-loss students, or martyrs' wards.",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.PU_DIPLOMA),
            maxIncomeLakhs = 8.0,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Must be an Orphan, OR lost either/both parents to Covid-19, OR ward of Armed Forces/CAPF martyred in action",
                "Studying in 1st/2nd/3rd/4th year of AICTE-approved Degree/Diploma",
                "Family income <= Rs 8.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh on NSP under AICTE Swanath.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR (1st, 2nd, 3rd, or 4th year)! Unlike Pragati, AICTE Swanath allows Fresh applications from students already in 2nd, 3rd, or 4th year.",
            missedFirstYearSteps = listOf(
                "Prepare Death Certificate(s) / Martyr Certificate / Orphanage Verification.",
                "Apply as Fresh on scholarships.gov.in for your remaining years of Degree/Diploma."
            ),
            portalTrapWarning = "Ensure you select your exact remaining course duration on NSP.",
            lateralEntryNote = "Eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Death / Martyr / Orphan Verification Certificate",
            "Income Certificate (<= Rs 8 LPA)",
            "AICTE College Bonafide & Marks Cards",
            "NSP OTR ID & Aadhaar"
        ),
        renewalDocuments = listOf(
            "Previous Year Promotion Marks Card",
            "Institute Renewal Verification"
        ),
        stackingGroup = "CENTRAL_NSP_MAIN",
        highlights = listOf("Rs 50,000/yr Fixed", "Eligible in Any Year (1–4)", "Orphans / Covid / Martyrs")
    ),
    Scheme(
        id = "ugc_single_girl_child",
        name = "UGC PG Indira Gandhi Single Girl Child Scholarship",
        shortName = "UGC Single Girl PG",
        provider = "University Grants Commission (UGC), Govt of India",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "National Scholarship Portal",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Rs 36,200 per year for 2 years for single girl child pursuing non-professional Master's (M.Sc, M.A, M.Com) across India.",
        maxAnnualValueRupees = 36200,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.PG_MASTERS),
            maxIncomeLakhs = null,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Only girl child in the family (no brother; twin daughters also eligible)",
                "Age <= 30 years at admission to 1st year full-time regular PG",
                "No family income limit (Note: Distance/professional MBA/MCA excluded)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh on NSP during 1st year of regular PG course.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year PG Fresh Only. Cannot apply fresh in 2nd year PG if missed in 1st year.",
            missedFirstYearSteps = listOf(
                "If in 2nd year PG, check SSP Karnataka Post-Matric or Sitaram Jindal Foundation instead."
            ),
            portalTrapWarning = "Not applicable for professional courses like MBA, MCA, or M.Tech—only non-professional PG (M.Sc/M.A/M.Com).",
            lateralEntryNote = "1st year PG entry only."
        ),
        freshDocuments = listOf(
            "Single Girl Child Affidavit (Rs 50 Stamp Paper attested by SDM/Gazetted Officer)",
            "PG 1st Year Admission Proof & Degree Marks Card",
            "NSP OTR ID & Bank Account"
        ),
        renewalDocuments = listOf(
            "1st Year PG Marks Card (>=55% / Pass)",
            "2nd Year Continuation Certificate"
        ),
        stackingGroup = "CENTRAL_NSP_MAIN",
        highlights = listOf("Rs 36,200/yr x 2 Years", "No Family Income Limit", "All-India Regular PG")
    ),
    Scheme(
        id = "pmss_ex_servicemen",
        name = "Prime Minister's Scholarship Scheme (PMSS — Defence/CAPF)",
        shortName = "PMSS Defence Wards",
        provider = "Kendriya Sainik Board / WARB, Govt of India",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "KSB / NSP Portal",
        portalUrl = "https://ksb.gov.in",
        benefitSummary = "Rs 30,000/yr (Boys) and Rs 36,000/yr (Girls) for wards/widows of Ex-Servicemen, Coast Guard & CAPF personnel.",
        maxAnnualValueRupees = 36000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = null,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Wards/widows of Ex-Servicemen, Indian Coast Guard, CAPF & State Police martyred in terror/naxal attacks",
                "Minimum 60% in MEQ (12th / Diploma / Graduation) for professional degree courses",
                "No family income limit"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh on ksb.gov.in (Defence) or scholarships.gov.in (CAPF) in 1st year.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year Professional Entry Only (except 2nd year Lateral Entry Diploma->B.E.). Regular 2nd-year students who missed 1st year cannot apply fresh.",
            missedFirstYearSteps = listOf(
                "Lateral Entry (DCET) students entering 2nd year B.E. ARE eligible to apply Fresh with Diploma >=60%.",
                "Otherwise check Karnataka Sainik Welfare Board one-time grants."
            ),
            portalTrapWarning = "Must maintain >=50% every semester for renewal; failing a year cancels future renewal.",
            lateralEntryNote = "Eligible in 2nd year via Diploma Lateral Entry."
        ),
        freshDocuments = listOf(
            "Ex-Serviceman / ESM Discharge Book & PPO",
            "12th / Diploma Marks Card (>=60%)",
            "College Bonafide & Fee Receipt",
            "Aadhaar & SBI/PNB Bank Account"
        ),
        renewalDocuments = listOf(
            "Previous Year Marks Card (>=50%)",
            "KSB / NSP Renewal Verification"
        ),
        stackingGroup = "CENTRAL_DEFENCE",
        highlights = listOf("Rs 36k/yr Girls, Rs 30k/yr Boys", "No Income Limit", "Defence & CAPF Wards")
    ),
    Scheme(
        id = "top_class_sc_st",
        name = "Central Top Class Education Scholarship (SC / ST)",
        shortName = "Top Class SC/ST (NSP)",
        provider = "Ministry of Social Justice / Tribal Affairs, GoI",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "National Scholarship Portal",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Full tuition fee (up to Rs 2L/yr private or 100% govt fee) + Rs 3,000/mo living + Rs 45,000 computer + books for IIT/NIT/IIM/NLSIU/AIIMS.",
        maxAnnualValueRupees = 250000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = setOf(StudentCategory.SC, StudentCategory.ST),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 8.0,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Admitted to notified Top Class Institutes (IISc, IIT Dharwad, NITK Surathkal, IIM Bangalore, NLSIU, IIIT-B, etc.)",
                "Family income <= Rs 8.0 LPA (SC) / <= Rs 6.0 LPA (ST)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh on NSP upon admission to a notified Top Class Institute.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year Entry Slots Only (Institute quota limited). If missed in 1st year, apply on SSP Karnataka SC/ST Post-Matric which covers 100% tuition in any year!",
            missedFirstYearSteps = listOf(
                "Karnataka SC/ST students in 2nd year+ should apply as Fresh on ssp.karnataka.gov.in."
            ),
            portalTrapWarning = "Only notified Top Class institutions are listed on NSP—cannot claim both Top Class NSP and SSP Post-Matric.",
            lateralEntryNote = "1st year entry."
        ),
        freshDocuments = listOf(
            "Top Class Institute Admission Order",
            "SC/ST Caste & Income Certificate",
            "Fee Structure & Bank Account",
            "NSP OTR ID"
        ),
        renewalDocuments = listOf(
            "Annual Promotion Marks Card",
            "Institute Renewal Endorsement"
        ),
        stackingGroup = "CENTRAL_NSP_MAIN",
        highlights = listOf("Full Tuition + Laptop + Living", "IISc / NITK / IIT / IIM-B / NLSIU", "Income up to Rs 8 LPA")
    ),
    Scheme(
        id = "lic_golden_jubilee",
        name = "LIC Golden Jubilee Scholarship Scheme",
        shortName = "LIC Golden Jubilee",
        provider = "Life Insurance Corporation (LIC) HFL / Golden Jubilee Foundation",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "LIC India Portal",
        portalUrl = "https://licindia.in/golden-jubilee-foundation",
        benefitSummary = "Rs 20,000/yr (Diploma/General), Rs 30,000/yr (Engg), Rs 40,000/yr (MBBS), plus Special Girl Child Rs 15,000/yr.",
        maxAnnualValueRupees = 40000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 2.5,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Passed Class 12 / II PUC / Diploma with >=60% marks",
                "Annual family income <= Rs 2.5 LPA (up to Rs 4 LPA for single-parent/orphan)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online on licindia.in in 1st year of UG/Diploma.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year Entry Cohort Only. Students in 2nd year+ cannot apply fresh.",
            missedFirstYearSteps = listOf(
                "Apply for Tata Capital Pankh or Sitaram Jindal Foundation if in 2nd year+."
            ),
            portalTrapWarning = "Selected at Divisional Office level across Karnataka—keep correct district/division details.",
            lateralEntryNote = "1st year entry."
        ),
        freshDocuments = listOf(
            "II PUC / Class 12 Marks Card (>=60%)",
            "Family Income Certificate (<= Rs 2.5 LPA)",
            "College Admission Receipt & Aadhaar",
            "Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Annual Marks Card (>=55% professional / >=50% general)"
        ),
        stackingGroup = "PRIVATE_CSR_OPEN",
        highlights = listOf("Up to Rs 40,000/yr", "MBBS / Engg / Degree / Girl Special", "All-India Eligible")
    ),
    Scheme(
        id = "kotak_kanya",
        name = "Kotak Kanya Scholarship",
        shortName = "Kotak Kanya (Rs 1.5L/yr)",
        provider = "Kotak Education Foundation (CSR)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study / Kotak",
        portalUrl = "https://www.buddy4study.com/page/kotak-kanya-scholarship",
        benefitSummary = "Up to Rs 1,50,000 per year until graduation for meritorious girl students in professional UG courses.",
        maxAnnualValueRupees = 150000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 6.0,
            minMarksPercent = 75,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Meritorious girl students across India with >=75% in Class 12 / II PUC",
                "Family income <= Rs 6.0 LPA",
                "Admitted to 1st year Engineering, MBBS, Architecture, Design, or Integrated LLB in NAAC/NIRF accredited institutes"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year on Buddy4Study during August–October window.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year Entry Cohort Only. If in 2nd year+, check SBI Asha, Tata Capital Pankh, or Santoor Scholarship.",
            missedFirstYearSteps = listOf(
                "Explore Tata Capital Pankh or Sitaram Jindal for 2nd/3rd year girls."
            ),
            portalTrapWarning = "Requires virtual interview round after shortlisting.",
            lateralEntryNote = "1st year entry only."
        ),
        freshDocuments = listOf(
            "12th / II PUC Marks Card (>=75%)",
            "Income Certificate (<= Rs 6 LPA)",
            "NIRF/NAAC College Admission Proof & Fee Structure",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Semester Results & Next Year Fee Invoice"
        ),
        stackingGroup = "PRIVATE_CSR_STEM",
        highlights = listOf("Up to Rs 1.5 Lakh/yr", "Girl Students Across India", "Engg / MBBS / Law / Arch")
    ),
    Scheme(
        id = "santoor_women",
        name = "Santoor Scholarship Program (KA Girls)",
        shortName = "Santoor Girls (KA)",
        provider = "Wipro Consumer Care & Wipro Cares",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study / Santoor",
        portalUrl = "https://www.santoorscholarships.com",
        benefitSummary = "Rs 24,000 per annum throughout full UG duration specifically supporting underprivileged girl students in Karnataka.",
        maxAnnualValueRupees = 24000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 3.0,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Girl students from Karnataka (priority for backward districts & govt school alumni)",
                "Passed Class 10 from local govt school & Class 12 from govt school/junior college",
                "Enrolled in full-time graduate program (3–4 years)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year of UG degree via Buddy4Study / Santoor portal.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year UG Entry Only. If in 2nd year+, apply to Sitaram Jindal or HDFC Parivartan ECSS.",
            missedFirstYearSteps = listOf(
                "Check if enrolled in 1st year UG; 2nd year students should apply for HDFC Parivartan or SSP."
            ),
            portalTrapWarning = "Govt school 10th/12th background gets priority during Karnataka verification.",
            lateralEntryNote = "1st year UG entry only."
        ),
        freshDocuments = listOf(
            "10th & II PUC Govt School Marks Cards",
            "College Admission Proof",
            "Karnataka Domicile & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Annual Promotion Marks Card"
        ),
        stackingGroup = "PRIVATE_CSR_KA",
        highlights = listOf("Rs 24,000/yr Full UG", "Karnataka Priority State", "For Underprivileged Girls")
    ),
    Scheme(
        id = "tata_capital_pankh",
        name = "Tata Capital Pankh Scholarship",
        shortName = "Tata Capital Pankh",
        provider = "Tata Capital CSR",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study / Tata Capital",
        portalUrl = "https://www.buddy4study.com/page/the-tata-capital-pankh-scholarship-programme",
        benefitSummary = "Up to 80% of tuition fees (capped at Rs 12,000–Rs 50,000/yr) for Class 11–12, Diploma, and General/Professional UG students.",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 2.5,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Indian students in Class 11–12, Diploma, Polytechnics, or General/Professional UG",
                "Minimum 60% in previous exam & family income <= Rs 2.5 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online on Buddy4Study during the annual application window.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR (Apply Fresh)! Students currently in 2nd, 3rd, or 4th year can apply Fresh with their previous semester marks.",
            missedFirstYearSteps = listOf(
                "Upload previous year passed marks card (>=60%) and current year fee receipt.",
                "Apply Fresh under the UG/Diploma category on Buddy4Study."
            ),
            portalTrapWarning = "Awards 80% of actual tuition paid up to scheme cap—keep official college fee receipts ready.",
            lateralEntryNote = "Eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Previous Year Marks Card (>=60%)",
            "Family Income Certificate (<= Rs 2.5 LPA)",
            "Current Year Fee Receipt & Bonafide",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Re-apply Fresh in subsequent cycle with latest marks card"
        ),
        stackingGroup = "PRIVATE_CSR_OPEN",
        highlights = listOf("Up to Rs 50,000/yr", "Open to 2nd/3rd/4th Year", "Covers PUC, Diploma & UG")
    ),
    Scheme(
        id = "loreal_women_science",
        name = "L'Oreal India For Young Women In Science",
        shortName = "L'Oreal Women Science",
        provider = "L'Oreal India CSR",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "L'Oreal / Buddy4Study",
        portalUrl = "https://www.foryoungwomeninscience.com",
        benefitSummary = "Up to Rs 2,50,000 over course duration (Rs 62,500/yr) for girl students pursuing pure sciences, medical, engineering, or biotech.",
        maxAnnualValueRupees = 62500,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 6.0,
            minMarksPercent = 85,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Girls who scored >=85% in Class 12 Science (PCM / PCB / PCMB)",
                "Family income <= Rs 6.0 LPA",
                "Pursuing UG in Science, Engg, Medical, Biotech, Pharmacy, or Agriculture"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year immediately after Class 12 / II PUC admission.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year Science Entry Cohort Only. If already in 2nd year+, apply to Tata Capital Pankh or Sitaram Jindal.",
            missedFirstYearSteps = listOf(
                "If in 2nd year+, pivot to Sitaram Jindal or Tata Capital Pankh."
            ),
            portalTrapWarning = "Only Science stream (PCM/PCB) graduates entering 1st year qualify.",
            lateralEntryNote = "1st year entry only."
        ),
        freshDocuments = listOf(
            "12th Science Marks Card (>=85%)",
            "Income Certificate (<= Rs 6 LPA)",
            "1st Year College Admission & Fee Receipt",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Annual Transcript & Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR_STEM",
        highlights = listOf("Up to Rs 2.5 Lakhs Total", "Pure Science, Engg & MBBS", "Girls >=85% in 12th")
    ),
    Scheme(
        id = "ongc_scholarship",
        name = "ONGC Scholarship for Meritorious Students",
        shortName = "ONGC (Rs 48,000/yr)",
        provider = "Oil and Natural Gas Corporation (ONGC Foundation)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "ONGC Scholar",
        portalUrl = "https://ongcscholar.org",
        benefitSummary = "Rs 48,000 per annum (Rs 4,000/month) for Engineering, MBBS, MBA, and Master's in Geology/Geophysics (50% reserved for girls).",
        maxAnnualValueRupees = 48000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = setOf(StudentCategory.SC, StudentCategory.ST, StudentCategory.OBC_CAT1, StudentCategory.OBC_2A_3A_3B, StudentCategory.GM, StudentCategory.EBC_EWS),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 2.0,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Separate dedicated slots for SC/ST (income <= Rs 4.5 LPA) and OBC/General-EWS (income <= Rs 2.0 LPA)",
                "Minimum 60% in 12th (UG) or Graduation (PG); 50% reserved for girls"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on ongcscholar.org in 1st year of Engineering/MBBS/MBA/M.Sc.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year Entry Cohort Only. Applications are restricted to 1st year students of the course.",
            missedFirstYearSteps = listOf(
                "If in 2nd year+, check Sitaram Jindal or HDFC Parivartan."
            ),
            portalTrapWarning = "Upload separate Caste & Income certificates matching your exact ONGC category zone (South Zone covers Karnataka!).",
            lateralEntryNote = "1st year entry only."
        ),
        freshDocuments = listOf(
            "12th / Degree Marks Card (>=60%)",
            "Caste & Income Certificate (<= Rs 2L Gen/OBC; <= Rs 4.5L SC/ST)",
            "College Admission Proof & PAN/Aadhaar",
            "Bank Mandate Form"
        ),
        renewalDocuments = listOf(
            "Annual Marks Card (>=60% / 6.0 CGPA)"
        ),
        stackingGroup = "PRIVATE_CSR_STEM",
        highlights = listOf("Rs 48,000/yr Fixed", "50% Reserved for Girls", "Dedicated South Zone Quota")
    ),
    Scheme(
        id = "sbi_asha_scholarship",
        name = "SBIF Asha Scholarship Program",
        shortName = "SBI Asha Scholarship",
        provider = "SBI Foundation",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "SBI Asha Official / Buddy4Study",
        portalUrl = "https://www.sbiashascholarship.co.in",
        benefitSummary = "Rs 15,000 (School) up to Rs 50,000 (UG), Rs 70,000 (PG), and Rs 2L–7.5L (IIT/IIM) for meritorious low-income students.",
        maxAnnualValueRupees = 70000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 6.0,
            minMarksPercent = 75,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Minimum 75% marks in previous academic year",
                "Family income <= Rs 3.0 LPA (School) or <= Rs 6.0 LPA (UG/PG/IIT/IIM)",
                "50% slots reserved for female applicants & priority for SC/ST"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online on Buddy4Study during SBIF Asha window.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR (Apply Fresh)! Any UG/PG student in 1st, 2nd, 3rd, or 4th year with >=75% in the previous academic year can apply Fresh.",
            missedFirstYearSteps = listOf(
                "Ensure previous academic year score is >=75%.",
                "Upload current year admission/fee receipt and income certificate (<= Rs 6 LPA)."
            ),
            portalTrapWarning = "Keep both family income proof and previous year's official marksheet clear and legible.",
            lateralEntryNote = "Eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Previous Year Marks Card (>=75%)",
            "Family Income Certificate (<= Rs 6 LPA)",
            "Current Year Fee Receipt & Admission Proof",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Re-apply in annual cycle with updated >=75% marks card"
        ),
        stackingGroup = "PRIVATE_CSR_OPEN",
        highlights = listOf("Up to Rs 70k–7.5L/yr", "Open to 2nd/3rd/4th Year", "50% Reserved for Girls")
    ),
    Scheme(
        id = "colgate_keep_india_smiling",
        name = "Colgate Keep India Smiling Foundational Scholarship",
        shortName = "Colgate Keep India Smiling",
        provider = "Colgate-Palmolive (India) Ltd",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study / Colgate",
        portalUrl = "https://www.buddy4study.com/page/keep-india-smiling-foundational-scholarship-programme",
        benefitSummary = "Rs 20,000 to Rs 50,000/yr (up to 3–4 yrs) for Class 11, Graduation, BDS (Dental), and Vocational students.",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.UG_ENGINEERING),
            maxIncomeLakhs = 5.0,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Special dedicated category for BDS (Dental) students in any year!",
                "Family income <= Rs 5.0 LPA & >=60% in previous board/semester"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online on Buddy4Study during annual Colgate cycle.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR (especially BDS & UG students)! You can apply Fresh in 2nd or 3rd year.",
            missedFirstYearSteps = listOf(
                "Select your current UG/BDS year on Buddy4Study.",
                "Upload previous year marks card (>=60%) and income <= Rs 5 LPA."
            ),
            portalTrapWarning = "BDS category has dedicated funding—do not apply under general UG if studying Dental.",
            lateralEntryNote = "Eligible in any year."
        ),
        freshDocuments = listOf(
            "Previous Exam Marks Card (>=60%)",
            "Income Certificate (<= Rs 5 LPA)",
            "College Admission & Fee Receipt",
            "Aadhaar & Bank Details"
        ),
        renewalDocuments = listOf(
            "Annual Promotion Marks Card & Mentorship Check-in"
        ),
        stackingGroup = "PRIVATE_CSR_OPEN",
        highlights = listOf("Special BDS Dental Track", "Eligible in 2nd/3rd Year", "Up to Rs 50,000/yr")
    ),
    Scheme(
        id = "azim_premji_ka",
        name = "Azim Premji Foundation Scholarship (Karnataka Girls)",
        shortName = "Azim Premji KA Girls",
        provider = "Azim Premji Foundation",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Azim Premji Foundation",
        portalUrl = "https://azimpremjifoundation.org/what-we-do/education/azim-premji-scholarship",
        benefitSummary = "Rs 30,000 per year for full course duration for girls from govt schools entering 1st year UG/Diploma in Karnataka.",
        maxAnnualValueRupees = 30000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = null,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Girls who passed both Class 10 & Class 12 from a Government school/college in Karnataka",
                "Admitted to 1st year of a bona fide UG degree or Diploma (2–5 yrs)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online on Azim Premji Foundation portal in 1st year of UG/Diploma.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year UG/Diploma Entry Only. Must apply when entering 1st year after Class 12.",
            missedFirstYearSteps = listOf(
                "If in 2nd year+, apply for Tata Capital Pankh or Sitaram Jindal."
            ),
            portalTrapWarning = "Both Class 10 AND Class 12 must be from Government schools/PU colleges (not private schools).",
            lateralEntryNote = "1st year entry only."
        ),
        freshDocuments = listOf(
            "Govt School 10th & II PUC Marks Cards",
            "1st Year College Admission & Bonafide",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Annual Promotion Proof"
        ),
        stackingGroup = "PRIVATE_CSR_KA",
        highlights = listOf("Rs 30,000/yr Direct DBT", "Karnataka Govt School Girls", "No Income Limit")
    ),
    Scheme(
        id = "jn_tata_endowment",
        name = "J.N. Tata Endowment Loan Scholarship (Abroad)",
        shortName = "J.N. Tata Endowment",
        provider = "Tata Trusts",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "J.N. Tata Endowment",
        portalUrl = "https://jntataendowment.org",
        benefitSummary = "Rs 1 Lakh to Rs 10 Lakhs low-interest loan scholarship (2% simple interest) + potential Gift Scholarship up to Rs 7.5L for foreign PG/PhD.",
        maxAnnualValueRupees = 1000000,
        isLoan = true,
        interestRateLabel = "2% Simple Interest (Gift Award Possible)",
        collateralInfo = "1 Guarantor (no property collateral required)",
        repaymentInfo = "Repayment in equal installments from 3rd to 7th year after disbursement.",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.ABROAD, EducationLevel.PG_MASTERS, EducationLevel.PHD_MPHIL),
            maxIncomeLakhs = null,
            minMarksPercent = 60,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Indian graduates (aged <=45) applying/admitted for full-time PG, PhD, or Postdoc abroad",
                "Minimum 60% average in UG/PG studies",
                "Also open to students already in 1st year abroad going into 2nd year!"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply January–March on jntataendowment.org even before final university offer.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN 2ND YEAR ABROAD TOO! Students already in Year 1 of Masters/PhD abroad (with >=1 full year remaining) can apply Fresh.",
            missedFirstYearSteps = listOf(
                "Ensure at least 1 full academic year remains in your overseas program.",
                "Submit current overseas transcript, LORs, and Statement of Purpose."
            ),
            portalTrapWarning = "Strict January–March annual deadline + mandatory online test & subject-expert interview.",
            lateralEntryNote = "Abroad PG/PhD only."
        ),
        freshDocuments = listOf(
            "UG/PG Transcripts (>=60%)",
            "Foreign University Admission / Enrollment Proof",
            "Statement of Purpose & 1 Letter of Recommendation",
            "Passport & Guarantor Income Proof"
        ),
        renewalDocuments = listOf(
            "One-time loan award (travel & gift grants assessed post-completion)"
        ),
        stackingGroup = "PRIVATE_ABROAD_LOAN",
        highlights = listOf("Up to Rs 10L @ 2% Interest", "Possible Gift Grant Conversion", "Open to 2nd Yr Abroad")
    ),
    Scheme(
        id = "aditya_birla_scholar",
        name = "Aditya Birla Scholarship (IIM / IIT / NLSIU / BITS)",
        shortName = "Aditya Birla Premier",
        provider = "Aditya Birla Group",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Aditya Birla Scholars",
        portalUrl = "https://www.adityabirlascholars.net",
        benefitSummary = "Rs 1,80,000/yr (Law/Engg) to Rs 3,00,000/yr (Management) for top students at IIM-B, IITs, BITS, and NLSIU Bengaluru.",
        maxAnnualValueRupees = 300000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = null,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Exclusively for Top-20 entrance rankers entering partner institutes (includes IIM Bangalore, NLSIU Bengaluru, IITs, BITS)",
                "No family income cap — purely merit & leadership interview"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Dean nominates top entrance rankers in 1st year for essay & panel interview.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year Institute Nomination Only.",
            missedFirstYearSteps = listOf(
                "If in 2nd year+ at an IIT/IIM/NLSIU, check SBI Asha IIT/IIM track or PM-Vidyalaxmi."
            ),
            portalTrapWarning = "Only candidates shortlisted via their Institute Dean's Office can apply.",
            lateralEntryNote = "1st year entry only."
        ),
        freshDocuments = listOf(
            "Institute Dean Nomination",
            "CAT / JEE / CLAT / BITSAT Rank Proof",
            "Leadership & Extracurricular Essays"
        ),
        renewalDocuments = listOf(
            "Annual Top 25% Batch Standing Assessment"
        ),
        stackingGroup = "PRIVATE_CSR_PREMIER",
        highlights = listOf("Up to Rs 3 Lakhs/yr", "Includes IIM-B & NLSIU BLR", "No Income Limit")
    )
)
