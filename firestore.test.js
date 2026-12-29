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
const ADMIN_EMAIL = "dev.nig.9907565033@gmail.com";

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

test("Unauthenticated user cannot read or write any Mitra cloud collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      role: "USER",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(db.collection("users").doc(ALICE_UID).collection("rooms").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("payments").get());
});

test("User account: owner create, partial update, cross-user denial & future timestamp rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Asha Sharma",
      phone: "9876543210",
      role: "OWNER",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Asha S.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Future User",
      role: "USER",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cloud rooms: owner CRUD & query isolation; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("rooms").doc("room_1").set({
      userId: ALICE_UID,
      title: "1BHK near Vijay Nagar",
      state: "Madhya Pradesh",
      city: "Indore",
      locality: "Vijay Nagar",
      rentPerMonth: 8500,
      roomType: "1BHK",
      booked: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("rooms").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("rooms").doc("room_1").update({
      booked: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("rooms").doc("room_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("rooms").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("rooms").doc("room_bad").set({
      id: "room_bad",
      userId: ALICE_UID,
      title: "Invalid ID field",
      state: "Delhi",
      city: "New Delhi",
      rentPerMonth: 9000,
      roomType: "1RK",
      booked: false,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Payment proofs: users can only submit PENDING; cannot self-approve; verified Admin can approve", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const past = new Date(Date.now() - 5000);

  // User cannot self-approve on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_self").set({
      userId: ALICE_UID,
      payerMasked: "••••••3210",
      amountInr: 10,
      purpose: "TENANT_UNLOCK",
      state: "Madhya Pradesh",
      utrRef: "123456789012",
      hasProofScreenshot: true,
      approvalStatus: "APPROVED",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid PENDING proof succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_1").set({
      userId: ALICE_UID,
      payerMasked: "••••••3210",
      amountInr: 10,
      purpose: "TENANT_UNLOCK",
      state: "Madhya Pradesh",
      utrRef: "123456789012",
      hasProofScreenshot: true,
      approvalStatus: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Owner cannot self-approve on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_1").update({
      approvalStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Spoofed unverified admin email cannot approve
  await assertFails(
    spoofAdminDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_1").update({
      approvalStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid UTR rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_bad_utr").set({
      userId: ALICE_UID,
      payerMasked: "••••••3210",
      amountInr: 10,
      purpose: "TENANT_UNLOCK",
      state: "Madhya Pradesh",
      utrRef: "12345",
      hasProofScreenshot: false,
      approvalStatus: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Verified Admin can approve
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_1").update({
      approvalStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Important Notice: only Admin can publish/update, signed-in users can read, unauthenticated denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("app_config").doc("important_notice").get());
  await assertFails(
    aliceDb.collection("app_config").doc("important_notice").set({
      title: "Fake Notice",
      message: "Unauthorized attempt",
      active: true,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    adminDb.collection("app_config").doc("important_notice").set({
      title: "महत्वपूर्ण सूचना",
      message: "सभी यूज़र ध्यान दें: केवल असली रूम ही पोस्ट करें।",
      active: true,
      updatedAt: past,
    })
  );

  await assertSucceeds(aliceDb.collection("app_config").doc("important_notice").get());
  await assertFails(
    aliceDb.collection("app_config").doc("important_notice").update({
      active: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("app_config").get());
});
