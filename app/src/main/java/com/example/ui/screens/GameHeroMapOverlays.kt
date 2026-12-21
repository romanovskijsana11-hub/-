package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.LocationOn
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.GameDatabase
import com.example.game.HeroSave
import com.example.game.ZoneId
import com.example.ui.theme.AincradGold
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HpCrimson
import com.example.ui.theme.HpEmerald
import com.example.ui.theme.VoidObsidian

@Composable
fun StatsOverlay(
    save: HeroSave,
    onSpendStat: (String) -> Unit,
    onClose: () -> Unit
) {
    val weapon = GameDatabase.gearById(save.equippedWeaponId) ?: GameDatabase.allGear.first()
    val wClass = weapon.weaponClass ?: com.example.game.WeaponClass.SWORD
    val skills = GameDatabase.skillsForWeapon(wClass)
    val minerSpeedPct = ((1f / GameDatabase.minerSpeedMultiplier(save.minerLevel) - 1f) * 100).toInt()
    val minerDoublePct = GameDatabase.minerDoubleDropChance(save.minerLevel)
    val minerXpNeed = GameDatabase.minerXpForNextLevel(save.minerLevel)

    OverlayFrame(
        title = "ХАРАКТЕРИСТИКИ И НАВЫКИ · УР. ${save.level}",
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Свободных очков: ${save.statPoints}",
                    style = MaterialTheme.typography.titleMedium,
                    color = AincradGold
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    ) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // Left: 5 Allocatable Attributes
            Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StatAllocRow("Ловкость (AGI)", save.statAgi, "Бег ${"%.1f".format(GameDatabase.computeMoveSpeed(save))} · Атака ${GameDatabase.computeAttackIntervalMs(save, wClass)}мс", HoloCyan, save.statPoints > 0) { onSpendStat("AGI") }
                StatAllocRow("Сила (STR)", save.statStr, "Урон: ${GameDatabase.computeAttackDamage(save)}", HpCrimson, save.statPoints > 0) { onSpendStat("STR") }
                StatAllocRow("Удача (LUCK)", save.statLuck, "Крит ${GameDatabase.computeCritChance(save)}% · Дроп +${GameDatabase.computeDropChanceBonus(save)}%", AincradGold, save.statPoints > 0) { onSpendStat("LUCK") }
                StatAllocRow("Защита (DEF)", save.statDef, "Броня: ${GameDatabase.computeDefense(save)}", Color(0xFF60A5FA), save.statPoints > 0) { onSpendStat("DEF") }
                StatAllocRow("Живучесть (VIT)", save.statVit, "Макс. HP: ${GameDatabase.computeMaxHp(save)}", HpEmerald, save.statPoints > 0) { onSpendStat("VIT") }
            }

            // Right: Miner Skill + Weapon Class Skills
            Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GlassPanel,
                    border = BorderStroke(1.dp, AincradGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("НАВЫК ШАХТЁРА · УР. ${save.minerLevel}", style = MaterialTheme.typography.titleMedium, color = AincradGold)
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (save.minerXp.toFloat() / minerXpNeed.toFloat()).coerceIn(0f, 1f) },
                            color = AincradGold,
                            trackColor = VoidObsidian,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Скорость копания: +$minerSpeedPct%   ·   Шанс x2 дропа: $minerDoublePct%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Добыто руды всего: ${save.oresMined}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text("НАВЫКИ КЛАССА: ${wClass.displayName.uppercase()}", style = MaterialTheme.typography.titleMedium, color = wClass.accentColor)
                skills.forEach { sk ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GlassPanel,
                        border = BorderStroke(1.dp, sk.accentColor.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(sk.name, style = MaterialTheme.typography.titleMedium, color = sk.accentColor)
                                Text("Ударов: ${sk.hitCount} · Множ. x${sk.damageMult} · SP: ${sk.spCost}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("КД ${sk.cooldownMs / 1000f}с", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatAllocRow(
    label: String,
    value: Long,
    effect: String,
    accent: Color,
    canAdd: Boolean,
    onAdd: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = GlassPanel,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("$label: $value", style = MaterialTheme.typography.titleMedium, color = accent)
                Text(effect, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = onAdd,
                enabled = canAdd,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = VoidObsidian),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Увеличить $label", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun MapOverlay(
    currentZone: ZoneId,
    onTravel: (ZoneId) -> Unit,
    onClose: () -> Unit
) {
    OverlayFrame(
        title = "КАРТА МИРА АЙНКРАДА · ТЕЛЕПОРТ",
        trailing = {
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(ZoneId.entries) { zone ->
                val isHere = zone == currentZone
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GlassPanel,
                    border = BorderStroke(if (isHere) 2.dp else 1.dp, if (isHere) HoloCyan else zone.accentColor.copy(alpha = 0.55f))
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = zone.accentColor, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(zone.displayName, style = MaterialTheme.typography.titleMedium, color = zone.accentColor, maxLines = 1)
                        }
                        Text("Рек. ур. ${zone.recLevel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(
                            onClick = { onTravel(zone) },
                            enabled = !isHere,
                            colors = ButtonDefaults.buttonColors(containerColor = if (isHere) HoloBorder else HoloCyan, contentColor = VoidObsidian),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(40.dp)
                        ) {
                            Text(if (isHere) "ВЫ ЗДЕСЬ" else "ТЕЛЕПОРТ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountOverlay(
    save: HeroSave,
    onSignOut: () -> Unit,
    onClose: () -> Unit
) {
    OverlayFrame(
        title = "ПРОФИЛЬ И АККАУНТ",
        trailing = {
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GlassPanel,
                border = BorderStroke(1.dp, HoloCyan.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CloudDone, contentDescription = null, tint = HpEmerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Облачное сохранение синхронизировано", style = MaterialTheme.typography.labelMedium, color = HpEmerald)
                        }
                        Text("${save.characterName} · Уровень ${save.level}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        MiniCounter("Мобы", "${save.monstersDefeated}", HoloCyan)
                        MiniCounter("Руда", "${save.oresMined}", AincradGold)
                        MiniCounter("Боссы", "${save.bossesDefeated}", HpCrimson)
                        MiniCounter("Данж", "Эт. ${save.highestDungeonFloor}", HpEmerald)
                    }
                }
            }
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, HpCrimson),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = HpCrimson)
                Spacer(Modifier.width(8.dp))
                Text("ВЫЙТИ ИЗ АККАУНТА GOOGLE", style = MaterialTheme.typography.labelLarge, color = HpCrimson)
            }
        }
    }
}

@Composable
private fun MiniCounter(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
