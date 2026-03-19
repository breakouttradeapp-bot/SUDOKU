package com.sudokukids.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudokukids.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onSplashComplete: () -> Unit) {
    val logoScale = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val starRotation1 = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, tween(300))
        logoScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        delay(200)
        titleAlpha.animateTo(1f, tween(400))
        delay(150)
        subtitleAlpha.animateTo(1f, tween(400))
        launch { starRotation1.animateTo(360f, tween(1500, easing = LinearEasing)) }
        delay(1800)
        onSplashComplete()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF4C1D95), Color(0xFF7C3AED), Color(0xFF0EA5E9)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                Text("⭐", fontSize = 28.sp, modifier = Modifier.rotate(starRotation1.value).offset(x = 70.dp).alpha(subtitleAlpha.value))
                Text("✨", fontSize = 22.sp, modifier = Modifier.rotate(-starRotation1.value).offset(x = (-70).dp, y = (-30).dp).alpha(subtitleAlpha.value))
                Box(
                    modifier = Modifier.scale(logoScale.value).alpha(logoAlpha.value).size(130.dp)
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        val gridNums = listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"))
                        val colors = listOf(KidsYellow, KidsPink, KidsOrange, KidsBlue, Color.White, KidsPurple, KidsOrange, KidsYellow, KidsPink)
                        var ci = 0
                        gridNums.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                row.forEach { num ->
                                    Box(
                                        modifier = Modifier.size(28.dp).background(colors[ci++ % colors.size].copy(alpha = 0.85f), RoundedCornerShape(6.dp)),
                                        contentAlignment = Alignment.Center
                                    ) { Text(num, color = Color(0xFF1A1033), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold) }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("Sudoku Kids", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.alpha(titleAlpha.value))
            Spacer(Modifier.height(8.dp))
            Text("🧠 Think. Learn. Win! 🏆", color = Color.White.copy(alpha = 0.85f), fontSize = 18.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, modifier = Modifier.alpha(subtitleAlpha.value))
            Spacer(Modifier.height(48.dp))
            LoadingDots(modifier = Modifier.alpha(subtitleAlpha.value))
        }
    }
}

@Composable
private fun LoadingDots(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "dots")
    val d1 = infinite.animateFloat(0.3f, 1f, infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "d1")
    val d2 = infinite.animateFloat(0.3f, 1f, infiniteRepeatable(tween(600, delayMillis = 200), RepeatMode.Reverse), label = "d2")
    val d3 = infinite.animateFloat(0.3f, 1f, infiniteRepeatable(tween(600, delayMillis = 400), RepeatMode.Reverse), label = "d3")
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(d1.value, d2.value, d3.value).forEach { alpha ->
            Box(modifier = Modifier.size(10.dp).alpha(alpha).background(Color.White, RoundedCornerShape(50)))
        }
    }
}
