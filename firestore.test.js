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

function validProfilePayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    username: "QuantAce",
    avatarId: "cosmic_owl",
    xp: 250,
    coins: 80,
    level: 2,
    streakDays: 3,
    lastPlayedDate: "2026-12-02",
    gamesPlayed: 4,
    totalCorrect: 32,
    totalAnswered: 40,
    dailyChallengeDate: "2026-12-02",
    dailyChallengeDone: true,
    weeklyChallengeCount: 4,
    weeklyXp: 250,
    weeklyTrend: [0, 0, 50, 80, 120, 0, 0],
    unlockedAchievements: ["first_win", "streak_3"],
    bestSequence: 450,
    bestSpeed: 620,
    bestLogic: 380,
    bestPercent: 400,
    bestData: 300,
    bestMissions: 500,
    lastModePlayed: "NUMBER_SEQUENCE",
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("leaderboard").where("xp", ">=", 0).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
});

test("User profile create, partial update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 350,
      coins: 110,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject createdAt tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field (Shadow Update test)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      username: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Subcollections: topic_stats, sessions, mistakes enforce owner isolation and validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("topic_stats").doc("NUMERICAL_ABILITY").set({
      topicId: "NUMERICAL_ABILITY",
      difficulty: "INTERMEDIATE",
      answered: 10,
      correct: 8,
      totalTimeMs: 42000,
      consecutiveCorrect: 3,
      consecutiveWrong: 0,
      bestScore: 520,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("topic_stats").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_1").set({
      modeId: "NUMBER_SEQUENCE",
      difficulty: "INTERMEDIATE",
      totalQuestions: 8,
      correctCount: 7,
      wrongCount: 1,
      score: 640,
      xpEarned: 120,
      coinsEarned: 35,
      avgResponseMs: 4800,
      accuracyPercent: 88,
      playedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mistakes").doc("m_1").set({
      topic: "PERCENTAGE",
      modeId: "PERCENTAGE_RATIO",
      questionText: "What is 15% of 200?",
      userAnswer: "25",
      correctAnswer: "30",
      explanation: "0.15 x 200 = 30",
      createdAt: now,
    })
  );

  // Cross-user subcollection access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("topic_stats").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sessions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("mistakes").get());
});

test("Leaderboard allows filtered query by signed-in users and blocks cross-user writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "QuantAce",
      avatarId: "cosmic_owl",
      xp: 250,
      level: 2,
      streakDays: 3,
      accuracyPercent: 80,
      updatedAt: now,
    })
  );

  // Filtered query matching Kotlin repository
  await assertSucceeds(
    bobDb.collection("leaderboard").where("xp", ">=", 0).orderBy("xp", "desc").limit(25).get()
  );

  // Unfiltered query must fail
  await assertFails(bobDb.collection("leaderboard").get());

  // Bob cannot overwrite Alice's leaderboard entry
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      xp: 999999,
      updatedAt: now,
    })
  );
});
