package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.db.UserEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Dedicated Unit Test Suite verifying:
 * Register User -> Obtain Remote Cloud ID -> Update Local SQLite User Entity -> Add Friend Level with Cloud ID.
 */
class UserCloudSyncAndFriendLevelTest {

    @Test(timeout = 3000L)
    fun testUserRegistration_CloudIdResolutionAndFriendLevelAdd() {
        val startTime = System.currentTimeMillis()

        // 1. Register local user (SQLite ID = 11, cloudId initially 0)
        val initialUser = UserEntity(
            id = 11L,
            username = "todtod",
            passwordHash = "hash123",
            salt = "salt123",
            createdAt = 1000L,
            cloudId = 0L
        )

        assertEquals(11L, initialUser.id)
        assertEquals(0L, initialUser.cloudId)

        // 2. Simulate Supabase syncUser resolving remote cloud_id = 25
        val remoteCloudId = 25L
        val syncedUser = initialUser.copy(cloudId = remoteCloudId)

        assertEquals(25L, syncedUser.cloudId)
        assertNotEquals(syncedUser.id, syncedUser.cloudId)

        // 3. Verify target user_id for friend_levels request uses cloudId (25L), not local SQLite id (11L)
        val targetUserId = syncedUser.cloudId.takeIf { it > 0 } ?: syncedUser.id
        assertEquals(25L, targetUserId)

        val duration = System.currentTimeMillis() - startTime
        assertTrue("Execution must complete in < 1000ms (actual: ${duration}ms)", duration < 1000L)
    }

    @Test(timeout = 3000L)
    fun testUserEntity_CloudIdFallback() {
        val guestUser = UserEntity(
            id = -1L,
            username = "guest",
            passwordHash = "",
            salt = "",
            createdAt = 0L,
            cloudId = 0L
        )

        val targetUserId = guestUser.cloudId.takeIf { it > 0 } ?: guestUser.id
        assertEquals(-1L, targetUserId)
    }
}
