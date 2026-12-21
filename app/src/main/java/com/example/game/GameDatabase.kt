package com.example.game

import androidx.compose.ui.graphics.Color
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.math.roundToInt

data class GearDef(
    val id: String,
    val name: String,
    val slot: GearSlot,
    val weaponClass: WeaponClass? = null,
    val atk: Int = 0,
    val def: Int = 0,
    val hpBonus: Int = 0,
    val critBonus: Int = 0,
    val tier: Int = 1,
    val primaryColor: Color,
    val glowColor: Color,
    val costCol: Long = 0L,
    val recipe: Map<ResourceId, Int> = emptyMap()
)

data class ClassSkillDef(
    val id: String,
    val weaponClass: WeaponClass,
    val name: String,
    val spCost: Int,
    val cooldownMs: Long,
    val damageMult: Float,
    val rangeBonus: Float,
    val arcDegrees: Float,
    val hitCount: Int,
    val accentColor: Color
)

object GameDatabase {

    val allGear: List<GearDef> = listOf(
        // === 1. МЕЧИ (Swords) ===
        GearDef("sword_wood", "Тренировочный меч", GearSlot.WEAPON, WeaponClass.SWORD, atk = 18, tier = 1, primaryColor = Color(0xFFB48A64), glowColor = Color(0xFF94A3B8)),
        GearDef("sword_copper", "Медный клинок", GearSlot.WEAPON, WeaponClass.SWORD, atk = 32, critBonus = 4, tier = 1, primaryColor = Color(0xFFE07A3C), glowColor = Color(0xFFFDBA74), costCol = 120L, recipe = mapOf(ResourceId.COPPER_ORE to 4, ResourceId.WOOD to 2, ResourceId.COAL to 2)),
        GearDef("sword_iron", "Железный меч", GearSlot.WEAPON, WeaponClass.SWORD, atk = 52, critBonus = 6, tier = 2, primaryColor = Color(0xFFCBD5E1), glowColor = Color(0xFF38BDF8), costCol = 280L, recipe = mapOf(ResourceId.IRON_ORE to 6, ResourceId.COAL to 4, ResourceId.LEATHER to 2)),
        GearDef("sword_elucidator", "Убийца тьмы", GearSlot.WEAPON, WeaponClass.SWORD, atk = 92, critBonus = 14, tier = 4, primaryColor = Color(0xFF1E293B), glowColor = Color(0xFF29E3FF), costCol = 850L, recipe = mapOf(ResourceId.OBSIDIAN to 6, ResourceId.MITHRIL_ORE to 4, ResourceId.STAR_CRYSTAL to 2)),

        // === 2. КИНЖАЛЫ (Daggers) ===
        GearDef("dagger_copper", "Медный кинжал", GearSlot.WEAPON, WeaponClass.DAGGER, atk = 24, critBonus = 12, tier = 1, primaryColor = Color(0xFFE07A3C), glowColor = Color(0xFF2EE68B), costCol = 110L, recipe = mapOf(ResourceId.COPPER_ORE to 3, ResourceId.LEATHER to 2, ResourceId.WOOD to 1)),
        GearDef("dagger_fang", "Клык волка", GearSlot.WEAPON, WeaponClass.DAGGER, atk = 44, critBonus = 18, tier = 2, primaryColor = Color(0xFFE2E8F0), glowColor = Color(0xFF34D399), costCol = 320L, recipe = mapOf(ResourceId.IRON_ORE to 4, ResourceId.WOLF_FANG to 4, ResourceId.LEATHER to 2)),
        GearDef("dagger_shadow", "Кинжал теней", GearSlot.WEAPON, WeaponClass.DAGGER, atk = 78, critBonus = 26, tier = 4, primaryColor = Color(0xFF312E81), glowColor = Color(0xFF2EE68B), costCol = 780L, recipe = mapOf(ResourceId.OBSIDIAN to 5, ResourceId.CRYSTAL_SHARD to 5, ResourceId.SILVER_ORE to 4)),

        // === 3. КАТАНЫ (Katanas) ===
        GearDef("katana_iron", "Сталь Тольбаны", GearSlot.WEAPON, WeaponClass.KATANA, atk = 48, critBonus = 12, tier = 2, primaryColor = Color(0xFF94A3B8), glowColor = Color(0xFFFF4D6D), costCol = 300L, recipe = mapOf(ResourceId.IRON_ORE to 5, ResourceId.COAL to 5, ResourceId.WOOD to 2)),
        GearDef("katana_silver", "Серебряный ветер", GearSlot.WEAPON, WeaponClass.KATANA, atk = 74, critBonus = 18, tier = 3, primaryColor = Color(0xFFF1F5F9), glowColor = Color(0xFFFB7185), costCol = 560L, recipe = mapOf(ResourceId.SILVER_ORE to 6, ResourceId.GOLD_ORE to 2, ResourceId.WOLF_FANG to 3)),
        GearDef("katana_eclipse", "Алая катана затмения", GearSlot.WEAPON, WeaponClass.KATANA, atk = 114, critBonus = 24, tier = 5, primaryColor = Color(0xFF9F1239), glowColor = Color(0xFFFF3B5C), costCol = 1150L, recipe = mapOf(ResourceId.OBSIDIAN to 6, ResourceId.STAR_CRYSTAL to 4, ResourceId.BOSS_CORE to 1)),

        // === 4. КОПЬЯ (Spears) ===
        GearDef("spear_copper", "Медное копьё", GearSlot.WEAPON, WeaponClass.SPEAR, atk = 30, critBonus = 5, tier = 1, primaryColor = Color(0xFFE07A3C), glowColor = Color(0xFFF5C451), costCol = 130L, recipe = mapOf(ResourceId.COPPER_ORE to 4, ResourceId.WOOD to 5)),
        GearDef("spear_silver", "Серебряный трезубец", GearSlot.WEAPON, WeaponClass.SPEAR, atk = 66, critBonus = 10, tier = 3, primaryColor = Color(0xFFE2E8F0), glowColor = Color(0xFFFDE047), costCol = 520L, recipe = mapOf(ResourceId.SILVER_ORE to 6, ResourceId.IRON_ORE to 4, ResourceId.WOOD to 4)),
        GearDef("spear_star", "Копьё небесного света", GearSlot.WEAPON, WeaponClass.SPEAR, atk = 108, critBonus = 14, tier = 5, primaryColor = Color(0xFFF5C451), glowColor = Color(0xFF29E3FF), costCol = 1080L, recipe = mapOf(ResourceId.MITHRIL_ORE to 6, ResourceId.STAR_CRYSTAL to 4, ResourceId.GOLD_ORE to 4)),

        // === 5. РАПИРЫ (Rapiers) ===
        GearDef("rapier_iron", "Учебная рапира", GearSlot.WEAPON, WeaponClass.RAPIER, atk = 38, critBonus = 16, tier = 2, primaryColor = Color(0xFFCBD5E1), glowColor = Color(0xFF60A5FA), costCol = 260L, recipe = mapOf(ResourceId.IRON_ORE to 5, ResourceId.SILVER_ORE to 2, ResourceId.COAL to 2)),
        GearDef("rapier_lambent", "Сияющая рапира", GearSlot.WEAPON, WeaponClass.RAPIER, atk = 84, critBonus = 26, tier = 4, primaryColor = Color(0xFFBAE6FD), glowColor = Color(0xFFFFFFFF), costCol = 820L, recipe = mapOf(ResourceId.MITHRIL_ORE to 5, ResourceId.CRYSTAL_SHARD to 5, ResourceId.SILVER_ORE to 4)),

        // === 6. ДВУРУЧНЫЕ МЕЧИ (Greatswords) ===
        GearDef("great_iron", "Железный клеймор", GearSlot.WEAPON, WeaponClass.GREATSWORD, atk = 72, critBonus = 8, tier = 2, primaryColor = Color(0xFF64748B), glowColor = Color(0xFFA78BFA), costCol = 360L, recipe = mapOf(ResourceId.IRON_ORE to 9, ResourceId.COAL to 6, ResourceId.LEATHER to 3)),
        GearDef("great_gold", "Золотой бастион", GearSlot.WEAPON, WeaponClass.GREATSWORD, atk = 112, critBonus = 12, tier = 3, primaryColor = Color(0xFFF5C451), glowColor = Color(0xFFFDE68A), costCol = 740L, recipe = mapOf(ResourceId.GOLD_ORE to 6, ResourceId.SILVER_ORE to 5, ResourceId.MITHRIL_ORE to 3)),
        GearDef("great_crystal", "Кристальный титан", GearSlot.WEAPON, WeaponClass.GREATSWORD, atk = 158, critBonus = 16, tier = 5, primaryColor = Color(0xFF29E3FF), glowColor = Color(0xFFA78BFA), costCol = 1450L, recipe = mapOf(ResourceId.STAR_CRYSTAL to 6, ResourceId.OBSIDIAN to 6, ResourceId.BOSS_CORE to 2)),

        // === ЩИТЫ (Shields) ===
        GearDef("shield_wood", "Деревянный щит", GearSlot.SHIELD, def = 4, hpBonus = 20, tier = 1, primaryColor = Color(0xFF9E6B43), glowColor = Color(0xFFCBD5E1)),
        GearDef("shield_copper", "Медный баклир", GearSlot.SHIELD, def = 10, hpBonus = 45, tier = 1, primaryColor = Color(0xFFE07A3C), glowColor = Color(0xFFFDBA74), costCol = 120L, recipe = mapOf(ResourceId.COPPER_ORE to 5, ResourceId.WOOD to 3)),
        GearDef("shield_iron", "Стальной павезе", GearSlot.SHIELD, def = 18, hpBonus = 85, tier = 2, primaryColor = Color(0xFF94A3B8), glowColor = Color(0xFF38BDF8), costCol = 280L, recipe = mapOf(ResourceId.IRON_ORE to 7, ResourceId.COAL to 4)),
        GearDef("shield_mithril", "Щит из мифрила", GearSlot.SHIELD, def = 30, hpBonus = 150, tier = 4, primaryColor = Color(0xFF38BDF8), glowColor = Color(0xFF29E3FF), costCol = 690L, recipe = mapOf(ResourceId.MITHRIL_ORE to 6, ResourceId.SILVER_ORE to 4, ResourceId.CRYSTAL_SHARD to 3)),
        GearDef("shield_aegis", "Эгида Айнкрада", GearSlot.SHIELD, def = 46, hpBonus = 260, tier = 5, primaryColor = Color(0xFFF5C451), glowColor = Color(0xFF29E3FF), costCol = 1250L, recipe = mapOf(ResourceId.STAR_CRYSTAL to 5, ResourceId.OBSIDIAN to 5, ResourceId.BOSS_CORE to 1)),

        // === БРОНЯ (Armor Chests) ===
        GearDef("armor_tunic", "Туника новичка", GearSlot.ARMOR, def = 5, hpBonus = 25, tier = 1, primaryColor = Color(0xFF334155), glowColor = Color(0xFF94A3B8)),
        GearDef("armor_leather", "Кожаная броня", GearSlot.ARMOR, def = 12, hpBonus = 60, tier = 1, primaryColor = Color(0xFF92400E), glowColor = Color(0xFFD97706), costCol = 140L, recipe = mapOf(ResourceId.LEATHER to 5, ResourceId.SLIME_GEL to 3, ResourceId.WOOD to 2)),
        GearDef("armor_copper", "Медная кираса", GearSlot.ARMOR, def = 18, hpBonus = 95, tier = 2, primaryColor = Color(0xFFC2410C), glowColor = Color(0xFFFB923C), costCol = 240L, recipe = mapOf(ResourceId.COPPER_ORE to 7, ResourceId.COAL to 3, ResourceId.LEATHER to 3)),
        GearDef("armor_iron", "Стальные латы", GearSlot.ARMOR, def = 28, hpBonus = 155, tier = 3, primaryColor = Color(0xFF64748B), glowColor = Color(0xFF60A5FA), costCol = 460L, recipe = mapOf(ResourceId.IRON_ORE to 9, ResourceId.COAL to 5, ResourceId.SILVER_ORE to 2)),
        GearDef("armor_mithril", "Мифриловый доспех", GearSlot.ARMOR, def = 44, hpBonus = 260, tier = 4, primaryColor = Color(0xFF0EA5E9), glowColor = Color(0xFF29E3FF), costCol = 890L, recipe = mapOf(ResourceId.MITHRIL_ORE to 7, ResourceId.GOLD_ORE to 4, ResourceId.CRYSTAL_SHARD to 4)),
        GearDef("armor_obsidian", "Плащ Чёрного мечника", GearSlot.ARMOR, def = 62, hpBonus = 390, tier = 5, primaryColor = Color(0xFF0F172A), glowColor = Color(0xFF29E3FF), costCol = 1480L, recipe = mapOf(ResourceId.OBSIDIAN to 7, ResourceId.STAR_CRYSTAL to 5, ResourceId.BOSS_CORE to 1)),

        // === ШЛЕМЫ (Helmets) ===
        GearDef("helm_leather", "Кожаный обод", GearSlot.HELMET, def = 6, hpBonus = 30, tier = 1, primaryColor = Color(0xFF92400E), glowColor = Color(0xFFD97706), costCol = 90L, recipe = mapOf(ResourceId.LEATHER to 4, ResourceId.COPPER_ORE to 2)),
        GearDef("helm_iron", "Железный шлем", GearSlot.HELMET, def = 14, hpBonus = 70, tier = 2, primaryColor = Color(0xFF94A3B8), glowColor = Color(0xFF38BDF8), costCol = 260L, recipe = mapOf(ResourceId.IRON_ORE to 5, ResourceId.COAL to 3)),
        GearDef("helm_silver", "Серебряный венец", GearSlot.HELMET, def = 22, hpBonus = 115, tier = 3, primaryColor = Color(0xFFE2E8F0), glowColor = Color(0xFFF5C451), costCol = 480L, recipe = mapOf(ResourceId.SILVER_ORE to 5, ResourceId.GOLD_ORE to 2)),
        GearDef("helm_crystal", "Корона кристалла", GearSlot.HELMET, def = 34, hpBonus = 195, tier = 5, primaryColor = Color(0xFF29E3FF), glowColor = Color(0xFFA78BFA), costCol = 980L, recipe = mapOf(ResourceId.STAR_CRYSTAL to 4, ResourceId.MITHRIL_ORE to 5, ResourceId.CRYSTAL_SHARD to 4))
    )

    val classSkills: List<ClassSkillDef> = listOf(
        // SWORD
        ClassSkillDef("sw_1", WeaponClass.SWORD, "Вертикаль", 18, 2500L, 1.9f, 0.5f, 90f, 1, Color(0xFF29E3FF)),
        ClassSkillDef("sw_2", WeaponClass.SWORD, "Взмах", 26, 4000L, 1.6f, 0.7f, 180f, 1, Color(0xFF38BDF8)),
        ClassSkillDef("sw_3", WeaponClass.SWORD, "Крест", 40, 6200L, 1.25f, 0.9f, 130f, 3, Color(0xFFA78BFA)),
        // DAGGER
        ClassSkillDef("dg_1", WeaponClass.DAGGER, "Укол", 14, 1800L, 1.65f, 0.4f, 65f, 2, Color(0xFF2EE68B)),
        ClassSkillDef("dg_2", WeaponClass.DAGGER, "Веер", 24, 3400L, 1.2f, 0.6f, 140f, 3, Color(0xFF34D399)),
        ClassSkillDef("dg_3", WeaponClass.DAGGER, "Тень", 34, 5200L, 2.8f, 1.1f, 80f, 1, Color(0xFF10B981)),
        // KATANA
        ClassSkillDef("kt_1", WeaponClass.KATANA, "Иайдо", 20, 2600L, 2.3f, 0.9f, 110f, 1, Color(0xFFFF4D6D)),
        ClassSkillDef("kt_2", WeaponClass.KATANA, "Полумесяц", 30, 4200L, 1.7f, 0.8f, 210f, 2, Color(0xFFFB7185)),
        ClassSkillDef("kt_3", WeaponClass.KATANA, "Лепестки", 44, 6500L, 1.15f, 1.0f, 160f, 4, Color(0xFFFF3B5C)),
        // SPEAR
        ClassSkillDef("sp_1", WeaponClass.SPEAR, "Выпад", 18, 2300L, 2.0f, 1.3f, 45f, 1, Color(0xFFF5C451)),
        ClassSkillDef("sp_2", WeaponClass.SPEAR, "Вихрь", 28, 4100L, 1.55f, 0.6f, 360f, 1, Color(0xFFFDE047)),
        ClassSkillDef("sp_3", WeaponClass.SPEAR, "Пронзание", 42, 6000L, 1.5f, 1.6f, 50f, 3, Color(0xFFFB923C)),
        // RAPIER
        ClassSkillDef("rp_1", WeaponClass.RAPIER, "Укол-линия", 16, 2000L, 1.9f, 0.9f, 40f, 1, Color(0xFF60A5FA)),
        ClassSkillDef("rp_2", WeaponClass.RAPIER, "Шквал", 30, 3900L, 0.95f, 0.8f, 55f, 4, Color(0xFF93C5FD)),
        ClassSkillDef("rp_3", WeaponClass.RAPIER, "Вспышка", 42, 5800L, 1.15f, 1.1f, 60f, 5, Color(0xFFFFFFFF)),
        // GREATSWORD
        ClassSkillDef("gs_1", WeaponClass.GREATSWORD, "Раскол", 22, 3000L, 2.2f, 0.8f, 130f, 1, Color(0xFFA78BFA)),
        ClassSkillDef("gs_2", WeaponClass.GREATSWORD, "Дуга", 32, 4600L, 1.95f, 1.0f, 240f, 1, Color(0xFFC084FC)),
        ClassSkillDef("gs_3", WeaponClass.GREATSWORD, "Титан", 46, 7000L, 3.6f, 1.3f, 220f, 1, Color(0xFF29E3FF))
    )

    val hairColors = listOf("#1E293B", "#0F172A", "#D97706", "#DC2626", "#E2E8F0", "#2563EB", "#7C3AED", "#EC4899")
    val skinColors = listOf("#F2C9A0", "#E0AC69", "#FDE2CE", "#A16E4B")
    val eyeColors = listOf("#29E3FF", "#F5C451", "#2EE68B", "#FF3B5C", "#A78BFA", "#1E293B")
    val cloakColors = listOf("#0F172A", "#1E3A8A", "#7F1D1D", "#065F46", "#581C87", "#B45309", "#334155", "#E2E8F0")

    fun gearById(id: String): GearDef? = allGear.firstOrNull { it.id == id }

    fun skillsForWeapon(weaponClass: WeaponClass): List<ClassSkillDef> =
        classSkills.filter { it.weaponClass == weaponClass }

    fun xpForNextLevel(level: Long): Long = 100L + (level - 1L) * 75L

    fun minerXpForNextLevel(minerLevel: Long): Long = 45L + (minerLevel - 1L) * 35L

    /** Mining duration multiplier: Lv 1 = 1.0, higher miner level = much faster digging (min 0.25x) */
    fun minerSpeedMultiplier(minerLevel: Long): Float =
        (1f / (1f + (minerLevel - 1L) * 0.10f)).coerceAtLeast(0.25f)

    /** Double drop chance (%) from Miner skill: Lv 1 = 5%, grows by +3.5% per level up to 85% */
    fun minerDoubleDropChance(minerLevel: Long): Int =
        (5 + ((minerLevel - 1L) * 3.5f).roundToInt()).coerceIn(5, 85)

    // === Derived Character Stats from the 5 Allocatable Attributes ===
    fun computeMaxHp(save: HeroSave): Int {
        val armorHp = gearById(save.equippedArmorId)?.let { it.hpBonus + save.upgradeOf(it.id) * 18 } ?: 0
        val shieldHp = if (canEquipShield(save)) {
            gearById(save.equippedShieldId)?.let { it.hpBonus + save.upgradeOf(it.id) * 10 } ?: 0
        } else 0
        val helmHp = gearById(save.equippedHelmetId)?.let { it.hpBonus + save.upgradeOf(it.id) * 10 } ?: 0
        return 100 + (save.statVit.toInt() * 22) + ((save.level.toInt() - 1) * 14) + armorHp + shieldHp + helmHp
    }

    fun computeAttackDamage(save: HeroSave): Int {
        val weapon = gearById(save.equippedWeaponId) ?: allGear.first()
        val wAtk = weapon.atk + save.upgradeOf(weapon.id) * (4 + weapon.tier * 3)
        return wAtk + (save.statStr.toInt() * 4) + ((save.level.toInt() - 1) * 2)
    }

    fun computeDefense(save: HeroSave): Int {
        val armorDef = gearById(save.equippedArmorId)?.let { it.def + save.upgradeOf(it.id) * 3 } ?: 0
        val shieldDef = if (canEquipShield(save)) {
            gearById(save.equippedShieldId)?.let { it.def + save.upgradeOf(it.id) * 2 } ?: 0
        } else 0
        val helmDef = gearById(save.equippedHelmetId)?.let { it.def + save.upgradeOf(it.id) * 2 } ?: 0
        return (save.statDef.toInt() * 2) + armorDef + shieldDef + helmDef
    }

    /** Movement speed in tiles/sec */
    fun computeMoveSpeed(save: HeroSave): Float =
        (3.9f + save.statAgi.toFloat() * 0.14f).coerceAtMost(7.6f)

    /** Attack cooldown multiplier (lower = faster swings) */
    fun computeAttackIntervalMs(save: HeroSave, weaponClass: WeaponClass): Long {
        val speedBonus = 1f + (save.statAgi.toFloat() * 0.045f)
        return (weaponClass.attackIntervalMs / speedBonus).toLong().coerceAtLeast(110L)
    }

    /** Extra mob resource drop chance % from LUCK */
    fun computeDropChanceBonus(save: HeroSave): Int =
        (save.statLuck.toInt() * 4).coerceAtMost(85)

    fun computeCritChance(save: HeroSave): Int {
        val weapon = gearById(save.equippedWeaponId)
        val wCrit = weapon?.critBonus ?: 5
        val clsCrit = weapon?.weaponClass?.critBonus ?: 0
        return (wCrit + clsCrit + save.statLuck.toInt() * 1.4f.roundToInt()).coerceIn(5, 75)
    }

    fun canEquipShield(save: HeroSave): Boolean =
        gearById(save.equippedWeaponId)?.weaponClass?.allowsShield ?: true

    fun canCraft(save: HeroSave, gear: GearDef): Boolean {
        if (save.hasGear(gear.id)) return false
        if (save.col < gear.costCol) return false
        return gear.recipe.all { (res, qty) -> save.resourceCount(res) >= qty }
    }

    fun upgradeCostCol(currentUpgrade: Int, gear: GearDef): Long =
        80L + currentUpgrade * 65L + gear.tier * 55L

    fun upgradeResource(gear: GearDef): Pair<ResourceId, Int> = when (gear.tier) {
        1 -> ResourceId.COPPER_ORE to 2
        2 -> ResourceId.IRON_ORE to 2
        3 -> ResourceId.SILVER_ORE to 2
        4 -> ResourceId.MITHRIL_ORE to 2
        else -> ResourceId.STAR_CRYSTAL to 2
    }
}
