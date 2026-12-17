package com.example.data

import com.example.model.*

internal val stateAndCentralSchemes: List<Scheme> = listOf(
    Scheme(
        id = "ssp_sc_st",
        name = "SSP Post-Matric Scholarship (SC / ST)",
        shortName = "SSP SC/ST Post-Matric",
        provider = "Social Welfare & Tribal Welfare Depts, Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "SSP Karnataka",
        portalUrl = "https://ssp.karnataka.gov.in",
        benefitSummary = "100% tuition fee reimbursement, hostel fee, and monthly maintenance allowance across degree/diploma courses.",
        maxAnnualValueRupees = 95000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = setOf(StudentCategory.SC, StudentCategory.ST),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL,
                EducationLevel.PG_MASTERS, EducationLevel.PHD_MPHIL
            ),
            maxIncomeLakhs = 2.5,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Permanent Karnataka domicile required",
                "Aadhaar-seeded NPCI bank account mandatory",
                "Valid RD-numbered Caste & Income Certificate from NadaKacheri"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh Applicant on SSP with 10th/12th marks, SATS ID, and KEA/College admission details.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "Apply as FRESH Applicant on SSP in your 2nd/3rd year. Because you did not get an SSP ID for this course in 1st year, SSP treats your first-ever submission as Fresh; next year becomes Renewal.",
            missedFirstYearSteps = listOf(
                "Create or log into your SSP student account using Aadhaar e-KYC.",
                "Select 'Apply for Post-Matric Scholarship' as a Fresh application for your current year of study.",
                "Enter your current college Bonafide/Study Certificate and 1st-year marks card (University Reg No. e-Attestation).",
                "Verify RD Number for Caste & Income Certificate and confirm NPCI Aadhaar bank seeding."
            ),
            portalTrapWarning = "If you previously applied in 1st year (even if rejected for missing e-Attestation), check SSP Student Login before creating a duplicate ID—SSP locks one profile per Aadhaar.",
            lateralEntryNote = "Diploma lateral-entry students entering 2nd year B.E. apply as Fresh on SSP for the B.E. course."
        ),
        freshDocuments = listOf(
            "Student Aadhaar Card (e-KYC enabled)",
            "SATS ID or College Registration Number",
            "SSLC / 10th & II PUC Marks Cards",
            "Caste & Income Certificate (Valid RD Number <= 2.5 LPA)",
            "KEA CET / NEET Allotment Order or College Fee Receipt",
            "Aadhaar-Seeded (NPCI Mapped) Bank Passbook",
            "College Hostel / Bonafide e-Attestation Certificate"
        ),
        renewalDocuments = listOf(
            "Previous Year SSP Application ID",
            "Previous Semester / Year Passed Marks Card",
            "Current Academic Year Fee Paid Receipt & Study Certificate",
            "Updated e-Attestation by College Nodal Officer",
            "Income Certificate RD Number (if expired)"
        ),
        stackingGroup = "KA_STATE_POSTMATRIC",
        highlights = listOf("100% Tuition Reimbursement", "Hostel + Maintenance DBT", "Applies across all degrees")
    ),
    Scheme(
        id = "ssp_obc_bcwd",
        name = "SSP Post-Matric Scholarship (OBC Welfare)",
        shortName = "SSP OBC Post-Matric",
        provider = "Backward Classes Welfare Dept (BCWD), Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "SSP Karnataka",
        portalUrl = "https://ssp.karnataka.gov.in",
        benefitSummary = "Tuition & course fee concessions plus monthly maintenance allowance for Cat-1, 2A, 3A, 3B students.",
        maxAnnualValueRupees = 45000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = setOf(StudentCategory.OBC_CAT1, StudentCategory.OBC_2A_3A_3B),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL,
                EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 1.0,
            cat1IncomeLakhs = 2.5,
            minMarksPercent = 50,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED),
            extraConditions = listOf(
                "Category-1 income cap <= Rs 2.5 LPA; Cat-2A/3A/3B cap <= Rs 1.0 LPA",
                "Minimum 50% (Cat-1) or 60% (Others) in previous qualifying exam",
                "Excludes private/management quota seats"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh on SSP once college completes e-Attestation of admission and fee structure.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "Apply as FRESH Applicant on SSP for your current academic year. You do NOT lose eligibility for 2nd/3rd year just because you skipped 1st year, provided you passed the previous exam with 50%/60%+.",
            missedFirstYearSteps = listOf(
                "Confirm your seat is Govt/KEA or Aided (management quota seats are excluded).",
                "Obtain a fresh Income & Caste RD certificate within the Rs 1.0L (or Rs 2.5L Cat-1) limit.",
                "Submit Fresh SSP application entering your 1st-year university marks and get College Nodal e-Attestation."
            ),
            portalTrapWarning = "Cat-2A/3A/3B students often get rejected because their RD Income Certificate exceeds Rs 1.0 LPA or their college marks their seat as Management Quota in SSP.",
            lateralEntryNote = "Diploma-to-Engineering lateral entry students in Govt/Aided seats apply as Fresh."
        ),
        freshDocuments = listOf(
            "Aadhaar Card & Mobile OTP",
            "OBC Caste & Income Certificate (RD Number)",
            "Previous Qualifying Exam Marks Card (50% Cat-1 / 60% Others)",
            "KEA CET Admission Order (Govt / Aided Seat Proof)",
            "College Fee Receipt & e-Attestation ID",
            "NPCI Aadhaar-Seeded Bank Account"
        ),
        renewalDocuments = listOf(
            "Existing SSP Student Login ID",
            "Previous Year Pass Marks Card (>=50%/60%)",
            "Current Year Fee Receipt & College e-Attestation",
            "Renewed Income Certificate RD Number (if 5-year validity lapsed)"
        ),
        stackingGroup = "KA_STATE_POSTMATRIC",
        highlights = listOf("Fee Concession + Allowance", "Cat-1 up to Rs 2.5 LPA", "Excludes Management Seats")
    ),
    Scheme(
        id = "vidyasiri_vfas",
        name = "Vidyasiri Food & Accommodation Scheme (VFAS)",
        shortName = "Vidyasiri (Rs 15,000/yr)",
        provider = "BCWD & Minorities Dept, Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "SSP Karnataka",
        portalUrl = "https://ssp.karnataka.gov.in",
        benefitSummary = "Monthly stipend of Rs 1,500 for 10 months (Rs 15,000 per academic year) via DBT for non-hostel students.",
        maxAnnualValueRupees = 15000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = setOf(
                StudentCategory.OBC_CAT1, StudentCategory.OBC_2A_3A_3B,
                StudentCategory.GM, StudentCategory.EBC_EWS
            ),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL,
                EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 2.5,
            minMarksPercent = 50,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Must NOT be residing in a government-funded hostel",
                "Minimum 75% college attendance mandatory",
                "Permanent Karnataka resident living >= 5 km from college (or rented PG/room)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply inside SSP under 'Vidyasiri / Food & Accommodation' along with rental agreement or distance proof.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "Apply as FRESH Applicant in SSP for Vidyasiri in your 2nd/3rd year. Missing 1st year does NOT block you from getting Rs 15,000/year in remaining years.",
            missedFirstYearSteps = listOf(
                "Ensure you are NOT enrolled in any Govt BCM/Minority hostel.",
                "Gather PG/Room Rent Receipt or Rural Bus Pass / Distance Affidavit.",
                "Select Fresh Vidyasiri option inside SSP Post-Matric portal and complete college attendance e-Attestation (>=75%)."
            ),
            portalTrapWarning = "If your college records show you stayed in a Govt hostel even briefly, or attendance drops below 75%, DBT halts automatically.",
            lateralEntryNote = "Fully eligible from 2nd year lateral entry as Fresh."
        ),
        freshDocuments = listOf(
            "Aadhaar Card & SSP ID",
            "OBC / Minority Caste & Income Certificate (RD No.)",
            "Non-Govt Hostel Declaration / PG Rent Receipt / Distance Proof",
            "Previous Year Marks Card",
            "College Attendance Certificate (>=75%)",
            "NPCI Seeded Bank Account"
        ),
        renewalDocuments = listOf(
            "Prior Year SSP Application ID",
            "Current Year 75% Attendance Verification by Principal",
            "Current Year PG/Residence Proof & Marks Card"
        ),
        stackingGroup = "KA_STATE_HOSTEL_STIPEND",
        highlights = listOf("Rs 1,500 x 10 Months DBT", "For OBC & Minority Students", "Min 75% Attendance Required")
    ),
    Scheme(
        id = "kittur_rani_chennamma",
        name = "Kittur Rani Chennamma Puraskar",
        shortName = "Kittur Rani Chennamma",
        provider = "Dept of Collegiate & Technical Education, Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "Seva One / SSP",
        portalUrl = "https://sevaone.karnataka.gov.in",
        benefitSummary = "Full reimbursement of CET / KEA admission & tuition fees for meritorious BPL girl students.",
        maxAnnualValueRupees = 110000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 2.5,
            minMarksPercent = 80,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET),
            extraConditions = listOf(
                "Must be a girl student from a BPL family",
                "Scored >= 80% in II PUC from a Govt or Aided PU college",
                "Top 10 girl students selected per district via merit list"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply immediately after KEA CET/NEET 1st-year admission based on II PUC district merit list.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st-Year Entry Award Only. Selection happens strictly after II PUC board results when entering 1st year via KEA. If you missed 1st year, apply for Pragati, Santoor, or SSP instead.",
            missedFirstYearSteps = listOf(
                "If you are already in 2nd year+, you cannot apply fresh for Kittur Rani Chennamma.",
                "Pivot to SSP Post-Matric, FFE, or Sitaram Jindal Foundation (which accept 2nd year girls)."
            ),
            portalTrapWarning = "Only II PUC students from Govt/Aided PU colleges (not private unaided PU colleges) qualify for the district top-10 list.",
            lateralEntryNote = "Not applicable for Diploma lateral entry (II PUC merit required)."
        ),
        freshDocuments = listOf(
            "II PUC Marks Card (>=80% from Govt/Aided College)",
            "Valid BPL Ration Card",
            "KEA CET / NEET Admission Order & Fee Receipt",
            "Aadhaar Card & Bank Passbook",
            "Karnataka Domicile / Study Certificate (7 years)"
        ),
        renewalDocuments = listOf(
            "Previous Year Promotion Marks Card",
            "Continuation Bonafide & Current Year KEA Fee Receipt"
        ),
        stackingGroup = "KA_MERIT_GIRL",
        highlights = listOf("100% KEA Tuition Fee Waiver", "Top 10 BPL Girls / District", "Govt/Aided II PUC >=80%")
    ),
    Scheme(
        id = "ka_minority_overseas",
        name = "National Overseas Scholarship for Minorities (KA)",
        shortName = "KA Minority Overseas",
        provider = "Directorate of Minorities, Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "Minorities Dept KA",
        portalUrl = "https://dom.karnataka.gov.in",
        benefitSummary = "Up to Rs 20 Lakhs over 2 years (income < Rs 6 LPA) or Rs 15 Lakhs (income < Rs 10 LPA) for QS Top 500 universities.",
        maxAnnualValueRupees = 1000000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            minorityOnly = true,
            allowedLevels = setOf(EducationLevel.ABROAD, EducationLevel.PG_MASTERS, EducationLevel.PHD_MPHIL),
            maxIncomeLakhs = 10.0,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.PRIVATE_MERIT, SeatType.AIDED, SeatType.MANAGEMENT),
            extraConditions = listOf(
                "Unconditional Offer Letter from QS Top 500 global university",
                "Age below 38 years; Karnataka permanent resident >= 7 years",
                "Covers tuition & living expenses abroad"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply before departure or during 1st semester abroad with confirmed QS Top 500 admission & visa.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "Can apply as FRESH in 2nd year of Masters/PhD abroad if you haven't availed it earlier—funding covers remaining eligible semesters up to cap.",
            missedFirstYearSteps = listOf(
                "Obtain official transcript of completed foreign semesters and current enrollment letter.",
                "Verify university rank in current QS Top 500 list.",
                "Submit Fresh application on Directorate of Minorities portal during notification window."
            ),
            portalTrapWarning = "Ensure family income RD certificate includes all earning members; post-arrival applications may require notarized fee receipts.",
            lateralEntryNote = "Applicable for direct PhD or Masters abroad."
        ),
        freshDocuments = listOf(
            "Karnataka Domicile (7+ Years Study Certificate)",
            "Minority Caste & Income Certificate (RD No. < Rs 6L / 10L)",
            "QS Top 500 University Unconditional Offer Letter",
            "Passport, Visa & Flight/Fee Estimate",
            "Degree Marks Cards (>=60%) & IELTS/GRE Score"
        ),
        renewalDocuments = listOf(
            "Foreign University Semester Progress Report",
            "Tuition Fee Invoice & Continuation Certificate"
        ),
        stackingGroup = "KA_OVERSEAS",
        highlights = listOf("Up to Rs 20 Lakhs Grant", "QS Top 500 Universities", "Tuition + Living Abroad")
    ),
    Scheme(
        id = "prabhuddha_overseas",
        name = "Prabhuddha Overseas Scholarship (SC / ST)",
        shortName = "Prabhuddha Overseas",
        provider = "Social Welfare Department, Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "Social Welfare KA",
        portalUrl = "https://swdservices.karnataka.gov.in",
        benefitSummary = "100% financial assistance covering tuition, airfare, and living costs at top accredited foreign universities.",
        maxAnnualValueRupees = 1500000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = setOf(StudentCategory.SC, StudentCategory.ST),
            allowedLevels = setOf(EducationLevel.ABROAD, EducationLevel.PG_MASTERS, EducationLevel.PHD_MPHIL),
            maxIncomeLakhs = 8.0,
            minMarksPercent = 55,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT, SeatType.MANAGEMENT),
            extraConditions = listOf(
                "SC/ST students aged 21–25 years (UG/PG/PhD abroad)",
                "Min 80% (12th for UG) or 55% (Degree for PG) + GRE/TOEFL/IELTS"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply prior to joining or in 1st year of foreign degree via Social Welfare portal.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "Apply as FRESH for remaining academic duration if within age limit (21–25 yrs) and university meets QS/THE accreditation.",
            missedFirstYearSteps = listOf(
                "Keep University Enrollment Letter, Fee Demand, and Visa ready.",
                "Verify family income <= Rs 8 LPA (100% support) or up to Rs 15 LPA (partial slab)."
            ),
            portalTrapWarning = "Strict age window (21–25 years for UG/PG) and mandatory GRE/IELTS score verification.",
            lateralEntryNote = "Not applicable."
        ),
        freshDocuments = listOf(
            "SC/ST Caste & Income Certificate (RD No.)",
            "Karnataka Residence Certificate",
            "Foreign University Admission Offer (Top Accredited)",
            "GRE / TOEFL / IELTS Score Card",
            "Passport, Visa & Fee Structure"
        ),
        renewalDocuments = listOf(
            "Foreign Semester Transcript",
            "Official Enrollment & Tuition Continuation Receipt"
        ),
        stackingGroup = "KA_OVERSEAS",
        highlights = listOf("100% Tuition + Flight + Living", "For SC/ST Karnataka Students", "Top Global Universities")
    ),
    Scheme(
        id = "ka_sslc_puc_incentive",
        name = "Incentive for SSLC & 2nd PUC Minority Students",
        shortName = "KA Minority Merit Cash",
        provider = "Directorate of Minorities, Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "Minorities Dept KA",
        portalUrl = "https://dom.karnataka.gov.in",
        benefitSummary = "One-time cash incentive via DBT: Rs 10,000 (SSLC) and Rs 20,000 (2nd PUC) for top 1,000 scoring >=85%.",
        maxAnnualValueRupees = 20000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            minorityOnly = true,
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 6.0,
            minMarksPercent = 85,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Top 1,000 SSLC and Top 1,000 2nd PUC minority students",
                "Minimum 85% in Karnataka SSLC / 2nd PUC Board Exams"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "One-time application in the same academic year immediately after SSLC or 2nd PUC board results.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "One-time Board Exam Merit Award. Must apply in the specific year you passed SSLC or 2nd PUC; cannot claim retroactively in 2nd/3rd year of degree.",
            missedFirstYearSteps = listOf(
                "Check if Directorate of Minorities extended the current-year merit window.",
                "Otherwise apply for Vidyasiri or Arivu Education Loan for degree funding."
            ),
            portalTrapWarning = "One-time DBT award only—there is no renewal cycle.",
            lateralEntryNote = "Applies to SSLC/PUC board toppers only."
        ),
        freshDocuments = listOf(
            "SSLC / 2nd PUC Board Marks Card (>=85%)",
            "Minority Certificate & Income Certificate (RD No.)",
            "Aadhaar Card & NPCI Bank Account"
        ),
        renewalDocuments = listOf("One-time award (no renewal required)"),
        stackingGroup = "KA_ONETIME_INCENTIVE",
        highlights = listOf("Rs 10k SSLC / Rs 20k 2nd PUC", "Direct Bank Transfer", "Top 1,000 Minority Scorers")
    ),
    Scheme(
        id = "ka_mphil_phd_fellowship",
        name = "MPhil & PhD Fellowship for Minorities / BC",
        shortName = "KA PhD / MPhil Fellowship",
        provider = "Minorities Welfare & BCWD, Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "SSP / ePASS",
        portalUrl = "https://ssp.karnataka.gov.in",
        benefitSummary = "Monthly stipend of Rs 10,000/month (PhD) and Rs 8,000/month (MPhil) for up to 3 years.",
        maxAnnualValueRupees = 120000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = setOf(StudentCategory.OBC_CAT1, StudentCategory.OBC_2A_3A_3B, StudentCategory.GM),
            allowedLevels = setOf(EducationLevel.PHD_MPHIL),
            maxIncomeLakhs = 8.0,
            cat1IncomeLakhs = 4.5,
            minMarksPercent = 55,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Full-time PhD/MPhil scholars in science, humanities, or engineering",
                "Income <= Rs 8 LPA (Minority) or <= Rs 4.5 LPA (Cat-1)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh upon full-time PhD/MPhil registration approval from Karnataka University.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "Apply as FRESH if you missed 1st year of PhD (within max 3-year tenure cap, provided you are not drawing UGC JRF/other full fellowship).",
            missedFirstYearSteps = listOf(
                "Obtain Guide & Registrar Full-Time Research Continuation Certificate.",
                "Submit Progress Report and apply Fresh on SSP/Minorities Fellowship portal."
            ),
            portalTrapWarning = "Part-time PhD scholars and students receiving UGC-NET/CSIR JRF are disqualified.",
            lateralEntryNote = "PhD scholars only."
        ),
        freshDocuments = listOf(
            "University PhD/MPhil Registration Letter",
            "Research Synopsis & Guide Forwarding Letter",
            "PG Marks Card & Caste/Income RD Certificate",
            "Non-Employment & No-Other-Fellowship Affidavit"
        ),
        renewalDocuments = listOf(
            "6-Monthly Research Progress Report signed by Guide",
            "University Continuation Certificate"
        ),
        stackingGroup = "KA_RESEARCH_FELLOWSHIP",
        highlights = listOf("Rs 10,000/mo PhD Stipend", "Up to 3 Years Support", "Science, Humanities, Engg")
    ),
    Scheme(
        id = "raitha_vidya_nidhi",
        name = "Raitha Vidya Nidhi (Farmer Children Scholarship)",
        shortName = "Raitha Vidya Nidhi",
        provider = "Dept of Agriculture & SSP, Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "SSP Karnataka",
        portalUrl = "https://ssp.karnataka.gov.in",
        benefitSummary = "Annual DBT of Rs 2,500 to Rs 11,000 for children of Karnataka farmers pursuing PUC, Diploma, Degree, PG, or MBBS/BE.",
        maxAnnualValueRupees = 11000,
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
                "Parent must have a valid FRUITS Farmer ID (FID) in Karnataka",
                "Open to ALL castes/categories regardless of income"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Link parent's FRUITS Farmer ID inside SSP Student Login.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "Apply as FRESH on SSP anytime in 2nd/3rd/4th year by linking your parent's FRUITS ID. Auto-renews in subsequent years once linked!",
            missedFirstYearSteps = listOf(
                "Get parent's 11-digit FRUITS ID (from Raitha Samparka Kendra).",
                "Log in to SSP and link FRUITS ID under Raitha Vidya Nidhi."
            ),
            portalTrapWarning = "Ensure student's Aadhaar is linked as a family member inside parent's FRUITS / Kutumba ID.",
            lateralEntryNote = "Eligible in all years including lateral entry."
        ),
        freshDocuments = listOf(
            "Parent FRUITS Farmer ID (FID)",
            "Student Aadhaar & Kutumba Family ID",
            "College SATS / Registration ID",
            "NPCI Seeded Bank Account"
        ),
        renewalDocuments = listOf(
            "Auto-fetched via SSP once promoted to next academic year"
        ),
        stackingGroup = "KA_FARMER_ADDON",
        highlights = listOf("No Income Limit", "All Categories Eligible", "Requires Parent FRUITS ID")
    ),
    Scheme(
        id = "csss_nsp",
        name = "Central Sector Scheme for College & University Students (CSSS)",
        shortName = "PM-USP CSSS (NSP)",
        provider = "Ministry of Education, Govt of India",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "National Scholarship Portal",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Rs 12,000/year at UG level for 3 years and Rs 20,000/year at PG level (50% reserved for girls).",
        maxAnnualValueRupees = 20000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 4.5,
            minMarksPercent = 80,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Must be in Top 20th percentile of Karnataka II PUC / 12th Board Exam",
                "Family income <= Rs 4.5 LPA",
                "Regular full-time degree courses (not diploma/correspondence)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh on NSP using OTR ID in the 1st year immediately after 12th/II PUC.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "STRICTLY 1ST YEAR FRESH ONLY. Under NSP CSSS rules, if you missed applying as Fresh in 1st year, you CANNOT apply in 2nd or 3rd year (Renewal is only for students who received CSSS in 1st year).",
            missedFirstYearSteps = listOf(
                "Do not waste your single NSP slot on CSSS if you are already in 2nd year without prior sanction.",
                "Instead apply for SSP Karnataka, Sitaram Jindal Foundation, or HDFC Parivartan ECSS which accept 2nd/3rd year students."
            ),
            portalTrapWarning = "NSP allows only ONE central scheme per student; applying for an ineligible 2nd-year Fresh blocks other NSP schemes.",
            lateralEntryNote = "Diploma holders entering 2nd year B.E. are NOT eligible (requires 12th/II PUC top 20th percentile)."
        ),
        freshDocuments = listOf(
            "NSP One-Time Registration (OTR) ID",
            "II PUC / Class 12 Board Marks Card (Top 20th Percentile)",
            "Family Income Certificate (<= Rs 4.5 LPA)",
            "College Bonafide Certificate & Fee Receipt",
            "Aadhaar Card & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "NSP Renewal ID",
            "Previous Year Marks Card (>=50% & 75% attendance)",
            "Current Year Bonafide Certificate"
        ),
        stackingGroup = "CENTRAL_NSP_MAIN",
        highlights = listOf("Rs 12k/yr UG, Rs 20k/yr PG", "50% Reserved for Girls", "Top 20th Percentile 12th")
    ),
    Scheme(
        id = "aicte_pragati",
        name = "AICTE Pragati Scholarship for Girls",
        shortName = "AICTE Pragati (Rs 50k)",
        provider = "AICTE, Govt of India",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "National Scholarship Portal",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Rs 50,000 per annum towards tuition fees, computer purchase, and books (up to 4 yrs Degree / 3 yrs Diploma).",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.PU_DIPLOMA),
            maxIncomeLakhs = 8.0,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Girl students admitted to 1st year Degree/Diploma (or 2nd year via Lateral Entry only) in AICTE-approved institution",
                "Max 2 girl children per family",
                "Family income <= Rs 8.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh on NSP in 1st year B.E./B.Tech/Diploma (or 2nd year ONLY if admitted via Diploma Lateral Entry).",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year (or Lateral-Entry 2nd Year) Fresh ONLY. Regular B.E. students who missed applying in 1st year CANNOT apply in 2nd year.",
            missedFirstYearSteps = listOf(
                "Exception: If you joined 2nd year B.E. directly via Diploma Lateral Entry (DCET), you ARE eligible to apply as Fresh!",
                "Otherwise, check Infosys STEM Stars, Santoor Women's, or SSP Karnataka."
            ),
            portalTrapWarning = "Do not apply as Renewal unless you were actually awarded Pragati in your 1st year.",
            lateralEntryNote = "YES — Diploma Lateral Entry (DCET) students joining 2nd year B.E. ARE eligible to apply as Fresh!"
        ),
        freshDocuments = listOf(
            "NSP OTR ID & Aadhaar",
            "10th / 12th / Diploma Marks Card",
            "KEA CET / DCET Admission Letter (AICTE College)",
            "Family Income Certificate (<= Rs 8 LPA)",
            "College Principal Declaration & Tuition Fee Receipt"
        ),
        renewalDocuments = listOf(
            "Previous Year Promotion Marks Card",
            "Institute Renewal Verification on NSP"
        ),
        stackingGroup = "CENTRAL_NSP_MAIN",
        highlights = listOf("Rs 50,000/yr Fixed Grant", "Lateral Entry DCET Eligible", "Up to 4 Years Support")
    ),
    Scheme(
        id = "aicte_saksham",
        name = "AICTE Saksham Scholarship (Differently-Abled)",
        shortName = "AICTE Saksham (Rs 50k)",
        provider = "AICTE, Govt of India",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "National Scholarship Portal",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Rs 50,000 per annum for course fee and living support for all eligible differently-abled technical students.",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            disabilityMinPercent = 40,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.PU_DIPLOMA),
            maxIncomeLakhs = 8.0,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Differently-abled students (>=40% UDID disability certificate)",
                "Admitted to 1st year (or 2nd year Lateral Entry) in AICTE-approved technical course",
                "Income <= Rs 8.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh on NSP in 1st year (or 2nd year DCET Lateral Entry).",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year (or Lateral-Entry 2nd Year) Fresh ONLY. Regular students who missed 1st year cannot apply fresh in 2nd year.",
            missedFirstYearSteps = listOf(
                "If Lateral Entry (DCET into 2nd year): Apply as Fresh immediately with UDID card.",
                "If regular 2nd year: Apply for NSP Pre/Post-Matric Disability Scholarship (DEPwD) which accepts any year!"
            ),
            portalTrapWarning = "Valid UDID Card (>=40% benchmark disability) is mandatory for NSP verification.",
            lateralEntryNote = "Eligible as Fresh in 2nd year via Diploma Lateral Entry."
        ),
        freshDocuments = listOf(
            "UDID Disability Certificate (>=40%)",
            "Income Certificate (<= Rs 8 LPA)",
            "AICTE College Admission Order & Fee Receipt",
            "Aadhaar & NSP OTR ID"
        ),
        renewalDocuments = listOf(
            "Promotion Marks Card",
            "Institute Renewal Endorsement"
        ),
        stackingGroup = "CENTRAL_NSP_MAIN",
        highlights = listOf("Rs 50,000/yr Support", "All >=40% Eligible Funded", "No Merit Cutoff")
    ),
    Scheme(
        id = "pm_yasasvi",
        name = "PM YASASVI Post-Matric Scholarship",
        shortName = "PM YASASVI",
        provider = "Ministry of Social Justice & Empowerment, GoI",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "National Scholarship Portal / SSP",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Full academic allowance & tuition fee support via DBT for OBC, EBC, and DNT students.",
        maxAnnualValueRupees = 20000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = setOf(StudentCategory.OBC_CAT1, StudentCategory.OBC_2A_3A_3B, StudentCategory.EBC_EWS),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 2.5,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "OBC, EBC, and DNT students from Class 11 to Post-Graduation",
                "Family income <= Rs 2.5 LPA",
                "Disbursed via Direct Benefit Transfer (DBT)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply via SSP (Karnataka state route) or NSP as Fresh in your course.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "Apply as FRESH Applicant in your current year if you haven't received PM YASASVI / SSP OBC Post-Matric for this course earlier.",
            missedFirstYearSteps = listOf(
                "Karnataka routes PM YASASVI Post-Matric funds through SSP (ssp.karnataka.gov.in).",
                "Submit Fresh application with valid OBC/EBC/DNT certificate & Income <= Rs 2.5 LPA."
            ),
            portalTrapWarning = "Do not apply separately on both NSP and SSP for Post-Matric OBC—Karnataka integrates central share via SSP.",
            lateralEntryNote = "Eligible in any year."
        ),
        freshDocuments = listOf(
            "Aadhaar Card & OTR/SSP ID",
            "OBC / EBC / DNT Caste & Income Certificate (<= Rs 2.5 LPA)",
            "Previous Exam Marks Card & College Fee Receipt",
            "NPCI Seeded Bank Account"
        ),
        renewalDocuments = listOf(
            "Previous Year Pass Certificate",
            "Current Year Fee Receipt & Attendance Proof"
        ),
        stackingGroup = "KA_STATE_POSTMATRIC",
        highlights = listOf("Full Academic Allowance", "OBC / EBC / DNT Eligible", "Income Cap Rs 2.5 LPA")
    ),
    Scheme(
        id = "inspire_she",
        name = "INSPIRE Scholarship for Higher Education (SHE)",
        shortName = "DST INSPIRE (Rs 80k/yr)",
        provider = "Dept of Science & Technology (DST), Govt of India",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "INSPIRE Online Portal",
        portalUrl = "https://online-inspire.gov.in",
        benefitSummary = "Rs 80,000 per year (Rs 60,000 cash + Rs 20,000 mentorship grant) for basic/natural science B.Sc/M.Sc scholars.",
        maxAnnualValueRupees = 80000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = null,
            minMarksPercent = 90,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Top 1% in 12th/II PUC Board Exam OR JEE/NEET Top 10,000 rank",
                "Pursuing Basic & Natural Sciences (Physics, Chem, Math, Bio, Stats) — NOT Engineering/MBBS",
                "No family income limit"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh on online-inspire.gov.in in the year of joining B.Sc / Integrated M.Sc.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year Fresh Only. Applications open only for the current year's 12th-board cohort.",
            missedFirstYearSteps = listOf(
                "If you are in 2nd year B.Sc+, look at Sitaram Jindal Foundation or SSP Post-Matric instead."
            ),
            portalTrapWarning = "Engineering (B.E./B.Tech) and MBBS students are NOT eligible for INSPIRE SHE.",
            lateralEntryNote = "Basic/Natural Sciences only."
        ),
        freshDocuments = listOf(
            "II PUC Top 1% Advisory Note / Marks Card",
            "B.Sc / Integrated M.Sc Endorsement Certificate",
            "SBI Bank Account & Aadhaar"
        ),
        renewalDocuments = listOf(
            "Annual B.Sc Marks Card (>=60% or 7.0 CGPA)",
            "Summer Research Mentorship Report"
        ),
        stackingGroup = "CENTRAL_DST_SCIENCE",
        highlights = listOf("Rs 80,000/yr No Income Cap", "Top 1% II PUC Science", "Includes Mentorship Grant")
    )
)
