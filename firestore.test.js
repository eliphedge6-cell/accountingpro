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
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, email = "alice@example.com") {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Alice Adeyemi",
    email,
    institution: "University of Lagos",
    department: "Accounting",
    academicLevel: "UNIVERSITY",
    planTier: "FREE",
    dailyGoalMinutes: 45,
    studyMinutesToday: 15,
    streakDays: 3,
    aiCallsToday: 1,
    lastActiveDate: "2026-12-11",
    completedLessonIds: ["fa_intro"],
    bookmarkedLessonIds: [],
    difficultTopics: ["Variance Analysis"],
    achievements: ["First Ledger Opened"],
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated access is denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("community_posts").where("flagged", "==", false).get());
  await assertFails(unauth.collection("courses").where("published", "==", true).get());
});

test("User profile create, partial update, and cross-user PII isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      studyMinutesToday: 30,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user PII read & write must fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: new Date(Date.now() - 1000) }));

  // Future timestamp must fail
  const badPayload = validProfilePayload(BOB_UID, "bob@example.com");
  badPayload.createdAt = new Date(Date.now() + 60000);
  await assertFails(bobDb.collection("users").doc(BOB_UID).set(badPayload));
});

test("User notes, exam attempts, and study plans enforce ownership and immutable createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "IAS 16 Depreciation Summary",
      subject: "Financial Accounting",
      topic: "Depreciation",
      mode: "Revision Notes",
      content: "Straight line and reducing balance comparison...",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyPlans").doc("plan_1").set({
      userId: ALICE_UID,
      title: "ICAN Financial Reporting Prep",
      subject: "Financial Accounting",
      dayOfWeek: "Monday",
      timeSlot: "18:00",
      targetDateLabel: "2026-12-20",
      durationMinutes: 60,
      completed: false,
      examMilestone: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyPlans").doc("plan_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Community posts allow filtered feed and reply count increments; moderation requires admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "eliphedge6@gmail.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("community_posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorLevel: "University",
      category: "Academic Question",
      studyGroup: "ICAN Skills",
      title: "How to treat revaluation surplus under IAS 16?",
      body: "Does revaluation surplus go to OCI or Profit or Loss?",
      replyCount: 0,
      flagged: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered query succeeds, unfiltered query fails
  await assertSucceeds(aliceDb.collection("community_posts").where("flagged", "==", false).get());
  await assertFails(aliceDb.collection("community_posts").get());

  // Bob can reply and increment replyCount by 1
  await assertSucceeds(
    bobDb.collection("community_posts").doc("post_1").collection("replies").doc("rep_1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Bob",
      authorLevel: "ACCA",
      body: "Upward revaluation goes to OCI and Revaluation Surplus reserve.",
      flagged: false,
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("community_posts").doc("post_1").update({
      replyCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Spoofed unverified admin email cannot flag or publish courses
  const spoofAdminDb = testEnv.authenticatedContext("spoof_1", {
    email: "eliphedge6@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofAdminDb.collection("community_posts").doc("post_1").update({
      flagged: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin can flag post & publish course
  await assertSucceeds(
    adminDb.collection("community_posts").doc("post_1").update({
      flagged: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    adminDb.collection("courses").doc("course_1").set({
      subject: "Taxation",
      topic: "Nigerian Finance Act",
      title: "Small Company CIT Exemption",
      summary: "Turnover threshold rules for Nigerian companies.",
      content: "Companies with gross turnover of N25m or less are exempt from CIT.",
      workedExample: "Turnover = N18m -> CIT Rate = 0%.",
      level: "Professional",
      published: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
});
