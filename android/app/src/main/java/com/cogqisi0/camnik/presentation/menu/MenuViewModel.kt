package com.cogqisi0.camnik.presentation.menu

import androidx.lifecycle.ViewModel
import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.data.sample.SampleData
import com.cogqisi0.camnik.domain.repository.ProgressRepository
import com.cogqisi0.camnik.domain.usecase.UpdateMissionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val updateMissions: UpdateMissionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        var progress = progressRepository.load()
        val ensured = updateMissions.ensure(progress)
        if (ensured.missions != progress.missions) {
            progressRepository.saveMissions(ensured.missionCycle, ensured.missions)
            progress = ensured
        }
        val ready = progress.missions.count { state ->
            !state.claimed && state.progress >= updateMissions.specFor(state.id).target
        }
        val resumeStage = progress.unlockedStage.coerceIn(1, GameConfig.STAGE_COUNT)
        _state.update {
            it.copy(
                rivets = progress.rivets,
                bestScore = progress.bestScore,
                stagesCleared = progress.stagesCleared,
                totalStars = progress.totalStars,
                unlockedStage = resumeStage,
                nextStageGoal = SampleData.stage(resumeStage - 1).goalFloors,
                equippedBlueprint = progress.equippedBlueprint,
                tutorialSeen = progress.tutorialSeen,
                missionsReady = ready,
                missionsTotal = progress.missions.size.coerceAtLeast(GameConfig.MISSION_SLOTS),
                stageStars = progress.stageStars
            )
        }
    }

    fun resumeStageIndex(): Int = _state.value.unlockedStage - 1
}
