package com.cogqisi0.camnik.presentation.menu

data class MenuUiState(
    val rivets: Int = 0,
    val bestScore: Int = 0,
    val stagesCleared: Int = 0,
    val totalStars: Int = 0,
    val unlockedStage: Int = 1,
    val nextStageGoal: Int = 9,
    val equippedBlueprint: Int = 1,
    val tutorialSeen: Boolean = false,
    val missionsReady: Int = 0,
    val missionsTotal: Int = 3,
    val stageStars: List<Int> = emptyList()
)
