package com.cogqisi0.camnik.data.repository

import com.cogqisi0.camnik.data.local.SkylinePreferences
import com.cogqisi0.camnik.domain.model.ControlMode
import com.cogqisi0.camnik.domain.model.GameSettings
import com.cogqisi0.camnik.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val storage: SkylinePreferences) : SettingsRepository {

    override fun load(): GameSettings = GameSettings(
        controlMode = if (storage.int(SkylinePreferences.KEY_CONTROL_MODE, 0) == 1) {
            ControlMode.DRAG_PLATFORM
        } else {
            ControlMode.LANE_SELECT
        },
        windForecast = storage.bool(SkylinePreferences.KEY_WIND_FORECAST, true),
        reducedMotion = storage.bool(SkylinePreferences.KEY_REDUCED_MOTION, false),
        highContrastLanes = storage.bool(SkylinePreferences.KEY_HIGH_CONTRAST, false)
    )

    override fun save(settings: GameSettings) {
        storage.putInt(
            SkylinePreferences.KEY_CONTROL_MODE,
            if (settings.controlMode == ControlMode.DRAG_PLATFORM) 1 else 0
        )
        storage.putBool(SkylinePreferences.KEY_WIND_FORECAST, settings.windForecast)
        storage.putBool(SkylinePreferences.KEY_REDUCED_MOTION, settings.reducedMotion)
        storage.putBool(SkylinePreferences.KEY_HIGH_CONTRAST, settings.highContrastLanes)
    }
}
