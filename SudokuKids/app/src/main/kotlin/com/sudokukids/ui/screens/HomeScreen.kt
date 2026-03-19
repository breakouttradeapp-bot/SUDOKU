package com.sudokukids.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudokukids.ads.BannerAdView
import com.sudokukids.data.Difficulty
import com.sudokukids.ui.theme.*
import com.sudokukids.utils.SoundManager

@Composable
fun HomeScreen(
    onPlayClicked: (Difficulty) -> Unit,
    onSettingsClicked: () -> Unit
) {
    var selectedDifficulty by remember { mutableStateOf(Difficulty.EASY) }

    val titleAlpha = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    val titleOffset = remember { Animatable(-40f) }

    LaunchedEffect(Unit) {
        titleAlpha.animateTo(1f, tween(500))
        titleOffset.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        contentAlpha.animateTo(1f, tween(500, delayMillis = 200))
    }

    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val blob1Scale = infiniteTransition.animateFloat(
        0.9f, 1.1f,
        infiniteRepeatable(tween(4000, easing = EaseInOutSine), RepeatMode.Reverse), label = "b1"
    )
    val blob2Scale = infiniteTransition.animateFloat(
        1.1f, 0.9f,
        infiniteRepeatable(tween(5000, easing = EaseInOutSine), RepeatMode.Reverse), label = "b2"
    )

    Box(modifier = Modifier.fillMaxSize().background(KidsBgLight)) {
        // Animated background blobs
        Box(Modifier.offset((-60).dp, (-80).dp).size(260.dp).scale(blob1Scale.value).background(KidsPurple.copy(alpha = 0.08f), CircleShape))
        Box(Modifier.align(Alignment.TopEnd).offset(60.dp, (-40).dp).size(200.dp).scale(blob2Scale.value).background(KidsBlue.copy(alpha = 0.07f), CircleShape))
        Box(Modifier.align(Alignment.BottomStart).offset((-40).dp, 60.dp).size(220.dp).scale(blob1Scale.value).background(KidsOrange.copy(alpha = 0.06f), CircleShape))
        Box(Modifier.align(Alignment.BottomEnd).offset(50.dp, 80.dp).size(180.dp).scale(blob2Scale.value).background(KidsPink.copy(alpha = 0.07f), CircleShape))

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(56.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(
                    onClick = { SoundManager.playClick(); onSettingsClicked() },
                    modifier = Modifier.size(48.dp).background(KidsPurple.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = KidsPurple, modifier = Modifier.size(24.dp))
                }
            }

            Spacer(Modifier.height(16.dp))

            // Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(titleAlpha.value).offset(y = titleOffset.value.dp)
            ) {
                Text("🧩", fontSize = 64.sp)
                Spacer(Modifier.height(8.dp))
                Text("Sudoku Kids", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = KidsPurple)
                Text("Train your brain! 🧠", fontSize = 16.sp, color = Color(0xFF6B5E8E), fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(40.dp))

            Column(modifier = Modifier.alpha(contentAlpha.value), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Choose Difficulty", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3D3060), modifier = Modifier.padding(bottom = 16.dp))

                Difficulty.values().forEach { difficulty ->
                    DifficultyCard(
                        difficulty = difficulty,
                        isSelected = selectedDifficulty == difficulty,
                        onClick = { SoundManager.playClick(); selectedDifficulty = difficulty }
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Spacer(Modifier.height(24.dp))
                PlayButton(onClick = { SoundManager.playClick(); onPlayClicked(selectedDifficulty) })
                Spacer(Modifier.height(20.dp))
                DailyChallengeCard()
            }

            Spacer(Modifier.weight(1f))
            BannerAdView(modifier = Modifier.padding(bottom = 8.dp))
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DifficultyCard(difficulty: Difficulty, isSelected: Boolean, onClick: () -> Unit) {
    val scale = animateFloatAsState(if (isSelected) 1.02f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "scale")
    val (gradient, emoji, description) = when (difficulty) {
        Difficulty.EASY -> Triple(listOf(Color(0xFF34D399), Color(0xFF10B981)), "😊", "4×4 Grid • Perfect for beginners")
        Difficulty.MEDIUM -> Triple(listOf(Color(0xFF60A5FA), Color(0xFF3B82F6)), "🤔", "6×6 Grid • For growing minds")
        Difficulty.HARD -> Triple(listOf(Color(0xFFF97316), Color(0xFFEA580C)), "🔥", "9×9 Grid • Challenge yourself")
    }
    Box(
        modifier = Modifier
            .fillMaxWidth().scale(scale.value)
            .shadow(if (isSelected) 8.dp else 2.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) Brush.horizontalGradient(gradient) else Brush.horizontalGradient(listOf(Color.White, Color(0xFFF8F7FF))))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 32.sp)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(difficulty.label, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color(0xFF3D3060))
                Text(description, fontSize = 13.sp, color = if (isSelected) Color.White.copy(0.9f) else Color(0xFF8B7DAF))
            }
            if (isSelected) Text("✓", fontSize = 22.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun PlayButton(onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse = infiniteTransition.animateFloat(1f, 1.04f, infiniteRepeatable(tween(800, easing = EaseInOutSine), RepeatMode.Reverse), label = "p")
    Box(
        modifier = Modifier
            .fillMaxWidth().height(64.dp).scale(pulse.value)
            .shadow(12.dp, RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(Brush.horizontalGradient(listOf(KidsPurple, Color(0xFF9333EA))))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Text("▶", fontSize = 20.sp, color = Color.White)
            Spacer(Modifier.width(10.dp))
            Text("PLAY NOW!", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun DailyChallengeCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFFFFF9C4), Color(0xFFFFF3E0))))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("⭐", fontSize = 28.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Daily Challenge", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF7B3F00))
                Text("New puzzle every day!", fontSize = 13.sp, color = Color(0xFFB87333))
            }
            Spacer(Modifier.weight(1f))
            Box(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(KidsOrange).padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text("Play", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}
