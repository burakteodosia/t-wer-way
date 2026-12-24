package com.cogqisi0.camnik.presentation.result

import androidx.lifecycle.ViewModel
import com.cogqisi0.camnik.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ResultViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(ResultUiState())
    val state: StateFlow<ResultUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val progress = progressRepository.load()
        _state.update {
            it.copy(
                bestScore = progress.bestScore,
                rivets = progress.rivets,
                totalStars = progress.totalStars,
                unlockedStage = progress.unlockedStage
            )
        }
    }
}
