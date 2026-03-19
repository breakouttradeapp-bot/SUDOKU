package com.sudokukids.viewmodel

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sudokukids.ads.AdManager
import com.sudokukids.data.Difficulty
import com.sudokukids.data.GameState
import com.sudokukids.data.SettingsRepository
import com.sudokukids.data.UserSettings
import com.sudokukids.data.calculateScore
import com.sudokukids.domain.SudokuGenerator
import com.sudokukids.utils.SoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)

    private val _gameState = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _gameState.asStateFlow()

    private val _settings = MutableStateFlow(UserSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private val _showWinScreen = MutableStateFlow(false)
    val showWinScreen: StateFlow<Boolean> = _showWinScreen.asStateFlow()

    private val _showRewardedAdDialog = MutableStateFlow(false)
    val showRewardedAdDialog: StateFlow<Boolean> = _showRewardedAdDialog.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { _settings.value = it }
        }
    }

    fun startNewGame(difficulty: Difficulty) {
        timerJob?.cancel()

        val size = difficulty.gridSize
        val solution = SudokuGenerator.generateSolution(size)
        val puzzle = SudokuGenerator.generatePuzzle(solution, difficulty, size)
        val currentGrid = puzzle.map { it.clone() }.toTypedArray()

        _gameState.value = GameState(
            difficulty = difficulty,
            gridSize = size,
            puzzle = puzzle,
            solution = solution,
            currentGrid = currentGrid,
            hintsRemaining = 3,
            elapsedSeconds = 0,
            isCompleted = false,
            score = 0,
            mistakeCount = 0
        )
        _showWinScreen.value = false
        startTimer()
    }

    fun selectCell(row: Int, col: Int) {
        val state = _gameState.value ?: return
        SoundManager.playClick()
        _gameState.value = state.copy(selectedCell = Pair(row, col))
    }

    fun placeNumber(number: Int) {
        val state = _gameState.value ?: return
        val (row, col) = state.selectedCell ?: return

        if (state.puzzle[row][col] != 0) return

        val newGrid = state.currentGrid.map { it.clone() }.toTypedArray()
        newGrid[row][col] = number

        val isCorrect = state.solution[row][col] == number
        val newMistakes =
            if (!isCorrect && number != 0) state.mistakeCount + 1 else state.mistakeCount

        if (isCorrect) SoundManager.playCorrect()
        else if (number != 0) SoundManager.playWrong()

        val newState = state.copy(currentGrid = newGrid, mistakeCount = newMistakes)
        _gameState.value = newState

        if (SudokuGenerator.isPuzzleSolved(newGrid, state.solution, state.gridSize)) {
            onPuzzleComplete(newState)
        }
    }

    fun eraseCell() {
        val state = _gameState.value ?: return
        val (row, col) = state.selectedCell ?: return
        if (state.puzzle[row][col] != 0) return
        placeNumber(0)
    }

    fun useHint() {
        val state = _gameState.value ?: return
        val (row, col) = state.selectedCell ?: return

        if (state.puzzle[row][col] != 0) {
            showToast("This cell is already given! 😊")
            return
        }

        if (state.currentGrid[row][col] == state.solution[row][col]) {
            showToast("Already correct! ✅")
            return
        }

        if (state.hintsRemaining > 0) {
            revealHint(state, row, col)
        } else {
            _showRewardedAdDialog.value = true
        }
    }

    private fun revealHint(state: GameState, row: Int, col: Int) {
        val newGrid = state.currentGrid.map { it.clone() }.toTypedArray()
        newGrid[row][col] = state.solution[row][col]

        _gameState.value = state.copy(
            currentGrid = newGrid,
            hintsRemaining = state.hintsRemaining - 1
        )
        SoundManager.playHint()

        if (SudokuGenerator.isPuzzleSolved(newGrid, state.solution, state.gridSize)) {
            onPuzzleComplete(_gameState.value!!)
        }
    }

    fun watchAdForHint(activity: Activity) {
        _showRewardedAdDialog.value = false
        AdManager.showRewardedAdForHint(
            activity,
            onRewarded = {
                val state = _gameState.value ?: return@showRewardedAdForHint
                val (row, col) = state.selectedCell ?: return@showRewardedAdForHint
                _gameState.value = state.copy(hintsRemaining = 1)
                revealHint(_gameState.value!!, row, col)
                showToast("🎉 Hint unlocked!")
            },
            onNotAvailable = {
                showToast("Ad not available!")
            }
        )
    }

    private fun onPuzzleComplete(state: GameState) {
        timerJob?.cancel()
        SoundManager.playWin()

        val score = calculateScore(
            state.difficulty,
            state.elapsedSeconds,
            state.mistakeCount,
            3 - state.hintsRemaining
        )

        _gameState.value = state.copy(isCompleted = true, score = score)
        _showWinScreen.value = true
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val state = _gameState.value ?: break
                if (!state.isCompleted) {
                    _gameState.value = state.copy(elapsedSeconds = state.elapsedSeconds + 1)
                }
            }
        }
    }

    fun toggleSound() {
        val newValue = !_settings.value.soundEnabled
        SoundManager.soundEnabled = newValue
    }

    fun toggleMusic() {
        val newValue = !_settings.value.musicEnabled

        // ✅ FIX: only call SoundManager
        SoundManager.musicEnabled = newValue

        if (newValue) SoundManager.resumeMusic()
        else SoundManager.stopMusic()
    }

    private fun showToast(message: String) {
        _toastMessage.value = message
    }
    // ─── FIXED MISSING FUNCTIONS ─────────────────────────────

// Needed by UI
fun pauseTimer() {
    timerJob?.cancel()
}

fun clearToast() {
    _toastMessage.value = null
}

fun dismissRewardedAdDialog() {
    _showRewardedAdDialog.value = false
}

// Stub for ad (kept simple)
fun showPostGameAd(activity: Activity, onComplete: () -> Unit) {
    onComplete() // skip ads for now
}

// Dark mode toggle (simple)
fun toggleDarkMode() {
    viewModelScope.launch {
        settingsRepository.setDarkMode(!_settings.value.darkMode)
    }
}

// Needed by SudokuGrid
fun getCellDisplayState(row: Int, col: Int): com.sudokukids.data.CellState {
    val state = _gameState.value ?: return com.sudokukids.data.CellState.NORMAL

    val isSelected = state.selectedCell == Pair(row, col)
    val isGiven = state.puzzle[row][col] != 0
    val value = state.currentGrid[row][col]

    return when {
        isSelected -> com.sudokukids.data.CellState.SELECTED
        isGiven -> com.sudokukids.data.CellState.GIVEN
        value != 0 && value == state.solution[row][col] -> com.sudokukids.data.CellState.CORRECT
        value != 0 && value != state.solution[row][col] -> com.sudokukids.data.CellState.WRONG
        else -> com.sudokukids.data.CellState.NORMAL
    }
}
}
