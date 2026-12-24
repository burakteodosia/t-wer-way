package com.cogqisi0.camnik.core.di

import android.content.Context
import com.cogqisi0.camnik.data.local.SkylinePreferences
import com.cogqisi0.camnik.data.repository.ProgressRepositoryImpl
import com.cogqisi0.camnik.data.repository.SettingsRepositoryImpl
import com.cogqisi0.camnik.data.sample.SampleData
import com.cogqisi0.camnik.domain.repository.ProgressRepository
import com.cogqisi0.camnik.domain.repository.SettingsRepository
import com.cogqisi0.camnik.domain.usecase.BuildStageScheduleUseCase
import com.cogqisi0.camnik.domain.usecase.EvaluateStageUseCase
import com.cogqisi0.camnik.domain.usecase.ResolveLandingUseCase
import com.cogqisi0.camnik.domain.usecase.UpdateMissionsUseCase

object ServiceLocator {

    private var storage: SkylinePreferences? = null
    private var progress: ProgressRepository? = null
    private var settings: SettingsRepository? = null

    private val scheduleBuilder = BuildStageScheduleUseCase(SampleData.fallbackSchedule)
    private val landingResolver = ResolveLandingUseCase()
    private val stageEvaluator = EvaluateStageUseCase()
    private val missionUpdater = UpdateMissionsUseCase(SampleData.missionPool)

    fun init(context: Context) {
        if (storage != null) return
        val created = SkylinePreferences(context.applicationContext)
        storage = created
        progress = ProgressRepositoryImpl(created)
        settings = SettingsRepositoryImpl(created)
    }

    fun progressRepository(): ProgressRepository =
        checkNotNull(progress) { ServiceLocator::class.java.name }

    fun settingsRepository(): SettingsRepository =
        checkNotNull(settings) { ServiceLocator::class.java.name }

    fun buildStageSchedule(): BuildStageScheduleUseCase = scheduleBuilder

    fun resolveLanding(): ResolveLandingUseCase = landingResolver

    fun evaluateStage(): EvaluateStageUseCase = stageEvaluator

    fun updateMissions(): UpdateMissionsUseCase = missionUpdater
}
