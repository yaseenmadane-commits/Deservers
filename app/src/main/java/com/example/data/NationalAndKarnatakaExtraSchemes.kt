package com.example.data

import com.example.model.*

internal val nationalAndKarnatakaExtraSchemes: List<Scheme> = listOf(
    Scheme(
        id = "aicte_saraswati",
        name = "AICTE Saraswati Scholarship Scheme (Girls BBA / BCA / BMS)",
        shortName = "AICTE Saraswati",
        provider = "AICTE, Govt of India (NSP)",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "National Scholarship Portal",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Rs 25,000 per annum (up to 3 years / Rs 75,000 total) for girl students enrolled in 1st-year BBA, BCA, or BMS at AICTE-approved colleges.",
        maxAnnualValueRupees = 25000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 8.0,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Exclusively for girl students admitted to 1st-year full-time BBA, BCA, or BMS in an AICTE-approved institution (Karnataka colleges covered)",
                "Family income <= Rs 8.0 LPA; max 2 girl children per family",
                "Merit list prepared strictly on Class 12 / II PUC percentage"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh on NSP (scholarships.gov.in) during 1st year of BBA/BCA/BMS.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st-Year Entry Cohort Only. If you missed applying in 1st year BCA/BBA/BMS, apply for SSP Post-Matric or vivo KanyaGyaan (BCA 2nd yr) instead.",
            missedFirstYearSteps = listOf(
                "Generate NSP OTR ID and upload II PUC marks card + AICTE college bonafide.",
                "If already in 2nd year BCA, switch to vivo KanyaGyaan or Glow & Lovely Careers."
            ),
            portalTrapWarning = "Only AICTE-approved BBA/BCA/BMS programs qualify—verify your college AICTE approval code on NSP.",
            lateralEntryNote = "1st-year admission only."
        ),
        freshDocuments = listOf(
            "NSP OTR ID & Aadhaar e-KYC",
            "Class 12 / II PUC Marks Card",
            "Income Certificate (<= Rs 8.0 LPA)",
            "AICTE College Bonafide & Fee Receipt"
        ),
        renewalDocuments = listOf(
            "Previous Year Pass Marks Card",
            "Institute Renewal Verification on NSP"
        ),
        stackingGroup = "CENTRAL_NSP_MAIN",
        highlights = listOf("Girls BBA / BCA / BMS", "Rs 25,000/yr x 3 Years", "Income up to Rs 8 LPA")
    ),
    Scheme(
        id = "amazon_future_engineer",
        name = "Amazon Future Engineer (AFE) India Scholarship",
        shortName = "Amazon Future Engg",
        provider = "Amazon India & FFE (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Amazon FFE / Buddy4Study",
        portalUrl = "https://www.amazonfutureengineer.in/scholarship",
        benefitSummary = "Rs 50,000/yr (Rs 2,00,000 over 4 yrs) + free laptop, paid Amazon internship opportunity, and technical mentorship for 1st-yr CS/IT girl students.",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING),
            maxIncomeLakhs = 3.0,
            minMarksPercent = 70,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Exclusively for girl students entering 1st-year B.E./B.Tech in Computer Science, IT, or allied CSE branches across India including Karnataka",
                "Admission via state/national entrance rank (KCET / COMEDK / JEE Main)",
                "Annual family income <= Rs 3.0 LPA (preferring first-generation graduates)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year B.E./B.Tech (Sept-Dec) through Foundation For Excellence / Amazon Future Engineer.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Open ONLY to 1st-year CS/IT girl students. For 2nd/3rd year CS/IT women, apply for Rolls-Royce Wings4Her, Adobe Women-in-Tech, or Google Generation APAC.",
            missedFirstYearSteps = listOf(
                "1st-year CSE/ISE/AI-ML Karnataka girls apply via FFE / Amazon portal with KCET rank.",
                "2nd/3rd-year CSE girls switch to Google Generation APAC or Adobe Women Tech."
            ),
            portalTrapWarning = "Only Computer Science, Information Science/IT, and AI/Data Science B.E./B.Tech branches are eligible.",
            lateralEntryNote = "1st-year CSE/IT intake only."
        ),
        freshDocuments = listOf(
            "II PUC / Class 12 Marks Card",
            "KCET / JEE Rank Card & Allotment Order",
            "Family Income Proof (<= Rs 3.0 LPA)",
            "1st-Year CSE/IT Fee Receipt & Aadhaar"
        ),
        renewalDocuments = listOf(
            "Annual Semester Transcripts",
            "AFE Bootcamp Attendance & Mentor Check-in"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Rs 2L + Free Laptop", "Amazon Internship Track", "Girls in 1st Yr CSE / IT")
    ),
    Scheme(
        id = "lady_meherbai_tata",
        name = "Lady Meherbai D. Tata Education Scholarship (Abroad Women)",
        shortName = "Lady Meherbai Tata",
        provider = "Tata Trusts (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Tata Trusts Education Grants",
        portalUrl = "https://www.tatatrusts.org/our-work/individual-grants-programme/education-grants",
        benefitSummary = "Rs 3,00,000 to Rs 6,00,000 one-time partial tuition gift grant (non-repayable) for Indian women graduates pursuing Master's abroad (US/UK/Europe).",
        maxAnnualValueRupees = 600000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.ABROAD),
            maxIncomeLakhs = null,
            minMarksPercent = 65,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Exclusively for Indian women graduates (Karnataka residents fully eligible) with a strong academic record",
                "For full-time Master's abroad in Social Work, Public Health, Education, Gender Studies, Child Health, Rural Development, or Medicine",
                "Relevant work experience (~2 years) strongly preferred; firm/applied admit at reputed US/UK/EU university required"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online on tatatrusts.org (March-May) before departing for Master's studies abroad.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Pre-departure / 1st-year Foreign Master's only. Women already studying abroad cannot apply mid-course.",
            missedFirstYearSteps = listOf(
                "Apply before starting your US/UK/EU postgraduate term and prepare for the Tata Trusts interview."
            ),
            portalTrapWarning = "Covers specifically social/health/education/women & child welfare streams—general MBA/MS CS should check JN Tata Endowment instead.",
            lateralEntryNote = "Postgraduate abroad pre-departure grant."
        ),
        freshDocuments = listOf(
            "University Offer Letter (US / UK / Europe)",
            "Degree Marks Cards & First-Class Certificates",
            "Work Experience Certificates & Statement of Purpose",
            "Fee Statement & Funding Plan"
        ),
        renewalDocuments = listOf("One-time gift grant toward tuition fees"),
        stackingGroup = "ABROAD_OPEN",
        highlights = listOf("Rs 3L to Rs 6L Gift Grant", "Women Abroad Master's", "Health / Social / Education")
    ),
    Scheme(
        id = "lic_hfl_vidyadhan",
        name = "LIC HFL Vidyadhan Scholarship",
        shortName = "LIC HFL Vidyadhan",
        provider = "LIC Housing Finance Ltd (Buddy4Study Partner)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study Portal",
        portalUrl = "https://www.buddy4study.com/page/lic-hfl-vidyadhan-scholarship",
        benefitSummary = "Rs 10,000/yr (Class 11-12), Rs 20,000/yr (UG), and Rs 25,000/yr (PG) for underprivileged & crisis-hit students across India including Karnataka.",
        maxAnnualValueRupees = 25000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_GENERAL,
                EducationLevel.UG_ENGINEERING, EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 3.6,
            minMarksPercent = 55,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Open to all Karnataka and All-India students in Class 11/PUC, UG (1st year), or PG (1st year)",
                "Minimum 55%-60% in previous qualifying exam; annual family income <= Rs 3.6 LPA",
                "Priority to orphans, single-parent families, or students with critically ill/disabled parents"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on Buddy4Study during 1st year of PU/Class 11, UG, or PG (Aug-Oct).",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Targets 1st-year entrants of Class 11, UG, or PG. If in 2nd/3rd year UG, apply for Kind Circle or Tata Capital Pankh.",
            missedFirstYearSteps = listOf(
                "If entering 1st year PG after missing UG window, you CAN apply Fresh under the PG track!"
            ),
            portalTrapWarning = "Do not confuse with LIC Golden Jubilee—separate portal via Buddy4Study with crisis priority.",
            lateralEntryNote = "1st-year cohort of PUC / UG / PG."
        ),
        freshDocuments = listOf(
            "Previous Board/Degree Marks Card (>=55%)",
            "Family Income Certificate (<= Rs 3.6 LPA)",
            "Crisis / Single-Parent Proof (if applicable)",
            "Admission Proof & Fee Receipt"
        ),
        renewalDocuments = listOf(
            "Passed Marks Card & Next Year Continuation Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("PU, UG & PG Covered", "Rs 10K to Rs 25K/yr", "Low 55% Marks Cut-off")
    ),
    Scheme(
        id = "iocl_scholarship",
        name = "IndianOil (IOCL) Educational Scholarship Scheme",
        shortName = "IndianOil IOCL",
        provider = "Indian Oil Corporation Limited (PSU)",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "IOCL / Buddy4Study",
        portalUrl = "https://iocl.com/scholarships",
        benefitSummary = "Rs 12,000/yr (10+2/ITI) to Rs 36,000/yr (Engg, MBBS, MBA) merit-cum-means PSU scholarship open to Karnataka & All-India students.",
        maxAnnualValueRupees = 36000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 1.5,
            minMarksPercent = 55,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Open across India including Karnataka for 1st-year Class 11/ITI, Engineering, MBBS, and MBA",
                "Minimum marks: 65% (General) / 55% (SC/ST/OBC/Girls) / 50% (PwD); Age 15-30 years",
                "Family gross annual income <= Rs 1.0 - 1.5 LPA (lower income prioritized)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online on iocl.com during 1st year of 10+2, ITI, Engg, MBBS, or MBA.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Strictly for 1st-year admissions of the respective course. Check Sitaram Jindal or ONGC/SSP for continuing years.",
            missedFirstYearSteps = listOf(
                "1st-year entrants apply online on iocl.com when annual PSU notification opens."
            ),
            portalTrapWarning = "Students receiving any other Central/PSU scholarship cannot hold IOCL simultaneously.",
            lateralEntryNote = "1st-year intake only."
        ),
        freshDocuments = listOf(
            "Class 10 / Class 12 / Degree Marks Card",
            "Tahsildar Income Certificate",
            "Caste / Disability Certificate (if applicable)",
            "College Admission Receipt & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Annual Pass Certificate & Continuation Letter"
        ),
        stackingGroup = "CENTRAL_PSU",
        highlights = listOf("PSU Merit Grant", "Up to Rs 36,000/yr", "10+2, ITI, Engg, MBBS, MBA")
    ),
    Scheme(
        id = "aicte_pg_gate",
        name = "AICTE PG Scholarship (GATE / GPAT / CEED Stipend)",
        shortName = "AICTE PG (GATE/GPAT)",
        provider = "AICTE, Ministry of Education, GoI",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "AICTE PG Portal",
        portalUrl = "https://pgscholarship.aicte.gov.in",
        benefitSummary = "Rs 12,400/month (Rs 1,48,800/year for 24 months) stipend for GATE, GPAT, or CEED qualified students in full-time M.Tech, M.Arch, M.Des, or M.Pharm.",
        maxAnnualValueRupees = 148800,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PG_MASTERS),
            maxIncomeLakhs = null,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Must hold a valid GATE, GPAT, or CEED score at the time of admission (PGCET non-GATE seats not eligible)",
                "Enrolled in full-time AICTE-approved M.E./M.Tech/M.Arch/M.Des/M.Pharm (VTU, UVCE, BMSCE, RVCE, MSRIT, etc.)",
                "No family income ceiling; no caste restriction"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Institute uploads student GATE/PG details and student submits Aadhaar-linked bank mandate on pgscholarship.aicte.gov.in in 1st semester.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Must be validated through your PG institute in 1st year with a valid GATE/GPAT/CEED scorecard.",
            missedFirstYearSteps = listOf(
                "Ask your PG Coordinator for your Unique Student ID on the AICTE PG portal immediately after admission.",
                "Non-GATE PGCET students in Karnataka should apply for SSP Post-Matric & Vidyasiri instead."
            ),
            portalTrapWarning = "Account MUST NOT be joint or Jan Dhan/minor account; strict Aadhaar-DBT seeding required.",
            lateralEntryNote = "1st-year PG admission with valid GATE/GPAT score."
        ),
        freshDocuments = listOf(
            "Valid GATE / GPAT / CEED Scorecard",
            "Aadhaar Card & NPCI-Seeded Bank Account",
            "SC/ST/OBC-NCL Certificate (if qualified under reserved cutoff)",
            "Institute AICTE PG Unique ID"
        ),
        renewalDocuments = listOf(
            "Monthly Attendance Approval by PG Department on AICTE Portal"
        ),
        stackingGroup = "CENTRAL_PG_STIPEND",
        highlights = listOf("Rs 12,400/Month (Rs 1.48L/yr)", "No Income Ceiling", "GATE / GPAT / CEED M.Tech")
    ),
    Scheme(
        id = "ugc_pg_rank_holder",
        name = "UGC PG Merit Scholarship for University Rank Holders",
        shortName = "UGC PG Rank Holder",
        provider = "University Grants Commission (UGC), GoI",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "National Scholarship Portal",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Rs 3,100/month (Rs 31,000/yr x 2 years) for 1st and 2nd university rank holders in UG (B.A., B.Sc., B.Com) joining regular Master's across India.",
        maxAnnualValueRupees = 31000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PG_MASTERS),
            maxIncomeLakhs = null,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Must be 1st or 2nd rank holder at UG level (Bangalore Univ, Mysuru Univ, Mangalore Univ, KUD, VTU non-prof, etc.)",
                "Admitted to 1st year of full-time non-professional PG degree (M.A., M.Sc., M.Com) under age 30",
                "No family income ceiling"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on NSP (scholarships.gov.in) during 1st year of regular PG with University Rank Certificate.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st-year PG entry only. Cannot apply fresh in 2nd year PG if missed in 1st year.",
            missedFirstYearSteps = listOf(
                "Check SSP Karnataka Post-Matric if you are in 2nd year PG."
            ),
            portalTrapWarning = "Professional degrees (MBA, MCA, M.Tech) and distance PG courses are excluded.",
            lateralEntryNote = "1st-year PG entry only."
        ),
        freshDocuments = listOf(
            "University Registrar Official Rank Certificate (1st or 2nd Rank)",
            "UG Provisional/Degree Certificate & Marks Cards",
            "PG 1st-Year Bonafide & NSP OTR ID"
        ),
        renewalDocuments = listOf(
            "1st-Year PG Marks Card & Registrar Continuation Approval"
        ),
        stackingGroup = "CENTRAL_NSP_MAIN",
        highlights = listOf("UG 1st & 2nd Rank Holders", "No Income Ceiling", "Rs 3,100/Month for 2 Yrs")
    ),
    Scheme(
        id = "csir_ugc_net_jrf",
        name = "CSIR-UGC NET / Junior Research Fellowship (JRF / SRF)",
        shortName = "CSIR-UGC NET JRF",
        provider = "CSIR & UGC, Govt of India",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "CSIR HRDG / UGC NET",
        portalUrl = "https://csirhrdg.res.in",
        benefitSummary = "Rs 37,000/month (JRF) rising to Rs 42,000/month (SRF) + HRA + Rs 20,000/yr contingency for Ph.D. researchers across IISc, universities, and institutes.",
        maxAnnualValueRupees = 550000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PHD_MPHIL),
            maxIncomeLakhs = null,
            minMarksPercent = 55,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Must qualify CSIR-UGC NET or UGC-NET with JRF rank",
                "Must enroll in full-time Ph.D. within 2 years of JRF award letter at a recognized university/institute (IISc, NITK, state universities)",
                "No family income ceiling; >=55% in Master's (50% SC/ST/OBC/PwD)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Activate JRF fellowship through your University Research Cell upon Ph.D. registration.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN CONTINUING YEARS! As long as your JRF award letter is within its 2-year validity window, you can join Ph.D. and activate JRF.",
            missedFirstYearSteps = listOf(
                "Submit JRF Award Letter and Ph.D. registration order to your University Scholarship/Research section."
            ),
            portalTrapWarning = "Fellowship claims run via the UGC-Canara Bank / CSIR portal; ensure monthly attendance upload by your Ph.D. guide.",
            lateralEntryNote = "Ph.D. enrollment via valid JRF rank."
        ),
        freshDocuments = listOf(
            "CSIR / UGC-NET JRF Award Letter",
            "Ph.D. Registration Order & Joining Report",
            "M.Sc. / B.E. Qualifying Marks Cards",
            "Guide & Registrar Undertaking"
        ),
        renewalDocuments = listOf(
            "Monthly Attendance Certificate & JRF-to-SRF 2-Year Assessment"
        ),
        stackingGroup = "CENTRAL_PHD_FELLOWSHIP",
        highlights = listOf("Rs 37K–42K/Month + HRA", "No Income Ceiling", "Premier Ph.D. Fellowship")
    ),
    Scheme(
        id = "icmr_jrf",
        name = "ICMR-DHR Junior Research Fellowship (Biomedical & Life Sciences)",
        shortName = "ICMR-JRF Biomedical",
        provider = "Indian Council of Medical Research (ICMR)",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "ICMR Portal",
        portalUrl = "https://www.icmr.gov.in",
        benefitSummary = "Rs 37,000/month (JRF) to Rs 42,000/month (SRF) + HRA + Rs 20,000/yr contingency for Ph.D. research in biomedical, medical, and life sciences.",
        maxAnnualValueRupees = 550000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PHD_MPHIL),
            maxIncomeLakhs = null,
            minMarksPercent = 55,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "M.Sc./M.A. in Life Sciences/Biotech/Microbiology/Social Sciences OR MBBS/BDS/MPH/MVSc graduates (>=55%, 50% SC/ST/OBC/PwD)",
                "Qualify national ICMR-JRF / DHR-BRET exam and register for Ph.D. in Karnataka/India (NIMHANS, IISc, RGUHS, Manipal, etc.)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Clear ICMR-JRF national exam and submit Ph.D. joining report within validity period.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "Can activate fellowship whenever you register for Ph.D. within the valid JRF award window.",
            missedFirstYearSteps = listOf(
                "Activate fellowship through NIMHANS / Medical / Life Science University research department."
            ),
            portalTrapWarning = "Cannot hold CSIR/UGC JRF and ICMR JRF concurrently.",
            lateralEntryNote = "Ph.D. research fellowship."
        ),
        freshDocuments = listOf(
            "ICMR-JRF Selection Letter",
            "M.Sc. / MBBS Marks Cards & Degree",
            "Ph.D. Registration & Supervisor Consent"
        ),
        renewalDocuments = listOf("Annual Progress Report & Monthly Continuation"),
        stackingGroup = "CENTRAL_PHD_FELLOWSHIP",
        highlights = listOf("Biomedical / MBBS / Biotech PhD", "Rs 37K–42K/Month + HRA", "NIMHANS / IISc / RGUHS Eligible")
    ),
    Scheme(
        id = "pmrf_fellowship",
        name = "Prime Minister's Research Fellowship (PMRF)",
        shortName = "PMRF (Rs 70K–80K/mo)",
        provider = "Ministry of Education, Govt of India",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "PMRF Portal",
        portalUrl = "https://www.pmrf.in",
        benefitSummary = "Rs 70,000 to Rs 80,000/month fellowship + Rs 2,00,000/year research grant for Ph.D. scholars at IISc Bangalore, IIT Dharwad, and NITK Surathkal.",
        maxAnnualValueRupees = 1160000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PHD_MPHIL),
            maxIncomeLakhs = null,
            minMarksPercent = 80,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Direct Entry (B.Tech/M.Tech/M.Sc with >=8.0 CGPA + GATE) OR Lateral Entry (already in 1st/2nd yr Ph.D. at PMRF-granting IIT/IISc/NIT)",
                "Host Karnataka institutes: IISc Bengaluru, IIT Dharwad, and NITK Surathkal",
                "No family income ceiling"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply via Direct Entry or get nominated by IISc/IIT/NITK via Lateral Entry after joining Ph.D.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN CONTINUING Ph.D. (Lateral Entry)! Scholars already enrolled in Ph.D. at IISc, IIT Dharwad, or NITK Surathkal can be nominated by their institute within 12–24 months.",
            missedFirstYearSteps = listOf(
                "Consult your IISc / IIT / NITK Ph.D. supervisor for the PMRF Lateral Entry institutional nomination cycle."
            ),
            portalTrapWarning = "Only PMRF-granting institutions (IISc, IITs, NITs with PMRF status, IIEST, central universities) can nominate candidates.",
            lateralEntryNote = "Supports Lateral Entry nomination during early Ph.D."
        ),
        freshDocuments = listOf(
            "Academic Transcripts (>=8.0 CGPA) & GATE Score (if Direct)",
            "Research Proposal & Publications",
            "Host Institute Recommendation Letter"
        ),
        renewalDocuments = listOf("Annual PMRF National Review Panel Assessment"),
        stackingGroup = "CENTRAL_PHD_FELLOWSHIP",
        highlights = listOf("Rs 70K–80K/mo + Rs 2L Grant", "IISc / IIT Dharwad / NITK", "Lateral PhD Entry Available")
    ),
    Scheme(
        id = "ugc_national_fellowship_sc_obc",
        name = "National Fellowship for SC / ST / OBC / PwD (NFSC / NFST / NFOBC)",
        shortName = "NFSC / NFST / NFOBC",
        provider = "Ministry of Social Justice / Tribal Affairs / NBCFDC",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "UGC / NBCFDC / Tribal Portal",
        portalUrl = "https://nfobc.nbcfdc.gov.in",
        benefitSummary = "Rs 37,000/month (JRF) to Rs 42,000/month (SRF) + HRA + contingency for SC, ST, OBC, and PwD M.Phil/Ph.D. researchers across Karnataka universities.",
        maxAnnualValueRupees = 550000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = setOf(
                StudentCategory.SC, StudentCategory.ST,
                StudentCategory.OBC_CAT1, StudentCategory.OBC_2A_3A_3B
            ),
            allowedLevels = setOf(EducationLevel.PHD_MPHIL),
            maxIncomeLakhs = 6.0,
            minMarksPercent = 55,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "SC (NFSC — no income limit), ST (NFST — no income limit), OBC (NFOBC — income <= Rs 6.0 LPA), PwD (NFPWD)",
                "Selection based on UGC-NET / CSIR-NET scores for full-time regular M.Phil/Ph.D. admission"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Qualify UGC/CSIR NET and apply/activate under NFSC, NFST, or NFOBC upon Ph.D. registration.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN CONTINUING Ph.D.! You can activate NFSC/NFST/NFOBC once selected from NET merit lists during your active research enrollment.",
            missedFirstYearSteps = listOf(
                "Check UGC / NBCFDC NFSC-NFOBC selection list using your NET Roll Number."
            ),
            portalTrapWarning = "NFOBC requires current non-creamy layer + income certificate <= Rs 6 LPA; NFSC/NFST have no income limit.",
            lateralEntryNote = "Ph.D. research fellowship."
        ),
        freshDocuments = listOf(
            "UGC / CSIR NET Scorecard & Fellowship Award Letter",
            "SC / ST / OBC-NCL Caste & Income Certificate",
            "Ph.D. Admission & Supervisor Joining Report"
        ),
        renewalDocuments = listOf("Monthly Attendance & Half-Yearly Progress Certificate"),
        stackingGroup = "CENTRAL_PHD_FELLOWSHIP",
        highlights = listOf("Rs 37K–42K/Month + HRA", "SC / ST / OBC / PwD Ph.D.", "All KA Universities Covered")
    ),
    Scheme(
        id = "commonwealth_uk_moe",
        name = "Commonwealth Master's & PhD Scholarship (MoE India — UK)",
        shortName = "Commonwealth UK (MoE)",
        provider = "Ministry of Education (GoI) & UK FCDO",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "SAKSHAT / CSC UK Portal",
        portalUrl = "https://proposal.sakshat.ac.in/scholarship/",
        benefitSummary = "100% UK tuition fees + round-trip airfare + GBP ~1,378/mo (~Rs 1.45L/mo) living stipend + thesis/warm-clothing grants for Master's/PhD in the UK.",
        maxAnnualValueRupees = 4000000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.ABROAD),
            maxIncomeLakhs = null,
            minMarksPercent = 65,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Indian citizens (Karnataka graduates eligible) unable to afford UK study without scholarship",
                "Apply on BOTH UK CSC portal AND Ministry of Education India SAKSHAT portal",
                "Requires First Class (>=60-65% UG) for Master's or Master's degree for Ph.D."
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in Sept-Oct (one year before UK intake) on both CSC UK and SAKSHAT MoE portals.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Pre-departure full-ride UK scholarship—must apply the autumn before starting your UK Master's/PhD.",
            missedFirstYearSteps = listOf(
                "Submit both CSC online form and MoE SAKSHAT India nomination form before the October deadline."
            ),
            portalTrapWarning = "Applying on CSC UK portal alone WITHOUT submitting on SAKSHAT India portal disqualifies Indian candidates!",
            lateralEntryNote = "Pre-departure full UK degree funding."
        ),
        freshDocuments = listOf(
            "First-Class Degree Certificates & Transcripts",
            "UK University Conditional/Unconditional Offers (PhD supervisor support letter)",
            "2 Academic/Professional References & Indian Citizenship Proof"
        ),
        renewalDocuments = listOf("Full tuition & monthly stipend managed by CSC UK"),
        stackingGroup = "ABROAD_FULL_GOVT",
        highlights = listOf("100% UK Tuition + Airfare + Stipend", "Official Govt of India Track", "Must Apply on Both Portals")
    ),
    Scheme(
        id = "nsp_depwd_disability",
        name = "Central Post-Matric Scholarship for Students with Disabilities (DEPwD)",
        shortName = "Central PwD Post-Matric",
        provider = "Dept of Empowerment of Persons with Disabilities (NSP)",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "National Scholarship Portal",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Maintenance allowance (up to Rs 1,600/mo) + up to Rs 1,50,000/yr tuition fee reimbursement + book & disability reader/escort allowances on NSP.",
        maxAnnualValueRupees = 150000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            disabilityMinPercent = 40,
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL,
                EducationLevel.PG_MASTERS, EducationLevel.PHD_MPHIL
            ),
            maxIncomeLakhs = 2.5,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Valid UDID card with >=40% benchmark disability across India including Karnataka",
                "Covers Class 11/PUC, Diploma, ITI, UG, PG, Engineering, Medical & Ph.D.; family income <= Rs 2.5 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply Fresh on NSP (scholarships.gov.in) under DEPwD schemes in any year of course.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR (Apply Fresh)! Even if you missed 1st year, apply as Fresh on NSP with your UDID card in 2nd, 3rd, or 4th year.",
            missedFirstYearSteps = listOf(
                "Keep valid UDID Card and NSP OTR ID ready.",
                "Note: If you also qualify for SSP Karnataka Disability Welfare, compare tuition reimbursement vs NSP cap."
            ),
            portalTrapWarning = "Cannot draw DEPwD NSP scholarship simultaneously with AICTE Saksham or SSP SC/ST fee reimbursement.",
            lateralEntryNote = "Eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Valid UDID Card (>=40% Disability)",
            "Family Income Certificate (<= Rs 2.5 LPA)",
            "Previous Year Pass Marks Card & Fee Receipt",
            "NSP OTR ID & Aadhaar"
        ),
        renewalDocuments = listOf(
            "Previous Year Marks Card & Institute Renewal on NSP"
        ),
        stackingGroup = "CENTRAL_NSP_MAIN",
        highlights = listOf("UDID >=40% All Courses", "Up to Rs 1.5L/yr Fees + Stipend", "Apply Fresh in Any Year")
    ),
    Scheme(
        id = "ka_disability_welfare_ssp",
        name = "Karnataka Disability Welfare Post-Matric Scholarship (SSP)",
        shortName = "KA PwD Welfare (SSP)",
        provider = "Dept for Empowerment of Differently Abled (SSP Karnataka)",
        category = SchemeCategory.STATE_GOVT,
        portalName = "SSP Karnataka",
        portalUrl = "https://ssp.postmatric.karnataka.gov.in",
        benefitSummary = "Fee reimbursement, maintenance allowance, and assistive/braille/laptop aid for Karnataka students with >=40% UDID disability—NO caste or income cap.",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            disabilityMinPercent = 40,
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL,
                EducationLevel.PG_MASTERS, EducationLevel.PHD_MPHIL
            ),
            maxIncomeLakhs = null,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Karnataka domicile student with valid UDID card (>=40% disability)",
                "No caste restriction and typically NO income limit for general disability welfare post-matric aid on SSP"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online on ssp.postmatric.karnataka.gov.in by linking your UDID number.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "APPLY AS FRESH IN ANY YEAR! Karnataka PwD students in 2nd, 3rd, or 4th year can apply Fresh on SSP by entering their UDID number.",
            missedFirstYearSteps = listOf(
                "Log in to SSP Post-Matric and select 'Yes' for Disability -> enter UDID Card number.",
                "Complete college e-Attestation."
            ),
            portalTrapWarning = "Ensure UDID card details exactly match Aadhaar name & date of birth so SSP auto-verifies.",
            lateralEntryNote = "Eligible in 2nd year lateral entry and all continuing years."
        ),
        freshDocuments = listOf(
            "Valid UDID Card (>=40% Disability)",
            "Karnataka Domicile / SATS / Ration Card",
            "College e-Attested Fee Receipt & Marks Card",
            "NPCI Seeded Bank Account"
        ),
        renewalDocuments = listOf(
            "Previous Year Promotion Marks Card",
            "SSP Renewal Login & College e-Attestation"
        ),
        stackingGroup = "SSP_STATE_PRIMARY",
        highlights = listOf("No Caste or Income Cap", "UDID >=40% Karnataka", "Eligible in Any Study Year")
    ),
    Scheme(
        id = "ka_fisheries_vidyanidhi",
        name = "Chief Minister Meenugarara Vidyanidhi (Fisheries Dept SSP)",
        shortName = "KA Fisheries Vidyanidhi",
        provider = "Department of Fisheries, Govt of Karnataka (SSP)",
        category = SchemeCategory.STATE_GOVT,
        portalName = "SSP Karnataka",
        portalUrl = "https://ssp.postmatric.karnataka.gov.in",
        benefitSummary = "Rs 2,500 to Rs 11,000/yr educational grant for children of Karnataka fishermen across PUC, ITI, Diploma, Degree, B.E., MBBS & PG.",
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
                "Parent must be a registered fisherman/fisherwoman with Karnataka Department of Fisheries",
                "Covers Karnataka coastal & inland fisherfolk children across all castes"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on SSP Karnataka by linking parent's Fisheries Registration / Matsya Card ID.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "APPLY AS FRESH IN ANY YEAR! Even if missed in 1st year, apply Fresh on SSP as long as parent's Fisherman ID is active.",
            missedFirstYearSteps = listOf(
                "Verify parent's registration with the District Fisheries Office and link ID in SSP."
            ),
            portalTrapWarning = "Parent's Fisheries Department ID must match Kutumba family member details on SSP.",
            lateralEntryNote = "Eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Karnataka Fisheries Dept Registration / Fisherman ID",
            "Kutumba ID & Student Aadhaar",
            "Previous Marks Card & College Study Certificate"
        ),
        renewalDocuments = listOf("Previous Year Pass Marks Card & SSP Renewal"),
        stackingGroup = "KA_SECTOR_WELFARE",
        highlights = listOf("Fishermen Children KA", "All Castes Eligible", "Apply Fresh Any Year")
    ),
    Scheme(
        id = "ka_weavers_handloom",
        name = "Karnataka Handloom & Textile Weavers Children Scholarship (SSP)",
        shortName = "KA Weavers Scholarship",
        provider = "Dept of Handlooms & Textiles, Govt of Karnataka (SSP)",
        category = SchemeCategory.STATE_GOVT,
        portalName = "SSP Karnataka",
        portalUrl = "https://ssp.postmatric.karnataka.gov.in",
        benefitSummary = "Rs 3,000 to Rs 11,000/yr Vidya Vikas educational assistance for children of registered handloom & powerloom weavers in Karnataka.",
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
                "Applicant must be the child of a registered handloom/powerloom weaver under Karnataka Dept of Handlooms & Textiles",
                "Studying in a recognized PUC, ITI, Diploma, UG, or PG institution in Karnataka"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on SSP Karnataka selecting Handlooms & Textiles Weaver ID.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "APPLY AS FRESH IN ANY YEAR! You can apply Fresh in 2nd, 3rd, or 4th year on SSP using parent's Weaver Card.",
            missedFirstYearSteps = listOf(
                "Obtain/verify parent's Pehchan / State Weaver ID from the District Handloom Office and enter on SSP."
            ),
            portalTrapWarning = "Weaver ID must be active in Department of Handlooms & Textiles database linked to Kutumba.",
            lateralEntryNote = "Eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Handloom / Powerloom Weaver ID Card",
            "Kutumba ID & Student Aadhaar",
            "College Bonafide & Previous Year Marks Card"
        ),
        renewalDocuments = listOf("Annual Pass Marks Card & SSP Renewal"),
        stackingGroup = "KA_SECTOR_WELFARE",
        highlights = listOf("Weavers' Children KA", "PU, Diploma, Degree & Engg", "Apply Fresh Any Year")
    ),
    Scheme(
        id = "ka_sainik_welfare",
        name = "Karnataka Sainik Welfare Board Defence Wards Education Grant",
        shortName = "KA Sainik Welfare Grant",
        provider = "Dept of Sainik Welfare & Resettlement, Govt of Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "Sainik Welfare / Zilla Sainik Board KA",
        portalUrl = "https://sainikwelfare.karnataka.gov.in",
        benefitSummary = "Annual educational grants, hostel stipends & tuition concessions for children/widows of Karnataka Ex-Servicemen, war widows & martyred personnel.",
        maxAnnualValueRupees = 25000,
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
                "Parent must be an Ex-Serviceman / ESM widow registered with a Karnataka Zilla Sainik Welfare Office",
                "Can complement Central KSB PMSS or cover general degree/PUC students not covered under PMSS"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply through your District Zilla Sainik Welfare & Resettlement Office / SSP Karnataka.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR! Wards of Karnataka Ex-Servicemen can submit annual grant claims at Zilla Sainik Board.",
            missedFirstYearSteps = listOf(
                "Visit District Zilla Sainik Welfare Office with parent's ESM ID card and Discharge Book."
            ),
            portalTrapWarning = "Check district board deadlines (typically Oct-Dec) and ensure ESM ID is registered in Karnataka.",
            lateralEntryNote = "Eligible across all years."
        ),
        freshDocuments = listOf(
            "Zilla Sainik Board Ex-Serviceman (ESM) Identity Card",
            "Discharge Book / PPO Copy",
            "College Bonafide & Fee Receipt",
            "Student Bank Passbook & Aadhaar"
        ),
        renewalDocuments = listOf("Annual Promotion Marks Card & College Study Certificate"),
        stackingGroup = "CENTRAL_DEFENCE",
        highlights = listOf("KA Defence & ESM Wards", "All Courses Covered", "Can Apply Any Year")
    )
)
