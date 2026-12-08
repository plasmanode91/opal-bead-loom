package com.Wagvake1.Gusqet.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Wagvake1.Gusqet.domain.model.LoomProgress
import com.Wagvake1.Gusqet.domain.repository.LoomRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(private val loom: LoomRepository) : ViewModel() {

    val state: StateFlow<MenuUiState> = loom.progress
        .map { toUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = toUiState(loom.progress.value)
        )

    fun toggleGuide() {
        loom.setGuideEnabled(!loom.progress.value.guideEnabled)
    }

    private fun toUiState(progress: LoomProgress) = MenuUiState(
        bestAccuracy = progress.topAccuracy,
        patternsCompleted = progress.patternsCompleted,
        patternCount = loom.patterns().size,
        unlockedIndex = (progress.unlockedCount - 1).coerceAtLeast(0),
        guideEnabled = progress.guideEnabled,
        beadsWoven = progress.beadsWoven
    )
}
