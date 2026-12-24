package com.cogqisi0.camnik.domain.model

enum class FailReason {
    TILT,
    STRUCTURE,
    WEAK_FLOOR
}

data class StageOutcome(
    val stageIndex: Int,
    val cleared: Boolean,
    val score: Int,
    val floors: Int,
    val stars: Int,
    val bestStreak: Int,
    val rivets: Int,
    val seed: Int,
    val reason: FailReason?
)
