package com.cogqisi0.camnik.domain.usecase

import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.domain.model.MissionKind
import com.cogqisi0.camnik.domain.model.MissionSpec
import com.cogqisi0.camnik.domain.model.MissionState
import com.cogqisi0.camnik.domain.model.PlayerProgress
import com.cogqisi0.camnik.domain.model.RoundTally
import kotlin.math.abs

class UpdateMissionsUseCase(private val pool: List<MissionSpec>) {

    fun specFor(id: Int): MissionSpec = pool.first { it.id == id }

    fun activeIds(cycle: Int): List<Int> {
        val start = (cycle - 1) * GameConfig.MISSION_SLOTS
        return (0 until GameConfig.MISSION_SLOTS).map { pool[(start + it).mod(pool.size)].id }
    }

    fun ensure(progress: PlayerProgress): PlayerProgress {
        val expected = activeIds(progress.missionCycle)
        if (progress.missions.map { it.id } == expected) return progress
        val carried = progress.missions.associateBy { it.id }
        val refreshed = expected.map { id ->
            carried[id] ?: MissionState(id = id, progress = 0, claimed = false)
        }
        return progress.copy(missions = refreshed)
    }

    fun applyRound(progress: PlayerProgress, tally: RoundTally): PlayerProgress {
        val updated = progress.missions.map { state ->
            if (state.claimed) {
                state
            } else {
                state.copy(progress = advance(specFor(state.id), state.progress, tally))
            }
        }
        return progress.copy(missions = updated)
    }

    fun claim(progress: PlayerProgress, missionId: Int): PlayerProgress {
        val state = progress.missions.firstOrNull { it.id == missionId } ?: return progress
        val spec = specFor(missionId)
        if (state.claimed || state.progress < spec.target) return progress
        val updated = progress.missions.map {
            if (it.id == missionId) it.copy(claimed = true) else it
        }
        val rewarded = progress.copy(
            rivets = progress.rivets + spec.reward,
            missions = updated
        )
        if (updated.all { it.claimed }) {
            val nextCycle = rewarded.missionCycle + 1
            return ensure(rewarded.copy(missionCycle = nextCycle, missions = emptyList()))
        }
        return rewarded
    }

    private fun advance(spec: MissionSpec, current: Int, tally: RoundTally): Int {
        val next = when (spec.kind) {
            MissionKind.FLOORS_TOTAL -> current + tally.floorsPlaced
            MissionKind.CLEAN_IN_STAGE -> maxOf(current, tally.cleanCatches)
            MissionKind.REPAIRS_TOTAL -> current + tally.repairs
            MissionKind.CLEAR_UNDER_LEAN ->
                current + if (tally.cleared && abs(tally.finalLean) < 5) 1 else 0
            MissionKind.COUNTERWEIGHTS_TOTAL -> current + tally.counterweightsUsed
            MissionKind.FAST_RELEASES_TOTAL -> current + tally.fastReleases
            MissionKind.STAGES_CLEARED -> current + if (tally.cleared) 1 else 0
            MissionKind.STREAK_REACHED -> maxOf(current, tally.bestStreak)
        }
        return next.coerceAtMost(spec.target)
    }
}
