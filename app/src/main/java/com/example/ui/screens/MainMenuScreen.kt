package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.localization.GameStrings
import com.example.game.GameUiState
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun MainMenuScreen(
    uiState: GameUiState,
    strings: GameStrings,
    onPlay: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenWorlds: () -> Unit,
    onOpenAchievements: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Bright sunlit fairytale castle hero key art (Lia + green fairy + Milo kitten!)
        Image(
            painter = painterResource(id = R.drawable.img_hero_magic_world),
            contentDescription = strings.appTitle,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Subtle sunlit sky vignette only at top & bottom for crisp button/title readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to SkyAzureTop.copy(alpha = 0.25f),
                        0.28f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1.0f to Color(0x8835196E)
                    )
                )
        )

        AmbientFirefliesOverlay(fireflies = uiState.fireflies)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Star counter & Language toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StarCounterBadge(text = uiState.saved.totalStarsCollected.toString())
                LanguageToggleChip(
                    label = strings.toggleLangLabel,
                    onToggle = onToggleLanguage
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Glossy purple-and-gold game logo banner matching mockup #3!
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .shadow(10.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(RoyalPurpleTop.copy(alpha = 0.92f), RoyalPurpleMid.copy(alpha = 0.92f))
                        )
                    )
                    .border(3.dp, StarlightGold, RoundedCornerShape(30.dp))
                    .padding(horizontal = 26.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Star, null, tint = StarlightGold, modifier = Modifier.size(26.dp))
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                        color = StarlightGold,
                        textAlign = TextAlign.Center
                    )
                    Icon(Icons.Rounded.Star, null, tint = StarlightGold, modifier = Modifier.size(26.dp))
                }
                Text(
                    text = strings.appSubtitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Chunky candy-gloss button stack matching reference mockup #3!
            Column(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlossyCandyButton(
                    text = if (uiState.saved.levelsCompletedCount > 0) strings.continueAdventure else strings.play,
                    topColor = CandyGreenTop,
                    bottomColor = CandyGreenMid,
                    bevelColor = CandyGreenBevel,
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onPlay,
                    height = 60.dp,
                    cornerRadius = 30.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("main_play_button")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlossyCandyButton(
                        text = strings.customize,
                        topColor = RoyalPurpleTop,
                        bottomColor = RoyalPurpleMid,
                        bevelColor = RoyalPurpleBevel,
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = onOpenCustomize,
                        height = 52.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("main_customize_button")
                    )
                    GlossyCandyButton(
                        text = strings.worlds,
                        topColor = OceanBlueTop,
                        bottomColor = OceanBlueMid,
                        bevelColor = OceanBlueBevel,
                        icon = Icons.Rounded.Public,
                        onClick = onOpenWorlds,
                        height = 52.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("main_worlds_button")
                    )
                }

                GlossyCandyButton(
                    text = strings.achievements,
                    topColor = BerryPinkTop,
                    bottomColor = BerryPinkMid,
                    bevelColor = BerryPinkBevel,
                    icon = Icons.Rounded.EmojiEvents,
                    onClick = onOpenAchievements,
                    height = 50.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("main_achievements_button")
                )
            }
        }
    }
}
