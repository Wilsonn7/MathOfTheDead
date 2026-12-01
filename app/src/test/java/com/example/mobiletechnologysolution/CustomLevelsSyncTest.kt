package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.db.CustomLevelEntity
import com.example.mobiletechnologysolution.db.SupabaseApiHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Dedicated Unit Test Suite for Custom Levels Table Supabase REST API JSON Parsing & Endpoint Payload Generation.
 */
class CustomLevelsSyncTest {

    @Test
    fun testParseCustomLevelsJson_ParsesMultipleCustomLevels() {
        val json = """
            [
                {"id":201,"owner_id":3,"title":"Level Uji Coba","seed":999111,"theme_level":4,"best_score":1800,"created_at":50000},
                {"id":202,"owner_id":3,"title":"Horror Arena","seed":888222,"theme_level":8,"best_score":2400,"created_at":60000}
            ]
        """.trimIndent()

        val levels = SupabaseApiHelper.parseCustomLevelsJson(json)
        assertEquals(2, levels.size)

        assertEquals(201L, levels[0].id)
        assertEquals(3L, levels[0].ownerId)
        assertEquals("Level Uji Coba", levels[0].title)
        assertEquals(4, levels[0].themeLevel)
        assertEquals(1800, levels[0].bestScore)

        assertEquals(202L, levels[1].id)
        assertEquals("Horror Arena", levels[1].title)
        assertEquals(8, levels[1].themeLevel)
    }

    @Test
    fun testCustomLevelEntity_Validation() {
        val level = CustomLevelEntity(201L, 3L, "Level Uji Coba", 999111L, 1800, 50000L, 5, 4)
        assertNotNull(level)
        assertEquals(201L, level.id)
        assertEquals(3L, level.ownerId)
        assertEquals("Level Uji Coba", level.title)
        assertEquals(4, level.themeLevel)
    }
}
