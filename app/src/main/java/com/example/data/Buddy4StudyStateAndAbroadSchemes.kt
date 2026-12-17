package com.example.data

import com.example.model.*

internal val buddy4StudyStateAndAbroadSchemes: List<Scheme> = listOf(
    Scheme(
        id = "ssp_minority_postmatric",
        name = "SSP Karnataka Minorities Post-Matric Scholarship",
        shortName = "SSP Minority Post-Matric",
        provider = "Minorities Welfare Dept (DOMW), Govt. of Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "SSP Karnataka / Buddy4Study Ref",
        portalUrl = "https://ssp.karnataka.gov.in",
        benefitSummary = "Course fee reimbursement and maintenance allowance (up to Rs 25,000/yr) for Karnataka Muslim, Christian, Jain, Sikh, Buddhist & Parsi students.",
        maxAnnualValueRupees = 25000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            minorityOnly = true,
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL,
                EducationLevel.PG_MASTERS, EducationLevel.PHD_MPHIL
            ),
            maxIncomeLakhs = 2.5,
            minMarksPercent = 50,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Permanent Karnataka domicile required",
                "Belongs to notified religious minority (Muslim, Christian, Jain, Sikh, Buddhist, Parsi)",
                "Minimum 50% marks in previous final exam; family income <= Rs 2.5 LPA",
                "Cannot combine with NSP Minority Post-Matric for the same academic year"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply as Fresh Applicant on SSP Karnataka after generating SATS ID and e-Attestation.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "Apply as FRESH on SSP in 2nd/3rd year. If you didn't receive DOMW SSP aid in 1st year for this degree, SSP treats your first application as Fresh.",
            missedFirstYearSteps = listOf(
                "Complete Aadhaar e-KYC on ssp.karnataka.gov.in and link your Minorities RD Income/Caste certificate.",
                "Select Post-Matric Scholarship under Minorities Welfare Department as Fresh.",
                "Get your current college fee receipt & previous-year marks card e-Attested by the college nodal officer."
            ),
            portalTrapWarning = "Verify NPCI Aadhaar bank seeding before submission—DOMW disbursements fail silently on inactive/unseeded accounts.",
            lateralEntryNote = "Diploma DCET students joining 2nd year B.E. apply as Fresh under the degree course code."
        ),
        freshDocuments = listOf(
            "Karnataka Minority Caste & Income Certificate (RD No. <= 2.5 LPA)",
            "Student Aadhaar Card (NPCI DBT seeded bank account)",
            "SSLC / II PUC / Previous Year Marks Card (>=50%)",
            "College Fee Paid Receipt & Admission Order",
            "College Nodal Officer e-Attestation"
        ),
        renewalDocuments = listOf(
            "Previous Year SSP ID",
            "Latest Passed Semester/Year Marks Card (>=50%)",
            "Current Academic Year Fee Receipt & e-Attestation",
            "Valid RD Income Certificate"
        ),
        stackingGroup = "KA_STATE_POSTMATRIC",
        highlights = listOf("KA Minority Post-Matric", "Tuition + Maintenance DBT", "Missed 1st Yr Allowed")
    ),
    Scheme(
        id = "ssp_dme_medical_ka",
        name = "SSP Karnataka DME Medical & Nursing Fee Concession",
        shortName = "SSP DME Medical KA",
        provider = "Directorate of Medical Education (DME), Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "SSP Karnataka / Buddy4Study Ref",
        portalUrl = "https://ssp.karnataka.gov.in",
        benefitSummary = "Tuition fee reimbursement and clinical stipend support up to Rs 1,00,000/yr for Karnataka SC, ST, OBC & Cat-1 medical, dental & nursing students.",
        maxAnnualValueRupees = 100000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = setOf(
                StudentCategory.SC, StudentCategory.ST,
                StudentCategory.OBC_CAT1, StudentCategory.OBC_2A_3A_3B
            ),
            allowedLevels = setOf(EducationLevel.UG_MEDICAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = 2.5,
            cat1IncomeLakhs = 2.5,
            minMarksPercent = 50,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED),
            extraConditions = listOf(
                "Permanent Karnataka resident admitted to MBBS, BDS, BAMS, BHMS, B.Sc Nursing, or Allied Health via KEA NEET/CET",
                "SC/ST/Cat-1 income cap <= Rs 2.5 LPA (2A/3A/3B <= Rs 1.0 LPA for fee exemption)",
                "College must be affiliated to RGUHS and onboarded on SSP DME"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on SSP under DME Post-Matric Medical category using KEA NEET allotment and RGUHS registration.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "Apply as FRESH on SSP DME in 2nd/3rd/4th year MBBS/Nursing if you missed 1st year, attaching your latest RGUHS passed marks card.",
            missedFirstYearSteps = listOf(
                "Verify RGUHS university registration number on SSP Post-Matric portal.",
                "Select Department of Medical Education (DME) and submit Fresh application.",
                "Complete college nodal e-Attestation with KEA seat allotment and current year fee receipt."
            ),
            portalTrapWarning = "Ensure your course discipline in SSP matches RGUHS exactly (e.g., MBBS vs B.Sc Nursing), or DME fee mapping rejects the claim.",
            lateralEntryNote = "Post-Basic B.Sc Nursing students apply as Fresh using GNM diploma marks."
        ),
        freshDocuments = listOf(
            "KEA NEET / CET Allotment Order",
            "RGUHS Registration & Bonafide Certificate",
            "Caste & Income Certificate (RD Number)",
            "NEET Rank Card & II PUC PCB Marks Card",
            "NPCI-Seeded Bank Account & College Fee Receipt"
        ),
        renewalDocuments = listOf(
            "Previous Year SSP ID & RGUHS Passed Marks Card",
            "Current Academic Year Fee Receipt & e-Attestation",
            "Hostel Residence Certificate (if applicable)"
        ),
        stackingGroup = "KA_STATE_POSTMATRIC",
        highlights = listOf("MBBS / BDS / Nursing KA", "Up to Rs 1L Fee Relief", "RGUHS Verified")
    ),
    Scheme(
        id = "ssp_dte_technical_ka",
        name = "SSP Karnataka DTE Engineering & Polytechnic Fee Reimbursement",
        shortName = "SSP DTE Tech KA",
        provider = "Dept. of Technical Education (DTE), Karnataka",
        category = SchemeCategory.STATE_GOVT,
        portalName = "SSP Karnataka / Buddy4Study Ref",
        portalUrl = "https://ssp.karnataka.gov.in",
        benefitSummary = "State technical fee reimbursement up to Rs 80,000/yr for Karnataka B.E./B.Tech & Polytechnic Diploma students admitted through KEA CET/DCET.",
        maxAnnualValueRupees = 80000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = setOf(
                StudentCategory.SC, StudentCategory.ST,
                StudentCategory.OBC_CAT1, StudentCategory.OBC_2A_3A_3B,
                StudentCategory.EBC_EWS
            ),
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING),
            maxIncomeLakhs = 2.5,
            minMarksPercent = 50,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED),
            extraConditions = listOf(
                "Permanent Karnataka student admitted via KEA KCET / DCET / DTE Polytechnic counselling",
                "Covers VTU / UVCE / Govt & Aided engineering and polytechnic tuition fees",
                "Student must not have backlogs blocking promotion under VTU/DTE norms"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on SSP linking KEA CET number and VTU/DTE registration during 1st semester.",
            missedFirstYearMode = ApplicationMode.FRESH,
            missedFirstYearSimpleAnswer = "Apply as FRESH on SSP DTE in 2nd or 3rd year B.E. with your VTU USN and 1st-year marks card.",
            missedFirstYearSteps = listOf(
                "Enter your VTU USN or DTE Diploma Register Number on SSP.",
                "Upload current academic year fee receipt and verify KEA CET admission category.",
                "Get e-Attestation from your college DTE/SSP nodal cell."
            ),
            portalTrapWarning = "SNQ (Supernumerary Quota) seat holders already receiving tuition waiver receive only maintenance/hostel allowance, not duplicate tuition reimbursement.",
            lateralEntryNote = "DCET Diploma Lateral Entry students joining 2nd-year B.E. apply as Fresh under VTU degree."
        ),
        freshDocuments = listOf(
            "KEA KCET / DCET Admission Order",
            "VTU USN / DTE Register Number Proof",
            "Caste & Income Certificate (RD Number)",
            "SSLC / II PUC / Diploma Marks Card",
            "College Fee Receipt & NPCI Bank Details"
        ),
        renewalDocuments = listOf(
            "Previous Year SSP Application ID",
            "VTU / DTE Previous Semester Marks Cards",
            "Current Year Fee Paid Receipt & e-Attestation"
        ),
        stackingGroup = "KA_STATE_POSTMATRIC",
        highlights = listOf("VTU & Polytechnic KA", "KEA CET / DCET Seats", "Up to Rs 80K Fee Aid")
    ),
    Scheme(
        id = "vidyadhan_karnataka",
        name = "Vidyadhan Karnataka Scholarship (Sarojini Damodaran Foundation)",
        shortName = "Vidyadhan Karnataka",
        provider = "Sarojini Damodaran Foundation (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Vidyadhan / Buddy4Study",
        portalUrl = "https://www.vidyadhan.org",
        benefitSummary = "Multi-year merit-cum-means scholarship for Karnataka SSLC toppers: Rs 10,000/yr in PU (11-12) and Rs 15,000 to Rs 75,000/yr in Degree/Engg/Medical.",
        maxAnnualValueRupees = 75000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL
            ),
            maxIncomeLakhs = 2.0,
            minMarksPercent = 85,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Must have studied & passed Class 10 / SSLC in Karnataka",
                "Minimum 90% or 9 CGPA in SSLC (75% for Differently-Abled students)",
                "Family annual income strictly < Rs 2.0 LPA",
                "Includes online test and interview round in Karnataka"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply right after Karnataka SSLC results in May-July for Class 11 (I PUC); shortlisted scholars get continued Degree/Engg/MBBS support.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Initial entry is after Class 10/SSLC (entering I PUC). However, existing Vidyadhan PU scholars renew seamlessly into Engineering, MBBS, or Degree.",
            missedFirstYearSteps = listOf(
                "Watch Buddy4Study / vidyadhan.org every May-July immediately after Karnataka SSLC results.",
                "If you already missed PU selection, apply for Infosys STEM Stars, HDFC Parivartan, or FFE Merit for UG."
            ),
            portalTrapWarning = "Vidyadhan Karnataka closes early (usually July-August) after SSLC results—do not wait for college reopening.",
            lateralEntryNote = "External degree/diploma entrants cannot enter mid-way unless already a Vidyadhan PU scholar."
        ),
        freshDocuments = listOf(
            "Karnataka SSLC / 10th Marks Card (>=90%, or >=75% PwD)",
            "Family Income Certificate (< Rs 2.0 LPA)",
            "Passport Photo & School Bonafide",
            "Bank Passbook & Aadhaar Card"
        ),
        renewalDocuments = listOf(
            "Vidyadhan Scholar ID",
            "II PUC / Semester Marks Card (Consistent Merit)",
            "Engineering / Medical / Degree Admission Proof & Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Karnataka SSLC Toppers", "Continues Through UG", "Mentorship + Workshops")
    ),
    Scheme(
        id = "nsp_moma_mcm",
        name = "NSP MOMA Merit-cum-Means Scholarship (Minorities)",
        shortName = "NSP Minority MCM",
        provider = "Ministry of Minority Affairs, Govt. of India",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "National Scholarship Portal (NSP)",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Up to Rs 30,000/yr (Rs 20,000 course fee + Rs 10,000 hosteller / Rs 5,000 day-scholar maintenance) for Minority students in technical/professional UG & PG.",
        maxAnnualValueRupees = 30000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            minorityOnly = true,
            allowedLevels = setOf(
                EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL,
                EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 2.5,
            minMarksPercent = 50,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Open to Karnataka and All-India students from Muslim, Christian, Sikh, Buddhist, Jain, or Parsi communities",
                "Enrolled in technical or professional UG/PG courses (B.E./B.Tech, MBBS, BDS, MBA, MCA)",
                "Minimum 50% marks in previous final exam; family income <= Rs 2.5 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on NSP (scholarships.gov.in) using 14-digit OTR ID in 1st year.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE to apply Fresh in 2nd or 3rd year on NSP under MOMA MCM, subject to state minority quota availability and 50%+ previous-year marks.",
            missedFirstYearSteps = listOf(
                "Generate NSP OTR (One-Time Registration) via Aadhaar FaceAuth.",
                "Apply as Fresh under Ministry of Minority Affairs Merit-cum-Means scheme.",
                "Ensure you do not submit a duplicate Karnataka SSP Minorities claim for the same year."
            ),
            portalTrapWarning = "Never apply to both SSP DOMW Minorities and NSP MOMA MCM in the same academic year—Aadhaar deduplication cancels both.",
            lateralEntryNote = "DCET Diploma Lateral Entry students entering 2nd year B.E. can apply Fresh on NSP."
        ),
        freshDocuments = listOf(
            "NSP 14-Digit OTR ID & Aadhaar",
            "Minority Community Self-Declaration & Income Cert (<= Rs 2.5 LPA)",
            "Previous Qualifying Exam Marks Card (>=50%)",
            "Institution Verification Form & Fee Receipt",
            "NPCI Seeded Bank Account"
        ),
        renewalDocuments = listOf(
            "NSP Renewal Application ID",
            "Passed Previous Year Marks Card (>=50%)",
            "Current Year Fee Receipt & College Verification"
        ),
        stackingGroup = "CENTRAL_NSP_MAIN",
        highlights = listOf("Fee + Maintenance Allowance", "Technical & Medical UG/PG", "Karnataka Students Eligible")
    ),
    Scheme(
        id = "nsp_begum_hazrat_mahal",
        name = "Begum Hazrat Mahal National Scholarship (Minority Girls)",
        shortName = "Begum Hazrat Mahal",
        provider = "Ministry of Minority Affairs / MAEF (NSP & Buddy4Study)",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "NSP / Buddy4Study Ref",
        portalUrl = "https://scholarships.gov.in",
        benefitSummary = "Rs 12,000/yr financial assistance for meritorious minority girl students studying in Class 11 & 12 (PUC / Junior College) across India including Karnataka.",
        maxAnnualValueRupees = 12000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            minorityOnly = true,
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA),
            maxIncomeLakhs = 2.0,
            minMarksPercent = 50,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Exclusively for girl students from Muslim, Christian, Sikh, Buddhist, Jain & Parsi communities",
                "Studying in Class 11 or Class 12 (I PUC / II PUC in Karnataka)",
                "Minimum 50% marks in aggregate in Class 10 / I PUC; family income <= Rs 2.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in Class 11 (I PUC) with Class 10/SSLC marks card >=50%.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE in Class 12 (II PUC) as well if you scored >=50% in Class 11 and missed applying in Class 11.",
            missedFirstYearSteps = listOf(
                "Verify active cycle notification on NSP / MAEF or Buddy4Study.",
                "Get Principal/Head verification on the prescribed School/PU Bonafide certificate.",
                "Link girl student's own Aadhaar-seeded bank account (joint account with parent accepted if minor)."
            ),
            portalTrapWarning = "Only up to two girl students per family can avail this scheme simultaneously.",
            lateralEntryNote = "Applies to Class 9–12 / I & II PUC regular school/junior college students."
        ),
        freshDocuments = listOf(
            "Previous Class Marks Card (>=50%)",
            "Family Income Certificate (<= Rs 2.0 LPA)",
            "Minority Self-Declaration",
            "School / PU College Verification Form",
            "Student Bank Passbook & Aadhaar"
        ),
        renewalDocuments = listOf(
            "Previous Year Scholarship ID",
            "I PUC Passed Marks Card (>=50%)",
            "II PUC Bonafide Certificate"
        ),
        stackingGroup = "CENTRAL_NSP_MAIN",
        highlights = listOf("Minority Girls I & II PUC", "Rs 12,000/yr Grant", "Karnataka PU Eligible")
    ),
    Scheme(
        id = "nos_sc_st_abroad",
        name = "National Overseas Scholarship (NOS — SC / ST / DNT Abroad)",
        shortName = "National Overseas (NOS)",
        provider = "Ministry of Social Justice / Tribal Affairs, Govt. of India",
        category = SchemeCategory.CENTRAL_GOVT,
        portalName = "NOS Portal / Buddy4Study Ref",
        portalUrl = "https://nosmsje.gov.in",
        benefitSummary = "Full foreign tuition fee + $15,400/yr (USA) or £9,900/yr (UK) living stipend + airfare & visa for Master's/PhD abroad (worth up to Rs 35 Lakhs/yr).",
        maxAnnualValueRupees = 3500000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = setOf(StudentCategory.SC, StudentCategory.ST, StudentCategory.EBC_EWS),
            allowedLevels = setOf(EducationLevel.ABROAD, EducationLevel.PHD_MPHIL),
            maxIncomeLakhs = 8.0,
            minMarksPercent = 60,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Open to Karnataka and All-India SC, ST, Denotified Nomadic Tribes (DNT), Landless Agricultural Labourers & Traditional Artisans",
                "Age <= 35 years; minimum 60% marks in qualifying degree",
                "Unconditional offer from a QS Top-500 foreign university for Master's or PhD",
                "Family income <= Rs 8.0 LPA (<= Rs 6.0 LPA for ST Ministry scheme)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply during the Feb-March or Sept-Oct cycle before flying abroad, with QS Top-500 offer letter.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE if you hold an offer for Master's or PhD abroad and have not already completed a degree abroad on government funds.",
            missedFirstYearSteps = listOf(
                "Secure an unconditional admit in a QS Top-500 foreign university.",
                "Apply on nosmsje.gov.in (for SC/DNT) or overseas.tribal.gov.in (for ST).",
                "Note: Karnataka SC/ST students can compare NOS vs Karnataka Prabuddha Overseas and pick the one with faster release."
            ),
            portalTrapWarning = "Maximum 2 children from the same parents/family can avail NOS; not applicable for Bachelor's degrees abroad.",
            lateralEntryNote = "Covers Master's (up to 2 yrs) and PhD (up to 4 yrs) overseas."
        ),
        freshDocuments = listOf(
            "Unconditional Foreign University Offer Letter (QS Top-500)",
            "Caste / Tribe / Artisan Certificate",
            "Family Income Certificate (<= Rs 8.0 LPA)",
            "Degree Marks Cards (>=60%) & Passport Copy",
            "Gap Affidavit (if applicable) & Employer NOC"
        ),
        renewalDocuments = listOf(
            "Annual Progress Report from Foreign University Supervisor",
            "Transcripts & Satisfactory Academic Standing",
            "Living Stipend Renewal Request"
        ),
        stackingGroup = "ABROAD_GOVT",
        highlights = listOf("100% Foreign Tuition + Living", "$15,400 / £9,900 Stipend", "Airfare & Visa Covered")
    ),
    Scheme(
        id = "narotam_sekhsaria_pg",
        name = "Narotam Sekhsaria Foundation PG Scholarship",
        shortName = "Narotam Sekhsaria PG",
        provider = "Narotam Sekhsaria Foundation (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Narotam Sekhsaria / Buddy4Study",
        portalUrl = "https://pg.nsfoundation.co.in",
        benefitSummary = "Interest-free postgraduate loan scholarship up to Rs 20,00,000 for Indian graduates pursuing Master's or PhD at top Indian or foreign universities.",
        maxAnnualValueRupees = 2000000,
        isLoan = true,
        interestRateLabel = "0% Interest (Interest-Free Loan Scholarship)",
        collateralInfo = "Co-applicant / personal guarantee only; no property collateral",
        repaymentInfo = "Flexible repayment begins 1 year after course completion",
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PG_MASTERS, EducationLevel.PHD_MPHIL, EducationLevel.ABROAD),
            maxIncomeLakhs = null,
            minMarksPercent = 70,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Indian nationals under 30 years residing in India (Karnataka students fully eligible)",
                "Graduated or in final year of an accredited Indian university",
                "Admitted (or awaiting admit) to top PG/PhD programs in Engineering, Applied Sciences, Law, Management, Architecture, or Humanities"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in Jan-March prior to PG/Abroad Fall intake; even awaiting-admit candidates can apply.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE if entering 1st year of PG/PhD in India or abroad; continuing 2nd-year PG students must check annual guidelines.",
            missedFirstYearSteps = listOf(
                "Submit online application on pg.nsfoundation.co.in with Statement of Purpose and reference letters.",
                "Shortlisted candidates attend interviews in Mumbai or online (May-June)."
            ),
            portalTrapWarning = "Can be combined with bank education loans (SBI/HDFC Credila) to slash interest outgo to zero on the Narotam Sekhsaria portion.",
            lateralEntryNote = "Open to both Indian premier institutes (IISc/IIT/IIM/NLSIU) and top global universities."
        ),
        freshDocuments = listOf(
            "UG Degree Transcripts & Class 10/12 Marks",
            "University Admission / Offer Letter & Fee Estimate",
            "GRE / GMAT / GATE / CAT Score Card",
            "2 Reference Letters & Statement of Purpose",
            "Parent Income Tax Returns (ITR)"
        ),
        renewalDocuments = listOf(
            "Semester Grade Sheet",
            "Continued Enrolment Confirmation"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("0% Interest PG Support", "Up to Rs 20 Lakhs", "India & Abroad Top Unis")
    ),
    Scheme(
        id = "inlaks_shivdasani",
        name = "Inlaks Shivdasani Scholarship (Foreign PG / PhD)",
        shortName = "Inlaks Foreign Grant",
        provider = "Inlaks Shivdasani Foundation (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Inlaks Foundation / Buddy4Study",
        portalUrl = "https://www.inlaksfoundation.org",
        benefitSummary = "Up to $100,000 (~Rs 84 Lakhs) grant covering full foreign tuition, living, health insurance & airfare for top US, UK & European Master's/PhD admits.",
        maxAnnualValueRupees = 8400000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.ABROAD),
            maxIncomeLakhs = null,
            minMarksPercent = 70,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Indian passport holder residing in India (Karnataka graduates fully eligible)",
                "First-class UG degree (65%-70%+ depending on discipline); age below 30",
                "Confirmed admission to a top-ranked American, UK, or European university (excludes Engineering/CS/MBBS/MBA—covers Law, Design, Public Policy, Humanities, Sciences)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply between Feb and March with confirmed admission offer from a qualifying US/UK/EU university.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Must apply BEFORE commencing the foreign Master's/PhD course (students already studying abroad are ineligible).",
            missedFirstYearSteps = listOf(
                "Verify your subject is on Inlaks' eligible list (excludes pure Engineering/CS/Medicine/Business).",
                "Apply with unconditional offer letter before the March deadline."
            ),
            portalTrapWarning = "Inlaks caps total funding at $100,000—if total course cost exceeds $100,000, you must show proof of co-funding (like JN Tata Endowment or personal funds).",
            lateralEntryNote = "Only for full-time postgraduate Master's, M.Phil, or Doctoral programs abroad."
        ),
        freshDocuments = listOf(
            "Valid Indian Passport & Degree Certificates (>=70%)",
            "Unconditional Offer Letter from Top US/UK/EU University",
            "Co-Funding Proof (if total cost > $100,000)",
            "2 Academic / Professional References & Portfolio (if Arts/Design)"
        ),
        renewalDocuments = listOf(
            "Satisfactory Academic Progress Report from Overseas Department"
        ),
        stackingGroup = "ABROAD_CSR",
        highlights = listOf("Up to $100,000 Grant", "No Repayment Required", "Top US / UK / EU Unis")
    ),
    Scheme(
        id = "charpak_france",
        name = "Charpak Master's & Exchange Scholarship (France)",
        shortName = "Charpak France",
        provider = "French Embassy in India / Campus France (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Campus France / Buddy4Study",
        portalUrl = "https://www.inde.campusfrance.org",
        benefitSummary = "Monthly living stipend of €860 (~Rs 77,000/month), French student visa fee waiver, and CROUS housing assistance for Master's/Exchange in France.",
        maxAnnualValueRupees = 920000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PG_MASTERS, EducationLevel.ABROAD),
            maxIncomeLakhs = null,
            minMarksPercent = 65,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Indian citizen or OCI up to 30 years old (Karnataka UG/PG students fully eligible)",
                "Applied for or admitted to a Master's degree or Exchange semester in France",
                "Covers tuition waiver assistance + €860/month stipend + priority CROUS housing"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in Feb-March via Campus France portal alongside your French Master's admission.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE to apply for Charpak Master's (M1 or M2) or Semester Exchange during your degree in Karnataka.",
            missedFirstYearSteps = listOf(
                "Complete Etudes en France application via Campus France Bengaluru desk.",
                "Apply separately on the Charpak scholarship portal before March deadline."
            ),
            portalTrapWarning = "Charpak Exchange covers 1–4 months during UG/PG in India, while Charpak Master's covers up to 10–20 months.",
            lateralEntryNote = "Open to Engineering, Sciences, Management, Architecture, and Humanities."
        ),
        freshDocuments = listOf(
            "Valid Passport & CV",
            "French University Admission / Application Proof",
            "UG / Latest Academic Transcripts",
            "Statement of Purpose & 1 Recommendation Letter"
        ),
        renewalDocuments = listOf(
            "M1 Passed Transcript (for M2 continuation)",
            "French Residence Permit & Enrolment Proof"
        ),
        stackingGroup = "ABROAD_CSR",
        highlights = listOf("€860/mo Stipend", "Visa Fee Waived", "Campus France Bengaluru")
    ),
    Scheme(
        id = "lt_build_india",
        name = "L&T Build India Scholarship (Sponsored M.Tech)",
        shortName = "L&T Build India",
        provider = "Larsen & Toubro (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "L&T Careers / Buddy4Study",
        portalUrl = "https://www.lntecc.com",
        benefitSummary = "100% sponsored 2-year M.Tech in Construction Tech & Mgmt at NITK Surathkal / IIT Madras / IIT Delhi / NIT Trichy + Rs 13,400/month stipend + guaranteed L&T job.",
        maxAnnualValueRupees = 320000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = null,
            minMarksPercent = 70,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Final-year B.E./B.Tech students in Core Civil Engineering or Core Electrical Engineering across India (Karnataka VTU/NITK students fully eligible)",
                "Minimum 70% aggregate or 7.0 CGPA throughout engineering",
                "Includes 2-year sponsored M.Tech at NITK Surathkal / IIT Madras + Rs 13,400/month stipend + L&T placement"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in final year (7th/8th sem) B.E. Civil/Electrical via L&T BIS portal (usually Feb-March).",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE right in your final year (Year 4) of B.E. Civil or Electrical—does not depend on 1st-year scholarship history.",
            missedFirstYearSteps = listOf(
                "Register during L&T Build India online test window in final year B.E.",
                "Clear the aptitude + technical test and panel interview by IIT/NITK & L&T."
            ),
            portalTrapWarning = "Includes a 5-year service undertaking with L&T upon completing the sponsored M.Tech.",
            lateralEntryNote = "Diploma-to-B.E. (DCET) Civil/Electrical students in final year B.E. are eligible if meeting >=70%."
        ),
        freshDocuments = listOf(
            "B.E. / B.Tech Semester Marks Cards (All Semesters >=70%)",
            "10th & 12th / Diploma Certificates",
            "College Bonafide (Final Year Civil / Electrical)",
            "Aadhaar & PAN Card"
        ),
        renewalDocuments = listOf(
            "M.Tech Semester Grade Sheets at IIT / NITK Surathkal"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("M.Tech at NITK Surathkal / IIT", "Rs 13,400/mo Stipend", "Guaranteed L&T Job")
    ),
    Scheme(
        id = "buddy4study_kalam",
        name = "Dr. APJ Abdul Kalam Scholarship (Buddy4Study India Foundation)",
        shortName = "APJ Kalam EWS Grant",
        provider = "Buddy4Study India Foundation",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study Portal",
        portalUrl = "https://www.buddy4study.com",
        benefitSummary = "Rs 20,000 merit-cum-means financial aid for Economically Weaker Section (EWS) students pursuing recognized Engineering or Medical degrees across India.",
        maxAnnualValueRupees = 20000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL),
            maxIncomeLakhs = 3.0,
            minMarksPercent = 65,
            allowedSeatTypes = setOf(SeatType.GOVT_KCET_NEET, SeatType.AIDED, SeatType.PRIVATE_MERIT),
            extraConditions = listOf(
                "Pan-India (Karnataka Engineering & Medical students fully eligible)",
                "Admitted to a recognized B.E./B.Tech, MBBS, or BDS institution",
                "Economically Weaker Section (EWS) financial need priority"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on buddy4study.com with admission offer, marks card, and EWS/income proof.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE in 2nd or 3rd year as well when active cycles open for continuing Engineering/Medical students.",
            missedFirstYearSteps = listOf(
                "Create a verified Buddy4Study profile with Karnataka state and B.E./MBBS course details.",
                "Upload family income/EWS proof, latest marks card, and fee receipt."
            ),
            portalTrapWarning = "Keep your Buddy4Study profile 100% complete so SMS/email alerts notify you when each cohort opens.",
            lateralEntryNote = "DCET lateral entry B.E. students are eligible under recognized engineering degree."
        ),
        freshDocuments = listOf(
            "II PUC / Latest Semester Marks Card",
            "EWS / Family Income Certificate (<= Rs 3.0 LPA)",
            "College Admission Letter & Fee Receipt",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Previous Year Marks Card",
            "Current Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Buddy4Study Foundation", "Engg & Medical EWS", "Rs 20,000 Direct Support")
    )
)
