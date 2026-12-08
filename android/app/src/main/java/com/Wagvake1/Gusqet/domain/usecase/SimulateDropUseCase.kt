package com.Wagvake1.Gusqet.domain.usecase

import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.domain.model.DropResult
import com.Wagvake1.Gusqet.domain.model.RackConfig

class SimulateDropUseCase {

    fun pegsOf(rack: Int, config: RackConfig): List<Int> {
        val base = GameConfig.BASE_PEGS[rack]
        val raw = config.shifts[rack]
        val low = base.min()
        val high = base.max()
        val shift = raw.coerceIn(-low, GameConfig.LANES - 1 - high)
        return base.map { it + shift }.sorted()
    }

    fun deflection(rack: Int, config: RackConfig, lane: Int): Int {
        val pegs = pegsOf(rack, config)
        val index = pegs.indexOf(lane)
        if (index < 0) return 0
        return if (index % 2 == 0) -1 else 1
    }

    operator fun invoke(entry: Int, config: RackConfig): DropResult {
        val path = ArrayList<Int>(GameConfig.RACKS + 1)
        var lane = entry.coerceIn(0, GameConfig.LANES - 1)
        path.add(lane)
        for (rack in 0 until GameConfig.RACKS) {
            val direction = deflection(rack, config, lane)
            if (direction != 0) {
                var next = lane + direction
                if (next < 0 || next > GameConfig.LANES - 1) next = lane - direction
                lane = next.coerceIn(0, GameConfig.LANES - 1)
            }
            path.add(lane)
        }
        return DropResult(path = path, landingLane = lane)
    }

    fun reachableLanes(config: RackConfig): Set<Int> {
        val lanes = HashSet<Int>()
        for (entry in 0 until GameConfig.LANES) {
            lanes.add(invoke(entry, config).landingLane)
        }
        return lanes
    }
}
