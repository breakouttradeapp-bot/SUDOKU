package com.sudokukids.ui.screens

import android.app.Activity
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.sudokukids.ads.BannerAdView
import com.sudokukids.data.*
import com.sudokukids.domain.SudokuGenerator
import com.sudokukids.ui.theme.*
import com.sudokukids.utils.SoundManager
import com.sudokukids.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun GameScreen(difficulty: Difficulty, viewModel: GameViewModel, onNavigateHome: () -> Unit) {
    val context = LocalContext.current
    val activity = context as Activity
    val gameState by viewModel.gameState.collectAsState()
    val showWinScreen by viewModel.showWinScreen.collectAsState()
    val showRewardedAdDialog by viewModel.showRewardedAdDialog.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    LaunchedEffect(difficulty) { viewModel.startNewGame(difficulty) }
    DisposableEffect(Unit) { onDispose { viewModel.pauseTimer() } }

    Box(modifier = Modifier.fillMaxSize().background(KidsBgLight)) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            GameTopBar(
                difficulty = difficulty,
                elapsedSeconds = gameState?.elapsedSeconds ?: 0,
                onBack = { SoundManager.playClick(); onNavigateHome() },
                onReset = { SoundManager.playClick(); viewModel.startNewGame(difficulty) }
            )
            Spacer(Modifier.height(12.dp))
            gameState?.let { state ->
                StatsRow(hintsRemaining = state.hintsRemaining, mistakeCount = state.mistakeCount, difficulty = difficulty)
            }
            Spacer(Modifier.height(16.dp))
            gameState?.let { state ->
                SudokuGrid(gameState = state, onCellClick = { r, c -> viewModel.selectCell(r, c) })
            }
            Spacer(Modifier.height(20.dp))
            gameState?.let { state ->
                ActionButtonsRow(
                    hintsRemaining = state.hintsRemaining,
                    onHint = { viewModel.useHint() },
                    onErase = { viewModel.eraseCell() }
                )
            }
            Spacer(Modifier.height(16.dp))
            gameState?.let { state ->
                NumberPad(gridSize = state.gridSize, onNumberClick = { num -> SoundManager.playClick(); viewModel.placeNumber(num) })
            }
            Spacer(Modifier.weight(1f))
            BannerAdView(modifier = Modifier.padding(bottom = 8.dp))
            Spacer(Modifier.height(8.dp))
        }

        // Toast
        toastMessage?.let { msg ->
            LaunchedEffect(msg) { delay(2000); viewModel.clearToast() }
            Box(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 100.dp)
                    .clip(RoundedCornerShape(24.dp)).background(Color(0xFF1A1033).copy(0.85f))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) { Text(msg, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
        }

        // Win screen overlay
        AnimatedVisibility(
            visible = showWinScreen,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut() + scaleOut()
        ) {
            gameState?.let { state ->
                WinScreen(
                    gameState = state,
                    onPlayAgain = { SoundManager.playClick(); viewModel.showPostGameAd(activity) { viewModel.startNewGame(difficulty) } },
                    onGoHome = { SoundManager.playClick(); viewModel.showPostGameAd(activity) { onNavigateHome() } }
                )
            }
        }

        if (showRewardedAdDialog) {
            RewardedAdDialog(
                onWatchAd = { viewModel.watchAdForHint(activity) },
                onDismiss = { viewModel.dismissRewardedAdDialog() }
            )
        }
    }
}

@Composable
private fun GameTopBar(difficulty: Difficulty, elapsedSeconds: Int, onBack: () -> Unit, onReset: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(KidsPurple, Color(0xFF9333EA))))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(40.dp).background(Color.White.copy(0.2f), CircleShape)) {
                Icon(Icons.Default.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${difficulty.emoji} ${difficulty.label}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("⏱ ${elapsedSeconds.toTimeString()}", color = Color.White.copy(0.9f), fontSize = 14.sp)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onReset, modifier = Modifier.size(40.dp).background(Color.White.copy(0.2f), CircleShape)) {
                Icon(Icons.Default.Refresh, "New Game", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun StatsRow(hintsRemaining: Int, mistakeCount: Int, difficulty: Difficulty) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        StatChip("Hints", "💡 $hintsRemaining", KidsYellow)
        StatChip("Mistakes", "❌ $mistakeCount", KidsRed)
        StatChip("Mode", "${difficulty.emoji} ${difficulty.label}", KidsBlue)
    }
}

@Composable
private fun StatChip(label: String, value: String, color: Color) {
    Box(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(color.copy(0.12f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun SudokuGrid(gameState: GameState, onCellClick: (Int, Int) -> Unit) {
    val size = gameState.gridSize
    val (boxRows, boxCols) = SudokuGenerator.getBoxSize(size)
    val gridAlpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) { gridAlpha.animateTo(1f, tween(400)) }

    val cellSize: Dp = when (size) { 4 -> 72.dp; 6 -> 52.dp; else -> 36.dp }

    Box(
        modifier = Modifier.alpha(gridAlpha.value).padding(horizontal = 16.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
            .background(Color.White).padding(8.dp)
    ) {
        Column {
            for (row in 0 until size) {
                Row {
                    for (col in 0 until size) {
                        val sel = gameState.selectedCell
                        val isGiven = gameState.puzzle[row][col] != 0
                        val curVal = gameState.currentGrid[row][col]
                        val isCorrectVal = curVal != 0 && curVal == gameState.solution[row][col]
                        val isWrongVal = curVal != 0 && curVal != gameState.solution[row][col]
                        val isSelected = sel == Pair(row, col)
                        val isHighlighted = !isSelected && sel != null && isHighlightedCell(row, col, sel.first, sel.second, boxRows, boxCols)

                        val cellState = when {
                            isSelected -> CellState.SELECTED
                            isGiven -> CellState.GIVEN
                            isCorrectVal -> CellState.CORRECT
                            isWrongVal -> CellState.WRONG
                            isHighlighted -> CellState.HIGHLIGHTED
                            else -> CellState.NORMAL
                        }

                        SudokuCellView(
                            value = gameState.currentGrid[row][col],
                            cellState = cellState,
                            cellSize = cellSize,
                            isRightBoxBorder = (col + 1) % boxCols == 0 && col < size - 1,
                            isBottomBoxBorder = (row + 1) % boxRows == 0 && row < size - 1,
                            onClick = { onCellClick(row, col) }
                        )
                    }
                }
            }
        }
    }
}

private fun isHighlightedCell(row: Int, col: Int, selRow: Int, selCol: Int, boxRows: Int, boxCols: Int): Boolean {
    if (row == selRow || col == selCol) return true
    return (row / boxRows) == (selRow / boxRows) && (col / boxCols) == (selCol / boxCols)
}

@Composable
private fun SudokuCellView(value: Int, cellState: CellState, cellSize: Dp, isRightBoxBorder: Boolean, isBottomBoxBorder: Boolean, onClick: () -> Unit) {
    val animScale = animateFloatAsState(if (cellState == CellState.SELECTED) 0.95f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "c")
    val bgColor = when (cellState) {
        CellState.SELECTED -> CellSelected
        CellState.HIGHLIGHTED -> CellHighlighted
        CellState.GIVEN -> CellGiven
        CellState.CORRECT -> CellCorrect
        CellState.WRONG -> CellWrong
        CellState.HINTED -> CellHinted
        CellState.NORMAL -> Color.White
    }
    val textColor = when (cellState) {
        CellState.SELECTED -> Color.White
        CellState.GIVEN -> Color(0xFF3D3060)
        CellState.CORRECT -> KidsGreen
        CellState.WRONG -> KidsRed
        CellState.HINTED -> KidsOrange
        else -> KidsPurple
    }

    val rightBorderWidth = if (isRightBoxBorder) 2.dp else 0.5.dp
    val bottomBorderWidth = if (isBottomBoxBorder) 2.dp else 0.5.dp
    val borderColor = if (isRightBoxBorder || isBottomBoxBorder) GridBoxLine else GridLineLight

    Box(
        modifier = Modifier.size(cellSize).scale(animScale.value).background(bgColor)
            .border(0.5.dp, GridLineLight)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (value != 0) {
            Text(
                text = value.toString(),
                fontSize = when (cellSize) { 72.dp -> 28.sp; 52.dp -> 20.sp; else -> 15.sp },
                fontWeight = if (cellState == CellState.GIVEN) FontWeight.ExtraBold else FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
private fun ActionButtonsRow(hintsRemaining: Int, onHint: () -> Unit, onErase: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        ActionButton(
            modifier = Modifier.weight(1f),
            label = "Hint 💡",
            subLabel = if (hintsRemaining > 0) "$hintsRemaining free left" else "Watch Ad",
            gradient = listOf(KidsYellow, Color(0xFFFB923C)),
            onClick = { SoundManager.playClick(); onHint() }
        )
        ActionButton(
            modifier = Modifier.weight(1f),
            label = "Erase ✏️",
            subLabel = "Clear cell",
            gradient = listOf(Color(0xFF94A3B8), Color(0xFF64748B)),
            onClick = { SoundManager.playClick(); onErase() }
        )
    }
}

@Composable
private fun ActionButton(modifier: Modifier = Modifier, label: String, subLabel: String, gradient: List<Color>, onClick: () -> Unit) {
    Box(
        modifier = modifier.height(56.dp).shadow(4.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(gradient))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subLabel, color = Color.White.copy(0.85f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun NumberPad(gridSize: Int, onNumberClick: (Int) -> Unit) {
    val numbers = (1..gridSize).toList()
    val chunked = when (gridSize) { 4 -> listOf(numbers); 6 -> listOf(numbers.take(3), numbers.drop(3)); else -> listOf(numbers.take(5), numbers.drop(5)) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 16.dp)) {
        chunked.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { num -> NumberButton(number = num, onClick = { onNumberClick(num) }) }
            }
        }
    }
}

@Composable
private fun NumberButton(number: Int, onClick: () -> Unit) {
    val buttonGradients = listOf(
        listOf(Color(0xFF7C3AED), Color(0xFF9333EA)), listOf(Color(0xFF0EA5E9), Color(0xFF0284C7)),
        listOf(Color(0xFF22C55E), Color(0xFF16A34A)), listOf(Color(0xFFF97316), Color(0xFFEA580C)),
        listOf(Color(0xFFEC4899), Color(0xFFDB2777)), listOf(Color(0xFFF59E0B), Color(0xFFD97706)),
        listOf(Color(0xFF6366F1), Color(0xFF4F46E5)), listOf(Color(0xFF14B8A6), Color(0xFF0D9488)),
        listOf(Color(0xFFEF4444), Color(0xFFDC2626))
    )
    val gradient = buttonGradients[(number - 1) % buttonGradients.size]
    Box(
        modifier = Modifier.size(56.dp).shadow(4.dp, RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(gradient))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) { Text(number.toString(), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold) }
}

@Composable
private fun RewardedAdDialog(onWatchAd: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White).padding(24.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("💡", fontSize = 48.sp)
                Spacer(Modifier.height(12.dp))
                Text("Need a Hint?", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = KidsPurple)
                Spacer(Modifier.height(8.dp))
                Text("You've used all free hints!\nWatch a short video to get one more.", textAlign = TextAlign.Center, color = Color(0xFF6B5E8E), fontSize = 14.sp)
                Spacer(Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Cancel") }
                    Button(onClick = onWatchAd, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = KidsPurple)) {
                        Text("Watch Ad 🎬", color = Color.White)
                    }
                }
            }
        }
    }
}
