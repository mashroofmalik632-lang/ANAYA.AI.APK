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

test("Unauthenticated users are blocked from all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("messages").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("drafts").get());
});

test("User profile create, partial update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Mashroof",
      email: "mashroof@example.com",
      personaMode: "PURE_URDU",
      voiceEnabled: true,
      voicePitch: 1.24,
      voiceRate: 1.03,
      voiceLanguage: "ur-PK",
      voiceProfile: "KAVYA",
      autoRunApps: true,
      autoSharePosts: true,
      hapticsEnabled: true,
      animationsEnabled: true,
      darkTheme: true,
      activePlan: "FREE",
      preferredPayment: "EASYPAISA",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update allowed fields (Girls & Boys profiles + custom ElevenLabs voice + Light theme)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      personaMode: "BILINGUAL_URDU",
      voiceLanguage: "en-US",
      voiceProfile: "ZAIN",
      activeElevenVoiceId: "21m00Tcm4TlvDq8ikWAM",
      activeElevenVoiceLabel: "Rachel HD",
      autoRunApps: false,
      autoSharePosts: true,
      hapticsEnabled: false,
      animationsEnabled: true,
      darkTheme: false,
      preferredPayment: "JAZZCASH",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      voiceProfile: "SANA",
      preferredPayment: "NAYAPAY",
      updatedAt: new Date(Date.now() - 750),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredPayment: "BANK_TRANSFER",
      updatedAt: new Date(Date.now() - 650),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      personaMode: "JARVIS_PRO",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Messages subcollection allows owner list/create and blocks cross-user or id field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Empty list query succeeds for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("messages").get());

  // Valid create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("messages").doc("msg_1").set({
      userId: ALICE_UID,
      sender: "USER",
      text: "Salam Anaya, how are you today?",
      personaTag: "COMPANION",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject @DocumentId `id` field inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("messages").doc("msg_2").set({
      id: "msg_2",
      userId: ALICE_UID,
      sender: "ANAYA",
      text: "Invalid id field",
      personaTag: "COMPANION",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user list/read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("messages").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("messages").doc("msg_3").set({
      userId: BOB_UID,
      sender: "USER",
      text: "Intrusion",
      personaTag: "COMPANION",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Drafts subcollection allows owner create/update/delete and enforces category bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("drafts").doc("draft_1").set({
      userId: ALICE_UID,
      category: "TERMUX",
      title: "Build APK via Gradle in Termux",
      content: "./gradlew assembleDebug",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("drafts").doc("draft_1").update({
      category: "WHATSAPP",
      title: "Evening status update",
      content: "Hey everyone, building something amazing tonight!",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid category rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("drafts").doc("draft_2").set({
      userId: ALICE_UID,
      category: "UNKNOWN",
      title: "Bad",
      content: "Bad",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot delete Alice's draft
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("drafts").doc("draft_1").delete());
});
