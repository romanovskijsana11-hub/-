package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

data class WeaponDef(
    val id: String,
    val name: String,
    val rarity: String,
    val baseAtk: Int,
    val critBonusPercent: Int,
    val costCol: Long,
    val unlockFloor: Int,
    val description: String,
    val accentColor: Color,
    val secondaryGlow: Color
)

data class FloorDef(
    val number: Int,
    val title: String,
    val bossName: String,
    val bossTitle: String,
    val maxHp: Int,
    val hpBars: Int,
    val attackDamage: Int,
    val attackIntervalMs: Long,
    val parryWindowMs: Long,
    val colReward: Long,
    val xpReward: Long,
    @DrawableRes val bossArtRes: Int,
    val bossTint: Color,
    val auraColor: Color
)

data class SwordSkillDef(
    val id: String,
    val name: String,
    val spCost: Int,
    val cooldownMs: Long,
    val hitCount: Int,
    val damageMultiplier: Float,
    val accentColor: Color,
    val shortLabel: String
)

object GameCatalog {

    const val CRYSTAL_COST_ONE = 120L
    const val CRYSTAL_COST_THREE = 300L
    const val MAX_CRYSTALS = 99
    const val MAX_WEAPON_LEVEL = 20

    val weapons: List<WeaponDef> = listOf(
        WeaponDef(
            id = "starter_blade",
            name = "Стартовый клинок",
            rarity = "Обычный",
            baseAtk = 32,
            critBonusPercent = 5,
            costCol = 0L,
            unlockFloor = 1,
            description = "Надёжный одноручный меч новичка с первого этажа Айнкрада.",
            accentColor = Color(0xFFB5C7E0),
            secondaryGlow = Color(0xFF29E3FF)
        ),
        WeaponDef(
            id = "iron_anneal",
            name = "Закалённая сталь",
            rarity = "Необычный",
            baseAtk = 50,
            critBonusPercent = 9,
            costCol = 380L,
            unlockFloor = 1,
            description = "Укреплённый клинок кузнецов Тольбаны для пробоя тяжёлой брони.",
            accentColor = Color(0xFF60A5FA),
            secondaryGlow = Color(0xFF38BDF8)
        ),
        WeaponDef(
            id = "shadow_elucidator",
            name = "Убийца тьмы",
            rarity = "Редкий",
            baseAtk = 78,
            critBonusPercent = 14,
            costCol = 950L,
            unlockFloor = 2,
            description = "Обсидиановый меч, выпадающий из хранителя лабиринта. Молниеносный разрез.",
            accentColor = Color(0xFF29E3FF),
            secondaryGlow = Color(0xFF0EA5E9)
        ),
        WeaponDef(
            id = "radiant_rapier",
            name = "Сияющая рапира",
            rarity = "Эпический",
            baseAtk = 108,
            critBonusPercent = 20,
            costCol = 1850L,
            unlockFloor = 4,
            description = "Изящный серебряный клинок вспышек — идеальный баланс скорости и крита.",
            accentColor = Color(0xFFFDE68A),
            secondaryGlow = Color(0xFFF5C451)
        ),
        WeaponDef(
            id = "emerald_repulser",
            name = "Кристальный отражатель",
            rarity = "Эпический",
            baseAtk = 142,
            critBonusPercent = 24,
            costCol = 3100L,
            unlockFloor = 6,
            description = "Выкован из осколков драконьего кристалла, усиливает силу парирования.",
            accentColor = Color(0xFF2EE68B),
            secondaryGlow = Color(0xFF10B981)
        ),
        WeaponDef(
            id = "ether_twins",
            name = "Эфирные парные клинки",
            rarity = "Мифический",
            baseAtk = 190,
            critBonusPercent = 30,
            costCol = 5200L,
            unlockFloor = 8,
            description = "Легендарное оружие чёрного мечника. Максимальная мощь «Звёздного потока».",
            accentColor = Color(0xFFA78BFA),
            secondaryGlow = Color(0xFF29E3FF)
        )
    )

    val floors: List<FloorDef> = listOf(
        FloorDef(
            number = 1,
            title = "Тольбана",
            bossName = "Ильфанг Лорд Кобольдов",
            bossTitle = "Владыка лабиринта 1 этажа",
            maxHp = 1100,
            hpBars = 3,
            attackDamage = 18,
            attackIntervalMs = 2600L,
            parryWindowMs = 760L,
            colReward = 420L,
            xpReward = 140L,
            bossArtRes = R.drawable.img_boss_kobold_1797889015301,
            bossTint = Color.Unspecified,
            auraColor = Color(0xFFFF6B4A)
        ),
        FloorDef(
            number = 2,
            title = "Урбус",
            bossName = "Астерий Железный Бык",
            bossTitle = "Коронованный титан камня",
            maxHp = 1650,
            hpBars = 3,
            attackDamage = 24,
            attackIntervalMs = 2450L,
            parryWindowMs = 720L,
            colReward = 620L,
            xpReward = 210L,
            bossArtRes = R.drawable.img_boss_gleam_1797889015606,
            bossTint = Color(0xFFFF9E44),
            auraColor = Color(0xFFF5C451)
        ),
        FloorDef(
            number = 3,
            title = "Лес эльфов",
            bossName = "Нериус Кровавый Клинок",
            bossTitle = "Страж багровых руин",
            maxHp = 2250,
            hpBars = 4,
            attackDamage = 31,
            attackIntervalMs = 2300L,
            parryWindowMs = 690L,
            colReward = 860L,
            xpReward = 290L,
            bossArtRes = R.drawable.img_boss_kobold_1797889015301,
            bossTint = Color(0xFFFF3B5C),
            auraColor = Color(0xFFFF3B5C)
        ),
        FloorDef(
            number = 4,
            title = "Каньон рек",
            bossName = "Висгот Рыцарь Тьмы",
            bossTitle = "Клинок глубин",
            maxHp = 2950,
            hpBars = 4,
            attackDamage = 39,
            attackIntervalMs = 2150L,
            parryWindowMs = 660L,
            colReward = 1150L,
            xpReward = 380L,
            bossArtRes = R.drawable.img_boss_gleam_1797889015606,
            bossTint = Color(0xFF818CF8),
            auraColor = Color(0xFF818CF8)
        ),
        FloorDef(
            number = 5,
            title = "Карлин",
            bossName = "Фускоус Колосс",
            bossTitle = "Титанический голем крепости",
            maxHp = 3800,
            hpBars = 4,
            attackDamage = 48,
            attackIntervalMs = 2050L,
            parryWindowMs = 640L,
            colReward = 1480L,
            xpReward = 490L,
            bossArtRes = R.drawable.img_boss_kobold_1797889015301,
            bossTint = Color(0xFF2EE68B),
            auraColor = Color(0xFF2EE68B)
        ),
        FloorDef(
            number = 6,
            title = "Хрустальная долина",
            bossName = "Кавира Страж Сферы",
            bossTitle = "Повелитель призм",
            maxHp = 4800,
            hpBars = 5,
            attackDamage = 58,
            attackIntervalMs = 1950L,
            parryWindowMs = 620L,
            colReward = 1900L,
            xpReward = 620L,
            bossArtRes = R.drawable.img_boss_gleam_1797889015606,
            bossTint = Color(0xFF29E3FF),
            auraColor = Color(0xFF29E3FF)
        ),
        FloorDef(
            number = 7,
            title = "Пик льда",
            bossName = "Сигрид Ледяная Валькирия",
            bossTitle = "Вечный холод седьмого неба",
            maxHp = 6000,
            hpBars = 5,
            attackDamage = 68,
            attackIntervalMs = 1850L,
            parryWindowMs = 600L,
            colReward = 2400L,
            xpReward = 780L,
            bossArtRes = R.drawable.img_boss_kobold_1797889015301,
            bossTint = Color(0xFF67E8F9),
            auraColor = Color(0xFF38BDF8)
        ),
        FloorDef(
            number = 8,
            title = "Пепельный предел",
            bossName = "Миртаз Огненный Тиран",
            bossTitle = "Владыка расплавленной стали",
            maxHp = 7500,
            hpBars = 5,
            attackDamage = 80,
            attackIntervalMs = 1780L,
            parryWindowMs = 580L,
            colReward = 3000L,
            xpReward = 960L,
            bossArtRes = R.drawable.img_boss_gleam_1797889015606,
            bossTint = Color(0xFFFF5A36),
            auraColor = Color(0xFFFF6B4A)
        ),
        FloorDef(
            number = 9,
            title = "Башня затмения",
            bossName = "Эклипс Тёмный Мечник",
            bossTitle = "Фантом чёрного клинка",
            maxHp = 9200,
            hpBars = 6,
            attackDamage = 94,
            attackIntervalMs = 1700L,
            parryWindowMs = 560L,
            colReward = 3800L,
            xpReward = 1200L,
            bossArtRes = R.drawable.img_boss_kobold_1797889015301,
            bossTint = Color(0xFFA78BFA),
            auraColor = Color(0xFFA78BFA)
        ),
        FloorDef(
            number = 10,
            title = "Зал Глим-Айз",
            bossName = "Лазурный Жнец",
            bossTitle = "Легендарный демон кристалла",
            maxHp = 11500,
            hpBars = 6,
            attackDamage = 112,
            attackIntervalMs = 1600L,
            parryWindowMs = 540L,
            colReward = 5500L,
            xpReward = 1800L,
            bossArtRes = R.drawable.img_boss_gleam_1797889015606,
            bossTint = Color.Unspecified,
            auraColor = Color(0xFF29E3FF)
        )
    )

    val swordSkills: List<SwordSkillDef> = listOf(
        SwordSkillDef(
            id = "slant",
            name = "Скоростной разрез",
            spCost = 20,
            cooldownMs = 2800L,
            hitCount = 1,
            damageMultiplier = 2.1f,
            accentColor = Color(0xFF29E3FF),
            shortLabel = "Разрез"
        ),
        SwordSkillDef(
            id = "starburst",
            name = "Звёздный поток",
            spCost = 45,
            cooldownMs = 6500L,
            hitCount = 5,
            damageMultiplier = 0.85f,
            accentColor = Color(0xFFA78BFA),
            shortLabel = "Поток"
        ),
        SwordSkillDef(
            id = "vorpal",
            name = "Взрывной удар",
            spCost = 35,
            cooldownMs = 5000L,
            hitCount = 1,
            damageMultiplier = 3.4f,
            accentColor = Color(0xFFF5C451),
            shortLabel = "Взрыв"
        )
    )

    fun weaponById(id: String): WeaponDef =
        weapons.firstOrNull { it.id == id } ?: weapons.first()

    fun floorByNumber(number: Int): FloorDef =
        floors.firstOrNull { it.number == number } ?: floors.first()

    fun upgradeCostCol(currentLevel: Long): Long =
        120L + currentLevel * 115L

    fun xpForNextLevel(level: Long): Long =
        180L + (level - 1L) * 140L

    fun computePlayerMaxHp(level: Long): Int =
        120 + (level.toInt() - 1) * 28

    fun computePlayerAttack(level: Long, weaponId: String, weaponLevel: Long): Int {
        val weapon = weaponById(weaponId)
        val levelBonus = (level.toInt() - 1) * 8
        val forgeBonus = (weaponLevel.toInt() - 1) * (6 + weapon.baseAtk / 14)
        return weapon.baseAtk + levelBonus + forgeBonus
    }

    fun computeCritChancePercent(weaponId: String, weaponLevel: Long): Int {
        val weapon = weaponById(weaponId)
        return (weapon.critBonusPercent + (weaponLevel.toInt() - 1) / 2).coerceAtMost(60)
    }

    fun computePowerScore(profile: PlayerProfile): Int {
        val atk = computePlayerAttack(profile.level, profile.equippedWeaponId, profile.weaponLevel)
        val hp = computePlayerMaxHp(profile.level)
        val crit = computeCritChancePercent(profile.equippedWeaponId, profile.weaponLevel)
        return atk * 10 + hp + crit * 12
    }

    fun computeRank(
        victory: Boolean,
        hpRatio: Float,
        parries: Int,
        durationSeconds: Int
    ): BattleRank {
        if (!victory) return BattleRank.C
        var pts = 0
        if (hpRatio >= 0.7f) pts += 2 else if (hpRatio >= 0.4f) pts += 1
        if (parries >= 3) pts += 2 else if (parries >= 1) pts += 1
        if (durationSeconds <= 45) pts += 2 else if (durationSeconds <= 80) pts += 1
        return when {
            pts >= 5 -> BattleRank.S
            pts >= 3 -> BattleRank.A
            pts >= 2 -> BattleRank.B
            else -> BattleRank.C
        }
    }
}
