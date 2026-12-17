const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_aprende_123";
const BOB_UID = "bob_aprende_456";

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

function validProfilePayload(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Estudiante Pro",
    email: "estudiante@example.com",
    skillLevel: "Principiante",
    planTier: "Gratis",
    xp: 120,
    streakDays: 1,
    dailyGoalMinutes: 20,
    practiceMinutes: 0,
    completedLessonsCount: 0,
    darkTheme: true,
    soundEffectsEnabled: true,
    voiceTutorEnabled: false,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users are denied read and write access across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("lesson_progress").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("certificates").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("studio_projects").get());
});

test("User profile: owner create, partial update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      planTier: "Premium",
      skillLevel: "Intermedio",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field & future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 500,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ xp: 9999, updatedAt: new Date(Date.now() - 500) }));
  // List on /users denied
  await assertFails(aliceDb.collection("users").get());
});

test("Lesson progress: Kotlin-mirrored create, partial update, and isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const progressRef = aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").doc("piano_desde_cero_piano_l1");

  await assertSucceeds(
    progressRef.set({
      userId: ALICE_UID,
      courseId: "piano_desde_cero",
      lessonId: "piano_l1",
      title: "Postura y primeras notas",
      category: "Instrumentos • Piano",
      score: 100,
      completed: true,
      favorite: false,
      xpEarned: 60,
      createdAt: now,
      updatedAt: now,
    })
  );

  // List subcollection by owner succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").get()
  );

  // Partial favorite toggle succeeds
  await assertSucceeds(
    progressRef.update({
      favorite: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject modifying createdAt or @DocumentId 'id' injection
  await assertFails(
    progressRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").doc("extra_id_test").set({
      id: "extra_id_test",
      userId: ALICE_UID,
      courseId: "piano_desde_cero",
      lessonId: "piano_l2",
      title: "Acordes",
      category: "Piano",
      score: 100,
      completed: true,
      favorite: false,
      xpEarned: 60,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user list denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("lesson_progress").get());
});

test("Certificates, Studio Projects, and Daily Challenges enforce strict schemas", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const certRef = aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("cert_piano_desde_cero");
  await assertSucceeds(
    certRef.set({
      userId: ALICE_UID,
      courseId: "piano_desde_cero",
      courseTitle: "Piano desde Cero",
      academyName: "Instrumentos • Piano",
      recipientName: "Alicia",
      level: "Principiante",
      score: 95,
      verificationCode: "AP-ALIC-PIAN-1234",
      createdAt: now,
      updatedAt: now,
    })
  );
  // Certificates are immutable after issuance
  await assertFails(certRef.update({ score: 100, updatedAt: new Date(Date.now() - 500) }));

  const projRef = aliceDb.collection("users").doc(ALICE_UID).collection("studio_projects").doc("proj_1");
  await assertSucceeds(
    projRef.set({
      userId: ALICE_UID,
      title: "Adoración en Do",
      bpm: 110,
      keySignature: "Do Mayor (C)",
      instrumentPreset: "Piano de Cola",
      patternJson: "[[true,false,true,false,true,false,true,false]]",
      hasVocalRecording: false,
      durationSeconds: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  const challengeRef = aliceDb.collection("users").doc(ALICE_UID).collection("daily_challenges").doc("2026-12-17_reto_1");
  await assertSucceeds(
    challengeRef.set({
      userId: ALICE_UID,
      challengeId: "reto_1",
      title: "Practica 5 notas",
      xpReward: 60,
      completed: true,
      dateKey: "2026-12-17",
      createdAt: now,
      updatedAt: now,
    })
  );
});
