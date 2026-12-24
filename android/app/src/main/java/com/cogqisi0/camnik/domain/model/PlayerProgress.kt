package com.cogqisi0.camnik.domain.model

data class PlayerProgress(
    val bestScore: Int = 0,
    val totalFloors: Int = 0,
    val rivets: Int = 0,
    val unlockedStage: Int = 1,
    val stageStars: List<Int> = List(12) { 0 },
    val blueprintsUnlocked: Set<Int> = setOf(1),
    val equippedBlueprint: Int = 1,
    val tutorialSeen: Boolean = false,
    val missionCycle: Int = 1,
    val missions: List<MissionState> = emptyList(),
    val totalRepairs: Int = 0,
    val totalCounterweights: Int = 0,
    val totalFastReleases: Int = 0,
    val stagesCleared: Int = 0
) {
    val totalStars: Int
        get() = stageStars.sum()
}
