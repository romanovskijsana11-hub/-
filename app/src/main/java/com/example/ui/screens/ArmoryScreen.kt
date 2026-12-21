package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.PlayerProfile
import com.example.data.WeaponDef
import com.example.ui.components.ColChip
import com.example.ui.components.CrystalChip
import com.example.ui.components.HoloCard
import com.example.ui.theme.AincradGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HpEmerald
import com.example.ui.theme.VoidObsidian

@Composable
fun ArmoryScreen(
    profile: PlayerProfile,
    isBusy: Boolean,
    onUpgradeWeapon: () -> Unit,
    onBuyWeapon: (WeaponDef) -> Unit,
    onEquipWeapon: (String) -> Unit,
    onBuyCrystals: (amount: Int, cost: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val equipped = remember(profile.equippedWeaponId) { GameCatalog.weaponById(profile.equippedWeaponId) }
    val atk = remember(profile) { GameCatalog.computePlayerAttack(profile.level, profile.equippedWeaponId, profile.weaponLevel) }
    val crit = remember(profile) { GameCatalog.computeCritChancePercent(profile.equippedWeaponId, profile.weaponLevel) }
    val upgradeCost = remember(profile.weaponLevel) { GameCatalog.upgradeCostCol(profile.weaponLevel) }
    val canUpgrade = !isBusy && profile.weaponLevel < GameCatalog.MAX_WEAPON_LEVEL && profile.col >= upgradeCost

    LazyColumn(
        modifier = modifier.fillMaxSize().background(VoidObsidian),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "АРСЕНАЛ И КУЗНИЦА",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ColChip(col = profile.col)
                    CrystalChip(count = profile.crystals)
                }
            }
        }

        // Equipped Weapon & Forge Upgrade Hero Card
        item {
            HoloCard(borderColor = equipped.accentColor, backgroundColor = DeepSlate) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ЭКИПИРОВАН · ${equipped.rarity.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = equipped.accentColor
                        )
                        Text(
                            text = "${equipped.name} +${profile.weaponLevel}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Атака: $atk   ·   Крит: $crit%",
                            style = MaterialTheme.typography.titleMedium,
                            color = AincradGold
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = "Кузница",
                        tint = equipped.accentColor,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = equipped.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onUpgradeWeapon,
                    enabled = canUpgrade,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AincradGold, contentColor = VoidObsidian),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("upgrade_weapon_button")
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (profile.weaponLevel >= GameCatalog.MAX_WEAPON_LEVEL) {
                            "МАКС. ЗАТОЧКА +20"
                        } else {
                            "УЛУЧШИТЬ ДО +${profile.weaponLevel + 1} · $upgradeCost колл."
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Healing Crystal Shop
        item {
            HoloCard(borderColor = HpEmerald.copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Healing,
                        contentDescription = "Кристаллы лечения",
                        tint = HpEmerald,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Кристаллы лечения",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Восстанавливают 55% HP прямо в бою (в сумке: ${profile.crystals}/99)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onBuyCrystals(1, GameCatalog.CRYSTAL_COST_ONE) },
                        enabled = !isBusy && profile.col >= GameCatalog.CRYSTAL_COST_ONE && profile.crystals < GameCatalog.MAX_CRYSTALS,
                        border = BorderStroke(1.dp, HpEmerald),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("buy_crystal_1_button")
                    ) {
                        Text("+1 · ${GameCatalog.CRYSTAL_COST_ONE}", style = MaterialTheme.typography.labelLarge, color = HpEmerald)
                    }
                    Button(
                        onClick = { onBuyCrystals(3, GameCatalog.CRYSTAL_COST_THREE) },
                        enabled = !isBusy && profile.col >= GameCatalog.CRYSTAL_COST_THREE && profile.crystals + 3 <= GameCatalog.MAX_CRYSTALS,
                        colors = ButtonDefaults.buttonColors(containerColor = HpEmerald, contentColor = VoidObsidian),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("buy_crystal_3_button")
                    ) {
                        Text("+3 · ${GameCatalog.CRYSTAL_COST_THREE}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            Text(
                text = "КЛИНКИ АЙНКРАДА",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(GameCatalog.weapons, key = { it.id }) { weapon ->
            val owned = weapon.id in profile.ownedWeaponIds
            val isEquipped = weapon.id == profile.equippedWeaponId
            val floorUnlocked = profile.highestFloor >= weapon.unlockFloor

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isEquipped) GlassPanel else DeepSlate.copy(alpha = 0.85f),
                border = BorderStroke(if (isEquipped) 1.5.dp else 1.dp, if (isEquipped) weapon.accentColor else HoloBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(weapon.accentColor.copy(alpha = 0.16f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = weapon.rarity.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = weapon.accentColor
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = weapon.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Баз. АТК: ${weapon.baseAtk}  ·  Крит: +${weapon.critBonusPercent}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AincradGold
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        when {
                            isEquipped -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Экипирован", tint = HoloCyan, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Надето", style = MaterialTheme.typography.labelMedium, color = HoloCyan)
                                }
                            }
                            owned -> {
                                OutlinedButton(
                                    onClick = { onEquipWeapon(weapon.id) },
                                    enabled = !isBusy,
                                    border = BorderStroke(1.dp, HoloCyan),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(48.dp).testTag("equip_${weapon.id}_button")
                                ) {
                                    Text("Надеть", style = MaterialTheme.typography.labelLarge, color = HoloCyan)
                                }
                            }
                            !floorUnlocked -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Этаж закрыт", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Этаж ${weapon.unlockFloor}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { onBuyWeapon(weapon) },
                                    enabled = !isBusy && profile.col >= weapon.costCol,
                                    colors = ButtonDefaults.buttonColors(containerColor = AincradGold, contentColor = VoidObsidian),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(48.dp).testTag("buy_${weapon.id}_button")
                                ) {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${weapon.costCol}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = weapon.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
