package com.example.game

import com.example.core.model.LiaMotionPose
import com.example.core.model.PlayerState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

class PlayerController {
    var worldWidth: Float = 2.45f

    fun step(
        state: PlayerState,
        joyX: Float,
        joyY: Float,
        sprintHeld: Boolean,
        dt: Float,
        usesBoat: Boolean
    ): StepResult {
        val clampedDt = dt.coerceIn(0f, 0.05f)
        val inputMag = hypot(joyX, joyY).coerceAtMost(1f)
        val isRunning = inputMag > 0.72f || (sprintHeld && inputMag > 0.12f)
        val speedX = when {
            usesBoat && isRunning -> 0.80f
            usesBoat -> 0.52f
            isRunning -> 0.90f
            else -> 0.50f
        }
        val speedY = speedX * 0.62f

        val targetVx = if (inputMag > 0.08f) joyX * speedX else 0f
        val targetVy = if (inputMag > 0.08f) joyY * speedY else 0f

        val accel = if (usesBoat) 4.4f else 12.0f
        val newVx = state.vx + (targetVx - state.vx) * (accel * clampedDt).coerceAtMost(1f)
        val newVy = state.vy + (targetVy - state.vy) * (accel * clampedDt).coerceAtMost(1f)

        val newX = (state.x + newVx * clampedDt).coerceIn(0.08f, worldWidth - 0.10f)
        val newY = (state.y + newVy * clampedDt).coerceIn(0.20f, 0.90f)

        // Vertical jump physics
        var newZ = state.z
        var newVz = state.vz
        var grounded = state.isGrounded
        var justLanded = false
        var squashX = state.squashX
        var squashY = state.squashY

        if (!grounded || newVz > 0f) {
            newVz -= GRAVITY * clampedDt
            newZ += newVz * clampedDt
            if (newZ <= 0f) {
                newZ = 0f
                newVz = 0f
                grounded = true
                justLanded = true
                squashX = 1.18f
                squashY = 0.82f
            }
        }

        // Smooth squash-and-stretch spring recovery
        squashX += (1f - squashX) * (10.5f * clampedDt).coerceAtMost(1f)
        squashY += (1f - squashY) * (10.5f * clampedDt).coerceAtMost(1f)

        val moveSpeed = hypot(newVx, newVy)
        val isMoving = moveSpeed > 0.045f

        // Crisp walk/run cadence synchronized with footstep contact dust!
        val prevCycleStep = (state.walkCycle / PI.toFloat()).toInt()
        val cycleSpeed = when {
            !isMoving -> 1.8f
            isRunning -> 13.5f
            else -> 9.2f
        }
        val newWalkCycle = if (grounded && isMoving) {
            state.walkCycle + clampedDt * cycleSpeed * (0.55f + (moveSpeed / 0.85f).coerceAtMost(0.8f))
        } else {
            state.walkCycle + clampedDt * 1.8f
        }
        val nextCycleStep = (newWalkCycle / PI.toFloat()).toInt()
        val hitFootstep = grounded && !usesBoat && isMoving && (nextCycleStep != prevCycleStep)

        // Select true 3D animation keyframe!
        val phaseInStride = ((newWalkCycle % (2f * PI.toFloat())) + 2f * PI.toFloat()) % (2f * PI.toFloat())
        val strideProgress = phaseInStride / (2f * PI.toFloat()) // 0..1
        val motionPose = when {
            usesBoat -> LiaMotionPose.IDLE
            !grounded -> LiaMotionPose.JUMP
            !isMoving -> LiaMotionPose.IDLE
            isRunning -> if (strideProgress < 0.58f) LiaMotionPose.RUN else LiaMotionPose.WALK
            else -> if (strideProgress < 0.25f || (strideProgress in 0.50f..0.75f)) {
                LiaMotionPose.PASS
            } else {
                LiaMotionPose.WALK
            }
        }

        val facingRight = when {
            joyX > 0.10f -> true
            joyX < -0.10f -> false
            else -> state.facingRight
        }

        // Smooth 3D Y-axis turn between right (0°) and left (180°)!
        val targetTurnY = if (facingRight) 0f else 180f
        val newTurnY = state.turnAngleY + (targetTurnY - state.turnAngleY) * (14f * clampedDt).coerceAtMost(1f)

        // Fairy companion ("Pip") smoothly orbits Lia's shoulder with dreamy lag
        val hoverPhase = state.fairyHoverPhase + clampedDt * 3.1f
        val desiredFairyX = newX + (if (facingRight) -0.11f else 0.11f) + sin(hoverPhase * 0.7f) * 0.03f
        val desiredFairyY = (newY - 0.12f - newZ * 0.25f) + sin(hoverPhase) * 0.035f
        val followRate = (5.2f * clampedDt).coerceAtMost(1f)
        val newFairyX = state.fairyX + (desiredFairyX - state.fairyX) * followRate
        val newFairyY = state.fairyY + (desiredFairyY - state.fairyY) * followRate

        val boatBob = state.boatBobPhase + clampedDt * (if (moveSpeed > 0.06f) 4.6f else 2.2f)

        return StepResult(
            state = state.copy(
                x = newX,
                y = newY,
                z = newZ,
                vz = newVz,
                vx = newVx,
                vy = newVy,
                moveSpeed = moveSpeed,
                facingRight = facingRight,
                turnAngleY = newTurnY,
                motionPose = motionPose,
                isRunning = isRunning && moveSpeed > 0.22f,
                isGrounded = grounded,
                walkCycle = newWalkCycle,
                squashX = squashX,
                squashY = squashY,
                fairyX = newFairyX,
                fairyY = newFairyY,
                fairyHoverPhase = hoverPhase,
                boatBobPhase = boatBob
            ),
            justLanded = justLanded,
            emitStepDust = hitFootstep
        )
    }

    fun triggerJump(state: PlayerState, usesBoat: Boolean): PlayerState {
        if (!state.isGrounded) return state
        val jumpPower = if (usesBoat) 1.38f else 1.78f
        return state.copy(
            vz = jumpPower,
            isGrounded = false,
            motionPose = if (usesBoat) LiaMotionPose.IDLE else LiaMotionPose.JUMP,
            squashX = 0.84f,
            squashY = 1.22f
        )
    }

    data class StepResult(
        val state: PlayerState,
        val justLanded: Boolean,
        val emitStepDust: Boolean
    )

    companion object {
        private const val GRAVITY = 4.2f
    }
}
