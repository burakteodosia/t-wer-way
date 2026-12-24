package com.cogqisi0.camnik.core.navigation

import com.cogqisi0.camnik.domain.model.StageOutcome

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data object Tutorial : Screen

    data object LevelMap : Screen

    data object Blueprints : Screen

    data object Missions : Screen

    data object Settings : Screen

    data class Game(val stageIndex: Int, val attempt: Int) : Screen

    data class StageResult(
        val outcome: StageOutcome,
        val hasNext: Boolean,
        val attempt: Int
    ) : Screen
}
