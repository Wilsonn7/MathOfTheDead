package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.db.QuestionEntity
import com.example.mobiletechnologysolution.db.SupabaseApiHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Dedicated Unit Test Suite for Questions Table Supabase REST API JSON Parsing & Endpoint Request Generation.
 */
class QuestionsSyncTest {

    @Test
    fun testParseRemoteUserId_ExtractsCorrectId() {
        val json = """[{"id":3}]"""
        val userId = SupabaseApiHelper.parseRemoteUserIdJson(json)
        assertNotNull(userId)
        assertEquals(3L, userId)
    }

    @Test
    fun testParseQuestionsJson_ParsesMultipleQuestions() {
        val json = """
            [
                {"id":101,"owner_id":3,"text":"5-6","answer":-1,"created_at":1000,"updated_at":1000},
                {"id":102,"owner_id":3,"text":"2*3","answer":6,"created_at":2000,"updated_at":2000},
                {"id":103,"owner_id":3,"text":"8+9","answer":17,"created_at":3000,"updated_at":3000}
            ]
        """.trimIndent()

        val questions = SupabaseApiHelper.parseQuestionsJson(json)
        assertEquals(3, questions.size)

        assertEquals("5-6", questions[0].text)
        assertEquals(-1, questions[0].answer)

        assertEquals("2*3", questions[1].text)
        assertEquals(6, questions[1].answer)

        assertEquals("8+9", questions[2].text)
        assertEquals(17, questions[2].answer)
    }

    @Test
    fun testQuestionEntity_Validation() {
        val q = QuestionEntity(101L, 3L, "5-6", -1, 1000L, 1000L)
        assertEquals(101L, q.id)
        assertEquals(3L, q.ownerId)
        assertEquals("5-6", q.text)
        assertEquals(-1, q.answer)
    }
}
