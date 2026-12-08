package com.Wagvake1.Gusqet.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.domain.model.RackConfig
import com.Wagvake1.Gusqet.domain.model.RoundOutcome
import com.Wagvake1.Gusqet.domain.model.RoundStats
import com.Wagvake1.Gusqet.domain.repository.LoomRepository
import com.Wagvake1.Gusqet.domain.usecase.BuildBeadQueueUseCase
import com.Wagvake1.Gusqet.domain.usecase.EvaluateWeaveUseCase
import com.Wagvake1.Gusqet.domain.usecase.SimulateDropUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class GameViewModel(
    private val loom: LoomRepository,
    private val simulateDrop: SimulateDropUseCase,
    private val buildQueue: BuildBeadQueueUseCase,
    private val evaluateWeave: EvaluateWeaveUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var dropJob: Job? = null
    private val attempts = HashMap<Int, Int>()

    fun startRound(patternIndex: Int) {
        dropJob?.cancel()
        dropJob = null
        val patterns = loom.patterns()
        val safeIndex = patternIndex.coerceIn(0, patterns.size - 1)
        val pattern = patterns[safeIndex]
        val attempt = (attempts[safeIndex] ?: 0) + 1
        attempts[safeIndex] = attempt
        val seed = safeIndex * 7919 xor (attempt * 104729)
        _state.value = GameUiState(
            patternIndex = safeIndex,
            patternNameRes = pattern.nameRes,
            budget = pattern.budget,
            beadsLeft = pattern.budget,
            beadsUsed = 0,
            cells = List(GameConfig.CELLS) { EMPTY },
            target = pattern.cells,
            racks = RackConfig.START,
            pegRows = pegRowsOf(RackConfig.START),
            reachable = simulateDrop.reachableLanes(RackConfig.START),
            usableSlots = usableSlotsOf(RackConfig.START, List(GameConfig.CELLS) { EMPTY }),
            selectedSlot = GameConfig.LANES / 2,
            slidesLeft = GameConfig.SLIDES_PER_DROP,
            queue = buildQueue(pattern, seed),
            guideEnabled = loom.progress.value.guideEnabled
        )
    }

    fun selectSlot(slot: Int) {
        val current = _state.value
        if (current.falling || current.paused || current.roundOver) return
        _state.value = current.copy(selectedSlot = slot.coerceIn(0, GameConfig.LANES - 1))
    }

    fun slideRack(rack: Int, direction: Int) {
        val current = _state.value
        if (!current.canSlide || !current.racks.canShift(rack, direction)) return
        val racks = current.racks.shifted(rack, direction)
        _state.value = current.copy(
            racks = racks,
            pegRows = pegRowsOf(racks),
            slidesLeft = current.slidesLeft - 1,
            reachable = simulateDrop.reachableLanes(racks),
            usableSlots = usableSlotsOf(racks, current.cells)
        )
    }

    fun toggleFlip() {
        val current = _state.value
        _state.value = current.copy(flipped = !current.flipped)
    }

    fun pause() {
        val current = _state.value
        if (current.roundOver) return
        dropJob?.cancel()
        dropJob = null
        _state.value = current.copy(paused = true, falling = false, fallingColor = EMPTY)
    }

    fun resume() {
        _state.value = _state.value.copy(paused = false)
    }

    fun drop() {
        val current = _state.value
        if (!current.canDrop) return
        val color = current.queue.first()
        val result = simulateDrop(current.selectedSlot, current.racks)
        val landingRow = lowestEmptyRow(current.cells, result.landingLane)
        _state.value = current.copy(
            falling = true,
            fallingColor = color,
            fallingLane = result.path[0],
            fallingStage = 0,
            fallingRow = landingRow,
            lastFlawCell = EMPTY,
            lastThreadedCell = EMPTY
        )
        dropJob = viewModelScope.launch {
            for (stage in 1..GameConfig.RACKS) {
                delay(GameConfig.FALL_STEP_MS)
                _state.value = _state.value.copy(
                    fallingLane = result.path[stage],
                    fallingStage = stage
                )
            }
            delay(GameConfig.FALL_STEP_MS)
            _state.value = _state.value.copy(fallingStage = GameConfig.RACKS + 1)
            delay(GameConfig.SETTLE_MS)
            settle(result.landingLane, landingRow, color)
        }
    }

    private fun settle(lane: Int, row: Int, color: Int) {
        val current = _state.value
        val cells = current.cells.toMutableList()
        val queue = current.queue.drop(1).toMutableList()
        var flaws = current.flaws
        var streak = current.streak
        var beadsLeft = current.beadsLeft - 1
        var flawCell = EMPTY
        var threadedCell = EMPTY
        if (row < 0) {
            flaws += 1
            streak = 0
        } else {
            val index = row * GameConfig.LANES + lane
            cells[index] = color
            threadedCell = index
            if (current.target[index] == color) {
                streak += 1
                if (streak % GameConfig.STREAK_BONUS == 0) {
                    beadsLeft += 1
                    queue.add(buildQueue.spareBead(cells, current.target))
                }
            } else {
                flaws += 1
                streak = 0
                flawCell = index
            }
        }
        val bestStreak = maxOf(current.bestStreak, streak)
        val woven = cells.none { it == EMPTY }
        val outcome = when {
            woven -> RoundOutcome.COMPLETE
            flaws >= GameConfig.FLAW_LIMIT -> RoundOutcome.TORN
            beadsLeft <= 0 || queue.isEmpty() -> RoundOutcome.SPENT
            else -> null
        }
        _state.value = current.copy(
            cells = cells,
            queue = queue,
            beadsLeft = beadsLeft,
            beadsUsed = current.beadsUsed + 1,
            flaws = flaws,
            streak = streak,
            bestStreak = bestStreak,
            slidesLeft = GameConfig.SLIDES_PER_DROP,
            usableSlots = usableSlotsOf(current.racks, cells),
            falling = false,
            fallingColor = EMPTY,
            fallingRow = EMPTY,
            fallingStage = 0,
            lastFlawCell = flawCell,
            lastThreadedCell = threadedCell,
            roundOver = outcome != null
        )
        if (outcome != null) finishRound(outcome, cells, bestStreak)
    }

    private fun finishRound(outcome: RoundOutcome, cells: List<Int>, bestStreak: Int) {
        val current = _state.value
        val accuracy = evaluateWeave.accuracy(cells, current.target)
        val unlocked = loom.recordRound(
            patternIndex = current.patternIndex,
            accuracy = accuracy,
            beadsUsed = current.beadsUsed,
            streak = bestStreak
        )
        dropJob = viewModelScope.launch {
            delay(GameConfig.ROUND_END_MS)
            _events.send(
                GameEvent(
                    RoundStats(
                        patternIndex = current.patternIndex,
                        outcome = outcome,
                        accuracy = accuracy,
                        beadsUsed = current.beadsUsed,
                        bestStreak = bestStreak,
                        unlockedNext = unlocked
                    )
                )
            )
        }
    }

    private fun usableSlotsOf(racks: RackConfig, cells: List<Int>): Set<Int> {
        val slots = HashSet<Int>()
        for (entry in 0 until GameConfig.LANES) {
            val lane = simulateDrop(entry, racks).landingLane
            if (lowestEmptyRow(cells, lane) >= 0) slots.add(entry)
        }
        return slots
    }

    private fun pegRowsOf(racks: RackConfig): List<List<Int>> =
        (0 until GameConfig.RACKS).map { simulateDrop.pegsOf(it, racks) }

    private fun lowestEmptyRow(cells: List<Int>, lane: Int): Int {
        for (row in 0 until GameConfig.ROWS) {
            if (cells[row * GameConfig.LANES + lane] == EMPTY) return row
        }
        return EMPTY
    }

    private companion object {
        const val EMPTY = -1
    }
}
