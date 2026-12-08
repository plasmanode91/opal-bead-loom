package com.Wagvake1.Gusqet.presentation.patterns

data class PatternCard(
    val index: Int,
    val nameRes: Int,
    val budget: Int,
    val bestAccuracy: Int,
    val unlocked: Boolean,
    val cells: List<Int>
)

data class PatternsUiState(
    val cards: List<PatternCard> = emptyList(),
    val anyUnlockedBeaten: Boolean = false
)
