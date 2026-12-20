package com.example.game

import com.example.core.model.CollectibleStar
import com.example.core.model.PlayerState
import com.example.core.model.WorldId
import kotlin.math.abs
import kotlin.math.hypot

class CollectibleManager {

    fun spawnStarsForWorld(worldId: WorldId): List<CollectibleStar> = when (worldId) {
        WorldId.ENCHANTED_FOREST -> listOf(
            CollectibleStar(id = 1, x = 0.52f, y = 0.58f, height = 0.05f, bobPhase = 0.0f),
            CollectibleStar(id = 2, x = 0.88f, y = 0.44f, height = 0.28f, bobPhase = 1.2f), // Jump star!
            CollectibleStar(id = 3, x = 1.22f, y = 0.66f, height = 0.06f, bobPhase = 2.4f),
            CollectibleStar(id = 4, x = 1.56f, y = 0.42f, height = 0.30f, bobPhase = 3.6f), // Jump star!
            CollectibleStar(id = 5, x = 1.84f, y = 0.56f, height = 0.14f, bobPhase = 4.8f)
        )
        WorldId.STARLIGHT_LAKE -> listOf(
            CollectibleStar(id = 1, x = 0.46f, y = 0.60f, height = 0.08f, bobPhase = 0.4f),
            CollectibleStar(id = 2, x = 0.78f, y = 0.38f, height = 0.24f, bobPhase = 1.1f),
            CollectibleStar(id = 3, x = 1.08f, y = 0.72f, height = 0.08f, bobPhase = 2.0f),
            CollectibleStar(id = 4, x = 1.38f, y = 0.46f, height = 0.26f, bobPhase = 2.9f),
            CollectibleStar(id = 5, x = 1.66f, y = 0.64f, height = 0.08f, bobPhase = 3.8f),
            CollectibleStar(id = 6, x = 1.92f, y = 0.48f, height = 0.22f, bobPhase = 4.7f)
        )
        WorldId.CANDY_LAND -> listOf(
            CollectibleStar(id = 1, x = 0.44f, y = 0.58f, height = 0.06f, bobPhase = 0.2f),
            CollectibleStar(id = 2, x = 0.74f, y = 0.42f, height = 0.28f, bobPhase = 1.0f),
            CollectibleStar(id = 3, x = 1.04f, y = 0.68f, height = 0.06f, bobPhase = 1.8f),
            CollectibleStar(id = 4, x = 1.32f, y = 0.45f, height = 0.28f, bobPhase = 2.6f),
            CollectibleStar(id = 5, x = 1.62f, y = 0.62f, height = 0.08f, bobPhase = 3.4f),
            CollectibleStar(id = 6, x = 1.88f, y = 0.48f, height = 0.22f, bobPhase = 4.2f)
        )
        else -> emptyList()
    }

    fun update(
        stars: List<CollectibleStar>,
        player: PlayerState,
        dt: Float
    ): UpdateResult {
        val clampedDt = dt.coerceIn(0f, 0.05f)
        val newlyCollected = mutableListOf<CollectibleStar>()

        val updated = stars.map { star ->
            if (star.isCollected) {
                star.copy(collectAnim = (star.collectAnim + clampedDt * 2.8f).coerceAtMost(1f))
            } else {
                val dx = star.x - player.x
                val dy = (star.y - player.y) * 1.1f
                val horizontalDist = hypot(dx, dy)
                val heightDiff = abs(star.height - (player.z * 0.85f + 0.06f))

                // Generous, joyful pickup radius so mobile touch feels awesome
                if (horizontalDist < 0.145f && heightDiff < 0.26f) {
                    val collected = star.copy(isCollected = true, collectAnim = 0.05f)
                    newlyCollected.add(collected)
                    collected
                } else {
                    star.copy(bobPhase = star.bobPhase + clampedDt * 3.0f)
                }
            }
        }

        return UpdateResult(updated, newlyCollected)
    }

    data class UpdateResult(
        val stars: List<CollectibleStar>,
        val newlyCollected: List<CollectibleStar>
    )
}
