package com.cogqisi0.camnik.presentation.app

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cogqisi0.camnik.core.di.AppViewModelFactory
import com.cogqisi0.camnik.core.navigation.Screen
import com.cogqisi0.camnik.core.theme.Graphite900
import com.cogqisi0.camnik.presentation.blueprints.BlueprintsPanel
import com.cogqisi0.camnik.presentation.game.GameScreen
import com.cogqisi0.camnik.presentation.levelmap.LevelMapPanel
import com.cogqisi0.camnik.presentation.menu.MenuScreen
import com.cogqisi0.camnik.presentation.missions.MissionsPanel
import com.cogqisi0.camnik.presentation.result.ResultScreen
import com.cogqisi0.camnik.presentation.settings.SettingsPanel
import com.cogqisi0.camnik.presentation.splash.SplashScreen
import com.cogqisi0.camnik.presentation.tutorial.TutorialPanel

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            hostActivity(context)?.finish()
        }
    }

    AnimatedContent(
        targetState = screen,
        modifier = Modifier
            .fillMaxSize()
            .background(Graphite900),
        transitionSpec = {
            (fadeIn(tween(280)) + slideInVertically { full -> full / 14 }) togetherWith
                fadeOut(tween(220))
        },
        label = "rootHost"
    ) { current ->
        when (current) {
            is Screen.Splash -> SplashScreen(onFinished = { appViewModel.toMenu() })

            is Screen.Menu -> MenuScreen(
                onPlay = { stageIndex -> appViewModel.openGame(stageIndex, 1) },
                onLevels = { appViewModel.open(Screen.LevelMap) },
                onCollection = { appViewModel.open(Screen.Blueprints) },
                onMissions = { appViewModel.open(Screen.Missions) },
                onTutorial = { appViewModel.open(Screen.Tutorial) },
                onSettings = { appViewModel.open(Screen.Settings) }
            )

            is Screen.Tutorial -> TutorialPanel(
                onMenu = { appViewModel.toMenu() },
                onBuild = { appViewModel.openGame(0, 1) }
            )

            is Screen.LevelMap -> LevelMapPanel(
                onStage = { stageIndex -> appViewModel.openGame(stageIndex, 1) },
                onMenu = { appViewModel.toMenu() }
            )

            is Screen.Blueprints -> BlueprintsPanel(onMenu = { appViewModel.toMenu() })

            is Screen.Missions -> MissionsPanel(onMenu = { appViewModel.toMenu() })

            is Screen.Settings -> SettingsPanel(onMenu = { appViewModel.toMenu() })

            is Screen.Game -> GameScreen(
                stageIndex = current.stageIndex,
                attempt = current.attempt,
                onFinished = { outcome, hasNext ->
                    appViewModel.showResult(
                        Screen.StageResult(outcome, hasNext, current.attempt)
                    )
                },
                onRebuild = { stageIndex, attempt ->
                    appViewModel.restartGame(stageIndex, attempt)
                },
                onLeave = { appViewModel.toMenu() }
            )

            is Screen.StageResult -> ResultScreen(
                outcome = current.outcome,
                hasNext = current.hasNext,
                onNextStage = {
                    appViewModel.restartGame(current.outcome.stageIndex + 1, 1)
                },
                onAgain = {
                    appViewModel.restartGame(current.outcome.stageIndex, current.attempt + 1)
                },
                onMenu = { appViewModel.toMenu() }
            )
        }
    }
}

private fun hostActivity(context: Context): Activity? {
    var cursor: Context? = context
    while (cursor != null) {
        if (cursor is Activity) return cursor
        cursor = (cursor as? ContextWrapper)?.baseContext
    }
    return null
}
