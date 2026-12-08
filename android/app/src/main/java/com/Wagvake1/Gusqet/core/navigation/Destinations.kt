package com.Wagvake1.Gusqet.core.navigation

import com.Wagvake1.Gusqet.domain.model.RoundOutcome

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data object Patterns : Screen

    data class Game(val patternIndex: Int) : Screen

    data class GameOver(
        val patternIndex: Int,
        val outcome: RoundOutcome,
        val accuracy: Int,
        val beadsUsed: Int,
        val bestStreak: Int,
        val unlockedNext: Boolean
    ) : Screen
}
