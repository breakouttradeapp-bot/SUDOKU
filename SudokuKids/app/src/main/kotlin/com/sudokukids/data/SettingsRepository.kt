package com.sudokukids.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sudoku_kids_settings")

/**
 * Repository for persisting user settings and statistics using Jetpack DataStore
 */
class SettingsRepository(private val context: Context) {

    companion object {
        private val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        private val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        private val DARK_MODE = booleanPreferencesKey("dark_mode")
        private val GAMES_COMPLETED = intPreferencesKey("games_completed")
        private val BEST_TIME_EASY = intPreferencesKey("best_time_easy")
        private val BEST_TIME_MEDIUM = intPreferencesKey("best_time_medium")
        private val BEST_TIME_HARD = intPreferencesKey("best_time_hard")
        private val TOTAL_SCORE = intPreferencesKey("total_score")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            soundEnabled = prefs[SOUND_ENABLED] ?: true,
            musicEnabled = prefs[MUSIC_ENABLED] ?: true,
            darkMode = prefs[DARK_MODE] ?: false,
            gamesCompleted = prefs[GAMES_COMPLETED] ?: 0,
            bestTimeEasy = prefs[BEST_TIME_EASY] ?: Int.MAX_VALUE,
            bestTimeMedium = prefs[BEST_TIME_MEDIUM] ?: Int.MAX_VALUE,
            bestTimeHard = prefs[BEST_TIME_HARD] ?: Int.MAX_VALUE,
            totalScore = prefs[TOTAL_SCORE] ?: 0
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[SOUND_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.dataStore.edit { it[MUSIC_ENABLED] = enabled }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[DARK_MODE] = enabled }
    }

    suspend fun recordGameCompletion(difficulty: Difficulty, timeSeconds: Int, score: Int) {
        context.dataStore.edit { prefs ->
            val completed = (prefs[GAMES_COMPLETED] ?: 0) + 1
            prefs[GAMES_COMPLETED] = completed

            val totalScore = (prefs[TOTAL_SCORE] ?: 0) + score
            prefs[TOTAL_SCORE] = totalScore

            when (difficulty) {
                Difficulty.EASY -> {
                    val best = prefs[BEST_TIME_EASY] ?: Int.MAX_VALUE
                    if (timeSeconds < best) prefs[BEST_TIME_EASY] = timeSeconds
                }
                Difficulty.MEDIUM -> {
                    val best = prefs[BEST_TIME_MEDIUM] ?: Int.MAX_VALUE
                    if (timeSeconds < best) prefs[BEST_TIME_MEDIUM] = timeSeconds
                }
                Difficulty.HARD -> {
                    val best = prefs[BEST_TIME_HARD] ?: Int.MAX_VALUE
                    if (timeSeconds < best) prefs[BEST_TIME_HARD] = timeSeconds
                }
            }
        }
    }
}
