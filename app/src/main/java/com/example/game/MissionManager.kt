package com.example.game

import com.example.core.model.MissionProgress
import com.example.core.model.WorldId

class MissionManager {

    fun createMission(worldId: WorldId, targetStars: Int): MissionProgress {
        return MissionProgress(
            worldId = worldId,
            starsCollected = 0,
            starsTarget = targetStars,
            shrineActivated = false,
            spaceshipBoarded = false,
            stepIndex = 0
        )
    }

    fun onStarCollected(mission: MissionProgress): MissionProgress {
        val nextCount = (mission.starsCollected + 1).coerceAtMost(mission.starsTarget)
        val nextStep = if (nextCount >= mission.starsTarget && !mission.shrineActivated) 1 else mission.stepIndex
        return mission.copy(
            starsCollected = nextCount,
            stepIndex = nextStep
        )
    }

    fun onShrineActivated(mission: MissionProgress): MissionProgress {
        if (mission.starsCollected < mission.starsTarget) return mission
        return mission.copy(
            shrineActivated = true,
            stepIndex = 2
        )
    }

    fun onSpaceshipBoarded(mission: MissionProgress): MissionProgress {
        return mission.copy(
            spaceshipBoarded = true,
            stepIndex = 3
        )
    }
}
