package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.db.SupabaseApiHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Dedicated Unit Test Suite for Friend Levels REST API JSON Parsing.
 * Proves that sample JSON responses combining friend_levels, custom_levels, users, and level_questions
 * construct FriendLevelEntity list cleanly under 3 seconds.
 */
class FriendLevelsParsingTest {

    @Test(timeout = 3000L)
    fun testParseFriendLevelsJson_ValidCombinedJson() {
        val sampleJson = """
            [
                {
                    "id": 1,
                    "user_id": 5,
                    "level_id": 22,
                    "added_at": 1728000000,
                    "best_score": 1500,
                    "custom_levels": {
                        "id": 22,
                        "owner_id": 3,
                        "title": "Level Sonson",
                        "seed": 999111,
                        "theme_level": 4,
                        "share_code": "Z5ZUVS",
                        "users": {
                            "username": "sonson"
                        },
                        "level_questions": [
                            {"position": 0, "questions": {"text": "5+5", "answer": 10}},
                            {"position": 1, "questions": {"text": "2*3", "answer": 6}},
                            {"position": 2, "questions": {"text": "8-2", "answer": 6}}
                        ]
                    }
                }
            ]
        """.trimIndent()

        val friendLevels = SupabaseApiHelper.parseFriendLevelsJson(sampleJson)
        assertEquals(1, friendLevels.size)

        val item = friendLevels[0]
        assertEquals(1L, item.id)
        assertEquals(5L, item.userId)
        assertEquals(22L, item.levelId)
        assertEquals(1500, item.bestScore)

        val customLvl = item.customLevel
        assertNotNull(customLvl)
        assertEquals("Level Sonson", customLvl?.title)
        assertEquals("sonson", customLvl?.creatorUsername)
        assertEquals("Z5ZUVS", customLvl?.shareCode)
        assertEquals(3, customLvl?.questionCount)
        assertEquals(3, item.questions.size)
        assertTrue(customLvl?.isReadOnly == true)
    }

    @Test(timeout = 3000L)
    fun testParseFriendLevelsJson_HandlesDeletedOriginalLevel() {
        val sampleJson = """
            [
                {
                    "id": 2,
                    "user_id": 5,
                    "level_id": 99,
                    "added_at": 1728000000,
                    "best_score": 0,
                    "custom_levels": null
                }
            ]
        """.trimIndent()

        val friendLevels = SupabaseApiHelper.parseFriendLevelsJson(sampleJson)
        assertEquals(1, friendLevels.size)

        val item = friendLevels[0]
        assertEquals(99L, item.levelId)
        assertNull("Deleted custom level must parse customLevel as null", item.customLevel)
        assertTrue("Questions list must be empty for deleted level", item.questions.isEmpty())
    }
}
