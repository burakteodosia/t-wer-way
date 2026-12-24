package com.cogqisi0.camnik.domain.usecase

import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.domain.model.SectionPlan
import com.cogqisi0.camnik.domain.model.StageDef
import com.cogqisi0.camnik.domain.model.StageSchedule
import kotlin.math.abs
import kotlin.random.Random

class BuildStageScheduleUseCase(private val fallback: List<SectionPlan>) {

    operator fun invoke(stage: StageDef, attempt: Int): StageSchedule {
        val seed = (stage.index * 7919) xor (attempt * 104729)
        val marks = WindMath.marksFor(stage.index)
        val length = stage.goalFloors * 4 + 8

        for (pass in 0 until GameConfig.SCHEDULE_ATTEMPTS) {
            val random = Random(seed + pass * 31)
            val sections = buildSections(stage, marks.size, length, random)
            val cracks = buildCracks(stage, random)
            if (isPlayable(stage, sections, marks.size) && cracksAreFair(stage, cracks)) {
                return StageSchedule(seed, sections, marks, cracks, false)
            }
        }

        val safeCracks = evenCracks(stage)
        return StageSchedule(seed, fallbackOfLength(length), marks, safeCracks, true)
    }

    private fun buildSections(
        stage: StageDef,
        markCount: Int,
        length: Int,
        random: Random
    ): List<SectionPlan> {
        val sections = ArrayList<SectionPlan>(length)
        var wind = 0
        for (index in 0 until length) {
            if (index % 3 == 0) {
                wind = random.nextInt(-stage.maxWind, stage.maxWind + 1)
            }
            val spawnLane = random.nextInt(0, GameConfig.LANE_COUNT)
            val heavyRoll = random.nextInt(0, 100)
            val weight = when {
                heavyRoll < stage.heavySharePercent -> 3
                heavyRoll < stage.heavySharePercent + 45 -> 2
                else -> 1
            }
            sections.add(SectionPlan(spawnLane, weight, wind))
        }
        return sections
    }

    private fun buildCracks(stage: StageDef, random: Random): Set<Int> {
        val highest = stage.goalFloors - 3
        if (highest < 2 || stage.weakFloors <= 0) return emptySet()
        val chosen = ArrayList<Int>()
        var guard = 0
        while (chosen.size < stage.weakFloors && guard < 80) {
            guard += 1
            val candidate = random.nextInt(2, highest + 1)
            if (chosen.none { abs(it - candidate) < GameConfig.WEAK_MIN_GAP }) {
                chosen.add(candidate)
            }
        }
        return chosen.sorted().toSet()
    }

    private fun evenCracks(stage: StageDef): Set<Int> {
        val highest = stage.goalFloors - 3
        if (highest < 2) return emptySet()
        val chosen = ArrayList<Int>()
        var cursor = 2
        while (chosen.size < stage.weakFloors && cursor <= highest) {
            chosen.add(cursor)
            cursor += GameConfig.WEAK_MIN_GAP
        }
        return chosen.toSet()
    }

    private fun cracksAreFair(stage: StageDef, cracks: Set<Int>): Boolean {
        if (stage.goalFloors - 3 < 2) return cracks.isEmpty()
        if (cracks.size < stage.weakFloors) return false
        val ordered = cracks.sorted()
        if (ordered.first() < 2) return false
        if (ordered.last() > stage.goalFloors - 3) return false
        for (index in 1 until ordered.size) {
            if (ordered[index] - ordered[index - 1] < GameConfig.WEAK_MIN_GAP) return false
        }
        return true
    }

    private fun isPlayable(stage: StageDef, sections: List<SectionPlan>, markCount: Int): Boolean {
        var previousLanding = GameConfig.START_LANE
        val seen = HashSet<Int>()
        for (section in sections) {
            val landing = WindMath.landingLane(section.spawnLane, section.wind, markCount)
            val travelMs = abs(landing - previousLanding) * GameConfig.PLATFORM_LANE_MS
            if (travelMs > stage.fallMs) return false
            seen.add(landing)
            previousLanding = landing
        }
        return seen.size >= 3
    }

    private fun fallbackOfLength(length: Int): List<SectionPlan> {
        if (fallback.isEmpty()) {
            return List(length) { index -> SectionPlan(index % GameConfig.LANE_COUNT, 2, 0) }
        }
        return List(length) { index -> fallback[index % fallback.size] }
    }
}
