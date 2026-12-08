package com.Wagvake1.Gusqet.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L
    const val LANES = 5
    const val ROWS = 4
    const val RACKS = 3
    const val CELLS = LANES * ROWS
    const val FLAW_LIMIT = 3
    const val SLIDES_PER_DROP = 2
    const val STREAK_BONUS = 3
    const val FALL_STEP_MS = 240L
    const val SETTLE_MS = 200L
    const val ROUND_END_MS = 450L
    const val UNLOCK_ACCURACY = 80
    const val PATTERN_COUNT = 6
    val BASE_PEGS = listOf(listOf(1, 3), listOf(2), listOf(1, 3))
}
