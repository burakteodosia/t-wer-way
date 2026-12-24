package com.cogqisi0.camnik.domain.usecase

import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.domain.model.LandingKind
import com.cogqisi0.camnik.domain.model.LandingRequest
import com.cogqisi0.camnik.domain.model.LandingResult
import kotlin.math.abs
import kotlin.math.min

class ResolveLandingUseCase {

    operator fun invoke(request: LandingRequest): LandingResult {
        val offset = request.sectionLane - request.platformLane
        val diff = abs(offset)
        val side = if (offset >= 0) 1 else -1
        val forecastMultiplier =
            if (request.forecastOff) GameConfig.FORECAST_OFF_MULTIPLIER else 1f

        if (diff >= 2) {
            val tiltDelta = if (request.fastRelease) GameConfig.DROP_MISS_TILT * side else 0
            return LandingResult(
                kind = LandingKind.MISS,
                scoreGain = 0,
                tiltDelta = tiltDelta,
                collapseDelta = GameConfig.MISS_COST,
                newStreak = 0,
                placesFloor = false
            )
        }

        if (request.repairArmed) {
            return LandingResult(
                kind = LandingKind.REPAIR,
                scoreGain = request.blueprint.repairScore,
                tiltDelta = 0,
                collapseDelta = 0,
                newStreak = request.streak,
                placesFloor = false
            )
        }

        if (diff == 0) {
            val streakMultiplier =
                1f + min(request.streak, GameConfig.STREAK_CAP) * GameConfig.STREAK_STEP
            val gain = GameConfig.CLEAN_SCORE *
                streakMultiplier *
                request.blueprint.cleanScoreMultiplier *
                forecastMultiplier
            return LandingResult(
                kind = LandingKind.CLEAN,
                scoreGain = gain.toInt(),
                tiltDelta = 0,
                collapseDelta = 0,
                newStreak = request.streak + 1,
                placesFloor = true
            )
        }

        val weight = (request.weight - request.blueprint.edgeTiltRelief).coerceAtLeast(1)
        val gain = GameConfig.EDGE_SCORE * forecastMultiplier
        return LandingResult(
            kind = LandingKind.EDGE,
            scoreGain = gain.toInt(),
            tiltDelta = weight * side,
            collapseDelta = 0,
            newStreak = 0,
            placesFloor = true
        )
    }
}
