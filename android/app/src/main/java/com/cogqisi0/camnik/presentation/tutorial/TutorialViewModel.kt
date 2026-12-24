package com.cogqisi0.camnik.presentation.tutorial

import androidx.lifecycle.ViewModel
import com.cogqisi0.camnik.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TutorialUiState(
    val step: Int = 0,
    val stepCount: Int = 4
)

class TutorialViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(TutorialUiState())
    val state: StateFlow<TutorialUiState> = _state.asStateFlow()

    fun next() {
        _state.update { it.copy(step = (it.step + 1).coerceAtMost(it.stepCount - 1)) }
    }

    fun previous() {
        _state.update { it.copy(step = (it.step - 1).coerceAtLeast(0)) }
    }

    fun complete() {
        progressRepository.markTutorialSeen()
        _state.update { it.copy(step = 0) }
    }
}
