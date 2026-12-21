package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BattleRank
import com.example.ui.theme.AincradGold
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HpAmber
import com.example.ui.theme.HpCrimson
import com.example.ui.theme.HpEmerald
import com.example.ui.theme.VoidObsidian
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Authentic SAO slanted holographic HP bar polygon */
val SaoBarShape = GenericShape { size, _ ->
    val slant = (size.height * 0.42f).coerceAtMost(size.width * 0.12f)
    moveTo(slant, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - slant, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
fun HoloCard(
    modifier: Modifier = Modifier,
    borderColor: Color = HoloBorder,
    backgroundColor: Color = GlassPanel.copy(alpha = 0.88f),
    cornerRadius: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.78f)),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}

@Composable
fun SaoHpBar(
    current: Int,
    max: Int,
    label: String,
    modifier: Modifier = Modifier,
    barHeight: Dp = 16.dp,
    barsRemaining: Int? = null,
    showNumbers: Boolean = true,
    accentOverride: Color? = null
) {
    val ratio = if (max <= 0) 0f else (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = tween(durationMillis = 180),
        label = "hp_ratio"
    )
    val barColor = accentOverride ?: when {
        ratio > 0.50f -> HpEmerald
        ratio > 0.20f -> HpAmber
        else -> HpCrimson
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (barsRemaining != null && barsRemaining > 0) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(barColor.copy(alpha = 0.22f))
                            .border(1.dp, barColor.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "x$barsRemaining",
                            style = MaterialTheme.typography.labelSmall,
                            color = barColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (showNumbers) {
                Text(
                    text = "$current / $max",
                    style = MaterialTheme.typography.labelMedium,
                    color = barColor
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .clip(SaoBarShape)
                .background(VoidObsidian.copy(alpha = 0.85f))
                .border(1.dp, barColor.copy(alpha = 0.5f), SaoBarShape)
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedRatio)
                    .height(barHeight - 4.dp)
                    .clip(SaoBarShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(barColor.copy(alpha = 0.75f), barColor)
                        )
                    )
            )
        }
    }
}

@Composable
fun FloatingHoloParticles(
    modifier: Modifier = Modifier,
    color: Color = HoloCyan,
    count: Int = 24
) {
    val particles = remember(count) {
        val rng = Random(42)
        List(count) {
            Triple(rng.nextFloat(), rng.nextFloat(), rng.nextFloat() * 0.65f + 0.35f)
        }
    }
    val transition = rememberInfiniteTransition(label = "particles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEachIndexed { idx, (px, py, speed) ->
            val y = ((py - phase * speed) % 1f + 1f) % 1f
            val x = px + sin((phase * 2f * PI + idx).toDouble()).toFloat() * 0.015f
            val alpha = (0.18f + 0.4f * sin((y * PI).toDouble()).toFloat()).coerceIn(0f, 0.55f)
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = (2.2f + (idx % 3) * 1.4f),
                center = Offset(x * size.width, y * size.height)
            )
        }
    }
}

@Composable
fun RankBadge(rank: BattleRank, modifier: Modifier = Modifier) {
    val badgeColor = when (rank) {
        BattleRank.S -> AincradGold
        BattleRank.A -> HoloCyan
        BattleRank.B -> HpEmerald
        BattleRank.C -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(badgeColor.copy(alpha = 0.16f))
            .border(1.5.dp, badgeColor, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = rank.label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = badgeColor,
            fontSize = 16.sp
        )
    }
}

@Composable
fun ColChip(col: Long, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(AincradGold.copy(alpha = 0.14f))
            .border(1.dp, AincradGold.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.MonetizationOn,
            contentDescription = "Коллы",
            tint = AincradGold,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "$col",
            style = MaterialTheme.typography.labelMedium,
            color = AincradGold,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CrystalChip(count: Long, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(HpEmerald.copy(alpha = 0.14f))
            .border(1.dp, HpEmerald.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Healing,
            contentDescription = "Кристаллы лечения",
            tint = HpEmerald,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelMedium,
            color = HpEmerald,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun HoloCrossDivider(color: Color = HoloCyan, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(12.dp)) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        drawLine(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, color.copy(alpha = 0.8f))),
            start = Offset(0f, midY),
            end = Offset(midX - 10f, midY),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
        drawLine(
            brush = Brush.horizontalGradient(listOf(color.copy(alpha = 0.8f), Color.Transparent)),
            start = Offset(midX + 10f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
        val diamond = Path().apply {
            moveTo(midX, midY - 4f)
            lineTo(midX + 5f, midY)
            lineTo(midX, midY + 4f)
            lineTo(midX - 5f, midY)
            close()
        }
        drawPath(diamond, color = color)
    }
}
