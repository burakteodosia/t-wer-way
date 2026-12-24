package com.cogqisi0.camnik.domain.repository

import com.cogqisi0.camnik.domain.model.GameSettings

interface SettingsRepository {

    fun load(): GameSettings

    fun save(settings: GameSettings)
}
