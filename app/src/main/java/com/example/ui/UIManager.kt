package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.localization.stringsFor
import com.example.core.model.AppLanguage
import com.example.core.model.UiScreen
import com.example.core.model.WorldId
import com.example.game.GameManager
import com.example.ui.components.AchievementToastBanner
import com.example.ui.screens.*
import com.example.ui.theme.MagicWorldTheme

@Composable
fun MagicWorldApp(gameManager: GameManager) {
    val uiState by gameManager.uiState.collectAsStateWithLifecycle()
    val isPersian = uiState.saved.language == AppLanguage.PERSIAN
    val strings = remember(uiState.saved.language) { stringsFor(uiState.saved.language) }
    val layoutDirection = if (isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Smooth 60fps real-time game & ambient animation loop
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f else (frameNanos - lastNanos) / 1_000_000_000f
                lastNanos = frameNanos
                gameManager.onFrame(dt)
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MagicWorldTheme(isPersian = isPersian) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (uiState.currentScreen) {
                    UiScreen.MAIN_MENU -> MainMenuScreen(
                        uiState = uiState,
                        strings = strings,
                        onPlay = { gameManager.startContinueAdventure() },
                        onOpenCustomize = { gameManager.openCustomization() },
                        onOpenWorlds = { gameManager.openWorlds() },
                        onOpenAchievements = { gameManager.openAchievements() },
                        onToggleLanguage = { gameManager.toggleLanguage() }
                    )

                    UiScreen.GAMEPLAY -> GameplayScreen(
                        uiState = uiState,
                        strings = strings,
                        onJoystickInput = { x, y -> gameManager.setJoystickInput(x, y) },
                        onSprintHold = { held -> gameManager.setSprintHeld(held) },
                        onJump = { gameManager.triggerJump() },
                        onActivateShrine = { gameManager.activateShrineOrSpaceship() },
                        onPause = { gameManager.pauseGame() },
                        onResume = { gameManager.resumeGame() },
                        onRestart = { gameManager.startWorld(uiState.activeWorld) },
                        onNextWorld = {
                            val next = WorldId.entries.firstOrNull {
                                it.index == uiState.activeWorld.index + 1 && it.isPlayable
                            } ?: WorldId.ENCHANTED_FOREST
                            gameManager.startWorld(next)
                        },
                        onReturnToMenu = { gameManager.openMainMenu() }
                    )

                    UiScreen.CUSTOMIZATION -> CustomizationScreen(
                        uiState = uiState,
                        strings = strings,
                        onSelectTab = { gameManager.selectCustomizationTab(it) },
                        onUpdate = { gameManager.updateCustomization(it) },
                        onReset = { gameManager.resetCustomization() },
                        onBack = { gameManager.openMainMenu() }
                    )

                    UiScreen.WORLDS -> WorldsScreen(
                        uiState = uiState,
                        strings = strings,
                        onSelectWorld = { gameManager.startWorld(it) },
                        onBack = { gameManager.openMainMenu() }
                    )

                    UiScreen.ACHIEVEMENTS -> AchievementsScreen(
                        uiState = uiState,
                        strings = strings,
                        onToggleHaptics = { gameManager.toggleHaptics() },
                        onBack = { gameManager.openMainMenu() }
                    )
                }

                // Floating golden achievement toast banner
                AnimatedVisibility(
                    visible = uiState.toastAchievementId != null,
                    enter = slideInVertically { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(top = 64.dp)
                ) {
                    val achId = uiState.toastAchievementId ?: return@AnimatedVisibility
                    AchievementToastBanner(title = strings.achievementTitle(achId))
                }
            }
        }
    }
}
