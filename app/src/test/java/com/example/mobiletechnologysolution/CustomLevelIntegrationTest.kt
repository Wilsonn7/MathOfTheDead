package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.db.QuestionEntity
import com.example.mobiletechnologysolution.game.CustomLevelSpec
import com.example.mobiletechnologysolution.game.LevelLayout
import com.example.mobiletechnologysolution.game.LevelSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

/**
 * Unit Tests for Custom Level Spec Payload, Deterministic Seed Respawn Execution,
 * Zombie Count == Question Count equality, and Path Layout Scaling.
 */
class CustomLevelIntegrationTest {

    @Test
    fun testCustomLevelSpec_ZombieCountEqualsQuestionCount() {
        val dummyQuestions = listOf(
            QuestionEntity(1L, 1L, "20+2", 22, System.currentTimeMillis(), System.currentTimeMillis()),
            QuestionEntity(2L, 1L, "5*5", 25, System.currentTimeMillis(), System.currentTimeMillis()),
            QuestionEntity(3L, 1L, "sqrt(49)", 7, System.currentTimeMillis(), System.currentTimeMillis())
        )

        val spec = CustomLevelSpec(
            levelId = 100L,
            title = "Ujian Dosen Test",
            themeLevel = 4,
            questions = dummyQuestions,
            seed = 123456789L
        )

        val source = LevelSource.Custom(spec)

        assertEquals(4, source.displayLevelNumber)
        assertEquals(3, spec.questions.size)

        val layout = LevelLayout.buildCustomLayout(spec.themeLevel, spec.questions.size, spec.seed)
        assertEquals(3, layout.zombieProgresses.size)
    }

    @Test
    fun testCustomLevel_DeterministicSeedSequenceAcrossRespawns() {
        val seed = 987654321L

        val questionsOriginal = listOf(
            QuestionEntity(1L, 1L, "10+10", 20, 0L, 0L),
            QuestionEntity(2L, 1L, "30-5", 25, 0L, 0L),
            QuestionEntity(3L, 1L, "2*12", 24, 0L, 0L),
            QuestionEntity(4L, 1L, "100/4", 25, 0L, 0L)
        )

        // First Run
        val rand1 = Random(seed)
        val shuffled1 = questionsOriginal.shuffled(rand1)

        // Respawn / Retry Run
        val rand2 = Random(seed)
        val shuffled2 = questionsOriginal.shuffled(rand2)

        assertEquals(shuffled1, shuffled2)
        assertEquals(shuffled1.map { it.text }, shuffled2.map { it.text })
    }

    @Test
    fun testCustomLevel_LongPathLayout30Questions() {
        val questionCount = 30
        val dummyQuestions = List(questionCount) { idx ->
            QuestionEntity(idx.toLong(), 1L, "10+$idx", 10 + idx, 0L, 0L)
        }

        val spec = CustomLevelSpec(
            levelId = 200L,
            title = "Long Path Level",
            themeLevel = 8,
            questions = dummyQuestions,
            seed = 55555L
        )

        val layout = LevelLayout.buildCustomLayout(spec.themeLevel, spec.questions.size, spec.seed)

        assertEquals(30, layout.zombieProgresses.size)
        assertTrue(layout.safeHouseProgress > 360f) // ~370m total path length
    }
}
