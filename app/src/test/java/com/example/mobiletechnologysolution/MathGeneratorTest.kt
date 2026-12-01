package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.math.MathGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MathGeneratorTest {

    private lateinit var generator: MathGenerator

    @Before
    fun setUp() {
        generator = MathGenerator()
    }

    @Test
    fun testAllTenLevelsGeneration() {
        for (level in 1..10) {
            val questions = generator.generateLevelQuestions(level, 10, seed = 12345L + level)
            assertEquals("Level $level should generate requested 10 questions", 10, questions.size)

            for (q in questions) {
                assertNotNull("Question display string should not be null", q.formattedDisplay)
                assertTrue("Question display string should not be blank", q.formattedDisplay.isNotBlank())
            }
        }
    }

    @Test
    fun testSeedReproducibility() {
        val seed = 987654321L
        val level = 5
        val count = 12

        val run1 = generator.generateLevelQuestions(level, count, seed)
        val run2 = generator.generateLevelQuestions(level, count, seed)

        assertEquals("Both runs must have same size", run1.size, run2.size)

        for (i in 0 until count) {
            assertEquals("Formatted display at index $i must match", run1[i].formattedDisplay, run2[i].formattedDisplay)
            assertEquals("Correct answer at index $i must match", run1[i].correctAnswer, run2[i].correctAnswer)
        }
    }

    @Test
    fun testNoDuplicatesInLevel() {
        val level = 8
        val count = 15
        val seed = 55555L

        val questions = generator.generateLevelQuestions(level, count, seed)
        val uniqueDisplays = questions.map { it.formattedDisplay }.toSet()

        assertEquals("All questions in a level must be unique", questions.size, uniqueDisplays.size)
    }

    @Test
    fun testLevel1AdditionAnswers() {
        val questions = generator.generateLevelQuestions(1, 10, seed = 111L)
        for (q in questions) {
            val parts = q.formattedDisplay.split(" + ")
            assertEquals("Display should split into 2 addends", 2, parts.size)
            val a = parts[0].toInt()
            val b = parts[1].toInt()
            assertEquals("Answer must be sum of addends", a + b, q.correctAnswer)
        }
    }

    @Test
    fun testLevel2SubtractionAnswers() {
        val questions = generator.generateLevelQuestions(2, 10, seed = 222L)
        for (q in questions) {
            val parts = q.formattedDisplay.split(" - ")
            assertEquals("Display should split into 2 operands", 2, parts.size)
            val a = parts[0].toInt()
            val b = parts[1].toInt()
            assertEquals("Answer must be difference", a - b, q.correctAnswer)
        }
    }

    @Test
    fun testLevel4DivisionAnswers() {
        val questions = generator.generateLevelQuestions(4, 10, seed = 444L)
        for (q in questions) {
            val parts = q.formattedDisplay.split(" / ")
            assertEquals("Display should split into 2 operands", 2, parts.size)
            val dividend = parts[0].toInt()
            val divisor = parts[1].toInt()
            assertTrue("Divisor must not be zero", divisor != 0)
            assertEquals("Division must be exact integer result", 0, dividend % divisor)
            assertEquals("Answer must match quotient", dividend / divisor, q.correctAnswer)
        }
    }
}
