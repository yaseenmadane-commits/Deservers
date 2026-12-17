package com.example.data

import com.example.model.*

internal val buddy4StudyCsrPart1Schemes: List<Scheme> = listOf(
    Scheme(
        id = "federal_bank_hormis",
        name = "Federal Bank Hormis Memorial Foundation Scholarship",
        shortName = "Federal Bank Hormis",
        provider = "Federal Bank CSR (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Federal Bank / Buddy4Study",
        portalUrl = "https://www.federalbank.co.in/corporate-social-responsibility",
        benefitSummary = "100% tuition fee reimbursement up to Rs 1,00,000/yr + up to Rs 40,000 one-time laptop/tablet reimbursement for Karnataka & 6 states' 1st-yr merit students.",
        maxAnnualValueRupees = 100000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL,
                EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 3.0,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Explicitly open to Karnataka domicile students (among 7 eligible states)",
                "Covers 1st-year MBBS, BDS, BVSc, B.E./B.Tech, B.Arch, B.Sc Nursing, B.Sc Agri & full-time MBA/PGDM",
                "Family income < Rs 3.0 LPA (waived for wards of martyred armed forces personnel)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year (usually Nov-Dec) after merit admission via KEA CET/NEET/CAT.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Open ONLY to 1st-year students joining eligible professional courses. If you missed 1st year, apply for IndusInd Educate For Life or Mirae Asset instead.",
            missedFirstYearSteps = listOf(
                "1st-year Karnataka students should gather KEA allotment order and income certificate (< Rs 3L).",
                "2nd/3rd-year students who missed 1st year can apply for IndusInd Bank or Kind Circle scholarships."
            ),
            portalTrapWarning = "Admission MUST be under Merit quota (KCET/NEET/CAT)—management quota students are excluded.",
            lateralEntryNote = "Strictly for 1st-year fresh admissions."
        ),
        freshDocuments = listOf(
            "Karnataka Domicile / Nativity Proof",
            "KEA CET / NEET / CAT Merit Admission Order",
            "Family Income Certificate (< Rs 3.0 LPA)",
            "Official College Fee Structure & Fee Receipt",
            "Gadget Purchase Invoice (for Laptop up to Rs 40K after selection)"
        ),
        renewalDocuments = listOf(
            "Previous Year Passed Marks Card",
            "Next Academic Year Fee Structure & Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Karnataka Explicitly Eligible", "100% Tuition up to Rs 1L/yr", "Includes Rs 40K Laptop Aid")
    ),
    Scheme(
        id = "swami_dayanand_sdef",
        name = "Swami Dayanand Education Foundation (SDEF) India Scholarship",
        shortName = "Swami Dayanand SDEF",
        provider = "Swami Dayanand Education Foundation (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Swami Dayanand / Buddy4Study",
        portalUrl = "https://www.swamidayanand.org",
        benefitSummary = "Up to Rs 50,000/yr (renewable up to 4 years) for meritorious 1st-year B.Tech/B.E., MBBS, BDS, B.Arch & UG students across India including Karnataka.",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL,
                EducationLevel.UG_GENERAL
            ),
            maxIncomeLakhs = 12.0,
            minMarksPercent = 80,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Pan-India including all Karnataka colleges (IIT, NITK, VTU, RGUHS, Govt & Private)",
                "Minimum 80% marks in Class 12 / II PUC (or >=70% CGPA equivalents)",
                "Annual family income <= Rs 12.0 LPA; no drop/gap year allowed after Class 12"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year immediately after admission (Sept-Nov) with >=80% Class 12 score.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "Check active SDEF Shiksha Shakti / India cycles—1st-year is primary, while Shiksha Shakti also accepts continuing non-gap UG students.",
            missedFirstYearSteps = listOf(
                "Verify you had no gap year after II PUC/Class 12.",
                "Apply on swamidayanand.org or Buddy4Study with Class 12 marks and entrance rank."
            ),
            portalTrapWarning = "SDEF enforces a strict zero-gap-year rule after Class 12 and transfers funds directly to the college bank account.",
            lateralEntryNote = "Requires direct Class 12 admission into UG degree."
        ),
        freshDocuments = listOf(
            "Class 10 & Class 12 / II PUC Marks Cards (>=80%)",
            "Entrance Rank Card (KCET / JEE / NEET)",
            "Family Income Certificate / ITR (<= Rs 12 LPA)",
            "College Fee Receipt & Institute Bank Mandate Form"
        ),
        renewalDocuments = listOf(
            "Semester Grade Sheets (No Active Backlogs)",
            "Current Year Fee Demand Letter"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("High Income Cap (Rs 12 LPA)", "Rs 50,000/yr Renewable", "Engg, Medical & UG")
    ),
    Scheme(
        id = "legrand_empowering",
        name = "Legrand Empowering Scholarship Program",
        shortName = "Legrand Empowering",
        provider = "Group Legrand India (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Legrand Official Portal",
        portalUrl = "https://www.legrandscholarship.co.in",
        benefitSummary = "60% tuition support up to Rs 60,000/yr for girl students (and 80% up to Rs 1,00,000/yr for PwD/single-parent/orphan students) in B.Tech, B.E, B.Arch, BBA, B.Com & B.Sc.",
        maxAnnualValueRupees = 100000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 5.0,
            minMarksPercent = 70,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Pan-India girl students (Karnataka students fully eligible) in 1st yr B.Tech/B.E./B.Arch/BBA/B.Com/B.Sc",
                "Minimum 70% marks in both Class 10 and Class 12 (relaxed for Special Category: PwD, orphan, single parent)",
                "Annual family income <= Rs 5.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year UG (Aug-Sept) with Class 10 & 12 marks >=70%.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Open to 1st-year UG entrants only. If you are in 2nd year Engineering, apply for Rolls-Royce Wings4Her or vivo KanyaGyaan instead.",
            missedFirstYearSteps = listOf(
                "1st-year girls apply via Buddy4Study / legrandscholarship.co.in.",
                "2nd-year girls can apply for Rolls-Royce Wings4Her or vivo KanyaGyaan."
            ),
            portalTrapWarning = "Maintain >=60% each academic year for scholarship renewal till graduation.",
            lateralEntryNote = "Strictly for 1st-year regular degree entry."
        ),
        freshDocuments = listOf(
            "Class 10 & Class 12 Marks Cards (>=70%)",
            "Family Income Proof (<= Rs 5.0 LPA)",
            "1st-Year College Admission Letter & Fee Receipt",
            "UDID / Single-Parent / Orphan Proof (if Special Category)"
        ),
        renewalDocuments = listOf(
            "Previous Year Marks Card (>=60%)",
            "Current Academic Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Girls Engg/B.Arch/B.Sc/B.Com", "Up to Rs 1L/yr (Special Cat)", "Renewable Till Graduation")
    ),
    Scheme(
        id = "schaeffler_hope_engg",
        name = "Schaeffler India Hope Engineering Scholarship",
        shortName = "Schaeffler Hope Engg",
        provider = "Schaeffler India (Buddy4Study Partner)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study (Schaeffler Hope)",
        portalUrl = "https://www.buddy4study.com/page/schaeffler-india-hope-engineering-scholarship",
        benefitSummary = "Rs 50,000/yr for up to 4 years plus industry mentorship for 1st-year girl engineering students (60%+ Class 12, or 40%+ for PwD) across India.",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING),
            maxIncomeLakhs = 5.0,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Open to female students across India including Karnataka enrolled in 1st-year B.E./B.Tech",
                "Minimum 60% in Class 12 Science (40% for Persons with Disabilities)",
                "Preference to Mechanical, Electrical, Electronics, Automobile, Mechatronics, Production & PwD students; income <= Rs 5.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year of B.E./B.Tech via Buddy4Study with Class 12 Science marks card.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Targets 1st-year Engineering admissions. In 2nd year B.E., switch to Rolls-Royce Wings4Her or vivo KanyaGyaan.",
            missedFirstYearSteps = listOf(
                "1st-year girls in VTU/NITK/Autonomous B.E. apply during Sept-Nov.",
                "2nd-year students apply for Rolls-Royce Wings4Her."
            ),
            portalTrapWarning = "Preference is given to core branches (Mech, EEE, ECE, Mechatronics) and students with disabilities.",
            lateralEntryNote = "1st-year B.E./B.Tech intake only."
        ),
        freshDocuments = listOf(
            "Class 12 Science Marks Card (>=60%)",
            "1st-Year Engineering Admission & Fee Receipt",
            "Family Income Certificate (<= Rs 5.0 LPA)",
            "UDID Disability Certificate (if applicable)"
        ),
        renewalDocuments = listOf(
            "Passed Semester Marks Card",
            "Current Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Girls Core Engineering", "Rs 50,000/yr for 4 Yrs", "PwD Friendly (40% Cut-off)")
    ),
    Scheme(
        id = "rolls_royce_wings4her",
        name = "Rolls-Royce Wings4Her Scholarship (Women in Engg)",
        shortName = "Rolls-Royce Wings4Her",
        provider = "Rolls-Royce India (Buddy4Study Hosted)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study (Rolls-Royce Wings4Her)",
        portalUrl = "https://www.buddy4study.com/page/rolls-royce-unnati-scholarships-for-women-engineering-students",
        benefitSummary = "Rs 75,000/yr + engineering mentorship for female students in 1st or 2nd year of B.E./B.Tech at AICTE-recognized colleges across India including Karnataka.",
        maxAnnualValueRupees = 75000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING),
            maxIncomeLakhs = 4.0,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Open to Karnataka and All-India girl students in 1st OR 2nd year B.E./B.Tech at AICTE-approved colleges",
                "Minimum 60% in Class 10, Class 12 & latest semester",
                "Family income <= Rs 4.0 LPA; priority for Aerospace, Mechanical, Electrical, Electronics & CS"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year B.E./B.Tech via Buddy4Study with >=60% marks.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN 2ND YEAR! Rolls-Royce Wings4Her explicitly accepts both 1st-year and 2nd-year women engineering students.",
            missedFirstYearSteps = listOf(
                "Log into Buddy4Study and select Rolls-Royce Wings4Her.",
                "Upload your 1st-year B.E. marks card (>=60%) alongside Class 10 & 12 marks cards.",
                "Submit family income certificate (<= Rs 4.0 LPA) and AICTE college fee receipt."
            ),
            portalTrapWarning = "Include your 1st-year marks card if applying in 2nd year—missing latest semester grade sheets lead to rejection.",
            lateralEntryNote = "2nd-year DCET Lateral Entry women engineering students qualify when meeting >=60% in Diploma."
        ),
        freshDocuments = listOf(
            "Class 10, Class 12 & Latest Semester Marks Cards (>=60%)",
            "AICTE College Bonafide / Admission Proof",
            "Family Income Certificate (<= Rs 4.0 LPA)",
            "Fee Receipt & Bank Account Details"
        ),
        renewalDocuments = listOf(
            "Latest Passed Semester Marks Card",
            "Current Academic Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Accepts 1st & 2nd Yr Girls", "Rs 75,000 + Mentorship", "Aero/Mech/ECE/CSE Priority")
    ),
    Scheme(
        id = "vivo_kanyagyaan",
        name = "vivo KanyaGyaan Scholarship Program (Women STEM)",
        shortName = "vivo KanyaGyaan STEM",
        provider = "vivo India CSR (Buddy4Study Hosted)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study (vivo KanyaGyaan)",
        portalUrl = "https://www.buddy4study.com",
        benefitSummary = "Rs 60,000/yr (up to Rs 1.80 Lakhs over 3 years) + corporate mentorship for young women in 1st/2nd yr STEM UG (B.E./B.Tech, B.Sc, BCA, MBBS).",
        maxAnnualValueRupees = 60000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(
                EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL,
                EducationLevel.UG_GENERAL
            ),
            maxIncomeLakhs = 5.0,
            minMarksPercent = 70,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Open to Karnataka and All-India girl students in 1st or 2nd year full-time STEM UG (B.E./B.Tech, MBBS, B.Sc, BCA)",
                "Preference for NIRF-ranked / Government colleges (IISc, NITK, RVCE, BMSCE, Govt Engg/Medical)",
                "Minimum 70% in Class 10, Class 12 & latest semester; income <= Rs 5.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year UG STEM on Buddy4Study with >=70% marks.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN 2ND YEAR! vivo KanyaGyaan explicitly opens to both 1st-year and 2nd-year female STEM undergraduates.",
            missedFirstYearSteps = listOf(
                "Verify >=70% marks in 10th, 12th, and 1st-year UG.",
                "Apply on Buddy4Study with Govt/NIRF college bonafide and income <= Rs 5.0 LPA."
            ),
            portalTrapWarning = "Requires >=70% consistently—if your marks are 60%-69%, check Rolls-Royce Wings4Her or Kotak Kanya instead.",
            lateralEntryNote = "2nd-year DCET STEM students with >=70% Diploma score can apply."
        ),
        freshDocuments = listOf(
            "Class 10, Class 12 & Latest Marks Cards (>=70%)",
            "STEM College Admission & Fee Receipt",
            "Family Income Certificate (<= Rs 5.0 LPA)",
            "Aadhaar & Bank Details"
        ),
        renewalDocuments = listOf(
            "Latest Semester Marks Card (>=70%)",
            "Current Academic Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Girls 1st & 2nd Yr STEM", "Rs 60,000/yr x 3 Years", "Mentorship & Readiness")
    ),
    Scheme(
        id = "ey_nextgen_business",
        name = "EY NEXTGEN EDU & EY Scholarship Program",
        shortName = "EY Scholarship",
        provider = "Ernst & Young (EY India — Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "EY India / Buddy4Study",
        portalUrl = "https://www.ey.com/en_in/careers/ey-scholarship",
        benefitSummary = "Two tracks: Rs 15,000/yr for Class 11 students (income <= Rs 3L) OR Rs 1,00,000 + 2-month EY internship for Undergraduate students via business case challenge.",
        maxAnnualValueRupees = 100000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_GENERAL
            ),
            maxIncomeLakhs = null,
            minMarksPercent = 60,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Pan-India including Karnataka schools & colleges",
                "Track A (EY NEXTGEN EDU): Class 11 students with >=60% in Class 10 & income <= Rs 3.0 LPA (Rs 15,000)",
                "Track B (EY Scholarship Contest): Any UG student across India submitting a business case (Rs 1,00,000 + EY Internship)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in Class 11 (NEXTGEN EDU) or any UG year (EY Business Case Contest).",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE in ANY undergraduate year for the EY Scholarship Contest (Rs 1 Lakh + internship), regardless of 1st-year scholarships.",
            missedFirstYearSteps = listOf(
                "For UG: register for the EY Scholarship business case contest on Buddy4Study/EY.",
                "For I PUC (Class 11): apply to NEXTGEN EDU if family income <= Rs 3.0 LPA."
            ),
            portalTrapWarning = "EY UG Scholarship requires submitting an original business case idea—not just marksheets.",
            lateralEntryNote = "UG track is open to all undergraduate years including lateral entry."
        ),
        freshDocuments = listOf(
            "College / School ID & Previous Marks Card (>=60%)",
            "Family Income Certificate (<= Rs 3L for NEXTGEN EDU)",
            "Business Case Deck / Proposal (for EY UG Track)"
        ),
        renewalDocuments = listOf(
            "Single-cycle award (UG internship track)"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Rs 1L + EY Internship (UG)", "Class 11 Track (Rs 15K)", "Open to All Streams")
    ),
    Scheme(
        id = "kind_circle_merit",
        name = "Kind Circle Scholarship for Meritorious Students",
        shortName = "Kind Circle Merit",
        provider = "Kind Circle (Buddy4Study Hosted)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Kind Circle Official / Buddy4Study",
        portalUrl = "https://www.kindcircle.org",
        benefitSummary = "Need-based financial aid (starting from Rs 6,000 up to Rs 30,000+) across Class 1 to Post-Graduation for students facing financial hardship.",
        maxAnnualValueRupees = 30000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL,
                EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 6.0,
            minMarksPercent = 60,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Pan-India (Karnataka students across all courses and years fully eligible)",
                "Minimum 60% marks in previous academic exam",
                "Family annual income < Rs 6.0 LPA (some campaigns prioritize < Rs 3.0 LPA)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply anytime during active cohort on Buddy4Study.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR! Kind Circle accepts Fresh applications from students in any year from Class 11 through PG.",
            missedFirstYearSteps = listOf(
                "Fill out the Kind Circle scholarship form on Buddy4Study explaining your financial need.",
                "Attend the brief telephonic verification interview if shortlisted."
            ),
            portalTrapWarning = "Prepare clear fee receipts and a concise personal statement about financial hardship for the phone interview.",
            lateralEntryNote = "All continuing and lateral-entry students are eligible."
        ),
        freshDocuments = listOf(
            "Previous Class / Semester Marks Card (>=60%)",
            "Family Income Proof (< Rs 6.0 LPA)",
            "Current Year Fee Receipt & College ID",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Fresh application allowed in subsequent cycles with latest marks"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Class 1 to PG Eligible", "Any Study Year", "Karnataka Open")
    ),
    Scheme(
        id = "aditya_birla_capital",
        name = "Aditya Birla Capital Foundation Scholarship",
        shortName = "AB Capital CSR",
        provider = "Aditya Birla Capital Foundation (Buddy4Study Hosted)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study (AB Capital CSR)",
        portalUrl = "https://www.buddy4study.com/page/aditya-birla-capital-scholarship-program",
        benefitSummary = "Rs 25,000 (Class 9-12/Diploma), up to Rs 45,000 (UG General/Engg), and Rs 60,000 (PG) for meritorious students across India with family income <= Rs 6 LPA.",
        maxAnnualValueRupees = 60000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 6.0,
            minMarksPercent = 60,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Pan-India (Karnataka students eligible; priority for girl students in designated cohorts)",
                "Minimum 60% marks in previous academic year",
                "Family annual income <= Rs 6.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply during the active Buddy4Study window with previous year >=60% marks.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR! Students in 2nd/3rd year UG, Diploma, or PG can apply Fresh whenever the cycle opens.",
            missedFirstYearSteps = listOf(
                "Apply on Buddy4Study under Aditya Birla Capital Scholarship for your current level (PU/Diploma/UG/PG).",
                "Upload previous exam marks card (>=60%) and current year fee receipt."
            ),
            portalTrapWarning = "Check whether the active cycle is Girls-only or Open-to-all before submitting.",
            lateralEntryNote = "Diploma lateral entry students qualify under UG track."
        ),
        freshDocuments = listOf(
            "Previous Year Marks Card (>=60%)",
            "Family Income Certificate (<= Rs 6.0 LPA)",
            "Admission Proof & Current Year Fee Receipt",
            "Student Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Passed Marks Card (>=60%)",
            "Next Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("PU, Diploma, UG & PG", "Up to Rs 60,000/yr", "Income Cap Rs 6 LPA")
    ),
    Scheme(
        id = "indusind_educate_life",
        name = "IndusInd Bank 'Educate For Life' Scholarship",
        shortName = "IndusInd Educate Life",
        provider = "IndusInd Bank CSR (Buddy4Study Hosted)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study (IndusInd Bank)",
        portalUrl = "https://www.buddy4study.com/page/indusind-bank-educate-for-life-scholarship-program",
        benefitSummary = "Up to Rs 72,000 financial assistance for students in ANY year of general or professional graduation (B.E./B.Tech, MBBS, B.Com, B.Sc, BA) across India.",
        maxAnnualValueRupees = 72000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL,
                EducationLevel.UG_GENERAL
            ),
            maxIncomeLakhs = 6.0,
            minMarksPercent = 60,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Pan-India (Karnataka students in any year of UG degree fully eligible)",
                "Must have scored >=60% in Class 12 / II PUC",
                "Family annual income < Rs 6.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year UG via Buddy4Study with Class 12 marks >=60%.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY UG YEAR! Specifically supports students across all undergraduate years (1st, 2nd, 3rd, or 4th year).",
            missedFirstYearSteps = listOf(
                "Apply on Buddy4Study under IndusInd Bank Educate For Life.",
                "Upload Class 12 marks (>=60%), latest semester marks, and current year fee receipt."
            ),
            portalTrapWarning = "Covers genuine educational expenses up to Rs 72,000—upload itemized college tuition/hostel/book receipts.",
            lateralEntryNote = "2nd/3rd year lateral entry students in UG degrees are eligible."
        ),
        freshDocuments = listOf(
            "Class 12 / II PUC Marks Card (>=60%)",
            "Current Year College ID & Fee Receipts",
            "Family Income Certificate (< Rs 6.0 LPA)",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "One-time / annual cycle renewal based on latest marks"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Any Year of Graduation", "Up to Rs 72,000 Support", "Income < Rs 6 LPA")
    ),
    Scheme(
        id = "mahindra_empowerher",
        name = "Mahindra EmpowerHer Scholarship Program",
        shortName = "Mahindra EmpowerHer",
        provider = "Mahindra & Mahindra CSR (Buddy4Study Hosted)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study (Mahindra CSR)",
        portalUrl = "https://www.buddy4study.com/page/mahindra-empowerher-scholarship-program",
        benefitSummary = "Rs 5,500 scholarship grant for SC, ST & OBC girl students studying in Class 9-12 or general UG/PG courses (B.A., B.Sc., B.Com, M.A., M.Sc., M.Com).",
        maxAnnualValueRupees = 5500,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = setOf(
                StudentCategory.SC, StudentCategory.ST,
                StudentCategory.OBC_CAT1, StudentCategory.OBC_2A_3A_3B
            ),
            girlsOnly = true,
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_GENERAL,
                EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 4.0,
            minMarksPercent = 50,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Open to SC, ST & OBC girl students across India including Karnataka",
                "Covers Class 9-12 (PU) and General UG/PG degrees (BA/BSc/BCom/MA/MSc/MCom)",
                "Minimum 50% in previous year; annual family income <= Rs 4.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on Buddy4Study during open cycle with Caste & Income certificates.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR! SC/ST/OBC girl students in any year of PUC, Degree, or PG can apply.",
            missedFirstYearSteps = listOf(
                "Prepare Karnataka Caste certificate (SC/ST/OBC) and Income certificate (<= Rs 4L).",
                "Apply on Buddy4Study with >=50% previous exam marks."
            ),
            portalTrapWarning = "Restricted to SC/ST/OBC girls in General UG/PG & Class 9-12—does not cover B.Tech/MBBS.",
            lateralEntryNote = "Applies to any continuing year in general degree/PG."
        ),
        freshDocuments = listOf(
            "SC / ST / OBC Caste Certificate",
            "Family Income Certificate (<= Rs 4.0 LPA)",
            "Previous Year Marks Card (>=50%)",
            "College / School Admission Proof & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Re-apply in next cycle with updated marks card"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("SC/ST/OBC Girl Students", "50% Marks Cut-off", "PUC, Degree & PG")
    )
)
