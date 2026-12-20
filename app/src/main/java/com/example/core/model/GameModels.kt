package com.example.core.model

import androidx.compose.ui.graphics.Color

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    PERSIAN("fa")
}

enum class UiScreen {
    MAIN_MENU,
    GAMEPLAY,
    CUSTOMIZATION,
    WORLDS,
    ACHIEVEMENTS
}

enum class GamePhase {
    EXPLORING,
    PAUSED,
    SPACESHIP_ARRIVING,
    LEVEL_COMPLETE
}

enum class WorldId(val index: Int, val isPlayable: Boolean, val usesBoat: Boolean) {
    ENCHANTED_FOREST(0, true, false),
    STARLIGHT_LAKE(1, true, true),
    CANDY_LAND(2, true, false),
    CLOUD_CITADEL(3, false, false),
    CRYSTAL_MOON(4, false, false)
}

// --- Modular Character Customization ---

enum class HairColorOption(val id: String, val tint: Color, val isOriginal: Boolean = false) {
    CHESTNUT("chestnut", Color(0xFF8B4F2B), isOriginal = true),
    BERRY_PINK("pink", Color(0xFFFF4DA6)),
    FAIRY_LAVENDER("lavender", Color(0xFF9C4DFF)),
    SKY_SAPPHIRE("sapphire", Color(0xFF2896FF)),
    SUNLIT_BLONDE("blonde", Color(0xFFFFCC4D)),
    MINT_AURORA("mint", Color(0xFF2DD4BF))
}

enum class HairStyleOption(val id: String) {
    EXPLORER_BRAIDS("braids"),
    STAR_PONYTAIL("ponytail"),
    FAIRY_WAVES("waves"),
    CROWN_BUN("bun")
}

enum class EyeColorOption(val id: String, val tint: Color, val isOriginal: Boolean = false) {
    WARM_BROWN("brown", Color(0xFF7A451D), isOriginal = true),
    SKY_SAPPHIRE("sapphire", Color(0xFF2FA4FF)),
    EMERALD("emerald", Color(0xFF26C26B)),
    AMETHYST("amethyst", Color(0xFF9B51E0)),
    AMBER_GOLD("amber", Color(0xFFFFAA2B))
}

enum class EyeShapeOption(val id: String) {
    SPARKLE("sparkle"),
    STARLIGHT("starlight"),
    GENTLE("gentle"),
    BRIGHT("bright")
}

enum class NoseStyleOption(val id: String) {
    BUTTON("button"),
    FRECKLED("freckled"),
    CLASSIC("classic")
}

enum class MouthStyleOption(val id: String) {
    BRIGHT_SMILE("smile"),
    WONDER("wonder"),
    GENTLE_GRIN("grin")
}

enum class OutfitColorOption(val id: String, val tint: Color, val isOriginal: Boolean = false) {
    CANDY_PINK("pink", Color(0xFFFF5FA2), isOriginal = true),
    ROYAL_PURPLE("purple", Color(0xFF8338EC)),
    SKY_BLUE("sky", Color(0xFF2CA8FF)),
    SUNNY_GOLD("gold", Color(0xFFFFB703)),
    MINT_MAGIC("mint", Color(0xFF2EC4B6)),
    CORAL_GLOW("coral", Color(0xFFFF6D5A))
}

enum class OutfitStyleOption(val id: String) {
    EXPLORER_TUNIC("tunic"),
    STAR_CAPE("cape"),
    FAIRY_SASH("sash")
}

enum class ShoeColorOption(val id: String, val tint: Color, val isOriginal: Boolean = false) {
    STAR_PINK("pink", Color(0xFFFF5DA2), isOriginal = true),
    ROYAL_PURPLE("purple", Color(0xFF8B4CE6)),
    SKY_BLUE("sky", Color(0xFF2E9BFF)),
    STAR_GOLD("gold", Color(0xFFFFB82E)),
    MINT_FRESH("mint", Color(0xFF36CBB3))
}

enum class AccessoryOption(val id: String) {
    NONE("none"),
    STAR_TIARA("tiara"),
    FAIRY_WINGS("wings"),
    HALO_SPARK("halo"),
    FOREST_FLOWER("flower"),
    MAGIC_AURA("aura")
}

data class CharacterCustomization(
    val hairColor: HairColorOption = HairColorOption.CHESTNUT,
    val hairStyle: HairStyleOption = HairStyleOption.EXPLORER_BRAIDS,
    val eyeColor: EyeColorOption = EyeColorOption.WARM_BROWN,
    val eyeShape: EyeShapeOption = EyeShapeOption.SPARKLE,
    val noseStyle: NoseStyleOption = NoseStyleOption.BUTTON,
    val mouthStyle: MouthStyleOption = MouthStyleOption.BRIGHT_SMILE,
    val outfitColor: OutfitColorOption = OutfitColorOption.CANDY_PINK,
    val outfitStyle: OutfitStyleOption = OutfitStyleOption.EXPLORER_TUNIC,
    val shoeColor: ShoeColorOption = ShoeColorOption.STAR_PINK,
    val accessory: AccessoryOption = AccessoryOption.NONE
)

enum class CustomizationTab {
    HAIR,
    EYES,
    FACE,
    OUTFIT,
    GEAR
}

// --- Gameplay State Models ---

data class CollectibleStar(
    val id: Int,
    val x: Float,          // Normalized world X in [0f, worldWidth]
    val y: Float,          // Normalized depth lane Y in [0f, 1f]
    val height: Float,     // Floating height above path/water in logical units
    val bobPhase: Float,
    val isCollected: Boolean = false,
    val collectAnim: Float = 0f // 0..1 pop animation after collection
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color,
    val isStar: Boolean = false
)

data class Firefly(
    val x: Float,
    val y: Float,
    val speedX: Float,
    val phase: Float,
    val radius: Float,
    val tint: Color
)

data class MissionProgress(
    val worldId: WorldId = WorldId.ENCHANTED_FOREST,
    val starsCollected: Int = 0,
    val starsTarget: Int = 5,
    val shrineActivated: Boolean = false,
    val spaceshipBoarded: Boolean = false,
    val stepIndex: Int = 0 // 0 = collect stars, 1 = reach shrine/beacon, 2 = board spaceship
) {
    val isReadyForShrine: Boolean get() = starsCollected >= starsTarget && !shrineActivated
    val isReadyForSpaceship: Boolean get() = shrineActivated && !spaceshipBoarded
}

enum class LiaMotionPose {
    IDLE,
    PASS,
    WALK,
    RUN,
    JUMP
}

data class PlayerState(
    val x: Float = 0.22f,      // World X [0f..worldWidth]
    val y: Float = 0.56f,      // Depth lane [0.18f..0.92f]
    val z: Float = 0f,         // Jump altitude >= 0f
    val vz: Float = 0f,        // Vertical jump velocity
    val vx: Float = 0f,
    val vy: Float = 0f,
    val moveSpeed: Float = 0f,
    val facingRight: Boolean = true,
    val turnAngleY: Float = 0f, // 0f = right, 180f = left (smooth 3D turn!)
    val motionPose: LiaMotionPose = LiaMotionPose.IDLE,
    val isRunning: Boolean = false,
    val isGrounded: Boolean = true,
    val walkCycle: Float = 0f,
    val squashX: Float = 1f,
    val squashY: Float = 1f,
    val fairyX: Float = 0.16f,
    val fairyY: Float = 0.42f,
    val fairyHoverPhase: Float = 0f,
    val boatBobPhase: Float = 0f
)

data class CameraState(
    val scrollX: Float = 0f,   // Current viewport left offset in world coords
    val shakeIntensity: Float = 0f,
    val zoom: Float = 1f
)

data class SpaceshipState(
    val worldX: Float = 2.15f,
    val descendProgress: Float = 0f, // 0 = high sky, 1 = landed hovering with beam
    val beamAlpha: Float = 0f,
    val liftLiaProgress: Float = 0f  // 0..1 Lia floats up beam into ship
)

data class AchievementItem(
    val id: String,
    val iconName: String,
    val isUnlocked: Boolean,
    val starReward: Int
)

data class SavedProgress(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val customization: CharacterCustomization = CharacterCustomization(),
    val unlockedWorldIndex: Int = 0,
    val totalStarsCollected: Int = 0,
    val bestForestStars: Int = 0,
    val bestLakeStars: Int = 0,
    val bestCandyStars: Int = 0,
    val completedWorlds: Set<WorldId> = emptySet(),
    val unlockedAchievements: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val levelsCompletedCount: Int = 0,
    val totalJumps: Int = 0,
    val customizedOnce: Boolean = false
)
