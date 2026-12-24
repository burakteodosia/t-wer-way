package com.cogqisi0.camnik.domain.model

data class SectionPlan(
    val spawnLane: Int,
    val weight: Int,
    val wind: Int
)

data class StageSchedule(
    val seed: Int,
    val sections: List<SectionPlan>,
    val windMarks: List<Float>,
    val crackPlacements: Set<Int>,
    val fromFallback: Boolean
)
