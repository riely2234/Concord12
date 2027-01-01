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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

const pastDate = () => new Date(Date.now() - 2000);
const futureDate = () => new Date(Date.now() + 60000);

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("directory").where("userId", "!=", "").get());
  await assertFails(unauth.collection("servers").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(unauth.collection("directMessages").where("participantUids", "array-contains", ALICE_UID).get());
});

test("Private user profile enforces strict owner isolation & immutable createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      handle: "alice",
      discriminator: "0001",
      bio: "Hello!",
      pronouns: "she/her",
      customStatus: "",
      customStatusEmoji: "",
      status: "online",
      avatarUrl: "",
      bannerColor: "#5865F2",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot read or update Alice's private PII profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: pastDate() }));

  // Alice can partially update her status
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      status: "dnd",
      updatedAt: pastDate(),
    })
  );

  // Alice cannot mutate createdAt or use future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: futureDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Server creation, channel creation, messaging, reaction & cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate();

  // Create server as Alice
  await assertSucceeds(
    aliceDb.collection("servers").doc("srv_1").set({
      name: "Concord Test",
      description: "Test guild",
      iconPreset: "gaming",
      iconUrl: "",
      bannerColor: "#5865F2",
      ownerId: ALICE_UID,
      inviteCode: "ABC123",
      memberUids: [ALICE_UID],
      channelIds: ["ch_1"],
      discoverable: false,
      region: "US West",
      verificationLevel: "Medium",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject private server read by non-member Bob
  await assertFails(bobDb.collection("servers").doc("srv_1").get());

  // Unfiltered server list query fails
  await assertFails(aliceDb.collection("servers").get());

  // Filtered memberUids query succeeds for Alice
  await assertSucceeds(aliceDb.collection("servers").where("memberUids", "array-contains", ALICE_UID).get());

  // Reject @DocumentId `id` field inside payload
  await assertFails(
    aliceDb.collection("servers").doc("srv_bad").set({
      id: "srv_bad",
      name: "Bad",
      ownerId: ALICE_UID,
      inviteCode: "ZZZ999",
      memberUids: [ALICE_UID],
      discoverable: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Create channel as owner Alice
  await assertSucceeds(
    aliceDb.collection("servers").doc("srv_1").collection("channels").doc("ch_1").set({
      serverId: "srv_1",
      name: "general",
      topic: "Chat here",
      category: "TEXT CHANNELS",
      type: "text",
      position: 0,
      slowmodeSeconds: 0,
      nsfw: false,
      memberUids: [ALICE_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Send message as Alice
  await assertSucceeds(
    aliceDb.collection("servers").doc("srv_1").collection("channels").doc("ch_1").collection("messages").doc("msg_1").set({
      serverId: "srv_1",
      channelId: "ch_1",
      authorId: ALICE_UID,
      authorName: "Alice",
      authorAvatar: "",
      authorRoleColor: "#F0B232",
      authorRoleName: "Owner",
      content: "Hello **world**!",
      type: "default",
      replyToId: "",
      replyToAuthor: "",
      replyToPreview: "",
      pinned: false,
      edited: false,
      threadId: "",
      threadCount: 0,
      attachmentName: "",
      attachmentType: "",
      attachmentSize: "",
      attachmentUrl: "",
      pollQuestion: "",
      pollOptions: [],
      pollVotes: {},
      reactions: {},
      memberUids: [ALICE_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot read or react to Alice's private channel message
  await assertFails(
    bobDb.collection("servers").doc("srv_1").collection("channels").doc("ch_1").collection("messages").doc("msg_1").get()
  );

  // Alice can edit & react
  await assertSucceeds(
    aliceDb.collection("servers").doc("srv_1").collection("channels").doc("ch_1").collection("messages").doc("msg_1").update({
      reactions: { "🔥": [ALICE_UID] },
      updatedAt: pastDate(),
    })
  );
});

test("Direct messages isolate participants strictly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();
  const ts = pastDate();

  await assertSucceeds(
    aliceDb.collection("directMessages").doc("dm_ab").set({
      name: "Bob",
      groupChat: false,
      participantUids: [ALICE_UID, BOB_UID],
      participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      participantAvatars: {},
      lastMessage: "",
      lastSenderName: "",
      lastMessageAt: ts,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(bobDb.collection("directMessages").doc("dm_ab").get());
  await assertFails(charlieDb.collection("directMessages").doc("dm_ab").get());
  await assertSucceeds(aliceDb.collection("directMessages").where("participantUids", "array-contains", ALICE_UID).get());
  await assertFails(aliceDb.collection("directMessages").get());
});
