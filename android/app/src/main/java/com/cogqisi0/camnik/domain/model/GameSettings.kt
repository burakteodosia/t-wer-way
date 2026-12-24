package com.cogqisi0.camnik.domain.model

enum class ControlMode {
    LANE_SELECT,
    DRAG_PLATFORM
}

data class GameSettings(
    val controlMode: ControlMode = ControlMode.LANE_SELECT,
    val windForecast: Boolean = true,
    val reducedMotion: Boolean = false,
    val highContrastLanes: Boolean = false
)
