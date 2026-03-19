package com.sudokukids.domain

import com.sudokukids.data.Difficulty
import kotlin.random.Random

/**
 * Generates valid Sudoku puzzles using a backtracking algorithm.
 * Supports 4x4, 6x6, and 9x9 grid sizes.
 *
 * Algorithm:
 * 1. Create an empty grid
 * 2. Fill diagonal sub-grids (they are independent of each other)
 * 3. Fill remaining cells using backtracking
 * 4. Remove cells based on difficulty to create the puzzle
 */
object SudokuGenerator {

    /**
     * Generate a complete valid sudoku solution grid
     */
    fun generateSolution(size: Int): Array<IntArray> {
        val grid = Array(size) { IntArray(size) { 0 } }
        fillGrid(grid, size)
        return grid
    }

    /**
     * Generate a puzzle from a solution by removing cells
     * @param solution The complete solved grid
     * @param difficulty Determines how many cells to remove
     * @param size Grid size (4, 6, or 9)
     * @return Puzzle grid with 0 for empty cells
     */
    fun generatePuzzle(solution: Array<IntArray>, difficulty: Difficulty, size: Int): Array<IntArray> {
        val puzzle = solution.map { it.clone() }.toTypedArray()
        val cellsToRemove = getCellsToRemove(difficulty, size)
        var removed = 0
        val positions = (0 until size * size).shuffled().toMutableList()

        for (pos in positions) {
            if (removed >= cellsToRemove) break
            val row = pos / size
            val col = pos % size
            val backup = puzzle[row][col]
            puzzle[row][col] = 0

            // Verify puzzle still has a unique solution
            if (hasUniqueSolution(puzzle, size)) {
                removed++
            } else {
                puzzle[row][col] = backup // Restore if multiple solutions
            }
        }
        return puzzle
    }

    /**
     * Fill the grid using recursive backtracking
     */
    private fun fillGrid(grid: Array<IntArray>, size: Int): Boolean {
        for (row in 0 until size) {
            for (col in 0 until size) {
                if (grid[row][col] == 0) {
                    val numbers = (1..size).shuffled()
                    for (num in numbers) {
                        if (isValid(grid, row, col, num, size)) {
                            grid[row][col] = num
                            if (fillGrid(grid, size)) return true
                            grid[row][col] = 0
                        }
                    }
                    return false
                }
            }
        }
        return true
    }

    /**
     * Check if placing num at (row, col) is valid
     */
    fun isValid(grid: Array<IntArray>, row: Int, col: Int, num: Int, size: Int): Boolean {
        // Check row
        for (c in 0 until size) {
            if (grid[row][c] == num) return false
        }
        // Check column
        for (r in 0 until size) {
            if (grid[r][col] == num) return false
        }
        // Check sub-grid
        val (boxRows, boxCols) = getBoxSize(size)
        val boxRowStart = (row / boxRows) * boxRows
        val boxColStart = (col / boxCols) * boxCols
        for (r in boxRowStart until boxRowStart + boxRows) {
            for (c in boxColStart until boxColStart + boxCols) {
                if (grid[r][c] == num) return false
            }
        }
        return true
    }

    /**
     * Check if a puzzle has exactly one solution using backtracking counter
     */
    private fun hasUniqueSolution(puzzle: Array<IntArray>, size: Int): Boolean {
        val copy = puzzle.map { it.clone() }.toTypedArray()
        var count = 0
        countSolutions(copy, size) { count++ }
        return count == 1
    }

    private fun countSolutions(grid: Array<IntArray>, size: Int, onSolution: () -> Unit) {
        for (row in 0 until size) {
            for (col in 0 until size) {
                if (grid[row][col] == 0) {
                    for (num in 1..size) {
                        if (isValid(grid, row, col, num, size)) {
                            grid[row][col] = num
                            countSolutions(grid, size, onSolution)
                            grid[row][col] = 0
                        }
                    }
                    return
                }
            }
        }
        onSolution()
    }

    /**
     * Validate entire board state
     */
    fun validateBoard(
        grid: Array<IntArray>,
        solution: Array<IntArray>,
        size: Int
    ): Array<BooleanArray> {
        val result = Array(size) { BooleanArray(size) { true } }
        for (row in 0 until size) {
            for (col in 0 until size) {
                if (grid[row][col] != 0 && grid[row][col] != solution[row][col]) {
                    result[row][col] = false
                }
            }
        }
        return result
    }

    /**
     * Check if puzzle is completely solved
     */
    fun isPuzzleSolved(grid: Array<IntArray>, solution: Array<IntArray>, size: Int): Boolean {
        for (row in 0 until size) {
            for (col in 0 until size) {
                if (grid[row][col] != solution[row][col]) return false
            }
        }
        return true
    }

    /**
     * Get sub-grid box dimensions for different grid sizes
     * 4x4 → 2x2 boxes
     * 6x6 → 2x3 boxes
     * 9x9 → 3x3 boxes
     */
    fun getBoxSize(size: Int): Pair<Int, Int> = when (size) {
        4 -> Pair(2, 2)
        6 -> Pair(2, 3)
        9 -> Pair(3, 3)
        else -> Pair(3, 3)
    }

    private fun getCellsToRemove(difficulty: Difficulty, size: Int): Int {
        val totalCells = size * size
        return when (difficulty) {
            Difficulty.EASY -> (totalCells * 0.40).toInt()   // 40% empty
            Difficulty.MEDIUM -> (totalCells * 0.55).toInt() // 55% empty
            Difficulty.HARD -> (totalCells * 0.65).toInt()   // 65% empty
        }
    }
}
