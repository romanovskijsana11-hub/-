package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BattleOutcome
import com.example.data.BattleRank
import com.example.data.BattleRecord
import com.example.data.GameCatalog
import com.example.data.PlayerProfile
import com.example.ui.components.HoloCard
import com.example.ui.components.RankBadge
import com.example.ui.theme.AincradGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HpCrimson
import com.example.ui.theme.HpEmerald
import com.example.ui.theme.VoidObsidian

@Composable
fun ProfileScreen(
    profile: PlayerProfile,
    battles: List<BattleRecord>,
    onUpdateName: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var draftName by remember(profile.playerName) { mutableStateOf(profile.playerName) }
    val power = remember(profile) { GameCatalog.computePowerScore(profile) }
    val weapon = remember(profile.equippedWeaponId) { GameCatalog.weaponById(profile.equippedWeaponId) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(VoidObsidian),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Player Header Card
        item {
            HoloCard(borderColor = HoloCyan, backgroundColor = DeepSlate) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CloudDone, contentDescription = "Синхронизация", tint = HpEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Облачный профиль активен",
                                style = MaterialTheme.typography.labelSmall,
                                color = HpEmerald
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = profile.playerName,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Ур. ${profile.level} · Боевая мощь $power",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AincradGold
                        )
                        Text(
                            text = "Клинок: ${weapon.name} +${profile.weaponLevel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            draftName = profile.playerName
                            showRenameDialog = true
                        },
                        modifier = Modifier.testTag("edit_name_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Изменить позывной",
                            tint = HoloCyan
                        )
                    }
                }
            }
        }

        // Lifetime Stats Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard(label = "Победы", value = "${profile.totalWins}", accent = AincradGold, modifier = Modifier.weight(1f))
                StatCard(label = "Парирования", value = "${profile.totalParries}", accent = HpEmerald, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard(label = "Макс. комбо", value = "x${profile.maxCombo}", accent = HoloCyan, modifier = Modifier.weight(1f))
                StatCard(label = "Лучший счёт", value = "${profile.bestScore}", accent = AincradGold, modifier = Modifier.weight(1f))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.History, contentDescription = null, tint = HoloCyan, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "ИСТОРИЯ ДУЭЛЕЙ",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        if (battles.isEmpty()) {
            item {
                HoloCard(borderColor = HoloBorder.copy(alpha = 0.5f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Здесь появятся ваши победы, ранги и рекорды после первой схватки с боссом этажа.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(battles.take(25), key = { it.id.ifBlank { "${it.floorNumber}_${it.score}_${it.durationSeconds}" } }) { record ->
                val isWin = record.result == BattleOutcome.VICTORY.name
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GlassPanel.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, if (isWin) HoloBorder else HpCrimson.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RankBadge(rank = BattleRank.fromRaw(record.rank))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Этаж ${record.floorNumber} · ${record.bossName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Счёт ${record.score} · Комбо x${record.maxCombo} · Парир. ${record.parries} · ${record.durationSeconds}с",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isWin) "ПОБЕДА" else "ПОРАЖ.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isWin) HpEmerald else HpCrimson
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, HpCrimson.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Выйти", tint = HpCrimson, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("ВЫЙТИ ИЗ АККАУНТА (LOG OUT)", style = MaterialTheme.typography.labelLarge, color = HpCrimson)
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = DeepSlate,
            title = { Text("Изменить позывной", color = MaterialTheme.colorScheme.onBackground) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it.take(40) },
                    label = { Text("Имя мечника") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("rename_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftName.isNotBlank()) onUpdateName(draftName)
                        showRenameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HoloCyan, contentColor = VoidObsidian),
                    modifier = Modifier.testTag("rename_confirm_button")
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Отмена", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    HoloCard(modifier = modifier, borderColor = accent.copy(alpha = 0.45f)) {
        Text(text = value, style = MaterialTheme.typography.headlineMedium, color = accent)
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
