package com.cogqisi0.camnik.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cogqisi0.camnik.presentation.app.AppViewModel
import com.cogqisi0.camnik.presentation.blueprints.BlueprintsViewModel
import com.cogqisi0.camnik.presentation.game.GameViewModel
import com.cogqisi0.camnik.presentation.levelmap.LevelMapViewModel
import com.cogqisi0.camnik.presentation.menu.MenuViewModel
import com.cogqisi0.camnik.presentation.missions.MissionsViewModel
import com.cogqisi0.camnik.presentation.result.ResultViewModel
import com.cogqisi0.camnik.presentation.settings.SettingsViewModel
import com.cogqisi0.camnik.presentation.splash.SplashViewModel
import com.cogqisi0.camnik.presentation.tutorial.TutorialViewModel

object AppViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()

            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()

            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(
                ServiceLocator.progressRepository(),
                ServiceLocator.updateMissions()
            )

            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                ServiceLocator.progressRepository(),
                ServiceLocator.settingsRepository(),
                ServiceLocator.buildStageSchedule(),
                ServiceLocator.resolveLanding(),
                ServiceLocator.evaluateStage(),
                ServiceLocator.updateMissions()
            )

            modelClass.isAssignableFrom(ResultViewModel::class.java) -> ResultViewModel(
                ServiceLocator.progressRepository()
            )

            modelClass.isAssignableFrom(TutorialViewModel::class.java) -> TutorialViewModel(
                ServiceLocator.progressRepository()
            )

            modelClass.isAssignableFrom(LevelMapViewModel::class.java) -> LevelMapViewModel(
                ServiceLocator.progressRepository()
            )

            modelClass.isAssignableFrom(BlueprintsViewModel::class.java) -> BlueprintsViewModel(
                ServiceLocator.progressRepository()
            )

            modelClass.isAssignableFrom(MissionsViewModel::class.java) -> MissionsViewModel(
                ServiceLocator.progressRepository(),
                ServiceLocator.updateMissions()
            )

            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(
                ServiceLocator.settingsRepository(),
                ServiceLocator.progressRepository()
            )

            else -> throw IllegalArgumentException(modelClass.name)
        }
        return created as T
    }
}
