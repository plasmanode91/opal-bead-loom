package com.Wagvake1.Gusqet.domain.usecase

import com.Wagvake1.Gusqet.domain.model.BeadColor
import com.Wagvake1.Gusqet.domain.model.LoomPattern
import kotlin.random.Random

class BuildBeadQueueUseCase {

    operator fun invoke(pattern: LoomPattern, seed: Int): List<Int> {
        val counts = IntArray(BeadColor.entries.size)
        pattern.cells.forEach { counts[it] = counts[it] + 1 }
        val order = counts.indices.sortedByDescending { counts[it] }
        val spareCount = (pattern.budget - pattern.cells.size).coerceAtLeast(0)
        val spares = ArrayList<Int>(spareCount)
        for (i in 0 until spareCount) spares.add(order[i % order.size])
        val exact = pattern.cells + spares
        var attempt = 0
        while (attempt < MAX_SHUFFLES) {
            val shuffled = exact.shuffled(Random(seed + attempt))
            if (shuffled.take(OPENING_WINDOW).distinct().size > 1) return shuffled
            attempt += 1
        }
        return exact
    }

    fun spareBead(cells: List<Int>, target: List<Int>): Int {
        for (i in target.indices) {
            if (cells[i] < 0) return target[i]
        }
        return target.firstOrNull() ?: 0
    }

    private companion object {
        const val MAX_SHUFFLES = 20
        const val OPENING_WINDOW = 4
    }
}
