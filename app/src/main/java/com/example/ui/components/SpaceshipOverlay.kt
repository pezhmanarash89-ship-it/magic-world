package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.localization.GameStrings
import com.example.core.model.SpaceshipState
import com.example.core.model.WorldId
import com.example.ui.theme.*
import kotlin.math.sin

@Composable
fun SpaceshipCanvasLayer(
    spaceship: SpaceshipState,
    cameraScrollX: Float,
    ambientTime: Float,
    modifier: Modifier = Modifier
) {
    if (spaceship.descendProgress <= 0f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val screenX = (spaceship.worldX - cameraScrollX) * size.width
        val targetY = size.height * 0.28f
        val startY = -size.height * 0.22f
        val eased = easeOutCubic(spaceship.descendProgress)
        val shipY = startY + (targetY - startY) * eased + sin(ambientTime * 3.0f) * 8f

        // Bright lavender-cyan tractor beam matching reference mockup #3!
        if (spaceship.beamAlpha > 0f) {
            val beamTopWidth = size.width * 0.09f
            val beamBottomWidth = size.width * 0.30f
            val beamBottomY = size.height * 0.80f
            val beamPath = Path().apply {
                moveTo(screenX - beamTopWidth / 2f, shipY + 26f)
                lineTo(screenX + beamTopWidth / 2f, shipY + 26f)
                lineTo(screenX + beamBottomWidth / 2f, beamBottomY)
                lineTo(screenX - beamBottomWidth / 2f, beamBottomY)
                close()
            }
            drawPath(
                path = beamPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF9EEBFF).copy(alpha = 0.65f * spaceship.beamAlpha),
                        Color(0xFFB388FF).copy(alpha = 0.42f * spaceship.beamAlpha),
                        Color.Transparent
                    ),
                    startY = shipY + 20f,
                    endY = beamBottomY
                )
            )
            for (i in 0 until 4) {
                val p = ((ambientTime * 0.9f + i * 0.25f) % 1f)
                val ry = beamBottomY - p * (beamBottomY - (shipY + 34f))
                val rw = beamBottomWidth * (1f - p * 0.62f)
                drawOval(
                    color = Color.White.copy(alpha = (1f - p) * 0.72f * spaceship.beamAlpha),
                    topLeft = Offset(screenX - rw / 2f, ry - 10f),
                    size = Size(rw, 20f),
                    style = Stroke(width = 3.5f)
                )
            }
        }

        drawSleekFairySpaceship(Offset(screenX, shipY), scale = size.minDimension * 0.0023f, ambientTime = ambientTime)
    }
}

private fun DrawScope.drawSleekFairySpaceship(center: Offset, scale: Float, ambientTime: Float) {
    val s = scale.coerceAtLeast(0.75f)
    // Soft rainbow-violet aura
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0x99F3D1FF), Color(0x445CE1FF), Color.Transparent),
            center = center,
            radius = 128f * s
        ),
        radius = 128f * s,
        center = center
    )
    // Glowing cyan bottom thruster pad
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color.White, Color(0xFF3CE8FF), Color.Transparent),
            center = Offset(center.x, center.y + 32f * s),
            radius = 52f * s
        ),
        topLeft = Offset(center.x - 46f * s, center.y + 18f * s),
        size = Size(92f * s, 32f * s)
    )
    // Glass blue dome
    drawArc(
        brush = Brush.verticalGradient(listOf(Color(0xFFE5FAFF), Color(0xFF4FC3F7), Color(0xFF4D3FA8))),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(center.x - 46f * s, center.y - 52f * s),
        size = Size(92f * s, 78f * s)
    )
    drawArc(
        color = Color.White,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(center.x - 46f * s, center.y - 52f * s),
        size = Size(92f * s, 78f * s),
        style = Stroke(width = 3.5f * s)
    )
    // Pearl-white & purple saucer hull matching mockup #3!
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE1D6FF), Color(0xFF7D59C9))),
        topLeft = Offset(center.x - 98f * s, center.y - 16f * s),
        size = Size(196f * s, 48f * s)
    )
    drawOval(
        color = RoyalPurpleMid,
        topLeft = Offset(center.x - 98f * s, center.y - 16f * s),
        size = Size(196f * s, 48f * s),
        style = Stroke(width = 3f * s)
    )
    // Cyan glowing engines around rim
    for (i in -2..2) {
        if (i == 0) continue
        val px = center.x + i * 32f * s
        val py = center.y + 8f * s
        drawCircle(color = Color(0xFF2CEBFF), radius = 7.5f * s, center = Offset(px, py))
    }
    // Signature yellow star badge on front hull
    drawSparkleStar(center = Offset(center.x, center.y + 6f * s), outerRadius = 18f * s, color = StarlightGold)
}

@Composable
fun LevelCompleteOverlay(
    strings: GameStrings,
    worldId: WorldId,
    starsCollected: Int,
    starsTarget: Int,
    hasNextWorld: Boolean,
    onNextWorld: () -> Unit,
    onReplay: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x7A2B1659))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .shadow(14.dp, RoundedCornerShape(32.dp))
                .clip(RoundedCornerShape(32.dp))
                .background(Brush.verticalGradient(listOf(RoyalPurpleTop, RoyalPurpleMid, Color(0xFF5D21B6))))
                .border(4.dp, StarlightGold, RoundedCornerShape(32.dp))
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 3 big glowing golden celebration stars matching mockup #3!
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Icon(Icons.Rounded.Star, null, tint = StarlightGold, modifier = Modifier.size(40.dp))
                Icon(Icons.Rounded.Star, null, tint = StarlightGold, modifier = Modifier.size(56.dp))
                Icon(Icons.Rounded.Star, null, tint = StarlightGold, modifier = Modifier.size(40.dp))
            }
            Text(
                text = strings.levelComplete,
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = StarlightGold,
                textAlign = TextAlign.Center
            )
            Text(
                text = strings.worldName(worldId),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            StarCounterBadge(
                text = "${strings.starsLabel}: ${strings.formatMissionProgress(starsCollected, starsTarget)}"
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossyCandyButton(
                    text = strings.home,
                    topColor = OceanBlueTop,
                    bottomColor = OceanBlueMid,
                    bevelColor = OceanBlueBevel,
                    icon = Icons.Rounded.Home,
                    onClick = onMenu,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("complete_menu_button")
                )
                if (hasNextWorld) {
                    GlossyCandyButton(
                        text = strings.nextWorld,
                        topColor = CandyGreenTop,
                        bottomColor = CandyGreenMid,
                        bevelColor = CandyGreenBevel,
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = onNextWorld,
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("next_world_button")
                    )
                } else {
                    GlossyCandyButton(
                        text = strings.replayLevel,
                        topColor = CandyGreenTop,
                        bottomColor = CandyGreenMid,
                        bevelColor = CandyGreenBevel,
                        icon = Icons.Rounded.Refresh,
                        onClick = onReplay,
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("replay_level_button")
                    )
                }
            }
        }
    }
}

private fun easeOutCubic(t: Float): Float {
    val inv = 1f - t.coerceIn(0f, 1f)
    return 1f - inv * inv * inv
}
