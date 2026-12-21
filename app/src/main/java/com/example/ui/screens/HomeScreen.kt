package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BattleOutcome
import com.example.data.BattleRank
import com.example.data.BattleRecord
import com.example.data.FloorDef
import com.example.data.GameCatalog
import com.example.data.PlayerProfile
import com.example.ui.components.ColChip
import com.example.ui.components.CrystalChip
import com.example.ui.components.HoloCard
import com.example.ui.components.RankBadge
import com.example.ui.theme.AincradGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HpEmerald
import com.example.ui.theme.VoidObsidian

@Composable
fun HomeScreen(
    profile: PlayerProfile,
    battles: List<BattleRecord>,
    onStartFloor: (FloorDef) -> Unit,
    modifier: Modifier = Modifier
) {
    val bestRanksByFloor = remember(battles) {
        battles
            .filter { it.result == BattleOutcome.VICTORY.name }
            .groupBy { it.floorNumber.toInt() }
            .mapValues { (_, list) ->
                list.map { BattleRank.fromRaw(it.rank) }.minByOrNull { it.ordinal } ?: BattleRank.C
            }
    }

    val frontierFloor = remember(profile.highestFloor) {
        GameCatalog.floorByNumber(profile.highestFloor.toInt().coerceIn(1, GameCatalog.floors.size))
    }
    val equippedWeapon = remember(profile.equippedWeaponId) {
        GameCatalog.weaponById(profile.equippedWeaponId)
    }
    val power = remember(profile) { GameCatalog.computePowerScore(profile) }
    val xpNeeded = remember(profile.level) { GameCatalog.xpForNextLevel(profile.level) }
    val xpRatio = (profile.xp.toFloat() / xpNeeded.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier.fillMaxSize().background(VoidObsidian),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Aincrad Banner
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HoloCyan.copy(alpha = 0.55f)),
                color = DeepSlate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(216.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_aincrad_1797889015948),
                        contentDescription = "Панорама Айнкрада",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        VoidObsidian.copy(alpha = 0.25f),
                                        VoidObsidian.copy(alpha = 0.72f),
                                        VoidObsidian.copy(alpha = 0.96f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ЭТАЖ ${profile.highestFloor} / 10",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = HoloCyan
                                )
                                Text(
                                    text = profile.playerName,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ColChip(col = profile.col)
                                CrystalChip(count = profile.crystals)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Ур. ${profile.level} · ${equippedWeapon.name} +${profile.weaponLevel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Сила $power",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AincradGold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { xpRatio },
                                color = HoloCyan,
                                trackColor = VoidObsidian.copy(alpha = 0.8f),
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                            )
                            Button(
                                onClick = { onStartFloor(frontierFloor) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HoloCyan,
                                    contentColor = VoidObsidian
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("start_frontier_battle_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "ШТУРМ ЭТАЖА ${frontierFloor.number}: ${frontierFloor.title.uppercase()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Combat Stats Ribbon
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniStatTile(
                    icon = Icons.Filled.Star,
                    label = "Побед",
                    value = "${profile.totalWins}",
                    accent = AincradGold,
                    modifier = Modifier.weight(1f)
                )
                MiniStatTile(
                    icon = Icons.Filled.Shield,
                    label = "Парир.",
                    value = "${profile.totalParries}",
                    accent = HpEmerald,
                    modifier = Modifier.weight(1f)
                )
                MiniStatTile(
                    icon = Icons.Filled.Bolt,
                    label = "Комбо",
                    value = "x${profile.maxCombo}",
                    accent = HoloCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "БАШНЯ АЙНКРАДА",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${bestRanksByFloor.size} / ${GameCatalog.floors.size} пройдено",
                    style = MaterialTheme.typography.labelMedium,
                    color = HoloCyan
                )
            }
        }

        items(GameCatalog.floors, key = { it.number }) { floor ->
            val unlocked = floor.number <= profile.highestFloor
            val isFrontier = floor.number == profile.highestFloor.toInt()
            val bestRank = bestRanksByFloor[floor.number]

            FloorCard(
                floor = floor,
                unlocked = unlocked,
                isFrontier = isFrontier,
                bestRank = bestRank,
                onClick = { if (unlocked) onStartFloor(floor) }
            )
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun MiniStatTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    HoloCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.45f),
        backgroundColor = GlassPanel.copy(alpha = 0.8f)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleMedium, color = accent)
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun FloorCard(
    floor: FloorDef,
    unlocked: Boolean,
    isFrontier: Boolean,
    bestRank: BattleRank?,
    onClick: () -> Unit
) {
    val border = when {
        isFrontier -> HoloCyan
        bestRank != null -> AincradGold.copy(alpha = 0.6f)
        unlocked -> HoloBorder
        else -> HoloBorder.copy(alpha = 0.25f)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (unlocked) GlassPanel.copy(alpha = 0.9f) else DeepSlate.copy(alpha = 0.55f),
        border = BorderStroke(if (isFrontier) 1.5.dp else 1.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (unlocked) 1f else 0.55f)
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("floor_card_${floor.number}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(VoidObsidian)
                    .border(1.dp, floor.auraColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = floor.bossArtRes),
                    contentDescription = floor.bossName,
                    contentScale = ContentScale.Crop,
                    colorFilter = if (floor.bossTint != Color.Unspecified) {
                        ColorFilter.tint(floor.bossTint.copy(alpha = 0.35f), androidx.compose.ui.graphics.BlendMode.SrcAtop)
                    } else null,
                    modifier = Modifier.fillMaxSize()
                )
                if (!unlocked) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(VoidObsidian.copy(alpha = 0.68f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Закрыто",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ЭТАЖ ${floor.number}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isFrontier) HoloCyan else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isFrontier) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(HoloCyan.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text("ЦЕЛЬ", style = MaterialTheme.typography.labelSmall, color = HoloCyan)
                        }
                    }
                }
                Text(
                    text = floor.bossName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = floor.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.MonetizationOn,
                        contentDescription = "Награда коллов",
                        tint = AincradGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "+${floor.colReward} колл.",
                        style = MaterialTheme.typography.labelSmall,
                        color = AincradGold
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "+${floor.xpReward} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = HoloCyan
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            if (bestRank != null) {
                RankBadge(rank = bestRank)
            } else if (unlocked) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Начать бой",
                    tint = HoloCyan,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}
