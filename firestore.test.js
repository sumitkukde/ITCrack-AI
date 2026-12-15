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

function validProfilePayload(uid, timestampDate) {
  return {
    userId: uid,
    displayName: "Alice Dev",
    email: "alice@example.com",
    photoUrl: "https://example.com/alice.png",
    selectedDomain: "SALESFORCE",
    timeline: "PLAN_15",
    companyTrack: "CONSULTING_BIG4",
    completedTaskIds: [],
    masteredCardIds: [],
    practicedPeerPromptIds: [],
    streakDays: 1,
    lastStreakEpochDay: 20400,
    totalActiveDays: 1,
    aptitudeSolved: 0,
    aptitudeCorrect: 0,
    techSolved: 0,
    techCorrect: 0,
    savedResume: "",
    createdAt: timestampDate,
    updatedAt: timestampDate,
  };
}

function validScorecardPayload(uid, timestampDate) {
  return {
    userId: uid,
    overallScore: 84,
    technicalDepth: 85,
    communicationScore: 82,
    problemSolvingScore: 86,
    verdict: "Strong Salesforce readiness with crisp trigger bulkification clarity.",
    strengths: ["Clear governor limit explanation", "Structured STAR storytelling"],
    improvements: ["Mention async Apex queueables earlier"],
    nextAction: "Practice 2 LWC event communication scenarios",
    domainLabel: "Salesforce",
    personaLabel: "Domain Technical Panel",
    createdAt: timestampDate,
  };
}

function validPeerSessionPayload(uid, timestampDate) {
  return {
    userId: uid,
    partnerName: "Sam (Alumni)",
    domainTitle: "Salesforce",
    formatLabel: "1:1 Peer Swap",
    slotLabel: "Today 7:00 PM",
    roleLabel: "Swap (Both Roles)",
    completed: false,
    createdAt: timestampDate,
    updatedAt: timestampDate,
  };
}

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

test("Unauthenticated user: denied all reads and writes across profiles, scorecards, and peerSessions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("scorecards").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("peerSessions").get());
});

test("Authenticated owner: profile creation, check-in streak update, and study progress updates succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  // Create initial Day 1 profile (matches FirestoreProfileRepository create)
  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID, created)));
  await assertSucceeds(profileRef.get());

  // Day 2 check-in update
  await assertSucceeds(
    profileRef.update({
      displayName: "Alice Dev Updated",
      streakDays: 2,
      lastStreakEpochDay: 20401,
      totalActiveDays: 2,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Study progress update (domain, tasks, resume, quiz stats)
  await assertSucceeds(
    profileRef.update({
      selectedDomain: "FRONTEND",
      timeline: "MASTERY_30",
      companyTrack: "PRODUCT_STARTUP",
      completedTaskIds: ["frontend_d1_t1"],
      masteredCardIds: ["card_react_1"],
      aptitudeSolved: 5,
      aptitudeCorrect: 4,
      savedResume: "Frontend React & TypeScript Engineer.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Student personal & academic details update
  await assertSucceeds(
    profileRef.update({
      displayName: "Alice Sharma",
      age: 21,
      course: "B.Tech Computer Science",
      collegeName: "NIT Surathkal",
      phoneNumber: "+91 9876543210",
      location: "Bengaluru, India",
      graduationYear: "2026",
      careerGoal: "Frontend Developer at a Product Startup",
      skillsSummary: "React, TypeScript, CSS, Figma",
      privacyAccepted: true,
      profileCompleted: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject out-of-bounds student age
  await assertFails(
    profileRef.update({
      age: 8,
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Security bounds: reject profile @DocumentId, ghost fields, invalid enums, future timestamps, and immutable mutations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  // Reject extra `id` field (@DocumentId guard)
  const withId = { ...validProfilePayload(ALICE_UID, created), id: ALICE_UID };
  await assertFails(aliceDb.collection("users").doc("extra_id_doc").set(withId));

  // Reject ghost field
  const withGhost = { ...validProfilePayload(ALICE_UID, created), isAdmin: true };
  await assertFails(profileRef.set(withGhost));

  // Reject invalid domain enum
  const badDomain = { ...validProfilePayload(ALICE_UID, created), selectedDomain: "INVALID_DOMAIN" };
  await assertFails(profileRef.set(badDomain));

  // Reject future timestamp
  const futureDate = new Date(Date.now() + 60000);
  const futurePayload = validProfilePayload(ALICE_UID, futureDate);
  await assertFails(profileRef.set(futurePayload));

  // Create valid doc first, then ensure immutable fields & collection list cannot be abused
  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID, created)));

  // Reject changing createdAt
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject changing userId
  await assertFails(
    profileRef.update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Collection-wide /users list is blocked even for signed-in users
  await assertFails(aliceDb.collection("users").get());
});

test("Cross-user isolation: Bob cannot read or mutate Alice's profile, scorecards, or peerSessions", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created));
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("scorecards")
      .doc("sc_1")
      .set(validScorecardPayload(ALICE_UID, created));
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("peerSessions")
      .doc("ps_1")
      .set(validPeerSessionPayload(ALICE_UID, created));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ streakDays: 99, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("scorecards").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("peerSessions").get());
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("peerSessions")
      .doc("ps_1")
      .update({ completed: true, updatedAt: new Date(Date.now() - 1000) })
  );
});

test("Subcollections: owner can create, list, toggle peerSessions, create & list scorecards, and cannot mutate scorecards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty subcollection list queries must succeed cleanly
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("scorecards").orderBy("createdAt", "desc").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("peerSessions").orderBy("createdAt", "desc").get()
  );

  // Create scorecard & verify update is blocked
  const scRef = aliceDb.collection("users").doc(ALICE_UID).collection("scorecards").doc("sc_1");
  await assertSucceeds(scRef.set(validScorecardPayload(ALICE_UID, created)));
  await assertFails(scRef.update({ overallScore: 100 }));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("scorecards").orderBy("createdAt", "desc").get()
  );

  // Create peer session, toggle completed, verify disallowed field update fails, and delete succeeds
  const psRef = aliceDb.collection("users").doc(ALICE_UID).collection("peerSessions").doc("ps_1");
  await assertSucceeds(psRef.set(validPeerSessionPayload(ALICE_UID, created)));
  await assertSucceeds(
    psRef.update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    psRef.update({
      partnerName: "Tampered Partner",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(psRef.delete());
});
