package com.cogqisi0.camnik.domain.usecase

import com.cogqisi0.camnik.core.config.GameConfig
import kotlin.math.abs

object WindMath {

    fun marksFor(stageIndex: Int): List<Float> =
        if (stageIndex < 7) listOf(0.50f, 0.80f) else listOf(0.35f, 0.60f, 0.85f)

    fun shiftsFor(wind: Int, markCount: Int): Int = when {
        wind == 0 -> 0
        abs(wind) >= 2 -> markCount
        else -> 1
    }

    fun step(lane: Int, wind: Int): Int {
        if (wind == 0) return lane
        val next = if (wind > 0) lane + 1 else lane - 1
        return next.coerceIn(0, GameConfig.LANE_COUNT - 1)
    }

    fun landingLane(spawnLane: Int, wind: Int, markCount: Int): Int {
        var lane = spawnLane
        repeat(shiftsFor(wind, markCount)) { lane = step(lane, wind) }
        return lane
    }
}
