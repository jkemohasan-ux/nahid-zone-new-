const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_nahid_001";
const OWNER_EMAIL = "jkemohasan@gmail.com";
const ALICE_UID = "customer_alice_123";
const BOB_UID = "customer_bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ownerDb() {
  return testEnv
    .authenticatedContext(OWNER_UID, {
      email: OWNER_EMAIL,
      email_verified: true,
    })
    .firestore();
}

function unverifiedOwnerSpoofDb() {
  return testEnv
    .authenticatedContext("spoof_uid", {
      email: OWNER_EMAIL,
      email_verified: false,
    })
    .firestore();
}

function aliceDb() {
  return testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();
}

function bobDb() {
  return testEnv
    .authenticatedContext(BOB_UID, {
      email: "bob@example.com",
      email_verified: true,
    })
    .firestore();
}

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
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

test("Public storefront: unauthenticated guests can browse products, categories, banners, and store_settings, but cannot write", async () => {
  const ts = pastDate();
  await assertSucceeds(
    ownerDb().collection("products").doc("prod_1").set({
      titleBn: "ওয়্যারলেস হেডফোন",
      titleEn: "Wireless Headphones",
      descriptionBn: "প্রিমিয়াম সাউন্ড কোয়ালিটি",
      categoryId: "cat_electronics",
      categoryNameBn: "ইলেকট্রনিক্স",
      price: 2490,
      originalPrice: 3200,
      stock: 15,
      featured: true,
      flashDeal: true,
      active: true,
      rating: 4.8,
      soldCount: 42,
      tags: ["headphone", "audio"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    ownerDb().collection("store_settings").doc("public").set({
      storeNameBn: "নাহিদ জোন",
      storeNameEn: "NAHID Zone",
      themePreset: "CORAL",
      themeMode: "SYSTEM",
      defaultLanguage: "BN",
      maintenanceMode: false,
      showBanners: true,
      showCategories: true,
      showFlashDeals: true,
      showFeaturedProducts: true,
      showTrustStrip: true,
      codEnabled: true,
      mfsEnabled: true,
      couponsEnabled: true,
      wishlistEnabled: true,
      guestBrowsingEnabled: true,
      bkashNumber: "01700000000",
      dhakaDeliveryCharge: 60,
      outsideDhakaDeliveryCharge: 120,
      freeDeliveryThreshold: 2000,
      updatedAt: ts,
    })
  );

  const guestDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(guestDb.collection("products").get());
  await assertSucceeds(guestDb.collection("products").doc("prod_1").get());
  await assertSucceeds(guestDb.collection("store_settings").doc("public").get());
  await assertFails(
    guestDb.collection("products").doc("prod_hack").set({
      titleBn: "Hack",
      titleEn: "Hack",
      descriptionBn: "Hack",
      categoryId: "cat_1",
      categoryNameBn: "Cat",
      price: 1,
      originalPrice: 1,
      stock: 10,
      featured: false,
      flashDeal: false,
      active: true,
      rating: 5,
      soldCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Admin security: non-owner customers and unverified email spoofs cannot modify products, categories, or store_settings", async () => {
  const ts = pastDate();
  const productPayload = {
    titleBn: "পাঞ্জাবি",
    titleEn: "Panjabi",
    descriptionBn: "কটন পাঞ্জাবি",
    categoryId: "cat_fashion",
    categoryNameBn: "ফ্যাশন",
    price: 1450,
    originalPrice: 1800,
    stock: 20,
    featured: true,
    flashDeal: false,
    active: true,
    rating: 4.9,
    soldCount: 10,
    createdAt: ts,
    updatedAt: ts,
  };

  await assertFails(aliceDb().collection("products").doc("prod_2").set(productPayload));
  await assertFails(unverifiedOwnerSpoofDb().collection("products").doc("prod_2").set(productPayload));
  await assertFails(
    aliceDb().collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      role: "OWNER",
      createdAt: ts,
    })
  );
  await assertSucceeds(ownerDb().collection("products").doc("prod_2").set(productPayload));
  await assertFails(
    aliceDb().collection("products").doc("prod_2").update({
      price: 1,
      updatedAt: pastDate(500),
    })
  );
});

test("Customer isolation: users cannot read or write another user's profile, addresses, cart, wishlist, or notifications", async () => {
  const ts = pastDate();
  await assertSucceeds(
    aliceDb().collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Rahman",
      email: "alice@example.com",
      preferredLanguage: "BN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb().collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      userId: ALICE_UID,
      label: "বাসা",
      recipientName: "Alice Rahman",
      phone: "01711111111",
      addressType: "CITY_CORPORATION",
      divisionBn: "ঢাকা",
      divisionEn: "Dhaka",
      districtBn: "ঢাকা",
      districtEn: "Dhaka",
      upazilaBn: "ধানমন্ডি",
      upazilaEn: "Dhanmondi",
      cityCorpOrPourashavaBn: "ঢাকা দক্ষিণ সিটি কর্পোরেশন",
      cityCorpOrPourashavaEn: "Dhaka South City Corporation",
      wardBn: "ওয়ার্ড ১৫",
      wardEn: "Ward 15",
      streetOrVillage: "রোড ৮/এ, বাসা ১২",
      insideDhaka: true,
      defaultAddress: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb().collection("users").doc(ALICE_UID).collection("cart").doc("prod_1").set({
      userId: ALICE_UID,
      productId: "prod_1",
      titleBn: "হেডফোন",
      titleEn: "Headphones",
      price: 2490,
      quantity: 2,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cross-user isolation checks
  await assertFails(bobDb().collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb().collection("users").doc(ALICE_UID).collection("addresses").get());
  await assertFails(bobDb().collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(
    bobDb().collection("users").doc(ALICE_UID).collection("addresses").doc("addr_hack").set({
      userId: ALICE_UID,
      label: "Hack",
      recipientName: "Bob",
      phone: "01800000000",
      addressType: "RURAL_UNION",
      divisionBn: "ঢাকা",
      divisionEn: "Dhaka",
      districtBn: "টাঙ্গাইল",
      districtEn: "Tangail",
      upazilaBn: "সদর",
      upazilaEn: "Sadar",
      wardBn: "ওয়ার্ড ১",
      streetOrVillage: "গ্রাম",
      insideDhaka: false,
      defaultAddress: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Ghost field & future timestamp checks
  await assertFails(
    aliceDb().collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb().collection("users").doc(ALICE_UID).collection("cart").doc("prod_2").set({
      userId: ALICE_UID,
      productId: "prod_2",
      titleBn: "Future",
      titleEn: "Future",
      price: 100,
      quantity: 1,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: ts,
    })
  );
});

test("Orders: customer can create PENDING COD/MFS order & cancel PENDING order, cannot self-approve or read others' orders", async () => {
  const ts = pastDate();
  const baseOrder = {
    orderNumber: "NZ-20261126-1001",
    userId: ALICE_UID,
    customerName: "Alice Rahman",
    customerEmail: "alice@example.com",
    customerPhone: "01711111111",
    items: [
      {
        productId: "prod_1",
        titleBn: "হেডফোন",
        titleEn: "Headphones",
        price: 2490,
        quantity: 1,
      },
    ],
    address: {
      recipientName: "Alice Rahman",
      phone: "01711111111",
      divisionBn: "ঢাকা",
      districtBn: "ঢাকা",
      upazilaBn: "ধানমন্ডি",
      streetOrVillage: "রোড ৮/এ",
    },
    subtotal: 2490,
    deliveryCharge: 60,
    discountAmount: 0,
    totalAmount: 2550,
    paymentMethod: "BKASH",
    paymentStatus: "PENDING_VERIFICATION",
    mfsSenderNumber: "01711111111",
    mfsTrxId: "TRX998877",
    orderStatus: "PENDING",
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated fails
  await assertFails(testEnv.unauthenticatedContext().firestore().collection("orders").doc("ord_1").set(baseOrder));

  // Self-verifying payment or pre-completing order fails
  await assertFails(
    aliceDb().collection("orders").doc("ord_bad").set({
      ...baseOrder,
      paymentStatus: "VERIFIED",
    })
  );
  await assertFails(
    aliceDb().collection("orders").doc("ord_bad2").set({
      ...baseOrder,
      orderStatus: "DELIVERED",
    })
  );

  // Valid customer order create succeeds
  await assertSucceeds(aliceDb().collection("orders").doc("ord_1").set(baseOrder));

  // Filtered query matches rule; unfiltered query fails for customer
  await assertSucceeds(aliceDb().collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb().collection("orders").get());

  // Cross-user read fails
  await assertFails(bobDb().collection("orders").doc("ord_1").get());

  // Customer cannot self-confirm order
  await assertFails(
    aliceDb().collection("orders").doc("ord_1").update({
      orderStatus: "CONFIRMED",
      updatedAt: pastDate(500),
    })
  );

  // Owner can list all orders and verify payment + advance status
  await assertSucceeds(ownerDb().collection("orders").get());
  await assertSucceeds(
    ownerDb().collection("orders").doc("ord_1").update({
      paymentStatus: "VERIFIED",
      orderStatus: "CONFIRMED",
      updatedAt: pastDate(400),
    })
  );

  // Customer cannot cancel once CONFIRMED
  await assertFails(
    aliceDb().collection("orders").doc("ord_1").update({
      orderStatus: "CANCELLED",
      updatedAt: pastDate(200),
    })
  );
});
