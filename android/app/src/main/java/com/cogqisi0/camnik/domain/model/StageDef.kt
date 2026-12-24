package com.cogqisi0.camnik.domain.model

data class StageDef(
    val index: Int,
    val goalFloors: Int,
    val fallMs: Int,
    val maxWind: Int,
    val windMarks: Int,
    val weakFloors: Int,
    val heavySharePercent: Int
)
