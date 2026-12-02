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
const ADMIN_UID = "admin_uid_789";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("appointments").where("shopId", "==", "raks_main").get()
  );
  await assertFails(
    unauthDb.collection("staff").where("shopId", "==", "raks_main").get()
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

test("Private user profile: owner can read/write, other users cannot", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Ahmet Yılmaz",
      phone: "05551112233",
      preferredHairStyle: "Fade",
      preferredBeardStyle: "Ustura tıraşı",
      visitCount: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Shared appointments & slot locks: Kotlin queries succeed, cross-user cancel fails, ghost fields rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Alice creates appointment (mirrors Kotlin payload, NO @DocumentId id field)
  await assertSucceeds(
    aliceDb.collection("appointments").doc("appt_1").set({
      shopId: "raks_main",
      userId: ALICE_UID,
      customerName: "Ahmet Yılmaz",
      serviceId: "full_care",
      serviceName: "Komple Bakım (Saç + Sakal)",
      priceTl: 400,
      durationMinutes: 45,
      hairStyle: "Fade",
      beardStyle: "Ustura tıraşı",
      staffId: "recep",
      staffName: "Recep",
      dateIso: "2026-12-03",
      timeSlot: "20:00",
      startEpochMillis: Date.now() + 7200000,
      status: "CONFIRMED",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("slot_locks").doc("recep_2026-12-03_2000").set({
      shopId: "raks_main",
      userId: ALICE_UID,
      appointmentId: "appt_1",
      customerName: "Ahmet Yılmaz",
      staffId: "recep",
      dateIso: "2026-12-03",
      timeSlot: "20:00",
      status: "CONFIRMED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob can list shared appointments with shopId filter (to see occupied slots & names)
  await assertSucceeds(
    bobDb.collection("appointments").where("shopId", "==", "raks_main").get()
  );

  // Unfiltered query on appointments must fail
  await assertFails(bobDb.collection("appointments").get());

  // Bob cannot cancel Alice's appointment or hijack lock
  await assertFails(
    bobDb.collection("appointments").doc("appt_1").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("slot_locks").doc("recep_2026-12-03_2000").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow update / extra ID field rejected
  await assertFails(
    aliceDb.collection("appointments").doc("appt_2").set({
      id: "appt_2",
      shopId: "raks_main",
      userId: ALICE_UID,
      customerName: "Ahmet Yılmaz",
      serviceId: "haircut",
      serviceName: "Saç Kesimi",
      priceTl: 300,
      durationMinutes: 30,
      hairStyle: "Fade",
      beardStyle: "—",
      staffId: "recep",
      staffName: "Recep",
      dateIso: "2026-12-03",
      timeSlot: "21:00",
      startEpochMillis: Date.now() + 7200000,
      status: "CONFIRMED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice cancels her own appointment, freeing slot lock for Bob to rebook
  await assertSucceeds(
    aliceDb.collection("appointments").doc("appt_1").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("slot_locks").doc("recep_2026-12-03_2000").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state lock: Alice cannot re-open a CANCELLED appointment
  await assertFails(
    aliceDb.collection("appointments").doc("appt_1").update({
      status: "CONFIRMED",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Bob can now rebook the freed slot lock
  await assertSucceeds(
    bobDb.collection("slot_locks").doc("recep_2026-12-03_2000").update({
      userId: BOB_UID,
      appointmentId: "appt_bob",
      customerName: "Mehmet Demir",
      status: "CONFIRMED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Email spoofing test & Admin privileges on shop_settings and staff", async () => {
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: "sinasitokerr.is@gmail.com",
      email_verified: false,
    })
    .firestore();
  const verifiedAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "sinasitokerr.is@gmail.com",
      email_verified: true,
    })
    .firestore();
  const now = new Date(Date.now() - 1000);

  // Unverified email spoof must fail
  await assertFails(
    spoofedAdminDb.collection("shop_settings").doc("raks_main").set({
      shopId: "raks_main",
      announcement: "Spoofed!",
      shopOpen: false,
      updatedByUid: "spoof_uid",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Verified admin succeeds
  await assertSucceeds(
    verifiedAdminDb.collection("shop_settings").doc("raks_main").set({
      shopId: "raks_main",
      announcement: "Bugün açığız, çay ikramımızdır.",
      shopOpen: true,
      updatedByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Staff photo upload & barber_blocks permissions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const verifiedAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "sinasitokerr.is@gmail.com",
      email_verified: true,
    })
    .firestore();
  const now = new Date(Date.now() - 1000);

  // Alice adds a staff member with photoBase64
  await assertSucceeds(
    aliceDb.collection("staff").doc("staff_emre").set({
      shopId: "raks_main",
      name: "Emre Kaya",
      role: "Fade Uzmanı",
      workingHours: "10:00 - 22:00",
      photoBase64: "dGVzdF9waG90bw==",
      active: true,
      createdByUid: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can read staff list with shopId filter
  await assertSucceeds(
    bobDb.collection("staff").where("shopId", "==", "raks_main").get()
  );

  // Bob cannot modify Alice's staff member, but Admin can
  await assertFails(
    bobDb.collection("staff").doc("staff_emre").update({
      photoBase64: "hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    verifiedAdminDb.collection("staff").doc("staff_emre").update({
      photoBase64: "bmV3X3Bob3Rv",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Only Admin can create/delete barber_blocks
  await assertFails(
    bobDb.collection("barber_blocks").doc("blk_staff_emre_2026-12-03_1300").set({
      shopId: "raks_main",
      staffId: "staff_emre",
      staffName: "Emre Kaya",
      dateIso: "2026-12-03",
      timeSlot: "13:00",
      reason: "Mola",
      createdByUid: BOB_UID,
      createdAt: now,
    })
  );
  await assertSucceeds(
    verifiedAdminDb.collection("barber_blocks").doc("blk_staff_emre_2026-12-03_1300").set({
      shopId: "raks_main",
      staffId: "staff_emre",
      staffName: "Emre Kaya",
      dateIso: "2026-12-03",
      timeSlot: "13:00",
      reason: "Öğle Molası",
      createdByUid: ADMIN_UID,
      createdAt: now,
    })
  );
});

test("Signed-in users can get non-existent shop_settings, slot_locks, and barber_blocks without PERMISSION_DENIED", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(aliceDb.collection("shop_settings").doc("raks_main").get());
  await assertSucceeds(aliceDb.collection("slot_locks").doc("recep_2026-12-03_1500").get());
  await assertSucceeds(aliceDb.collection("barber_blocks").doc("blk_recep_2026-12-03_1500").get());

  await assertFails(unauthDb.collection("shop_settings").doc("raks_main").get());
});

