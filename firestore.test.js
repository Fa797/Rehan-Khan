const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

function validProfilePayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    displayName: "Alex Mercer",
    weightKg: 72.5,
    heightCm: 178.0,
    age: 29,
    gender: "MALE",
    activityLevel: "MODERATE",
    fitnessGoal: "MUSCLE_GAIN",
    dietPersonaId: "athletic_bulk",
    dailyCalorieGoal: 2800,
    dailyProteinGoalG: 185,
    dailyCarbsGoalG: 340,
    dailyFatGoalG: 80,
    dailyWaterGoalMl: 3000,
    createdAt: now,
    updatedAt: now,
  };
}

function validWorkoutPayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    programId: "upper_power",
    programTitle: "Upper Body Minimal Strength",
    category: "STRENGTH",
    durationMinutes: 35,
    caloriesBurned: 260,
    completedExercises: 5,
    dateKey: "2026-12-02",
    createdAt: now,
    updatedAt: now,
  };
}

function validMealPayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    name: "Salmon Quinoa Bowl",
    mealType: "LUNCH",
    calories: 620,
    proteinG: 44,
    carbsG: 56,
    fatG: 22,
    dateKey: "2026-12-02",
    createdAt: now,
    updatedAt: now,
  };
}

function validWaterPayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    amountMl: 350,
    dateKey: "2026-12-02",
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user cannot read or write any user profile or logs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("workoutLogs").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("waterLogs")
      .doc("w1")
      .set(validWaterPayload(ALICE_UID))
  );
});

test("UserProfile: owner create, partial update, immutable checks, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Valid create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );

  // Valid read by owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // List /users denied
  await assertFails(aliceDb.collection("users").get());

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dietPersonaId: "lean_cut",
      dailyCalorieGoal: 2100,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt cannot change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / @DocumentId 'id' field
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      ...validProfilePayload(BOB_UID),
      id: BOB_UID,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...validProfilePayload(BOB_UID),
      isAdmin: true,
    })
  );
});

test("WorkoutLogs: create, list, optional notes, cross-user denial, and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Empty subcollection list succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workoutLogs").get()
  );

  // Create without optional notes
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workoutLogs")
      .doc("log_1")
      .set(validWorkoutPayload(ALICE_UID))
  );

  // Create with optional notes
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workoutLogs")
      .doc("log_2")
      .set({
        ...validWorkoutPayload(ALICE_UID),
        notes: "Felt strong on overhead press",
      })
  );

  // Invalid category or future timestamp fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workoutLogs")
      .doc("log_bad_cat")
      .set({
        ...validWorkoutPayload(ALICE_UID),
        category: "INVALID_CAT",
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workoutLogs")
      .doc("log_future")
      .set(validWorkoutPayload(ALICE_UID, new Date(Date.now() + 60000)))
  );

  // Cross-user list and delete denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("workoutLogs").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workoutLogs")
      .doc("log_1")
      .delete()
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workoutLogs")
      .doc("log_1")
      .delete()
  );
});

test("NutritionLogs & WaterLogs: create, query by dateKey, update, delete, and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("nutritionLogs")
      .doc("meal_1")
      .set(validMealPayload(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("nutritionLogs")
      .where("dateKey", "==", "2026-12-02")
      .get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("nutritionLogs")
      .doc("meal_1")
      .update({
        calories: 650,
        proteinG: 48,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Invalid dateKey rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("nutritionLogs")
      .doc("meal_bad")
      .set({
        ...validMealPayload(ALICE_UID),
        dateKey: "12-02-2026",
      })
  );

  // Water logs create, query, bounds, delete
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("waterLogs")
      .doc("water_1")
      .set(validWaterPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("waterLogs")
      .where("dateKey", "==", "2026-12-02")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("waterLogs")
      .doc("water_too_much")
      .set({
        ...validWaterPayload(ALICE_UID),
        amountMl: 9999,
      })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("waterLogs")
      .doc("water_1")
      .get()
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("waterLogs")
      .doc("water_1")
      .delete()
  );
});
