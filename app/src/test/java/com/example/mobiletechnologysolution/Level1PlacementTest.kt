package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.graphics.LevelModelSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Level1PlacementTest {

    @Test(timeout = 3000L)
    fun testLevel1PlacementProgressCondition_Produces20ValidPlacements() {
        val pathTotalLength = 120.0f // Level 1 total path length
        val maxProgressThreshold = pathTotalLength - 5.0f // 115.0m

        var validPlacementsCount = 0
        val placements = LevelModelSet.LEVEL_1_PLACEMENTS

        assertEquals("Level 1 must contain exactly 20 explicit placements", 20, placements.size)

        for (p in placements) {
            if (p.pathProgress < maxProgressThreshold) {
                validPlacementsCount++
            }
        }

        assertEquals("All 20 placements must satisfy pathProgress < totalLength - 5.0f", 20, validPlacementsCount)
        assertTrue("Valid placements count must be > 0", validPlacementsCount > 0)
    }
}
