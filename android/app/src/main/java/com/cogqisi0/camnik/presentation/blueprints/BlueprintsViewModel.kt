package com.cogqisi0.camnik.presentation.blueprints

import androidx.lifecycle.ViewModel
import com.cogqisi0.camnik.data.sample.SampleData
import com.cogqisi0.camnik.domain.model.BlueprintSpec
import com.cogqisi0.camnik.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class BlueprintNote {
    NONE,
    NEEDS_RIVETS,
    NEEDS_STARS
}

data class BlueprintEntry(
    val spec: BlueprintSpec,
    val owned: Boolean,
    val equipped: Boolean,
    val affordable: Boolean
)

data class BlueprintsUiState(
    val entries: List<BlueprintEntry> = emptyList(),
    val rivets: Int = 0,
    val note: BlueprintNote = BlueprintNote.NONE
)

class BlueprintsViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(BlueprintsUiState())
    val state: StateFlow<BlueprintsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val progress = progressRepository.load()
        val entries = SampleData.blueprints.map { spec ->
            BlueprintEntry(
                spec = spec,
                owned = progress.blueprintsUnlocked.contains(spec.id),
                equipped = progress.equippedBlueprint == spec.id,
                affordable = progress.rivets >= spec.rivetCost &&
                    progress.totalStars >= spec.starCost
            )
        }
        _state.update { it.copy(entries = entries, rivets = progress.rivets) }
    }

    fun onTile(id: Int) {
        val progress = progressRepository.load()
        if (progress.blueprintsUnlocked.contains(id)) {
            progressRepository.equipBlueprint(id)
            _state.update { it.copy(note = BlueprintNote.NONE) }
            refresh()
            return
        }
        val spec = SampleData.blueprint(id)
        if (progress.totalStars < spec.starCost) {
            _state.update { it.copy(note = BlueprintNote.NEEDS_STARS) }
            return
        }
        if (progress.rivets < spec.rivetCost) {
            _state.update { it.copy(note = BlueprintNote.NEEDS_RIVETS) }
            return
        }
        val unlocked = progress.blueprintsUnlocked.toMutableSet()
        unlocked.add(id)
        progressRepository.save(
            progress.copy(
                rivets = progress.rivets - spec.rivetCost,
                blueprintsUnlocked = unlocked,
                equippedBlueprint = id
            )
        )
        _state.update { it.copy(note = BlueprintNote.NONE) }
        refresh()
    }
}
