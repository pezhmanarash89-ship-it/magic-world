package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.model.Firefly
import com.example.ui.theme.*
import kotlin.math.sin

/**
 * Signature chunky glossy candy-pill button matching the user's fairytale mockups
 * (green Play/Save/Next Level, purple Settings/Back, berry pink Achievements).
 */
@Composable
fun GlossyCandyButton(
    text: String,
    topColor: Color,
    bottomColor: Color,
    bevelColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    height: Dp = 54.dp,
    cornerRadius: Dp = 28.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .heightIn(min = height)
            .scale(if (pressed) 0.96f else 1f)
            .shadow(if (pressed) 2.dp else 7.dp, RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius))
            .background(bevelColor)
            .padding(bottom = if (pressed) 1.dp else 5.dp)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(2.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(cornerRadius))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Glossy top specular sheen pill
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.86f)
                .padding(top = 4.dp)
                .height(height * 0.28f)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.50f), Color.White.copy(alpha = 0.05f))
                    )
                )
        )
        Row(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}

@Composable
fun GlossyCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    topColor: Color,
    bottomColor: Color,
    bevelColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sizeDp: Int = 50
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .shadow(5.dp, CircleShape)
            .clip(CircleShape)
            .background(bevelColor)
            .padding(bottom = 3.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(2.dp, Color.White.copy(alpha = 0.9f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size((sizeDp * 0.52f).dp)
        )
    }
}

@Composable
fun AmbientFirefliesOverlay(
    fireflies: List<Firefly>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        fireflies.forEach { f ->
            val fx = f.x * size.width
            val fy = (f.y + sin(f.phase * 0.8f) * 0.025f) * size.height
            val pulse = 0.35f + 0.65f * (0.5f + 0.5f * sin(f.phase))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xCCFFF8B8).copy(alpha = pulse), Color.Transparent),
                    center = Offset(fx, fy),
                    radius = f.radius * 4.2f
                ),
                radius = f.radius * 4.2f,
                center = Offset(fx, fy)
            )
            drawSparkleStar(
                center = Offset(fx, fy),
                outerRadius = f.radius * (1.2f + pulse * 0.9f),
                color = Color.White.copy(alpha = pulse)
            )
        }
    }
}

@Composable
fun LanguageToggleChip(
    label: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(RoyalPurpleTop, RoyalPurpleMid)))
            .border(2.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(24.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("language_toggle_chip"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Language,
            contentDescription = label,
            tint = StarlightGold,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
        )
    }
}

@Composable
fun StarCounterBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .shadow(4.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(listOf(Color(0xD8295CA8), Color(0xD84838A3)))
            )
            .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = StarlightGold,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}

@Composable
fun FantasyTopBar(
    title: String,
    backContentDescription: String,
    onBack: () -> Unit,
    trailing: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlossyCircleIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = backContentDescription,
            topColor = RoyalPurpleTop,
            bottomColor = RoyalPurpleMid,
            bevelColor = RoyalPurpleBevel,
            onClick = onBack,
            sizeDp = 50,
            modifier = Modifier.testTag("top_back_button")
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier
                .weight(1f)
                .shadow(0.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = trailing
        )
    }
}

@Composable
fun AchievementToastBanner(
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(StarlightGold, SunbeamAmber)))
            .border(2.dp, Color.White, RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = DeepPlumText,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = DeepPlumText
        )
    }
}
