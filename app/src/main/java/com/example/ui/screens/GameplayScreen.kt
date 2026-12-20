package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.ImageBitmap
import com.example.R
import com.example.core.localization.GameStrings
import com.example.core.model.*
import com.example.game.GameUiState
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameplayScreen(
    uiState: GameUiState,
    strings: GameStrings,
    onJoystickInput: (Float, Float) -> Unit,
    onSprintHold: (Boolean) -> Unit,
    onJump: () -> Unit,
    onActivateShrine: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onNextWorld: () -> Unit,
    onReturnToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    BackHandler {
        if (uiState.gamePhase == GamePhase.EXPLORING) onPause()
        else onReturnToMenu()
    }

    val bgRes = when (uiState.activeWorld) {
        WorldId.ENCHANTED_FOREST -> R.drawable.img_forest_world
        WorldId.STARLIGHT_LAKE -> R.drawable.img_starlight_lake
        WorldId.CANDY_LAND -> R.drawable.img_candy_land
        else -> R.drawable.img_forest_world
    }
    val bgBitmap = ImageBitmap.imageResource(bgRes)
    val kittenBitmap = ImageBitmap.imageResource(R.drawable.img_kitten_sprite)
    val density = LocalDensity.current

    val shakeX = sin(uiState.ambientTime * 55f) * uiState.camera.shakeIntensity * 8f
    val shakeY = cos(uiState.ambientTime * 48f) * uiState.camera.shakeIntensity * 5f

    val nextPlayableWorld = WorldId.entries.firstOrNull {
        it.index == uiState.activeWorld.index + 1 && it.isPlayable
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }

        // 1. Wide scrolling panoramic fairytale world + Star Portal + Collectible Stars + Milo + Particles
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = shakeX
                    translationY = shakeY
                    scaleX = uiState.camera.zoom
                    scaleY = uiState.camera.zoom
                }
        ) {
            val w = size.width
            val h = size.height
            val scrollX = uiState.camera.scrollX
            val maxScroll = (uiState.worldWidth - 1f).coerceAtLeast(0.001f)
            val parallaxNorm = (scrollX / maxScroll).coerceIn(0f, 1f)

            // Draw panoramic background stretched to cover height with generous horizontal pan
            val imgAspect = bgBitmap.width.toFloat() / bgBitmap.height.toFloat()
            val drawH = h
            val drawW = maxOf(w * 1.48f, drawH * imgAspect)
            val offsetX = -(drawW - w) * parallaxNorm
            drawImage(
                image = bgBitmap,
                dstOffset = IntOffset(offsetX.roundToInt(), 0),
                dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt())
            )

            // Subtle 3D perspective scrolling cobblestone / water-ripple lane markers under Lia!
            val pathTopY = h * 0.50f
            val pathBottomY = h * 0.88f
            val stepMarkerCount = 9
            for (i in 0 until stepMarkerCount) {
                val mx = (((i.toFloat() / stepMarkerCount) * 2.6f - scrollX * 1.45f) % 2.6f + 2.6f) % 2.6f - 0.3f
                val sx = mx * w
                if (sx < -90f || sx > w + 90f) continue
                val rowDepth = if (i % 2 == 0) 0.55f else 0.78f
                val sy = pathTopY + rowDepth * (pathBottomY - pathTopY)
                if (uiState.activeWorld.usesBoat) {
                    val rippleW = 48f + 16f * sin(uiState.ambientTime * 3f + i)
                    drawOval(
                        color = Color(0x66FFFFFF),
                        topLeft = Offset(sx - rippleW / 2f, sy - 6f),
                        size = Size(rippleW, 12f),
                        style = Stroke(width = 2.5f)
                    )
                } else {
                    drawOval(
                        color = Color(0x28FFF9D6),
                        topLeft = Offset(sx - 28f, sy - 8f),
                        size = Size(56f, 16f)
                    )
                }
            }

            // Glowing golden-purple Star Portal archway at end of level!
            val portalScreenX = (uiState.shrineX - scrollX) * w
            val portalScreenY = pathTopY + (uiState.shrineY - 0.18f) / 0.75f * (pathBottomY - pathTopY)
            drawStarPortal(
                center = Offset(portalScreenX, portalScreenY),
                isAwakened = uiState.mission.isReadyForShrine || uiState.mission.shrineActivated,
                time = uiState.ambientTime,
                radius = w * 0.11f
            )

            // Collectible magical golden stars with ground shadow & sparkle aura
            uiState.stars.forEach { star ->
                if (star.isCollected && star.collectAnim >= 1f) return@forEach
                val sx = (star.x - scrollX) * w
                if (sx < -80f || sx > w + 80f) return@forEach
                val laneY = pathTopY + (star.y - 0.18f) / 0.75f * (pathBottomY - pathTopY)
                val bob = sin(star.bobPhase) * 10f
                val liftY = star.height * h * 0.50f
                val sy = laneY - liftY + bob - (if (star.isCollected) star.collectAnim * 68f else 0f)
                val scale = if (star.isCollected) (1f + star.collectAnim * 0.6f) else (1f + 0.08f * sin(star.bobPhase * 1.5f))
                val alpha = if (star.isCollected) (1f - star.collectAnim).coerceIn(0f, 1f) else 1f

                // Ground shadow
                drawOval(
                    color = Color(0x442A1B5E).copy(alpha = 0.35f * alpha),
                    topLeft = Offset(sx - 20f, laneY + 8f),
                    size = Size(40f, 12f)
                )
                drawCollectibleStar(Offset(sx, sy), radius = 24f * scale, time = star.bobPhase, alpha = alpha)
            }

            // Ground shadow beneath Lia (scales smaller when jumping!)
            val playerScreenX = (uiState.player.x - scrollX) * w
            val playerLaneY = pathTopY + (uiState.player.y - 0.18f) / 0.75f * (pathBottomY - pathTopY)
            val shadowScale = (1f - uiState.player.z * 0.48f).coerceIn(0.42f, 1f)
            if (!uiState.activeWorld.usesBoat) {
                drawOval(
                    color = Color(0x5522114F),
                    topLeft = Offset(playerScreenX - 44f * shadowScale, playerLaneY - 12f * shadowScale),
                    size = Size(88f * shadowScale, 24f * shadowScale)
                )
            }

            // Adorable Milo kitten trotting faithfully with bouncy hop & facing tilt beside Lia!
            if (!uiState.activeWorld.usesBoat && uiState.gamePhase != GamePhase.LEVEL_COMPLETE) {
                val kittyOffset = if (uiState.player.facingRight) -64f else 64f
                val kittyMoving = uiState.player.moveSpeed > 0.05f
                val kittyHop = if (kittyMoving) {
                    abs(sin(uiState.player.walkCycle * 1.25f)) * 16f
                } else {
                    abs(sin(uiState.ambientTime * 2.8f)) * 3.5f
                }
                val kw = (w * 0.145f).coerceIn(50f, 78f)
                val kh = kw * (280f / 225f)
                val kx = playerScreenX + kittyOffset - kw / 2f
                val ky = playerLaneY - kh + 6f - kittyHop
                val kShadowScale = (1f - kittyHop / 60f).coerceIn(0.6f, 1f)
                drawOval(
                    color = Color(0x4422114F),
                    topLeft = Offset(kx + kw * (0.15f + 0.08f * (1f - kShadowScale)), playerLaneY - 8f),
                    size = Size(kw * 0.7f * kShadowScale, 14f * kShadowScale)
                )
                drawImage(
                    image = kittenBitmap,
                    dstOffset = IntOffset(kx.roundToInt(), ky.roundToInt()),
                    dstSize = IntSize(kw.roundToInt(), kh.roundToInt())
                )
            }

            // Pip the green-leaf fairy companion orbiting Lia's shoulder!
            val fairyScreenX = (uiState.player.fairyX - scrollX) * w
            val fairyScreenY = (pathTopY + (uiState.player.fairyY - 0.18f) / 0.75f * (pathBottomY - pathTopY)) - 86f
            drawFairyCompanion(Offset(fairyScreenX, fairyScreenY), radius = 15f, time = uiState.player.fairyHoverPhase)

            // Sparkle particle bursts
            uiState.particles.forEach { p ->
                val px = (p.x - scrollX) * w
                val py = pathTopY + (p.y - 0.18f) / 0.75f * (pathBottomY - pathTopY)
                val a = (p.life / p.maxLife).coerceIn(0f, 1f)
                if (p.isStar) {
                    drawSparkleStar(Offset(px, py), p.size * a * 1.3f, p.color.copy(alpha = a))
                } else {
                    drawCircle(p.color.copy(alpha = a), radius = p.size * a, center = Offset(px, py))
                }
            }
        }

        // 2. Crisp animated Pixar-style 3D Lia avatar (real walk/run/jump poses + smooth 3D Y-turn!)
        if (uiState.gamePhase != GamePhase.LEVEL_COMPLETE) {
            val depthScale = (0.76f + uiState.player.y * 0.34f).coerceIn(0.76f, 1.08f)
            val liaHeightDp = (182.dp * depthScale)
            val liaHeightPx = with(density) { liaHeightDp.toPx() }
            val liaWidthPx = liaHeightPx * LIA_ASPECT_RATIO

            val pathTopY = screenHeightPx * 0.50f
            val pathBottomY = screenHeightPx * 0.88f
            val playerScreenX = (uiState.player.x - uiState.camera.scrollX) * screenWidthPx
            val playerLaneY = pathTopY + (uiState.player.y - 0.18f) / 0.75f * (pathBottomY - pathTopY)
            val jumpLiftPx = uiState.player.z * screenHeightPx * 0.32f
            val beamLiftPx = uiState.spaceship.liftLiaProgress * screenHeightPx * 0.42f
            val boatBobPx = if (uiState.activeWorld.usesBoat) sin(uiState.player.boatBobPhase) * 8f else 0f
            val walkBob = when {
                uiState.activeWorld.usesBoat || !uiState.player.isGrounded -> 0f
                uiState.player.isRunning -> abs(sin(uiState.player.walkCycle)) * 0.055f
                uiState.player.moveSpeed > 0.05f -> abs(sin(uiState.player.walkCycle)) * 0.036f
                else -> sin(uiState.ambientTime * 2.4f) * 0.008f
            }
            val tilt = when {
                uiState.activeWorld.usesBoat -> (uiState.player.vx * 8f).coerceIn(-6f, 6f)
                uiState.player.isRunning -> 4.5f
                uiState.player.moveSpeed > 0.05f -> 2.0f
                else -> 0f
            }
            val alphaScale = (1f - uiState.spaceship.liftLiaProgress * 0.9f).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (playerScreenX - liaWidthPx / 2f).roundToInt(),
                            (playerLaneY - liaHeightPx - jumpLiftPx - beamLiftPx + boatBobPx).roundToInt()
                        )
                    }
                    .height(liaHeightDp)
                    .graphicsLayer {
                        alpha = alphaScale
                        scaleX = 1f - uiState.spaceship.liftLiaProgress * 0.45f
                        scaleY = 1f - uiState.spaceship.liftLiaProgress * 0.45f
                    }
            ) {
                LiaAvatarRenderer(
                    customization = uiState.saved.customization,
                    ambientTime = uiState.ambientTime,
                    motionPose = uiState.player.motionPose,
                    turnAngleY = uiState.player.turnAngleY,
                    facingRight = uiState.player.facingRight,
                    usesBoat = uiState.activeWorld.usesBoat,
                    tiltDegrees = tilt,
                    squashX = uiState.player.squashX,
                    squashY = uiState.player.squashY,
                    bobOffsetFraction = -walkBob,
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }

        // 3. Pearl-white & purple Magical Spaceship overlay with tractor beam
        SpaceshipCanvasLayer(
            spaceship = uiState.spaceship,
            cameraScrollX = uiState.camera.scrollX,
            ambientTime = uiState.ambientTime
        )

        // 4. Sparkling ambient daylight fireflies + fast foreground 3D parallax grass/petals!
        AmbientFirefliesOverlay(fireflies = uiState.fireflies)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val fgScroll = uiState.camera.scrollX * 2.15f
            val count = 10
            val fgColor = when (uiState.activeWorld) {
                WorldId.STARLIGHT_LAKE -> Color(0x88FF9AD0)
                WorldId.CANDY_LAND -> Color(0x88FFB3D9)
                else -> Color(0x8858CC3C)
            }
            for (i in 0 until count) {
                val fx = ((((i.toFloat() / count) * 2.2f - fgScroll) % 2.2f + 2.2f) % 2.2f - 0.1f) * w
                val fy = h * (0.945f + 0.02f * sin(i * 1.9f))
                drawCircle(color = fgColor, radius = 14f + (i % 3) * 6f, center = Offset(fx, fy))
                if (i % 2 == 0) {
                    drawCircle(color = Color(0xAAFFE866), radius = 5f, center = Offset(fx + 8f, fy - 12f))
                }
            }
        }

        // 5. Top HUD matching reference mockups #2 and #3!
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Top-left: Circular Lia portrait + level badge + 5 bright red hearts!
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Image(
                            painter = painterResource(R.drawable.img_lia_avatar),
                            contentDescription = "Lia",
                            modifier = Modifier
                                .size(50.dp)
                                .shadow(4.dp, CircleShape)
                                .clip(CircleShape)
                                .border(3.dp, RoyalPurpleMid, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(RoyalPurpleMid)
                                .border(1.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (uiState.activeWorld.index + 1).toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                    // Hearts pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x661F3E7A))
                            .border(1.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        repeat(5) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = HeartCoral,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Top-center: Glowing golden star counter pill!
                StarCounterBadge(
                    text = strings.formatMissionProgress(uiState.mission.starsCollected, uiState.mission.starsTarget)
                )

                // Top-right: Glossy purple circular Pause button!
                GlossyCircleIconButton(
                    icon = Icons.Rounded.Pause,
                    contentDescription = strings.paused,
                    topColor = RoyalPurpleTop,
                    bottomColor = RoyalPurpleMid,
                    bevelColor = RoyalPurpleBevel,
                    onClick = onPause,
                    sizeDp = 48,
                    modifier = Modifier.testTag("pause_button")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Compact mission objective pill
            val missionText = when {
                uiState.gamePhase == GamePhase.SPACESHIP_ARRIVING -> strings.spaceshipArriving
                uiState.mission.isReadyForShrine -> strings.missionActivateShrine
                else -> strings.missionCollectStars
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xB8FFFFFF))
                    .border(2.dp, if (uiState.mission.isReadyForShrine) StarlightGold else RoyalPurpleTop, RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (uiState.mission.isReadyForShrine) SunbeamAmber else RoyalPurpleMid,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = missionText,
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepPlumText
                )
            }
        }

        // 6. Bottom Controls: Frosted Virtual Joystick + Glossy Action Buttons
        if (uiState.gamePhase == GamePhase.EXPLORING) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                VirtualJoystick(
                    onInput = onJoystickInput,
                    modifier = Modifier.align(Alignment.BottomStart)
                )

                // Contextual glowing Portal button appears when ready near Star Portal!
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.mission.isReadyForShrine && uiState.isNearShrine,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                ) {
                    InteractShrineButton(
                        label = strings.interact,
                        onClick = {
                            if (uiState.saved.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onActivateShrine()
                        }
                    )
                }

                Row(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SprintHoldButton(
                        label = if (uiState.activeWorld.usesBoat) strings.boost else strings.run,
                        usesBoat = uiState.activeWorld.usesBoat,
                        onHoldChange = onSprintHold
                    )
                    JumpButton(
                        label = if (uiState.activeWorld.usesBoat) strings.sail else strings.jump,
                        usesBoat = uiState.activeWorld.usesBoat,
                        onJump = {
                            if (uiState.saved.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onJump()
                        }
                    )
                }
            }
        }

        // 7. Pause Overlay (bright candy-gloss card)
        if (uiState.gamePhase == GamePhase.PAUSED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x6625124E)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 310.dp)
                        .fillMaxWidth()
                        .padding(24.dp)
                        .shadow(12.dp, RoundedCornerShape(30.dp))
                        .clip(RoundedCornerShape(30.dp))
                        .background(FrostedPanelBg)
                        .border(4.dp, Color.White, RoundedCornerShape(30.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.paused,
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                        color = DeepPlumText
                    )
                    GlossyCandyButton(
                        text = strings.resume,
                        topColor = CandyGreenTop,
                        bottomColor = CandyGreenMid,
                        bevelColor = CandyGreenBevel,
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onResume,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("resume_button")
                    )
                    GlossyCandyButton(
                        text = strings.restart,
                        topColor = OceanBlueTop,
                        bottomColor = OceanBlueMid,
                        bevelColor = OceanBlueBevel,
                        icon = Icons.Rounded.Refresh,
                        onClick = onRestart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("restart_button")
                    )
                    GlossyCandyButton(
                        text = strings.mainMenu,
                        topColor = RoyalPurpleTop,
                        bottomColor = RoyalPurpleMid,
                        bevelColor = RoyalPurpleBevel,
                        icon = Icons.Rounded.Home,
                        onClick = onReturnToMenu,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pause_menu_button")
                    )
                }
            }
        }

        // 8. Level Complete Celebration Overlay matching mockup #3!
        if (uiState.gamePhase == GamePhase.LEVEL_COMPLETE) {
            LevelCompleteOverlay(
                strings = strings,
                worldId = uiState.activeWorld,
                starsCollected = uiState.mission.starsCollected,
                starsTarget = uiState.mission.starsTarget,
                hasNextWorld = nextPlayableWorld != null,
                onNextWorld = onNextWorld,
                onReplay = onRestart,
                onMenu = onReturnToMenu
            )
        }
    }
}

private fun DrawScope.drawStarPortal(
    center: Offset,
    isAwakened: Boolean,
    time: Float,
    radius: Float
) {
    val pulse = 0.85f + 0.15f * sin(time * if (isAwakened) 6.5f else 2.5f)
    val outerGlowColor = if (isAwakened) Color(0xFFFFDC3C) else Color(0xFFC084FC)
    val innerGlowColor = if (isAwakened) Color(0xFFFFFFFF) else Color(0xFF93C5FD)

    drawCircle(
        brush = Brush.radialGradient(
            listOf(outerGlowColor.copy(alpha = (if (isAwakened) 0.72f else 0.42f) * pulse), Color.Transparent),
            center = center,
            radius = radius * 2.1f
        ),
        radius = radius * 2.1f,
        center = center
    )
    drawCircle(
        color = Color(0xFF7B3FE4),
        radius = radius * 0.96f,
        center = center,
        style = Stroke(width = radius * 0.18f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            listOf(innerGlowColor, outerGlowColor, Color(0x998338EC)),
            center = center,
            radius = radius * 0.88f
        ),
        radius = radius * 0.88f,
        center = center
    )
    drawSparkleStar(
        center = center,
        outerRadius = radius * (if (isAwakened) 0.62f else 0.46f) * pulse,
        color = StarlightGold
    )
}

private fun DrawScope.drawCollectibleStar(
    center: Offset,
    radius: Float,
    time: Float,
    alpha: Float
) {
    val glow = 0.7f + 0.3f * sin(time * 4.5f)
    // True 3D spinning foreshortening effect!
    val spinCos = cos(time * 2.8f)
    val spinScaleX = (0.28f + 0.72f * abs(spinCos))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xCCFFF49E).copy(alpha = glow * alpha), Color(0x55FFB703).copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius * 2.2f
        ),
        radius = radius * 2.2f,
        center = center
    )
    drawContext.canvas.save()
    drawContext.canvas.translate(center.x, center.y)
    drawContext.canvas.scale(spinScaleX, 1f)
    drawSparkleStar(center = Offset.Zero, outerRadius = radius, color = SunbeamAmber.copy(alpha = alpha))
    drawSparkleStar(center = Offset(-radius * 0.06f, 0f), outerRadius = radius * 0.88f, color = StarlightGold.copy(alpha = alpha))
    drawSparkleStar(center = Offset.Zero, outerRadius = radius * 0.50f, color = Color(0xFFFFFBE0).copy(alpha = alpha))
    drawContext.canvas.restore()
}
