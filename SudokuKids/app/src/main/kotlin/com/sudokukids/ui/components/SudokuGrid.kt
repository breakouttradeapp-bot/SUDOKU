package com.sudokukids.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudokukids.data.CellState
import com.sudokukids.data.GameState
import com.sudokukids.domain.SudokuGenerator
import com.sudokukids.ui.theme.*
import com.sudokukids.viewmodel.GameViewModel

/**
 * Main Sudoku grid composable.
 * Renders the full grid with proper box borders, cell highlighting, and animations.
 */
@Composable
fun SudokuGrid(
    gameState: GameState,
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val size = gameState.gridSize
    val (boxRows, boxCols) = SudokuGenerator.getBoxSize(size)

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val gridWidth = maxWidth - 32.dp
        val cellSize = gridWidth / size

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            for (row in 0 until size) {
                Row {
                    for (col in 0 until size) {
                        val cellState = viewModel.getCellDisplayState(row, col)
                        val value = gameState.currentGrid[row][col]

                        // Determine border thickness for box separators
                        val borderTop = if (row % boxRows == 0) 2.dp else 0.5.dp
                        val borderLeft = if (col % boxCols == 0) 2.dp else 0.5.dp
                        val borderBottom = if (row == size - 1) 2.dp else 0.dp
                        val borderRight = if (col == size - 1) 2.dp else 0.dp

                        SudokuCell(
                            value = value,
                            cellState = cellState,
                            cellSize = cellSize,
                            fontSize = when (size) {
                                4 -> 26.sp
                                6 -> 20.sp
                                else -> 16.sp
                            },
                            borderTop = borderTop,
                            borderLeft = borderLeft,
                            borderBottom = borderBottom,
                            borderRight = borderRight,
                            onClick = { viewModel.selectCell(row, col) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SudokuCell(
    value: Int,
    cellState: CellState,
    cellSize: Dp,
    fontSize: androidx.compose.ui.unit.TextUnit,
    borderTop: Dp,
    borderLeft: Dp,
    borderBottom: Dp,
    borderRight: Dp,
    onClick: () -> Unit
) {
    // Animate cell background color
    val bgColor by animateColorAsState(
        targetValue = when (cellState) {
            CellState.SELECTED -> CellSelected
            CellState.HIGHLIGHTED -> CellHighlighted
            CellState.GIVEN -> CellGiven
            CellState.CORRECT -> CellCorrect
            CellState.WRONG -> CellWrong
            CellState.HINTED -> CellHinted
            CellState.NORMAL -> Color.White
        },
        animationSpec = tween(200),
        label = "cell_bg"
    )

    // Pop animation when value changes
    var lastValue by remember { mutableIntStateOf(value) }
    val scale = remember { Animatable(1f) }

    LaunchedEffect(value) {
        if (value != 0 && value != lastValue) {
            scale.animateTo(1.2f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            scale.animateTo(1f, tween(150))
        }
        lastValue = value
    }

    val textColor = when (cellState) {
        CellState.SELECTED -> Color.White
        CellState.GIVEN -> Color(0xFF3B2F6B)
        CellState.CORRECT -> KidsGreen
        CellState.WRONG -> KidsRed
        CellState.HINTED -> Color(0xFF92400E)
        else -> KidsPurple
    }

    val boxBorderColor = GridBoxLine
    val innerBorderColor = GridLineLight

    Box(
        modifier = Modifier
            .size(cellSize)
            .background(bgColor)
            .then(
                Modifier
                    .padding(
                        top = borderTop,
                        start = borderLeft,
                        bottom = borderBottom,
                        end = borderRight
                    )
            )
            .border(
                width = borderTop,
                color = if (borderTop == 2.dp) boxBorderColor else innerBorderColor
            )
            .clip(RoundedCornerShape(0.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (value != 0) {
            Text(
                text = value.toString(),
                fontSize = fontSize,
                fontWeight = if (cellState == CellState.GIVEN) FontWeight.ExtraBold else FontWeight.Bold,
                color = textColor,
                modifier = Modifier.scale(scale.value)
            )
        }
    }
}
