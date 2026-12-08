package com.Wagvake1.Gusqet.domain.model

data class RackConfig(val shifts: List<Int>) {

    fun shifted(rack: Int, direction: Int): RackConfig {
        val next = shifts.toMutableList()
        next[rack] = (shifts[rack] + direction).coerceIn(-MAX_SHIFT, MAX_SHIFT)
        return RackConfig(next)
    }

    fun canShift(rack: Int, direction: Int): Boolean {
        val next = shifts[rack] + direction
        return next >= -MAX_SHIFT && next <= MAX_SHIFT
    }

    companion object {
        const val MAX_SHIFT = 1
        val START = RackConfig(listOf(0, 0, 0))
    }
}
