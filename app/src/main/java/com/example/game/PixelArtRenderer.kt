package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.abs
import kotlin.math.sin

object PixelArtRenderer {

    fun parseHex(hex: String, fallback: Color = Color(0xFF29E3FF)): Color = try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }

    fun DrawScope.renderWorld(
        engine: WorldEngine,
        tilePx: Float
    ) {
        val zone = engine.currentZone
        val mapPixelW = zone.width * tilePx
        val mapPixelH = zone.height * tilePx

        val camX = (engine.playerX * tilePx - size.width / 2f)
            .coerceIn(0f, (mapPixelW - size.width).coerceAtLeast(0f))
        val camY = (engine.playerY * tilePx - size.height / 2f)
            .coerceIn(0f, (mapPixelH - size.height).coerceAtLeast(0f))

        val offsetX = if (mapPixelW < size.width) (size.width - mapPixelW) / 2f else -camX
        val offsetY = if (mapPixelH < size.height) (size.height - mapPixelH) / 2f else -camY

        val minTx = ((-offsetX) / tilePx).toInt().coerceAtLeast(0)
        val maxTx = (((-offsetX) + size.width) / tilePx).toInt().coerceAtMost(zone.width - 1)
        val minTy = ((-offsetY) / tilePx).toInt().coerceAtLeast(0)
        val maxTy = (((-offsetY) + size.height) / tilePx).toInt().coerceAtMost(zone.height - 1)

        // 1. Tile layer
        for (ty in minTy..maxTy) {
            for (tx in minTx..maxTx) {
                val px = offsetX + tx * tilePx
                val py = offsetY + ty * tilePx
                drawTile(zone.tiles[ty][tx], px, py, tilePx, tx, ty, engine.worldTime)
            }
        }

        // 2. Portals (glowing cyan pixel rings)
        zone.portals.forEach { p ->
            val cx = offsetX + (p.x + 0.5f) * tilePx
            val cy = offsetY + (p.y + 0.5f) * tilePx
            val pulse = 0.8f + 0.2f * sin(engine.worldTime * 4f)
            drawRect(
                color = Color(0xFF29E3FF).copy(alpha = 0.24f * pulse),
                topLeft = Offset(cx - tilePx * 0.52f, cy - tilePx * 0.52f),
                size = Size(tilePx * 1.04f, tilePx * 1.04f)
            )
            drawRect(
                color = Color(0xFF29E3FF).copy(alpha = 0.85f),
                topLeft = Offset(cx - tilePx * 0.4f, cy - tilePx * 0.4f),
                size = Size(tilePx * 0.8f, tilePx * 0.8f),
                style = Stroke(width = tilePx * 0.08f)
            )
            drawRect(
                color = Color(0xFFFFFFFF).copy(alpha = 0.7f * pulse),
                topLeft = Offset(cx - tilePx * 0.14f, cy - tilePx * 0.14f),
                size = Size(tilePx * 0.28f, tilePx * 0.28f)
            )
        }

        // 3. Ore veins
        engine.ores.forEach { ore ->
            val px = offsetX + ore.x * tilePx
            val py = offsetY + ore.y * tilePx
            drawOreNode(ore, px, py, tilePx, engine.activeMiningNodeId == ore.id, engine.miningProgressMs, engine.miningRequiredMs, engine.worldTime)
        }

        // 4. NPCs (Town)
        zone.npcs.forEach { npc ->
            val cx = offsetX + npc.x * tilePx
            val cy = offsetY + npc.y * tilePx
            drawNpcSprite(npc, cx, cy, tilePx, engine.worldTime)
        }

        // 5. Mobs & Bosses
        engine.mobs.forEach { mob ->
            if (!mob.dead) {
                val cx = offsetX + mob.x * tilePx
                val cy = offsetY + mob.y * tilePx
                drawMobSprite(mob, cx, cy, tilePx)
            }
        }

        // 6. Player Hero Sprite
        val pCx = offsetX + engine.playerX * tilePx
        val pCy = offsetY + engine.playerY * tilePx
        drawHeroSprite(
            save = engine.save,
            cx = pCx,
            cy = pCy,
            unit = tilePx,
            facing = engine.facing,
            walkPhase = engine.walkAnim,
            isMoving = engine.isMoving,
            swingActive = engine.swingVisualMs > 0L,
            pickaxeActive = engine.pickaxeSwingMs > 0L,
            aimAngleRad = engine.aimAngleRad,
            invulnBlink = engine.invulnMs > 0L && ((engine.invulnMs / 60L) % 2L == 0L)
        )

        // 7. Slash & Skill VFX
        engine.slashes.forEach { s ->
            val alpha = (s.lifeMs.toFloat() / s.maxLifeMs.toFloat()).coerceIn(0f, 1f)
            val sx = offsetX + s.x * tilePx
            val sy = offsetY + s.y * tilePx
            val r = s.rangeTiles * tilePx
            val deg = Math.toDegrees(s.angleRad.toDouble()).toFloat()
            if (s.isThrust) {
                rotate(degrees = deg, pivot = Offset(sx, sy)) {
                    drawRect(
                        color = s.color.copy(alpha = alpha * 0.9f),
                        topLeft = Offset(sx, sy - tilePx * 0.16f),
                        size = Size(r, tilePx * 0.32f)
                    )
                    drawRect(
                        color = Color.White.copy(alpha = alpha),
                        topLeft = Offset(sx + r * 0.25f, sy - tilePx * 0.07f),
                        size = Size(r * 0.78f, tilePx * 0.14f)
                    )
                }
            } else {
                drawArc(
                    color = s.color.copy(alpha = alpha * 0.85f),
                    startAngle = deg - s.arcDeg / 2f,
                    sweepAngle = s.arcDeg,
                    useCenter = false,
                    topLeft = Offset(sx - r * 0.82f, sy - r * 0.82f),
                    size = Size(r * 1.64f, r * 1.64f),
                    style = Stroke(width = tilePx * 0.24f)
                )
                drawArc(
                    color = Color.White.copy(alpha = alpha),
                    startAngle = deg - s.arcDeg / 2f,
                    sweepAngle = s.arcDeg,
                    useCenter = false,
                    topLeft = Offset(sx - r * 0.82f, sy - r * 0.82f),
                    size = Size(r * 1.64f, r * 1.64f),
                    style = Stroke(width = tilePx * 0.08f)
                )
            }
        }

        // 8. Pixel particles
        engine.particles.forEach { p ->
            val alpha = (p.lifeMs.toFloat() / p.maxLifeMs.toFloat()).coerceIn(0f, 1f)
            val sz = p.size * tilePx
            drawRect(
                color = p.color.copy(alpha = alpha),
                topLeft = Offset(offsetX + p.x * tilePx - sz / 2f, offsetY + p.y * tilePx - sz / 2f),
                size = Size(sz, sz)
            )
        }
    }

    private fun DrawScope.drawTile(
        kind: TileKind,
        x: Float,
        y: Float,
        s: Float,
        tx: Int,
        ty: Int,
        time: Float
    ) {
        val checker = ((tx + ty) % 2 == 0)
        val p = s / 8f
        when (kind) {
            TileKind.GRASS -> {
                drawRect(if (checker) Color(0xFF1B4332) else Color(0xFF214E3A), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                if ((tx * 7 + ty * 13) % 5 == 0) {
                    drawRect(Color(0xFF2D6A4F), Offset(x + p * 2, y + p * 3), Size(p, p * 2))
                    drawRect(Color(0xFF40916C), Offset(x + p * 5, y + p * 5), Size(p, p))
                }
            }
            TileKind.FLOWERS -> {
                drawRect(Color(0xFF1E4A36), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                drawRect(Color(0xFFF5C451), Offset(x + p * 2, y + p * 2), Size(p, p))
                drawRect(Color(0xFF29E3FF), Offset(x + p * 5, y + p * 4), Size(p, p))
                drawRect(Color(0xFFF472B6), Offset(x + p * 3, y + p * 6), Size(p, p))
            }
            TileKind.DIRT -> {
                drawRect(if (checker) Color(0xFF6C4F3D) else Color(0xFF644838), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                if ((tx + ty * 3) % 4 == 0) {
                    drawRect(Color(0xFF83604B), Offset(x + p * 2, y + p * 5), Size(p * 2, p))
                }
            }
            TileKind.COBBLE -> {
                drawRect(Color(0xFF334155), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                drawRect(if (checker) Color(0xFF475569) else Color(0xFF3F4E63), Offset(x + p * 0.5f, y + p * 0.5f), Size(p * 3, p * 3))
                drawRect(Color(0xFF475569), Offset(x + p * 4, y + p * 4), Size(p * 3.5f, p * 3))
            }
            TileKind.WOOD_FLOOR -> {
                drawRect(if (ty % 2 == 0) Color(0xFF5B3A29) else Color(0xFF4F3222), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                drawRect(Color(0xFF3E2619), Offset(x, y + s - p * 0.5f), Size(s, p * 0.5f))
            }
            TileKind.TREE -> {
                drawRect(Color(0xFF1B4332), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                // Trunk
                drawRect(Color(0xFF4A2E1B), Offset(x + p * 3, y + p * 5), Size(p * 2, p * 3))
                // Leafy pixel canopy
                drawRect(Color(0xFF0B2E22), Offset(x + p, y + p), Size(p * 6, p * 5))
                drawRect(Color(0xFF15803D), Offset(x + p, y + p * 0.6f), Size(p * 6, p * 4))
                drawRect(Color(0xFF22C55E), Offset(x + p * 2, y + p), Size(p * 3, p * 2))
            }
            TileKind.WATER -> {
                val shift = sin(time * 2.5f + tx).toFloat() * p * 0.4f
                drawRect(Color(0xFF0C4A6E), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                drawRect(Color(0xFF0284C7), Offset(x + p + shift, y + p * 2), Size(p * 4, p))
                drawRect(Color(0xFF38BDF8), Offset(x + p * 3 - shift, y + p * 5), Size(p * 3, p))
            }
            TileKind.STONE_WALL -> {
                drawRect(Color(0xFF1E293B), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                drawRect(Color(0xFF475569), Offset(x, y), Size(s, p * 5))
                drawRect(Color(0xFF334155), Offset(x + p, y + p), Size(p * 3, p * 2))
                drawRect(Color(0xFF64748B), Offset(x + p * 4.5f, y + p * 2.5f), Size(p * 2.5f, p * 2))
            }
            TileKind.MINE_FLOOR -> {
                drawRect(if (checker) Color(0xFF1F2430) else Color(0xFF1B202B), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                if ((tx * 5 + ty * 3) % 6 == 0) {
                    drawRect(Color(0xFF30384A), Offset(x + p * 2, y + p * 3), Size(p * 2, p))
                }
            }
            TileKind.MINE_WALL -> {
                drawRect(Color(0xFF0F141D), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                drawRect(Color(0xFF2D3748), Offset(x + p * 0.5f, y + p * 0.5f), Size(p * 7, p * 5))
                drawRect(Color(0xFF3B475C), Offset(x + p * 1.5f, y + p), Size(p * 3, p * 2))
            }
            TileKind.DUNGEON_FLOOR -> {
                drawRect(if (checker) Color(0xFF1A1F33) else Color(0xFF161B2C), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                drawRect(Color(0xFF252D47), Offset(x + p, y + p), Size(p * 6, p * 6), style = Stroke(width = 1f))
            }
            TileKind.DUNGEON_WALL -> {
                drawRect(Color(0xFF0B0E1A), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                drawRect(Color(0xFF312E59), Offset(x + p * 0.5f, y + p * 0.5f), Size(p * 7, p * 5))
                drawRect(Color(0xFF4C4882), Offset(x + p, y + p), Size(p * 2.5f, p * 1.5f))
            }
            TileKind.TORCH -> {
                drawRect(Color(0xFF1F2430), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                val flicker = 0.85f + 0.15f * sin(time * 9f + tx)
                drawCircle(Color(0xFFF59E0B).copy(alpha = 0.25f * flicker), radius = s * 0.8f, center = Offset(x + s / 2f, y + s / 2f))
                drawRect(Color(0xFF78350F), Offset(x + p * 3.5f, y + p * 3.5f), Size(p, p * 4))
                drawRect(Color(0xFFF5C451), Offset(x + p * 2.8f, y + p * 2), Size(p * 2.4f, p * 2))
            }
            TileKind.ANVIL -> {
                drawRect(Color(0xFF4F3222), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                drawRect(Color(0xFF1E293B), Offset(x + p, y + p * 3), Size(p * 6, p * 4))
                drawRect(Color(0xFF64748B), Offset(x + p * 0.5f, y + p * 2), Size(p * 7, p * 2))
                drawRect(Color(0xFFFF6B4A).copy(alpha = 0.7f), Offset(x + p * 3, y + p * 1.2f), Size(p * 2, p))
            }
            TileKind.FOUNTAIN -> {
                drawRect(Color(0xFF334155), Offset(x, y), Size(s + 0.5f, s + 0.5f))
                drawRect(Color(0xFFCBD5E1), Offset(x + p * 0.5f, y + p * 0.5f), Size(p * 7, p * 7))
                val glow = 0.7f + 0.3f * sin(time * 3f)
                drawRect(Color(0xFF29E3FF).copy(alpha = glow), Offset(x + p * 1.5f, y + p * 1.5f), Size(p * 5, p * 5))
                drawRect(Color.White.copy(alpha = 0.8f), Offset(x + p * 3, y + p * 2.5f), Size(p * 2, p * 2))
            }
        }
    }

    private fun DrawScope.drawOreNode(
        ore: OreNodeEntity,
        x: Float,
        y: Float,
        s: Float,
        isMiningThis: Boolean,
        progressMs: Long,
        requiredMs: Long,
        time: Float
    ) {
        val p = s / 8f
        if (ore.depleted) {
            drawRect(Color(0xFF272E3B), Offset(x + p * 2, y + p * 5), Size(p * 4, p * 2))
            return
        }
        val shimmer = 0.85f + 0.15f * sin(time * 4f + ore.id)
        if (ore.resource == ResourceId.WOOD) {
            drawRect(Color(0xFF4A2E1B), Offset(x + p * 2.5f, y + p * 3.5f), Size(p * 3, p * 4))
            drawRect(Color(0xFF9E6B43), Offset(x + p * 1.5f, y + p * 1.5f), Size(p * 5, p * 3))
            drawRect(Color(0xFF22C55E), Offset(x + p * 2, y + p), Size(p * 4, p * 2))
        } else {
            // Base rock mound
            drawRect(Color(0xFF334155), Offset(x + p, y + p * 3), Size(p * 6, p * 4))
            drawRect(Color(0xFF475569), Offset(x + p * 2, y + p * 1.5f), Size(p * 4, p * 3))
            // Glowing mineral crystals
            drawRect(ore.resource.color.copy(alpha = shimmer), Offset(x + p * 2, y + p * 2), Size(p * 2, p * 2))
            drawRect(ore.resource.color.copy(alpha = shimmer), Offset(x + p * 4.5f, y + p * 3.5f), Size(p * 1.8f, p * 1.8f))
            drawRect(Color.White.copy(alpha = 0.65f * shimmer), Offset(x + p * 2.2f, y + p * 2.2f), Size(p * 0.9f, p * 0.9f))
        }
        if (isMiningThis && requiredMs > 0L) {
            val pct = (progressMs.toFloat() / requiredMs.toFloat()).coerceIn(0f, 1f)
            drawRect(Color(0xFF070C16), Offset(x + p * 0.5f, y - p * 1.2f), Size(s - p, p * 1.3f))
            drawRect(Color(0xFFF5C451), Offset(x + p * 0.7f, y - p), Size((s - p * 1.4f) * pct, p * 0.9f))
        }
    }

    private fun DrawScope.drawNpcSprite(npc: NpcDef, cx: Float, cy: Float, s: Float, time: Float) {
        val bob = sin(time * 2.5f + npc.x) * s * 0.03f
        val p = s / 10f
        // Indicator ring
        drawCircle(parseHex(npc.cloakHex).copy(alpha = 0.25f), radius = s * 0.45f, center = Offset(cx, cy + p))
        // Body
        drawRect(parseHex(npc.cloakHex), Offset(cx - p * 2.5f, cy - p + bob), Size(p * 5, p * 4.5f))
        // Head
        drawRect(Color(0xFFF2C9A0), Offset(cx - p * 2, cy - p * 4.2f + bob), Size(p * 4, p * 3.2f))
        // Hair/Hat
        drawRect(Color(0xFFE2E8F0), Offset(cx - p * 2.2f, cy - p * 5f + bob), Size(p * 4.4f, p * 1.6f))
        // Floating quest marker
        drawRect(Color(0xFFF5C451), Offset(cx - p * 0.6f, cy - p * 7.2f + bob * 1.5f), Size(p * 1.2f, p * 1.2f))
    }

    private fun DrawScope.drawMobSprite(mob: MobEntity, cx: Float, cy: Float, s: Float) {
        val scale = mob.kind.radius * 2.15f * s
        val p = scale / 8f
        val bob = abs(sin(mob.animTime)) * p * 0.6f
        val bodyColor = if (mob.hurtFlashMs > 0L) Color.White else mob.kind.bodyColor
        val accent = if (mob.hurtFlashMs > 0L) Color.White else mob.kind.accentColor

        // Telegraph danger circle on ground
        if (mob.telegraphMs > 0L) {
            drawCircle(
                color = Color(0xFFFF3B5C).copy(alpha = 0.35f),
                radius = scale * 0.78f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color(0xFFFF3B5C),
                radius = scale * 0.78f,
                center = Offset(cx, cy),
                style = Stroke(width = 3f)
            )
        }

        // Shadow
        drawRect(Color.Black.copy(alpha = 0.35f), Offset(cx - p * 3, cy + p * 2.6f), Size(p * 6, p * 1.3f))

        // Pixel silhouette per mob family
        when (mob.kind) {
            MobKind.SLIME -> {
                drawRect(bodyColor, Offset(cx - p * 3, cy - p * 1.5f - bob), Size(p * 6, p * 4))
                drawRect(accent, Offset(cx - p * 2, cy - p * 2.3f - bob), Size(p * 4, p * 1.2f))
                drawRect(Color(0xFF070C16), Offset(cx - p * 1.6f, cy - p * 0.2f - bob), Size(p, p))
                drawRect(Color(0xFF070C16), Offset(cx + p * 0.6f, cy - p * 0.2f - bob), Size(p, p))
            }
            MobKind.BOSS_KOBOLD, MobKind.BOSS_NERIUS, MobKind.BOSS_GLEAM -> {
                // Boss aura
                drawCircle(accent.copy(alpha = 0.20f), radius = scale * 0.65f, center = Offset(cx, cy))
                // Armored torso & legs
                drawRect(bodyColor, Offset(cx - p * 2.8f, cy - p * 2 - bob), Size(p * 5.6f, p * 5))
                drawRect(Color(0xFF1E293B), Offset(cx - p * 2.4f, cy - p * 1.5f - bob), Size(p * 4.8f, p * 2.2f))
                // Head & horns
                drawRect(bodyColor, Offset(cx - p * 2.2f, cy - p * 4.6f - bob), Size(p * 4.4f, p * 2.8f))
                drawRect(accent, Offset(cx - p * 3.4f, cy - p * 5.8f - bob), Size(p * 1.4f, p * 2f))
                drawRect(accent, Offset(cx + p * 2.0f, cy - p * 5.8f - bob), Size(p * 1.4f, p * 2f))
                // Glowing eyes
                drawRect(Color(0xFFFDE047), Offset(cx - p * 1.2f, cy - p * 3.4f - bob), Size(p * 0.9f, p * 0.8f))
                drawRect(Color(0xFFFDE047), Offset(cx + p * 0.3f, cy - p * 3.4f - bob), Size(p * 0.9f, p * 0.8f))
                // Boss giant weapon
                drawRect(accent, Offset(cx + p * 3.0f, cy - p * 4.0f - bob), Size(p * 1.1f, p * 6.5f))
            }
            else -> {
                // Humanoid / beast mobs
                drawRect(bodyColor, Offset(cx - p * 2.4f, cy - p * 1.8f - bob), Size(p * 4.8f, p * 4.2f))
                drawRect(accent, Offset(cx - p * 1.8f, cy - p * 3.8f - bob), Size(p * 3.6f, p * 2.4f))
                drawRect(Color(0xFF070C16), Offset(cx - p * 1.1f, cy - p * 2.9f - bob), Size(p * 0.8f, p * 0.8f))
                drawRect(Color(0xFF070C16), Offset(cx + p * 0.3f, cy - p * 2.9f - bob), Size(p * 0.8f, p * 0.8f))
            }
        }

        // HP bar above mob
        if (!mob.kind.isBoss && mob.hp < mob.maxHp) {
            val pct = (mob.hp.toFloat() / mob.maxHp.toFloat()).coerceIn(0f, 1f)
            drawRect(Color(0xFF070C16), Offset(cx - p * 3, cy - p * 5.6f), Size(p * 6, p * 0.9f))
            drawRect(
                color = if (pct > 0.5f) Color(0xFF2EE68B) else if (pct > 0.2f) Color(0xFFFFB52E) else Color(0xFFFF3B5C),
                topLeft = Offset(cx - p * 2.8f, cy - p * 5.4f),
                size = Size(p * 5.6f * pct, p * 0.55f)
            )
        }
    }

    fun DrawScope.drawHeroSprite(
        save: HeroSave,
        cx: Float,
        cy: Float,
        unit: Float,
        facing: FacingDir,
        walkPhase: Float,
        isMoving: Boolean,
        swingActive: Boolean,
        pickaxeActive: Boolean,
        aimAngleRad: Float,
        invulnBlink: Boolean = false
    ) {
        val p = unit / 10f
        val alpha = if (invulnBlink) 0.55f else 1f
        val legSwing = if (isMoving) sin(walkPhase) * p * 1.2f else 0f
        val bob = if (isMoving) abs(sin(walkPhase)) * p * 0.5f else sin(walkPhase * 0.2f) * p * 0.1f

        val skin = parseHex(save.skinColor, Color(0xFFF2C9A0))
        val hair = parseHex(save.hairColor, Color(0xFF1E293B))
        val eye = parseHex(save.eyeColor, Color(0xFF29E3FF))
        val cloak = parseHex(save.cloakColor, Color(0xFF0F172A))
        val armorColor = GameDatabase.gearById(save.equippedArmorId)?.primaryColor ?: cloak
        val helm = GameDatabase.gearById(save.equippedHelmetId)
        val shield = if (GameDatabase.canEquipShield(save)) GameDatabase.gearById(save.equippedShieldId) else null
        val weapon = GameDatabase.gearById(save.equippedWeaponId) ?: GameDatabase.allGear.first()

        // Shadow
        drawRect(Color.Black.copy(alpha = 0.4f), Offset(cx - p * 2.8f, cy + p * 3.4f), Size(p * 5.6f, p * 1.2f))

        // Boots / animated legs
        drawRect(Color(0xFF1E293B).copy(alpha = alpha), Offset(cx - p * 2.0f, cy + p * 1.8f + legSwing * 0.6f), Size(p * 1.6f, p * 2.0f))
        drawRect(Color(0xFF1E293B).copy(alpha = alpha), Offset(cx + p * 0.4f, cy + p * 1.8f - legSwing * 0.6f), Size(p * 1.6f, p * 2.0f))

        // Cloak & armored torso
        drawRect(cloak.copy(alpha = alpha), Offset(cx - p * 2.8f, cy - p * 1.2f - bob), Size(p * 5.6f, p * 3.8f))
        drawRect(armorColor.copy(alpha = alpha), Offset(cx - p * 2.1f, cy - p * 1.0f - bob), Size(p * 4.2f, p * 2.9f))
        // Cyan belt trim
        drawRect(Color(0xFF29E3FF).copy(alpha = 0.7f * alpha), Offset(cx - p * 2.1f, cy + p * 1.2f - bob), Size(p * 4.2f, p * 0.5f))

        // Head
        drawRect(skin.copy(alpha = alpha), Offset(cx - p * 2.2f, cy - p * 4.8f - bob), Size(p * 4.4f, p * 3.6f))

        // Eyes (only when not facing UP)
        if (facing != FacingDir.UP) {
            val exShift = when (facing) {
                FacingDir.LEFT -> -p * 0.6f
                FacingDir.RIGHT -> p * 0.6f
                else -> 0f
            }
            drawRect(eye.copy(alpha = alpha), Offset(cx - p * 1.2f + exShift, cy - p * 2.8f - bob), Size(p * 0.85f, p * 0.9f))
            drawRect(eye.copy(alpha = alpha), Offset(cx + p * 0.35f + exShift, cy - p * 2.8f - bob), Size(p * 0.85f, p * 0.9f))
        }

        // Hair style (5 distinct pixel hairstyles!)
        when (save.hairStyle.toInt() % 5) {
            0 -> { // Spiky Kirito style
                drawRect(hair.copy(alpha = alpha), Offset(cx - p * 2.6f, cy - p * 5.4f - bob), Size(p * 5.2f, p * 1.8f))
                drawRect(hair.copy(alpha = alpha), Offset(cx - p * 2.8f, cy - p * 4.4f - bob), Size(p * 1.1f, p * 2.6f))
                drawRect(hair.copy(alpha = alpha), Offset(cx + p * 1.7f, cy - p * 4.4f - bob), Size(p * 1.1f, p * 2.6f))
            }
            1 -> { // Long flowing anime hair
                drawRect(hair.copy(alpha = alpha), Offset(cx - p * 2.7f, cy - p * 5.4f - bob), Size(p * 5.4f, p * 2.0f))
                drawRect(hair.copy(alpha = alpha), Offset(cx - p * 2.9f, cy - p * 4.0f - bob), Size(p * 1.2f, p * 4.2f))
                drawRect(hair.copy(alpha = alpha), Offset(cx + p * 1.7f, cy - p * 4.0f - bob), Size(p * 1.2f, p * 4.2f))
            }
            2 -> { // High spiky crest
                drawRect(hair.copy(alpha = alpha), Offset(cx - p * 2.4f, cy - p * 5.2f - bob), Size(p * 4.8f, p * 1.6f))
                drawRect(hair.copy(alpha = alpha), Offset(cx - p * 1.2f, cy - p * 6.5f - bob), Size(p * 2.4f, p * 1.6f))
            }
            3 -> { // Side bangs
                drawRect(hair.copy(alpha = alpha), Offset(cx - p * 2.6f, cy - p * 5.4f - bob), Size(p * 5.2f, p * 2.2f))
                drawRect(hair.copy(alpha = alpha), Offset(cx - p * 2.6f, cy - p * 3.8f - bob), Size(p * 2.2f, p * 1.1f))
            }
            else -> { // Ponytail / headband
                drawRect(hair.copy(alpha = alpha), Offset(cx - p * 2.5f, cy - p * 5.3f - bob), Size(p * 5.0f, p * 1.8f))
                drawRect(Color(0xFF29E3FF).copy(alpha = alpha), Offset(cx - p * 2.6f, cy - p * 4.4f - bob), Size(p * 5.2f, p * 0.7f))
            }
        }

        // Optional equipped helmet accent
        if (helm != null) {
            drawRect(helm.primaryColor.copy(alpha = 0.85f * alpha), Offset(cx - p * 2.6f, cy - p * 5.7f - bob), Size(p * 5.2f, p * 1.1f))
            drawRect(helm.glowColor.copy(alpha = alpha), Offset(cx - p * 0.6f, cy - p * 6.1f - bob), Size(p * 1.2f, p * 1.1f))
        }

        // Equipped Shield on left arm (if weapon class allows shields)
        if (shield != null) {
            drawRect(shield.primaryColor.copy(alpha = alpha), Offset(cx - p * 4.2f, cy - p * 0.6f - bob), Size(p * 1.9f, p * 2.8f))
            drawRect(shield.glowColor.copy(alpha = 0.8f * alpha), Offset(cx - p * 3.7f, cy + p * 0.2f - bob), Size(p * 0.9f, p * 1.2f))
        }

        // Equipped Weapon OR Pickaxe
        val wAngle = Math.toDegrees(aimAngleRad.toDouble()).toFloat() + (if (swingActive || pickaxeActive) -42f else -10f)
        rotate(degrees = wAngle, pivot = Offset(cx + p * 2.2f, cy + p * 0.4f - bob)) {
            if (pickaxeActive) {
                drawRect(Color(0xFF9E6B43), Offset(cx + p * 2.0f, cy - p * 0.2f - bob), Size(p * 4.5f, p * 0.8f))
                drawRect(Color(0xFFCBD5E1), Offset(cx + p * 5.6f, cy - p * 1.8f - bob), Size(p * 1.0f, p * 4.0f))
            } else {
                val (lenP, widP) = when (weapon.weaponClass) {
                    WeaponClass.DAGGER -> 3.6f to 0.8f
                    WeaponClass.KATANA -> 6.6f to 0.7f
                    WeaponClass.SPEAR -> 8.2f to 0.75f
                    WeaponClass.RAPIER -> 6.4f to 0.55f
                    WeaponClass.GREATSWORD -> 7.4f to 1.65f
                    else -> 5.6f to 1.0f
                }
                drawRect(weapon.primaryColor.copy(alpha = alpha), Offset(cx + p * 2.2f, cy - p * (widP / 2f) - bob), Size(p * lenP, p * widP))
                drawRect(weapon.glowColor.copy(alpha = 0.9f * alpha), Offset(cx + p * 2.4f, cy - p * (widP * 0.2f) - bob), Size(p * lenP * 0.9f, p * widP * 0.4f))
                // Crossguard
                drawRect(Color(0xFFF5C451).copy(alpha = alpha), Offset(cx + p * 2.0f, cy - p * 1.1f - bob), Size(p * 0.7f, p * 2.2f))
            }
        }
    }
}
