package com.example.game

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class HeroSave(
    @DocumentId val id: String = "",
    val userId: String = "",
    val characterName: String = "Мечник",
    val hairStyle: Long = 0L,
    val hairColor: String = "#1E293B",
    val skinColor: String = "#F2C9A0",
    val eyeColor: String = "#29E3FF",
    val cloakColor: String = "#0F172A",
    val characterCreated: Boolean = false,
    val level: Long = 1L,
    val xp: Long = 0L,
    val statPoints: Long = 3L,
    val statAgi: Long = 5L,
    val statStr: Long = 5L,
    val statLuck: Long = 5L,
    val statDef: Long = 5L,
    val statVit: Long = 5L,
    val minerLevel: Long = 1L,
    val minerXp: Long = 0L,
    val col: Long = 400L,
    val crystals: Long = 5L,
    val currentZoneId: String = ZoneId.TOLBANA.id,
    val highestDungeonFloor: Long = 1L,
    val equippedWeaponId: String = "sword_wood",
    val equippedShieldId: String = "shield_wood",
    val equippedArmorId: String = "armor_tunic",
    val equippedHelmetId: String = "",
    val ownedGearIds: List<String> = listOf("sword_wood", "shield_wood", "armor_tunic"),
    val gearUpgrades: Map<String, Long> = mapOf("sword_wood" to 0L),
    val resources: Map<String, Long> = mapOf(
        ResourceId.WOOD.key to 6L,
        ResourceId.COPPER_ORE.key to 3L,
        ResourceId.COAL.key to 2L
    ),
    val monstersDefeated: Long = 0L,
    val oresMined: Long = 0L,
    val bossesDefeated: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resourceCount(res: ResourceId): Int = (resources[res.key] ?: 0L).toInt()
    fun upgradeOf(gearId: String): Int = (gearUpgrades[gearId] ?: 0L).toInt()
    fun hasGear(gearId: String): Boolean = gearId in ownedGearIds
}

fun HeroSave.toCreateMap(uid: String): Map<String, Any> = mapOf(
    "userId" to uid,
    "characterName" to characterName.trim().ifBlank { "Мечник" }.take(30),
    "hairStyle" to hairStyle.coerceIn(0L, 10L),
    "hairColor" to sanitizeHex(hairColor, "#1E293B"),
    "skinColor" to sanitizeHex(skinColor, "#F2C9A0"),
    "eyeColor" to sanitizeHex(eyeColor, "#29E3FF"),
    "cloakColor" to sanitizeHex(cloakColor, "#0F172A"),
    "characterCreated" to characterCreated,
    "level" to level.coerceIn(1L, 200L),
    "xp" to xp.coerceIn(0L, 100_000_000L),
    "statPoints" to statPoints.coerceIn(0L, 2000L),
    "statAgi" to statAgi.coerceIn(1L, 500L),
    "statStr" to statStr.coerceIn(1L, 500L),
    "statLuck" to statLuck.coerceIn(1L, 500L),
    "statDef" to statDef.coerceIn(1L, 500L),
    "statVit" to statVit.coerceIn(1L, 500L),
    "minerLevel" to minerLevel.coerceIn(1L, 100L),
    "minerXp" to minerXp.coerceIn(0L, 100_000_000L),
    "col" to col.coerceIn(0L, 1_000_000_000L),
    "crystals" to crystals.coerceIn(0L, 999L),
    "currentZoneId" to currentZoneId.ifBlank { ZoneId.TOLBANA.id }.take(40),
    "highestDungeonFloor" to highestDungeonFloor.coerceIn(1L, 100L),
    "equippedWeaponId" to equippedWeaponId.ifBlank { "sword_wood" }.take(50),
    "equippedShieldId" to equippedShieldId.take(50),
    "equippedArmorId" to equippedArmorId.take(50),
    "equippedHelmetId" to equippedHelmetId.take(50),
    "ownedGearIds" to ownedGearIds.distinct().take(120).ifEmpty { listOf("sword_wood") },
    "gearUpgrades" to gearUpgrades.entries.take(120).associate { it.key to it.value.coerceIn(0L, 10L) },
    "resources" to resources.entries.take(40).associate { it.key to it.value.coerceIn(0L, 99999L) },
    "monstersDefeated" to monstersDefeated.coerceIn(0L, 10_000_000L),
    "oresMined" to oresMined.coerceIn(0L, 10_000_000L),
    "bossesDefeated" to bossesDefeated.coerceIn(0L, 1_000_000L),
    "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
    "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
)

fun HeroSave.toUpdateMap(): Map<String, Any> = toCreateMap(userId)
    .filterKeys { it != "userId" && it != "createdAt" }

private val HEX_REGEX = Regex("^#[0-9A-Fa-f]{6,8}$")

fun sanitizeHex(value: String, fallback: String): String =
    if (HEX_REGEX.matches(value)) value else fallback
