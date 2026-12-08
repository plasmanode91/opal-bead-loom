package com.Wagvake1.Gusqet.domain.usecase

class EvaluateWeaveUseCase {

    fun correctCells(cells: List<Int>, target: List<Int>): Int {
        var correct = 0
        for (i in target.indices) {
            if (cells[i] >= 0 && cells[i] == target[i]) correct += 1
        }
        return correct
    }

    fun accuracy(cells: List<Int>, target: List<Int>): Int {
        if (target.isEmpty()) return 0
        return (correctCells(cells, target) * 100) / target.size
    }
}
