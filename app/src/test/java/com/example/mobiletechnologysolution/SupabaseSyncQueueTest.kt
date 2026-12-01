package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.db.SupabaseApiHelper
import com.example.mobiletechnologysolution.db.SyncQueueEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Unit Test Suite for Supabase JSON Response Parsing and Offline Sync Queue Data Structures.
 */
class SupabaseSyncQueueTest {

    @Test
    fun testParseQuestionsJson_ValidJsonArray() {
        val json = """
            [
                {"id":101,"owner_id":1,"text":"12 + 18","answer":30,"created_at":1000,"updated_at":1000},
                {"id":102,"owner_id":1,"text":"50 * 2","answer":100,"created_at":2000,"updated_at":2000}
            ]
        """.trimIndent()

        val list = SupabaseApiHelper.parseQuestionsJson(json)
        assertEquals(2, list.size)
        assertEquals(101L, list[0].id)
        assertEquals("12 + 18", list[0].text)
        assertEquals(30, list[0].answer)
    }

    @Test
    fun testSyncQueueEntity_DataModel() {
        val item = SyncQueueEntity(1L, "questions", "POST", "{\"id\":1}", 1000L)
        assertNotNull(item)
        assertEquals("questions", item.endpoint)
        assertEquals("POST", item.method)
    }
}
