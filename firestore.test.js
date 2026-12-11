const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_1";
const ADMIN_EMAIL = "hmmainuddin71@gmail.com";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("notices").where("published", "==", true).get());
  await assertFails(unauthDb.collection("complaints").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("notices").doc("n1").set({
      authorId: ALICE_UID,
      title: "Test",
      body: "Body text",
      category: "GENERAL",
      pinned: false,
      wardNumber: 0,
      published: true,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("User profile: owner can create/update own profile; cross-user and ghost fields rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "আব্দুল করিম",
      email: "alice@example.com",
      phone: "01711000000",
      wardNumber: 3,
      notificationsEnabled: true,
      prayerAlertsEnabled: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      wardNumber: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field / privilege escalation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin bootstrapping & email spoofing prevention", async () => {
  const past = new Date(Date.now() - 3000);

  // Spoofed admin with email_verified: false MUST fail
  const spoofedDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofedDb.collection("notices").doc("notice_spoof").set({
      authorId: "spoof_uid",
      title: "Fake Notice",
      body: "Spoofed admin attempt",
      category: "URGENT",
      pinned: true,
      wardNumber: 0,
      published: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Verified admin succeeds
  const adminDb = adminContext().firestore();
  await assertSucceeds(
    adminDb.collection("notices").doc("notice_1").set({
      authorId: ADMIN_UID,
      title: "ভিজিডি কার্ড বিতরণ",
      body: "আগামী রবিবার সকাল ১০টায় ইউনিয়ন পরিষদ প্রাঙ্গণে ভিজিডি চাল বিতরণ করা হবে।",
      category: "ALLOWANCE",
      pinned: true,
      wardNumber: 0,
      published: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Citizen can list published notices using matching filter, unfiltered fails
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("notices").where("published", "==", true).get());
  await assertFails(aliceDb.collection("notices").get());

  // Citizen cannot create/edit/delete notices
  await assertFails(
    aliceDb.collection("notices").doc("notice_2").set({
      authorId: ALICE_UID,
      title: "Citizen Notice",
      body: "Should be denied",
      category: "GENERAL",
      pinned: false,
      wardNumber: 1,
      published: true,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(aliceDb.collection("notices").doc("notice_1").delete());
});

test("Complaints: citizen submits PENDING, isolated by userId; admin updates status; locked once IN_REVIEW", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const past = new Date(Date.now() - 4000);

  // Cannot create directly with RESOLVED status or adminReply
  await assertFails(
    aliceDb.collection("complaints").doc("c_bad").set({
      userId: ALICE_UID,
      reporterName: "রহিম মিয়া",
      reporterPhone: "01811000000",
      wardNumber: 4,
      category: "ROAD",
      title: "রাস্তা সংস্কার প্রয়োজন",
      description: "৪নং ওয়ার্ডের প্রধান সড়কে বড় গর্ত তৈরি হয়েছে।",
      status: "RESOLVED",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid PENDING complaint creation
  await assertSucceeds(
    aliceDb.collection("complaints").doc("c_1").set({
      userId: ALICE_UID,
      reporterName: "রহিম মিয়া",
      reporterPhone: "01811000000",
      wardNumber: 4,
      category: "ROAD",
      title: "রাস্তা সংস্কার প্রয়োজন",
      description: "৪নং ওয়ার্ডের প্রধান সড়কে বড় গর্ত তৈরি হয়েছে, দ্রুত মেরামত দরকার।",
      status: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Alice can query her own complaints, unfiltered fails
  await assertSucceeds(aliceDb.collection("complaints").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("complaints").get());

  // Bob cannot read or update Alice's complaint
  await assertFails(bobDb.collection("complaints").doc("c_1").get());
  await assertFails(bobDb.collection("complaints").where("userId", "==", ALICE_UID).get());

  // Admin can list all complaints and update status + adminReply
  await assertSucceeds(adminDb.collection("complaints").get());
  await assertSucceeds(
    adminDb.collection("complaints").doc("c_1").update({
      status: "IN_REVIEW",
      adminReply: "বিষয়টি পরিদর্শনের জন্য প্রকৌশলীকে পাঠানো হয়েছে।",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Once IN_REVIEW, citizen can no longer edit or delete
  await assertFails(
    aliceDb.collection("complaints").doc("c_1").update({
      title: "Edited later",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(aliceDb.collection("complaints").doc("c_1").delete());
});

test("UnionInfo, Wards, and EmergencyServices: admin writes, citizens read published only", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    adminDb.collection("unionInfo").doc("main").set({
      unionName: "৫নং উপাধি উত্তর ইউনিয়ন পরিষদ",
      upazilaName: "মতলব দক্ষিণ",
      districtName: "চাঁদপুর",
      chairmanName: "মোঃ শহীদুল্লাহ",
      secretaryName: "মোঃ কামরুল ইসলাম",
      totalVillages: 14,
      published: true,
      updatedBy: ADMIN_UID,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    adminDb.collection("wards").doc("ward_1").set({
      wardNumber: 1,
      title: "১নং ওয়ার্ড",
      villages: "উপাধি উত্তর, নওগাঁও",
      memberName: "মোঃ আবুল কালাম",
      memberPhone: "01712345678",
      published: true,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    adminDb.collection("emergencyServices").doc("es_1").set({
      title: "মতলব দক্ষিণ থানা",
      category: "POLICE",
      phone: "01320116498",
      location: "মতলব দক্ষিণ, চাঁদপুর",
      available24x7: true,
      published: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(aliceDb.collection("unionInfo").where("published", "==", true).get());
  await assertSucceeds(aliceDb.collection("wards").where("published", "==", true).get());
  await assertSucceeds(aliceDb.collection("emergencyServices").where("published", "==", true).get());

  // Citizen cannot write
  await assertFails(
    aliceDb.collection("wards").doc("ward_2").set({
      wardNumber: 2,
      title: "২নং ওয়ার্ড",
      villages: "টেস্ট",
      memberName: "কেউ",
      published: true,
      updatedAt: past,
    })
  );
});

test("ServiceApplications: citizen submits PENDING, isolated by userId; admin approves; locked once APPROVED", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const past = new Date(Date.now() - 4000);

  // Cannot create directly with APPROVED status or adminNote
  await assertFails(
    aliceDb.collection("serviceApplications").doc("app_bad").set({
      userId: ALICE_UID,
      applicantName: "সাকিব আল হাসান",
      fatherOrHusbandName: "মোঃ করিম",
      nidOrBirthReg: "1995123456789",
      phone: "01711000000",
      wardNumber: 2,
      village: "মধ্য উপাধি",
      serviceType: "CITIZENSHIP",
      status: "APPROVED",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid PENDING application creation
  await assertSucceeds(
    aliceDb.collection("serviceApplications").doc("app_1").set({
      userId: ALICE_UID,
      applicantName: "সাকিব আল হাসান",
      fatherOrHusbandName: "মোঃ করিম",
      nidOrBirthReg: "1995123456789",
      phone: "01711000000",
      wardNumber: 2,
      village: "মধ্য উপাধি",
      serviceType: "CITIZENSHIP",
      details: "পাসপোর্টের জন্য নাগরিকত্ব সনদ প্রয়োজন",
      status: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Alice can query her own applications; unfiltered fails
  await assertSucceeds(aliceDb.collection("serviceApplications").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("serviceApplications").get());

  // Bob cannot read or update Alice's application
  await assertFails(bobDb.collection("serviceApplications").doc("app_1").get());
  await assertFails(bobDb.collection("serviceApplications").where("userId", "==", ALICE_UID).get());

  // Admin can list all and approve with note
  await assertSucceeds(adminDb.collection("serviceApplications").get());
  await assertSucceeds(
    adminDb.collection("serviceApplications").doc("app_1").update({
      status: "APPROVED",
      adminNote: "সনদ প্রস্তুত, ইউনিয়ন পরিষদ কার্যালয় থেকে সংগ্রহ করুন।",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Once APPROVED, citizen can no longer edit or delete
  await assertFails(
    aliceDb.collection("serviceApplications").doc("app_1").delete()
  );
});

