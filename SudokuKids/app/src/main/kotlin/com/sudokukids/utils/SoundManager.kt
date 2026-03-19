package com.sudokukids.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import com.sudokukids.R

private const val TAG = "SoundManager"

object SoundManager {

    private var soundPool: SoundPool? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isInitialized = false

    private var soundClick = 0
    private var soundCorrect = 0
    private var soundWrong = 0
    private var soundWin = 0
    private var soundHint = 0

    var soundEnabled = true
    var musicEnabled = true

    fun initialize(context: Context) {
        try {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            soundPool = SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build()

            try {
                soundClick = soundPool?.load(context, R.raw.sound_click, 1) ?: 0
                soundCorrect = soundPool?.load(context, R.raw.sound_correct, 1) ?: 0
                soundWrong = soundPool?.load(context, R.raw.sound_wrong, 1) ?: 0
                soundWin = soundPool?.load(context, R.raw.sound_win, 1) ?: 0
                soundHint = soundPool?.load(context, R.raw.sound_hint, 1) ?: 0
            } catch (e: Exception) {
                Log.w(TAG, "Sound files not found - sounds disabled: ${e.message}")
            }

            isInitialized = true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize SoundManager: ${e.message}")
        }
    }

    fun playClick() = playSound(soundClick)
    fun playCorrect() = playSound(soundCorrect)
    fun playWrong() = playSound(soundWrong)
    fun playWin() = playSound(soundWin)
    fun playHint() = playSound(soundHint)

    fun startMusic(context: Context) {
        if (!musicEnabled) return
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(context, R.raw.music_bg)?.apply {
                isLooping = true
                setVolume(0.4f, 0.4f)
                start()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Background music file not found: ${e.message}")
        }
    }

    fun stopMusic() {
        mediaPlayer?.pause()
    }

    fun resumeMusic() {
        if (musicEnabled) mediaPlayer?.start()
    }

    // ✅ FIXED (renamed function)
    fun updateMusicEnabled(enabled: Boolean) {
        musicEnabled = enabled
        if (enabled) resumeMusic() else stopMusic()
    }

    fun release() {
        soundPool?.release()
        soundPool = null
        mediaPlayer?.release()
        mediaPlayer = null
        isInitialized = false
    }

    private fun playSound(soundId: Int) {
        if (!soundEnabled || !isInitialized || soundId == 0) return
        try {
            soundPool?.play(soundId, 1f, 1f, 1, 0, 1f)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to play sound: ${e.message}")
        }
    }
}
