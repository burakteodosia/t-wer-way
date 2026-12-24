package com.cogqisi0.camnik.domain.usecase

import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.domain.model.FailReason
import com.cogqisi0.camnik.domain.model.PlayerProgress
import com.cogqisi0.camnik.domain.model.RoundTally
import com.cogqisi0.camnik.domain.model.StageOutcome

class EvaluateStageUseCase {

    fun outcome(
        stageIndex: Int,
        cleared: Boolean,
        reason: FailReason?,
        rawScore: Int,
        collapse: Int,
        timeouts: Int,
        seed: Int,
        tally: RoundTally
    ): StageOutcome {
        val stars = when {
            !cleared -> 0
            collapse <= 20 && timeouts == 0 -> 3
            collapse <= 50 -> 2
            else -> 1
        }
        val bonus = if (cleared) {
            GameConfig.CLEAR_BONUS_BASE +
                (GameConfig.COLLAPSE_LIMIT - collapse).coerceAtLeast(0) *
                GameConfig.CLEAR_BONUS_PER_POINT
        } else {
            0
        }
        val rivets = if (cleared) 20 + 10 * stars else 0
        return StageOutcome(
            stageIndex = stageIndex,
            cleared = cleared,
            score = rawScore + bonus,
            floors = tally.floorsPlaced,
            stars = stars,
            bestStreak = tally.bestStreak,
            rivets = rivets,
            seed = seed,
            reason = reason
        )
    }

    fun apply(progress: PlayerProgress, outcome: StageOutcome, tally: RoundTally): PlayerProgress {
        val stars = progress.stageStars.toMutableList()
        while (stars.size < GameConfig.STAGE_COUNT) {
            stars.add(0)
        }
        if (outcome.stageIndex in stars.indices && outcome.stars > stars[outcome.stageIndex]) {
            stars[outcome.stageIndex] = outcome.stars
        }
        val unlocked = if (outcome.cleared) {
            maxOf(progress.unlockedStage, (outcome.stageIndex + 2).coerceAtMost(GameConfig.STAGE_COUNT))
        } else {
            progress.unlockedStage
        }
        return progress.copy(
            bestScore = maxOf(progress.bestScore, outcome.score),
            totalFloors = progress.totalFloors + tally.floorsPlaced,
            rivets = progress.rivets + outcome.rivets,
            unlockedStage = unlocked,
            stageStars = stars,
            totalRepairs = progress.totalRepairs + tally.repairs,
            totalCounterweights = progress.totalCounterweights + tally.counterweightsUsed,
            totalFastReleases = progress.totalFastReleases + tally.fastReleases,
            stagesCleared = progress.stagesCleared + if (outcome.cleared) 1 else 0
        )
    }
}
