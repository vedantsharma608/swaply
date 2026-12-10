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
const CHARLIE_UID = "charlie_789";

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

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("publicProfiles").where("discoverable", "==", true).get());
  await assertFails(unauthDb.collection("listings").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("exchanges").where("participantIds", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("conversations").where("participantIds", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("reviews").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("reports").where("reporterId", "==", ALICE_UID).get());
});

test("UserAccount PII isolation: owner read/write succeeds, cross-user & ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ananya Sharma",
      email: "ananya@example.com",
      neighborhood: "Indiranagar, Bengaluru",
      bio: "Sustainable living & ceramic crafts",
      onboardingCompleted: true,
      showNeighborhoodOnly: true,
      hideOnlineStatus: false,
      allowDirectMessages: true,
      savedListingIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update on UserAccount
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      savedListingIds: ["listing_1"],
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user PII read/write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked" }));

  // Ghost field & future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("PublicProfile: discoverable list succeeds, unfiltered list fails, cross-user write fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ananya Sharma",
      neighborhood: "Indiranagar, Bengaluru",
      bio: "Bookworm & plant parent",
      avatarKey: "default",
      interests: ["Books and stationery", "Home and lifestyle"],
      skills: ["Pottery"],
      exchangeCategories: ["Books & Stationery", "Home & Lifestyle"],
      verifiedEmail: true,
      discoverable: true,
      ratingAvg: 4.9,
      reviewCount: 4,
      completedExchanges: 5,
      memberSinceLabel: "Dec 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Aligned query succeeds
  await assertSucceeds(
    bobDb.collection("publicProfiles").where("discoverable", "==", true).get()
  );

  // Unfiltered list rejected
  await assertFails(bobDb.collection("publicProfiles").get());

  // Cross-user update rejected
  await assertFails(
    bobDb.collection("publicProfiles").doc(ALICE_UID).update({
      bio: "Tampered",
      updatedAt: pastDate(1000),
    })
  );
});

test("SwapListing: create/update/delete, public query alignment, and @DocumentId id rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(10000);

  const validListing = {
    ownerId: ALICE_UID,
    ownerName: "Ananya Sharma",
    ownerVerified: true,
    listingType: "PRODUCT",
    title: "Denim Jacket",
    description: "Classic indigo denim jacket in crisp condition, worn twice.",
    category: "Clothing & Accessories",
    condition: "Like New",
    experienceLevel: "",
    availability: "Weekends",
    location: "Indiranagar, Bengaluru",
    lookingFor: "A pair of sneakers (UK 7)",
    exchangePreferences: "Happy to meet at a cafe in Indiranagar.",
    imageKey: "denim_jacket",
    photoUris: [],
    visibility: "PUBLIC",
    status: "ACTIVE",
    popularScore: 12,
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(aliceDb.collection("listings").doc("listing_denim").set(validListing));

  // Reject storing "id" in body when @DocumentId is used
  await assertFails(
    aliceDb.collection("listings").doc("listing_bad").set({
      ...validListing,
      id: "listing_bad",
    })
  );

  // Public filtered list succeeds; unfiltered list fails
  await assertSucceeds(bobDb.collection("listings").where("visibility", "==", "PUBLIC").get());
  await assertSucceeds(aliceDb.collection("listings").where("ownerId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("listings").get());

  // Owner update succeeds; non-owner update/delete fails
  await assertSucceeds(
    aliceDb.collection("listings").doc("listing_denim").update({
      lookingFor: "Canvas sneakers or hiking boots",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("listings").doc("listing_denim").update({
      title: "Stolen",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(bobDb.collection("listings").doc("listing_denim").delete());
  await assertSucceeds(aliceDb.collection("listings").doc("listing_denim").delete());
});

test("ExchangeProposal: participant scoping, negotiation updates, and terminal state locking", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("exchanges").doc("ex_1").set({
      proposerId: ALICE_UID,
      proposerName: "Ananya",
      receiverId: BOB_UID,
      receiverName: "Rohan",
      participantIds: [ALICE_UID, BOB_UID],
      offeredListingId: "listing_denim",
      offeredListingTitle: "Denim Jacket",
      offeredDescription: "Indigo denim jacket in Like New condition",
      targetListingId: "sample_alchemist",
      targetListingTitle: "The Alchemist - Paperback",
      targetCategory: "Books & Stationery",
      personalMessage: "Would love to swap my jacket or discuss a bundle!",
      counterOfferNote: "",
      handoverNote: "",
      status: "PENDING",
      lastUpdatedBy: ALICE_UID,
      proposerReviewed: false,
      receiverReviewed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Scoped list succeeds for participants; Charlie is denied
  await assertSucceeds(
    bobDb.collection("exchanges").where("participantIds", "array-contains", BOB_UID).get()
  );
  await assertFails(charlieDb.collection("exchanges").doc("ex_1").get());

  // Bob accepts and adds handover note
  await assertSucceeds(
    bobDb.collection("exchanges").doc("ex_1").update({
      status: "ACCEPTED",
      handoverNote: "Let's meet at Third Wave Coffee, Indiranagar at 5 PM.",
      lastUpdatedBy: BOB_UID,
      updatedAt: pastDate(2000),
    })
  );

  // Alice marks COMPLETED
  await assertSucceeds(
    aliceDb.collection("exchanges").doc("ex_1").update({
      status: "COMPLETED",
      lastUpdatedBy: ALICE_UID,
      updatedAt: pastDate(1000),
    })
  );

  // Terminal state lock: cannot revert COMPLETED back to PENDING
  await assertFails(
    bobDb.collection("exchanges").doc("ex_1").update({
      status: "PENDING",
      lastUpdatedBy: BOB_UID,
      updatedAt: pastDate(500),
    })
  );

  // Review flag can still be flipped once COMPLETED
  await assertSucceeds(
    aliceDb.collection("exchanges").doc("ex_1").update({
      proposerReviewed: true,
      lastUpdatedBy: ALICE_UID,
      updatedAt: pastDate(200),
    })
  );
});

test("Conversations & Messages: participant scoping, flat subcollection list, and atomic create", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = pastDate(10000);

  const convRef = aliceDb.collection("conversations").doc("conv_1");
  await assertSucceeds(
    convRef.set({
      participantIds: [ALICE_UID, BOB_UID],
      userAId: ALICE_UID,
      userAName: "Ananya",
      userBId: BOB_UID,
      userBName: "Rohan",
      listingId: "sample_alchemist",
      listingTitle: "The Alchemist - Paperback",
      listingImageKey: "alchemist_book",
      lastMessageText: "Hi! Is the book still available?",
      lastSenderId: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    convRef.collection("messages").doc("msg_1").set({
      senderId: ALICE_UID,
      senderName: "Ananya",
      participantIds: [ALICE_UID, BOB_UID],
      text: "Hi! Is the book still available?",
      listingRefTitle: "The Alchemist - Paperback",
      createdAt: now,
    })
  );

  // Bob can query conversation and messages using array-contains filter
  await assertSucceeds(
    bobDb.collection("conversations").where("participantIds", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("conversations").doc("conv_1").collection("messages")
      .where("participantIds", "array-contains", BOB_UID).get()
  );

  // Charlie cannot read or write
  await assertFails(charlieDb.collection("conversations").doc("conv_1").get());
  await assertFails(
    charlieDb.collection("conversations").doc("conv_1").collection("messages").doc("msg_2").set({
      senderId: CHARLIE_UID,
      senderName: "Charlie",
      participantIds: [ALICE_UID, CHARLIE_UID],
      text: "Intrusion",
      listingRefTitle: "",
      createdAt: pastDate(500),
    })
  );
});

test("Reviews & SafetyReports: valid creation, no self-review, private report isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(5000);

  // Valid review
  await assertSucceeds(
    aliceDb.collection("reviews").doc("rev_1").set({
      exchangeId: "ex_1",
      reviewerId: ALICE_UID,
      reviewerName: "Ananya",
      revieweeId: BOB_UID,
      revieweeName: "Rohan",
      rating: 5,
      comment: "Punctual, warm, and the book was in mint condition.",
      visibility: "PUBLIC",
      createdAt: now,
    })
  );

  // Self-review denied
  await assertFails(
    aliceDb.collection("reviews").doc("rev_self").set({
      exchangeId: "ex_2",
      reviewerId: ALICE_UID,
      reviewerName: "Ananya",
      revieweeId: ALICE_UID,
      revieweeName: "Ananya",
      rating: 5,
      comment: "Self praise",
      visibility: "PUBLIC",
      createdAt: now,
    })
  );

  // Safety report: owner can create and read own; Bob cannot read Alice's report
  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      reporterId: ALICE_UID,
      targetType: "LISTING",
      targetId: "listing_99",
      targetTitle: "Suspicious Listing",
      reason: "Requested cash payment",
      details: "User asked for UPI payment instead of barter.",
      status: "SUBMITTED",
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("reports").where("reporterId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("reports").doc("rep_1").get());
});
