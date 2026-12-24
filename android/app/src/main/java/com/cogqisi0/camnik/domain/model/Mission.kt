package com.cogqisi0.camnik.domain.model

enum class MissionKind {
    FLOORS_TOTAL,
    CLEAN_IN_STAGE,
    REPAIRS_TOTAL,
    CLEAR_UNDER_LEAN,
    COUNTERWEIGHTS_TOTAL,
    FAST_RELEASES_TOTAL,
    STAGES_CLEARED,
    STREAK_REACHED
}

data class MissionSpec(
    val id: Int,
    val kind: MissionKind,
    val target: Int,
    val reward: Int
)

data class MissionState(
    val id: Int,
    val progress: Int,
    val claimed: Boolean
)

data class RoundTally(
    val floorsPlaced: Int = 0,
    val cleanCatches: Int = 0,
    val repairs: Int = 0,
    val counterweightsUsed: Int = 0,
    val fastReleases: Int = 0,
    val bestStreak: Int = 0,
    val cleared: Boolean = false,
    val finalLean: Int = 0
)
