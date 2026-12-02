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
const ADMIN_UID = "admin_moonlight";
const ADMIN_EMAIL = "moonxz0q@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validMemberPayload(uid, now) {
  return {
    userId: uid,
    username: "luna_alice",
    displayName: "Alice",
    bio: "Lunar typist",
    role: "MEMBER",
    customTag: "",
    avatarPreset: "CRESCENT",
    bannerPreset: "LUNAR_AURORA",
    localAvatarVersion: 0,
    localBannerVersion: 0,
    appVersionCreated: "1.6.0",
    createdAt: now,
    updatedAt: now,
  };
}

function validAdminPayload(uid, now) {
  return {
    userId: uid,
    username: "MoonLight",
    displayName: "MoonLight",
    bio: "Luna Keyboard Administrator",
    role: "ADMIN",
    customTag: "Quản trị viên",
    avatarPreset: "CRESCENT",
    bannerPreset: "GOLDEN_ECLIPSE",
    localAvatarVersion: 1,
    localBannerVersion: 1,
    appVersionCreated: "1.6.0",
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

test("Unauthenticated user cannot read, list, or create profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validMemberPayload(ALICE_UID, past))
  );
});

test("Member can create and update own profile (name, avatar, banner) and read it across updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validMemberPayload(ALICE_UID, created))
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update mirroring ProfileRepository.updateProfile()
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Star",
      bio: "Updated lunar bio",
      avatarPreset: "CUSTOM",
      bannerPreset: "CUSTOM",
      localAvatarVersion: 2,
      localBannerVersion: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Member cannot self-assign ADMIN role, customTag, or mutate immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Reject creating ADMIN role as normal member
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validMemberPayload(ALICE_UID, created),
      role: "ADMIN",
    })
  );

  // Reject creating customTag as normal member
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validMemberPayload(ALICE_UID, created),
      customTag: "Quản trị viên",
    })
  );

  // Reject @DocumentId `id` leak inside document payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      id: ALICE_UID,
      ...validMemberPayload(ALICE_UID, created),
    })
  );

  // Create valid member first
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validMemberPayload(ALICE_UID, created))
  );

  // Reject role escalation on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt / appVersionCreated mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      appVersionCreated: "2.0.0",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp (> request.time)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future Alice",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject shadow ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Ghost",
      isVerified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Alice cannot read, list, update, or delete Bob's profile", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).set(validMemberPayload(BOB_UID, created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).delete());
});

test("Email spoofing attack without email_verified fails admin checks", async () => {
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  const created = new Date(Date.now() - 10000);

  await assertFails(
    spoofDb.collection("users").doc("spoof_uid").set(validAdminPayload("spoof_uid", created))
  );
  await assertFails(spoofDb.collection("users").get());
});

test("Bootstrapped MoonLight Admin with verified email succeeds creating & updating ADMIN profile", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    adminDb.collection("users").doc(ADMIN_UID).set(validAdminPayload(ADMIN_UID, created))
  );

  await assertSucceeds(
    adminDb.collection("users").doc(ADMIN_UID).update({
      displayName: "MoonLight Official",
      customTag: "Quản trị viên",
      avatarPreset: "CUSTOM",
      bannerPreset: "CUSTOM",
      localAvatarVersion: 2,
      localBannerVersion: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admins registry remains client-write-protected
  await assertFails(
    adminDb.collection("admins").doc(ADMIN_UID).set({
      uid: ADMIN_UID,
      handle: "MoonLight",
    })
  );
});
