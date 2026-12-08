package com.Wagvake1.Gusqet.data.repository

import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.data.local.LoomPreferences
import com.Wagvake1.Gusqet.data.sample.SampleData
import com.Wagvake1.Gusqet.domain.model.LoomPattern
import com.Wagvake1.Gusqet.domain.model.LoomProgress
import com.Wagvake1.Gusqet.domain.repository.LoomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LoomRepositoryImpl(private val store: LoomPreferences) : LoomRepository {

    private val _progress = MutableStateFlow(readProgress())
    override val progress: StateFlow<LoomProgress> = _progress.asStateFlow()

    override fun patterns(): List<LoomPattern> = SampleData.patterns

    override fun setGuideEnabled(enabled: Boolean) {
        store.saveGuideEnabled(enabled)
        _progress.value = _progress.value.copy(guideEnabled = enabled)
    }

    override fun recordRound(
        patternIndex: Int,
        accuracy: Int,
        beadsUsed: Int,
        streak: Int
    ): Boolean {
        val current = _progress.value
        val best = current.bestAccuracy.toMutableList()
        if (accuracy > best[patternIndex]) {
            best[patternIndex] = accuracy
            store.saveBestAccuracy(patternIndex, accuracy)
        }
        var unlocked = current.unlockedCount
        var opened = false
        if (accuracy >= GameConfig.UNLOCK_ACCURACY &&
            patternIndex + 1 >= unlocked &&
            unlocked < GameConfig.PATTERN_COUNT
        ) {
            unlocked += 1
            opened = true
            store.saveUnlockedCount(unlocked)
        }
        val beads = current.beadsWoven + beadsUsed
        store.saveBeadsWoven(beads)
        val bestStreak = maxOf(current.bestStreak, streak)
        if (bestStreak != current.bestStreak) store.saveBestStreak(bestStreak)
        _progress.value = LoomProgress(
            bestAccuracy = best,
            unlockedCount = unlocked,
            guideEnabled = current.guideEnabled,
            beadsWoven = beads,
            bestStreak = bestStreak
        )
        return opened
    }

    private fun readProgress(): LoomProgress = LoomProgress(
        bestAccuracy = store.bestAccuracy(),
        unlockedCount = store.unlockedCount(),
        guideEnabled = store.guideEnabled(),
        beadsWoven = store.beadsWoven(),
        bestStreak = store.bestStreak()
    )
}
