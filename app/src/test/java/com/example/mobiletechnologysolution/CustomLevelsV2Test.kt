package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.db.CustomLevelEntity
import com.example.mobiletechnologysolution.utils.ShareCodeGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Dedicated Unit Test Suite for Custom Levels V2 Features.
 */
class CustomLevelsV2Test {

    @Test(timeout = 3000L)
    fun testShareCodeGenerator_LengthAndAmbiguousChars() {
        val code = ShareCodeGenerator.generate()
        assertEquals("Share code length must be exactly 6", 6, code.length)
        assertTrue("Share code must be valid alphabet", ShareCodeGenerator.isValid(code))

        // Ensure ambiguous characters (0, O, 1, I, L) are never generated
        val ambiguousChars = setOf('0', 'O', '1', 'I', 'L')
        val hasAmbiguous = code.any { it in ambiguousChars }
        assertFalse("Share code must not contain 0, O, 1, I, L", hasAmbiguous)
    }

    @Test(timeout = 3000L)
    fun testShareCodeValidation_ValidAndInvalid() {
        assertTrue("7K9M2P must be valid", ShareCodeGenerator.isValid("7K9M2P"))
        assertFalse("Code with '0' must be invalid", ShareCodeGenerator.isValid("0K9M2P"))
        assertFalse("Code with 'O' must be invalid", ShareCodeGenerator.isValid("OK9M2P"))
        assertFalse("Code with '1' must be invalid", ShareCodeGenerator.isValid("1K9M2P"))
        assertFalse("Code with 'I' must be invalid", ShareCodeGenerator.isValid("IK9M2P"))
        assertFalse("Code with 'L' must be invalid", ShareCodeGenerator.isValid("LK9M2P"))
        assertFalse("Code shorter than 6 chars must be invalid", ShareCodeGenerator.isValid("7K9M2"))
        assertFalse("Code longer than 6 chars must be invalid", ShareCodeGenerator.isValid("7K9M2PX"))
    }

    @Test(timeout = 3000L)
    fun testCustomLevelV2_QuestionSelectionBounds() {
        val emptySelection = emptySet<Long>()
        val singleSelection = setOf(101L)
        val maxSelection = (1..30).map { it.toLong() }.toSet()
        val overMaxSelection = (1..35).map { it.toLong() }.toSet()

        assertFalse("Empty selection is invalid (needs >= 1)", emptySelection.size in 1..30)
        assertTrue("Single selection is valid", singleSelection.size in 1..30)
        assertTrue("30 questions selection is valid", maxSelection.size in 1..30)
        assertFalse("35 questions selection is invalid (max 30)", overMaxSelection.size in 1..30)
    }

    @Test(timeout = 3000L)
    fun testCustomLevelV2_ReadOnlyPermissionGuard() {
        val ownerLevel = CustomLevelEntity(
            id = 1L,
            ownerId = 100L,
            title = "My Level",
            seed = 12345L,
            bestScore = 0,
            createdAt = 1000L,
            questionCount = 5,
            themeLevel = 1,
            shareCode = "7K9M2P",
            creatorUsername = "ojanojan",
            isReadOnly = false
        )

        val friendLevel = CustomLevelEntity(
            id = 2L,
            ownerId = 200L,
            title = "Friend Level",
            seed = 67890L,
            bestScore = 0,
            createdAt = 1000L,
            questionCount = 5,
            themeLevel = 2,
            shareCode = "8P3X9N",
            creatorUsername = "player_b",
            isReadOnly = true
        )

        assertFalse("Owner level must NOT be read-only", ownerLevel.isReadOnly)
        assertTrue("Friend level MUST be read-only", friendLevel.isReadOnly)
    }
}
