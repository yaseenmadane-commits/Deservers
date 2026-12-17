package com.example.data

import com.example.model.*

internal val privateAndLoanSchemes: List<Scheme> = listOf(
    Scheme(
        id = "arivu_loan",
        name = "Arivu Education Loan Scheme (KMDC)",
        shortName = "Arivu Loan (KMDC)",
        provider = "Karnataka Minorities Development Corp (KMDC)",
        category = SchemeCategory.GOVT_LOAN,
        portalName = "KMDC Online Portal",
        portalUrl = "https://kmdconline.karnataka.gov.in",
        benefitSummary = "Rs 50,000 to Rs 5,00,000/year at nominal 2% service charge. Direct DBT to college account for KEA CET/NEET students.",
        maxAnnualValueRupees = 500000,
        isLoan = true,
        interestRateLabel = "2% Nominal Service Charge",
        collateralInfo = "Indemnity Bond + Surety (No property mortgage for CET/NEET slab)",
        repaymentInfo = "Repayment starts 6 months post-course. Renewal requires 12% deposit of previous year's loan.",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            minorityOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 8.0,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET),
            extraConditions = listOf(
                "Permanent Karnataka resident belonging to Religious Minority (Muslim, Christian, Jain, Sikh, Buddhist, Parsi)",
                "Family income <= Rs 8.0 LPA",
                "Admission strictly via KEA (CET / NEET) — MBBS/BDS up to Rs 5L/yr; B.E./B.Tech/B.Arch/Agri Rs 50k–1L/yr"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh Applicant on KMDC portal immediately after KEA CET/NEET seat allotment.",
            missedFirstYearMode = ApplicationMode.RENEWAL,
            missedFirstYearSimpleAnswer = "APPLY AS RENEWAL APPLICANT (NOT FRESH)! Even if you missed Arivu in your 1st year, when applying in 2nd/3rd/4th year you must use the Renewal workflow on KMDC—do NOT apply as a 1st-year Fresh applicant.",
            missedFirstYearSteps = listOf(
                "Select 'Renewal Application' (or continuing student option) on kmdconline.karnataka.gov.in.",
                "Enter your original 1st-year KEA CET / NEET Rank & Admission Order details.",
                "Upload 1st-year University Marks Card + Current Year Bonafide & College Fee Demand.",
                "Visit your District KMDC Office with physical Indemnity Bond & marks card if the portal asks for a prior loan ID (District Manager validates missed-1st-year continuing applicants)."
            ),
            portalTrapWarning = "CRITICAL PORTAL TRAP: Submitting as 'Fresh' when you are already in 2nd/3rd year causes rejection or mismatch with KEA academic year data. Note also: once sanctioned, next year's renewal requires 12% deposit of the previous year's disbursed loan.",
            lateralEntryNote = "Diploma lateral entry (DCET) students entering 2nd year B.E. apply with DCET allotment order via KMDC district verification."
        ),
        freshDocuments = listOf(
            "Religious Minority Caste & Income Certificate (RD No. <= Rs 8 LPA)",
            "Karnataka Domicile / 7-Year Study Proof",
            "KEA CET / NEET Allotment Order & Verification Slip",
            "SSLC & II PUC Marks Cards",
            "Indemnity Bond on Rs 200 E-Stamp Paper",
            "Aadhaar Card & College Bank Account Details"
        ),
        renewalDocuments = listOf(
            "KMDC Renewal Application Printout",
            "Previous Year / Semester Marks Cards (All Passed)",
            "Current Year College Fee Demand & Bonafide",
            "12% Repayment Challan (Only if loan was disbursed in previous year)",
            "Updated Indemnity / District KMDC Verification (If missed 1st year)"
        ),
        stackingGroup = "KA_GOVT_LOAN",
        highlights = listOf("Nominal 2% Service Charge", "MBBS up to Rs 5L/yr, BE up to Rs 1L/yr", "Missed 1st Yr -> Apply Renewal!")
    ),
    Scheme(
        id = "pm_vidyalaxmi",
        name = "Pradhan Mantri Vidyalaxmi (PM-Vidyalaxmi)",
        shortName = "PM-Vidyalaxmi",
        provider = "Ministry of Education, Govt of India",
        category = SchemeCategory.GOVT_LOAN,
        portalName = "PM-Vidyalaxmi Official Portal",
        portalUrl = "https://pmvidyalaxmi.co.in",
        benefitSummary = "Collateral-free & guarantor-free loans with no upper ceiling for Top 860 QHEIs + 3% interest subvention up to Rs 10L (income <= Rs 8 LPA).",
        maxAnnualValueRupees = 1000000,
        isLoan = true,
        interestRateLabel = "Max EBLR + 0.5% (3% Subvention <= 8 LPA)",
        collateralInfo = "100% Collateral-Free & Guarantor-Free (75% Govt Credit Guarantee up to Rs 7.5L)",
        repaymentInfo = "Moratorium: Course + 1 year. Tenure: Up to 15 years.",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 8.0,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Admitted on merit to Top 860 Quality Higher Education Institutions (NIRF Top 100 overall/domain, Top 200 State Govt HEIs, all Central HEIs)",
                "3% interest subvention applies for family income <= Rs 8 LPA on loans up to Rs 10 Lakhs",
                "Covers full tuition, hostel, laptop, mess & living expenses"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on pmvidyalaxmi.co.in with QHEI admission offer and fee schedule.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR (Apply Fresh). If you missed applying in 1st year, you can apply Fresh in 2nd, 3rd, or 4th year for remaining course fees and living expenses.",
            missedFirstYearSteps = listOf(
                "Verify your Karnataka college is in the Top 860 QHEI list (e.g., IISc, NITK Surathkal, IIT Dharwad, RVCE/MSRIT/BMSCE/UVCE if NIRF ranked).",
                "Obtain remaining-years fee structure from your college.",
                "Apply Fresh on PM-Vidyalaxmi portal and upload Income Certificate (<= Rs 8 LPA) for the 3% subvention."
            ),
            portalTrapWarning = "Students already availing full interest subsidy under PM-USP CSIS cannot simultaneously claim the 3% PM-Vidyalaxmi subvention on the same loan.",
            lateralEntryNote = "Eligible in 2nd year lateral entry if admitted on merit to a listed QHEI."
        ),
        freshDocuments = listOf(
            "QHEI Merit Admission Offer Letter",
            "Official College Fee Structure (Tuition + Hostel + Laptop)",
            "Family Income Certificate (<= Rs 8 LPA for 3% subvention)",
            "Student & Co-applicant Aadhaar & PAN",
            "Previous Marks Cards (10th, 12th, Current Semesters if 2nd yr+)"
        ),
        renewalDocuments = listOf(
            "Annual Semester Promotion Marks Card (Disbursement Tranche)",
            "Next Year Fee Demand Letter from College"
        ),
        stackingGroup = "CENTRAL_GOVT_LOAN",
        highlights = listOf("No Collateral / No Guarantor", "3% Interest Subvention <= 8 LPA", "Covers Top 860 QHEIs")
    ),
    Scheme(
        id = "pm_usp_csis",
        name = "PM-USP Central Sector Interest Subsidy (CSIS)",
        shortName = "PM-USP CSIS (0% Interest)",
        provider = "Ministry of Education, Govt of India",
        category = SchemeCategory.GOVT_LOAN,
        portalName = "Canara Bank / PM-Vidyalaxmi",
        portalUrl = "https://pmvidyalaxmi.co.in",
        benefitSummary = "100% Full Interest Subvention during moratorium period (Course + 1 year) on education loans up to Rs 10 Lakhs.",
        maxAnnualValueRupees = 150000,
        isLoan = true,
        interestRateLabel = "0% Effective Interest During Moratorium",
        collateralInfo = "No collateral required up to Rs 7.5L under CGFSEL",
        repaymentInfo = "Govt pays 100% interest during Course + 1 yr moratorium; student repays principal + post-moratorium interest.",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 4.5,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Family income <= Rs 4.5 LPA (valid state-issued Income Certificate mandatory)",
                "Pursuing technical/professional degree in NAAC/NBA accredited HEI in India",
                "Can apply through any Scheduled Commercial Bank (SBI, Canara, BOB, etc.)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Submit Income Certificate (<= Rs 4.5 LPA) to your bank when taking an IBA Model Education Loan.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE EVEN IF TAKEN IN 2ND/3RD YEAR. As soon as your bank sanctions an education loan in 2nd or 3rd year, submit your <= Rs 4.5 LPA Income Certificate to claim CSIS for the remaining moratorium.",
            missedFirstYearSteps = listOf(
                "Ensure your college course is NAAC/NBA accredited.",
                "Get a valid Tahsildar/NadaKacheri Income Certificate <= Rs 4.5 LPA.",
                "Submit CSIS claim form at your bank branch (Canara Bank is nodal agency) before March annual window."
            ),
            portalTrapWarning = "CSIS is NOT automatic—you must submit your Income Certificate every year to your bank branch so they upload it to the Canara Bank CSIS portal.",
            lateralEntryNote = "Fully eligible for Diploma lateral entry degree loans."
        ),
        freshDocuments = listOf(
            "Sanctioned Education Loan Account Number",
            "Tahsildar / Revenue Income Certificate (<= Rs 4.5 LPA)",
            "College NAAC/NBA Accreditation & Bonafide Proof",
            "Aadhaar & Student Admission Order"
        ),
        renewalDocuments = listOf(
            "Annual Continuation Certificate from College",
            "Current Academic Year Income Certificate (if asked by bank)"
        ),
        stackingGroup = "CENTRAL_LOAN_SUBSIDY",
        highlights = listOf("100% Moratorium Interest Paid", "Income <= Rs 4.5 LPA", "Works with SBI / BOB / Canara")
    ),
    Scheme(
        id = "dbcdc_arivu_obc",
        name = "D. Devaraj Urs Backward Classes Education Loan",
        shortName = "DBCDC OBC Loan",
        provider = "D. Devaraj Urs Backward Classes Dev Corp, Karnataka",
        category = SchemeCategory.GOVT_LOAN,
        portalName = "Seva Sindhu / DBCDC",
        portalUrl = "https://dbcdc.karnataka.gov.in",
        benefitSummary = "Low-interest education loan (2%–4% ROI) for Karnataka OBC students (Cat-1, 2A, 3A, 3B) in professional or foreign courses.",
        maxAnnualValueRupees = 200000,
        isLoan = true,
        interestRateLabel = "2% to 4% Annual Interest",
        collateralInfo = "Personal surety / indemnity bond for domestic; collateral for foreign study",
        repaymentInfo = "Repayment begins 6–12 months after course completion.",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = setOf(StudentCategory.OBC_CAT1, StudentCategory.OBC_2A_3A_3B),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.PG_MASTERS, EducationLevel.ABROAD),
            maxIncomeLakhs = 3.5,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Permanent Karnataka resident belonging to Backward Classes (Cat-1, 2A, 3A, 3B)",
                "Annual family income <= Rs 3.5 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on Seva Sindhu / DBCDC portal when district notification opens.",
            missedFirstYearMode = ApplicationMode.RENEWAL,
            missedFirstYearSimpleAnswer = "If continuing in 2nd/3rd year, select Renewal / Continuing Student option on DBCDC portal or apply with previous semester marks + district office verification.",
            missedFirstYearSteps = listOf(
                "Check active district DBCDC notification on dbcdc.karnataka.gov.in.",
                "Carry 1st-year marks card and current year fee receipt to the District Backward Classes Office."
            ),
            portalTrapWarning = "Check whether your sub-caste falls under DBCDC or separate Nigama (e.g., Vishwakarma, Uppara, Maratha corporations).",
            lateralEntryNote = "Eligible with DCET admission proof."
        ),
        freshDocuments = listOf(
            "OBC Caste & Income Certificate (RD No. <= Rs 3.5 LPA)",
            "Karnataka Residence Proof",
            "KEA CET/NEET Admission Order & Marks Cards",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Previous Year Marks Card",
            "Current Year Fee Receipt & Bonafide"
        ),
        stackingGroup = "KA_GOVT_LOAN",
        highlights = listOf("2%–4% Concessional Rate", "For KA OBC Cat-1/2A/3A/3B", "Domestic & Foreign Options")
    ),
    Scheme(
        id = "sitaram_jindal",
        name = "Sitaram Jindal Foundation Scholarship",
        shortName = "Sitaram Jindal",
        provider = "Sitaram Jindal Foundation (Private Trust, Bengaluru)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Jindal Foundation",
        portalUrl = "https://www.sitaramjindalfoundation.org",
        benefitSummary = "Monthly/annual financial stipend scaled to Diploma, UG, and PG course levels across India (HQ in Bengaluru).",
        maxAnnualValueRupees = 38400,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 2.5,
            minMarksPercent = 65,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Min 70% (Boys) / 65% (Girls) in previous exam (relaxed for Karnataka rural/hostel categories)",
                "Strictly non-salaried parent background (income <= Rs 2.5 LPA; Rs 4 LPA for salaried in specific categories)",
                "Accepted year-round (no strict annual deadline cutoff!)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply offline/online via Sitaram Jindal Foundation form attested by Principal.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR! Sitaram Jindal accepts Fresh applications in 1st, 2nd, 3rd, or final year — missing 1st year does NOT hurt you.",
            missedFirstYearSteps = listOf(
                "Download the Sitaram Jindal Foundation application form.",
                "Get Principal attestation on marks cards (min 70% Boys / 65% Girls) and parent non-salaried income proof.",
                "Send documents by post to Sitaram Jindal Foundation, Bengaluru."
            ),
            portalTrapWarning = "Once awarded, you CANNOT re-apply Fresh; subsequent years must follow Jindal's renewal progress form.",
            lateralEntryNote = "Eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Filled Jindal Application Form (Principal Attested)",
            "Previous Year Marks Card (>=70% Boys / >=65% Girls)",
            "Income Certificate & Non-Salaried Parent Proof",
            "Hostel / Fee Paid Receipt & Bank Details"
        ),
        renewalDocuments = listOf(
            "Jindal Renewal Form with Sanction Number",
            "Previous Semester Marks Card"
        ),
        stackingGroup = "PRIVATE_CSR_OPEN",
        highlights = listOf("Open Year-Round", "Eligible in 2nd/3rd/4th Yr", "Bengaluru Based Trust")
    ),
    Scheme(
        id = "infosys_stem",
        name = "Infosys Foundation STEM Stars Scholarship",
        shortName = "Infosys STEM Stars",
        provider = "Infosys Foundation",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Infosys Foundation",
        portalUrl = "https://www.infosys.org/infosys-foundation",
        benefitSummary = "Full tuition assistance (up to Rs 1,00,000/yr) plus professional mentorship for economically weaker STEM students.",
        maxAnnualValueRupees = 100000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL),
            maxIncomeLakhs = 8.0,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Indian nationals pursuing STEM (Science, Tech, Engineering, Math, MBBS) in NIRF-accredited institutes",
                "Family income <= Rs 8.0 LPA",
                "Primarily supports girl students entering accredited STEM UG degrees"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh in 1st year of NIRF-accredited STEM UG degree.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year Entry Cohort Only. If you missed 1st year, apply for Bharti Airtel Scholarship, FFE alternatives, or Sitaram Jindal.",
            missedFirstYearSteps = listOf(
                "Verify if your college is NIRF top-ranked; if in 2nd year, pivot to HDFC Parivartan or Sitaram Jindal."
            ),
            portalTrapWarning = "Must maintain CGPA >= 7.0 or pass all subjects in 1st attempt for annual renewal.",
            lateralEntryNote = "1st year UG entry only."
        ),
        freshDocuments = listOf(
            "12th / II PUC Marks Card & Entrance Rank",
            "NIRF Institution Admission Proof & Fee Receipt",
            "Family Income Certificate (<= Rs 8 LPA)",
            "Aadhaar, PAN & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Annual Transcript (No Backlogs)",
            "Current Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR_STEM",
        highlights = listOf("Up to Rs 1 Lakh/yr", "Includes Infosys Mentorship", "NIRF Accredited Colleges")
    ),
    Scheme(
        id = "ffe_merit",
        name = "Foundation for Excellence (FFE) Merit Scholarship",
        shortName = "FFE Merit (BE/MBBS/Law)",
        provider = "Foundation for Excellence (India Trust, Bengaluru)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "FFE India",
        portalUrl = "https://ffe.org",
        benefitSummary = "Full or partial tuition fee reimbursement throughout course duration + soft skills, English, and tech training.",
        maxAnnualValueRupees = 60000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 3.0,
            minMarksPercent = 70,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Bright 1st year B.E./B.Tech, MBBS, or 5-yr Integrated Law students",
                "Family income <= Rs 3.0 LPA",
                "High KCET / JEE / NEET / CLAT merit rank"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply strictly in 1st year with KCET/JEE/NEET rank and Facilitator verification.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "STRICTLY 1ST YEAR ONLY. FFE does not accept Fresh applications from 2nd/3rd/4th year students.",
            missedFirstYearSteps = listOf(
                "If you are in 2nd year+, choose Sitaram Jindal, HDFC Parivartan ECSS, or Bharti Airtel."
            ),
            portalTrapWarning = "Requires an FFE Volunteer Facilitator interview + parent income verification.",
            lateralEntryNote = "1st year direct admission only."
        ),
        freshDocuments = listOf(
            "II PUC / 12th Marks Card (>=70%)",
            "KCET / JEE / NEET Rank Card & Allotment Order",
            "Income Certificate (<= Rs 3.0 LPA) & Parent Bank Statement",
            "College Fee Receipt & Hostel/Mess Receipts"
        ),
        renewalDocuments = listOf(
            "Semester Marks Cards (Passed all subjects)",
            "FFE Renewal Form & Next Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR_STEM",
        highlights = listOf("Full Course Duration Aid", "Soft Skills + Tech Training", "Bengaluru HQ")
    ),
    Scheme(
        id = "idfc_first_bank",
        name = "IDFC FIRST Bank Education Scholarship",
        shortName = "IDFC FIRST (Rs 1 Lakh)",
        provider = "IDFC FIRST Bank CSR",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "IDFC FIRST CSR",
        portalUrl = "https://www.idfcfirstbank.com/csr-activities",
        benefitSummary = "Rs 1,00,000 per annum towards tuition and academic expenses via direct college disbursement.",
        maxAnnualValueRupees = 100000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 6.0,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Enrolled in 1st year Engineering (UG) or full-time MBA",
                "Family income <= Rs 6.0 LPA",
                "Direct college fee disbursement"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year right after admission confirmation.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year Cohort Only. If you missed 1st year, you cannot apply fresh in 2nd year for IDFC FIRST.",
            missedFirstYearSteps = listOf(
                "Explore PM-Vidyalaxmi or HDFC Parivartan ECSS for 2nd year+ coverage."
            ),
            portalTrapWarning = "Disbursement goes directly to the college account—students with 100% govt fee waiver are not eligible for duplicate tuition.",
            lateralEntryNote = "1st year admission only."
        ),
        freshDocuments = listOf(
            "1st Year Admission Offer Letter",
            "Family Income Certificate (<= Rs 6.0 LPA)",
            "College Fee Structure & Bank Details",
            "Aadhaar & PAN"
        ),
        renewalDocuments = listOf(
            "2nd Year Promotion Marks Card",
            "College Fee Demand"
        ),
        stackingGroup = "PRIVATE_CSR_STEM",
        highlights = listOf("Rs 1,00,000/yr Tuition", "Direct College Disbursement", "Engineering & MBA")
    ),
    Scheme(
        id = "siemens_india",
        name = "Siemens India Scholarship (KA Govt Engg)",
        shortName = "Siemens India Scholarship",
        provider = "Siemens India CSR",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Siemens Scholarship",
        portalUrl = "https://www.siemens.com/in/en/company/sustainability/corporate-citizenship/siemens-scholarship-program.html",
        benefitSummary = "Full tuition reimbursement + allowance for books, hostel, soft skills training, and Siemens internship/placement preference.",
        maxAnnualValueRupees = 120000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING),
            maxIncomeLakhs = 2.0,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET),
            extraConditions = listOf(
                "1st year students in Government Engineering Colleges in Karnataka (excludes IITs/NITs)",
                "Family income <= Rs 2.0 LPA",
                "50% seats reserved for girls; age <= 20 yrs"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year B.E. at a Karnataka Government Engineering College (e.g., UVCE, GEC Hassan/Mandya/Kushalnagar/etc.).",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "STRICTLY 1ST YEAR ONLY. Siemens builds a 4-year mentorship cohort starting Semester 1; 2nd year students cannot apply fresh.",
            missedFirstYearSteps = listOf(
                "If in 2nd year at a Karnataka Govt Engg college, apply for SSP Post-Matric, Bharti Airtel, or Sitaram Jindal."
            ),
            portalTrapWarning = "Excludes Private Aided/Private Unaided colleges and IITs/NITs—must be a State Government Engineering College.",
            lateralEntryNote = "1st year entry only."
        ),
        freshDocuments = listOf(
            "10th & II PUC Marks Cards (>=60%)",
            "Govt Engineering College Admission Proof",
            "Family Income Certificate (<= Rs 2.0 LPA)",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "All Semesters Passed Without Backlogs",
            "Siemens Training Attendance"
        ),
        stackingGroup = "PRIVATE_CSR_STEM",
        highlights = listOf("Tuition + Books + Hostel", "Siemens Internship Preference", "KA Govt Engg Colleges")
    ),
    Scheme(
        id = "bharti_airtel",
        name = "Bharti Airtel Scholarship Program",
        shortName = "Bharti Airtel (100% Fee)",
        provider = "Bharti Airtel Foundation",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Bharti Airtel Foundation",
        portalUrl = "https://bhartifoundation.org/bharti-airtel-scholarship",
        benefitSummary = "100% course fee funding + laptop allowance for underprivileged tech students (CSE, IT, AI/ML, ECE).",
        maxAnnualValueRupees = 200000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING),
            maxIncomeLakhs = 8.5,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Technology streams (CSE, IT, AI/ML, Data Science, ECE, Telecom) in top NIRF 50 institutes",
                "Family income <= Rs 8.5 LPA",
                "Scholars pledge to voluntarily support 1 underprivileged student in future"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year of eligible B.Tech/B.E. tech stream.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year Entry Cohort Only (for top NIRF 50 tech institutes). If in 2nd year+, check HDFC Parivartan or PM-Vidyalaxmi.",
            missedFirstYearSteps = listOf(
                "Check current year NIRF Top 50 Engineering eligibility; if in 2nd year, apply for PM-Vidyalaxmi or Sitaram Jindal."
            ),
            portalTrapWarning = "Includes a moral pledge (non-financial during study) to mentor/support 1 future student after graduation.",
            lateralEntryNote = "1st year entry only."
        ),
        freshDocuments = listOf(
            "Admission Letter (CSE/IT/AI/ECE in Top NIRF 50)",
            "Family Income Certificate (<= Rs 8.5 LPA)",
            "Fee Structure & Bank Details",
            "12th Marks Card & Aadhaar"
        ),
        renewalDocuments = listOf(
            "Annual Academic Promotion Proof",
            "Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR_STEM",
        highlights = listOf("100% Tuition + Hostel/Mess", "Free Laptop Support", "CSE / AI-ML / ECE Focus")
    ),
    Scheme(
        id = "hdfc_parivartan",
        name = "HDFC Bank Parivartan's ECSS Scholarship",
        shortName = "HDFC Parivartan ECSS",
        provider = "HDFC Bank CSR",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "HDFC Parivartan ECSS Portal",
        portalUrl = "https://www.parivartanecss.com",
        benefitSummary = "Up to Rs 75,000/year for meritorious students or families facing sudden financial crisis (job loss, medical emergency).",
        maxAnnualValueRupees = 75000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 2.5,
            minMarksPercent = 55,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Students in Class 1–12, Diploma, UG, or PG across India",
                "Minimum 55% in previous exam & family income <= Rs 2.5 LPA",
                "Special priority for sudden family crisis (job loss, bereavement, medical emergency)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh during annual HDFC Parivartan ECSS window (July–Oct).",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR (Apply Fresh)! You can apply Fresh in 2nd, 3rd, or 4th year—especially if facing financial hardship or crisis.",
            missedFirstYearSteps = listOf(
                "Gather previous year marks card (>=55%) and current year admission/fee receipt.",
                "If applying under Crisis category, attach hospital bills, job loss letter, or death certificate.",
                "Submit Fresh application during the annual ECSS cycle."
            ),
            portalTrapWarning = "Each academic year's ECSS cycle requires fresh evaluation against crisis/merit priority.",
            lateralEntryNote = "Fully eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Previous Year Marks Card (>=55%)",
            "Income Proof (<= Rs 2.5 LPA) or Crisis Proof Documents",
            "Current Year Fee Receipt & Bonafide",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Re-apply in annual cycle with updated marks card & fee receipt"
        ),
        stackingGroup = "PRIVATE_CSR_OPEN",
        highlights = listOf("Up to Rs 75,000/yr", "Open to 2nd/3rd/4th Yr", "Crisis & Merit Categories")
    ),
    Scheme(
        id = "dharmasthala_suguna",
        name = "Sri Dharmasthala Suguna Nidhi Scheme",
        shortName = "Dharmasthala Suguna Nidhi",
        provider = "Shri Kshethra Dharmasthala Rural Development Trust",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "SKDRDP Karnataka",
        portalUrl = "https://skdrdpindia.org",
        benefitSummary = "Annual financial scholarship aid for rural and underprivileged school & professional college students in Karnataka.",
        maxAnnualValueRupees = 25000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 3.0,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Karnataka rural & underprivileged students (priority for SKDRDP self-help group families)",
                "Engineering, Medical, Diploma, and Degree students"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply through nearest SKDRDP Taluk / Project Office in Karnataka.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR (Apply Fresh). Students in 2nd/3rd/4th year can apply fresh via their local SKDRDP taluk office.",
            missedFirstYearSteps = listOf(
                "Contact your Taluk SKDRDP Seva Pratinidhi / Project Office.",
                "Submit college bonafide, previous marks card, and parent SHG/income details."
            ),
            portalTrapWarning = "Applications are processed locally via Karnataka Taluk SKDRDP offices—watch taluk notice deadlines.",
            lateralEntryNote = "Eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Karnataka Residence & Income Proof",
            "Previous Year Marks Card",
            "College Bonafide & Fee Receipt",
            "SKDRDP Pragathibandhu / SHG Member Card (if applicable)",
            "Bank Passbook & Aadhaar"
        ),
        renewalDocuments = listOf(
            "Previous Year Marks Card",
            "Current Year Fee Receipt & SKDRDP Renewal Form"
        ),
        stackingGroup = "PRIVATE_CSR_KA",
        highlights = listOf("Rural Karnataka Focus", "All Castes Eligible", "Apply via SKDRDP Taluk Office")
    ),
    Scheme(
        id = "reliance_foundation",
        name = "Reliance Foundation UG & PG Scholarship",
        shortName = "Reliance Foundation",
        provider = "Reliance Foundation",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Reliance Scholarships",
        portalUrl = "https://www.scholarships.reliancefoundation.org",
        benefitSummary = "Up to Rs 2,00,000 (UG over course) or Rs 6,00,000 (PG in AI/CS/Tech) + alumni leadership network.",
        maxAnnualValueRupees = 150000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_GENERAL, EducationLevel.UG_MEDICAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 15.0,
            minMarksPercent = 60,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "1st year UG (any stream; preference < Rs 2.5 LPA, cap <= Rs 15 LPA) or 1st year PG (AI, CS, Biotech, Renewable Energy)",
                "Requires passing online Aptitude Test"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year + take the mandatory online Reliance Aptitude Test.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "1st Year UG/PG Entry Only. Cannot apply fresh in 2nd year UG (you can apply later in 1st year PG!).",
            missedFirstYearSteps = listOf(
                "If in 2nd year+ UG, bookmark this for 1st year PG (Rs 6 Lakh grant) and apply to Sitaram Jindal or HDFC Parivartan now."
            ),
            portalTrapWarning = "Application is incomplete without completing the timed online Aptitude Test.",
            lateralEntryNote = "1st year entry only."
        ),
        freshDocuments = listOf(
            "12th Marks Card (>=60%) / GATE Score (for PG)",
            "1st Year Admission Proof",
            "Family Income Certificate (<= Rs 15 LPA)",
            "Aptitude Test Completion"
        ),
        renewalDocuments = listOf(
            "Annual Academic Progression Proof"
        ),
        stackingGroup = "PRIVATE_CSR_OPEN",
        highlights = listOf("Up to Rs 2L UG / Rs 6L PG", "All Streams Eligible", "Income Cap Rs 15 LPA")
    ),
    Scheme(
        id = "sbi_student_loan",
        name = "State Bank of India (SBI) Student / Scholar Loan",
        shortName = "SBI Education Loan",
        provider = "State Bank of India (Public Sector Bank)",
        category = SchemeCategory.BANK_NBFC_LOAN,
        portalName = "SBI / PM-Vidyalaxmi",
        portalUrl = "https://sbi.co.in/web/personal-banking/loans/education-loans",
        benefitSummary = "Lowest bank ROI starting 8.15%. Up to Rs 7.5L unsecured (higher for premier institutes) and up to Rs 1.5 Crore with collateral.",
        maxAnnualValueRupees = 1500000,
        isLoan = true,
        interestRateLabel = "Starts from 8.15% p.a.",
        collateralInfo = "No collateral up to Rs 7.5L (CGFSEL); higher unsecured up to Rs 50L for SBI Scholar List colleges (IISc, NITK, etc.)",
        repaymentInfo = "Processing: Rs 10,000 + GST (often waived for Scholar list). Moratorium: Course + 1 yr; up to 15 yrs tenure.",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS, EducationLevel.ABROAD),
            maxIncomeLakhs = null,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Confirmed admission in recognized Indian or foreign institution",
                "Co-applicant (parent/guardian) required",
                "Pair with PM-USP CSIS if family income <= Rs 4.5 LPA for 0% moratorium interest"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply at nearest SBI branch or via PM-Vidyalaxmi portal with admission offer.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR (Apply Fresh). You can apply for an SBI Student Loan in 2nd, 3rd, or 4th year to cover remaining tuition and hostel fees.",
            missedFirstYearSteps = listOf(
                "Request a 'Remaining Years Fee Structure' letter from your college.",
                "Submit 1st-year marks card + Bonafide + Co-applicant KYC/income proof at SBI or via PM-Vidyalaxmi.",
                "If income <= Rs 4.5 LPA, attach CSIS Income Certificate simultaneously."
            ),
            portalTrapWarning = "Already paid 1st-year fees cannot usually be reimbursed after 6+ months—apply for remaining years' fees.",
            lateralEntryNote = "Fully eligible for Diploma lateral entry."
        ),
        freshDocuments = listOf(
            "College Admission Letter & Fee Schedule",
            "10th, 12th & Existing Semester Marks Cards",
            "Student & Co-applicant Aadhaar, PAN & Address Proof",
            "Parent Income Proof (ITR / Salary Slip / Tahsildar Cert for CSIS)"
        ),
        renewalDocuments = listOf(
            "Semester Marks Card & Next Year Fee Demand for Tranche Release"
        ),
        stackingGroup = "COMMERCIAL_BANK_LOAN",
        highlights = listOf("Starts 8.15% Lowest ROI", "No Collateral up to Rs 7.5L", "Eligible in Any Year")
    ),
    Scheme(
        id = "bob_edu_loan",
        name = "Bank of Baroda (BOB) Vidya / Scholar Loan",
        shortName = "BOB Education Loan",
        provider = "Bank of Baroda (Public Sector Bank)",
        category = SchemeCategory.BANK_NBFC_LOAN,
        portalName = "Bank of Baroda / PM-Vidyalaxmi",
        portalUrl = "https://www.bankofbaroda.in/personal-banking/loans/education-loan",
        benefitSummary = "Starts from 8.55% ROI. Up to Rs 7.5L unsecured and up to Rs 1.5 Crore with collateral.",
        maxAnnualValueRupees = 1500000,
        isLoan = true,
        interestRateLabel = "Starts from 8.55% p.a.",
        collateralInfo = "No collateral up to Rs 7.5L; up to Rs 1.5 Crore with collateral",
        repaymentInfo = "Processing fee: Rs 10,000 + GST or 1% (whichever is lower). Tenure up to 15 years.",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS, EducationLevel.ABROAD),
            maxIncomeLakhs = null,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "0.50% interest concession often available for girl students",
                "Zero processing fee for premier listed institutions"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online via BOB portal or PM-Vidyalaxmi.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR. Apply Fresh in 2nd/3rd/4th year for remaining course fee coverage.",
            missedFirstYearSteps = listOf(
                "Get remaining-year fee demand letter and previous semester transcripts.",
                "Apply via Bank of Baroda Vidya Lakshmi / PM-Vidyalaxmi."
            ),
            portalTrapWarning = "Check premier institute list (Baroda Scholar) for higher unsecured limit & lower ROI.",
            lateralEntryNote = "Eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Admission Letter & Fee Schedule",
            "Student & Parent KYC (PAN, Aadhaar)",
            "Parent Income Proof & Past Marks Cards"
        ),
        renewalDocuments = listOf(
            "Semester Pass Proof & College Fee Demand"
        ),
        stackingGroup = "COMMERCIAL_BANK_LOAN",
        highlights = listOf("Starts 8.55% ROI", "Lower Processing Fee Option", "Up to Rs 1.5 Cr Secured")
    ),
    Scheme(
        id = "canara_bank_loan",
        name = "Canara Bank Vidya Turant / Nodal Loan",
        shortName = "Canara Bank Loan",
        provider = "Canara Bank (HQ Bengaluru — PM-Vidyalaxmi Nodal Bank)",
        category = SchemeCategory.BANK_NBFC_LOAN,
        portalName = "Canara Bank / PM-Vidyalaxmi",
        portalUrl = "https://canarabank.com/education-loan",
        benefitSummary = "Starts from 8.60% ROI. Up to Rs 7.5L unsecured and up to 100% course cost secured. Nodal bank for PM-Vidyalaxmi & CSIS.",
        maxAnnualValueRupees = 1500000,
        isLoan = true,
        interestRateLabel = "Starts from 8.60% p.a.",
        collateralInfo = "No collateral up to Rs 7.5L; up to 100% course cost with collateral",
        repaymentInfo = "Processing fee: Rs 10,000 + GST. Nodal bank processing PM-USP CSIS subsidies.",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS, EducationLevel.ABROAD),
            maxIncomeLakhs = null,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Extensive branch network across every Karnataka district",
                "Nodal bank for PM-USP CSIS & PM-Vidyalaxmi"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply at any Karnataka Canara Bank branch or via PM-Vidyalaxmi.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR. Apply Fresh in 2nd/3rd/4th year with remaining fee structure; also eligible for CSIS if income <= Rs 4.5 LPA.",
            missedFirstYearSteps = listOf(
                "Collect remaining-year fee structure from college.",
                "Apply at Canara Bank branch near home/college with Co-applicant."
            ),
            portalTrapWarning = "Because Canara Bank is the CSIS nodal bank, processing CSIS subsidy is often smoother here.",
            lateralEntryNote = "Eligible in 2nd year lateral entry."
        ),
        freshDocuments = listOf(
            "Admission Order & Fee Structure",
            "Previous Marks Cards & Bonafide",
            "Student & Parent Aadhaar, PAN & Income Proof"
        ),
        renewalDocuments = listOf(
            "Semester Marks Card & Next Fee Demand"
        ),
        stackingGroup = "COMMERCIAL_BANK_LOAN",
        highlights = listOf("Starts 8.60% ROI", "Bengaluru HQ & Nodal Bank", "Up to 100% Course Cost")
    ),
    Scheme(
        id = "icici_axis_loan",
        name = "ICICI Bank / Axis Bank Education Loan",
        shortName = "ICICI / Axis Fast Loan",
        provider = "ICICI Bank / Axis Bank (Private Commercial Banks)",
        category = SchemeCategory.BANK_NBFC_LOAN,
        portalName = "ICICI / Axis Edu Loan",
        portalUrl = "https://www.icicibank.com/personal-banking/loans/education-loan",
        benefitSummary = "9.99% – 10.85% ROI with higher unsecured limits (Rs 7.5L – Rs 40 Lakhs) and faster approval in 2–6 days.",
        maxAnnualValueRupees = 2500000,
        isLoan = true,
        interestRateLabel = "9.99% – 10.85% p.a.",
        collateralInfo = "Rs 7.5L – Rs 40 Lakhs Unsecured; up to Rs 1.5 Crore Secured",
        repaymentInfo = "Processing fee: 1% – 2% of loan amount. Fast sanction (2–6 days).",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.PG_MASTERS, EducationLevel.ABROAD),
            maxIncomeLakhs = null,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Co-applicant regular income proof (Salary/ITR) needed for unsecured > Rs 7.5L",
                "Ideal for urgent fee deadlines & management/private merit seats"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online for digital sanction in 2–6 days.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR. Apply Fresh in 2nd/3rd/4th year for fast tuition/hostel sanction.",
            missedFirstYearSteps = listOf(
                "Submit college fee demand, marks cards, and co-applicant 6-month bank statement + ITR."
            ),
            portalTrapWarning = "Check whether processing fee is refundable if you later switch to a public sector bank.",
            lateralEntryNote = "Eligible in any year."
        ),
        freshDocuments = listOf(
            "Admission Letter & Fee Schedule",
            "Co-applicant Income Proof (ITR/Salary Slips/Bank Statement)",
            "Student & Co-applicant KYC"
        ),
        renewalDocuments = listOf(
            "Semester Result & Tranche Fee Invoice"
        ),
        stackingGroup = "COMMERCIAL_BANK_LOAN",
        highlights = listOf("Fast 2–6 Day Approval", "Rs 7.5L–40L Unsecured", "Eligible Any Year")
    ),
    Scheme(
        id = "hdfc_credila",
        name = "HDFC Credila Education Loan (NBFC)",
        shortName = "HDFC Credila (NBFC)",
        provider = "HDFC Credila Financial Services",
        category = SchemeCategory.BANK_NBFC_LOAN,
        portalName = "HDFC Credila",
        portalUrl = "https://www.hdfccredila.com",
        benefitSummary = "Starts from 10.00% ROI. Up to Rs 50 Lakhs unsecured / Rs 1.0 Crore secured, with doorstep service & pre-admit sanction.",
        maxAnnualValueRupees = 3000000,
        isLoan = true,
        interestRateLabel = "Starts from 10.00% p.a.",
        collateralInfo = "Up to Rs 50 Lakhs Unsecured; up to Rs 1.0 Crore Secured",
        repaymentInfo = "Processing fee: 1% – 1.5% + GST. Section 80E tax benefit eligible!",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.PG_MASTERS, EducationLevel.ABROAD),
            maxIncomeLakhs = null,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Specializes in study-abroad & premier domestic loans",
                "Offers pre-admission sanction letter for visa/university proof",
                "100% Section 80E interest tax deduction eligible"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online for doorstep document pickup and pre-admit sanction.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR. Apply Fresh in 2nd/3rd/4th year or mid-course abroad.",
            missedFirstYearSteps = listOf(
                "Provide current university transcripts, fee balance letter, and co-applicant financials."
            ),
            portalTrapWarning = "NBFC loans do NOT qualify for PM-USP CSIS 0% subsidy (CSIS applies only to Scheduled Commercial Banks).",
            lateralEntryNote = "Eligible in any year."
        ),
        freshDocuments = listOf(
            "University Offer / Enrollment & Fee Structure",
            "Co-applicant Income Proof (ITR / Payslips)",
            "Passport / GRE / IELTS (if abroad) & KYC"
        ),
        renewalDocuments = listOf(
            "Semester Transcript & Next Tuition Invoice"
        ),
        stackingGroup = "NBFC_LOAN",
        highlights = listOf("Up to Rs 50L Unsecured", "Pre-Admit Sanction & Doorstep", "Sec 80E Tax Eligible")
    ),
    Scheme(
        id = "avanse_auxilo_incred",
        name = "Avanse / Auxilo / InCred Education Loans (NBFC)",
        shortName = "Avanse / Auxilo / InCred",
        provider = "Avanse / Auxilo / InCred Financial Services",
        category = SchemeCategory.BANK_NBFC_LOAN,
        portalName = "NBFC Edu Partners",
        portalUrl = "https://www.avanse.com",
        benefitSummary = "10.50% – 12.50% ROI. Up to Rs 50L–80L unsecured / Rs 1 Crore+ secured, covering 100% expenses including living & travel.",
        maxAnnualValueRupees = 3500000,
        isLoan = true,
        interestRateLabel = "10.50% – 12.50% p.a.",
        collateralInfo = "Up to Rs 50L–80L Unsecured; Rs 1.0 Crore+ Secured",
        repaymentInfo = "Processing fee: 1% – 1.5%. 100% expense coverage (tuition + living + travel).",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL, EducationLevel.PG_MASTERS, EducationLevel.ABROAD),
            maxIncomeLakhs = null,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Covers 100% cost of attendance including living, laptop, and airfare",
                "Higher unsecured caps for STEM & MBA admits abroad/India"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online with admission offer and co-applicant KYC.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR. Apply Fresh in 2nd/3rd/4th year or mid-course for remaining tuition and living.",
            missedFirstYearSteps = listOf(
                "Share current enrollment certificate, remaining fee schedule, and co-applicant income documents."
            ),
            portalTrapWarning = "Verify prepayment/foreclosure terms and compare ROI with SBI/Canara before signing.",
            lateralEntryNote = "Eligible in any year."
        ),
        freshDocuments = listOf(
            "Admission Letter & Cost of Attendance",
            "Co-applicant Income & Bank Statements",
            "Student Academic Transcripts & KYC"
        ),
        renewalDocuments = listOf(
            "Semester Progress & Tuition Invoice"
        ),
        stackingGroup = "NBFC_LOAN",
        highlights = listOf("Up to Rs 80L Unsecured", "100% Living + Travel Covered", "Fast Sanctions")
    )
)
