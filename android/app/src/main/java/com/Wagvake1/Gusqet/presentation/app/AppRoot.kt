package com.Wagvake1.Gusqet.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wagvake1.Gusqet.core.di.ServiceLocator
import com.Wagvake1.Gusqet.core.navigation.Screen
import com.Wagvake1.Gusqet.core.theme.BgBase
import com.Wagvake1.Gusqet.presentation.game.GameScreen
import com.Wagvake1.Gusqet.presentation.gameover.GameOverScreen
import com.Wagvake1.Gusqet.presentation.menu.MenuScreen
import com.Wagvake1.Gusqet.presentation.patterns.PatternsScreen
import com.Wagvake1.Gusqet.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()

    BackHandler(enabled = screen !is Screen.Splash && screen !is Screen.Menu) {
        appViewModel.back()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgBase)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (targetState is Screen.Game) {
                    (slideInVertically(tween(280)) { height -> height / 6 } + fadeIn(tween(280)))
                        .togetherWith(fadeOut(tween(200)))
                } else {
                    fadeIn(tween(320)).togetherWith(fadeOut(tween(240)))
                }
            },
            label = "root"
        ) { target ->
            when (target) {
                is Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.swap(Screen.Menu) }
                )

                is Screen.Menu -> MenuScreen(
                    onPlay = { index -> appViewModel.navigate(Screen.Game(index)) },
                    onPatterns = { appViewModel.navigate(Screen.Patterns) }
                )

                is Screen.Patterns -> PatternsScreen(
                    onStart = { index -> appViewModel.navigate(Screen.Game(index)) },
                    onBack = { appViewModel.back() }
                )

                is Screen.Game -> GameScreen(
                    patternIndex = target.patternIndex,
                    onFinished = { stats ->
                        appViewModel.swap(
                            Screen.GameOver(
                                patternIndex = stats.patternIndex,
                                outcome = stats.outcome,
                                accuracy = stats.accuracy,
                                beadsUsed = stats.beadsUsed,
                                bestStreak = stats.bestStreak,
                                unlockedNext = stats.unlockedNext
                            )
                        )
                    },
                    onMenu = { appViewModel.home() }
                )

                is Screen.GameOver -> GameOverScreen(
                    result = target,
                    onPlayAgain = { appViewModel.swap(Screen.Game(target.patternIndex)) },
                    onMenu = { appViewModel.home() }
                )
            }
        }
    }
}
