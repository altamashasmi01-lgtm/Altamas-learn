const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_altamash";
const ADMIN_EMAIL = "altamashasmi01@gmail.com";
const STUDENT_A_UID = "student_a";
const STUDENT_B_UID = "student_b";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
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
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(db.collection("subjects").where("published", "==", true).get());
  await assertFails(db.collection("chapters").where("published", "==", true).get());
  await assertFails(db.collection("chapter_overlays").where("published", "==", true).get());
  await assertFails(db.collection("notices").where("published", "==", true).get());
  await assertFails(db.collection("users").doc(STUDENT_A_UID).get());
  await assertFails(
    db.collection("notices").doc("n1").set({
      ownerId: STUDENT_A_UID,
      titleHi: "Test",
      titleEn: "Test",
      messageHi: "Hello",
      messageEn: "Hello",
      classFilter: 0,
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profile enforces strict owner-only access and partial updates", async () => {
  const studentA = testEnv.authenticatedContext(STUDENT_A_UID).firestore();
  const studentB = testEnv.authenticatedContext(STUDENT_B_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_A_UID).set({
      userId: STUDENT_A_UID,
      displayName: "Aman",
      studentClass: 12,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_A_UID).update({
      lastClass: 12,
      lastSubjectKey: "history",
      lastAdhyayNumber: 1,
      lastTabIndex: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user isolation
  await assertFails(studentB.collection("users").doc(STUDENT_A_UID).get());
  await assertFails(studentB.collection("users").doc(STUDENT_A_UID).update({ displayName: "Hack", updatedAt: new Date(Date.now() - 500) }));

  // Future timestamp rejected
  await assertFails(
    studentA.collection("users").doc(STUDENT_A_UID).update({
      displayName: "Aman",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Ghost field rejected
  await assertFails(
    studentA.collection("users").doc(STUDENT_A_UID).set({
      userId: STUDENT_B_UID,
      displayName: "Hack",
      studentClass: 12,
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Verified Admin can publish subjects, chapters, overlays & notices; students can only read published", async () => {
  const adminDb = adminContext().firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_A_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Subject
  await assertSucceeds(
    adminDb.collection("subjects").doc("custom_urdu_1").set({
      ownerId: ADMIN_UID,
      subjectKey: "custom_urdu_1",
      titleHi: "उर्दू",
      titleEn: "Urdu",
      subtitleHi: "अतिरिक्त विषय",
      subtitleEn: "Additional Subject",
      classFilter: 0,
      accentKey: "teal",
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Chapter with full editable payload
  await assertSucceeds(
    adminDb.collection("chapters").doc("c12_custom_urdu_1_1").set({
      ownerId: ADMIN_UID,
      classNumber: 12,
      subjectKey: "custom_urdu_1",
      adhyayNumber: 1,
      labelHi: "अध्याय 1",
      labelEn: "Chapter 1",
      bookHi: "उर्दू",
      bookEn: "Urdu",
      sectionHi: "एडमिन सामग्री",
      sectionEn: "Admin Addition",
      titleHi: "ग़ज़ल",
      titleEn: "Ghazal",
      subtitleHi: "संक्षिप्त परिचय",
      subtitleEn: "Short intro",
      summaryHi: "यह सारांश है।",
      summaryEn: "This is summary.",
      bhavarthHi: "भावार्थ",
      bhavarthEn: "Meaning",
      shabdarth: [{ word: "शेर", meaningHi: "दो पंक्तियाँ", meaningEn: "Couplet" }],
      keyDefinitions: [{ termHi: "मतला", termEn: "Matla", meaningHi: "प्रथम शेर", meaningEn: "Opening couplet" }],
      notes: [{ headingHi: "मुख्य बिंदु", headingEn: "Key Points", pointsHi: ["बिंदु 1"], pointsEn: ["Point 1"] }],
      tables: [{ titleHi: "तालिका", titleEn: "Table", headersHi: ["अ", "ब"], headersEn: ["A", "B"], rowsHi: [{ cells: ["1", "2"] }], rowsEn: [{ cells: ["1", "2"] }] }],
      importantQuestions: [{ marks: 3, questionHi: "प्रश्न?", questionEn: "Q?", answerHi: "उत्तर", answerEn: "A" }],
      quiz: [{ id: 1, questionHi: "MCQ?", questionEn: "MCQ?", optionsHi: ["A", "B", "C", "D"], optionsEn: ["A", "B", "C", "D"], correctIndex: 0, explanationHi: "सही", explanationEn: "Right" }],
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin can update and even delete items down to empty lists
  await assertSucceeds(
    adminDb.collection("chapters").doc("c12_custom_urdu_1_1").update({
      quiz: [],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Student cannot edit full chapter
  await assertFails(
    studentDb.collection("chapters").doc("c12_custom_urdu_1_1").update({
      summaryHi: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Overlay
  await assertSucceeds(
    adminDb.collection("chapter_overlays").doc("c12_history_1").set({
      ownerId: ADMIN_UID,
      chapterKey: "c12_history_1",
      extraNotes: [{ headingHi: "नोट्स", headingEn: "Notes", pointsHi: ["नया बिंदु"], pointsEn: ["New point"] }],
      extraQuestions: [{ marks: 3, questionHi: "प्रश्न?", questionEn: "Q?", answerHi: "उत्तर", answerEn: "A" }],
      extraQuiz: [{ id: 101, questionHi: "MCQ?", questionEn: "MCQ?", optionsHi: ["A", "B", "C", "D"], optionsEn: ["A", "B", "C", "D"], correctIndex: 0, explanationHi: "सही", explanationEn: "Right" }],
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Notice
  await assertSucceeds(
    adminDb.collection("notices").doc("notice_1001").set({
      ownerId: ADMIN_UID,
      titleHi: "नई सूचना",
      titleEn: "New Notice",
      messageHi: "नए नोट्स जोड़े गए",
      messageEn: "New notes added",
      classFilter: 12,
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student filtered queries succeed
  await assertSucceeds(studentDb.collection("subjects").where("published", "==", true).get());
  await assertSucceeds(studentDb.collection("chapters").where("published", "==", true).get());
  await assertSucceeds(studentDb.collection("chapter_overlays").where("published", "==", true).get());
  await assertSucceeds(studentDb.collection("notices").where("published", "==", true).get());

  // Student unfiltered queries fail
  await assertFails(studentDb.collection("subjects").get());
  await assertFails(studentDb.collection("notices").get());

  // Student cannot write or delete any shared content
  await assertFails(
    studentDb.collection("notices").doc("notice_student").set({
      ownerId: STUDENT_A_UID,
      titleHi: "Fake",
      titleEn: "Fake",
      messageHi: "Fake",
      messageEn: "Fake",
      classFilter: 0,
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(studentDb.collection("notices").doc("notice_1001").delete());
  await assertFails(studentDb.collection("subjects").doc("custom_urdu_1").delete());
});

test("Email spoofing (unverified admin email) is blocked", async () => {
  const spoofDb = spoofedAdminContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("notices").doc("spoof_notice").set({
      ownerId: "spoof_uid",
      titleHi: "Spoof",
      titleEn: "Spoof",
      messageHi: "Bad",
      messageEn: "Bad",
      classFilter: 0,
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Admin cannot inject ghost fields or mutate createdAt/ownerId", async () => {
  const adminDb = adminContext().firestore();
  const created = new Date(Date.now() - 5000);

  await assertFails(
    adminDb.collection("notices").doc("bad_notice").set({
      ownerId: ADMIN_UID,
      titleHi: "Title",
      titleEn: "Title",
      messageHi: "Msg",
      messageEn: "Msg",
      classFilter: 0,
      published: true,
      extraField: "hack",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("notices").doc("good_notice").set({
      ownerId: ADMIN_UID,
      titleHi: "Title",
      titleEn: "Title",
      messageHi: "Msg",
      messageEn: "Msg",
      classFilter: 0,
      published: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    adminDb.collection("notices").doc("good_notice").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admins registry cannot be written by clients
  await assertFails(adminDb.collection("admins").doc("anyone").set({ enabled: true }));
});
