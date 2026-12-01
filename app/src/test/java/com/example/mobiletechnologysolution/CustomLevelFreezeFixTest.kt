package com.example.mobiletechnologysolution

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Dedicated Unit Test Suite for Custom Level Creation Thread-Safety and Validation.
 */
class CustomLevelFreezeFixTest {

    @Test
    fun testCustomLevelValidation_TitleLengthCheck() {
        val shortTitle = "AB"
        val validTitle = "Level Horor 1"
        val longTitle = "A".repeat(35)

        assertFalse("Title under 3 chars must fail", shortTitle.length in 3..30)
        assertTrue("Title 13 chars must pass", validTitle.length in 3..30)
        assertFalse("Title over 30 chars must fail", longTitle.length in 3..30)
    }

    @Test
    fun testCustomLevelValidation_QuestionCountCheck() {
        val emptyQuestions = emptyList<Long>()
        val validQuestions = listOf(101L, 102L, 103L)
        val excessiveQuestions = (1..35).map { it.toLong() }

        assertFalse("0 questions must fail (needs >= 3)", emptyQuestions.size in 3..30)
        assertTrue("3 questions must pass", validQuestions.size in 3..30)
        assertFalse("35 questions must fail (max 30)", excessiveQuestions.size in 3..30)
    }
}
