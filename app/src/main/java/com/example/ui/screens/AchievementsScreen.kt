package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.localization.GameStrings
import com.example.game.GameUiState
import com.example.ui.components.AmbientFirefliesOverlay
import com.example.ui.components.FantasyTopBar
import com.example.ui.components.StarCounterBadge
import com.example.ui.theme.*

@Composable
fun AchievementsScreen(
    uiState: GameUiState,
    strings: GameStrings,
    onToggleHaptics: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val allAchievements = listOf(
        Triple("first_star", Icons.Rounded.Star, "first_star" in uiState.saved.unlockedAchievements),
        Triple("forest_hero", Icons.Rounded.Park, "forest_hero" in uiState.saved.unlockedAchievements),
        Triple("lake_captain", Icons.Rounded.Sailing, "lake_captain" in uiState.saved.unlockedAchievements),
        Triple("candy_star", Icons.Rounded.Cake, "candy_star" in uiState.saved.unlockedAchievements),
        Triple("fashion_star", Icons.Rounded.AutoAwesome, "fashion_star" in uiState.saved.unlockedAchievements),
        Triple("sky_jumper", Icons.Rounded.FlightTakeoff, "sky_jumper" in uiState.saved.unlockedAchievements)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyAzureTop, SkyAzureMid, FrostedLavender)))
    ) {
        AmbientFirefliesOverlay(fireflies = uiState.fireflies)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            FantasyTopBar(
                title = strings.achievements,
                backContentDescription = strings.back,
                onBack = onBack,
                trailing = {
                    StarCounterBadge(text = uiState.saved.totalStarsCollected.toString())
                }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BrightStatCard(strings.totalStars, uiState.saved.totalStarsCollected.toString(), StarlightGold, Icons.Rounded.Star, Modifier.weight(1f))
                        BrightStatCard(strings.worldsCleared, uiState.saved.completedWorlds.size.toString(), CandyGreenMid, Icons.Rounded.CheckCircle, Modifier.weight(1f))
                        BrightStatCard(strings.jumpsDone, uiState.saved.totalJumps.toString(), BerryPinkMid, Icons.Rounded.ArrowUpward, Modifier.weight(1f))
                    }
                }

                items(allAchievements) { (id, icon, unlocked) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(5.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .background(FrostedPanelBg)
                            .border(
                                width = 2.5.dp,
                                color = if (unlocked) StarlightGold else Color.White,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (unlocked) Brush.verticalGradient(listOf(StarlightGold, SunbeamAmber))
                                    else Brush.verticalGradient(listOf(SoftVioletCard, Color(0xFFC5B1EE)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (unlocked) DeepPlumText else IndigoBodyText,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.achievementTitle(id),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DeepPlumText
                            )
                            Text(
                                text = strings.achievementDesc(id),
                                style = MaterialTheme.typography.bodyMedium,
                                color = IndigoBodyText
                            )
                        }
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (unlocked) CandyGreenMid else LockedSlate,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .background(FrostedPanelBg)
                            .border(2.dp, Color.White, RoundedCornerShape(22.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Vibration, null, tint = RoyalPurpleMid)
                            Text(strings.haptics, style = MaterialTheme.typography.titleMedium, color = DeepPlumText)
                        }
                        Switch(
                            checked = uiState.saved.hapticsEnabled,
                            onCheckedChange = { onToggleHaptics() },
                            modifier = Modifier.testTag("haptics_switch")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrightStatCard(
    label: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(FrostedPanelBg)
            .border(2.dp, Color.White, RoundedCornerShape(20.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(24.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = DeepPlumText)
        Text(label, style = MaterialTheme.typography.labelSmall, color = IndigoBodyText)
    }
}
