package com.example.game

import kotlin.random.Random

data class PortalDef(
    val x: Int,
    val y: Int,
    val targetZone: ZoneId,
    val targetX: Float,
    val targetY: Float,
    val label: String
)

data class OreSpawnDef(
    val x: Int,
    val y: Int,
    val resource: ResourceId
)

data class MobSpawnDef(
    val x: Float,
    val y: Float,
    val kind: MobKind,
    val level: Int
)

data class NpcDef(
    val x: Float,
    val y: Float,
    val name: String,
    val role: String, // "FORGE", "HEAL", "STYLE", "MAP"
    val cloakHex: String
)

data class ZoneMapData(
    val zone: ZoneId,
    val width: Int,
    val height: Int,
    val tiles: Array<Array<TileKind>>,
    val spawnX: Float,
    val spawnY: Float,
    val portals: List<PortalDef>,
    val oreSpawns: List<OreSpawnDef>,
    val mobSpawns: List<MobSpawnDef>,
    val npcs: List<NpcDef>
)

object WorldMaps {

    private const val W = 28
    private const val H = 20

    private val cache = mutableMapOf<ZoneId, ZoneMapData>()

    fun get(zone: ZoneId): ZoneMapData = cache.getOrPut(zone) { buildZone(zone) }

    private fun fillGrid(kind: TileKind): Array<Array<TileKind>> =
        Array(H) { Array(W) { kind } }

    private fun border(grid: Array<Array<TileKind>>, wall: TileKind) {
        for (x in 0 until W) {
            grid[0][x] = wall
            grid[H - 1][x] = wall
        }
        for (y in 0 until H) {
            grid[y][0] = wall
            grid[y][W - 1] = wall
        }
    }

    private fun rect(grid: Array<Array<TileKind>>, x1: Int, y1: Int, x2: Int, y2: Int, kind: TileKind) {
        for (y in y1.coerceAtLeast(0)..y2.coerceAtMost(H - 1)) {
            for (x in x1.coerceAtLeast(0)..x2.coerceAtMost(W - 1)) {
                grid[y][x] = kind
            }
        }
    }

    private fun buildZone(zone: ZoneId): ZoneMapData = when (zone) {
        ZoneId.TOLBANA -> buildTolbana()
        ZoneId.EMERALD_FIELDS -> buildEmeraldFields()
        ZoneId.DARK_FOREST -> buildDarkForest()
        ZoneId.ABANDONED_GORGE -> buildAbandonedGorge()
        ZoneId.COPPER_MINE -> buildCopperMine()
        ZoneId.CRYSTAL_MINE -> buildCrystalMine()
        ZoneId.DUNGEON_F1 -> buildDungeon(zone, MobKind.BOSS_KOBOLD, MobKind.GOBLIN, MobKind.BERSERKER, 3)
        ZoneId.DUNGEON_F2 -> buildDungeon(zone, MobKind.BOSS_NERIUS, MobKind.WOLF, MobKind.STONE_GOLEM, 7)
        ZoneId.DUNGEON_F3 -> buildDungeon(zone, MobKind.BOSS_GLEAM, MobKind.CRYSTAL_GOLEM, MobKind.BERSERKER, 11)
    }

    private fun buildTolbana(): ZoneMapData {
        val g = fillGrid(TileKind.GRASS)
        border(g, TileKind.STONE_WALL)
        // Central cobblestone plaza
        rect(g, 6, 4, 21, 15, TileKind.COBBLE)
        // Roads to exits
        rect(g, 13, 1, 14, 18, TileKind.DIRT)
        rect(g, 1, 9, 26, 10, TileKind.DIRT)
        // Healing Fountain in center
        g[9][13] = TileKind.FOUNTAIN
        g[9][14] = TileKind.FOUNTAIN
        // Forge corner (top-left)
        rect(g, 5, 4, 9, 7, TileKind.WOOD_FLOOR)
        g[5][7] = TileKind.ANVIL
        g[5][6] = TileKind.TORCH
        // Decorative trees & flowers
        listOf(2 to 2, 3 to 2, 24 to 2, 25 to 3, 2 to 16, 4 to 17, 23 to 16, 25 to 15).forEach { (x, y) ->
            g[y][x] = TileKind.TREE
        }
        listOf(10 to 3, 17 to 3, 10 to 16, 18 to 16, 5 to 13, 22 to 12).forEach { (x, y) ->
            g[y][x] = TileKind.FLOWERS
        }
        // Small training wood & copper near town gate
        val ores = listOf(
            OreSpawnDef(3, 13, ResourceId.WOOD),
            OreSpawnDef(24, 13, ResourceId.WOOD)
        )
        val portals = listOf(
            PortalDef(26, 9, ZoneId.EMERALD_FIELDS, 2.5f, 9.5f, "Поля"),
            PortalDef(26, 10, ZoneId.EMERALD_FIELDS, 2.5f, 10.5f, "Поля"),
            PortalDef(13, 1, ZoneId.COPPER_MINE, 13.5f, 17.0f, "Медная шахта"),
            PortalDef(14, 1, ZoneId.COPPER_MINE, 14.5f, 17.0f, "Медная шахта"),
            PortalDef(13, 18, ZoneId.DUNGEON_F1, 13.5f, 2.8f, "Данж 1 эт."),
            PortalDef(14, 18, ZoneId.DUNGEON_F1, 14.5f, 2.8f, "Данж 1 эт."),
            PortalDef(1, 9, ZoneId.DARK_FOREST, 25.0f, 9.5f, "Тёмный лес")
        )
        val npcs = listOf(
            NpcDef(7.5f, 6.4f, "Лизбет (Кузнец)", "FORGE", "#DC2626"),
            NpcDef(13.5f, 11.2f, "Фонтан жизни", "HEAL", "#2EE68B"),
            NpcDef(19.0f, 6.5f, "Зеркало стиля", "STYLE", "#29E3FF"),
            NpcDef(19.0f, 13.0f, "Портал карты", "MAP", "#A78BFA")
        )
        return ZoneMapData(ZoneId.TOLBANA, W, H, g, 13.5f, 12.6f, portals, ores, emptyList(), npcs)
    }

    private fun buildEmeraldFields(): ZoneMapData {
        val g = fillGrid(TileKind.GRASS)
        border(g, TileKind.TREE)
        val rng = Random(101)
        for (y in 2 until H - 2) {
            for (x in 2 until W - 2) {
                val r = rng.nextInt(100)
                if (r < 12) g[y][x] = TileKind.FLOWERS
                else if (r in 12..17 && !(y in 8..11)) g[y][x] = TileKind.TREE
            }
        }
        rect(g, 1, 9, 26, 10, TileKind.DIRT)
        rect(g, 13, 1, 14, 18, TileKind.DIRT)
        rect(g, 19, 3, 23, 6, TileKind.WATER)

        val ores = listOf(
            OreSpawnDef(5, 4, ResourceId.WOOD),
            OreSpawnDef(8, 15, ResourceId.WOOD),
            OreSpawnDef(24, 14, ResourceId.COPPER_ORE),
            OreSpawnDef(16, 4, ResourceId.COAL),
            OreSpawnDef(21, 16, ResourceId.WOOD)
        )
        val mobs = listOf(
            MobSpawnDef(8f, 6f, MobKind.SLIME, 1),
            MobSpawnDef(11f, 14f, MobKind.SLIME, 1),
            MobSpawnDef(17f, 12f, MobKind.BOAR, 2),
            MobSpawnDef(21f, 9f, MobKind.BOAR, 2),
            MobSpawnDef(15f, 6f, MobKind.GOBLIN, 3),
            MobSpawnDef(23f, 15f, MobKind.SLIME, 2)
        )
        val portals = listOf(
            PortalDef(1, 9, ZoneId.TOLBANA, 24.5f, 9.5f, "Тольбана"),
            PortalDef(1, 10, ZoneId.TOLBANA, 24.5f, 10.5f, "Тольбана"),
            PortalDef(26, 9, ZoneId.ABANDONED_GORGE, 2.5f, 9.5f, "Ущелье"),
            PortalDef(13, 18, ZoneId.DARK_FOREST, 13.5f, 2.5f, "Тёмный лес")
        )
        return ZoneMapData(ZoneId.EMERALD_FIELDS, W, H, g, 3.0f, 9.5f, portals, ores, mobs, emptyList())
    }

    private fun buildDarkForest(): ZoneMapData {
        val g = fillGrid(TileKind.GRASS)
        border(g, TileKind.TREE)
        val rng = Random(202)
        for (y in 2 until H - 2) {
            for (x in 2 until W - 2) {
                val r = rng.nextInt(100)
                if (r < 18 && !(y in 8..11) && !(x in 12..15)) g[y][x] = TileKind.TREE
                else if (r in 18..24) g[y][x] = TileKind.DIRT
            }
        }
        rect(g, 13, 1, 14, 18, TileKind.DIRT)
        rect(g, 1, 9, 26, 10, TileKind.DIRT)
        g[9][13] = TileKind.TORCH
        g[10][14] = TileKind.TORCH

        val ores = listOf(
            OreSpawnDef(4, 4, ResourceId.WOOD),
            OreSpawnDef(23, 5, ResourceId.IRON_ORE),
            OreSpawnDef(5, 15, ResourceId.COAL),
            OreSpawnDef(22, 15, ResourceId.SILVER_ORE)
        )
        val mobs = listOf(
            MobSpawnDef(7f, 6f, MobKind.WOLF, 4),
            MobSpawnDef(19f, 5f, MobKind.WOLF, 5),
            MobSpawnDef(8f, 14f, MobKind.GOBLIN, 4),
            MobSpawnDef(18f, 14f, MobKind.BERSERKER, 6),
            MobSpawnDef(11f, 8f, MobKind.WOLF, 5),
            MobSpawnDef(22f, 12f, MobKind.BERSERKER, 6)
        )
        val portals = listOf(
            PortalDef(26, 9, ZoneId.TOLBANA, 2.5f, 9.5f, "Тольбана"),
            PortalDef(13, 1, ZoneId.EMERALD_FIELDS, 13.5f, 16.5f, "Поля"),
            PortalDef(13, 18, ZoneId.CRYSTAL_MINE, 13.5f, 2.5f, "Крист. шахта")
        )
        return ZoneMapData(ZoneId.DARK_FOREST, W, H, g, 24.5f, 9.5f, portals, ores, mobs, emptyList())
    }

    private fun buildAbandonedGorge(): ZoneMapData {
        val g = fillGrid(TileKind.DIRT)
        border(g, TileKind.STONE_WALL)
        val rng = Random(303)
        for (y in 2 until H - 2) {
            for (x in 2 until W - 2) {
                if (rng.nextInt(100) < 12 && !(y in 8..11) && !(x in 12..15)) {
                    g[y][x] = TileKind.STONE_WALL
                }
            }
        }
        rect(g, 1, 9, 26, 10, TileKind.COBBLE)
        rect(g, 13, 1, 14, 18, TileKind.COBBLE)

        val ores = listOf(
            OreSpawnDef(4, 3, ResourceId.IRON_ORE),
            OreSpawnDef(23, 3, ResourceId.SILVER_ORE),
            OreSpawnDef(6, 16, ResourceId.GOLD_ORE),
            OreSpawnDef(21, 16, ResourceId.OBSIDIAN),
            OreSpawnDef(10, 4, ResourceId.COAL)
        )
        val mobs = listOf(
            MobSpawnDef(7f, 6f, MobKind.STONE_GOLEM, 7),
            MobSpawnDef(19f, 6f, MobKind.BERSERKER, 8),
            MobSpawnDef(8f, 14f, MobKind.STONE_GOLEM, 8),
            MobSpawnDef(20f, 14f, MobKind.CRYSTAL_GOLEM, 9),
            MobSpawnDef(16f, 12f, MobKind.WOLF, 7)
        )
        val portals = listOf(
            PortalDef(1, 9, ZoneId.EMERALD_FIELDS, 24.5f, 9.5f, "Поля"),
            PortalDef(13, 1, ZoneId.CRYSTAL_MINE, 13.5f, 17.0f, "Крист. шахта"),
            PortalDef(26, 9, ZoneId.DUNGEON_F2, 2.5f, 9.5f, "Данж 2 эт.")
        )
        return ZoneMapData(ZoneId.ABANDONED_GORGE, W, H, g, 2.8f, 9.5f, portals, ores, mobs, emptyList())
    }

    private fun buildCopperMine(): ZoneMapData {
        val g = fillGrid(TileKind.MINE_FLOOR)
        border(g, TileKind.MINE_WALL)
        rect(g, 6, 4, 9, 6, TileKind.MINE_WALL)
        rect(g, 18, 4, 21, 6, TileKind.MINE_WALL)
        rect(g, 6, 13, 9, 15, TileKind.MINE_WALL)
        rect(g, 18, 13, 21, 15, TileKind.MINE_WALL)
        listOf(10 to 7, 17 to 7, 10 to 12, 17 to 12, 13 to 15).forEach { (x, y) ->
            g[y][x] = TileKind.TORCH
        }
        val ores = listOf(
            OreSpawnDef(3, 3, ResourceId.COPPER_ORE),
            OreSpawnDef(4, 5, ResourceId.COPPER_ORE),
            OreSpawnDef(3, 9, ResourceId.COAL),
            OreSpawnDef(4, 11, ResourceId.COAL),
            OreSpawnDef(3, 16, ResourceId.COPPER_ORE),
            OreSpawnDef(13, 3, ResourceId.IRON_ORE),
            OreSpawnDef(15, 3, ResourceId.IRON_ORE),
            OreSpawnDef(23, 3, ResourceId.IRON_ORE),
            OreSpawnDef(24, 6, ResourceId.COPPER_ORE),
            OreSpawnDef(24, 10, ResourceId.COAL),
            OreSpawnDef(24, 15, ResourceId.IRON_ORE),
            OreSpawnDef(12, 9, ResourceId.COPPER_ORE),
            OreSpawnDef(16, 9, ResourceId.IRON_ORE)
        )
        val mobs = listOf(
            MobSpawnDef(11f, 5f, MobKind.SLIME, 2),
            MobSpawnDef(16f, 14f, MobKind.SLIME, 2),
            MobSpawnDef(20f, 10f, MobKind.GOBLIN, 3)
        )
        val portals = listOf(
            PortalDef(13, 18, ZoneId.TOLBANA, 13.5f, 2.8f, "Тольбана"),
            PortalDef(14, 18, ZoneId.TOLBANA, 14.5f, 2.8f, "Тольбана"),
            PortalDef(13, 1, ZoneId.CRYSTAL_MINE, 13.5f, 16.5f, "Крист. шахта")
        )
        return ZoneMapData(ZoneId.COPPER_MINE, W, H, g, 13.5f, 16.5f, portals, ores, mobs, emptyList())
    }

    private fun buildCrystalMine(): ZoneMapData {
        val g = fillGrid(TileKind.MINE_FLOOR)
        border(g, TileKind.MINE_WALL)
        rect(g, 8, 5, 10, 7, TileKind.MINE_WALL)
        rect(g, 17, 5, 19, 7, TileKind.MINE_WALL)
        rect(g, 11, 12, 16, 13, TileKind.MINE_WALL)
        listOf(7 to 9, 20 to 9, 13 to 4, 5 to 15, 22 to 15).forEach { (x, y) ->
            g[y][x] = TileKind.TORCH
        }
        val ores = listOf(
            OreSpawnDef(3, 3, ResourceId.SILVER_ORE),
            OreSpawnDef(5, 3, ResourceId.GOLD_ORE),
            OreSpawnDef(3, 7, ResourceId.SILVER_ORE),
            OreSpawnDef(3, 12, ResourceId.MITHRIL_ORE),
            OreSpawnDef(4, 16, ResourceId.OBSIDIAN),
            OreSpawnDef(12, 3, ResourceId.STAR_CRYSTAL),
            OreSpawnDef(15, 3, ResourceId.STAR_CRYSTAL),
            OreSpawnDef(23, 3, ResourceId.GOLD_ORE),
            OreSpawnDef(24, 7, ResourceId.MITHRIL_ORE),
            OreSpawnDef(24, 11, ResourceId.OBSIDIAN),
            OreSpawnDef(23, 16, ResourceId.STAR_CRYSTAL),
            OreSpawnDef(13, 9, ResourceId.MITHRIL_ORE),
            OreSpawnDef(14, 9, ResourceId.GOLD_ORE)
        )
        val mobs = listOf(
            MobSpawnDef(6f, 11f, MobKind.STONE_GOLEM, 6),
            MobSpawnDef(21f, 11f, MobKind.CRYSTAL_GOLEM, 8),
            MobSpawnDef(13f, 6f, MobKind.CRYSTAL_GOLEM, 8)
        )
        val portals = listOf(
            PortalDef(13, 18, ZoneId.COPPER_MINE, 13.5f, 2.8f, "Медная шахта"),
            PortalDef(14, 18, ZoneId.COPPER_MINE, 14.5f, 2.8f, "Медная шахта"),
            PortalDef(13, 1, ZoneId.ABANDONED_GORGE, 13.5f, 16.5f, "Ущелье")
        )
        return ZoneMapData(ZoneId.CRYSTAL_MINE, W, H, g, 13.5f, 16.5f, portals, ores, mobs, emptyList())
    }

    private fun buildDungeon(
        zone: ZoneId,
        bossKind: MobKind,
        guard1: MobKind,
        guard2: MobKind,
        floorLevel: Int
    ): ZoneMapData {
        val g = fillGrid(TileKind.DUNGEON_FLOOR)
        border(g, TileKind.DUNGEON_WALL)
        // Pillars framing the boss chamber
        listOf(7 to 6, 20 to 6, 7 to 13, 20 to 13).forEach { (x, y) ->
            g[y][x] = TileKind.DUNGEON_WALL
            g[y + 1][x] = TileKind.TORCH
        }
        rect(g, 11, 2, 16, 17, TileKind.COBBLE)
        listOf(10 to 4, 17 to 4, 10 to 15, 17 to 15).forEach { (x, y) -> g[y][x] = TileKind.TORCH }

        val ores = listOf(
            OreSpawnDef(3, 10, if (floorLevel >= 7) ResourceId.OBSIDIAN else ResourceId.SILVER_ORE),
            OreSpawnDef(24, 10, if (floorLevel >= 7) ResourceId.STAR_CRYSTAL else ResourceId.GOLD_ORE)
        )
        val mobs = listOf(
            MobSpawnDef(9f, 5f, guard1, floorLevel),
            MobSpawnDef(18f, 5f, guard1, floorLevel),
            MobSpawnDef(9f, 14f, guard2, floorLevel + 1),
            MobSpawnDef(18f, 14f, guard2, floorLevel + 1),
            MobSpawnDef(13.5f, 10.0f, bossKind, floorLevel + 2)
        )
        val portals = mutableListOf(
            PortalDef(13, 1, ZoneId.TOLBANA, 13.5f, 16.5f, "В город"),
            PortalDef(14, 1, ZoneId.TOLBANA, 14.5f, 16.5f, "В город")
        )
        when (zone) {
            ZoneId.DUNGEON_F1 -> portals.add(PortalDef(13, 18, ZoneId.DUNGEON_F2, 13.5f, 2.8f, "Этаж 2"))
            ZoneId.DUNGEON_F2 -> portals.add(PortalDef(13, 18, ZoneId.DUNGEON_F3, 13.5f, 2.8f, "Этаж 3"))
            else -> Unit
        }
        return ZoneMapData(zone, W, H, g, 13.5f, 2.8f, portals, ores, mobs, emptyList())
    }
}
