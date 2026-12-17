package com.example.data

import com.example.model.*

internal val buddy4StudyCsrPart2Schemes: List<Scheme> = listOf(
    Scheme(
        id = "nikon_photography",
        name = "Nikon India Scholarship Program",
        shortName = "Nikon Scholarship",
        provider = "Nikon India Pvt. Ltd. (Buddy4Study Hosted)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Buddy4Study (Nikon India)",
        portalUrl = "https://www.buddy4study.com/page/nikon-scholarship-program",
        benefitSummary = "Up to Rs 1,00,000 tuition assistance for Class 12 pass students enrolled in photography, visual media, or filmmaking courses (>=3 months) across India.",
        maxAnnualValueRupees = 100000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.PU_DIPLOMA, EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 6.0,
            minMarksPercent = null,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Pan-India (Karnataka students in recognized media/photography diploma or UG courses eligible)",
                "Must have passed Class 12 / II PUC from any stream",
                "Enrolled in a photography-related course of minimum 3 months duration; family income <= Rs 6.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply via Buddy4Study upon admission to a recognized photography/visual arts course.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE whenever enrolled in a qualifying >=3-month photography/visual arts diploma or degree.",
            missedFirstYearSteps = listOf(
                "Obtain fee receipt and course duration letter (>=3 months) from your institute.",
                "Apply on Buddy4Study with Class 12 pass proof and income <= Rs 6.0 LPA."
            ),
            portalTrapWarning = "Course curriculum must explicitly include photography/cinematography/visual media.",
            lateralEntryNote = "Open to short-term (>=3 months) diplomas and full visual arts degrees."
        ),
        freshDocuments = listOf(
            "Class 12 / II PUC Pass Certificate",
            "Photography Course Enrolment Proof (>=3 months)",
            "Institute Fee Structure & Receipt",
            "Family Income Certificate (<= Rs 6.0 LPA)"
        ),
        renewalDocuments = listOf(
            "One-time fee support per academic cycle"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Up to Rs 1,00,000 Aid", "Photography & Media", "Any Stream Class 12 Pass")
    ),
    Scheme(
        id = "jk_lakshmi_vidya",
        name = "JK Lakshmi Vidya Scholarship",
        shortName = "JK Lakshmi Vidya",
        provider = "JK Lakshmi Cement CSR (Buddy4Study / Vidyasaarathi)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Vidyasaarathi / Buddy4Study",
        portalUrl = "https://www.vidyasaarathi.co.in",
        benefitSummary = "Rs 15,000 (Diploma), up to Rs 30,000 (UG/Engineering), and up to Rs 40,000/yr (PG) for meritorious students with family income <= Rs 5.0 LPA.",
        maxAnnualValueRupees = 40000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 5.0,
            minMarksPercent = 50,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Pan-India (Karnataka students in Diploma, ITI, UG, or PG courses eligible)",
                "Minimum 50% marks in previous qualifying exam",
                "Family annual income <= Rs 5.0 LPA (<= Rs 3.0 LPA for select school/ITI tiers)"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply via Vidyasaarathi / Buddy4Study when the academic cycle opens.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR! Students in 2nd/3rd year Diploma, UG, Engineering, or PG can apply with latest >=50% marks.",
            missedFirstYearSteps = listOf(
                "Register on vidyasaarathi.co.in (NSDL/Protean) using Aadhaar & PAN.",
                "Select the JK Lakshmi Vidya scheme matching your course level (Diploma / UG / PG)."
            ),
            portalTrapWarning = "Keep your Aadhaar-linked bank account active; Vidyasaarathi rejects applications with unverified college fee receipts.",
            lateralEntryNote = "Open to Diploma lateral entry and continuing UG/PG students."
        ),
        freshDocuments = listOf(
            "Previous Year Marks Card (>=50%)",
            "Family Income Certificate (<= Rs 5.0 LPA)",
            "Current Academic Year Fee Receipt & Bonafide",
            "Student Aadhaar, PAN & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Passed Marks Card (>=50%)",
            "Next Academic Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Diploma, Engg, UG & PG", "50% Marks Cut-off", "Up to Rs 40,000/yr")
    ),
    Scheme(
        id = "glow_lovely_careers",
        name = "Glow & Lovely Careers Scholarship (HUL)",
        shortName = "Glow & Lovely Girls",
        provider = "Hindustan Unilever Foundation (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Glow & Lovely / Buddy4Study",
        portalUrl = "https://www.glowandlovelycareers.in",
        benefitSummary = "Rs 25,000 to Rs 50,000 scholarship for ambitious women (aged 15-30) pursuing UG, PG, or competitive exam coaching across India including Karnataka.",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(
                EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL,
                EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 6.0,
            minMarksPercent = 60,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Exclusively for women aged 15-30 years across India including Karnataka",
                "Minimum 60% marks in both Class 10 and Class 12",
                "Enrolled in UG, PG, or recognized professional coaching; family income <= Rs 6.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online (usually Sept-Nov) with 2 short essays and telephonic interview.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR! Women aged 15-30 in any year of UG, PG, or exam coaching can apply.",
            missedFirstYearSteps = listOf(
                "Register on glowandlovelycareers.in or Buddy4Study.",
                "Submit Class 10 & 12 marks (>=60%), college proof, and career vision responses."
            ),
            portalTrapWarning = "Clear, thoughtful essay responses carry high weightage in shortlisting.",
            lateralEntryNote = "Open to all continuing UG, PG, and lateral-entry women students."
        ),
        freshDocuments = listOf(
            "Class 10 & Class 12 Marks Cards (>=60%)",
            "College Admission / ID Card & Latest Marksheet",
            "Family Income Certificate (<= Rs 6.0 LPA)",
            "Aadhaar & Bank Account Details"
        ),
        renewalDocuments = listOf(
            "Single-year award (can re-apply in future cycles for higher level)"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Women UG, PG & Coaching", "Rs 25K to Rs 50K Award", "Any Year Eligible")
    ),
    Scheme(
        id = "mirae_asset_foundation",
        name = "Mirae Asset Foundation Scholarship Program",
        shortName = "Mirae Asset CSR",
        provider = "Mirae Asset Foundation (Buddy4Study Hosted)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Mirae Asset Foundation",
        portalUrl = "https://india.miraeasset.org/foundation/foundation-overview.jsp",
        benefitSummary = "Up to Rs 50,000/yr tuition and academic support for meritorious UG & PG students across India with family income below Rs 8.0 LPA.",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.UG_ENGINEERING, EducationLevel.UG_MEDICAL,
                EducationLevel.UG_GENERAL, EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 8.0,
            minMarksPercent = 60,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Pan-India (Karnataka students in recognized UG & PG courses fully eligible)",
                "Minimum 60% marks in previous academic year",
                "Family annual income < Rs 8.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on Buddy4Study when Mirae Asset cohort opens.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR! Both 1st-year and continuing UG/PG students meeting >=60% and income < Rs 8L qualify.",
            missedFirstYearSteps = listOf(
                "Apply on Buddy4Study under Mirae Asset Foundation Scholarship.",
                "Upload previous year marks card (>=60%), fee receipt, and income < Rs 8.0 LPA."
            ),
            portalTrapWarning = "Ensure the college fee receipt clearly displays institution bank details if direct-to-institute disbursal applies.",
            lateralEntryNote = "Open to continuing UG, lateral entry, and PG students."
        ),
        freshDocuments = listOf(
            "Previous Year Marks Card (>=60%)",
            "Family Income Certificate (< Rs 8.0 LPA)",
            "Current Year Fee Receipt & College Bonafide",
            "Aadhaar & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Latest Semester Transcripts (>=60%)",
            "Next Academic Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("High Income Cap (< Rs 8L)", "UG & PG Any Stream", "Up to Rs 50,000/yr")
    ),
    Scheme(
        id = "raman_kant_munjal",
        name = "Raman Kant Munjal Scholarship (Hero FinCorp)",
        shortName = "Raman Kant Munjal",
        provider = "Raman Kant Munjal Foundation (Buddy4Study Hosted)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Raman Kant Munjal Foundation",
        portalUrl = "https://www.rkmfoundation.org",
        benefitSummary = "Rs 40,000 up to Rs 5,50,000/yr for 3 years covering tuition fees for 1st-year Finance, Commerce, BBA, B.Com, BMS & Economics UG students.",
        maxAnnualValueRupees = 550000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_GENERAL),
            maxIncomeLakhs = 6.0,
            minMarksPercent = 80,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Pan-India (Karnataka students at IIM IPM, Christ, St. Joseph's, Jain, DU, etc. fully eligible)",
                "Must be in 1st year of finance-related UG: BBA, B.Com (H/E), BFIA, BMS, IPM, B.A. Economics, BBS",
                "Minimum 80% in both Class 10 & Class 12 (70% for PwD); family income <= Rs 6.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 1st year (Aug-Sept) right after BBA/B.Com/Economics/IPM admission.",
            missedFirstYearMode = ApplicationMode.INELIGIBLE,
            missedFirstYearSimpleAnswer = "Open ONLY to 1st-year Finance/Commerce/BBA/Economics UG students. In 2nd year, apply for IndusInd Educate For Life or Mirae Asset.",
            missedFirstYearSteps = listOf(
                "1st-year BBA/B.Com/Economics toppers (>=80% in 10th & 12th) apply via Buddy4Study.",
                "2nd-year Commerce/BBA students can use IndusInd Educate For Life."
            ),
            portalTrapWarning = "Only finance/commerce/economics degrees qualify—B.Tech/MBBS/B.Sc Physics are excluded.",
            lateralEntryNote = "Strictly 1st-year intake."
        ),
        freshDocuments = listOf(
            "Class 10 & Class 12 Marks Cards (>=80%, or >=70% PwD)",
            "1st-Year BBA / B.Com / IPM / Economics Admission Proof",
            "Official College Fee Structure",
            "Family Income Certificate / ITR (<= Rs 6.0 LPA)"
        ),
        renewalDocuments = listOf(
            "Previous Year Marks Card",
            "Current Academic Year Fee Demand"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Up to Rs 5.5 Lakhs/yr", "BBA / B.Com / IPM / Econ", "Renewable for 3 Years")
    ),
    Scheme(
        id = "hdfc_badhte_kadam",
        name = "HDFC Bank Parivartan Badhte Kadam Scholarship",
        shortName = "HDFC Badhte Kadam",
        provider = "HDFC Bank Parivartan (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "HDFC Parivartan ECSS Portal",
        portalUrl = "https://www.parivartanecss.com",
        benefitSummary = "Rs 15,000–Rs 20,000 (Class 9-12), Rs 30,000–Rs 40,000 (General UG), and up to Rs 1,00,000 (Prof UG / PwD) for meritorious students or those facing family crises.",
        maxAnnualValueRupees = 100000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL
            ),
            maxIncomeLakhs = 6.0,
            minMarksPercent = 55,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Pan-India (Karnataka students in Class 9-12, General UG, or Professional UG fully eligible)",
                "Supports both general merit-cum-means and crisis-affected / PwD students",
                "Family annual income <= Rs 6.0 LPA"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply during active HDFC Badhte Kadam / ECSS window on Buddy4Study.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR! Both fresh 1st-year and continuing 2nd/3rd/4th-year students can apply.",
            missedFirstYearSteps = listOf(
                "Apply on Buddy4Study under HDFC Badhte Kadam for your current class/course.",
                "Attach crisis/disability proof if applicable for priority processing and higher grant tier."
            ),
            portalTrapWarning = "Do not confuse with HDFC Credila Loan—Badhte Kadam is a zero-repayment CSR scholarship grant.",
            lateralEntryNote = "DCET lateral entry and continuing UG students are eligible."
        ),
        freshDocuments = listOf(
            "Previous Year Marks Card (>=55%)",
            "Family Income Certificate (<= Rs 6.0 LPA)",
            "Current Year Fee Receipt & Admission Proof",
            "Crisis / Medical / UDID Document (if applicable)"
        ),
        renewalDocuments = listOf(
            "Passed Semester Marks Card",
            "Current Academic Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Up to Rs 1L (Prof/PwD)", "Crisis Support Priority", "Any Year Eligible")
    ),
    Scheme(
        id = "jsw_udaan_ka",
        name = "JSW Udaan Scholarship (Karnataka & Plant Regions)",
        shortName = "JSW Udaan KA",
        provider = "JSW Foundation (Vidyasaarathi & Buddy4Study)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Vidyasaarathi / Buddy4Study",
        portalUrl = "https://www.vidyasaarathi.co.in",
        benefitSummary = "Up to Rs 50,000/yr tuition & academic support for ITI, Diploma, Engineering, Medical, UG & PG students across Karnataka (priority Ballari/Vijayanagara/plant regions).",
        maxAnnualValueRupees = 50000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = true,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(
                EducationLevel.PU_DIPLOMA, EducationLevel.UG_ENGINEERING,
                EducationLevel.UG_MEDICAL, EducationLevel.UG_GENERAL,
                EducationLevel.PG_MASTERS
            ),
            maxIncomeLakhs = 8.0,
            minMarksPercent = 50,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Strong focus on Karnataka students (Ballari, Vijayanagara, Toranagallu & Karnataka institutions)",
                "Covers ITI, Polytechnic Diploma, B.E./B.Tech, MBBS, General UG, and PG",
                "Minimum 50% marks in previous exam; family income <= Rs 5L to Rs 8L depending on course"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply on Vidyasaarathi.co.in when JSW Udaan Karnataka schemes open (Sept-Dec).",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR! Continuing Diploma, Engineering, UG, and PG students in Karnataka can apply Fresh in current year.",
            missedFirstYearSteps = listOf(
                "Create a Vidyasaarathi student profile and verify Aadhaar.",
                "Select the JSW Udaan scheme corresponding to your Karnataka district/course."
            ),
            portalTrapWarning = "Check district/pin-code eligibility for each JSW Udaan sub-scheme—some are open statewide, others target plant-adjacent taluks.",
            lateralEntryNote = "Diploma lateral entry B.E. students qualify under the UG Engineering track."
        ),
        freshDocuments = listOf(
            "Karnataka Domicile / Address Proof",
            "Previous Year Marks Card (>=50%)",
            "Family Income Certificate (<= Rs 8.0 LPA)",
            "College Fee Receipt & Bonafide",
            "Aadhaar, PAN & Bank Passbook"
        ),
        renewalDocuments = listOf(
            "Latest Passed Marks Card (>=50%)",
            "Current Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Strong Karnataka Focus", "ITI to PG Covered", "Up to Rs 50,000/yr")
    ),
    Scheme(
        id = "tata_trusts_medical",
        name = "Tata Trusts Medical & Healthcare Scholarship",
        shortName = "Tata Trusts Medical",
        provider = "Tata Trusts (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Tata Trusts / Buddy4Study",
        portalUrl = "https://www.tatatrusts.org/our-work/individual-grants-programme/education-grants",
        benefitSummary = "Substantial fee grant (covering 50%-80% of tuition, up to Rs 1,50,000/yr) for MBBS, BDS, BAMS, Nursing, Pharmacy & PG Medical/Allied Health students.",
        maxAnnualValueRupees = 150000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            allowedLevels = setOf(EducationLevel.UG_MEDICAL, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = null,
            minMarksPercent = 60,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Pan-India including all Karnataka medical/dental/nursing/allied health colleges (RGUHS / NIMHANS / Manipal / St. John's)",
                "Must be enrolled in at least the 2nd year OR 1st year depending on active UG/PG medical notice",
                "Covers MBBS, BDS, B.Sc Nursing, B.Pharm, Physiotherapy, and MD/MS/M.Sc Allied Health"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply online on tatatrusts.org during Oct-Jan window with marks cards and fee receipts.",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN 2ND YEAR & ABOVE! Tata Trusts Medical grants specifically welcome continuing MBBS/BDS/Nursing/PG healthcare students.",
            missedFirstYearSteps = listOf(
                "Visit tatatrusts.org Individual Grants -> Medical & Healthcare Scholarships.",
                "Upload semester marks cards (>=60%), college fee structure, and family income details."
            ),
            portalTrapWarning = "Tata Trusts evaluates actual tuition fees paid (excluding hostel/mess in most cycles); attach official fee breakup.",
            lateralEntryNote = "Post-Basic Nursing & PG Medical/Allied students qualify."
        ),
        freshDocuments = listOf(
            "All Previous MBBS / Nursing / Degree Marks Cards",
            "Official College Fee Structure & Fee Paid Receipt",
            "Family Income / Salary Slips & Bank Statement",
            "College Bonafide & Aadhaar Card"
        ),
        renewalDocuments = listOf(
            "Updated RGUHS / University Exam Results",
            "Next Year Fee Receipt"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("MBBS, BDS, Nursing & PG", "Up to Rs 1.5L Fee Grant", "2nd Yr+ Eligible")
    ),
    Scheme(
        id = "adobe_women_tech",
        name = "Adobe India Women-in-Technology Scholarship",
        shortName = "Adobe Women Tech",
        provider = "Adobe India (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Adobe / Buddy4Study",
        portalUrl = "https://www.adobe.com/in/lead/creativecloud/women-in-technology.html",
        benefitSummary = "Tuition fee support (up to Rs 1,00,000), Adobe Creative Cloud/mentorship, and an Adobe India summer internship interview opportunity for women in CS/IT.",
        maxAnnualValueRupees = 100000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = null,
            minMarksPercent = 70,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Female Indian citizens in full-time B.E./B.Tech, Dual Degree, or M.Tech/MS in CS, CSE, AI/ML, or IT at Indian colleges (IISc, NITK, IIIT-B, VTU, etc.)",
                "No upper family income cap—merit & technical leadership based",
                "Includes Adobe India summer internship interview & research mentorship"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply in 3rd year B.E./B.Tech or 1st year M.Tech (typically Sept-Oct).",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN CONTINUING YEARS! Specifically targets pre-final year (3rd yr) B.E./B.Tech and M.Tech women students.",
            missedFirstYearSteps = listOf(
                "Prepare GitHub projects, resume, academic transcripts, and essay responses.",
                "Submit application during the annual Sept-Oct cycle."
            ),
            portalTrapWarning = "Open only to Computer Science / IT / AI / related computing branches.",
            lateralEntryNote = "DCET lateral-entry women in 3rd year CSE/IT are eligible."
        ),
        freshDocuments = listOf(
            "Updated Technical Resume & GitHub / Project Portfolio",
            "Official College Transcripts (All Semesters)",
            "1 Academic Reference Letter & Statement of Purpose"
        ),
        renewalDocuments = listOf(
            "Single-cycle award with internship & mentorship track"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("Women in CSE / IT / AI", "Fee Grant + Adobe Internship", "No Income Ceiling")
    ),
    Scheme(
        id = "google_generation_apac",
        name = "Generation Google Scholarship (APAC / India)",
        shortName = "Generation Google",
        provider = "Google APAC (Buddy4Study Listed)",
        category = SchemeCategory.PRIVATE_CSR,
        portalName = "Google Build Your Future / Buddy4Study",
        portalUrl = "https://buildyourfuture.withgoogle.com/scholarships/generation-google-scholarship-apac",
        benefitSummary = "High-value merit grant (USD 2,500 to USD 10,000 / up to ~Rs 8,30,000 depending on cohort) exclusively for women in CS/Computer Engineering.",
        maxAnnualValueRupees = 830000,
        eligibility = EligibilityCriteria(
            karnatakaDomicileRequired = false,
            allowedCategories = StudentCategory.entries.toSet(),
            girlsOnly = true,
            allowedLevels = setOf(EducationLevel.UG_ENGINEERING, EducationLevel.PG_MASTERS),
            maxIncomeLakhs = null,
            minMarksPercent = 75,
            allowedSeatTypes = SeatType.entries.toSet(),
            extraConditions = listOf(
                "Open to full-time CS / CSE / IT undergraduate or graduate students across India (IISc, NITK, IIIT-B, VTU & all colleges)",
                "Strong academic record, leadership in tech communities, and essay evaluation",
                "No upper family income limit"
            )
        ),
        yearPathRule = YearPathRule(
            firstYearRule = "Apply during 1st/2nd year B.E./B.Tech CSE/IT when APAC applications open (usually Feb-April).",
            missedFirstYearMode = ApplicationMode.ELIGIBLE_ANY_YEAR,
            missedFirstYearSimpleAnswer = "ELIGIBLE IN ANY YEAR! Explicitly welcomes 2nd-year and 3rd-year B.E./B.Tech CSE/IT students.",
            missedFirstYearSteps = listOf(
                "Monitor buildyourfuture.withgoogle.com and Buddy4Study between Feb and April.",
                "Submit academic transcripts, resume, and 2 leadership/coding essays."
            ),
            portalTrapWarning = "Only Computer Science / Computer Engineering / closely related technical degree students qualify.",
            lateralEntryNote = "2nd/3rd year DCET CSE/IT women students qualify."
        ),
        freshDocuments = listOf(
            "Academic Transcripts (Class 12 + All UG Semesters)",
            "Technical Resume & Community Leadership Proof",
            "2 Essay Responses (Tech Impact & Equity)"
        ),
        renewalDocuments = listOf(
            "Cohort-based award for the academic year"
        ),
        stackingGroup = "PRIVATE_CSR",
        highlights = listOf("High-Value Global Tech Grant", "Women in CS / IT", "No Income Limit")
    )
)
