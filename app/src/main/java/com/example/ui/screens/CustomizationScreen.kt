package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.localization.GameStrings
import com.example.core.model.*
import com.example.game.GameUiState
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlin.math.sin

@Composable
fun CustomizationScreen(
    uiState: GameUiState,
    strings: GameStrings,
    onSelectTab: (CustomizationTab) -> Unit,
    onUpdate: ((CharacterCustomization) -> CharacterCustomization) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val custom = uiState.saved.customization

    Box(modifier = modifier.fillMaxSize()) {
        // Sunny fairytale castle garden backdrop matching reference mockup #4!
        Image(
            painter = painterResource(id = R.drawable.img_forest_world),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            SkyAzureTop.copy(alpha = 0.22f),
                            Color.Transparent,
                            Color(0x44421C78)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Top Bar: Back purple circle, Star count, Saved toast / Default reset
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossyCircleIconButton(
                    icon = Icons.Rounded.ArrowBackIosNew,
                    contentDescription = strings.back,
                    topColor = RoyalPurpleTop,
                    bottomColor = RoyalPurpleMid,
                    bevelColor = RoyalPurpleBevel,
                    onClick = onBack,
                    sizeDp = 50,
                    modifier = Modifier.testTag("top_back_button")
                )
                StarCounterBadge(text = uiState.saved.totalStarsCollected.toString())
                Spacer(modifier = Modifier.weight(1f))
                AnimatedVisibility(visible = uiState.savedBannerVisible) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(CandyGreenMid)
                            .border(2.dp, Color.White, RoundedCornerShape(18.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text(strings.savedLocally, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
                GlossyCircleIconButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = strings.resetLook,
                    topColor = OceanBlueTop,
                    bottomColor = OceanBlueMid,
                    bevelColor = OceanBlueBevel,
                    onClick = onReset,
                    sizeDp = 48,
                    modifier = Modifier.testTag("reset_customization_button")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Side-by-side live Lia + Milo preview & Frosted Lavender customization card (matching mockup #4!)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // LEFT: Live 3D Pixar-style Lia & Milo the kitten!
                Box(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Glowing golden pedestal ring under Lia
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(26.dp)
                            .align(Alignment.BottomCenter)
                            .offset(y = (-12).dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(StarlightGold.copy(alpha = 0.65f), Color.Transparent)
                                )
                            )
                    )
                    LiaAvatarRenderer(
                        customization = custom,
                        ambientTime = uiState.ambientTime,
                        showFairyCompanion = true,
                        isPortraitStudio = true,
                        bobOffsetFraction = sin(uiState.ambientTime * 2.5f) * 0.008f,
                        modifier = Modifier
                            .fillMaxHeight(0.90f)
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp)
                    )
                    // Adorable fluffy Milo kitten right by Lia's sneakers!
                    Image(
                        painter = painterResource(id = R.drawable.img_kitten_sprite),
                        contentDescription = "Milo",
                        modifier = Modifier
                            .width(86.dp)
                            .align(Alignment.BottomStart)
                            .offset(x = (-6).dp, y = (-12).dp),
                        contentScale = ContentScale.Fit
                    )
                }

                // RIGHT: Frosted Lavender Glass Panel with tabs & golden selection rings!
                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                        .padding(top = 4.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Tab bar row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val tabs = listOf(
                            Triple(CustomizationTab.HAIR, strings.tabHair, Icons.Rounded.Face),
                            Triple(CustomizationTab.OUTFIT, strings.tabOutfit, Icons.Rounded.Checkroom),
                            Triple(CustomizationTab.EYES, strings.tabEyes, Icons.Rounded.Visibility),
                            Triple(CustomizationTab.FACE, strings.tabFace, Icons.Rounded.Mood),
                            Triple(CustomizationTab.GEAR, strings.tabGear, Icons.Rounded.AutoAwesome)
                        )
                        tabs.forEach { (tab, label, icon) ->
                            val selected = uiState.selectedCustomizationTab == tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                                    .background(
                                        if (selected) Brush.verticalGradient(listOf(BerryPinkTop, BerryPinkMid))
                                        else Brush.verticalGradient(listOf(RoyalPurpleTop.copy(alpha = 0.85f), RoyalPurpleMid.copy(alpha = 0.85f)))
                                    )
                                    .border(
                                        width = if (selected) 2.5.dp else 1.5.dp,
                                        color = if (selected) StarlightGold else Color.White.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                                    )
                                    .clickable { onSelectTab(tab) }
                                    .testTag("tab_${tab.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    // Frosted lavender card content
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(FrostedPanelBg)
                            .border(3.dp, Color.White, RoundedCornerShape(24.dp))
                            .padding(12.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (uiState.selectedCustomizationTab) {
                            CustomizationTab.HAIR -> {
                                SectionPillHeader(strings.hairColorLabel)
                                ColorSwatchWrap(
                                    options = HairColorOption.entries.map { it to it.tint },
                                    selected = custom.hairColor,
                                    onSelect = { opt -> onUpdate { it.copy(hairColor = opt) } }
                                )
                                SectionPillHeader(strings.hairStyleLabel)
                                StyleChipWrap(
                                    options = HairStyleOption.entries,
                                    selected = custom.hairStyle,
                                    label = strings.hairStyleName,
                                    onSelect = { opt -> onUpdate { it.copy(hairStyle = opt) } }
                                )
                            }
                            CustomizationTab.EYES -> {
                                SectionPillHeader(strings.eyeColorLabel)
                                ColorSwatchWrap(
                                    options = EyeColorOption.entries.map { it to it.tint },
                                    selected = custom.eyeColor,
                                    onSelect = { opt -> onUpdate { it.copy(eyeColor = opt) } }
                                )
                                SectionPillHeader(strings.eyeShapeLabel)
                                StyleChipWrap(
                                    options = EyeShapeOption.entries,
                                    selected = custom.eyeShape,
                                    label = strings.eyeShapeName,
                                    onSelect = { opt -> onUpdate { it.copy(eyeShape = opt) } }
                                )
                            }
                            CustomizationTab.FACE -> {
                                SectionPillHeader(strings.noseStyleLabel)
                                StyleChipWrap(
                                    options = NoseStyleOption.entries,
                                    selected = custom.noseStyle,
                                    label = strings.noseStyleName,
                                    onSelect = { opt -> onUpdate { it.copy(noseStyle = opt) } }
                                )
                                SectionPillHeader(strings.mouthStyleLabel)
                                StyleChipWrap(
                                    options = MouthStyleOption.entries,
                                    selected = custom.mouthStyle,
                                    label = strings.mouthStyleName,
                                    onSelect = { opt -> onUpdate { it.copy(mouthStyle = opt) } }
                                )
                            }
                            CustomizationTab.OUTFIT -> {
                                SectionPillHeader(strings.outfitColorLabel)
                                ColorSwatchWrap(
                                    options = OutfitColorOption.entries.map { it to it.tint },
                                    selected = custom.outfitColor,
                                    onSelect = { opt -> onUpdate { it.copy(outfitColor = opt) } }
                                )
                                SectionPillHeader(strings.outfitStyleLabel)
                                StyleChipWrap(
                                    options = OutfitStyleOption.entries,
                                    selected = custom.outfitStyle,
                                    label = strings.outfitStyleName,
                                    onSelect = { opt -> onUpdate { it.copy(outfitStyle = opt) } }
                                )
                            }
                            CustomizationTab.GEAR -> {
                                SectionPillHeader(strings.shoeColorLabel)
                                ColorSwatchWrap(
                                    options = ShoeColorOption.entries.map { it to it.tint },
                                    selected = custom.shoeColor,
                                    onSelect = { opt -> onUpdate { it.copy(shoeColor = opt) } }
                                )
                                SectionPillHeader(strings.accessoryLabel)
                                StyleChipWrap(
                                    options = AccessoryOption.entries,
                                    selected = custom.accessory,
                                    label = strings.accessoryName,
                                    onSelect = { opt -> onUpdate { it.copy(accessory = opt) } }
                                )
                            }
                        }
                    }

                    // Big glossy emerald green Save button matching mockup #4!
                    GlossyCandyButton(
                        text = strings.save,
                        topColor = CandyGreenTop,
                        bottomColor = CandyGreenMid,
                        bevelColor = CandyGreenBevel,
                        icon = Icons.Rounded.Check,
                        onClick = onBack,
                        height = 54.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_customization_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionPillHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = Color.White,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(RoyalPurpleMid, BerryPinkMid)))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ColorSwatchWrap(
    options: List<Pair<T, Color>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (option, color) ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(
                        width = if (isSelected) 3.5.dp else 1.5.dp,
                        color = if (isSelected) StarlightGold else Color(0xFFD2C4F5),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelect(option) }
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(color),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> StyleChipWrap(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isSelected) Brush.verticalGradient(listOf(RoyalPurpleTop, RoyalPurpleMid))
                        else Brush.verticalGradient(listOf(Color.White, FrostedLavender))
                    )
                    .border(
                        width = if (isSelected) 3.dp else 1.5.dp,
                        color = if (isSelected) StarlightGold else Color(0xFFCBB6F5),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onSelect(option) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(option),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) Color.White else DeepPlumText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
