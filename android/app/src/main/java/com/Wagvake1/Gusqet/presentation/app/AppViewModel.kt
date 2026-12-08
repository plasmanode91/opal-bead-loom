package com.Wagvake1.Gusqet.presentation.app

import androidx.lifecycle.ViewModel
import com.Wagvake1.Gusqet.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayDeque<Screen>()

    fun navigate(target: Screen) {
        val current = _screen.value
        if (current !is Screen.Splash) backStack.addLast(current)
        _screen.value = target
    }

    fun swap(target: Screen) {
        _screen.value = target
    }

    fun home() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun back() {
        val previous = backStack.removeLastOrNull()
        if (previous == null) home() else _screen.value = previous
    }
}
