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
const ADMIN_UID = "admin_777";
const ADMIN_EMAIL = "markidsbrothers@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, username, email) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    username,
    email,
    money: 5000,
    hp: 100,
    hasSim: false,
    hasStnk: false,
    hasPajak: false,
    selectedBikeId: "mia_starter",
    ownedBikes: ["mia_starter"],
    completedMainQuests: [],
    completedSideQuests: [],
    redeemedCodes: [],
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, "alice99", "alice@test.com")));
  await assertFails(db.collection("public_players").where("online", "==", true).get());
  await assertFails(db.collection("world_config").doc("update_schedule").get());
});

test("Owner can create and partially update profile; shadow fields and cross-user access rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@test.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@test.com", email_verified: true }).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, "fathani_01", "alice@test.com")));

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      money: 25000,
      hasSim: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow field injection rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Cross-user read/write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ money: 0, updatedAt: new Date(Date.now() - 500) }));
});

test("Bike mods subcollection obeys owner isolation and enum validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bike_mods").doc("mia_starter").set({
      userId: ALICE_UID,
      bikeId: "mia_starter",
      exhaust: "RACING",
      rim: "GOLD_ALLOY",
      paint: "NEON_CYAN",
      engine: "BORE_UP_150",
      nosInstalled: true,
      tire: "DRAG_SLICK",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bike_mods").get()
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bike_mods").get()
  );
});

test("Multiplayer public_players enforces filtered online query and prevents non-admin badge spoofing", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Non-admin cannot set adminBadge: true
  await assertFails(
    aliceDb.collection("public_players").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "fathani_01",
      bikeId: "mia_starter",
      posX: 10.0,
      posY: 0.0,
      posZ: 20.0,
      heading: 0.5,
      speedKmh: 45.0,
      bodyScale: 1.0,
      online: true,
      adminBadge: true,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("public_players").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "fathani_01",
      bikeId: "mia_starter",
      posX: 10.0,
      posY: 0.0,
      posZ: 20.0,
      heading: 0.5,
      speedKmh: 45.0,
      bodyScale: 1.0,
      online: true,
      adminBadge: false,
      updatedAt: now,
    })
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(aliceDb.collection("public_players").where("online", "==", true).get());
  // Unfiltered list fails
  await assertFails(aliceDb.collection("public_players").get());
});

test("Admin grants, email verification spoofing check, and world_config update schedule", async () => {
  const spoofAdminDb = testEnv.authenticatedContext(BOB_UID, { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Unverified email spoof rejected
  await assertFails(
    spoofAdminDb.collection("world_config").doc("update_schedule").set({
      updateTitle: "Batulicin Patch",
      targetEpochMillis: Date.now() + 3600000,
      updatedByUid: BOB_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Verified admin succeeds
  await assertSucceeds(
    realAdminDb.collection("world_config").doc("update_schedule").set({
      updateTitle: "Batulicin Patch",
      targetEpochMillis: Date.now() + 3600000,
      updatedByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Signed-in user can read update_schedule
  await assertSucceeds(aliceDb.collection("world_config").doc("update_schedule").get());

  // Admin creates money grant for Alice; Alice claims it
  await assertSucceeds(
    realAdminDb.collection("admin_grants").doc("grant_1").set({
      targetUid: ALICE_UID,
      targetUsername: "fathani_01",
      amount: 100000,
      grantedByUid: ADMIN_UID,
      claimed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("admin_grants").where("targetUid", "==", ALICE_UID).get()
  );

  await assertSucceeds(
    aliceDb.collection("admin_grants").doc("grant_1").update({
      claimed: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
