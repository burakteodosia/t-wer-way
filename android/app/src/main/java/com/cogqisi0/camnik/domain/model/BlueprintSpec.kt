package com.cogqisi0.camnik.domain.model

data class BlueprintSpec(
    val id: Int,
    val rivetCost: Int,
    val starCost: Int,
    val edgeTiltRelief: Int,
    val cleanScoreMultiplier: Float,
    val repairTimerMs: Int,
    val repairScore: Int,
    val cleanTiltDecay: Int,
    val counterCharges: Int
)
