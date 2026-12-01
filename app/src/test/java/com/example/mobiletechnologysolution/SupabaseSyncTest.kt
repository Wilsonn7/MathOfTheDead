package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.db.QuestionEntity
import com.example.mobiletechnologysolution.db.SupabaseConfig
import com.example.mobiletechnologysolution.db.UserEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Unit Test Suite verifying Supabase Config Credentials and Data Serialization Payload format.
 */
class SupabaseSyncTest {

    @Test
    fun testSupabaseConfig_ValidURLAndKeyFormat() {
        assertNotNull(SupabaseConfig.SUPABASE_URL)
        assertNotNull(SupabaseConfig.SUPABASE_ANON_KEY)
        assertEquals("https://veknkhpfuuctpnibnsdo.supabase.co", SupabaseConfig.SUPABASE_URL)
        assertEquals("https://veknkhpfuuctpnibnsdo.supabase.co/rest/v1", SupabaseConfig.SUPABASE_REST_URL)
        assertEquals("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZla25raHBmdXVjdHBuaWJuc2RvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTQ5MjgxMDgsImV4cCI6MjExMDUwNDEwOH0.WmunNCJyw5-PR75RhOs3NRxOLLN06PXdPnN-YuU-KFk", SupabaseConfig.SUPABASE_ANON_KEY)
    }

    @Test
    fun testUserEntity_SerializationDataFormat() {
        val user = UserEntity(1L, "dosen_math", "hash123", "salt123", 1000L)
        assertEquals(1L, user.id)
        assertEquals("dosen_math", user.username)
        assertEquals("hash123", user.passwordHash)
    }

    @Test
    fun testQuestionEntity_SerializationDataFormat() {
        val q = QuestionEntity(5L, 1L, "34 + 24", 58, 2000L, 2000L)
        assertEquals(5L, q.id)
        assertEquals(1L, q.ownerId)
        assertEquals("34 + 24", q.text)
        assertEquals(58, q.answer)
    }
}
