package com.sudokukids.data

/**
 * Game difficulty levels
 */
enum class Difficulty(val label: String, val gridSize: Int, val emoji: String) {
    EASY("Easy", 4, "😊"),
    MEDIUM("Medium", 6, "🤔"),
    HARD("Hard", 9, "🔥")
}

/**
 * Represents a single cell in the Sudoku grid
 */
data class SudokuCell(
    val row: Int,
    val col: Int,
    val value: Int = 0,
    val isGiven: Boolean = false,    // Pre-filled by puzzle (cannot be changed)
    val isCorrect: Boolean = true,   // Whether user input is correct
    val isHighlighted: Boolean = false, // Same row/col/box highlight
    val isSelected: Boolean = false,
    val isHinted: Boolean = false    // Cell revealed by hint
)

/**
 * Complete game state
 */
data class GameState(
    val difficulty: Difficulty,
    val gridSize: Int,
    val puzzle: Array<IntArray>,
    val solution: Array<IntArray>,
    val currentGrid: Array<IntArray>,
    val selectedCell: Pair<Int, Int>? = null,
    val hintsRemaining: Int = 3,
    val elapsedSeconds: Int = 0,
    val isCompleted: Boolean = false,
    val score: Int = 0,
    val mistakeCount: Int = 0
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GameState) return false
        return difficulty == other.difficulty &&
                gridSize == other.gridSize &&
                isCompleted == other.isCompleted &&
                selectedCell == other.selectedCell &&
                elapsedSeconds == other.elapsedSeconds
    }

    override fun hashCode(): Int {
        return difficulty.hashCode() + gridSize + elapsedSeconds
    }
}

/**
 * User settings stored in DataStore
 */
data class UserSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val darkMode: Boolean = false,
    val gamesCompleted: Int = 0,
    val bestTimeEasy: Int = Int.MAX_VALUE,
    val bestTimeMedium: Int = Int.MAX_VALUE,
    val bestTimeHard: Int = Int.MAX_VALUE,
    val totalScore: Int = 0
)

/**
 * Cell state for UI rendering
 */
enum class CellState {
    NORMAL,
    SELECTED,
    HIGHLIGHTED,  // Same row, col, or box as selected
    GIVEN,        // Pre-filled cell
    CORRECT,      // User input verified correct
    WRONG,        // User input is wrong
    HINTED        // Revealed by hint system
}

/**
 * Format seconds to mm:ss display string
 */
fun Int.toTimeString(): String {
    val minutes = this / 60
    val seconds = this % 60
    return "%02d:%02d".format(minutes, seconds)
}

/**
 * Calculate score based on difficulty, time, and mistakes
 */
fun calculateScore(difficulty: Difficulty, timeSeconds: Int, mistakes: Int, hints: Int): Int {
    val baseScore = when (difficulty) {
        Difficulty.EASY -> 100
        Difficulty.MEDIUM -> 250
        Difficulty.HARD -> 500
    }
    val timeBonus = maxOf(0, 300 - timeSeconds)
    val mistakePenalty = mistakes * 10
    val hintPenalty = hints * 15
    return maxOf(0, baseScore + timeBonus - mistakePenalty - hintPenalty)
}
