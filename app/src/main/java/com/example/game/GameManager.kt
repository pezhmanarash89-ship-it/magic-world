package com.example.game

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import com.example.core.model.*
import com.example.core.persistence.SaveSystem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class GameUiState(
    val currentScreen: UiScreen = UiScreen.MAIN_MENU,
    val gamePhase: GamePhase = GamePhase.EXPLORING,
    val activeWorld: WorldId = WorldId.ENCHANTED_FOREST,
    val saved: SavedProgress = SavedProgress(),
    val player: PlayerState = PlayerState(),
    val camera: CameraState = CameraState(),
    val stars: List<CollectibleStar> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val fireflies: List<Firefly> = emptyList(),
    val mission: MissionProgress = MissionProgress(),
    val spaceship: SpaceshipState = SpaceshipState(),
    val isNearShrine: Boolean = false,
    val isSprintHeld: Boolean = false,
    val worldWidth: Float = 2.45f,
    val shrineX: Float = 2.16f,
    val shrineY: Float = 0.48f,
    val toastAchievementId: String? = null,
    val savedBannerVisible: Boolean = false,
    val selectedCustomizationTab: CustomizationTab = CustomizationTab.HAIR,
    val ambientTime: Float = 0f
)

class GameManager(application: Application) : AndroidViewModel(application) {
    private val saveSystem = SaveSystem(application.applicationContext)
    private val playerController = PlayerController()
    private val cameraController = CameraController()
    private val collectibleManager = CollectibleManager()
    private val missionManager = MissionManager()

    private val _uiState = MutableStateFlow(
        GameUiState(
            saved = saveSystem.load(),
            fireflies = createAmbientFireflies(28)
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var joyX: Float = 0f
    private var joyY: Float = 0f
    private var toastTimer: Float = 0f
    private var savedBannerTimer: Float = 0f

    // --- Navigation ---

    fun openMainMenu() {
        joyX = 0f; joyY = 0f
        _uiState.update {
            it.copy(
                currentScreen = UiScreen.MAIN_MENU,
                gamePhase = GamePhase.EXPLORING,
                isSprintHeld = false
            )
        }
    }

    fun openCustomization() {
        _uiState.update { it.copy(currentScreen = UiScreen.CUSTOMIZATION) }
    }

    fun openWorlds() {
        _uiState.update { it.copy(currentScreen = UiScreen.WORLDS) }
    }

    fun openAchievements() {
        _uiState.update { it.copy(currentScreen = UiScreen.ACHIEVEMENTS) }
    }

    fun toggleLanguage() {
        _uiState.update { current ->
            val nextLang = if (current.saved.language == AppLanguage.ENGLISH) {
                AppLanguage.PERSIAN
            } else {
                AppLanguage.ENGLISH
            }
            val updatedSaved = current.saved.copy(language = nextLang)
            saveSystem.save(updatedSaved)
            current.copy(saved = updatedSaved)
        }
    }

    fun toggleHaptics() {
        _uiState.update { current ->
            val updatedSaved = current.saved.copy(hapticsEnabled = !current.saved.hapticsEnabled)
            saveSystem.save(updatedSaved)
            current.copy(saved = updatedSaved)
        }
    }

    // --- Game Session ---

    fun startWorld(worldId: WorldId) {
        if (!worldId.isPlayable) return
        val spawnedStars = collectibleManager.spawnStarsForWorld(worldId)
        val mission = missionManager.createMission(worldId, spawnedStars.size)
        val worldWidth = 2.45f
        playerController.worldWidth = worldWidth
        cameraController.worldWidth = worldWidth
        joyX = 0f; joyY = 0f

        _uiState.update {
            it.copy(
                currentScreen = UiScreen.GAMEPLAY,
                activeWorld = worldId,
                gamePhase = GamePhase.EXPLORING,
                player = PlayerState(x = 0.22f, y = 0.56f, fairyX = 0.14f, fairyY = 0.44f),
                camera = CameraState(scrollX = 0f, zoom = 1f),
                stars = spawnedStars,
                particles = emptyList(),
                fireflies = createAmbientFireflies(if (worldId.usesBoat) 34 else 28),
                mission = mission,
                spaceship = SpaceshipState(worldX = 2.16f, descendProgress = 0f, beamAlpha = 0f, liftLiaProgress = 0f),
                isNearShrine = false,
                isSprintHeld = false,
                worldWidth = worldWidth
            )
        }
    }

    fun startContinueAdventure() {
        val current = _uiState.value
        val world = if (current.saved.unlockedWorldIndex >= 1 &&
            !current.saved.completedWorlds.contains(WorldId.STARLIGHT_LAKE)
        ) {
            WorldId.STARLIGHT_LAKE
        } else {
            WorldId.ENCHANTED_FOREST
        }
        startWorld(world)
    }

    fun pauseGame() {
        _uiState.update {
            if (it.gamePhase == GamePhase.EXPLORING) it.copy(gamePhase = GamePhase.PAUSED) else it
        }
    }

    fun resumeGame() {
        _uiState.update {
            if (it.gamePhase == GamePhase.PAUSED) it.copy(gamePhase = GamePhase.EXPLORING) else it
        }
    }

    // --- Input Controls ---

    fun setJoystickInput(x: Float, y: Float) {
        joyX = x.coerceIn(-1f, 1f)
        joyY = y.coerceIn(-1f, 1f)
    }

    fun setSprintHeld(held: Boolean) {
        _uiState.update { it.copy(isSprintHeld = held) }
    }

    fun triggerJump(): Boolean {
        var didJump = false
        _uiState.update { state ->
            if (state.gamePhase != GamePhase.EXPLORING) return@update state
            val jumped = playerController.triggerJump(state.player, state.activeWorld.usesBoat)
            if (jumped !== state.player && !jumped.isGrounded && state.player.isGrounded) {
                didJump = true
                val nextJumps = state.saved.totalJumps + 1
                var updatedSaved = state.saved.copy(totalJumps = nextJumps)
                var toast = state.toastAchievementId
                if (nextJumps >= 10 && "sky_jumper" !in updatedSaved.unlockedAchievements) {
                    updatedSaved = updatedSaved.copy(
                        unlockedAchievements = updatedSaved.unlockedAchievements + "sky_jumper"
                    )
                    toast = "sky_jumper"
                    toastTimer = 3.2f
                }
                saveSystem.save(updatedSaved)
                val dust = spawnBurst(
                    x = state.player.x,
                    y = state.player.y,
                    count = 7,
                    color = if (state.activeWorld.usesBoat) Color(0xFF7BE8FF) else Color(0xFFFFE599),
                    spread = 0.24f
                )
                state.copy(
                    player = jumped,
                    saved = updatedSaved,
                    particles = state.particles + dust,
                    toastAchievementId = toast
                )
            } else {
                state
            }
        }
        return didJump
    }

    fun activateShrineOrSpaceship() {
        _uiState.update { state ->
            if (state.gamePhase != GamePhase.EXPLORING) return@update state
            if (state.mission.isReadyForShrine && state.isNearShrine) {
                val nextMission = missionManager.onShrineActivated(state.mission)
                val burst = spawnBurst(
                    x = state.shrineX,
                    y = state.shrineY - 0.12f,
                    count = 24,
                    color = Color(0xFF6EF0FF),
                    spread = 0.45f,
                    isStar = true
                )
                state.copy(
                    mission = nextMission,
                    gamePhase = GamePhase.SPACESHIP_ARRIVING,
                    camera = cameraController.addShake(state.camera, 0.45f),
                    particles = state.particles + burst,
                    spaceship = state.spaceship.copy(worldX = state.shrineX, descendProgress = 0.01f)
                )
            } else {
                state
            }
        }
    }

    // --- Frame Tick (called from Compose withFrameNanos) ---

    fun onFrame(dt: Float): FrameEvents {
        var collectedStarEvent = false
        var spaceshipArrivedEvent = false
        val clampedDt = dt.coerceIn(0f, 0.05f)

        _uiState.update { state ->
            val newAmbientTime = state.ambientTime + clampedDt

            // Update timers
            if (toastTimer > 0f) {
                toastTimer -= clampedDt
            }
            if (savedBannerTimer > 0f) {
                savedBannerTimer -= clampedDt
            }
            val nextToast = if (toastTimer <= 0f) null else state.toastAchievementId
            val nextSavedBanner = savedBannerTimer > 0f

            // Ambient fireflies always drift softly across all screens
            val updatedFireflies = state.fireflies.map { f ->
                val nx = (f.x + f.speedX * clampedDt + 1f) % 1f
                f.copy(x = nx, phase = f.phase + clampedDt * 2.1f)
            }

            if (state.currentScreen != UiScreen.GAMEPLAY || state.gamePhase == GamePhase.PAUSED) {
                return@update state.copy(
                    ambientTime = newAmbientTime,
                    fireflies = updatedFireflies,
                    toastAchievementId = nextToast,
                    savedBannerVisible = nextSavedBanner
                )
            }

            // Update particles
            val updatedParticles = state.particles.mapNotNull { p ->
                val nextLife = p.life - clampedDt
                if (nextLife <= 0f) null
                else p.copy(
                    x = p.x + p.vx * clampedDt,
                    y = p.y + p.vy * clampedDt,
                    vy = p.vy + 0.35f * clampedDt,
                    life = nextLife
                )
            }

            if (state.gamePhase == GamePhase.SPACESHIP_ARRIVING) {
                val ship = state.spaceship
                val nextDescend = (ship.descendProgress + clampedDt * 0.62f).coerceAtMost(1f)
                val nextBeam = if (nextDescend > 0.65f) {
                    ((nextDescend - 0.65f) / 0.35f).coerceIn(0f, 1f)
                } else 0f
                val nextLift = if (nextDescend >= 1f) {
                    (ship.liftLiaProgress + clampedDt * 0.55f).coerceAtMost(1f)
                } else 0f

                val nextCamera = cameraController.update(
                    state.camera,
                    state.player,
                    focusSpaceship = true,
                    spaceshipX = ship.worldX,
                    dt = clampedDt
                )

                val finished = nextLift >= 1f
                if (finished) {
                    spaceshipArrivedEvent = true
                    val updatedSaved = markWorldComplete(state.saved, state.activeWorld, state.mission.starsCollected)
                    saveSystem.save(updatedSaved)
                    val achId = when (state.activeWorld) {
                        WorldId.ENCHANTED_FOREST -> "forest_hero".takeIf { it !in state.saved.unlockedAchievements }
                        WorldId.STARLIGHT_LAKE -> "lake_captain".takeIf { it !in state.saved.unlockedAchievements }
                        else -> null
                    }
                    if (achId != null) toastTimer = 3.6f

                    return@update state.copy(
                        ambientTime = newAmbientTime,
                        fireflies = updatedFireflies,
                        particles = updatedParticles,
                        camera = nextCamera,
                        spaceship = ship.copy(descendProgress = nextDescend, beamAlpha = nextBeam, liftLiaProgress = nextLift),
                        mission = missionManager.onSpaceshipBoarded(state.mission),
                        gamePhase = GamePhase.LEVEL_COMPLETE,
                        saved = updatedSaved,
                        toastAchievementId = achId ?: nextToast,
                        savedBannerVisible = nextSavedBanner
                    )
                }

                return@update state.copy(
                    ambientTime = newAmbientTime,
                    fireflies = updatedFireflies,
                    particles = updatedParticles,
                    camera = nextCamera,
                    spaceship = ship.copy(descendProgress = nextDescend, beamAlpha = nextBeam, liftLiaProgress = nextLift),
                    toastAchievementId = nextToast,
                    savedBannerVisible = nextSavedBanner
                )
            }

            if (state.gamePhase == GamePhase.LEVEL_COMPLETE) {
                return@update state.copy(
                    ambientTime = newAmbientTime,
                    fireflies = updatedFireflies,
                    particles = updatedParticles,
                    toastAchievementId = nextToast,
                    savedBannerVisible = nextSavedBanner
                )
            }

            // Active exploration step
            val stepRes = playerController.step(
                state = state.player,
                joyX = joyX,
                joyY = joyY,
                sprintHeld = state.isSprintHeld,
                dt = clampedDt,
                usesBoat = state.activeWorld.usesBoat
            )

            val collectRes = collectibleManager.update(state.stars, stepRes.state, clampedDt)
            var nextMission = state.mission
            var nextSaved = state.saved
            var nextCamera = state.camera
            var extraParticles = mutableListOf<Particle>()
            var updatedToast = nextToast

            if (stepRes.justLanded) {
                extraParticles += spawnBurst(
                    stepRes.state.x,
                    stepRes.state.y,
                    count = 6,
                    color = if (state.activeWorld.usesBoat) Color(0xFF9DF2FF) else Color(0xFFD5F7C6),
                    spread = 0.22f
                )
            }
            if (stepRes.emitStepDust) {
                val footX = stepRes.state.x + (if (stepRes.state.facingRight) -0.04f else 0.04f)
                val dustCount = if (stepRes.state.isRunning) 3 else 2
                repeat(dustCount) {
                    extraParticles += Particle(
                        x = footX + (Random.nextFloat() - 0.5f) * 0.04f,
                        y = stepRes.state.y + 0.015f,
                        vx = (if (stepRes.state.facingRight) -0.10f else 0.10f) + (Random.nextFloat() - 0.5f) * 0.06f,
                        vy = -0.06f - Random.nextFloat() * 0.07f,
                        life = 0.42f,
                        maxLife = 0.42f,
                        size = if (stepRes.state.isRunning) 9f + Random.nextFloat() * 5f else 6f + Random.nextFloat() * 4f,
                        color = if (stepRes.state.isRunning) Color(0xFFFFF4A8) else Color(0xFFFDF8EE),
                        isStar = stepRes.state.isRunning && it == 0
                    )
                }
            }

            if (collectRes.newlyCollected.isNotEmpty()) {
                collectedStarEvent = true
                collectRes.newlyCollected.forEach { star ->
                    nextMission = missionManager.onStarCollected(nextMission)
                    extraParticles += spawnBurst(
                        star.x,
                        star.y - star.height * 0.5f,
                        count = 14,
                        color = Color(0xFFFFD166),
                        spread = 0.36f,
                        isStar = true
                    )
                }
                val newTotalStars = nextSaved.totalStarsCollected + collectRes.newlyCollected.size
                val newAch = nextSaved.unlockedAchievements.toMutableSet()
                if (newTotalStars >= 1 && newAch.add("first_star")) {
                    updatedToast = "first_star"
                    toastTimer = 3.2f
                }
                nextSaved = nextSaved.copy(
                    totalStarsCollected = newTotalStars,
                    unlockedAchievements = newAch
                )
                saveSystem.save(nextSaved)
                nextCamera = cameraController.addShake(nextCamera, 0.22f)
            }

            // Proximity to crystal shrine
            val distShrine = kotlin.math.hypot(stepRes.state.x - state.shrineX, (stepRes.state.y - state.shrineY) * 0.9f)
            val nearShrine = distShrine < 0.26f

            nextCamera = cameraController.update(
                nextCamera,
                stepRes.state,
                focusSpaceship = false,
                spaceshipX = state.shrineX,
                dt = clampedDt
            )

            // Auto-awaken shrine gently if player walks right onto it after gathering all stars
            if (nextMission.isReadyForShrine && distShrine < 0.14f) {
                nextMission = missionManager.onShrineActivated(nextMission)
                extraParticles += spawnBurst(
                    state.shrineX,
                    state.shrineY - 0.14f,
                    count = 26,
                    color = Color(0xFF6EF0FF),
                    spread = 0.48f,
                    isStar = true
                )
                return@update state.copy(
                    ambientTime = newAmbientTime,
                    player = stepRes.state,
                    camera = cameraController.addShake(nextCamera, 0.45f),
                    stars = collectRes.stars,
                    particles = (updatedParticles + extraParticles).takeLast(90),
                    fireflies = updatedFireflies,
                    mission = nextMission,
                    saved = nextSaved,
                    isNearShrine = nearShrine,
                    gamePhase = GamePhase.SPACESHIP_ARRIVING,
                    spaceship = state.spaceship.copy(worldX = state.shrineX, descendProgress = 0.01f),
                    toastAchievementId = updatedToast,
                    savedBannerVisible = nextSavedBanner
                )
            }

            state.copy(
                ambientTime = newAmbientTime,
                player = stepRes.state,
                camera = nextCamera,
                stars = collectRes.stars,
                particles = (updatedParticles + extraParticles).takeLast(90),
                fireflies = updatedFireflies,
                mission = nextMission,
                saved = nextSaved,
                isNearShrine = nearShrine,
                toastAchievementId = updatedToast,
                savedBannerVisible = nextSavedBanner
            )
        }

        return FrameEvents(
            starCollected = collectedStarEvent,
            levelCompleted = spaceshipArrivedEvent
        )
    }

    // --- Character Customization (auto-persisted locally!) ---

    fun selectCustomizationTab(tab: CustomizationTab) {
        _uiState.update { it.copy(selectedCustomizationTab = tab) }
    }

    fun updateCustomization(transform: (CharacterCustomization) -> CharacterCustomization) {
        _uiState.update { state ->
            val updatedCustom = transform(state.saved.customization)
            val newAchievements = state.saved.unlockedAchievements.toMutableSet()
            var toast = state.toastAchievementId
            if (!state.saved.customizedOnce && newAchievements.add("fashion_star")) {
                toast = "fashion_star"
                toastTimer = 3.2f
            }
            val updatedSaved = state.saved.copy(
                customization = updatedCustom,
                customizedOnce = true,
                unlockedAchievements = newAchievements
            )
            saveSystem.save(updatedSaved)
            savedBannerTimer = 1.6f
            state.copy(
                saved = updatedSaved,
                savedBannerVisible = true,
                toastAchievementId = toast
            )
        }
    }

    fun resetCustomization() {
        updateCustomization { CharacterCustomization() }
    }

    // --- Helpers ---

    private fun markWorldComplete(saved: SavedProgress, worldId: WorldId, starsFound: Int): SavedProgress {
        val nextCompleted = saved.completedWorlds + worldId
        val nextUnlocked = when (worldId) {
            WorldId.ENCHANTED_FOREST -> maxOf(saved.unlockedWorldIndex, 1)
            WorldId.STARLIGHT_LAKE -> maxOf(saved.unlockedWorldIndex, 2)
            else -> saved.unlockedWorldIndex
        }
        val nextAch = saved.unlockedAchievements.toMutableSet()
        if (worldId == WorldId.ENCHANTED_FOREST) nextAch.add("forest_hero")
        if (worldId == WorldId.STARLIGHT_LAKE) nextAch.add("lake_captain")
        if (worldId == WorldId.CANDY_LAND) nextAch.add("candy_star")

        return saved.copy(
            completedWorlds = nextCompleted,
            unlockedWorldIndex = nextUnlocked,
            bestForestStars = if (worldId == WorldId.ENCHANTED_FOREST) maxOf(saved.bestForestStars, starsFound) else saved.bestForestStars,
            bestLakeStars = if (worldId == WorldId.STARLIGHT_LAKE) maxOf(saved.bestLakeStars, starsFound) else saved.bestLakeStars,
            bestCandyStars = if (worldId == WorldId.CANDY_LAND) maxOf(saved.bestCandyStars, starsFound) else saved.bestCandyStars,
            levelsCompletedCount = saved.levelsCompletedCount + 1,
            unlockedAchievements = nextAch
        )
    }

    private fun spawnBurst(
        x: Float,
        y: Float,
        count: Int,
        color: Color,
        spread: Float,
        isStar: Boolean = false
    ): List<Particle> {
        return List(count) { i ->
            val angle = (i.toFloat() / count) * (2f * PI.toFloat()) + Random.nextFloat() * 0.4f
            val speed = spread * (0.45f + Random.nextFloat() * 0.75f)
            Particle(
                x = x,
                y = y,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - 0.14f,
                life = 0.55f + Random.nextFloat() * 0.35f,
                maxLife = 0.9f,
                size = if (isStar) 8f + Random.nextFloat() * 6f else 5f + Random.nextFloat() * 4f,
                color = color,
                isStar = isStar
            )
        }
    }

    private fun createAmbientFireflies(count: Int): List<Firefly> {
        val tints = listOf(
            Color(0xFFFFE07A),
            Color(0xFF7AF5E8),
            Color(0xFFD0AEFF)
        )
        return List(count) { i ->
            Firefly(
                x = Random.nextFloat(),
                y = 0.08f + Random.nextFloat() * 0.78f,
                speedX = (Random.nextFloat() - 0.45f) * 0.028f,
                phase = Random.nextFloat() * 6.28f,
                radius = 2f + Random.nextFloat() * 3.5f,
                tint = tints[i % tints.size]
            )
        }
    }

    data class FrameEvents(
        val starCollected: Boolean = false,
        val levelCompleted: Boolean = false
    )
}
