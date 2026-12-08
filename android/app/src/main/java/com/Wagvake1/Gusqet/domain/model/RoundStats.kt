package com.Wagvake1.Gusqet.domain.model

data class RoundStats(
    val patternIndex: Int,
    val outcome: RoundOutcome,
    val accuracy: Int,
    val beadsUsed: Int,
    val bestStreak: Int,
    val unlockedNext: Boolean
)
