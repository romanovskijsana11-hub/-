package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.FacingDir
import com.example.game.GameDatabase
import com.example.game.HeroSave
import com.example.game.PixelArtRenderer
import com.example.game.PixelArtRenderer.drawHeroSprite
import com.example.game.WeaponClass
import com.example.ui.theme.AincradGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.VoidObsidian

@Composable
fun CharacterCreatorOverlay(
    save: HeroSave,
    isFirstTime: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        hairStyle: Int,
        hairColor: String,
        skinColor: String,
        eyeColor: String,
        cloakColor: String,
        starterWeaponClass: WeaponClass?
    ) -> Unit
) {
    var name by remember(save.characterName) { mutableStateOf(save.characterName) }
    var hairStyle by remember(save.hairStyle) { mutableIntStateOf(save.hairStyle.toInt()) }
    var hairColor by remember(save.hairColor) { mutableStateOf(save.hairColor) }
    var skinColor by remember(save.skinColor) { mutableStateOf(save.skinColor) }
    var eyeColor by remember(save.eyeColor) { mutableStateOf(save.eyeColor) }
    var cloakColor by remember(save.cloakColor) { mutableStateOf(save.cloakColor) }
    var chosenClass by remember { mutableStateOf(WeaponClass.SWORD) }

    val previewSave = remember(save, hairStyle, hairColor, skinColor, eyeColor, cloakColor, chosenClass, isFirstTime) {
        val previewWeapon = if (isFirstTime) when (chosenClass) {
            WeaponClass.DAGGER -> "dagger_copper"
            WeaponClass.KATANA -> "katana_iron"
            WeaponClass.SPEAR -> "spear_copper"
            WeaponClass.RAPIER -> "rapier_iron"
            WeaponClass.GREATSWORD -> "great_iron"
            WeaponClass.SWORD -> "sword_wood"
        } else save.equippedWeaponId
        save.copy(
            hairStyle = hairStyle.toLong(),
            hairColor = hairColor,
            skinColor = skinColor,
            eyeColor = eyeColor,
            cloakColor = cloakColor,
            equippedWeaponId = previewWeapon
        )
    }

    val anim = rememberInfiniteTransition(label = "hero_preview")
    val walkPhase by anim.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "walk"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian.copy(alpha = 0.88f))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DeepSlate,
            border = BorderStroke(1.5.dp, HoloCyan),
            modifier = Modifier.fillMaxSize()
        ) {
            Row(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Left Live Sprite Preview
                Column(
                    modifier = Modifier.weight(0.36f).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isFirstTime) "СОЗДАНИЕ ГЕРОЯ" else "РЕДАКТОР СТИЛЯ",
                        style = MaterialTheme.typography.titleLarge,
                        color = HoloCyan
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(VoidObsidian)
                            .border(1.dp, HoloBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(160.dp)) {
                            drawHeroSprite(
                                save = previewSave,
                                cx = size.width / 2f,
                                cy = size.height * 0.56f,
                                unit = size.minDimension * 0.65f,
                                facing = FacingDir.DOWN,
                                walkPhase = walkPhase,
                                isMoving = true,
                                swingActive = false,
                                pickaxeActive = false,
                                aimAngleRad = 0.4f
                            )
                        }
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(30) },
                        label = { Text("Имя героя") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("creator_name_input")
                    )
                }

                // Right Customization Controls
                Column(
                    modifier = Modifier.weight(0.64f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Причёска", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Кирито", "Длинные", "Ирокез", "Чёлка", "Повязка").forEachIndexed { idx, label ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (hairStyle == idx) HoloCyan else GlassPanel,
                                border = BorderStroke(1.dp, if (hairStyle == idx) HoloCyan else HoloBorder),
                                modifier = Modifier.height(42.dp).clickable { hairStyle = idx }
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (hairStyle == idx) VoidObsidian else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    ColorRow("Цвет волос", GameDatabase.hairColors, hairColor) { hairColor = it }
                    ColorRow("Цвет кожи", GameDatabase.skinColors, skinColor) { skinColor = it }
                    ColorRow("Цвет глаз", GameDatabase.eyeColors, eyeColor) { eyeColor = it }
                    ColorRow("Цвет плаща", GameDatabase.cloakColors, cloakColor) { cloakColor = it }

                    if (isFirstTime) {
                        Text("Стартовый класс оружия", style = MaterialTheme.typography.labelLarge, color = AincradGold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            WeaponClass.entries.take(3).forEach { wc ->
                                ClassChip(wc, chosenClass == wc, Modifier.weight(1f)) { chosenClass = wc }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            WeaponClass.entries.drop(3).forEach { wc ->
                                ClassChip(wc, chosenClass == wc, Modifier.weight(1f)) { chosenClass = wc }
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!isFirstTime) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Закрыть") }
                        }
                        Button(
                            onClick = {
                                onSave(
                                    name,
                                    hairStyle,
                                    hairColor,
                                    skinColor,
                                    eyeColor,
                                    cloakColor,
                                    if (isFirstTime) chosenClass else null
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HoloCyan, contentColor = VoidObsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1.5f).height(48.dp).testTag("creator_confirm_button")
                        ) {
                            Text(
                                text = if (isFirstTime) "НАЧАТЬ ПУТЕШЕСТВИЕ" else "СОХРАНИТЬ ОБРАЗ",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorRow(title: String, colors: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            colors.forEach { hex ->
                val isSel = hex.equals(selected, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(PixelArtRenderer.parseHex(hex))
                        .border(if (isSel) 2.5.dp else 1.dp, if (isSel) HoloCyan else HoloBorder, CircleShape)
                        .clickable { onSelect(hex) }
                )
            }
        }
    }
}

@Composable
private fun ClassChip(wc: WeaponClass, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) wc.accentColor.copy(alpha = 0.25f) else GlassPanel,
        border = BorderStroke(1.5.dp, if (selected) wc.accentColor else HoloBorder),
        modifier = modifier.height(44.dp).clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = wc.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) wc.accentColor else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
