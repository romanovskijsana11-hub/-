package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BattleRank
import com.example.data.FloorDef
import com.example.data.GameCatalog
import com.example.data.PlayerProfile
import com.example.data.SwordSkillDef
import com.example.ui.components.FloatingHoloParticles
import com.example.ui.components.HoloCard
import com.example.ui.components.RankBadge
import com.example.ui.components.SaoHpBar
import com.example.ui.theme.AincradGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.DualBladesPurple
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HpAmber
import com.example.ui.theme.HpCrimson
import com.example.ui.theme.HpEmerald
import com.example.ui.theme.VoidObsidian
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class SlashEffect(
    val id: Long,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val color: Color,
    val width: Float,
    val createdAt: Long
)

private data class DamagePopup(
    val id: Long,
    val text: String,
    val color: Color,
    val xFraction: Float,
    val yFraction: Float,
    val isLarge: Boolean,
    val createdAt: Long
)

private data class BattleSummary(
    val victory: Boolean,
    val rank: BattleRank,
    val score: Long,
    val maxCombo: Int,
    val parries: Int,
    val durationSeconds: Int,
    val colEarned: Long,
    val xpEarned: Long
)

@Composable
fun BattleScreen(
    floor: FloorDef,
    profile: PlayerProfile,
    onExitBattle: () -> Unit,
    onStartNextFloor: (FloorDef) -> Unit,
    onSaveOutcome: (
        floor: FloorDef,
        victory: Boolean,
        rank: BattleRank,
        score: Long,
        maxCombo: Long,
        parries: Long,
        durationSeconds: Long,
        colEarned: Long,
        xpEarned: Long,
        remainingCrystals: Long
    ) -> Unit
) {
    BackHandler { onExitBattle() }

    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val weapon = remember(profile.equippedWeaponId) { GameCatalog.weaponById(profile.equippedWeaponId) }
    val baseAtk = remember(profile) { GameCatalog.computePlayerAttack(profile.level, profile.equippedWeaponId, profile.weaponLevel) }
    val critChance = remember(profile) { GameCatalog.computeCritChancePercent(profile.equippedWeaponId, profile.weaponLevel) }
    val playerMaxHp = remember(profile.level) { GameCatalog.computePlayerMaxHp(profile.level) }

    var roundKey by remember(floor.number) { mutableIntStateOf(0) }

    var playerHp by remember(floor.number, roundKey) { mutableIntStateOf(playerMaxHp) }
    var playerSp by remember(floor.number, roundKey) { mutableIntStateOf(60) }
    val playerMaxSp = 100
    var switchGauge by remember(floor.number, roundKey) { mutableFloatStateOf(0f) }
    var dualBladesActive by remember(floor.number, roundKey) { mutableStateOf(false) }
    var dualBladesTimerMs by remember(floor.number, roundKey) { mutableLongStateOf(0L) }

    var bossHp by remember(floor.number, roundKey) { mutableIntStateOf(floor.maxHp) }
    var crystalsLeft by remember(floor.number, roundKey) { mutableIntStateOf(profile.crystals.toInt()) }

    var combo by remember(floor.number, roundKey) { mutableIntStateOf(0) }
    var maxCombo by remember(floor.number, roundKey) { mutableIntStateOf(0) }
    var parriesCount by remember(floor.number, roundKey) { mutableIntStateOf(0) }
    var score by remember(floor.number, roundKey) { mutableLongStateOf(0L) }
    var elapsedMs by remember(floor.number, roundKey) { mutableLongStateOf(0L) }
    var comboDecayMs by remember(floor.number, roundKey) { mutableLongStateOf(0L) }

    // Boss AI & telegraph state
    var bossAttackCountdownMs by remember(floor.number, roundKey) { mutableLongStateOf(floor.attackIntervalMs) }
    var isTelegraphing by remember(floor.number, roundKey) { mutableStateOf(false) }
    var telegraphProgress by remember(floor.number, roundKey) { mutableFloatStateOf(0f) }
    var bossStunMs by remember(floor.number, roundKey) { mutableLongStateOf(0L) }
    var invulnMs by remember(floor.number, roundKey) { mutableLongStateOf(0L) }
    var dodgeCooldownMs by remember(floor.number, roundKey) { mutableLongStateOf(0L) }
    var parryCooldownMs by remember(floor.number, roundKey) { mutableLongStateOf(0L) }
    var critBuffAttacks by remember(floor.number, roundKey) { mutableIntStateOf(0) }
    var skillCooldowns by remember(floor.number, roundKey) {
        mutableStateOf(GameCatalog.swordSkills.associate { it.id to 0L })
    }

    var summary by remember(floor.number, roundKey) { mutableStateOf<BattleSummary?>(null) }
    var battleEnded by remember(floor.number, roundKey) { mutableStateOf(false) }
    var effectIdCounter by remember { mutableLongStateOf(1L) }

    val slashes = remember(floor.number, roundKey) { mutableStateListOf<SlashEffect>() }
    val popups = remember(floor.number, roundKey) { mutableStateListOf<DamagePopup>() }

    val bossShake = remember { Animatable(0f) }
    val screenFlashAlpha = remember { Animatable(0f) }
    var screenFlashColor by remember { mutableStateOf(HoloCyan) }

    fun spawnPopup(text: String, color: Color, isLarge: Boolean = false, yOffset: Float = 0.36f) {
        val now = elapsedMs
        val x = 0.25f + Random.nextFloat() * 0.50f
        popups.add(
            DamagePopup(
                id = effectIdCounter++,
                text = text,
                color = color,
                xFraction = x,
                yFraction = yOffset,
                isLarge = isLarge,
                createdAt = now
            )
        )
    }

    fun spawnSlash(color: Color, angleDeg: Float? = null, width: Float = 14f) {
        val angle = ((angleDeg ?: (Random.nextFloat() * 140f - 70f)) * PI / 180.0)
        val cx = 0.5f + (Random.nextFloat() - 0.5f) * 0.16f
        val cy = 0.42f + (Random.nextFloat() - 0.5f) * 0.14f
        val len = 0.30f
        slashes.add(
            SlashEffect(
                id = effectIdCounter++,
                startX = (cx - cos(angle).toFloat() * len).coerceIn(0.05f, 0.95f),
                startY = (cy - sin(angle).toFloat() * len).coerceIn(0.12f, 0.78f),
                endX = (cx + cos(angle).toFloat() * len).coerceIn(0.05f, 0.95f),
                endY = (cy + sin(angle).toFloat() * len).coerceIn(0.12f, 0.78f),
                color = color,
                width = width,
                createdAt = elapsedMs
            )
        )
    }

    fun finishBattle(victory: Boolean) {
        if (battleEnded) return
        battleEnded = true
        val durSec = (elapsedMs / 1000L).toInt().coerceAtLeast(1)
        val hpRatio = if (playerMaxHp > 0) playerHp.toFloat() / playerMaxHp.toFloat() else 0f
        val rank = GameCatalog.computeRank(victory, hpRatio, parriesCount, durSec)
        val rankMult = when (rank) {
            BattleRank.S -> 1.45f
            BattleRank.A -> 1.2f
            BattleRank.B -> 1.0f
            BattleRank.C -> 0.85f
        }
        val colEarned = if (victory) (floor.colReward * rankMult).toLong() else (floor.colReward * 0.15f).toLong()
        val xpEarned = if (victory) (floor.xpReward * rankMult).toLong() else (floor.xpReward * 0.25f).toLong()
        val finalScore = score + (if (victory) 500L + (hpRatio * 400).toLong() else 0L)

        summary = BattleSummary(
            victory = victory,
            rank = rank,
            score = finalScore,
            maxCombo = maxCombo,
            parries = parriesCount,
            durationSeconds = durSec,
            colEarned = colEarned,
            xpEarned = xpEarned
        )
        onSaveOutcome(
            floor,
            victory,
            rank,
            finalScore,
            maxCombo.toLong(),
            parriesCount.toLong(),
            durSec.toLong(),
            colEarned,
            xpEarned,
            crystalsLeft.toLong()
        )
    }

    fun dealDamageToBoss(multiplier: Float, skillColor: Color, forceCrit: Boolean = false, labelPrefix: String? = null) {
        if (battleEnded) return
        val isCrit = forceCrit || critBuffAttacks > 0 || Random.nextInt(100) < critChance
        if (critBuffAttacks > 0) critBuffAttacks--
        val dualMult = if (dualBladesActive) 1.65f else 1.0f
        val comboMult = 1f + (combo.coerceAtMost(40) * 0.018f)
        val raw = baseAtk * multiplier * dualMult * comboMult * (if (isCrit) 1.75f else 1f) * (0.92f + Random.nextFloat() * 0.16f)
        val dmg = raw.roundToInt().coerceAtLeast(10)

        bossHp = (bossHp - dmg).coerceAtLeast(0)
        combo += 1
        if (combo > maxCombo) maxCombo = combo
        comboDecayMs = 2600L
        score += dmg.toLong() + combo * 10L
        playerSp = (playerSp + if (dualBladesActive) 7 else 4).coerceAtMost(playerMaxSp)
        if (!dualBladesActive) {
            switchGauge = (switchGauge + if (isCrit) 7.5f else 4.5f).coerceAtMost(100f)
        }

        val text = when {
            labelPrefix != null -> "$labelPrefix -$dmg"
            isCrit -> "КРИТ! -$dmg"
            else -> "-$dmg"
        }
        val color = if (isCrit) AincradGold else skillColor
        spawnPopup(text, color, isLarge = isCrit)
        spawnSlash(if (dualBladesActive) DualBladesPurple else skillColor, width = if (isCrit) 20f else 14f)
        if (dualBladesActive) {
            spawnSlash(HoloCyan, width = 12f)
        }
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            bossShake.snapTo(if (isCrit) 18f else 9f)
            bossShake.animateTo(0f, tween(160))
        }
        if (bossHp <= 0) finishBattle(victory = true)
    }

    fun triggerParry() {
        if (battleEnded || parryCooldownMs > 0L) return
        if (isTelegraphing) {
            // PERFECT PARRY!
            isTelegraphing = false
            telegraphProgress = 0f
            bossStunMs = 2600L
            bossAttackCountdownMs = floor.attackIntervalMs + 1200L
            parriesCount += 1
            playerSp = (playerSp + 25).coerceAtMost(playerMaxSp)
            switchGauge = (switchGauge + 22f).coerceAtMost(100f)
            critBuffAttacks = 3
            score += 320L
            spawnPopup("ПАРИРОВАНИЕ!", AincradGold, isLarge = true, yOffset = 0.28f)
            spawnSlash(AincradGold, angleDeg = -35f, width = 22f)
            spawnSlash(HoloCyan, angleDeg = 35f, width = 18f)
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            scope.launch {
                screenFlashColor = AincradGold
                screenFlashAlpha.snapTo(0.38f)
                screenFlashAlpha.animateTo(0f, tween(280))
            }
        } else {
            // Guard stance / brief parry window whiff cooldown
            parryCooldownMs = 650L
            invulnMs = maxOf(invulnMs, 260L)
            spawnPopup("БЛОК", HoloCyan, isLarge = false, yOffset = 0.56f)
        }
    }

    fun triggerDodge() {
        if (battleEnded || dodgeCooldownMs > 0L) return
        dodgeCooldownMs = 1100L
        invulnMs = 680L
        if (isTelegraphing && telegraphProgress >= 0.45f) {
            switchGauge = (switchGauge + 12f).coerceAtMost(100f)
            spawnPopup("УКЛОНЕНИЕ!", HpEmerald, isLarge = true, yOffset = 0.52f)
        } else {
            spawnPopup("РЫВОК", HoloCyan, isLarge = false, yOffset = 0.56f)
        }
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun triggerSkill(skill: SwordSkillDef) {
        if (battleEnded) return
        val cd = skillCooldowns[skill.id] ?: 0L
        if (cd > 0L || playerSp < skill.spCost) return
        playerSp -= skill.spCost
        skillCooldowns = skillCooldowns.toMutableMap().apply { put(skill.id, skill.cooldownMs) }
        spawnPopup(skill.name.uppercase(), skill.accentColor, isLarge = true, yOffset = 0.26f)
        scope.launch {
            repeat(skill.hitCount) { i ->
                if (!battleEnded) {
                    dealDamageToBoss(
                        multiplier = skill.damageMultiplier,
                        skillColor = skill.accentColor,
                        forceCrit = skill.id == "vorpal",
                        labelPrefix = if (i == 0 && skill.hitCount == 1) skill.shortLabel else null
                    )
                    if (skill.hitCount > 1) delay(115L)
                }
            }
        }
    }

    fun triggerDualBlades() {
        if (battleEnded || dualBladesActive || switchGauge < 100f) return
        switchGauge = 0f
        dualBladesActive = true
        dualBladesTimerMs = 8000L
        playerSp = playerMaxSp
        spawnPopup("ПАРНЫЕ КЛИНКИ!", DualBladesPurple, isLarge = true, yOffset = 0.22f)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            screenFlashColor = DualBladesPurple
            screenFlashAlpha.snapTo(0.45f)
            screenFlashAlpha.animateTo(0f, tween(420))
        }
    }

    fun useCrystal() {
        if (battleEnded || crystalsLeft <= 0 || playerHp >= playerMaxHp) return
        crystalsLeft -= 1
        val heal = (playerMaxHp * 0.55f).roundToInt()
        playerHp = (playerHp + heal).coerceAtMost(playerMaxHp)
        spawnPopup("+$heal HP", HpEmerald, isLarge = true, yOffset = 0.58f)
        scope.launch {
            screenFlashColor = HpEmerald
            screenFlashAlpha.snapTo(0.28f)
            screenFlashAlpha.animateTo(0f, tween(280))
        }
    }

    // Core 20Hz real-time combat simulation loop
    LaunchedEffect(floor.number, roundKey) {
        val tick = 50L
        while (!battleEnded) {
            delay(tick)
            elapsedMs += tick

            if (comboDecayMs > 0L) {
                comboDecayMs = (comboDecayMs - tick).coerceAtLeast(0L)
                if (comboDecayMs == 0L) combo = 0
            }
            if (invulnMs > 0L) invulnMs = (invulnMs - tick).coerceAtLeast(0L)
            if (dodgeCooldownMs > 0L) dodgeCooldownMs = (dodgeCooldownMs - tick).coerceAtLeast(0L)
            if (parryCooldownMs > 0L) parryCooldownMs = (parryCooldownMs - tick).coerceAtLeast(0L)
            if (dualBladesActive) {
                dualBladesTimerMs = (dualBladesTimerMs - tick).coerceAtLeast(0L)
                if (dualBladesTimerMs == 0L) dualBladesActive = false
            }

            // Cooldowns decrement
            if (skillCooldowns.values.any { it > 0L }) {
                skillCooldowns = skillCooldowns.mapValues { (_, v) -> (v - tick).coerceAtLeast(0L) }
            }

            // Passive SP regen
            if (elapsedMs % 400L == 0L && playerSp < playerMaxSp) {
                playerSp = (playerSp + 1).coerceAtMost(playerMaxSp)
            }

            // Expire transient canvas VFX
            slashes.removeAll { elapsedMs - it.createdAt > 360L }
            popups.removeAll { elapsedMs - it.createdAt > 950L }

            // Boss AI state machine
            if (bossStunMs > 0L) {
                bossStunMs = (bossStunMs - tick).coerceAtLeast(0L)
                isTelegraphing = false
                telegraphProgress = 0f
            } else {
                bossAttackCountdownMs -= tick
                if (bossAttackCountdownMs <= floor.parryWindowMs && bossAttackCountdownMs > 0L) {
                    isTelegraphing = true
                    telegraphProgress = 1f - (bossAttackCountdownMs.toFloat() / floor.parryWindowMs.toFloat())
                }
                if (bossAttackCountdownMs <= 0L) {
                    isTelegraphing = false
                    telegraphProgress = 0f
                    bossAttackCountdownMs = floor.attackIntervalMs

                    if (invulnMs > 0L) {
                        spawnPopup("ПРОМАХ!", HpEmerald, isLarge = true, yOffset = 0.56f)
                    } else {
                        val dmg = (floor.attackDamage * (0.9f + Random.nextFloat() * 0.2f)).roundToInt()
                        playerHp = (playerHp - dmg).coerceAtLeast(0)
                        combo = 0
                        spawnPopup("УРОН -$dmg", HpCrimson, isLarge = true, yOffset = 0.60f)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            screenFlashColor = HpCrimson
                            screenFlashAlpha.snapTo(0.40f)
                            screenFlashAlpha.animateTo(0f, tween(250))
                        }
                        if (playerHp <= 0) finishBattle(victory = false)
                    }
                }
            }
        }
    }

    val breatheTransition = rememberInfiniteTransition(label = "boss_breathe")
    val bossScale by breatheTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    val hpPerBar = (floor.maxHp / floor.hpBars).coerceAtLeast(1)
    val barsRemaining = if (bossHp <= 0) 0 else ((bossHp - 1) / hpPerBar) + 1
    val currentBarHp = if (bossHp <= 0) 0 else ((bossHp - 1) % hpPerBar) + 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
    ) {
        // Arena background
        Image(
            painter = painterResource(id = R.drawable.img_arena_citadel_1797889016137),
            contentDescription = "Арена крепости Айнкрад",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            VoidObsidian.copy(alpha = 0.65f),
                            VoidObsidian.copy(alpha = 0.30f),
                            VoidObsidian.copy(alpha = 0.86f),
                            VoidObsidian.copy(alpha = 0.98f)
                        )
                    )
                )
        )
        FloatingHoloParticles(
            color = if (dualBladesActive) DualBladesPurple else floor.auraColor,
            count = if (dualBladesActive) 34 else 18
        )

        // Screen hit/parry flash overlay
        if (screenFlashAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(screenFlashColor.copy(alpha = screenFlashAlpha.value))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Top bar: Exit + Floor Info + Boss HP Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onExitBattle,
                    modifier = Modifier.testTag("battle_exit_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Выйти из боя",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ЭТАЖ ${floor.number} · ${floor.title.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HoloCyan
                    )
                    SaoHpBar(
                        current = currentBarHp,
                        max = hpPerBar,
                        label = floor.bossName,
                        barsRemaining = barsRemaining,
                        showNumbers = false,
                        barHeight = 14.dp
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${elapsedMs / 1000L} с",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (combo >= 2) {
                        Text(
                            text = "${combo} HIT",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (dualBladesActive) DualBladesPurple else AincradGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Central Live Boss Arena Stage (Tappable to slash!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(enabled = !battleEnded) { dealDamageToBoss(1.0f, weapon.secondaryGlow) }
                    .testTag("battle_arena_tap_zone"),
                contentAlignment = Alignment.Center
            ) {
                // Boss portrait
                Image(
                    painter = painterResource(id = floor.bossArtRes),
                    contentDescription = floor.bossName,
                    contentScale = ContentScale.Fit,
                    colorFilter = if (floor.bossTint != Color.Unspecified) {
                        ColorFilter.tint(floor.bossTint.copy(alpha = 0.30f), BlendMode.SrcAtop)
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .height(320.dp)
                        .offset { IntOffset(bossShake.value.roundToInt(), 0) }
                        .scale(if (bossStunMs > 0L) 0.96f else bossScale)
                        .alpha(if (bossHp <= 0) 0.25f else 1f)
                        .clip(RoundedCornerShape(18.dp))
                )

                // Telegraph Parry Ring + Slash Arcs Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (isTelegraphing) {
                        val maxR = size.minDimension * 0.44f
                        val ringR = maxR * (1.0f - telegraphProgress * 0.65f)
                        val isSweetSpot = telegraphProgress >= 0.35f
                        drawCircle(
                            color = if (isSweetSpot) AincradGold else HpCrimson,
                            radius = ringR,
                            center = Offset(size.width / 2f, size.height * 0.46f),
                            style = Stroke(width = if (isSweetSpot) 10f else 6f)
                        )
                    }

                    slashes.forEach { s ->
                        val age = ((elapsedMs - s.createdAt).toFloat() / 360f).coerceIn(0f, 1f)
                        val alpha = (1f - age).coerceIn(0f, 1f)
                        drawLine(
                            color = s.color.copy(alpha = alpha),
                            start = Offset(s.startX * size.width, s.startY * size.height),
                            end = Offset(s.endX * size.width, s.endY * size.height),
                            strokeWidth = s.width * (1f - age * 0.4f),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color.White.copy(alpha = alpha * 0.9f),
                            start = Offset(s.startX * size.width, s.startY * size.height),
                            end = Offset(s.endX * size.width, s.endY * size.height),
                            strokeWidth = (s.width * 0.35f).coerceAtLeast(3f),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Alert Banners (Parry / Stun / Dual Blades)
                Column(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isTelegraphing) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (telegraphProgress >= 0.35f) AincradGold else HpCrimson,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "⚠ УДАР! ЖМИ ПАРИРОВАНИЕ!",
                                style = MaterialTheme.typography.labelLarge,
                                color = VoidObsidian,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    } else if (bossStunMs > 0L) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AincradGold.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, AincradGold)
                        ) {
                            Text(
                                text = "ОГЛУШЁН · КРИТ x3!",
                                style = MaterialTheme.typography.labelLarge,
                                color = AincradGold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                    if (dualBladesActive) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DualBladesPurple.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, DualBladesPurple)
                        ) {
                            Text(
                                text = "ПАРНЫЕ КЛИНКИ · ${(dualBladesTimerMs / 1000f).let { "%.1f".format(it) }}с",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Floating damage popups
                popups.forEach { p ->
                    val age = ((elapsedMs - p.createdAt).toFloat() / 950f).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = p.text,
                            style = if (p.isLarge) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = p.color.copy(alpha = (1f - age).coerceIn(0f, 1f)),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(
                                    x = ((p.xFraction - 0.5f) * 180f).dp,
                                    y = ((p.yFraction - age * 0.14f) * 290f).dp
                                )
                        )
                    }
                }
            }

            // Player HUD & Controls Deck
            HoloCard(
                borderColor = if (dualBladesActive) DualBladesPurple else HoloBorder,
                backgroundColor = DeepSlate.copy(alpha = 0.92f)
            ) {
                SaoHpBar(
                    current = playerHp,
                    max = playerMaxHp,
                    label = profile.playerName,
                    barHeight = 14.dp
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SP $playerSp/$playerMaxSp",
                            style = MaterialTheme.typography.labelSmall,
                            color = HoloCyan
                        )
                        LinearProgressIndicator(
                            progress = { playerSp.toFloat() / playerMaxSp.toFloat() },
                            color = HoloCyan,
                            trackColor = VoidObsidian,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (switchGauge >= 100f || dualBladesActive) DualBladesPurple.copy(alpha = 0.30f) else VoidObsidian,
                        border = BorderStroke(
                            1.dp,
                            if (switchGauge >= 100f) DualBladesPurple else HoloBorder.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable(enabled = switchGauge >= 100f && !dualBladesActive) { triggerDualBlades() }
                            .testTag("dual_blades_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = "Парные клинки",
                                tint = if (switchGauge >= 100f) DualBladesPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (dualBladesActive) "АКТИВНО" else if (switchGauge >= 100f) "ПАРНЫЕ!" else "${switchGauge.toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (switchGauge >= 100f || dualBladesActive) DualBladesPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 3 Sword Skills + Healing Crystal row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameCatalog.swordSkills.forEach { skill ->
                        val cd = skillCooldowns[skill.id] ?: 0L
                        val ready = cd == 0L && playerSp >= skill.spCost && !battleEnded
                        SkillButton(
                            label = skill.shortLabel,
                            sub = if (cd > 0L) "${(cd / 1000f + 0.1f).toInt()}с" else "${skill.spCost} SP",
                            accent = skill.accentColor,
                            enabled = ready,
                            onClick = { triggerSkill(skill) },
                            modifier = Modifier.weight(1f).testTag("skill_${skill.id}_button")
                        )
                    }
                    SkillButton(
                        label = "Хил",
                        sub = "x$crystalsLeft",
                        accent = HpEmerald,
                        enabled = crystalsLeft > 0 && playerHp < playerMaxHp && !battleEnded,
                        onClick = { useCrystal() },
                        modifier = Modifier.weight(0.9f).testTag("use_crystal_button")
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Main combat action row: Dodge / Parry / Strike
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { triggerDodge() },
                        enabled = dodgeCooldownMs == 0L && !battleEnded,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (dodgeCooldownMs == 0L) HpEmerald else HoloBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("dodge_button")
                    ) {
                        Icon(Icons.Filled.DirectionsRun, contentDescription = "Уклонение", tint = HpEmerald, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Уклон", style = MaterialTheme.typography.labelLarge, color = HpEmerald, maxLines = 1)
                    }

                    Button(
                        onClick = { triggerParry() },
                        enabled = !battleEnded,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isTelegraphing) AincradGold else GlassPanel,
                            contentColor = if (isTelegraphing) VoidObsidian else AincradGold
                        ),
                        border = BorderStroke(1.5.dp, if (isTelegraphing) Color.White else AincradGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(56.dp)
                            .testTag("parry_button")
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = "Парирование", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Парир.", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }

                    Button(
                        onClick = { dealDamageToBoss(1.0f, weapon.secondaryGlow) },
                        enabled = !battleEnded,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (dualBladesActive) DualBladesPurple else HoloCyan,
                            contentColor = VoidObsidian
                        ),
                        modifier = Modifier
                            .weight(1.35f)
                            .height(56.dp)
                            .testTag("slash_attack_button")
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = "Удар мечом", modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("УДАР", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Victory / Defeat Result Modal
        AnimatedVisibility(
            visible = summary != null,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            modifier = Modifier.fillMaxSize()
        ) {
            summary?.let { s ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VoidObsidian.copy(alpha = 0.84f))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    HoloCard(
                        borderColor = if (s.victory) AincradGold else HpCrimson,
                        backgroundColor = DeepSlate,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (s.victory) "ЭТАЖ ЗАЧИЩЕН!" else "ПОРАЖЕНИЕ",
                                style = MaterialTheme.typography.displayMedium,
                                color = if (s.victory) AincradGold else HpCrimson,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = floor.bossName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                RankBadge(rank = s.rank, modifier = Modifier.size(52.dp))
                                Column {
                                    Text("Счёт: ${s.score}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                                    Text("Время: ${s.durationSeconds} с · Парир.: ${s.parries} · Комбо: x${s.maxCombo}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text("+${s.colEarned} колл.", style = MaterialTheme.typography.titleMedium, color = AincradGold)
                                Text("+${s.xpEarned} XP", style = MaterialTheme.typography.titleMedium, color = HoloCyan)
                            }
                            Spacer(Modifier.height(18.dp))
                            if (s.victory && floor.number < GameCatalog.floors.size) {
                                Button(
                                    onClick = { onStartNextFloor(GameCatalog.floorByNumber(floor.number + 1)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = HoloCyan, contentColor = VoidObsidian),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("next_floor_button")
                                ) {
                                    Text("ЭТАЖ ${floor.number + 1}", style = MaterialTheme.typography.labelLarge)
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { roundKey++ },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("retry_battle_button")
                                ) {
                                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Повтор", style = MaterialTheme.typography.labelLarge)
                                }
                                OutlinedButton(
                                    onClick = onExitBattle,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("return_tower_button")
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("В башню", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkillButton(
    label: String,
    sub: String,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (enabled) accent.copy(alpha = 0.16f) else VoidObsidian.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, if (enabled) accent else HoloBorder.copy(alpha = 0.35f)),
        modifier = modifier
            .height(52.dp)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                fontSize = 10.sp
            )
        }
    }
}
