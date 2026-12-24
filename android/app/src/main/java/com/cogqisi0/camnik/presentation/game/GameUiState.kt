package com.cogqisi0.camnik.presentation.game

import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.domain.model.ControlMode
import com.cogqisi0.camnik.domain.model.LandingKind
import com.cogqisi0.camnik.domain.model.StageOutcome

enum class GamePhase {
    READY,
    GAP,
    FALLING,
    RESOLVING,
    FINISHED
}

data class GameUiState(
    val stageNumber: Int = 1,
    val goalFloors: Int = 9,
    val placedFloors: Int = 0,
    val score: Int = 0,
    val tilt: Int = 0,
    val collapse: Int = 0,
    val wind: Int = 0,
    val windMarks: List<Float> = emptyList(),
    val phase: GamePhase = GamePhase.READY,
    val sectionVisible: Boolean = false,
    val sectionLane: Int = GameConfig.START_LANE,
    val sectionProgress: Float = 0f,
    val sectionWeight: Int = 1,
    val forecastLane: Int = GameConfig.START_LANE,
    val showForecast: Boolean = true,
    val platformLane: Float = GameConfig.START_LANE.toFloat(),
    val blueprintId: Int = 1,
    val towerFloors: List<Int> = emptyList(),
    val weakVisibleIndex: Int = -1,
    val weakFraction: Float = 0f,
    val weakActive: Boolean = false,
    val repairArmed: Boolean = false,
    val counterCharges: Int = GameConfig.COUNTERWEIGHT_CHARGES,
    val streak: Int = 0,
    val lastGain: Int = 0,
    val lastKind: LandingKind = LandingKind.CLEAN,
    val missTicket: Int = 0,
    val catchTicket: Int = 0,
    val paused: Boolean = false,
    val reducedMotion: Boolean = false,
    val highContrastLanes: Boolean = false,
    val controlMode: ControlMode = ControlMode.LANE_SELECT,
    val hintVisible: Boolean = true,
    val hintIsRepair: Boolean = false
)

sealed interface GameEvent {

    data class Finished(val outcome: StageOutcome, val hasNext: Boolean) : GameEvent

    data class Rebuild(val stageIndex: Int, val attempt: Int) : GameEvent

    data object Leave : GameEvent
}
