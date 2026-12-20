package com.auroratv.launcher.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auroratv.launcher.model.AchievementToast
import com.auroratv.launcher.theme.AuroraPalette
import com.auroratv.launcher.theme.LocalAuroraTokens

/**
 * Optional Minecraft-inspired visual widgets.
 * Rendered ONLY when the user explicitly enables Minecraft Theme Mode in Appearance settings.
 */
@Composable
fun MinecraftHeartRow(
    percent: Int,
    modifier: Modifier = Modifier,
    totalHearts: Int = 10
) {
    val filledExact = (percent.coerceIn(0, 100) / 100f) * totalHearts
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until totalHearts) {
            val fill = (filledExact - i).coerceIn(0f, 1f)
            Canvas(modifier = Modifier.size(12.dp)) {
                val u = size.width / 7f
                val bgColor = Color(0xFF1F2937)
                val fullColor = if (percent <= 20) Color(0xFFEF4444) else Color(0xFFFB7185)
                // Simple crisp pixel heart silhouette on 7x6 grid
                val coords = listOf(
                    1 to 0, 2 to 0, 4 to 0, 5 to 0,
                    0 to 1, 1 to 1, 2 to 1, 3 to 1, 4 to 1, 5 to 1, 6 to 1,
                    0 to 2, 1 to 2, 2 to 2, 3 to 2, 4 to 2, 5 to 2, 6 to 2,
                    1 to 3, 2 to 3, 3 to 3, 4 to 3, 5 to 3,
                    2 to 4, 3 to 4, 4 to 4,
                    3 to 5
                )
                coords.forEach { (gx, gy) ->
                    val drawFill = when {
                        fill >= 0.9f -> fullColor
                        fill >= 0.4f && gx <= 3 -> fullColor
                        else -> bgColor
                    }
                    drawRect(
                        color = drawFill,
                        topLeft = Offset(gx * u, (gy + 0.5f) * u),
                        size = Size(u + 0.4f, u + 0.4f)
                    )
                }
            }
        }
    }
}

@Composable
fun MinecraftInventoryRamBar(
    usedFraction: Float,
    modifier: Modifier = Modifier,
    slots: Int = 9
) {
    val activeSlots = (usedFraction.coerceIn(0f, 1f) * slots).toInt().coerceIn(0, slots)
    val tokens = LocalAuroraTokens.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until slots) {
            val isUsed = index < activeSlots
            val blockColor = when {
                !isUsed -> Color(0xFF1A2233).copy(alpha = 0.72f)
                usedFraction > 0.85f -> AuroraPalette.Danger
                usedFraction > 0.65f -> AuroraPalette.Warning
                else -> tokens.secondary
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(14.dp)
                    .background(blockColor, RoundedCornerShape(2.dp))
                    .border(
                        width = 1.dp,
                        color = if (isUsed) Color.White.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(2.dp)
                    )
            )
        }
    }
}

@Composable
fun MinecraftXpWorkspaceBar(
    currentStep: Int,
    totalSteps: Int,
    levelLabel: String,
    modifier: Modifier = Modifier
) {
    val progress = if (totalSteps > 0) (currentStep.toFloat() / totalSteps).coerceIn(0f, 1f) else 0f
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "WORKSPACE XP",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = Color(0xFF86EFAC)
            )
            Text(
                text = "LV $levelLabel",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                ),
                color = Color(0xFFBEF264)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF0F172A))
                .border(1.dp, Color(0xFF4ADE80).copy(alpha = 0.45f), RoundedCornerShape(2.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(8.dp)
                    .background(Color(0xFF4ADE80))
            )
        }
    }
}

@Composable
fun MinecraftAchievementBanner(
    toast: AchievementToast?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = toast != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (toast != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1E293B).copy(alpha = 0.94f))
                    .border(2.dp, Color(0xFFFBBF24), RoundedCornerShape(10.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF34D399)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "★",
                        color = Color(0xFF050816),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = toast.title,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                        color = Color(0xFFFDE68A)
                    )
                    Text(
                        text = toast.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF8FAFC)
                    )
                }
            }
        }
    }
}
