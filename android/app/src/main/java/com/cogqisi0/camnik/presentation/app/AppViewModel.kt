package com.cogqisi0.camnik.presentation.app

import androidx.lifecycle.ViewModel
import com.cogqisi0.camnik.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayList<Screen>()

    fun toMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun open(target: Screen) {
        val current = _screen.value
        if (current != Screen.Splash) {
            backStack.add(current)
        }
        _screen.value = target
    }

    fun openGame(stageIndex: Int, attempt: Int) {
        open(Screen.Game(stageIndex, attempt))
    }

    fun restartGame(stageIndex: Int, attempt: Int) {
        _screen.value = Screen.Game(stageIndex, attempt)
    }

    fun showResult(target: Screen.StageResult) {
        _screen.value = target
    }

    fun back(): Boolean {
        if (backStack.isEmpty()) return false
        val previous = backStack.removeAt(backStack.size - 1)
        _screen.value = previous
        return true
    }
}
