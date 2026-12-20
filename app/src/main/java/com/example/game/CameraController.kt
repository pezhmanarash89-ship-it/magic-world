package com.example.game

import com.example.core.model.CameraState
import com.example.core.model.PlayerState

class CameraController {
    var worldWidth: Float = 2.45f

    fun update(
        camera: CameraState,
        player: PlayerState,
        focusSpaceship: Boolean,
        spaceshipX: Float,
        dt: Float
    ): CameraState {
        val clampedDt = dt.coerceIn(0f, 0.05f)
        val maxScroll = (worldWidth - 1f).coerceAtLeast(0f)

        val lookAhead = if (player.facingRight) 0.08f else -0.08f
        val targetX = if (focusSpaceship) {
            (spaceshipX - 0.56f).coerceIn(0f, maxScroll)
        } else {
            (player.x + lookAhead - 0.45f).coerceIn(0f, maxScroll)
        }

        val followSmooth = (4.8f * clampedDt).coerceAtMost(1f)
        val newScroll = camera.scrollX + (targetX - camera.scrollX) * followSmooth
        val newShake = (camera.shakeIntensity - clampedDt * 2.8f).coerceAtLeast(0f)
        val targetZoom = if (focusSpaceship) 1.07f else 1.0f
        val newZoom = camera.zoom + (targetZoom - camera.zoom) * (2.6f * clampedDt).coerceAtMost(1f)

        return camera.copy(
            scrollX = newScroll,
            shakeIntensity = newShake,
            zoom = newZoom
        )
    }

    fun addShake(camera: CameraState, amount: Float): CameraState {
        return camera.copy(shakeIntensity = (camera.shakeIntensity + amount).coerceAtMost(1f))
    }
}
