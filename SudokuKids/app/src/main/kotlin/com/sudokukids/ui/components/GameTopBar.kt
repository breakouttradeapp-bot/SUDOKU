package com.sudokukids.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudokukids.data.Difficulty
import com.sudokukids.data.toTimeString
import com.sudokukids.ui.theme.*

@Composable
fun GameTopBar(
    difficulty: Difficulty,
    elapsedSeconds: Int,
    hintsRemaining: Int,
    mistakeCount: Int,
    onBackClick: () -> Unit,
    onHintClick: () -> Unit,
    onRestartClick: () -> Unit
) {
    val difficultyColor = when (difficulty) {
        Difficulty.EASY -> KidsGreen
        Difficulty.MEDIUM -> KidsOrange
        Difficulty.HARD -> KidsRed
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .size(40.dp)
                .background(KidsPurple.copy(0.1f), CircleShape)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = KidsPurple,
                modifier = Modifier.size(20.dp)
            )
        }

        // Center: Difficulty badge + Timer
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .background(difficultyColor, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 3.dp)
            ) {
                Text(
                    "${difficulty.emoji} ${difficulty.label}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            TimerDisplay(elapsedSeconds)
        }

        // Right: Stats (mistakes + restart)
        Column(horizontalAlignment = Alignment.End) {
            // Mistake counter
            if (mistakeCount > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(minOf(mistakeCount, 3)) {
                        Text("❌", fontSize = 12.sp)
                    }
                }
            }
            // Restart button
            IconButton(
                onClick = onRestartClick,
                modifier = Modifier
                    .size(40.dp)
                    .background(KidsOrange.copy(0.1f), CircleShape)
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Restart",
                    tint = KidsOrange,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    // Hint button row
    HintBar(
        hintsRemaining = hintsRemaining,
        onHintClick = onHintClick
    )
}

@Composable
private fun TimerDisplay(seconds: Int) {
    val isUrgent = seconds > 600 // 10 min+
    val textColor by animateColorAsState(
        targetValue = if (isUrgent) KidsRed else Color(0xFF4A3F6B),
        label = "timerColor"
    )

    // Pulse when urgent
    val scale = if (isUrgent) {
        rememberInfiniteTransition(label = "urgentPulse").animateFloat(
            initialValue = 1f, targetValue = 1.08f,
            animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
            label = "pulse"
        ).value
    } else 1f

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text("⏱️ ", fontSize = 14.sp)
        Text(
            text = seconds.toTimeString(),
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor
        )
    }
}

@Composable
private fun HintBar(
    hintsRemaining: Int,
    onHintClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .shadow(4.dp, RoundedCornerShape(24.dp))
                .background(
                    Brush.horizontalGradient(listOf(KidsYellow.copy(0.3f), KidsOrange.copy(0.2f))),
                    RoundedCornerShape(24.dp)
                )
                .clip(RoundedCornerShape(24.dp))
                .clickable { onHintClick() }
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("💡", fontSize = 18.sp)
                Text(
                    text = if (hintsRemaining > 0) "Hint ($hintsRemaining left)" else "Watch Ad for Hint",
                    color = Color(0xFF92400E),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                if (hintsRemaining == 0) {
                    Text("📺", fontSize = 14.sp)
                }
            }
        }
    }
}
