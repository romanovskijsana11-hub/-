package com.example.game

import androidx.compose.ui.graphics.Color

enum class WeaponClass(
    val displayName: String,
    val shortName: String,
    val rangeTiles: Float,
    val arcDegrees: Float,
    val attackIntervalMs: Long,
    val damageFactor: Float,
    val critBonus: Int,
    val allowsShield: Boolean,
    val accentColor: Color
) {
    SWORD("Меч", "Меч", 1.75f, 110f, 380L, 1.0f, 5, true, Color(0xFF29E3FF)),
    DAGGER("Кинжал", "Кинж.", 1.25f, 80f, 220L, 0.72f, 18, true, Color(0xFF2EE68B)),
    KATANA("Катана", "Катана", 2.0f, 130f, 340L, 1.15f, 15, false, Color(0xFFFF4D6D)),
    SPEAR("Копьё", "Копьё", 2.75f, 55f, 430L, 1.08f, 8, true, Color(0xFFF5C451)),
    RAPIER("Рапира", "Рапира", 2.15f, 48f, 260L, 0.85f, 20, false, Color(0xFF60A5FA)),
    GREATSWORD("Двуручный меч", "Двуруч.", 2.35f, 155f, 620L, 1.78f, 10, false, Color(0xFFA78BFA))
}

enum class GearSlot(val displayName: String) {
    WEAPON("Оружие"),
    SHIELD("Щит"),
    ARMOR("Броня"),
    HELMET("Шлем")
}

enum class ResourceId(
    val key: String,
    val displayName: String,
    val color: Color,
    val mineTimeMs: Long = 1600L,
    val minerXp: Int = 12,
    val tier: Int = 1
) {
    WOOD("wood", "Древесина", Color(0xFF9E6B43), 1200L, 8, 1),
    COAL("coal", "Уголь", Color(0xFF475569), 1300L, 10, 1),
    COPPER_ORE("copper_ore", "Медная руда", Color(0xFFE07A3C), 1500L, 14, 1),
    IRON_ORE("iron_ore", "Железная руда", Color(0xFF94A3B8), 1850L, 20, 2),
    SILVER_ORE("silver_ore", "Серебряная руда", Color(0xFFE2E8F0), 2200L, 28, 3),
    GOLD_ORE("gold_ore", "Золотая руда", Color(0xFFF5C451), 2550L, 38, 4),
    MITHRIL_ORE("mithril_ore", "Мифрил", Color(0xFF38BDF8), 2900L, 52, 5),
    OBSIDIAN("obsidian", "Тёмный обсидиан", Color(0xFF6D28D9), 3300L, 68, 6),
    STAR_CRYSTAL("star_crystal", "Звёздный кристалл", Color(0xFF29E3FF), 3700L, 90, 7),
    LEATHER("leather", "Крепкая кожа", Color(0xFFB47B48), 1000L, 0, 1),
    SLIME_GEL("slime_gel", "Ядро слизня", Color(0xFF2EE68B), 1000L, 0, 1),
    WOLF_FANG("wolf_fang", "Клык волка", Color(0xFFCBD5E1), 1000L, 0, 2),
    CRYSTAL_SHARD("crystal_shard", "Осколок кристалла", Color(0xFF67E8F9), 1000L, 0, 3),
    BOSS_CORE("boss_core", "Сердце босса", Color(0xFFFF3B5C), 1000L, 0, 5);

    companion object {
        fun byKey(key: String): ResourceId? = entries.firstOrNull { it.key == key }
    }
}

enum class ZoneType { TOWN, FIELD, MINE, DUNGEON }

enum class ZoneId(
    val id: String,
    val displayName: String,
    val shortName: String,
    val type: ZoneType,
    val recLevel: Int,
    val dungeonFloor: Int = 0,
    val accentColor: Color
) {
    TOLBANA("tolbana", "Тольбана (Город)", "Город", ZoneType.TOWN, 1, 0, Color(0xFF2EE68B)),
    EMERALD_FIELDS("emerald_fields", "Изумрудные поля", "Поля", ZoneType.FIELD, 1, 0, Color(0xFF4ADE80)),
    DARK_FOREST("dark_forest", "Тёмный лес", "Лес", ZoneType.FIELD, 4, 0, Color(0xFF34D399)),
    ABANDONED_GORGE("abandoned_gorge", "Заброшенное ущелье", "Ущелье", ZoneType.FIELD, 7, 0, Color(0xFFF59E0B)),
    COPPER_MINE("copper_mine", "Медная шахта", "Шахта 1", ZoneType.MINE, 1, 0, Color(0xFFE07A3C)),
    CRYSTAL_MINE("crystal_mine", "Кристальная шахта", "Шахта 2", ZoneType.MINE, 5, 0, Color(0xFF29E3FF)),
    DUNGEON_F1("dungeon_f1", "Данж · Этаж 1 (Кобольды)", "Данж 1", ZoneType.DUNGEON, 3, 1, Color(0xFFFF6B4A)),
    DUNGEON_F2("dungeon_f2", "Данж · Этаж 2 (Руины)", "Данж 2", ZoneType.DUNGEON, 7, 2, Color(0xFFA78BFA)),
    DUNGEON_F3("dungeon_f3", "Данж · Этаж 3 (Глим-Айз)", "Данж 3", ZoneType.DUNGEON, 11, 3, Color(0xFFFF3B5C));

    companion object {
        fun byId(id: String): ZoneId = entries.firstOrNull { it.id == id } ?: TOLBANA
    }
}

enum class FacingDir(val dx: Float, val dy: Float) {
    DOWN(0f, 1f),
    UP(0f, -1f),
    LEFT(-1f, 0f),
    RIGHT(1f, 0f)
}

enum class MobKind(
    val displayName: String,
    val baseHp: Int,
    val baseAtk: Int,
    val speed: Float,
    val xpReward: Int,
    val colReward: Int,
    val radius: Float,
    val bodyColor: Color,
    val accentColor: Color,
    val isBoss: Boolean = false
) {
    SLIME("Слизень", 62, 7, 1.55f, 22, 16, 0.42f, Color(0xFF2EE68B), Color(0xFFA7F3D0)),
    BOAR("Дикий кабан", 98, 11, 2.05f, 34, 24, 0.48f, Color(0xFF8B5A3C), Color(0xFFE5C7A3)),
    GOBLIN("Гоблин-разведчик", 145, 16, 2.25f, 48, 36, 0.44f, Color(0xFF4D7C0F), Color(0xFFBEF264)),
    WOLF("Лесной волк", 195, 22, 2.85f, 66, 48, 0.48f, Color(0xFF64748B), Color(0xFF29E3FF)),
    BERSERKER("Гоблин-берсерк", 280, 30, 2.45f, 92, 68, 0.52f, Color(0xFF3F6212), Color(0xFFFF6B4A)),
    STONE_GOLEM("Рудный голем", 340, 28, 1.35f, 105, 80, 0.58f, Color(0xFF6B7280), Color(0xFFF5C451)),
    CRYSTAL_GOLEM("Кристальный страж", 520, 42, 1.55f, 165, 130, 0.62f, Color(0xFF0E7490), Color(0xFF67E8F9)),
    BOSS_KOBOLD("Ильфанг Лорд Кобольдов", 1250, 42, 2.15f, 420, 420, 0.92f, Color(0xFFB91C1C), Color(0xFFF5C451), isBoss = true),
    BOSS_NERIUS("Нериус Страж Лабиринта", 2400, 62, 2.45f, 720, 720, 0.96f, Color(0xFF581C87), Color(0xFFFF3B5C), isBoss = true),
    BOSS_GLEAM("Лазурный Жнец Глим-Айз", 4200, 86, 2.65f, 1250, 1200, 1.12f, Color(0xFF1D4ED8), Color(0xFF29E3FF), isBoss = true)
}

enum class TileKind(val walkable: Boolean) {
    GRASS(true),
    FLOWERS(true),
    DIRT(true),
    COBBLE(true),
    WOOD_FLOOR(true),
    TREE(false),
    WATER(false),
    STONE_WALL(false),
    MINE_FLOOR(true),
    MINE_WALL(false),
    DUNGEON_FLOOR(true),
    DUNGEON_WALL(false),
    TORCH(true),
    ANVIL(false),
    FOUNTAIN(false)
}
