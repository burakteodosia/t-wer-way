package com.cogqisi0.camnik.presentation.levelmap

import androidx.lifecycle.ViewModel
import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.data.sample.SampleData
import com.cogqisi0.camnik.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class StageTile(
    val index: Int,
    val goalFloors: Int,
    val stars: Int,
    val unlocked: Boolean
)

data class LevelMapUiState(
    val tiles: List<StageTile> = emptyList(),
    val unlockedStage: Int = 1,
    val totalStars: Int = 0,
    val noteStage: Int = 0
)

class LevelMapViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(LevelMapUiState())
    val state: StateFlow<LevelMapUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val progress = progressRepository.load()
        val tiles = SampleData.stages.map { stage ->
            StageTile(
                index = stage.index,
                goalFloors = stage.goalFloors,
                stars = progress.stageStars.getOrElse(stage.index) { 0 },
                unlocked = stage.index < progress.unlockedStage
            )
        }
        _state.update {
            it.copy(
                tiles = tiles,
                unlockedStage = progress.unlockedStage.coerceIn(1, GameConfig.STAGE_COUNT),
                totalStars = progress.totalStars,
                noteStage = 0
            )
        }
    }

    fun onLockedTile() {
        _state.update { it.copy(noteStage = it.unlockedStage) }
    }

    fun clearNote() {
        _state.update { it.copy(noteStage = 0) }
    }
}
