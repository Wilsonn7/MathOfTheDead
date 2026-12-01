package com.example.mobiletechnologysolution.data

/**
 * Data class representing save progress for a specific level.
 */
data class LevelProgress(
    val levelNumber: Int,
    val isUnlocked: Boolean = false,
    val stars: Int = 0, // 0 to 3
    val highScore: Int = 0,
    val bestTimeSeconds: Int = 0
)

/**
 * Player preference settings with versioned keys.
 */
data class GameSettings(
    var musicVolume: Float = 0.7f,
    var sfxVolume: Float = 0.9f,
    var lookSensitivity: Float = 0.6f,
    var joystickSizeScale: Float = 1.0f,
    var joystickPosXOffset: Float = 0.0f, // Offset fraction -0.05 to +0.10
    var invertJoystickY: Boolean = false,
    var hapticsEnabled: Boolean = true
)
