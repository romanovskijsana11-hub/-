package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.ClassSkillDef
import com.example.game.FacingDir
import com.example.game.GameDatabase
import com.example.game.HeroSave
import com.example.game.PixelArtRenderer.drawHeroSprite
import com.example.game.PixelArtRenderer.renderWorld
import com.example.game.WorldEngine
import com.example.ui.components.ColChip
import com.example.ui.components.SaoHpBar
import com.example.ui.theme.AincradGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HpCrimson
import com.example.ui.theme.HpEmerald
import com.example.ui.theme.VoidObsidian
import com.example.viewmodel.WorldViewModel
import kotlin.math.hypot

private enum class ActiveOverlay { NONE, CREATOR, STATS, FORGE, INVENTORY, MAP, ACCOUNT }

@Composable
fun GameWorldScreen(
    initialSave: HeroSave,
    viewModel: WorldViewModel,
    onSignOut: () -> Unit
) {
    val engine = remember {
        WorldEngine(initialSave = initialSave, onHeroMutated = { viewModel.persistHero(it) })
    }
    var overlay by remember {
        mutableStateOf(if (!initialSave.characterCreated) ActiveOverlay.CREATOR else ActiveOverlay.NONE)
    }

    BackHandler(enabled = overlay != ActiveOverlay.NONE && !(overlay == ActiveOverlay.CREATOR && !engine.save.characterCreated)) {
        overlay = ActiveOverlay.NONE
    }

    // 60fps real-time simulation loop (pauses cleanly when a modal overlay is open)
    LaunchedEffect(overlay) {
        if (overlay != ActiveOverlay.NONE) {
            engine.inputX = 0f
            engine.inputY = 0f
            return@LaunchedEffect
        }
        var lastFrame = withFrameMillis { it }
        while (true) {
            val now = withFrameMillis { it }
            val dt = (now - lastFrame).coerceIn(1L, 50L)
            lastFrame = now
            engine.step(dt)
        }
    }

    val density = LocalDensity.current
    val tilePx = with(density) { 42.dp.toPx() }
    val save = engine.save
    val maxHp = GameDatabase.computeMaxHp(save)
    val weaponClass = engine.currentWeaponClass()
    val classSkills = GameDatabase.skillsForWeapon(weaponClass)
    val textPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidObsidian)) {
        // Full-bleed live pixel-art open world Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            renderWorld(engine, tilePx)

            // Draw floating combat/mining/loot labels cleanly over camera space
            val mapPixelW = engine.currentZone.width * tilePx
            val mapPixelH = engine.currentZone.height * tilePx
            val camX = (engine.playerX * tilePx - size.width / 2f)
                .coerceIn(0f, (mapPixelW - size.width).coerceAtLeast(0f))
            val camY = (engine.playerY * tilePx - size.height / 2f)
                .coerceIn(0f, (mapPixelH - size.height).coerceAtLeast(0f))
            val offsetX = if (mapPixelW < size.width) (size.width - mapPixelW) / 2f else -camX
            val offsetY = if (mapPixelH < size.height) (size.height - mapPixelH) / 2f else -camY

            engine.labels.forEach { lbl ->
                val pct = 1f - (lbl.lifeMs.toFloat() / lbl.maxLifeMs.toFloat()).coerceIn(0f, 1f)
                textPaint.color = lbl.color.copy(alpha = (1f - pct * 0.85f).coerceIn(0f, 1f)).toArgb()
                textPaint.textSize = if (lbl.big) 36f else 26f
                drawContext.canvas.nativeCanvas.drawText(
                    lbl.text,
                    offsetX + lbl.x * tilePx,
                    offsetY + (lbl.y - pct * 0.8f) * tilePx,
                    textPaint
                )
            }
        }

        // HUD Overlay (Safe drawing insets for notches & bars)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Top-Left: Hero Card + HP/SP/XP/Miner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DeepSlate.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, HoloBorder),
                modifier = Modifier.align(Alignment.TopStart).width(248.dp)
            ) {
                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(VoidObsidian)
                            .border(1.dp, HoloCyan.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .clickable { overlay = ActiveOverlay.CREATOR }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawHeroSprite(
                                save = save,
                                cx = size.width / 2f,
                                cy = size.height * 0.62f,
                                unit = size.minDimension * 0.78f,
                                facing = FacingDir.DOWN,
                                walkPhase = 0f,
                                isMoving = false,
                                swingActive = false,
                                pickaxeActive = false,
                                aimAngleRad = 0.4f
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${save.characterName} · Ур.${save.level}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                        Text(
                            text = "${engine.currentZone.zone.shortName} · Шахтёр ${save.minerLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AincradGold,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        SaoHpBar(
                            current = engine.playerHp,
                            max = maxHp,
                            label = "HP",
                            barHeight = 10.dp,
                            showNumbers = false
                        )
                        Spacer(Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { engine.playerSp.toFloat() / engine.playerMaxSp.toFloat() },
                            color = HoloCyan,
                            trackColor = VoidObsidian,
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
            }

            // Top-Center: Boss HP Bar if a boss is alive in this dungeon floor
            val boss = engine.bossBanner?.takeIf { !it.dead }
            if (boss != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DeepSlate.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, HpCrimson),
                    modifier = Modifier.align(Alignment.TopCenter).width(270.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        SaoHpBar(
                            current = boss.hp.coerceAtLeast(0),
                            max = boss.maxHp,
                            label = boss.kind.displayName,
                            barHeight = 11.dp,
                            accentOverride = HpCrimson
                        )
                    }
                }
            }

            // Top-Right: Currency + Quick Menu Icon Bar
            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ColChip(save.col)
                HudIconBtn(Icons.Filled.TrendingUp, "Характеристики", badgeCount = save.statPoints.toInt()) { overlay = ActiveOverlay.STATS }
                HudIconBtn(Icons.Filled.Build, "Кузня") { overlay = ActiveOverlay.FORGE }
                HudIconBtn(Icons.Filled.Backpack, "Инвентарь") { overlay = ActiveOverlay.INVENTORY }
                HudIconBtn(Icons.Filled.Map, "Карта мира") { overlay = ActiveOverlay.MAP }
                HudIconBtn(Icons.Filled.Face, "Внешность") { overlay = ActiveOverlay.CREATOR }
                HudIconBtn(Icons.Filled.Person, "Аккаунт") { overlay = ActiveOverlay.ACCOUNT }
            }

            // Bottom-Left: Virtual Joystick
            VirtualJoystick(
                modifier = Modifier.align(Alignment.BottomStart).padding(6.dp),
                onMove = { ix, iy ->
                    engine.inputX = ix
                    engine.inputY = iy
                }
            )

            // Contextual NPC Interact Button
            val npc = engine.nearbyNpc
            if (npc != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AincradGold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .height(48.dp)
                        .clickable {
                            when (npc.role) {
                                "FORGE" -> overlay = ActiveOverlay.FORGE
                                "HEAL" -> engine.fullHeal()
                                "STYLE" -> overlay = ActiveOverlay.CREATOR
                                "MAP" -> overlay = ActiveOverlay.MAP
                            }
                        }
                ) {
                    Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                        Text(npc.name.uppercase(), style = MaterialTheme.typography.labelLarge, color = VoidObsidian, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            // Bottom-Right: Skills + Dash + Crystal + Attack/Mine
            Column(
                modifier = Modifier.align(Alignment.BottomEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row of 3 Weapon Class Skills + Crystal
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    classSkills.forEach { sk ->
                        SkillCircleBtn(
                            skill = sk,
                            cdMs = engine.skillCooldowns[sk.id] ?: 0L,
                            spReady = engine.playerSp >= sk.spCost,
                            onClick = { engine.performSkill(sk) }
                        )
                    }
                    // Crystal heal
                    Surface(
                        shape = CircleShape,
                        color = DeepSlate.copy(alpha = 0.9f),
                        border = BorderStroke(1.5.dp, if (save.crystals > 0) HpEmerald else HoloBorder),
                        modifier = Modifier
                            .size(50.dp)
                            .clickable { engine.useCrystal() }
                            .testTag("world_heal_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(Icons.Filled.Healing, contentDescription = "Лечение", tint = HpEmerald, modifier = Modifier.size(18.dp))
                            Text("${save.crystals}", style = MaterialTheme.typography.labelSmall, color = HpEmerald, fontSize = 10.sp)
                        }
                    }
                }

                // Dash + Primary Attack / Mine
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = DeepSlate.copy(alpha = 0.9f),
                        border = BorderStroke(1.5.dp, if (engine.dashCooldownMs == 0L) HoloCyan else HoloBorder),
                        modifier = Modifier
                            .size(56.dp)
                            .clickable { engine.performDash() }
                            .testTag("world_dash_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.DirectionsRun, contentDescription = "Рывок", tint = HoloCyan, modifier = Modifier.size(26.dp))
                        }
                    }

                    val miningTarget = engine.nearbyOre
                    val btnColor = if (miningTarget != null) AincradGold else weaponClass.accentColor
                    Surface(
                        shape = CircleShape,
                        color = btnColor,
                        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .size(72.dp)
                            .clickable { engine.performPrimaryAction() }
                            .testTag("world_action_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(
                                imageVector = if (miningTarget != null) Icons.Filled.Landscape else Icons.Filled.Bolt,
                                contentDescription = if (miningTarget != null) "Добывать" else "Атака",
                                tint = VoidObsidian,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = if (miningTarget != null) "ДОБЫТЬ" else weaponClass.shortName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = VoidObsidian,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }

        // Active Floating Modals
        when (overlay) {
            ActiveOverlay.CREATOR -> CharacterCreatorOverlay(
                save = save,
                isFirstTime = !save.characterCreated,
                onDismiss = { overlay = ActiveOverlay.NONE },
                onSave = { name, style, hairHex, skinHex, eyeHex, cloakHex, starterClass ->
                    val updated = viewModel.applyAppearance(save, name, style, hairHex, skinHex, eyeHex, cloakHex, starterClass)
                    engine.syncExternalSave(updated)
                    overlay = ActiveOverlay.NONE
                }
            )
            ActiveOverlay.STATS -> StatsOverlay(
                save = save,
                onSpendStat = { key ->
                    viewModel.spendStatPoint(save, key)?.let { engine.syncExternalSave(it) }
                },
                onClose = { overlay = ActiveOverlay.NONE }
            )
            ActiveOverlay.FORGE -> ForgeOverlay(
                save = save,
                onCraft = { gear ->
                    viewModel.craftGear(save, gear)?.let { engine.syncExternalSave(it) }
                },
                onUpgrade = { gear ->
                    viewModel.upgradeGear(save, gear)?.let { engine.syncExternalSave(it) }
                },
                onBuyCrystal = { qty, cost ->
                    viewModel.buyCrystal(save, qty, cost)?.let { engine.syncExternalSave(it) }
                },
                onClose = { overlay = ActiveOverlay.NONE }
            )
            ActiveOverlay.INVENTORY -> InventoryOverlay(
                save = save,
                onEquip = { gear ->
                    viewModel.equipGear(save, gear)?.let { engine.syncExternalSave(it) }
                },
                onClose = { overlay = ActiveOverlay.NONE }
            )
            ActiveOverlay.MAP -> MapOverlay(
                currentZone = engine.currentZone.zone,
                onTravel = { zone ->
                    engine.loadZone(zone)
                    overlay = ActiveOverlay.NONE
                },
                onClose = { overlay = ActiveOverlay.NONE }
            )
            ActiveOverlay.ACCOUNT -> AccountOverlay(
                save = save,
                onSignOut = onSignOut,
                onClose = { overlay = ActiveOverlay.NONE }
            )
            ActiveOverlay.NONE -> Unit
        }
    }
}

@Composable
private fun HudIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    Box {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = DeepSlate.copy(alpha = 0.86f),
            border = BorderStroke(1.dp, if (badgeCount > 0) AincradGold else HoloBorder)
        ) {
            IconButton(onClick = onClick) {
                Icon(icon, contentDescription = description, tint = if (badgeCount > 0) AincradGold else HoloCyan, modifier = Modifier.size(22.dp))
            }
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(HpCrimson),
                contentAlignment = Alignment.Center
            ) {
                Text("$badgeCount", style = MaterialTheme.typography.labelSmall, color = Color.White, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun SkillCircleBtn(
    skill: ClassSkillDef,
    cdMs: Long,
    spReady: Boolean,
    onClick: () -> Unit
) {
    val enabled = cdMs == 0L && spReady
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (enabled) skill.accentColor.copy(alpha = 0.24f) else DeepSlate.copy(alpha = 0.82f),
        border = BorderStroke(1.5.dp, if (enabled) skill.accentColor else HoloBorder.copy(alpha = 0.4f)),
        modifier = Modifier
            .height(50.dp)
            .width(66.dp)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(
                text = skill.name,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) skill.accentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                maxLines = 1
            )
            Text(
                text = if (cdMs > 0L) "${(cdMs / 1000f + 0.1f).toInt()}с" else "${skill.spCost} SP",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
private fun VirtualJoystick(
    modifier: Modifier = Modifier,
    onMove: (Float, Float) -> Unit
) {
    val sizeDp = 122.dp
    val maxRadiusPx = with(LocalDensity.current) { 38.dp.toPx() }
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(DeepSlate.copy(alpha = 0.55f))
            .border(1.5.dp, HoloCyan.copy(alpha = 0.55f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { },
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val next = knobOffset + dragAmount
                        val dist = hypot(next.x, next.y)
                        val clamped = if (dist > maxRadiusPx) {
                            Offset(next.x / dist * maxRadiusPx, next.y / dist * maxRadiusPx)
                        } else next
                        knobOffset = clamped
                        onMove(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = HoloCyan.copy(alpha = 0.85f),
                radius = 22.dp.toPx(),
                center = center + knobOffset
            )
            drawCircle(
                color = VoidObsidian.copy(alpha = 0.45f),
                radius = 12.dp.toPx(),
                center = center + knobOffset
            )
        }
    }
}
