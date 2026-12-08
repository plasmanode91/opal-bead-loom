package com.Wagvake1.Gusqet.domain.repository

import com.Wagvake1.Gusqet.domain.model.LoomPattern
import com.Wagvake1.Gusqet.domain.model.LoomProgress
import kotlinx.coroutines.flow.StateFlow

interface LoomRepository {

    val progress: StateFlow<LoomProgress>

    fun patterns(): List<LoomPattern>

    fun setGuideEnabled(enabled: Boolean)

    fun recordRound(patternIndex: Int, accuracy: Int, beadsUsed: Int, streak: Int): Boolean
}
