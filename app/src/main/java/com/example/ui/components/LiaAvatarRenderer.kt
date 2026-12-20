package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.core.model.*
import com.example.ui.theme.StarlightGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Match aligned 420x525 3D animation frame ratio
const val LIA_ASPECT_RATIO = 420f / 525f
const val LIA_PORTRAIT_ASPECT_RATIO = 359f / 820f

@Composable
fun LiaAvatarRenderer(
    customization: CharacterCustomization,
    ambientTime: Float,
    modifier: Modifier = Modifier,
    motionPose: LiaMotionPose = LiaMotionPose.IDLE,
    turnAngleY: Float = 0f,
    facingRight: Boolean = true,
    usesBoat: Boolean = false,
    tiltDegrees: Float = 0f,
    squashX: Float = 1f,
    squashY: Float = 1f,
    showFairyCompanion: Boolean = false,
    bobOffsetFraction: Float = 0f,
    isPortraitStudio: Boolean = false
) {
    if (isPortraitStudio) {
        LiaPortraitStudioView(
            customization = customization,
            ambientTime = ambientTime,
            showFairyCompanion = showFairyCompanion,
            bobOffsetFraction = bobOffsetFraction,
            modifier = modifier
        )
        return
    }

    // Load all 5 aligned Pixar 3D animation frames + matching real-time color masks!
    val idleImg = ImageBitmap.imageResource(R.drawable.img_lia_frame_idle)
    val passImg = ImageBitmap.imageResource(R.drawable.img_lia_frame_pass)
    val walkImg = ImageBitmap.imageResource(R.drawable.img_lia_frame_walk)
    val runImg = ImageBitmap.imageResource(R.drawable.img_lia_frame_run)
    val jumpImg = ImageBitmap.imageResource(R.drawable.img_lia_frame_jump)

    val idleH = ImageBitmap.imageResource(R.drawable.img_lia_fh_idle)
    val passH = ImageBitmap.imageResource(R.drawable.img_lia_fh_pass)
    val walkH = ImageBitmap.imageResource(R.drawable.img_lia_fh_walk)
    val runH = ImageBitmap.imageResource(R.drawable.img_lia_fh_run)
    val jumpH = ImageBitmap.imageResource(R.drawable.img_lia_fh_jump)

    val idleO = ImageBitmap.imageResource(R.drawable.img_lia_fo_idle)
    val passO = ImageBitmap.imageResource(R.drawable.img_lia_fo_pass)
    val walkO = ImageBitmap.imageResource(R.drawable.img_lia_fo_walk)
    val runO = ImageBitmap.imageResource(R.drawable.img_lia_fo_run)
    val jumpO = ImageBitmap.imageResource(R.drawable.img_lia_fo_jump)

    val idleS = ImageBitmap.imageResource(R.drawable.img_lia_fs_idle)
    val passS = ImageBitmap.imageResource(R.drawable.img_lia_fs_pass)
    val walkS = ImageBitmap.imageResource(R.drawable.img_lia_fs_walk)
    val runS = ImageBitmap.imageResource(R.drawable.img_lia_fs_run)
    val jumpS = ImageBitmap.imageResource(R.drawable.img_lia_fs_jump)

    val kittenImg = ImageBitmap.imageResource(R.drawable.img_kitten_sprite)

    val activeImg = when (motionPose) {
        LiaMotionPose.IDLE -> idleImg
        LiaMotionPose.PASS -> passImg
        LiaMotionPose.WALK -> walkImg
        LiaMotionPose.RUN -> runImg
        LiaMotionPose.JUMP -> jumpImg
    }
    val activeHairMask = when (motionPose) {
        LiaMotionPose.IDLE -> idleH
        LiaMotionPose.PASS -> passH
        LiaMotionPose.WALK -> walkH
        LiaMotionPose.RUN -> runH
        LiaMotionPose.JUMP -> jumpH
    }
    val activeOutfitMask = when (motionPose) {
        LiaMotionPose.IDLE -> idleO
        LiaMotionPose.PASS -> passO
        LiaMotionPose.WALK -> walkO
        LiaMotionPose.RUN -> runO
        LiaMotionPose.JUMP -> jumpO
    }
    val activeShoeMask = when (motionPose) {
        LiaMotionPose.IDLE -> idleS
        LiaMotionPose.PASS -> passS
        LiaMotionPose.WALK -> walkS
        LiaMotionPose.RUN -> runS
        LiaMotionPose.JUMP -> jumpS
    }

    val hairFilter = remember(customization.hairColor) {
        ColorFilter.tint(customization.hairColor.tint, BlendMode.SrcIn)
    }
    val dressFilter = remember(customization.outfitColor) {
        ColorFilter.tint(customization.outfitColor.tint, BlendMode.SrcIn)
    }
    val shoeFilter = remember(customization.shoeColor) {
        ColorFilter.tint(customization.shoeColor.tint, BlendMode.SrcIn)
    }

    Box(modifier = modifier.aspectRatio(LIA_ASPECT_RATIO)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                    // TRUE 3D Y-axis turn rotation when changing left <-> right!
                    rotationY = turnAngleY
                    cameraDistance = 14f * density
                    scaleX = squashX
                    scaleY = squashY
                    // Tilt slightly forward into movement direction (compensating for Y-turn flip!)
                    rotationZ = if (facingRight) tiltDegrees else -tiltDegrees
                    transformOrigin = TransformOrigin(0.5f, 0.94f)
                    translationY = size.height * bobOffsetFraction
                }
        ) {
            val w = size.width
            val h = size.height
            val dstSize = IntSize(w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1))

            // 1. Back-layer magic aura / wings / star cape
            if (customization.accessory == AccessoryOption.MAGIC_AURA) {
                drawMagicAura(w, h, ambientTime, customization.outfitColor.tint)
            }
            if (customization.outfitStyle == OutfitStyleOption.STAR_CAPE) {
                drawStarCape(w, h, ambientTime, customization.outfitColor.tint)
            }
            if (customization.accessory == AccessoryOption.FAIRY_WINGS) {
                drawFairyWings(w, h, ambientTime)
            }

            // 2. Active Pixar-style 3D animated frame!
            drawImage(image = activeImg, dstOffset = IntOffset.Zero, dstSize = dstSize)

            // 3. Real-time color customization applied seamlessly across ALL walk/run/jump poses!
            if (!customization.hairColor.isOriginal) {
                drawImage(
                    image = activeHairMask, dstOffset = IntOffset.Zero, dstSize = dstSize,
                    alpha = 0.85f, colorFilter = hairFilter, blendMode = BlendMode.Color
                )
                drawImage(
                    image = activeHairMask, dstOffset = IntOffset.Zero, dstSize = dstSize,
                    alpha = 0.22f, colorFilter = hairFilter, blendMode = BlendMode.Overlay
                )
            }
            if (!customization.outfitColor.isOriginal) {
                drawImage(
                    image = activeOutfitMask, dstOffset = IntOffset.Zero, dstSize = dstSize,
                    alpha = 0.88f, colorFilter = dressFilter, blendMode = BlendMode.Color
                )
                drawImage(
                    image = activeOutfitMask, dstOffset = IntOffset.Zero, dstSize = dstSize,
                    alpha = 0.22f, colorFilter = dressFilter, blendMode = BlendMode.Overlay
                )
            }
            if (!customization.shoeColor.isOriginal) {
                drawImage(
                    image = activeShoeMask, dstOffset = IntOffset.Zero, dstSize = dstSize,
                    alpha = 0.88f, colorFilter = shoeFilter, blendMode = BlendMode.Color
                )
            }

            // 4. Floating crown/halo/aura accents anchored cleanly above head
            if (customization.accessory == AccessoryOption.STAR_TIARA) {
                drawStarTiara(w, h, ambientTime, isFrameMode = true)
            } else if (customization.accessory == AccessoryOption.HALO_SPARK) {
                drawHaloSpark(w, h, ambientTime, isFrameMode = true)
            }

            // 5. Pink & gold star boat with Milo kitten inside for Waterfall Lake world!
            if (usesBoat) {
                val kw = (w * 0.34f).toInt().coerceAtLeast(1)
                val kh = (kw * (280f / 225f)).toInt().coerceAtLeast(1)
                drawImage(
                    image = kittenImg,
                    dstOffset = IntOffset((w * 0.59f).toInt(), (h * 0.56f).toInt()),
                    dstSize = IntSize(kw, kh)
                )
                drawPinkStarBoat(w, h, ambientTime, isFrameMode = true)
            }
        }
    }
}

/**
 * High-resolution front-facing Lia view used in the Customization Studio,
 * with full 4-channel masked recoloring (hair, outfit, eyes, sneakers) + animated natural blinking!
 */
@Composable
private fun LiaPortraitStudioView(
    customization: CharacterCustomization,
    ambientTime: Float,
    showFairyCompanion: Boolean,
    bobOffsetFraction: Float,
    modifier: Modifier = Modifier
) {
    val baseImg = ImageBitmap.imageResource(R.drawable.img_lia_sprite)
    val hairMask = ImageBitmap.imageResource(R.drawable.img_lia_hair_mask)
    val dressMask = ImageBitmap.imageResource(R.drawable.img_lia_dress_mask)
    val eyeMask = ImageBitmap.imageResource(R.drawable.img_lia_eye_mask)
    val bootsMask = ImageBitmap.imageResource(R.drawable.img_lia_boots_mask)

    val hairFilter = remember(customization.hairColor) { ColorFilter.tint(customization.hairColor.tint, BlendMode.SrcIn) }
    val dressFilter = remember(customization.outfitColor) { ColorFilter.tint(customization.outfitColor.tint, BlendMode.SrcIn) }
    val eyeFilter = remember(customization.eyeColor) { ColorFilter.tint(customization.eyeColor.tint, BlendMode.SrcIn) }
    val bootsFilter = remember(customization.shoeColor) { ColorFilter.tint(customization.shoeColor.tint, BlendMode.SrcIn) }

    // Natural eye blink pulse every ~3.4 seconds!
    val blinkCycle = ambientTime % 3.4f
    val blinkAmount = when {
        blinkCycle in 3.22f..3.30f -> (blinkCycle - 3.22f) / 0.08f
        blinkCycle in 3.30f..3.38f -> 1f - (blinkCycle - 3.30f) / 0.08f
        else -> 0f
    }.coerceIn(0f, 1f)

    Box(modifier = modifier.aspectRatio(LIA_PORTRAIT_ASPECT_RATIO)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                    transformOrigin = TransformOrigin(0.5f, 0.94f)
                    translationY = size.height * bobOffsetFraction
                    rotationZ = sin(ambientTime * 1.4f) * 1.6f
                }
        ) {
            val w = size.width
            val h = size.height
            val dstSize = IntSize(w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1))

            if (customization.accessory == AccessoryOption.MAGIC_AURA) {
                drawMagicAura(w, h, ambientTime, customization.outfitColor.tint)
            }
            if (customization.outfitStyle == OutfitStyleOption.STAR_CAPE) {
                drawStarCape(w, h, ambientTime, customization.outfitColor.tint)
            }
            if (customization.accessory == AccessoryOption.FAIRY_WINGS) {
                drawFairyWings(w, h, ambientTime)
            }

            drawImage(image = baseImg, dstOffset = IntOffset.Zero, dstSize = dstSize)

            if (!customization.hairColor.isOriginal) {
                drawImage(hairMask, dstSize = dstSize, alpha = 0.85f, colorFilter = hairFilter, blendMode = BlendMode.Color)
                drawImage(hairMask, dstSize = dstSize, alpha = 0.25f, colorFilter = hairFilter, blendMode = BlendMode.Overlay)
            }
            if (!customization.outfitColor.isOriginal) {
                drawImage(dressMask, dstSize = dstSize, alpha = 0.90f, colorFilter = dressFilter, blendMode = BlendMode.Color)
                drawImage(dressMask, dstSize = dstSize, alpha = 0.22f, colorFilter = dressFilter, blendMode = BlendMode.Overlay)
            }
            if (!customization.eyeColor.isOriginal) {
                drawImage(eyeMask, dstSize = dstSize, alpha = 0.95f, colorFilter = eyeFilter, blendMode = BlendMode.Color)
                drawImage(eyeMask, dstSize = dstSize, alpha = 0.42f, colorFilter = eyeFilter, blendMode = BlendMode.Screen)
            }
            if (!customization.shoeColor.isOriginal) {
                drawImage(bootsMask, dstSize = dstSize, alpha = 0.90f, colorFilter = bootsFilter, blendMode = BlendMode.Color)
            }

            // Natural blinking eyelids over Lia's eyes!
            if (blinkAmount > 0.05f) {
                val skinLid = Color(0xFFF6C8B2)
                val lh = h * 0.055f * blinkAmount
                drawOval(skinLid, Offset(w * 0.24f, h * 0.205f), Size(w * 0.16f, lh))
                drawOval(skinLid, Offset(w * 0.46f, h * 0.202f), Size(w * 0.16f, lh))
            }

            if (customization.outfitStyle == OutfitStyleOption.FAIRY_SASH) {
                drawFairySash(w, h, ambientTime)
            }
            when (customization.hairStyle) {
                HairStyleOption.STAR_PONYTAIL -> drawHairRibbon(w, h, customization.outfitColor.tint, ambientTime)
                HairStyleOption.FAIRY_WAVES -> drawHairSparkles(w, h, ambientTime)
                HairStyleOption.CROWN_BUN -> drawCrownShimmer(w, h, ambientTime)
                HairStyleOption.EXPLORER_BRAIDS -> Unit
            }

            drawEyeSparkleAccent(w, h, customization.eyeShape, ambientTime)
            if (customization.noseStyle == NoseStyleOption.FRECKLED) drawFreckles(w, h)
            if (customization.mouthStyle == MouthStyleOption.WONDER) drawWonderAura(w, h, ambientTime)

            when (customization.accessory) {
                AccessoryOption.STAR_TIARA -> drawStarTiara(w, h, ambientTime, isFrameMode = false)
                AccessoryOption.HALO_SPARK -> drawHaloSpark(w, h, ambientTime, isFrameMode = false)
                AccessoryOption.FOREST_FLOWER -> drawForestFlower(w, h, ambientTime)
                else -> Unit
            }

            if (showFairyCompanion) {
                val fx = w * 0.90f + sin(ambientTime * 2.4f) * (w * 0.05f)
                val fy = h * 0.30f + cos(ambientTime * 3.1f) * (h * 0.025f)
                drawFairyCompanion(Offset(fx, fy), radius = w * 0.09f, time = ambientTime)
            }
        }
    }
}

private fun DrawScope.drawStarCape(w: Float, h: Float, time: Float, color: Color) {
    val sway = sin(time * 3.2f) * w * 0.04f
    val path = Path().apply {
        moveTo(w * 0.32f, h * 0.36f)
        lineTo(w * 0.64f, h * 0.36f)
        cubicTo(w * 0.78f + sway, h * 0.56f, w * 0.84f + sway, h * 0.70f, w * 0.70f + sway, h * 0.78f)
        lineTo(w * 0.22f + sway * 0.8f, h * 0.76f)
        cubicTo(w * 0.14f + sway, h * 0.62f, w * 0.22f, h * 0.48f, w * 0.32f, h * 0.36f)
        close()
    }
    drawPath(path, Brush.verticalGradient(listOf(color.copy(alpha = 0.86f), Color(0xFF6A29C9).copy(alpha = 0.76f))))
    drawPath(path, StarlightGold.copy(alpha = 0.85f), style = Stroke(width = w * 0.01f))
}

private fun DrawScope.drawFairyWings(w: Float, h: Float, time: Float) {
    val flap = 0.90f + sin(time * 8.5f) * 0.10f
    val wingBrush = Brush.radialGradient(
        colors = listOf(Color(0xBBFFFFFF), Color(0x88FFF6A9), Color(0x77FF9CE3)),
        center = Offset(w * 0.48f, h * 0.44f),
        radius = w * 0.45f
    )
    listOf(-1f, 1f).forEach { dir ->
        withTransform({
            scale(scaleX = dir * flap, scaleY = 1f, pivot = Offset(w * 0.48f, h * 0.44f))
        }) {
            val upper = Path().apply {
                moveTo(w * 0.46f, h * 0.43f)
                cubicTo(w * 0.24f, h * 0.26f, w * 0.04f, h * 0.32f, w * 0.16f, h * 0.50f)
                cubicTo(w * 0.28f, h * 0.56f, w * 0.38f, h * 0.51f, w * 0.46f, h * 0.43f)
                close()
            }
            val lower = Path().apply {
                moveTo(w * 0.46f, h * 0.47f)
                cubicTo(w * 0.24f, h * 0.52f, w * 0.14f, h * 0.64f, w * 0.28f, h * 0.66f)
                cubicTo(w * 0.38f, h * 0.65f, w * 0.42f, h * 0.55f, w * 0.46f, h * 0.47f)
                close()
            }
            drawPath(upper, wingBrush)
            drawPath(upper, Color.White, style = Stroke(width = w * 0.008f))
            drawPath(lower, wingBrush)
            drawPath(lower, StarlightGold.copy(alpha = 0.85f), style = Stroke(width = w * 0.007f))
        }
    }
}

private fun DrawScope.drawMagicAura(w: Float, h: Float, time: Float, color: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            listOf(color.copy(alpha = 0.36f), Color(0x33FFDC3C), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.48f),
            radius = w * 0.50f
        ),
        radius = w * 0.50f,
        center = Offset(w * 0.5f, h * 0.48f)
    )
    for (i in 0 until 5) {
        val a = time * 1.8f + i * (2f * PI.toFloat() / 5f)
        drawSparkleStar(
            center = Offset(w * 0.5f + w * 0.38f * cos(a), h * 0.48f + h * 0.28f * sin(a)),
            outerRadius = w * (0.025f + 0.008f * sin(time * 4f + i)),
            color = if (i % 2 == 0) StarlightGold else Color(0xFFFF9CE3)
        )
    }
}

private fun DrawScope.drawStarTiara(w: Float, h: Float, time: Float, isFrameMode: Boolean) {
    val cx = if (isFrameMode) w * 0.53f else w * 0.43f
    val cy = if (isFrameMode) h * 0.14f else h * 0.135f
    val rw = if (isFrameMode) w * 0.10f else w * 0.17f
    val arc = Path().apply {
        moveTo(cx - rw, cy + h * 0.016f)
        quadraticTo(cx, cy - h * 0.02f, cx + rw, cy + h * 0.016f)
    }
    drawPath(arc, color = StarlightGold, style = Stroke(width = rw * 0.12f, cap = StrokeCap.Round))
    drawSparkleStar(Offset(cx, cy - h * 0.015f), rw * (0.34f + 0.05f * sin(time * 4.5f)), Color(0xFFFFF5B8))
    drawCircle(Color(0xFFFF4DA6), rw * 0.12f, Offset(cx, cy - h * 0.015f))
}

private fun DrawScope.drawHaloSpark(w: Float, h: Float, time: Float, isFrameMode: Boolean) {
    val cx = if (isFrameMode) w * 0.52f else w * 0.44f
    val cy = (if (isFrameMode) h * 0.048f else h * 0.048f) + sin(time * 3.0f) * h * 0.006f
    val rw = if (isFrameMode) w * 0.16f else w * 0.24f
    drawOval(StarlightGold, Offset(cx - rw, cy), Size(rw * 2f, h * 0.030f), style = Stroke(width = rw * 0.08f))
    drawSparkleStar(Offset(cx + rw * cos(time * 2.5f), cy + h * 0.015f), rw * 0.16f, Color.White)
}

private fun DrawScope.drawForestFlower(w: Float, h: Float, time: Float) {
    val center = Offset(w * 0.22f, h * 0.16f)
    for (i in 0 until 5) {
        val a = i * (2f * PI.toFloat() / 5f) + time * 0.25f
        drawCircle(Color(0xFFFF68B8), w * 0.032f, Offset(center.x + cos(a) * w * 0.045f, center.y + sin(a) * w * 0.045f))
    }
    drawCircle(StarlightGold, w * 0.026f, center)
}

private fun DrawScope.drawHairRibbon(w: Float, h: Float, color: Color, time: Float) {
    val bowCenter = Offset(w * 0.62f, h * 0.088f)
    val sway = sin(time * 3.5f) * w * 0.014f
    drawOval(color, Offset(bowCenter.x - w * 0.08f, bowCenter.y - h * 0.018f), Size(w * 0.08f, h * 0.034f))
    drawOval(color, Offset(bowCenter.x, bowCenter.y - h * 0.018f + sway * 0.2f), Size(w * 0.08f, h * 0.034f))
    drawCircle(StarlightGold, w * 0.024f, bowCenter)
}

private fun DrawScope.drawHairSparkles(w: Float, h: Float, time: Float) {
    listOf(Offset(0.24f, 0.16f), Offset(0.76f, 0.22f), Offset(0.84f, 0.34f)).forEachIndexed { idx, p ->
        val pulse = 0.5f + 0.5f * sin(time * 4.2f + idx * 1.9f)
        drawSparkleStar(Offset(w * p.x, h * p.y), w * (0.028f + 0.02f * pulse), Color(0xFFFFF5B8).copy(alpha = 0.55f + 0.45f * pulse))
    }
}

private fun DrawScope.drawCrownShimmer(w: Float, h: Float, time: Float) {
    val pulse = 0.55f + 0.45f * sin(time * 3.4f)
    drawArc(StarlightGold.copy(alpha = pulse), 195f, 150f, false, Offset(w * 0.20f, h * 0.095f), Size(w * 0.48f, h * 0.08f), style = Stroke(width = w * 0.014f, cap = StrokeCap.Round))
}

private fun DrawScope.drawFairySash(w: Float, h: Float, time: Float) {
    val sway = sin(time * 3.0f) * w * 0.018f
    drawLine(StarlightGold, Offset(w * 0.30f, h * 0.54f), Offset(w * 0.62f, h * 0.54f), strokeWidth = w * 0.02f, cap = StrokeCap.Round)
    val ribbon = Path().apply {
        moveTo(w * 0.38f, h * 0.54f)
        quadraticTo(w * 0.32f + sway, h * 0.65f, w * 0.28f + sway * 1.5f, h * 0.72f)
    }
    drawPath(ribbon, Color(0xFF7AF5E8), style = Stroke(width = w * 0.022f, cap = StrokeCap.Round))
}

private fun DrawScope.drawEyeSparkleAccent(w: Float, h: Float, shape: EyeShapeOption, time: Float) {
    val leftEye = Offset(w * 0.335f, h * 0.232f)
    val rightEye = Offset(w * 0.54f, h * 0.228f)
    when (shape) {
        EyeShapeOption.STARLIGHT -> {
            val r = w * (0.018f + 0.005f * sin(time * 5f))
            drawSparkleStar(leftEye, r, Color.White)
            drawSparkleStar(rightEye, r, Color.White)
        }
        EyeShapeOption.BRIGHT -> {
            drawCircle(Color(0xEEFFFFFF), w * 0.013f, leftEye)
            drawCircle(Color(0xEEFFFFFF), w * 0.013f, rightEye)
        }
        EyeShapeOption.GENTLE -> {
            drawCircle(Color(0xAAFFF6CC), w * 0.012f, leftEye)
            drawCircle(Color(0xAAFFF6CC), w * 0.012f, rightEye)
        }
        EyeShapeOption.SPARKLE -> Unit
    }
}

private fun DrawScope.drawFreckles(w: Float, h: Float) {
    val c = Color(0x88C87355)
    listOf(
        Offset(0.32f, 0.278f), Offset(0.34f, 0.284f), Offset(0.30f, 0.282f),
        Offset(0.55f, 0.275f), Offset(0.53f, 0.281f), Offset(0.57f, 0.279f)
    ).forEach { p -> drawCircle(c, w * 0.007f, Offset(w * p.x, h * p.y)) }
}

private fun DrawScope.drawWonderAura(w: Float, h: Float, time: Float) {
    drawSparkleStar(Offset(w * 0.66f, h * 0.29f), w * (0.028f + 0.012f * (0.5f + 0.5f * sin(time * 4f))), StarlightGold)
}

private fun DrawScope.drawPinkStarBoat(w: Float, h: Float, time: Float, isFrameMode: Boolean) {
    val hullTop = h * 0.77f
    val hullBottom = h * 0.96f
    val leftX = if (isFrameMode) w * 0.06f else -w * 0.36f
    val rightX = if (isFrameMode) w * 0.96f else w * 1.48f
    val midX = (leftX + rightX) / 2f
    val ripple = sin(time * 4.2f) * w * 0.02f

    // Crisp splash ripples around boat
    drawOval(
        color = Color(0xBBFFFFFF),
        topLeft = Offset(leftX - w * 0.06f + ripple, h * 0.91f),
        size = Size((rightX - leftX) + w * 0.12f, h * 0.095f),
        style = Stroke(width = w * 0.016f)
    )
    val hull = Path().apply {
        moveTo(leftX, hullTop + h * 0.01f)
        quadraticTo(midX, hullTop + h * 0.06f, rightX, hullTop - h * 0.02f)
        quadraticTo(rightX - w * 0.08f, hullBottom, midX, hullBottom)
        quadraticTo(leftX + w * 0.08f, hullBottom, leftX, hullTop + h * 0.01f)
        close()
    }
    drawPath(hull, Brush.verticalGradient(listOf(Color(0xFFFF68B8), Color(0xFFB52E8A))))
    val rim = Path().apply {
        moveTo(leftX, hullTop + h * 0.01f)
        quadraticTo(midX, hullTop + h * 0.06f, rightX, hullTop - h * 0.02f)
    }
    drawPath(rim, Color(0xFFFFBD6B), style = Stroke(width = w * 0.036f, cap = StrokeCap.Round))
    drawPath(hull, Color.White.copy(alpha = 0.78f), style = Stroke(width = w * 0.012f))
    drawSparkleStar(Offset(leftX + (rightX - leftX) * 0.25f, hullTop + h * 0.11f), w * 0.075f, StarlightGold)
    drawSparkleStar(Offset(leftX + (rightX - leftX) * 0.72f, hullTop + h * 0.095f), w * 0.055f, StarlightGold)
}

fun DrawScope.drawFairyCompanion(center: Offset, radius: Float, time: Float) {
    val wingFlap = 0.72f + 0.35f * abs(sin(time * 11f))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xCCFFF8C4), Color(0x667EFF8E), Color.Transparent), center, radius * 2.3f),
        radius = radius * 2.3f,
        center = center
    )
    listOf(-1f, 1f).forEach { side ->
        drawOval(
            color = Color(0xEEFFFDF0),
            topLeft = Offset(center.x + side * radius * 0.2f - (if (side < 0) radius * 1.2f * wingFlap else 0f), center.y - radius * 0.85f),
            size = Size(radius * 1.2f * wingFlap, radius * 0.88f)
        )
    }
    drawCircle(Color(0xFF5CE63E), radius * 0.65f, Offset(center.x, center.y + radius * 0.45f))
    drawCircle(Color(0xFFFFD8C2), radius * 0.56f, Offset(center.x, center.y - radius * 0.18f))
    drawCircle(Color(0xFF8C4C28), radius * 0.38f, Offset(center.x, center.y - radius * 0.55f))
    drawSparkleStar(Offset(center.x - radius * 0.8f, center.y + radius * 0.75f), radius * 0.45f, StarlightGold)
}

fun DrawScope.drawSparkleStar(center: Offset, outerRadius: Float, color: Color) {
    val path = Path()
    val inner = outerRadius * 0.40f
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else inner
        val a = i * (PI.toFloat() / 5f) - (PI.toFloat() / 2f)
        val x = center.x + cos(a) * r
        val y = center.y + sin(a) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}
