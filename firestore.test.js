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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    name: "Miriam Thomas",
    age: 27,
    denomination: "Catholic",
    church: "St. Mary's Basilica",
    baptized: "Yes",
    city: "Bengaluru",
    profession: "Nurse / B.Sc",
    about: "Family-oriented and active in choir.",
    verified: false,
    published: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validInterestPayload(targetProfileId, overrides = {}) {
  return {
    targetProfileId,
    targetName: "Rohan Mathew",
    targetDenomination: "Catholic",
    targetCity: "Kochi",
    targetChurch: "Sacred Heart Church",
    createdAt: new Date(Date.now() - 2000),
    ...overrides,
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

test("Unauthenticated user: cannot read or write profiles or interests", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("profiles").where("published", "==", true).get());
  await assertFails(
    unauthDb.collection("profiles").doc("p1").set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("interests").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("interests")
      .doc("starter_rohan")
      .set(validInterestPayload("starter_rohan"))
  );
});

test("Authenticated user: valid Kotlin profile create, filtered query, partial update, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create without @DocumentId 'id' field
  await assertSucceeds(
    aliceDb
      .collection("profiles")
      .doc("profile_miriam")
      .set(validProfilePayload(ALICE_UID, { createdAt: created, updatedAt: created }))
  );

  // Filtered community query matching Kotlin repository
  await assertSucceeds(
    aliceDb.collection("profiles").where("published", "==", true).get()
  );

  // Filtered owner query matching Kotlin repository
  await assertSucceeds(
    aliceDb.collection("profiles").where("userId", "==", ALICE_UID).get()
  );

  // Unfiltered top-level query must fail (Rules are not filters)
  await assertFails(aliceDb.collection("profiles").get());

  // Partial update preserving createdAt and verified
  await assertSucceeds(
    aliceDb.collection("profiles").doc("profile_miriam").update({
      city: "Chennai",
      profession: "Senior Nurse",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Delete own profile
  await assertSucceeds(
    aliceDb.collection("profiles").doc("profile_miriam").delete()
  );
});

test("Security bounds: reject self-verification, ghost fields, @DocumentId id field, invalid bounds, and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Self-verifying on create must fail
  await assertFails(
    aliceDb
      .collection("profiles")
      .doc("p_verified")
      .set(validProfilePayload(ALICE_UID, { verified: true }))
  );

  // Ghost field / @DocumentId 'id' in payload must fail
  await assertFails(
    aliceDb
      .collection("profiles")
      .doc("p_with_id")
      .set(validProfilePayload(ALICE_UID, { id: "p_with_id" }))
  );

  // Invalid age (< 21) must fail
  await assertFails(
    aliceDb
      .collection("profiles")
      .doc("p_young")
      .set(validProfilePayload(ALICE_UID, { age: 19 }))
  );

  // Invalid denomination must fail
  await assertFails(
    aliceDb
      .collection("profiles")
      .doc("p_denom")
      .set(validProfilePayload(ALICE_UID, { denomination: "Other" }))
  );

  // Future timestamp must fail
  await assertFails(
    aliceDb
      .collection("profiles")
      .doc("p_future")
      .set(validProfilePayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Spoofing another userId must fail
  await assertFails(
    aliceDb
      .collection("profiles")
      .doc("p_spoof")
      .set(validProfilePayload(BOB_UID))
  );
});

test("Cross-user isolation: Bob cannot modify or delete Alice's profile, and Alice cannot mutate immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("profiles")
      .doc("alice_prof")
      .set(validProfilePayload(ALICE_UID, { createdAt: created, updatedAt: created }))
  );

  // Bob can read published profile
  await assertSucceeds(bobDb.collection("profiles").doc("alice_prof").get());

  // Bob cannot update or delete Alice's profile
  await assertFails(
    bobDb.collection("profiles").doc("alice_prof").update({
      city: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("profiles").doc("alice_prof").delete());

  // Alice cannot elevate verified to true or change createdAt on update
  await assertFails(
    aliceDb.collection("profiles").doc("alice_prof").update({
      verified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("profiles").doc("alice_prof").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Sent interests: owner can create, list, and delete; cross-user access and updates fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const aliceInterests = aliceDb.collection("users").doc(ALICE_UID).collection("interests");

  await assertSucceeds(
    aliceInterests.doc("starter_rohan").set(validInterestPayload("starter_rohan"))
  );

  // List own interests (subcollection)
  await assertSucceeds(aliceInterests.get());

  // Mismatched targetProfileId vs docId must fail
  await assertFails(
    aliceInterests.doc("starter_hannah").set(validInterestPayload("starter_rohan"))
  );

  // Update is forbidden on interests (create/delete toggle only)
  await assertFails(
    aliceInterests.doc("starter_rohan").update({ targetCity: "Mumbai" })
  );

  // Bob cannot read, write, or delete Alice's interests
  const bobReadingAlice = bobDb.collection("users").doc(ALICE_UID).collection("interests");
  await assertFails(bobReadingAlice.get());
  await assertFails(
    bobReadingAlice.doc("starter_hannah").set(validInterestPayload("starter_hannah"))
  );
  await assertFails(bobReadingAlice.doc("starter_rohan").delete());

  // Alice can withdraw (delete) her interest
  await assertSucceeds(aliceInterests.doc("starter_rohan").delete());
});
