package com.Wagvake1.Gusqet.presentation.menu

data class MenuUiState(
    val bestAccuracy: Int = 0,
    val patternsCompleted: Int = 0,
    val patternCount: Int = 0,
    val unlockedIndex: Int = 0,
    val guideEnabled: Boolean = true,
    val beadsWoven: Int = 0
)
