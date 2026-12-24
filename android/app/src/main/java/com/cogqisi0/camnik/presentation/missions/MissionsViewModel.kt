package com.cogqisi0.camnik.presentation.missions

import androidx.lifecycle.ViewModel
import com.cogqisi0.camnik.domain.model.MissionSpec
import com.cogqisi0.camnik.domain.repository.ProgressRepository
import com.cogqisi0.camnik.domain.usecase.UpdateMissionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ContractCard(
    val spec: MissionSpec,
    val progress: Int,
    val claimed: Boolean
) {
    val ready: Boolean
        get() = !claimed && progress >= spec.target
}

data class MissionsUiState(
    val cards: List<ContractCard> = emptyList(),
    val cycle: Int = 1,
    val rivets: Int = 0
)

class MissionsViewModel(
    private val progressRepository: ProgressRepository,
    private val updateMissions: UpdateMissionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MissionsUiState())
    val state: StateFlow<MissionsUiState> = _state.asStateFlow()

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
        _state.update {
            it.copy(
                cards = progress.missions.map { state ->
                    ContractCard(
                        spec = updateMissions.specFor(state.id),
                        progress = state.progress,
                        claimed = state.claimed
                    )
                },
                cycle = progress.missionCycle,
                rivets = progress.rivets
            )
        }
    }

    fun onClaim(missionId: Int) {
        val progress = updateMissions.ensure(progressRepository.load())
        val claimed = updateMissions.claim(progress, missionId)
        if (claimed == progress) return
        progressRepository.save(claimed)
        refresh()
    }
}
