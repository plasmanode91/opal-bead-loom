package com.Wagvake1.Gusqet.presentation.game

import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.domain.model.RackConfig
import com.Wagvake1.Gusqet.domain.model.RoundStats

data class GameUiState(
    val patternIndex: Int = 0,
    val patternNameRes: Int = 0,
    val budget: Int = 0,
    val beadsLeft: Int = 0,
    val beadsUsed: Int = 0,
    val cells: List<Int> = emptyList(),
    val target: List<Int> = emptyList(),
    val racks: RackConfig = RackConfig.START,
    val pegRows: List<List<Int>> = emptyList(),
    val reachable: Set<Int> = emptySet(),
    val usableSlots: Set<Int> = emptySet(),
    val selectedSlot: Int = 2,
    val slidesLeft: Int = GameConfig.SLIDES_PER_DROP,
    val flaws: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val queue: List<Int> = emptyList(),
    val falling: Boolean = false,
    val fallingColor: Int = -1,
    val fallingLane: Int = 2,
    val fallingStage: Int = 0,
    val fallingRow: Int = -1,
    val lastFlawCell: Int = -1,
    val lastThreadedCell: Int = -1,
    val guideEnabled: Boolean = true,
    val flipped: Boolean = false,
    val paused: Boolean = false,
    val roundOver: Boolean = false
) {
    val ready: Boolean get() = cells.size == GameConfig.CELLS

    val canDrop: Boolean
        get() = ready && !falling && !paused && !roundOver && beadsLeft > 0 && queue.isNotEmpty()

    val canSlide: Boolean
        get() = ready && !falling && !paused && !roundOver && slidesLeft > 0

    val nextBeads: List<Int> get() = queue.take(3)
}

data class GameEvent(val stats: RoundStats)
