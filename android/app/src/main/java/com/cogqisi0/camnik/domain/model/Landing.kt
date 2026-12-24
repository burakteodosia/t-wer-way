package com.cogqisi0.camnik.domain.model

enum class LandingKind {
    CLEAN,
    EDGE,
    MISS,
    REPAIR
}

data class LandingRequest(
    val sectionLane: Int,
    val platformLane: Int,
    val weight: Int,
    val streak: Int,
    val fastRelease: Boolean,
    val repairArmed: Boolean,
    val forecastOff: Boolean,
    val blueprint: BlueprintSpec
)

data class LandingResult(
    val kind: LandingKind,
    val scoreGain: Int,
    val tiltDelta: Int,
    val collapseDelta: Int,
    val newStreak: Int,
    val placesFloor: Boolean
)
