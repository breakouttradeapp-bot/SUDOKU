package com.sudokukids.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudokukids.ui.theme.*

/**
 * Number input pad for Sudoku game.
 * Shows 1-N buttons (N = grid size) plus erase button.
 * Buttons have a bounce animation on tap.
 */
@Composable
fun NumberPad(
    gridSize: Int,
    onNumberClick: (Int) -> Unit,
    onEraseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numbers = (1..gridSize).toList()

    // Split into rows based on grid size
    val rows = when (gridSize) {
        4 -> listOf(numbers)         // 1 row of 4
        6 -> listOf(numbers.take(3), numbers.drop(3))   // 2 rows of 3
        else -> listOf(numbers.take(5), numbers.drop(5)) // 2 rows: 5 + 4
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { rowNums ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowNums.forEach { num ->
                    NumberButton(
                        number = num,
                        onClick = { onNumberClick(num) },
                        modifier = Modifier.weight(1f)
                    )
                }
                // Add erase button at the end of the last row
                if (rowNums == rows.last()) {
                    EraseButton(
                        onClick = onEraseClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberButton(
    number: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "numScale"
    )

    // Color cycling for fun visuals
    val numColor = when (number % 9) {
        1 -> KidsPurple
        2 -> KidsBlue
        3 -> KidsGreen
        4 -> KidsOrange
        5 -> KidsPink
        6 -> Color(0xFF0891B2)  // Teal
        7 -> Color(0xFF7C3AED)  // Deep Purple
        8 -> Color(0xFFDC2626)  // Ruby
        else -> KidsPurple
    }
    val lightColor = when (number % 9) {
        1 -> KidsPurpleLight
        2 -> KidsBlueLight
        3 -> KidsGreenLight
        4 -> KidsOrangeLight
        5 -> KidsPinkLight
        6 -> Color(0xFFCFFAFE)
        7 -> Color(0xFFEDE9FE)
        8 -> Color(0xFFFEE2E2)
        else -> KidsPurpleLight
    }

    Box(
        modifier = modifier
            .scale(scale)
            .height(56.dp)
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(lightColor, lightColor.copy(alpha = 0.6f))
                ),
                RoundedCornerShape(14.dp)
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                isPressed = true
                onClick()
                isPressed = false
            },
        contentAlignment = Alignment.Center
    ) {
        // Colored top accent bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(numColor, RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .align(Alignment.TopCenter)
        )
        Text(
            text = number.toString(),
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = numColor
        )
    }
}

@Composable
private fun EraseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "eraseScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .height(56.dp)
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFFFEE2E2), Color(0xFFFECDD3))),
                RoundedCornerShape(14.dp)
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                isPressed = true
                onClick()
                isPressed = false
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(KidsRed, RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .align(Alignment.TopCenter)
        )
        Icon(
            imageVector = Icons.Default.Backspace,
            contentDescription = "Erase",
            tint = KidsRed,
            modifier = Modifier.size(24.dp)
        )
    }
}
