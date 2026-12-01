package com.example.mobiletechnologysolution.game

import com.example.mobiletechnologysolution.db.QuestionEntity

/**
 * Custom Level Specification Payload holding level metadata, selected questions, and deterministic seed.
 */
data class CustomLevelSpec(
    val levelId: Long,
    val title: String,
    val themeLevel: Int, // 1..10
    val questions: List<QuestionEntity>,
    val seed: Long,
    val isFriendLevel: Boolean = false,
    val friendUserId: Long = 0L
)

/**
 * Level Source Sealed Class distinguishing Built-In Levels (1..10) from Custom Levels.
 */
sealed class LevelSource {
    data class BuiltIn(val levelNumber: Int) : LevelSource()
    data class Custom(val spec: CustomLevelSpec) : LevelSource()

    val displayLevelNumber: Int
        get() = when (this) {
            is BuiltIn -> levelNumber
            is Custom -> spec.themeLevel
        }
}
