package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Sailing
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import kotlin.math.hypot

/**
 * Translucent icy-blue frosted joystick matching reference mockup #2 and #3!
 */
@Composable
fun VirtualJoystick(
    onInput: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val outerSize = 128.dp
    val knobSize = 54.dp
    val density = LocalDensity.current
    val maxRadiusPx = remember(density) { with(density) { 40.dp.toPx() } }

    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val isSprinting = remember(knobOffset, maxRadiusPx) {
        hypot(knobOffset.x, knobOffset.y) / maxRadiusPx > 0.78f
    }

    Box(
        modifier = modifier
            .size(outerSize)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = startOffset - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadiusPx) delta * (maxRadiusPx / dist) else delta
                        knobOffset = clamped
                        onInput(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                    },
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onInput(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onInput(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val next = knobOffset + dragAmount
                        val dist = hypot(next.x, next.y)
                        val clamped = if (dist > maxRadiusPx) next * (maxRadiusPx / dist) else next
                        knobOffset = clamped
                        onInput(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55FFFFFF), Color(0x66418AD9)),
                    center = center,
                    radius = r
                ),
                radius = r - 2f
            )
            drawCircle(
                color = if (isSprinting) StarlightGold else Color.White.copy(alpha = 0.85f),
                radius = r - 3f,
                style = Stroke(width = if (isSprinting) 4.5f else 3f)
            )
            // White directional triangles like the mockup
            val arrowColor = Color.White.copy(alpha = 0.9f)
            val d = r * 0.72f
            val s = 7.5f
            val up = Path().apply { moveTo(center.x, center.y - d - s); lineTo(center.x - s, center.y - d + s * 0.4f); lineTo(center.x + s, center.y - d + s * 0.4f); close() }
            val dn = Path().apply { moveTo(center.x, center.y + d + s); lineTo(center.x - s, center.y + d - s * 0.4f); lineTo(center.x + s, center.y + d - s * 0.4f); close() }
            val lf = Path().apply { moveTo(center.x - d - s, center.y); lineTo(center.x - d + s * 0.4f, center.y - s); lineTo(center.x - d + s * 0.4f, center.y + s); close() }
            val rt = Path().apply { moveTo(center.x + d + s, center.y); lineTo(center.x + d - s * 0.4f, center.y - s); lineTo(center.x + d - s * 0.4f, center.y + s); close() }
            drawPath(up, arrowColor); drawPath(dn, arrowColor); drawPath(lf, arrowColor); drawPath(rt, arrowColor)

            // Frosted pearl knob
            val knobCenter = center + knobOffset
            val knobR = with(density) { knobSize.toPx() / 2f }
            drawCircle(color = Color(0x331E3A8A), radius = knobR + 2f, center = knobCenter + Offset(0f, 3f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isSprinting) listOf(Color.White, StarlightGold, SunbeamAmber)
                    else listOf(Color.White, Color(0xFFDEE9FF), Color(0xFFAEC7F5)),
                    center = knobCenter - Offset(6f, 8f),
                    radius = knobR * 1.4f
                ),
                radius = knobR,
                center = knobCenter
            )
            drawCircle(color = Color.White, radius = knobR, center = knobCenter, style = Stroke(width = 3f))
        }
    }
}

@Composable
fun SprintHoldButton(
    label: String,
    usesBoat: Boolean,
    onHoldChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    LaunchedEffect(pressed) { onHoldChange(pressed) }

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .scale(if (pressed) 0.91f else 1f)
                .shadow(5.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    if (pressed) Brush.verticalGradient(listOf(StarlightGold, SunbeamAmber))
                    else Brush.verticalGradient(listOf(Color(0xBB4BA6F5), Color(0xBB255CC4)))
                )
                .border(2.5.dp, Color.White.copy(alpha = 0.92f), CircleShape)
                .clickable(interactionSource = interactionSource, indication = null, onClick = {})
                .testTag("sprint_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (usesBoat) Icons.Rounded.RocketLaunch else Icons.Rounded.DirectionsRun,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}

@Composable
fun JumpButton(
    label: String,
    usesBoat: Boolean,
    onJump: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(listOf(Color(0xCC5FC6FF), Color(0xCC216AD8)))
                )
                .border(3.dp, Color.White.copy(alpha = 0.95f), CircleShape)
                .clickable(onClick = onJump)
                .testTag("jump_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (usesBoat) Icons.Rounded.Sailing else Icons.Rounded.ArrowUpward,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}

@Composable
fun InteractShrineButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlossyCandyButton(
        text = label,
        topColor = StarlightGold,
        bottomColor = SunbeamAmber,
        bevelColor = GoldBevel,
        icon = Icons.Rounded.AutoAwesome,
        onClick = onClick,
        height = 50.dp,
        modifier = modifier.testTag("interact_shrine_button")
    )
}
