package com.Wagvake1.Gusqet.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Wagvake1.Gusqet.domain.repository.LoomRepository
import com.Wagvake1.Gusqet.domain.usecase.BuildBeadQueueUseCase
import com.Wagvake1.Gusqet.domain.usecase.EvaluateWeaveUseCase
import com.Wagvake1.Gusqet.domain.usecase.SimulateDropUseCase
import com.Wagvake1.Gusqet.presentation.app.AppViewModel
import com.Wagvake1.Gusqet.presentation.game.GameViewModel
import com.Wagvake1.Gusqet.presentation.gameover.GameOverViewModel
import com.Wagvake1.Gusqet.presentation.menu.MenuViewModel
import com.Wagvake1.Gusqet.presentation.patterns.PatternsViewModel
import com.Wagvake1.Gusqet.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val loom: LoomRepository,
    private val simulateDrop: SimulateDropUseCase,
    private val buildQueue: BuildBeadQueueUseCase,
    private val evaluateWeave: EvaluateWeaveUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel() as T
        modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel() as T
        modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(loom) as T
        modelClass.isAssignableFrom(PatternsViewModel::class.java) -> PatternsViewModel(loom) as T
        modelClass.isAssignableFrom(GameViewModel::class.java) ->
            GameViewModel(loom, simulateDrop, buildQueue, evaluateWeave) as T
        modelClass.isAssignableFrom(GameOverViewModel::class.java) -> GameOverViewModel(loom) as T
        else -> throw IllegalArgumentException(modelClass.name)
    }
}
