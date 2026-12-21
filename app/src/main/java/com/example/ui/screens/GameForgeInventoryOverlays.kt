package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.GameDatabase
import com.example.game.GearDef
import com.example.game.GearSlot
import com.example.game.HeroSave
import com.example.game.ResourceId
import com.example.ui.components.ColChip
import com.example.ui.components.CrystalChip
import com.example.ui.theme.AincradGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HpCrimson
import com.example.ui.theme.HpEmerald
import com.example.ui.theme.VoidObsidian

@Composable
fun ForgeOverlay(
    save: HeroSave,
    onCraft: (GearDef) -> Unit,
    onUpgrade: (GearDef) -> Unit,
    onBuyCrystal: (Int, Long) -> Unit,
    onClose: () -> Unit
) {
    var category by remember { mutableStateOf("WEAPON") }
    val items = remember(category, save.ownedGearIds) {
        when (category) {
            "WEAPON" -> GameDatabase.allGear.filter { it.slot == GearSlot.WEAPON && it.recipe.isNotEmpty() }
            "SHIELD" -> GameDatabase.allGear.filter { it.slot == GearSlot.SHIELD && it.recipe.isNotEmpty() }
            "ARMOR" -> GameDatabase.allGear.filter { it.slot == GearSlot.ARMOR && it.recipe.isNotEmpty() }
            "HELMET" -> GameDatabase.allGear.filter { it.slot == GearSlot.HELMET && it.recipe.isNotEmpty() }
            else -> GameDatabase.allGear.filter { save.hasGear(it.id) }
        }
    }

    OverlayFrame(
        title = "КУЗНЯ ТОЛЬБАНЫ · КОВКА И ЗАТОЧКА",
        trailing = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                ColChip(save.col)
                CrystalChip(save.crystals)
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                "WEAPON" to "Оружие (6 классов)",
                "SHIELD" to "Щиты",
                "ARMOR" to "Броня",
                "HELMET" to "Шлемы",
                "UPGRADE" to "Улучшение (+10)"
            ).forEach { (key, label) ->
                val sel = category == key
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (sel) AincradGold else GlassPanel,
                    border = BorderStroke(1.dp, if (sel) AincradGold else HoloBorder),
                    modifier = Modifier.height(42.dp).clickable { category = key }
                ) {
                    Box(Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                        Text(label, style = MaterialTheme.typography.labelSmall, color = if (sel) VoidObsidian else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = { onBuyCrystal(1, 90L) },
                enabled = save.col >= 90L,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, HpEmerald),
                modifier = Modifier.height(42.dp)
            ) {
                Icon(Icons.Filled.Healing, contentDescription = null, tint = HpEmerald, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("+1 крист. (90)", style = MaterialTheme.typography.labelSmall, color = HpEmerald)
            }
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items, key = { it.id }) { gear ->
                if (category == "UPGRADE") {
                    val curUp = save.upgradeOf(gear.id)
                    val cost = GameDatabase.upgradeCostCol(curUp, gear)
                    val (res, resQty) = GameDatabase.upgradeResource(gear)
                    val hasEnough = curUp < 10 && save.col >= cost && save.resourceCount(res) >= resQty
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GlassPanel,
                        border = BorderStroke(1.dp, gear.glowColor.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${gear.name} +$curUp", style = MaterialTheme.typography.titleMedium, color = gear.primaryColor)
                                val statLine = buildString {
                                    if (gear.atk > 0) append("АТК +${gear.atk + curUp * (4 + gear.tier * 3)} ")
                                    if (gear.def > 0) append("ЗАЩ +${gear.def + curUp * 3} ")
                                    if (gear.hpBonus > 0) append("HP +${gear.hpBonus + curUp * 12}")
                                }
                                Text(statLine, style = MaterialTheme.typography.bodyMedium, color = AincradGold)
                                Text(
                                    text = "Нужно: $cost колл., ${res.displayName} ${save.resourceCount(res)}/$resQty",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hasEnough) HpEmerald else HpCrimson
                                )
                            }
                            Button(
                                onClick = { onUpgrade(gear) },
                                enabled = hasEnough,
                                colors = ButtonDefaults.buttonColors(containerColor = AincradGold, contentColor = VoidObsidian),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (curUp >= 10) "МАКС" else "Улучшить +${curUp + 1}", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                } else {
                    val owned = save.hasGear(gear.id)
                    val canCraft = GameDatabase.canCraft(save, gear)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GlassPanel,
                        border = BorderStroke(1.dp, if (owned) HpEmerald.copy(alpha = 0.55f) else gear.glowColor.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(gear.name, style = MaterialTheme.typography.titleMedium, color = gear.primaryColor)
                                    Text(
                                        text = gear.weaponClass?.displayName ?: gear.slot.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HoloCyan
                                    )
                                }
                                val stats = buildString {
                                    if (gear.atk > 0) append("АТК +${gear.atk}  ")
                                    if (gear.def > 0) append("ЗАЩ +${gear.def}  ")
                                    if (gear.hpBonus > 0) append("HP +${gear.hpBonus}  ")
                                    if (gear.critBonus > 0) append("Крит +${gear.critBonus}%")
                                }
                                Text(stats, style = MaterialTheme.typography.bodyMedium, color = AincradGold)
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "${gear.costCol} колл.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (save.col >= gear.costCol) AincradGold else HpCrimson
                                    )
                                    gear.recipe.forEach { (res, qty) ->
                                        val have = save.resourceCount(res)
                                        Text(
                                            text = "${res.displayName} $have/$qty",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (have >= qty) HpEmerald else HpCrimson
                                        )
                                    }
                                }
                            }
                            if (owned) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = HpEmerald, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Есть", style = MaterialTheme.typography.labelLarge, color = HpEmerald)
                                }
                            } else {
                                Button(
                                    onClick = { onCraft(gear) },
                                    enabled = canCraft,
                                    colors = ButtonDefaults.buttonColors(containerColor = HoloCyan, contentColor = VoidObsidian),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Выковать", style = MaterialTheme.typography.labelLarge)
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
fun InventoryOverlay(
    save: HeroSave,
    onEquip: (GearDef) -> Unit,
    onClose: () -> Unit
) {
    val ownedGear = remember(save.ownedGearIds) {
        GameDatabase.allGear.filter { save.hasGear(it.id) }
    }
    OverlayFrame(
        title = "ИНВЕНТАРЬ И РЕСУРСЫ",
        trailing = {
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    ) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // Left: Owned Gear
            Column(modifier = Modifier.weight(1.1f).fillMaxHeight()) {
                Text("Снаряжение (${ownedGear.size})", style = MaterialTheme.typography.titleMedium, color = HoloCyan)
                Spacer(Modifier.height(6.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ownedGear, key = { it.id }) { gear ->
                        val isEq = gear.id == save.equippedWeaponId || gear.id == save.equippedShieldId ||
                            gear.id == save.equippedArmorId || gear.id == save.equippedHelmetId
                        val up = save.upgradeOf(gear.id)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GlassPanel,
                            border = BorderStroke(1.dp, if (isEq) HoloCyan else HoloBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${gear.name}${if (up > 0) " +$up" else ""}", style = MaterialTheme.typography.titleMedium, color = gear.primaryColor)
                                    Text(gear.weaponClass?.displayName ?: gear.slot.displayName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (isEq) {
                                    Text("Надето", style = MaterialTheme.typography.labelMedium, color = HoloCyan, fontWeight = FontWeight.Bold)
                                } else {
                                    OutlinedButton(onClick = { onEquip(gear) }, shape = RoundedCornerShape(8.dp), modifier = Modifier.height(42.dp)) {
                                        Text("Надеть", style = MaterialTheme.typography.labelSmall, color = HoloCyan)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Right: All 14 Resources Grid
            Column(modifier = Modifier.weight(0.9f).fillMaxHeight()) {
                Text("Ресурсы и руды", style = MaterialTheme.typography.titleMedium, color = AincradGold)
                Spacer(Modifier.height(6.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(ResourceId.entries) { res ->
                        val qty = save.resourceCount(res)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GlassPanel.copy(alpha = if (qty > 0) 0.95f else 0.45f),
                            border = BorderStroke(1.dp, res.color.copy(alpha = if (qty > 0) 0.65f else 0.25f))
                        ) {
                            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(res.color))
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(res.displayName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                                    Text("$qty шт.", style = MaterialTheme.typography.labelMedium, color = res.color, fontWeight = FontWeight.Bold)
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
fun OverlayFrame(
    title: String,
    trailing: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian.copy(alpha = 0.82f))
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DeepSlate.copy(alpha = 0.96f),
            border = BorderStroke(1.5.dp, HoloCyan.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = HoloCyan)
                    trailing()
                }
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    content()
                }
            }
        }
    }
}
