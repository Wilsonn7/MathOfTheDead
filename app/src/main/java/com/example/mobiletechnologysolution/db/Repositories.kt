package com.example.mobiletechnologysolution.db

/**
 * Repository Interfaces defining thread-safe CRUD operations for Database entities.
 */
interface UserRepository {
    fun register(username: String, password: String, callback: (Boolean, String, UserEntity?) -> Unit)
    fun login(username: String, password: String, callback: (Boolean, String, UserEntity?) -> Unit)
    fun getCurrentUser(): UserEntity?
    fun logout()
    fun getAutoLoginUser(callback: (UserEntity?) -> Unit)
}

interface QuestionRepository {
    fun getQuestionsForUser(ownerId: Long, query: String, callback: (List<QuestionEntity>) -> Unit)
    fun insertQuestion(ownerId: Long, text: String, answer: Int, callback: (Boolean, String, Long) -> Unit)
    fun updateQuestion(questionId: Long, ownerId: Long, text: String, answer: Int, callback: (Boolean, String) -> Unit)
    fun deleteQuestion(questionId: Long, ownerId: Long, callback: (Boolean, String) -> Unit)
}

interface CustomLevelRepository {
    fun getCustomLevelsForUser(ownerId: Long, callback: (List<CustomLevelEntity>) -> Unit)
    fun createCustomLevel(ownerId: Long, title: String, themeLevel: Int, questionIds: List<Long>, shareCode: String = "", callback: (Boolean, String, Long) -> Unit)
    fun updateCustomLevel(levelId: Long, ownerId: Long, title: String, themeLevel: Int, questionIds: List<Long>, shareCode: String = "", callback: (Boolean, String) -> Unit)
    fun deleteCustomLevel(levelId: Long, ownerId: Long, callback: (Boolean, String) -> Unit)
    fun getQuestionsForCustomLevel(levelId: Long, callback: (List<QuestionEntity>) -> Unit)
    fun updateCustomLevelBestScore(levelId: Long, score: Int)
}

interface ProgressRepository {
    fun getProgress(userId: Long, levelNumber: Int, callback: (ProgressEntity?) -> Unit)
    fun saveProgress(userId: Long, levelNumber: Int, stars: Int, bestScore: Int, bestTimeSeconds: Float, callback: (Boolean) -> Unit)
    fun getAllProgress(userId: Long, callback: (List<ProgressEntity>) -> Unit)
}
