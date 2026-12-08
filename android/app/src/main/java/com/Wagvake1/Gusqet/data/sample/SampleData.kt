package com.Wagvake1.Gusqet.data.sample

import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.domain.model.LoomPattern

object SampleData {

    val patterns: List<LoomPattern> = listOf(
        LoomPattern(
            index = 0,
            nameRes = R.string.pattern_dawn_lattice,
            budget = 24,
            cells = grid("VRVRV", "VVVVV", "VRVRV", "VVVVV")
        ),
        LoomPattern(
            index = 1,
            nameRes = R.string.pattern_river_chevron,
            budget = 24,
            cells = grid("TVVVT", "VTVTV", "VVTVV", "VTVTV")
        ),
        LoomPattern(
            index = 2,
            nameRes = R.string.pattern_moth_wing,
            budget = 26,
            cells = grid("RVTVR", "RRTRR", "VRTRV", "VVTVV")
        ),
        LoomPattern(
            index = 3,
            nameRes = R.string.pattern_harvest_zigzag,
            budget = 26,
            cells = grid("VRTRV", "RTVTR", "TVRVT", "VRTRV")
        ),
        LoomPattern(
            index = 4,
            nameRes = R.string.pattern_tidal_diamond,
            budget = 28,
            cells = grid("VVTVV", "VTTTV", "TTTTT", "VTTTV")
        ),
        LoomPattern(
            index = 5,
            nameRes = R.string.pattern_night_bloom,
            budget = 30,
            cells = grid("RVRVR", "VRRRV", "RRVRR", "VRRRV")
        )
    )

    private fun grid(vararg rows: String): List<Int> {
        val cells = ArrayList<Int>(GameConfig.CELLS)
        for (row in rows.reversed()) {
            for (mark in row) {
                cells.add(
                    when (mark) {
                        'R' -> 1
                        'T' -> 2
                        else -> 0
                    }
                )
            }
        }
        return cells
    }
}
