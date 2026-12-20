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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated users cannot read or write SignClass user data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sign_progress").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("practice_logs").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Sneaky",
      roleLabel: "Parent",
      streakDays: 0,
      totalSessions: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Owner can create and partially update UserProfile; ghosts and future timestamps fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ananya",
      roleLabel: "Parent",
      streakDays: 1,
      totalSessions: 2,
      lastPracticeDay: "2026-12-20",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleLabel: "Teacher",
      streakDays: 2,
      totalSessions: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot list /users collection
  await assertFails(aliceDb.collection("users").get());

  // Cannot mutate createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid roleLabel & ghost fields
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleLabel: "Admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      streakDays: 5,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can manage sign_progress and list empty or populated subcollection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Empty subcollection list must succeed without referencing resource.data
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sign_progress").get()
  );

  // Valid Kotlin create payload (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sign_progress")
      .doc("school_teacher")
      .set({
        userId: ALICE_UID,
        signId: "school_teacher",
        packId: "school",
        mastered: false,
        bookmarked: true,
        bestScore: 76,
        practiceCount: 1,
        lastFeedback: "Great hand height!",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Partial update
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sign_progress")
      .doc("school_teacher")
      .update({
        mastered: true,
        bestScore: 92,
        practiceCount: 2,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject @DocumentId `id` field on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sign_progress")
      .doc("school_book")
      .set({
        id: "school_book",
        userId: ALICE_UID,
        signId: "school_book",
        packId: "school",
        mastered: false,
        bookmarked: false,
        bestScore: 0,
        practiceCount: 0,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject out-of-range score
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sign_progress")
      .doc("school_teacher")
      .update({
        bestScore: 150,
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Owner can create, list, and delete immutable practice_logs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("practice_logs").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("practice_logs")
      .doc("log_01")
      .set({
        userId: ALICE_UID,
        signId: "food_water",
        signTitle: "Water",
        packId: "food",
        accuracyScore: 88,
        status: "GREAT",
        summary: "Clear palm orientation and gentle tap near chin.",
        tip: "Keep your smile relaxed and eyes engaged.",
        createdAt: created,
      })
  );

  // Logs are immutable on update
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("practice_logs")
      .doc("log_01")
      .update({ accuracyScore: 100 })
  );

  // Invalid status rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("practice_logs")
      .doc("log_02")
      .set({
        userId: ALICE_UID,
        signId: "food_water",
        signTitle: "Water",
        packId: "food",
        accuracyScore: 50,
        status: "UNKNOWN",
        summary: "Bad status",
        createdAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("practice_logs")
      .doc("log_01")
      .delete()
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      roleLabel: "Parent",
      streakDays: 3,
      totalSessions: 4,
      createdAt: created,
      updatedAt: created,
    });
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("sign_progress")
      .doc("family_mother")
      .set({
        userId: ALICE_UID,
        signId: "family_mother",
        packId: "family",
        mastered: true,
        bookmarked: true,
        bestScore: 95,
        practiceCount: 3,
        createdAt: created,
        updatedAt: created,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("sign_progress").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sign_progress")
      .doc("family_mother")
      .update({
        mastered: false,
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});
