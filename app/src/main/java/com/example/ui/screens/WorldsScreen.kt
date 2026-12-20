package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.localization.GameStrings
import com.example.core.model.WorldId
import com.example.game.GameUiState
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun WorldsScreen(
    uiState: GameUiState,
    strings: GameStrings,
    onSelectWorld: (WorldId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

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
                title = strings.worlds,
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(WorldId.entries) { world ->
                    val isUnlocked = world.isPlayable
                    val isCompleted = world in uiState.saved.completedWorlds
                    val thumbnail = when (world) {
                        WorldId.ENCHANTED_FOREST -> R.drawable.img_forest_world
                        WorldId.STARLIGHT_LAKE -> R.drawable.img_starlight_lake
                        WorldId.CANDY_LAND -> R.drawable.img_candy_land
                        else -> null
                    }
                    val bestStars = when (world) {
                        WorldId.ENCHANTED_FOREST -> uiState.saved.bestForestStars
                        WorldId.STARLIGHT_LAKE -> uiState.saved.bestLakeStars
                        WorldId.CANDY_LAND -> uiState.saved.bestCandyStars
                        else -> 0
                    }

                    WorldCard(
                        world = world,
                        strings = strings,
                        thumbnailRes = thumbnail,
                        isPlayable = isUnlocked,
                        isCompleted = isCompleted,
                        bestStars = bestStars,
                        onPlay = { onSelectWorld(world) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorldCard(
    world: WorldId,
    strings: GameStrings,
    thumbnailRes: Int?,
    isPlayable: Boolean,
    isCompleted: Boolean,
    bestStars: Int,
    onPlay: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(FrostedPanelBg)
            .border(
                width = 3.dp,
                color = if (isCompleted) StarlightGold else Color.White,
                shape = RoundedCornerShape(26.dp)
            )
    ) {
        if (thumbnailRes != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
            ) {
                Image(
                    painter = painterResource(thumbnailRes),
                    contentDescription = strings.worldName(world),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Color(0x8835196E)))
                        )
                )
                val badgeText = when {
                    isCompleted -> strings.completed
                    world == WorldId.CANDY_LAND -> strings.newLevelBadge
                    world.usesBoat -> strings.boatModeTag
                    else -> strings.landModeTag
                }
                val badgeBg = when {
                    isCompleted -> CandyGreenMid
                    world == WorldId.CANDY_LAND -> BerryPinkMid
                    world.usesBoat -> OceanBlueMid
                    else -> RoyalPurpleMid
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(badgeBg)
                        .border(2.dp, Color.White, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = when {
                            isCompleted -> Icons.Rounded.CheckCircle
                            world.usesBoat -> Icons.Rounded.Sailing
                            else -> Icons.Rounded.AutoAwesome
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(badgeText, style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
                if (bestStars > 0) {
                    StarCounterBadge(
                        text = bestStars.toString(),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = strings.worldName(world),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = DeepPlumText
                )
                Text(
                    text = strings.worldDesc(world),
                    style = MaterialTheme.typography.bodyMedium,
                    color = IndigoBodyText
                )
            }
            if (isPlayable) {
                GlossyCandyButton(
                    text = strings.playWorld,
                    topColor = CandyGreenTop,
                    bottomColor = CandyGreenMid,
                    bevelColor = CandyGreenBevel,
                    onClick = onPlay,
                    height = 48.dp,
                    modifier = Modifier.testTag("play_world_${world.name.lowercase()}")
                )
            } else {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(SoftVioletCard)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Lock, null, tint = DeepPlumText, modifier = Modifier.size(16.dp))
                    Text(strings.comingSoon, style = MaterialTheme.typography.labelSmall, color = DeepPlumText)
                }
            }
        }
    }
}
