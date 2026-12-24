package com.cogqisi0.camnik.presentation.settings

import androidx.lifecycle.ViewModel
import com.cogqisi0.camnik.domain.model.ControlMode
import com.cogqisi0.camnik.domain.model.GameSettings
import com.cogqisi0.camnik.domain.repository.ProgressRepository
import com.cogqisi0.camnik.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val settings: GameSettings = GameSettings(),
    val confirmVisible: Boolean = false,
    val resetDone: Boolean = false
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(settings = settingsRepository.load()) }
    }

    fun onControlMode(mode: ControlMode) {
        store(_state.value.settings.copy(controlMode = mode))
    }

    fun onForecast(enabled: Boolean) {
        store(_state.value.settings.copy(windForecast = enabled))
    }

    fun onReducedMotion(enabled: Boolean) {
        store(_state.value.settings.copy(reducedMotion = enabled))
    }

    fun onHighContrast(enabled: Boolean) {
        store(_state.value.settings.copy(highContrastLanes = enabled))
    }

    fun askReset() {
        _state.update { it.copy(confirmVisible = true) }
    }

    fun dismissReset() {
        _state.update { it.copy(confirmVisible = false) }
    }

    fun confirmReset() {
        progressRepository.reset()
        settingsRepository.save(GameSettings())
        _state.update {
            it.copy(settings = GameSettings(), confirmVisible = false, resetDone = true)
        }
    }

    private fun store(updated: GameSettings) {
        settingsRepository.save(updated)
        _state.update { it.copy(settings = updated, resetDone = false) }
    }
}
