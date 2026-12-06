const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validStoryPayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    title: "Đêm Trắng Ở Bản Mường",
    subtitle: "Truyện tâm linh đặc sắc tuần này",
    category: "TRUE_SPIRITUAL",
    narrator: "Charon",
    badgeText: "Full",
    synopsis: "Chuyến khảo sát rừng đầu nguồn...",
    tags: ["Bắc Bộ", "Nhà sàn"],
    artwork: "HERO_BAN_MUONG",
    coverDrawableName: "img_hero_ban_muong_1796315578030",
    featured: true,
    listenCount: 184200,
    totalDurationSeconds: 980,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validEpisodePayload(storyId = "story_ban_muong", overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    storyId,
    number: 1,
    title: "Tập 1: Ánh đèn dầu bên dốc đá",
    durationSeconds: 225,
    paragraphs: ["[calm] Người vùng cao vẫn dặn nhau..."],
    audioSourceLabel: "Giọng Charon",
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/stories`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/episodes`).get());
  await assertFails(
    unauthDb
      .doc(`users/${ALICE_UID}/stories/story_ban_muong`)
      .set(validStoryPayload())
  );
});

test("Authenticated owner: batch seed stories + episodes, increment listenCount, edit episode duration", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Batch create parent story and child episode together (exercises existsAfter)
  const batch = aliceDb.batch();
  const storyRef = aliceDb.doc(`users/${ALICE_UID}/stories/story_ban_muong`);
  const epRef = aliceDb.doc(`users/${ALICE_UID}/episodes/ep_bm_1`);
  batch.set(storyRef, validStoryPayload());
  batch.set(epRef, validEpisodePayload("story_ban_muong"));
  await assertSucceeds(batch.commit());

  // Increment listenCount by +1
  await assertSucceeds(
    storyRef.update({
      listenCount: 184201,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject listenCount jump > +1
  await assertFails(
    storyRef.update({
      listenCount: 184299,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Edit episode duration + audioSourceLabel + update summed duration on story
  await assertSucceeds(
    epRef.update({
      durationSeconds: 310,
      audioSourceLabel: "Tệp cá nhân: ban_muong.mp3",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(
    storyRef.update({
      totalDurationSeconds: 1065,
      updatedAt: new Date(Date.now() - 250),
    })
  );

  // Reject ghost field / @DocumentId 'id' inside payload
  await assertFails(
    aliceDb
      .doc(`users/${ALICE_UID}/stories/story_with_id`)
      .set(validStoryPayload({ id: "story_with_id" }))
  );

  // Reject immutable createdAt mutation
  await assertFails(
    storyRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject future timestamp (> request.time)
  await assertFails(
    aliceDb
      .doc(`users/${ALICE_UID}/stories/story_future`)
      .set(validStoryPayload({ createdAt: new Date(Date.now() + 60000) }))
  );
});

test("Cross-user isolation: Bob cannot read or modify Alice's stories, episodes, progress, bookmarks, history, or comments", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .doc(`users/${ALICE_UID}/stories/story_ban_muong`)
      .set(validStoryPayload());
    await db
      .doc(`users/${ALICE_UID}/episodes/ep_bm_1`)
      .set(validEpisodePayload("story_ban_muong"));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection(`users/${ALICE_UID}/stories`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/stories/story_ban_muong`).get());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/episodes/ep_bm_1`).update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Bookmarks, progress, history, and comments mirror Kotlin payloads and queries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Empty subcollection list queries must succeed cleanly
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/bookmarks`).get());
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/progress`).get());
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/history`).get());
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/comments`).get());

  // Bookmark create & reject update
  const bmRef = aliceDb.doc(`users/${ALICE_UID}/bookmarks/story_ban_muong`);
  await assertSucceeds(bmRef.set({ storyId: "story_ban_muong", createdAt: now }));
  await assertFails(bmRef.update({ storyId: "story_gieng_co" }));

  // Progress create & partial update
  const progRef = aliceDb.doc(`users/${ALICE_UID}/progress/ep_bm_1`);
  await assertSucceeds(
    progRef.set({
      storyId: "story_ban_muong",
      episodeId: "ep_bm_1",
      positionSeconds: 45,
      durationSeconds: 225,
      completed: false,
      lastPlayedAt: Date.now(),
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    progRef.update({
      positionSeconds: 225,
      completed: true,
      lastPlayedAt: Date.now(),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // History create & update
  const histRef = aliceDb.doc(`users/${ALICE_UID}/history/ep_bm_1`);
  await assertSucceeds(
    histRef.set({
      storyId: "story_ban_muong",
      episodeId: "ep_bm_1",
      playedAt: Date.now(),
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    histRef.update({
      playedAt: Date.now() + 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Comment create & reject invalid empty content
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/comments/c_123`).set({
      storyId: "story_ban_muong",
      author: "Minh",
      content: "Giọng Charon đọc đêm nghe nổi da gà.",
      createdAtText: "Vừa xong",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/comments/c_empty`).set({
      storyId: "story_ban_muong",
      author: "Minh",
      content: "",
      createdAtText: "Vừa xong",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Orphaned episode create (story does not exist) must fail
  await assertFails(
    aliceDb
      .doc(`users/${ALICE_UID}/episodes/ep_orphan`)
      .set(validEpisodePayload("non_existent_story"))
  );
});

test("Creator Studio: publish story with narrationEngine/voiceSpeed/voicePitch and delete story + episodes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const storyRef = aliceDb.doc(`users/${ALICE_UID}/stories/story_ktx_cu`);
  const ep1Ref = aliceDb.doc(`users/${ALICE_UID}/episodes/ep_ktx_1`);
  const ep2Ref = aliceDb.doc(`users/${ALICE_UID}/episodes/ep_ktx_2`);

  const batch = aliceDb.batch();
  batch.set(storyRef, validStoryPayload({ title: "Ký Túc Xá Cũ", badgeText: "Mới", featured: false, listenCount: 0, totalDurationSeconds: 360 }));
  batch.set(
    ep1Ref,
    validEpisodePayload("story_ktx_cu", {
      number: 1,
      title: "Tập 1: Đèn hành lang tầng bốn",
      durationSeconds: 180,
      narrationEngine: "GEMINI_KORE",
      voiceSpeed: 1.0,
      voicePitch: 1.0,
      audioSourceLabel: "Giọng Kore • Gemini TTS",
      audioUrl: "https://raw.githubusercontent.com/user/repo/main/audio/truyen-ma-dan-gian/story_ktx_cu-ep_ktx_1.wav",
    })
  );
  batch.set(
    ep2Ref,
    validEpisodePayload("story_ktx_cu", {
      number: 2,
      title: "Tập 2: Tiếng gõ cửa lúc ba giờ sáng",
      durationSeconds: 180,
      narrationEngine: "LOCAL_FILE",
      voiceSpeed: 1.0,
      voicePitch: 0.85,
      audioSourceLabel: "File: tap_2.mp3",
    })
  );
  await assertSucceeds(batch.commit());

  // Reject out-of-range voicePitch
  await assertFails(
    ep1Ref.update({
      voicePitch: 3.5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid narrationEngine value (including removed DEVICE_UNLIMITED)
  await assertFails(
    ep1Ref.update({
      narrationEngine: "DEVICE_UNLIMITED",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Delete story and episodes cleanly
  const delBatch = aliceDb.batch();
  delBatch.delete(ep1Ref);
  delBatch.delete(ep2Ref);
  delBatch.delete(storyRef);
  await assertSucceeds(delBatch.commit());

  // Cross-user delete must fail
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.doc(`users/${ALICE_UID}/stories/story_ktx_cu`).delete());
});

test("Public GitHub catalog config allows signed-in users without PAT and blocks PAT writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const cfgRef = aliceDb.doc("app_config/github_catalog");
  await assertSucceeds(
    cfgRef.set({
      username: "demlinh-creator",
      repoName: "kho-truyen-audio",
      branch: "main",
      updatedAt: now,
    })
  );
  await assertSucceeds(bobDb.doc("app_config/github_catalog").get());

  // Reject if anyone tries to attach PAT to Firestore
  await assertFails(
    cfgRef.set({
      username: "demlinh-creator",
      repoName: "kho-truyen-audio",
      branch: "main",
      pat: "ghp_secret123",
      updatedAt: now,
    })
  );
});

test("All 12 catalog ArtworkStyle values are valid and invalid artwork is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const artworks = [
    "HERO_BAN_MUONG",
    "WELL",
    "MOUNTAIN_PASS",
    "ROOM_404",
    "AMULET_CURSE",
    "RIVER_SHRINE",
    "HOSPITAL_DIARY",
    "FERRY_LANTERN",
    "MIDNIGHT_TRAIN",
    "ELEVATOR_B2",
    "RAINY_TEAHOUSE",
    "HOURGLASS_WINTER",
  ];
  const batch = aliceDb.batch();
  artworks.forEach((art, idx) => {
    batch.set(
      aliceDb.doc(`users/${ALICE_UID}/stories/story_art_${idx}`),
      validStoryPayload({ artwork: art, featured: idx === 0 })
    );
  });
  await assertSucceeds(batch.commit());

  await assertFails(
    aliceDb
      .doc(`users/${ALICE_UID}/stories/story_bad_art`)
      .set(validStoryPayload({ artwork: "UNKNOWN_ARTWORK" }))
  );
});


