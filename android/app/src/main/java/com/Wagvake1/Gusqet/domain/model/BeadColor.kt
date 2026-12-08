package com.Wagvake1.Gusqet.domain.model

enum class BeadColor {
    VIOLET,
    ROSE,
    TEAL;

    companion object {
        fun from(ordinal: Int): BeadColor = entries[ordinal.coerceIn(0, entries.size - 1)]
    }
}
