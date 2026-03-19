package com.sudokukids.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.sudokukids.data.UserSettings
import com.sudokukids.data.toTimeString
import com.sudokukids.ui.theme.*
import com.sudokukids.utils.SoundManager
import com.sudokukids.viewmodel.GameViewModel

@Composable
fun SettingsScreen(viewModel: GameViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(KidsBgLight)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(KidsPurple, Color(0xFF9333EA))))
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { SoundManager.playClick(); onBack() },
                        modifier = Modifier.size(40.dp).background(Color.White.copy(0.2f), CircleShape)) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Text("⚙️ Settings", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sound section
                SettingsSectionCard(title = "🔊 Audio", color = KidsBlue) {
                    SettingsToggleRow(
                        label = "Sound Effects",
                        description = "Button clicks, correct/wrong sounds",
                        emoji = if (settings.soundEnabled) "🔔" else "🔕",
                        isChecked = settings.soundEnabled,
                        onToggle = { viewModel.toggleSound() }
                    )
                    Divider(color = Color(0xFFE2E8F0), thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))
                    SettingsToggleRow(
                        label = "Background Music",
                        description = "Relaxing game music",
                        emoji = if (settings.musicEnabled) "🎵" else "🎵",
                        isChecked = settings.musicEnabled,
                        onToggle = { viewModel.toggleMusic() }
                    )
                }

                // Appearance section
                SettingsSectionCard(title = "🎨 Appearance", color = KidsPurple) {
                    SettingsToggleRow(
                        label = "Dark Mode",
                        description = "Easier on the eyes at night",
                        emoji = if (settings.darkMode) "🌙" else "☀️",
                        isChecked = settings.darkMode,
                        onToggle = { viewModel.toggleDarkMode() }
                    )
                }

                // Stats section
                SettingsSectionCard(title = "📊 Your Stats", color = KidsGreen) {
                    StatsGrid(settings = settings)
                }

                // About section
                SettingsSectionCard(title = "ℹ️ About", color = KidsOrange) {
                    AboutRow(label = "Version", value = "1.0.0")
                    AboutRow(label = "Developer", value = "Sudoku Kids Team")
                    AboutRow(label = "Privacy Policy", value = "View →", clickable = true)
                    AboutRow(label = "Rate App ⭐", value = "Play Store →", clickable = true)
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(title: String, color: Color, content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
            .background(Color.White).padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 16.dp)) {
                Box(modifier = Modifier.size(4.dp).clip(RoundedCornerShape(2.dp)).background(color))
                Spacer(Modifier.width(8.dp))
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3D3060))
            }
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(label: String, description: String, emoji: String, isChecked: Boolean, onToggle: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 24.sp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color(0xFF3D3060))
            Text(description, fontSize = 12.sp, color = Color(0xFF94A3B8))
        }
        Switch(
            checked = isChecked,
            onCheckedChange = { SoundManager.playClick(); onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = KidsPurple,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFCBD5E1)
            )
        )
    }
}

@Composable
private fun StatsGrid(settings: UserSettings) {
    val stats = listOf(
        Triple("🎮", "Games Played", "${settings.gamesCompleted}"),
        Triple("⭐", "Total Score", "${settings.totalScore}"),
        Triple("😊", "Best (Easy)", if (settings.bestTimeEasy == Int.MAX_VALUE) "--" else settings.bestTimeEasy.toTimeString()),
        Triple("🤔", "Best (Medium)", if (settings.bestTimeMedium == Int.MAX_VALUE) "--" else settings.bestTimeMedium.toTimeString()),
        Triple("🔥", "Best (Hard)", if (settings.bestTimeHard == Int.MAX_VALUE) "--" else settings.bestTimeHard.toTimeString())
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        stats.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (emoji, label, value) ->
                    Box(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                            .background(KidsPurpleLight).padding(12.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text(emoji, fontSize = 22.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = KidsPurple)
                            Text(label, fontSize = 11.sp, color = Color(0xFF6B5E8E))
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AboutRow(label: String, value: String, clickable: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
            .then(if (clickable) Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {} else Modifier),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 14.sp, color = Color(0xFF6B5E8E))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (clickable) KidsPurple else Color(0xFF3D3060))
    }
}
