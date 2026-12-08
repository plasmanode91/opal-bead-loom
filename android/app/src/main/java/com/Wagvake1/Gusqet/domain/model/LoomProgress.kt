package com.Wagvake1.Gusqet.domain.model

data class LoomProgress(
    val bestAccuracy: List<Int>,
    val unlockedCount: Int,
    val guideEnabled: Boolean,
    val beadsWoven: Int,
    val bestStreak: Int
) {
    val patternsCompleted: Int get() = bestAccuracy.count { it > 0 }
    val topAccuracy: Int get() = bestAccuracy.maxOrNull() ?: 0
}
