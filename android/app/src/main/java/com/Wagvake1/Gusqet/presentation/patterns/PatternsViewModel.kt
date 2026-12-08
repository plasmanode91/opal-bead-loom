package com.Wagvake1.Gusqet.presentation.patterns

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Wagvake1.Gusqet.domain.model.LoomProgress
import com.Wagvake1.Gusqet.domain.repository.LoomRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class PatternsViewModel(private val loom: LoomRepository) : ViewModel() {

    val state: StateFlow<PatternsUiState> = loom.progress
        .map { toUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = toUiState(loom.progress.value)
        )

    private fun toUiState(progress: LoomProgress): PatternsUiState {
        val cards = loom.patterns().map { pattern ->
            PatternCard(
                index = pattern.index,
                nameRes = pattern.nameRes,
                budget = pattern.budget,
                bestAccuracy = progress.bestAccuracy.getOrElse(pattern.index) { 0 },
                unlocked = pattern.index < progress.unlockedCount,
                cells = pattern.cells
            )
        }
        return PatternsUiState(
            cards = cards,
            anyUnlockedBeaten = cards.any { it.unlocked && it.bestAccuracy > 0 }
        )
    }
}
