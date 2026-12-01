package com.example.mobiletechnologysolution.data

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Preferences

/**
 * Manages player save state, level unlock progress, star achievements, high scores,
 * and preference settings using libGDX Preferences with user-scoped versioned keys.
 * Ensures fresh accounts start with clear progress, while preserving account-specific save states.
 */
class ProgressManager {
    private val PREF_NAME = "math_of_the_dead_preferences_v5"

    private fun getPrefs(): Preferences {
        return Gdx.app.getPreferences(PREF_NAME)
    }

    private fun userPrefix(userId: Long): String {
        return if (userId > 0) "u_${userId}_" else "guest_"
    }

    fun isLevelUnlocked(levelNumber: Int, userId: Long = -1L): Boolean {
        if (levelNumber <= 1) return true
        if (AdminConfig.unlockAllLevels) return true
        return getPrefs().getBoolean("${userPrefix(userId)}level_${levelNumber}_unlocked", false)
    }

    fun unlockLevel(levelNumber: Int, userId: Long = -1L) {
        val prefs = getPrefs()
        prefs.putBoolean("${userPrefix(userId)}level_${levelNumber}_unlocked", true)
        prefs.flush()
    }

    fun getLevelStars(levelNumber: Int, userId: Long = -1L): Int {
        return getPrefs().getInteger("${userPrefix(userId)}level_${levelNumber}_stars", 0)
    }

    fun setLevelStars(levelNumber: Int, stars: Int, userId: Long = -1L) {
        val currentStars = getLevelStars(levelNumber, userId)
        if (stars > currentStars) {
            val prefs = getPrefs()
            prefs.putInteger("${userPrefix(userId)}level_${levelNumber}_stars", stars.coerceIn(0, 3))
            prefs.flush()
        }
    }

    fun getHighScore(levelNumber: Int, userId: Long = -1L): Int {
        return getPrefs().getInteger("${userPrefix(userId)}level_${levelNumber}_high_score", 0)
    }

    fun saveHighScore(levelNumber: Int, score: Int, userId: Long = -1L) {
        val current = getHighScore(levelNumber, userId)
        if (score > current) {
            val prefs = getPrefs()
            prefs.putInteger("${userPrefix(userId)}level_${levelNumber}_high_score", score)
            prefs.flush()
        }
    }

    fun resetGuestProgress() {
        val prefs = getPrefs()
        for (i in 2..GameConfig.TOTAL_LEVELS) {
            prefs.remove("guest_level_${i}_unlocked")
            prefs.remove("guest_level_${i}_stars")
            prefs.remove("guest_level_${i}_high_score")
        }
        prefs.remove("guest_level_1_stars")
        prefs.remove("guest_level_1_high_score")
        prefs.flush()
    }

    fun resetAllProgress(userId: Long = -1L) {
        val prefs = getPrefs()
        val prefix = userPrefix(userId)
        for (i in 2..GameConfig.TOTAL_LEVELS) {
            prefs.remove("${prefix}level_${i}_unlocked")
            prefs.remove("${prefix}level_${i}_stars")
            prefs.remove("${prefix}level_${i}_high_score")
        }
        prefs.remove("${prefix}level_1_stars")
        prefs.remove("${prefix}level_1_high_score")
        prefs.flush()
    }

    fun saveSettings(settings: GameSettings) {
        val prefs = getPrefs()
        prefs.putFloat("music_volume", settings.musicVolume)
        prefs.putFloat("sfx_volume", settings.sfxVolume)
        prefs.putFloat("lookSens_v2", settings.lookSensitivity)
        prefs.putFloat("joystick_size", settings.joystickSizeScale)
        prefs.putFloat("joyOffset_v3", settings.joystickPosXOffset)
        prefs.putBoolean("invertY_v2", settings.invertJoystickY)
        prefs.putBoolean("haptics_enabled", settings.hapticsEnabled)
        prefs.flush()
    }

    fun loadSettings(): GameSettings {
        val prefs = getPrefs()
        return GameSettings(
            musicVolume = prefs.getFloat("music_volume", 0.7f),
            sfxVolume = prefs.getFloat("sfx_volume", 0.9f),
            lookSensitivity = prefs.getFloat("lookSens_v2", GameConfig.DEFAULT_LOOK_SENSITIVITY),
            joystickSizeScale = prefs.getFloat("joystick_size", 1.0f),
            joystickPosXOffset = prefs.getFloat("joyOffset_v3", 0.0f),
            invertJoystickY = prefs.getBoolean("invertY_v2", false),
            hapticsEnabled = prefs.getBoolean("haptics_enabled", true)
        )
    }

    fun completeLevel(levelNumber: Int, stars: Int, score: Int, userId: Long = -1L) {
        if (!AdminConfig.godMode && !AdminConfig.autoSolve && !AdminConfig.skipZombie) {
            setLevelStars(levelNumber, stars, userId)
            saveHighScore(levelNumber, score, userId)

            if (levelNumber < GameConfig.TOTAL_LEVELS) {
                unlockLevel(levelNumber + 1, userId)
            }
        }
    }
}
