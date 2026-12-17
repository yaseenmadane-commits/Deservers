const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function pastDate(msOffset = 1000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("peer_solutions").where("visibility", "==", "PUBLISHED").get());
  await assertFails(
    unauthDb.collection("peer_solutions").doc("sol_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      schemeId: "arivu_loan",
      schemeName: "Arivu Education Loan Scheme",
      situationTag: "MISSED_FIRST_YEAR",
      problemTitle: "Missed 1st year Arivu loan",
      solutionSteps: "Apply as Renewal applicant on KMDC portal in 2nd year with bonafide.",
      visibility: "PUBLISHED",
      helpfulCount: 0,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );
});

test("User profile: owner create, partial update, cross-user isolation, and future timestamp rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav K",
      domicileState: "Karnataka",
      category: "OBC_2A_3A_3B",
      minorityGroup: "MUSLIM",
      gender: "MALE",
      educationLevel: "UG_ENGINEERING",
      currentStudyYear: 2,
      missedFirstYear: true,
      incomeLakhs: 3.5,
      seatType: "GOVT_KCET_NEET",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currentStudyYear: 3,
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hack", updatedAt: pastDate(500) }));

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Tracked schemes: owner create/list/update/delete and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tracked_schemes").doc("arivu_loan").set({
      schemeId: "arivu_loan",
      schemeName: "Arivu Education Loan Scheme",
      applicationMode: "RENEWAL",
      status: "PREPARING",
      checkedDocs: ["Aadhaar", "KEA Admission Order"],
      personalNote: "District KMDC check pending",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tracked_schemes").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tracked_schemes").doc("arivu_loan").update({
      status: "APPLIED",
      checkedDocs: ["Aadhaar", "KEA Admission Order", "Indemnity Bond"],
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tracked_schemes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tracked_schemes").doc("arivu_loan").delete());

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tracked_schemes").doc("arivu_loan").delete()
  );
});

test("Peer solutions: publish, filtered query, unfiltered query denied, atomic upvote & double-vote blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("peer_solutions").doc("sol_arivu_1").set({
      authorId: ALICE_UID,
      authorName: "Aarav K",
      schemeId: "arivu_loan",
      schemeName: "Arivu Education Loan Scheme",
      situationTag: "MISSED_FIRST_YEAR",
      problemTitle: "Missed Arivu in 1st Year, Portal Blocked Fresh in 2nd Year",
      solutionSteps: "Select Renewal Applicant in KMDC portal, upload 1st year marks card, bonafide, and visit district KMDC office for first-time renewal verification.",
      outcomeNote: "Sanctioned within 3 weeks",
      visibility: "PUBLISHED",
      helpfulCount: 0,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  // Filtered query matching rule succeeds
  await assertSucceeds(
    bobDb.collection("peer_solutions").where("visibility", "==", "PUBLISHED").get()
  );

  // Unfiltered query fails
  await assertFails(bobDb.collection("peer_solutions").get());

  // Bob cannot hijack or directly inflate helpfulCount without atomic vote doc
  await assertFails(
    bobDb.collection("peer_solutions").doc("sol_arivu_1").update({
      helpfulCount: 10,
      updatedAt: pastDate(1000),
    })
  );

  // Bob's atomic batch upvote succeeds
  const batch = bobDb.batch();
  batch.update(bobDb.collection("peer_solutions").doc("sol_arivu_1"), {
    helpfulCount: 1,
    updatedAt: pastDate(1000),
  });
  batch.set(
    bobDb.collection("peer_solutions").doc("sol_arivu_1").collection("helpful_votes").doc(BOB_UID),
    {
      voterId: BOB_UID,
      createdAt: pastDate(1000),
    }
  );
  batch.set(
    bobDb.collection("users").doc(BOB_UID).collection("voted_solutions").doc("sol_arivu_1"),
    {
      solutionId: "sol_arivu_1",
      createdAt: pastDate(1000),
    }
  );
  await assertSucceeds(batch.commit());

  // Second vote by Bob fails
  const batch2 = bobDb.batch();
  batch2.update(bobDb.collection("peer_solutions").doc("sol_arivu_1"), {
    helpfulCount: 2,
    updatedAt: pastDate(500),
  });
  batch2.set(
    bobDb.collection("peer_solutions").doc("sol_arivu_1").collection("helpful_votes").doc(BOB_UID),
    {
      voterId: BOB_UID,
      createdAt: pastDate(500),
    }
  );
  await assertFails(batch2.commit());
});

test("Community discussion board: question post, atomic threaded replies, filtered list query, and author delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Alice posts a question about SSP renewal
  await assertSucceeds(
    aliceDb.collection("peer_solutions").doc("q_ssp_1").set({
      authorId: ALICE_UID,
      authorName: "Aarav K",
      schemeId: "ssp_obc_bcwd",
      schemeName: "SSP Post-Matric OBC",
      postType: "QUESTION",
      situationTag: "RENEWAL_TRAP",
      problemTitle: "SSP renewal asking for new e-Attestation ID in 3rd year?",
      solutionSteps: "My 2nd year SSP was sanctioned, now 3rd year portal asks for college e-Attestation again. Should I re-submit?",
      visibility: "PUBLISHED",
      helpfulCount: 0,
      replyCount: 0,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  // Bob submits an atomic reply + increments replyCount
  const replyBatch = bobDb.batch();
  replyBatch.set(
    bobDb.collection("peer_solutions").doc("q_ssp_1").collection("replies").doc("rep_1"),
    {
      solutionId: "q_ssp_1",
      authorId: BOB_UID,
      authorName: "Sneha R",
      body: "Yes, every academic year requires fresh college e-Attestation for fee receipt and marks card.",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    }
  );
  replyBatch.update(bobDb.collection("peer_solutions").doc("q_ssp_1"), {
    replyCount: 1,
    lastReplyId: "rep_1",
    updatedAt: pastDate(1000),
  });
  await assertSucceeds(replyBatch.commit());

  // Filtered replies query matching rule succeeds
  await assertSucceeds(
    aliceDb.collection("peer_solutions").doc("q_ssp_1").collection("replies").where("solutionId", "==", "q_ssp_1").get()
  );

  // Unfiltered replies query fails
  await assertFails(
    aliceDb.collection("peer_solutions").doc("q_ssp_1").collection("replies").get()
  );

  // Alice cannot delete Bob's reply; Bob can delete his own reply
  await assertFails(aliceDb.collection("peer_solutions").doc("q_ssp_1").collection("replies").doc("rep_1").delete());
  await assertSucceeds(bobDb.collection("peer_solutions").doc("q_ssp_1").collection("replies").doc("rep_1").delete());
});

test("Live scheme updates: authenticated create/list, http URL rejection, and owner-only modify/delete", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertFails(unauthDb.collection("scheme_updates").where("visibility", "==", "PUBLISHED").get());

  // Non-https portalUrl rejected
  await assertFails(
    aliceDb.collection("scheme_updates").doc("upd_bad").set({
      authorId: ALICE_UID,
      authorName: "Aarav K",
      schemeTitle: "SSP Post-Matric 2026 Extension",
      portalName: "SSP Karnataka",
      portalUrl: "http://ssp.postmatric.karnataka.gov.in",
      updateType: "DEADLINE_EXTENDED",
      deadlineLabel: "31 Dec 2026",
      summary: "Department extended e-Attestation deadline for 2026-27 cycle.",
      visibility: "PUBLISHED",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  // Valid update succeeds
  await assertSucceeds(
    aliceDb.collection("scheme_updates").doc("upd_ssp_1").set({
      authorId: ALICE_UID,
      authorName: "Aarav K",
      schemeTitle: "SSP Post-Matric 2026 Extension",
      portalName: "SSP Karnataka",
      portalUrl: "https://ssp.postmatric.karnataka.gov.in",
      updateType: "DEADLINE_EXTENDED",
      deadlineLabel: "31 Dec 2026",
      summary: "Department extended e-Attestation and Fresh/Renewal window for 2026-27 cycle.",
      visibility: "PUBLISHED",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  // Bob can query published updates with matching filter; unfiltered list denied
  await assertSucceeds(bobDb.collection("scheme_updates").where("visibility", "==", "PUBLISHED").get());
  await assertFails(bobDb.collection("scheme_updates").get());

  // Bob cannot edit or delete Alice's update
  await assertFails(
    bobDb.collection("scheme_updates").doc("upd_ssp_1").update({
      deadlineLabel: "Tampered Date",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(bobDb.collection("scheme_updates").doc("upd_ssp_1").delete());

  // Alice can delete her own update
  await assertSucceeds(aliceDb.collection("scheme_updates").doc("upd_ssp_1").delete());
});
