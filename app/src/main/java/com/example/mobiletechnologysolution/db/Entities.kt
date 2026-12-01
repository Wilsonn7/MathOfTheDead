package com.example.mobiletechnologysolution.db

/**
 * Database Data Entities for Room / SQLite Schema.
 */
data class UserEntity(
    val id: Long,
    val username: String,
    val passwordHash: String,
    val salt: String,
    val createdAt: Long,
    val cloudId: Long = 0L
)

data class QuestionEntity(
    val id: Long,
    val ownerId: Long,
    val text: String,
    val answer: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val cloudId: Long = 0L
)

data class CustomLevelEntity(
    val id: Long,
    val ownerId: Long,
    val title: String,
    val seed: Long,
    val bestScore: Int,
    val createdAt: Long,
    val questionCount: Int = 0,
    val themeLevel: Int = 1,
    val shareCode: String = "",
    val creatorUsername: String = "",
    val isReadOnly: Boolean = false
)

data class FriendLevelEntity(
    val id: Long,
    val userId: Long,
    val levelId: Long,
    val addedAt: Long,
    val bestScore: Int = 0,
    val bestTime: Int = 0,
    val customLevel: CustomLevelEntity? = null,
    val questions: List<QuestionEntity> = emptyList()
)

data class LevelQuestionEntity(
    val levelId: Long,
    val questionId: Long,
    val position: Int
)

data class ProgressEntity(
    val userId: Long,
    val levelNumber: Int,
    val stars: Int,
    val bestScore: Int,
    val bestTimeSeconds: Float
)

data class SyncQueueEntity(
    val id: Long,
    val endpoint: String,
    val method: String,
    val payload: String,
    val createdAt: Long
)
