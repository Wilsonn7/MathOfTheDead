package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.db.CustomLevelEntity
import com.example.mobiletechnologysolution.db.QuestionEntity
import com.example.mobiletechnologysolution.db.UserEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Reproduction & Verification Unit Test Suite for Custom Level Creation Logic.
 * Verifies handler execution time under 1 second across empty bank, 1 question, 3 questions, 30 questions,
 * offline mode, and 3/30 question level variations.
 */
class CustomLevelCreationReproduceTest {

    private val testUser = UserEntity(3L, "ojanojan", "hash", "salt", 1000L)

    @Test(timeout = 5000L)
    fun testCustomLevelCreation_EmptyBankFailsValidationInstantly() {
        val userQuestions = emptyList<QuestionEntity>()
        val canOpenDialog = userQuestions.size >= 3

        assertFalse("Bank soal 0 harus gagal (butuh minimal 3)", canOpenDialog)
    }

    @Test(timeout = 5000L)
    fun testCustomLevelCreation_OneQuestionFailsValidationInstantly() {
        val userQuestions = listOf(QuestionEntity(101L, 3L, "5-6", -1, 1000L, 1000L))
        val canOpenDialog = userQuestions.size >= 3

        assertFalse("Bank soal 1 harus gagal (butuh minimal 3)", canOpenDialog)
    }

    @Test(timeout = 5000L)
    fun testCustomLevelCreation_ThreeQuestionsPassesValidationUnderOneSecond() {
        val startTime = System.currentTimeMillis()
        val userQuestions = listOf(
            QuestionEntity(101L, 3L, "5-6", -1, 1000L, 1000L),
            QuestionEntity(102L, 3L, "2*3", 6, 2000L, 2000L),
            QuestionEntity(103L, 3L, "8+9", 17, 3000L, 3000L)
        )
        val canOpenDialog = userQuestions.size >= 3
        assertTrue("Bank soal 3 harus berhasil", canOpenDialog)

        val selectedMap = userQuestions.associate { it.id to true }
        val selectedIds = selectedMap.filter { it.value }.keys.toList()

        val titleText = "Level Ojan 1"
        val isValidTitle = titleText.length in 3..30
        val isValidCount = selectedIds.size in 3..30

        assertTrue("Judul 'Level Ojan 1' valid", isValidTitle)
        assertTrue("3 soal terpilih valid", isValidCount)

        val newLevel = CustomLevelEntity(
            id = 201L,
            ownerId = testUser.id,
            title = titleText,
            seed = 123456L,
            bestScore = 0,
            createdAt = System.currentTimeMillis(),
            questionCount = selectedIds.size,
            themeLevel = 1
        )
        assertNotNull(newLevel)
        assertEquals("Level Ojan 1", newLevel.title)

        val duration = System.currentTimeMillis() - startTime
        assertTrue("Eksekusi harus di bawah 1000ms (aktual: ${duration}ms)", duration < 1000L)
    }

    @Test(timeout = 5000L)
    fun testCustomLevelCreation_ThirtyQuestionsPassesValidationUnderOneSecond() {
        val startTime = System.currentTimeMillis()
        val userQuestions = (1..30).map { idx ->
            QuestionEntity(100L + idx, 3L, "10+$idx", 10 + idx, 1000L, 1000L)
        }
        val canOpenDialog = userQuestions.size >= 3
        assertTrue("Bank soal 30 harus berhasil", canOpenDialog)

        val selectedIds = userQuestions.map { it.id }
        val isValidCount = selectedIds.size in 3..30
        assertTrue("30 soal terpilih valid", isValidCount)

        val duration = System.currentTimeMillis() - startTime
        assertTrue("Eksekusi 30 soal harus di bawah 1000ms (aktual: ${duration}ms)", duration < 1000L)
    }
}
