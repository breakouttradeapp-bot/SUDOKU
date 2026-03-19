package com.sudokukids.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudokukids.data.Difficulty
import com.sudokukids.data.GameState
import com.sudokukids.data.toTimeString
import com.sudokukids.ui.theme.*
import kotlin.random.Random

@Composable
fun WinScreen(gameState: GameState, onPlayAgain: () -> Unit, onGoHome: () -> Unit) {
    val contentScale = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, tween(300))
        contentScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Color(0xFF1A1033).copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        // Confetti particles
        ConfettiEffect()

        // Win card
        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .scale(contentScale.value)
                .alpha(contentAlpha.value)
                .shadow(24.dp, RoundedCornerShape(32.dp))
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF4C1D95), Color(0xFF7C3AED), Color(0xFF5B21B6)))
                )
                .padding(32.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Trophy
                val trophyScale = rememberInfiniteTransition(label = "trophy")
                val ts = trophyScale.animateFloat(1f, 1.15f, infiniteRepeatable(tween(700, easing = EaseInOutSine), RepeatMode.Reverse), label = "ts")
                Text("🏆", fontSize = 72.sp, modifier = Modifier.scale(ts.value))

                Spacer(Modifier.height(16.dp))
                Text("Amazing!", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = KidsYellow, textAlign = TextAlign.Center)
                Text("You solved it! 🎉", fontSize = 18.sp, color = Color.White.copy(0.9f), textAlign = TextAlign.Center)

                Spacer(Modifier.height(24.dp))

                // Stats cards
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    WinStatCard(modifier = Modifier.weight(1f), label = "Time", value = gameState.elapsedSeconds.toTimeString(), emoji = "⏱")
                    WinStatCard(modifier = Modifier.weight(1f), label = "Score", value = "${gameState.score}", emoji = "⭐")
                    WinStatCard(modifier = Modifier.weight(1f), label = "Mode", value = gameState.difficulty.label, emoji = gameState.difficulty.emoji)
                }

                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    WinStatCard(modifier = Modifier.weight(1f), label = "Mistakes", value = "${gameState.mistakeCount}", emoji = "❌")
                    WinStatCard(modifier = Modifier.weight(1f), label = "Hints Used", value = "${3 - gameState.hintsRemaining}", emoji = "💡")
                }

                Spacer(Modifier.height(28.dp))

                // Star rating
                val stars = when {
                    gameState.mistakeCount == 0 -> 3
                    gameState.mistakeCount <= 3 -> 2
                    else -> 1
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { i ->
                        Text(if (i < stars) "⭐" else "☆", fontSize = 32.sp)
                    }
                }

                Spacer(Modifier.height(28.dp))

                // Buttons
                WinButton(
                    modifier = Modifier.fillMaxWidth(),
                    label = "🎮 Play Again",
                    gradient = listOf(KidsGreen, Color(0xFF16A34A)),
                    onClick = onPlayAgain
                )
                Spacer(Modifier.height(12.dp))
                WinButton(
                    modifier = Modifier.fillMaxWidth(),
                    label = "🏠 Home",
                    gradient = listOf(Color(0xFF64748B), Color(0xFF475569)),
                    onClick = onGoHome
                )
            }
        }
    }
}

@Composable
private fun WinStatCard(modifier: Modifier = Modifier, label: String, value: String, emoji: String) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.15f)).padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 20.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, textAlign = TextAlign.Center)
            Text(label, color = Color.White.copy(0.7f), fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun WinButton(modifier: Modifier = Modifier, label: String, gradient: List<Color>, onClick: () -> Unit) {
    Box(
        modifier = modifier.height(56.dp).shadow(6.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(gradient))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) { Text(label, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp) }
}

@Composable
private fun ConfettiEffect() {
    val confettiColors = listOf(KidsYellow, KidsPink, KidsBlue, KidsGreen, KidsOrange, Color.White, Color(0xFFD946EF))
    val particles = remember {
        List(40) {
            ConfettiParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat() * -0.5f,
                color = confettiColors.random(),
                size = Random.nextFloat() * 12 + 6,
                speed = Random.nextFloat() * 0.004f + 0.002f,
                rotation = Random.nextFloat() * 360f,
                rotationSpeed = (Random.nextFloat() - 0.5f) * 8f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val progress = infiniteTransition.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
        label = "p"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        particles.forEachIndexed { i, particle ->
            val yPos = (particle.y + progress.value * particle.speed * 250) % 1.2f
            val rotation = particle.rotation + progress.value * particle.rotationSpeed * 360
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.TopStart)
                    .offset(
                        x = (particle.x * 400 - 20).dp,
                        y = (yPos * 900 - 50).dp
                    )
                    .rotate(rotation)
                    .size(particle.size.dp)
                    .background(particle.color, RoundedCornerShape(2.dp))
                    .alpha(0.85f)
            )
        }
    }
}

private data class ConfettiParticle(
    val x: Float, val y: Float, val color: Color,
    val size: Float, val speed: Float,
    val rotation: Float, val rotationSpeed: Float
)
