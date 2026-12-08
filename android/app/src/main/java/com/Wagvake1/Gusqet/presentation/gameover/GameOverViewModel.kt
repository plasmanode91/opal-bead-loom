package com.Wagvake1.Gusqet.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Wagvake1.Gusqet.domain.repository.LoomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class GameOverUiState(
    val patternNameRes: Int = 0,
    val nextPatternNameRes: Int = 0,
    val bestAccuracy: Int = 0,
    val beadsWoven: Int = 0
)

class GameOverViewModel(private val loom: LoomRepository) : ViewModel() {

    private val patternIndex = MutableStateFlow(0)

    val state: StateFlow<GameOverUiState> =
        combine(patternIndex, loom.progress) { index, progress ->
            val patterns = loom.patterns()
            val current = patterns.getOrNull(index)
            val next = patterns.getOrNull(index + 1)
            GameOverUiState(
                patternNameRes = current?.nameRes ?: 0,
                nextPatternNameRes = if (next != null && index + 1 < progress.unlockedCount) {
                    next.nameRes
                } else {
                    0
                },
                bestAccuracy = progress.bestAccuracy.getOrElse(index) { 0 },
                beadsWoven = progress.beadsWoven
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GameOverUiState()
        )

    fun bind(index: Int) {
        patternIndex.value = index
    }
}
