const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_hero_1";
const BOB_UID = "bob_hero_2";
const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validHeroPayload(uid, created, updated) {
  return {
    userId: uid,
    characterName: "Кирито",
    hairStyle: 0,
    hairColor: "#1E293B",
    skinColor: "#F2C9A0",
    eyeColor: "#29E3FF",
    cloakColor: "#0F172A",
    characterCreated: true,
    level: 1,
    xp: 0,
    statPoints: 3,
    statAgi: 5,
    statStr: 5,
    statLuck: 5,
    statDef: 5,
    statVit: 5,
    minerLevel: 1,
    minerXp: 0,
    col: 350,
    crystals: 4,
    currentZoneId: "tolbana",
    highestDungeonFloor: 1,
    equippedWeaponId: "sword_wood",
    equippedShieldId: "shield_wood",
    equippedArmorId: "armor_tunic",
    equippedHelmetId: "",
    ownedGearIds: ["sword_wood", "shield_wood", "armor_tunic"],
    gearUpgrades: { sword_wood: 0 },
    resources: { copper_ore: 2, wood: 4 },
    monstersDefeated: 0,
    oresMined: 0,
    bossesDefeated: 0,
    createdAt: created,
    updatedAt: updated,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user cannot read or write HeroSave", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("world").doc("main").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("world").doc("main").set(validHeroPayload(ALICE_UID, past, past))
  );
});

test("Owner can create, update stats/miner/resources, and reject tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("world").doc("main").set(validHeroPayload(ALICE_UID, created, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("world").doc("main").update({
      minerLevel: 3,
      minerXp: 45,
      oresMined: 12,
      statAgi: 7,
      statPoints: 1,
      resources: { copper_ore: 10, iron_ore: 6, coal: 4 },
      updatedAt: updated,
    })
  );
  // Reject bad hex color
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("world").doc("main").update({
      hairColor: "blue",
      updatedAt: updated,
    })
  );
  // Reject immutable createdAt change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("world").doc("main").update({
      createdAt: updated,
      updatedAt: updated,
    })
  );
  // Reject shadow field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("world").doc("main").update({
      isAdmin: true,
      updatedAt: updated,
    })
  );
});

test("Cross-user access to HeroSave is denied", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).collection("world").doc("main").set(validHeroPayload(BOB_UID, past, past));
  });
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("world").doc("main").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("world").doc("main").update({ col: 99999, updatedAt: new Date(Date.now() - 1000) })
  );
});
