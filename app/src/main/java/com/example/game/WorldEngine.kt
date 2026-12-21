package com.example.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

class OreNodeEntity(
    val id: Int,
    val x: Int,
    val y: Int,
    val resource: ResourceId,
    var depleted: Boolean = false,
    var respawnTimerMs: Long = 0L
)

class MobEntity(
    val id: Int,
    val kind: MobKind,
    val level: Int,
    val spawnX: Float,
    val spawnY: Float,
    var x: Float,
    var y: Float,
    var hp: Int,
    val maxHp: Int,
    var facing: FacingDir = FacingDir.DOWN,
    var atkCooldownMs: Long = 900L,
    var telegraphMs: Long = 0L,
    var hurtFlashMs: Long = 0L,
    var knockVx: Float = 0f,
    var knockVy: Float = 0f,
    var dead: Boolean = false,
    var respawnMs: Long = 0L,
    var animTime: Float = 0f
)

data class SlashArcVfx(
    val x: Float,
    val y: Float,
    val angleRad: Float,
    val rangeTiles: Float,
    val arcDeg: Float,
    val color: Color,
    var lifeMs: Long,
    val maxLifeMs: Long,
    val isThrust: Boolean = false
)

data class FloatingLabel(
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    var lifeMs: Long,
    val maxLifeMs: Long = 900L,
    val big: Boolean = false
)

data class PixelParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    var lifeMs: Long,
    val maxLifeMs: Long,
    val size: Float = 0.12f
)

class WorldEngine(
    initialSave: HeroSave,
    private val onHeroMutated: (HeroSave) -> Unit
) {
    var save by mutableStateOf(initialSave)
        private set

    var currentZone by mutableStateOf(ZoneMapDataPlaceholder.load(initialSave.currentZoneId))
        private set

    // Player live physics & combat state
    var playerX by mutableFloatStateOf(currentZone.spawnX)
    var playerY by mutableFloatStateOf(currentZone.spawnY)
    var facing by mutableStateOf(FacingDir.DOWN)
    var aimAngleRad by mutableFloatStateOf((Math.PI / 2).toFloat())
    var walkAnim by mutableFloatStateOf(0f)
    var isMoving by mutableStateOf(false)

    var playerHp by mutableIntStateOf(GameDatabase.computeMaxHp(initialSave))
    var playerSp by mutableIntStateOf(100)
    val playerMaxSp = 100
    var dashCooldownMs by mutableLongStateOf(0L)
    var invulnMs by mutableLongStateOf(0L)
    var attackCooldownMs by mutableLongStateOf(0L)
    var swingVisualMs by mutableLongStateOf(0L)
    var pickaxeSwingMs by mutableLongStateOf(0L)
    var skillCooldowns by mutableStateOf<Map<String, Long>>(emptyMap())

    // Mining state
    var activeMiningNodeId by mutableIntStateOf(-1)
    var miningProgressMs by mutableLongStateOf(0L)
    var miningRequiredMs by mutableLongStateOf(1500L)

    // Contextual interactables
    var nearbyOre by mutableStateOf<OreNodeEntity?>(null)
    var nearbyPortal by mutableStateOf<PortalDef?>(null)
    var nearbyNpc by mutableStateOf<NpcDef?>(null)
    var portalCooldownMs by mutableLongStateOf(0L)

    // Dynamic world entities
    val ores = mutableStateListOf<OreNodeEntity>()
    val mobs = mutableStateListOf<MobEntity>()
    val slashes = mutableStateListOf<SlashArcVfx>()
    val labels = mutableStateListOf<FloatingLabel>()
    val particles = mutableStateListOf<PixelParticle>()

    // Input vector from virtual joystick / keyboard
    var inputX by mutableFloatStateOf(0f)
    var inputY by mutableFloatStateOf(0f)
    var worldTime by mutableFloatStateOf(0f)
    var bossBanner by mutableStateOf<MobEntity?>(null)
    var deathMessageMs by mutableLongStateOf(0L)

    private var saveDirty = false
    private var saveTimerMs = 0L

    init {
        loadZone(ZoneId.byId(initialSave.currentZoneId), currentZone.spawnX, currentZone.spawnY, announce = false)
    }

    fun syncExternalSave(newSave: HeroSave) {
        save = newSave
        val maxHp = GameDatabase.computeMaxHp(newSave)
        if (playerHp > maxHp) playerHp = maxHp
    }

    fun applySaveMutation(mutate: (HeroSave) -> HeroSave, immediateSave: Boolean = true) {
        save = mutate(save)
        val maxHp = GameDatabase.computeMaxHp(save)
        if (playerHp > maxHp) playerHp = maxHp
        if (immediateSave) {
            saveDirty = false
            saveTimerMs = 0L
            onHeroMutated(save)
        } else {
            saveDirty = true
        }
    }

    fun fullHeal() {
        playerHp = GameDatabase.computeMaxHp(save)
        playerSp = playerMaxSp
        addLabel("ПОЛНОЕ ИСЦЕЛЕНИЕ", playerX, playerY - 0.8f, Color(0xFF2EE68B), big = true)
        burstParticles(playerX, playerY, Color(0xFF2EE68B), 14)
    }

    fun useCrystal() {
        if (save.crystals <= 0L) {
            addLabel("НЕТ КРИСТАЛЛОВ", playerX, playerY - 0.7f, Color(0xFFFF3B5C))
            return
        }
        val maxHp = GameDatabase.computeMaxHp(save)
        if (playerHp >= maxHp) return
        val heal = (maxHp * 0.55f).roundToInt()
        playerHp = (playerHp + heal).coerceAtMost(maxHp)
        applySaveMutation({ it.copy(crystals = (it.crystals - 1L).coerceAtLeast(0L)) })
        addLabel("+$heal HP", playerX, playerY - 0.8f, Color(0xFF2EE68B), big = true)
        burstParticles(playerX, playerY, Color(0xFF2EE68B), 10)
    }

    fun loadZone(zone: ZoneId, spawnX: Float? = null, spawnY: Float? = null, announce: Boolean = true) {
        val data = WorldMaps.get(zone)
        currentZone = data
        playerX = spawnX ?: data.spawnX
        playerY = spawnY ?: data.spawnY
        portalCooldownMs = 1100L
        activeMiningNodeId = -1
        miningProgressMs = 0L
        slashes.clear()
        particles.clear()
        ores.clear()
        data.oreSpawns.forEachIndexed { i, sp ->
            ores.add(OreNodeEntity(i, sp.x, sp.y, sp.resource))
        }
        mobs.clear()
        data.mobSpawns.forEachIndexed { i, sp ->
            val scale = 1f + (sp.level - 1) * 0.16f
            val maxHp = (sp.kind.baseHp * scale).roundToInt()
            mobs.add(
                MobEntity(
                    id = i,
                    kind = sp.kind,
                    level = sp.level,
                    spawnX = sp.x,
                    spawnY = sp.y,
                    x = sp.x,
                    y = sp.y,
                    hp = maxHp,
                    maxHp = maxHp
                )
            )
        }
        bossBanner = mobs.firstOrNull { it.kind.isBoss }
        if (save.currentZoneId != zone.id) {
            applySaveMutation({ it.copy(currentZoneId = zone.id) }, immediateSave = false)
        }
        if (announce) {
            addLabel(zone.displayName.uppercase(), playerX, playerY - 1.1f, zone.accentColor, big = true)
        }
    }

    fun currentWeaponDef(): GearDef =
        GameDatabase.gearById(save.equippedWeaponId) ?: GameDatabase.allGear.first()

    fun currentWeaponClass(): WeaponClass =
        currentWeaponDef().weaponClass ?: WeaponClass.SWORD

    fun performPrimaryAction() {
        val ore = nearbyOre
        if (ore != null && !ore.depleted) {
            startOrPulseMining(ore)
            return
        }
        performBasicAttack()
    }

    fun startOrPulseMining(ore: OreNodeEntity) {
        if (ore.depleted) return
        val speedMult = GameDatabase.minerSpeedMultiplier(save.minerLevel)
        miningRequiredMs = (ore.resource.mineTimeMs * speedMult).toLong().coerceAtLeast(350L)
        if (activeMiningNodeId != ore.id) {
            activeMiningNodeId = ore.id
            miningProgressMs = 0L
        }
        // Tapping gives a snappy bonus chunk too!
        miningProgressMs += 260L
        pickaxeSwingMs = 260L
        burstParticles(ore.x + 0.5f, ore.y + 0.5f, ore.resource.color, 4)
        if (miningProgressMs >= miningRequiredMs) {
            completeMining(ore)
        }
    }

    private fun completeMining(ore: OreNodeEntity) {
        ore.depleted = true
        ore.respawnTimerMs = 14000L
        activeMiningNodeId = -1
        miningProgressMs = 0L

        val doubleChance = GameDatabase.minerDoubleDropChance(save.minerLevel)
        val isDouble = Random.nextInt(100) < doubleChance
        val qty = if (isDouble) 2 else 1

        var newMinerLv = save.minerLevel
        var newMinerXp = save.minerXp + ore.resource.minerXp
        var leveledUp = false
        while (newMinerLv < 100L && newMinerXp >= GameDatabase.minerXpForNextLevel(newMinerLv)) {
            newMinerXp -= GameDatabase.minerXpForNextLevel(newMinerLv)
            newMinerLv += 1L
            leveledUp = true
        }

        val resMap = save.resources.toMutableMap()
        resMap[ore.resource.key] = (resMap[ore.resource.key] ?: 0L) + qty.toLong()
        applySaveMutation(
            {
                it.copy(
                    resources = resMap,
                    minerLevel = newMinerLv,
                    minerXp = newMinerXp,
                    oresMined = it.oresMined + qty.toLong()
                )
            },
            immediateSave = false
        )

        val msg = if (isDouble) "x2! +$qty ${ore.resource.displayName}" else "+$qty ${ore.resource.displayName}"
        addLabel(msg, ore.x + 0.5f, ore.y + 0.1f, if (isDouble) Color(0xFFF5C451) else ore.resource.color, big = isDouble)
        if (leveledUp) {
            addLabel("ШАХТЁР УР. $newMinerLv!", playerX, playerY - 1.15f, Color(0xFFF5C451), big = true)
        }
        burstParticles(ore.x + 0.5f, ore.y + 0.5f, ore.resource.color, 12)
    }

    fun performBasicAttack() {
        if (attackCooldownMs > 0L) return
        val wClass = currentWeaponClass()
        val weapon = currentWeaponDef()
        attackCooldownMs = GameDatabase.computeAttackIntervalMs(save, wClass)
        swingVisualMs = 200L

        val isThrust = wClass == WeaponClass.SPEAR || wClass == WeaponClass.RAPIER || wClass == WeaponClass.DAGGER
        slashes.add(
            SlashArcVfx(
                x = playerX,
                y = playerY,
                angleRad = aimAngleRad,
                rangeTiles = wClass.rangeTiles,
                arcDeg = wClass.arcDegrees,
                color = weapon.glowColor,
                lifeMs = 190L,
                maxLifeMs = 190L,
                isThrust = isThrust
            )
        )
        executeHitCheck(
            range = wClass.rangeTiles,
            arcDeg = wClass.arcDegrees,
            mult = wClass.damageFactor,
            hitColor = weapon.glowColor
        )
    }

    fun performSkill(skill: ClassSkillDef) {
        val cd = skillCooldowns[skill.id] ?: 0L
        if (cd > 0L || playerSp < skill.spCost) return
        playerSp -= skill.spCost
        skillCooldowns = skillCooldowns.toMutableMap().apply { put(skill.id, skill.cooldownMs) }
        val wClass = currentWeaponClass()
        val range = wClass.rangeTiles + skill.rangeBonus
        swingVisualMs = 280L
        addLabel(skill.name.uppercase(), playerX, playerY - 0.9f, skill.accentColor, big = true)

        repeat(skill.hitCount) { idx ->
            val angleOffset = if (skill.hitCount > 1) ((idx - skill.hitCount / 2f) * 0.25f) else 0f
            slashes.add(
                SlashArcVfx(
                    x = playerX,
                    y = playerY,
                    angleRad = aimAngleRad + angleOffset,
                    rangeTiles = range,
                    arcDeg = skill.arcDegrees,
                    color = skill.accentColor,
                    lifeMs = 260L,
                    maxLifeMs = 260L,
                    isThrust = wClass == WeaponClass.SPEAR || wClass == WeaponClass.RAPIER
                )
            )
            executeHitCheck(range = range, arcDeg = skill.arcDegrees, mult = skill.damageMult, hitColor = skill.accentColor)
        }
        // Small forward lunge on skills
        tryMove(cos(aimAngleRad) * 0.55f, sin(aimAngleRad) * 0.55f)
    }

    fun performDash() {
        if (dashCooldownMs > 0L) return
        dashCooldownMs = 950L
        invulnMs = 420L
        val dx = if (hypot(inputX, inputY) > 0.1f) inputX else facing.dx
        val dy = if (hypot(inputX, inputY) > 0.1f) inputY else facing.dy
        val len = hypot(dx, dy).coerceAtLeast(0.01f)
        repeat(4) {
            tryMove((dx / len) * 0.42f, (dy / len) * 0.42f)
        }
        burstParticles(playerX, playerY, Color(0xFF29E3FF), 10)
    }

    private fun executeHitCheck(range: Float, arcDeg: Float, mult: Float, hitColor: Color) {
        val baseDmg = GameDatabase.computeAttackDamage(save)
        val critChance = GameDatabase.computeCritChance(save)
        val halfArcRad = Math.toRadians((arcDeg * 0.55f).toDouble()).toFloat()

        mobs.forEach { mob ->
            if (mob.dead) return@forEach
            val vx = mob.x - playerX
            val vy = mob.y - playerY
            val dist = hypot(vx, vy)
            if (dist <= range + mob.kind.radius) {
                val angleToMob = atan2(vy, vx)
                var diff = abs(angleToMob - aimAngleRad)
                if (diff > Math.PI) diff = (2 * Math.PI - diff).toFloat()
                if (arcDeg >= 300f || diff <= halfArcRad || dist < 0.9f) {
                    val isCrit = Random.nextInt(100) < critChance
                    val dmg = (baseDmg * mult * (if (isCrit) 1.75f else 1f) * (0.9f + Random.nextFloat() * 0.2f))
                        .roundToInt().coerceAtLeast(5)
                    mob.hp -= dmg
                    mob.hurtFlashMs = 150L
                    val nx = if (dist > 0.01f) vx / dist else 0f
                    val ny = if (dist > 0.01f) vy / dist else 1f
                    val kb = if (mob.kind.isBoss) 1.4f else 4.2f
                    mob.knockVx = nx * kb
                    mob.knockVy = ny * kb

                    addLabel(
                        text = if (isCrit) "КРИТ $dmg!" else "-$dmg",
                        x = mob.x,
                        y = mob.y - mob.kind.radius - 0.15f,
                        color = if (isCrit) Color(0xFFF5C451) else hitColor,
                        big = isCrit
                    )
                    burstParticles(mob.x, mob.y, hitColor, if (isCrit) 9 else 5)

                    if (mob.hp <= 0) {
                        onMobKilled(mob)
                    }
                }
            }
        }
    }

    private fun onMobKilled(mob: MobEntity) {
        mob.dead = true
        mob.respawnMs = if (mob.kind.isBoss) 40000L else 11000L

        val xpGain = (mob.kind.xpReward * (1f + (mob.level - 1) * 0.2f)).roundToLong()
        val colGain = (mob.kind.colReward * (1f + (mob.level - 1) * 0.15f)).roundToLong()
        val luckBonus = GameDatabase.computeDropChanceBonus(save)

        val drops = mutableMapOf<ResourceId, Int>()
        val dropCandidates = when (mob.kind) {
            MobKind.SLIME -> listOf(ResourceId.SLIME_GEL to 55, ResourceId.COAL to 25)
            MobKind.BOAR -> listOf(ResourceId.LEATHER to 60, ResourceId.WOOD to 30)
            MobKind.GOBLIN -> listOf(ResourceId.COPPER_ORE to 45, ResourceId.LEATHER to 40, ResourceId.IRON_ORE to 25)
            MobKind.WOLF -> listOf(ResourceId.WOLF_FANG to 55, ResourceId.LEATHER to 45)
            MobKind.BERSERKER -> listOf(ResourceId.IRON_ORE to 50, ResourceId.SILVER_ORE to 30, ResourceId.WOLF_FANG to 35)
            MobKind.STONE_GOLEM -> listOf(ResourceId.IRON_ORE to 65, ResourceId.GOLD_ORE to 35, ResourceId.MITHRIL_ORE to 22)
            MobKind.CRYSTAL_GOLEM -> listOf(ResourceId.CRYSTAL_SHARD to 60, ResourceId.MITHRIL_ORE to 40, ResourceId.STAR_CRYSTAL to 20)
            MobKind.BOSS_KOBOLD, MobKind.BOSS_NERIUS, MobKind.BOSS_GLEAM -> listOf(
                ResourceId.BOSS_CORE to 100,
                ResourceId.STAR_CRYSTAL to 85,
                ResourceId.OBSIDIAN to 80
            )
        }
        dropCandidates.forEach { (res, baseChance) ->
            val finalChance = (baseChance + luckBonus).coerceAtMost(98)
            if (Random.nextInt(100) < finalChance) {
                drops[res] = if (mob.kind.isBoss) 2 else 1
            }
        }

        var newLevel = save.level
        var newXp = save.xp + xpGain
        var newStatPoints = save.statPoints
        var leveledUp = false
        while (newLevel < 200L && newXp >= GameDatabase.xpForNextLevel(newLevel)) {
            newXp -= GameDatabase.xpForNextLevel(newLevel)
            newLevel += 1L
            newStatPoints += 3L
            leveledUp = true
        }

        val resMap = save.resources.toMutableMap()
        drops.forEach { (res, qty) ->
            resMap[res.key] = (resMap[res.key] ?: 0L) + qty.toLong()
        }

        val newHighestDungeon = if (mob.kind.isBoss && currentZone.zone.dungeonFloor >= save.highestDungeonFloor) {
            (currentZone.zone.dungeonFloor + 1).toLong()
        } else save.highestDungeonFloor

        applySaveMutation(
            {
                it.copy(
                    level = newLevel,
                    xp = newXp,
                    statPoints = newStatPoints,
                    col = it.col + colGain,
                    resources = resMap,
                    monstersDefeated = it.monstersDefeated + 1L,
                    bossesDefeated = it.bossesDefeated + if (mob.kind.isBoss) 1L else 0L,
                    highestDungeonFloor = newHighestDungeon
                )
            },
            immediateSave = mob.kind.isBoss || leveledUp
        )

        addLabel("+$xpGain XP  +$colGain к.", mob.x, mob.y - 0.5f, Color(0xFFF5C451), big = mob.kind.isBoss)
        drops.entries.take(2).forEachIndexed { i, (res, qty) ->
            addLabel("+$qty ${res.displayName}", mob.x, mob.y + 0.1f + i * 0.45f, res.color)
        }
        if (leveledUp) {
            playerHp = GameDatabase.computeMaxHp(save)
            addLabel("УРОВЕНЬ $newLevel! +3 ОЧКА", playerX, playerY - 1.2f, Color(0xFF29E3FF), big = true)
            burstParticles(playerX, playerY, Color(0xFF29E3FF), 18)
        }
        burstParticles(mob.x, mob.y, mob.kind.accentColor, if (mob.kind.isBoss) 28 else 12)
        if (mob.kind.isBoss) {
            bossBanner = null
            addLabel("БОСС ПОВЕРЖЕН!", playerX, playerY - 1.5f, Color(0xFFF5C451), big = true)
        }
    }

    fun step(deltaMs: Long) {
        val dt = (deltaMs.coerceIn(1L, 60L)) / 1000f
        worldTime += dt

        if (deathMessageMs > 0L) deathMessageMs = (deathMessageMs - deltaMs).coerceAtLeast(0L)
        if (dashCooldownMs > 0L) dashCooldownMs = (dashCooldownMs - deltaMs).coerceAtLeast(0L)
        if (invulnMs > 0L) invulnMs = (invulnMs - deltaMs).coerceAtLeast(0L)
        if (attackCooldownMs > 0L) attackCooldownMs = (attackCooldownMs - deltaMs).coerceAtLeast(0L)
        if (swingVisualMs > 0L) swingVisualMs = (swingVisualMs - deltaMs).coerceAtLeast(0L)
        if (pickaxeSwingMs > 0L) pickaxeSwingMs = (pickaxeSwingMs - deltaMs).coerceAtLeast(0L)
        if (portalCooldownMs > 0L) portalCooldownMs = (portalCooldownMs - deltaMs).coerceAtLeast(0L)

        if (skillCooldowns.values.any { it > 0L }) {
            skillCooldowns = skillCooldowns.mapValues { (_, v) -> (v - deltaMs).coerceAtLeast(0L) }
        }

        // SP regen
        if (playerSp < playerMaxSp && (worldTime * 10).toInt() % 3 == 0 && (deltaMs > 0)) {
            if (Random.nextInt(100) < 18) playerSp = (playerSp + 1).coerceAtMost(playerMaxSp)
        }

        // Player movement
        val mag = hypot(inputX, inputY)
        if (mag > 0.08f) {
            val nx = inputX / mag.coerceAtLeast(1f)
            val ny = inputY / mag.coerceAtLeast(1f)
            val moveSpd = GameDatabase.computeMoveSpeed(save)
            tryMove(nx * moveSpd * dt, ny * moveSpd * dt)
            isMoving = true
            walkAnim += dt * (moveSpd * 2.2f)
            aimAngleRad = atan2(ny, nx)
            facing = if (abs(nx) > abs(ny)) {
                if (nx >= 0) FacingDir.RIGHT else FacingDir.LEFT
            } else {
                if (ny >= 0) FacingDir.DOWN else FacingDir.UP
            }
            // Cancel mining if player walks away
            val miningOre = ores.firstOrNull { it.id == activeMiningNodeId }
            if (miningOre != null && hypot(miningOre.x + 0.5f - playerX, miningOre.y + 0.5f - playerY) > 1.85f) {
                activeMiningNodeId = -1
                miningProgressMs = 0L
            }
        } else {
            isMoving = false
        }

        // Ore respawn & continuous mining if active
        ores.forEach { ore ->
            if (ore.depleted) {
                ore.respawnTimerMs -= deltaMs
                if (ore.respawnTimerMs <= 0L) ore.depleted = false
            }
        }
        if (activeMiningNodeId >= 0) {
            val ore = ores.firstOrNull { it.id == activeMiningNodeId && !it.depleted }
            if (ore != null) {
                miningProgressMs += deltaMs
                if (pickaxeSwingMs == 0L) pickaxeSwingMs = 280L
                if (miningProgressMs >= miningRequiredMs) {
                    completeMining(ore)
                }
            } else {
                activeMiningNodeId = -1
                miningProgressMs = 0L
            }
        }

        // Update proximity targets
        nearbyOre = ores.filter { !it.depleted }
            .minByOrNull { hypot(it.x + 0.5f - playerX, it.y + 0.5f - playerY) }
            ?.takeIf { hypot(it.x + 0.5f - playerX, it.y + 0.5f - playerY) <= 1.75f }

        nearbyNpc = currentZone.npcs
            .minByOrNull { hypot(it.x - playerX, it.y - playerY) }
            ?.takeIf { hypot(it.x - playerX, it.y - playerY) <= 1.95f }

        nearbyPortal = currentZone.portals
            .minByOrNull { hypot(it.x + 0.5f - playerX, it.y + 0.5f - playerY) }
            ?.takeIf { hypot(it.x + 0.5f - playerX, it.y + 0.5f - playerY) <= 1.15f }

        if (portalCooldownMs == 0L && nearbyPortal != null) {
            val p = nearbyPortal!!
            loadZone(p.targetZone, p.targetX, p.targetY)
            return
        }

        // Update mobs AI & attacks
        val playerDef = GameDatabase.computeDefense(save)
        val playerMaxHp = GameDatabase.computeMaxHp(save)
        mobs.forEach { mob ->
            if (mob.dead) {
                mob.respawnMs -= deltaMs
                if (mob.respawnMs <= 0L) {
                    mob.dead = false
                    mob.hp = mob.maxHp
                    mob.x = mob.spawnX
                    mob.y = mob.spawnY
                    mob.telegraphMs = 0L
                    if (mob.kind.isBoss) bossBanner = mob
                }
                return@forEach
            }
            mob.animTime += dt * 4f
            if (mob.hurtFlashMs > 0L) mob.hurtFlashMs = (mob.hurtFlashMs - deltaMs).coerceAtLeast(0L)
            if (mob.atkCooldownMs > 0L) mob.atkCooldownMs = (mob.atkCooldownMs - deltaMs).coerceAtLeast(0L)

            // Apply knockback decay
            if (abs(mob.knockVx) > 0.1f || abs(mob.knockVy) > 0.1f) {
                val nx = (mob.x + mob.knockVx * dt).coerceIn(1.5f, currentZone.width - 1.5f)
                val ny = (mob.y + mob.knockVy * dt).coerceIn(1.5f, currentZone.height - 1.5f)
                if (isWalkable(nx, mob.y)) mob.x = nx
                if (isWalkable(mob.x, ny)) mob.y = ny
                mob.knockVx *= 0.80f
                mob.knockVy *= 0.80f
            }

            val dx = playerX - mob.x
            val dy = playerY - mob.y
            val dist = hypot(dx, dy)
            val aggroRange = if (mob.kind.isBoss) 8.5f else 5.6f
            val attackRange = mob.kind.radius + 0.85f

            if (mob.telegraphMs > 0L) {
                mob.telegraphMs -= deltaMs
                if (mob.telegraphMs <= 0L) {
                    mob.atkCooldownMs = if (mob.kind.isBoss) 1450L else 1250L
                    if (dist <= attackRange + 0.45f) {
                        if (invulnMs > 0L) {
                            addLabel("УКЛОНЕНИЕ!", playerX, playerY - 0.8f, Color(0xFF2EE68B))
                        } else {
                            val rawDmg = (mob.kind.baseAtk * (1f + (mob.level - 1) * 0.14f)).roundToInt()
                            val mitigated = (rawDmg - playerDef * 0.45f).roundToInt().coerceAtLeast((rawDmg * 0.18f).roundToInt().coerceAtLeast(2))
                            playerHp = (playerHp - mitigated).coerceAtLeast(0)
                            addLabel("-$mitigated", playerX, playerY - 0.7f, Color(0xFFFF3B5C), big = mob.kind.isBoss)
                            burstParticles(playerX, playerY, Color(0xFFFF3B5C), 6)
                            if (playerHp <= 0) {
                                // Respawn gracefully in Tolbana Town without losing items!
                                playerHp = playerMaxHp
                                deathMessageMs = 2600L
                                loadZone(ZoneId.TOLBANA, announce = false)
                                addLabel("ВОЗРОЖДЕНИЕ В ТОЛЬБАНЕ", playerX, playerY - 1.2f, Color(0xFFFF3B5C), big = true)
                                return
                            }
                        }
                    }
                }
            } else if (dist <= attackRange && mob.atkCooldownMs == 0L) {
                mob.telegraphMs = if (mob.kind.isBoss) 520L else 420L
            } else if (dist <= aggroRange && dist > attackRange * 0.82f) {
                val mx = (dx / dist) * mob.kind.speed * dt
                val my = (dy / dist) * mob.kind.speed * dt
                if (isWalkable(mob.x + mx, mob.y)) mob.x += mx
                if (isWalkable(mob.x, mob.y + my)) mob.y += my
                mob.facing = if (abs(dx) > abs(dy)) {
                    if (dx >= 0) FacingDir.RIGHT else FacingDir.LEFT
                } else {
                    if (dy >= 0) FacingDir.DOWN else FacingDir.UP
                }
            }
        }

        // Update VFX lifetimes
        slashes.forEach { it.lifeMs -= deltaMs }
        slashes.removeAll { it.lifeMs <= 0L }
        labels.forEach { it.lifeMs -= deltaMs }
        labels.removeAll { it.lifeMs <= 0L }
        particles.forEach {
            it.x += it.vx * dt
            it.y += it.vy * dt
            it.vx *= 0.9f
            it.vy *= 0.9f
            it.lifeMs -= deltaMs
        }
        particles.removeAll { it.lifeMs <= 0L }

        // Debounced cloud auto-save
        if (saveDirty) {
            saveTimerMs += deltaMs
            if (saveTimerMs >= 2600L) {
                saveDirty = false
                saveTimerMs = 0L
                onHeroMutated(save)
            }
        }
    }

    private fun tryMove(dx: Float, dy: Float) {
        val radius = 0.30f
        val targetX = (playerX + dx).coerceIn(1.0f + radius, currentZone.width - 1.0f - radius)
        if (isWalkableBox(targetX, playerY, radius)) {
            playerX = targetX
        }
        val targetY = (playerY + dy).coerceIn(1.0f + radius, currentZone.height - 1.0f - radius)
        if (isWalkableBox(playerX, targetY, radius)) {
            playerY = targetY
        }
    }

    private fun isWalkableBox(x: Float, y: Float, r: Float): Boolean =
        isWalkable(x - r, y - r) && isWalkable(x + r, y - r) &&
            isWalkable(x - r, y + r) && isWalkable(x + r, y + r)

    private fun isWalkable(x: Float, y: Float): Boolean {
        val tx = x.toInt()
        val ty = y.toInt()
        if (tx < 0 || ty < 0 || tx >= currentZone.width || ty >= currentZone.height) return false
        return currentZone.tiles[ty][tx].walkable
    }

    private fun addLabel(text: String, x: Float, y: Float, color: Color, big: Boolean = false) {
        labels.add(FloatingLabel(text, x, y, color, if (big) 1150L else 850L, if (big) 1150L else 850L, big))
    }

    private fun burstParticles(x: Float, y: Float, color: Color, count: Int) {
        repeat(count) {
            val angle = Random.nextFloat() * (2f * Math.PI.toFloat())
            val spd = 1.2f + Random.nextFloat() * 3.4f
            particles.add(
                PixelParticle(
                    x = x,
                    y = y,
                    vx = cos(angle) * spd,
                    vy = sin(angle) * spd,
                    color = color,
                    lifeMs = (240L + Random.nextInt(260)),
                    maxLifeMs = 500L,
                    size = 0.08f + Random.nextFloat() * 0.08f
                )
            )
        }
    }
}

private object ZoneMapDataPlaceholder {
    fun load(zoneId: String): ZoneMapData = WorldMaps.get(ZoneId.byId(zoneId))
}

private fun Float.roundToLong(): Long = this.roundToInt().toLong()
