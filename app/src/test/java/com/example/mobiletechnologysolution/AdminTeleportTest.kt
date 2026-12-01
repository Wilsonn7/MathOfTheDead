package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.game.LevelLayout
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit Test Suite for Admin Teleport to Safe House Position Calculations.
 * Verifies that teleport destination points are properly computed from LevelLayout
 * for both Built-In Levels (1..10) and Custom Levels with 3 and 30 questions.
 */
class AdminTeleportTest {

    @Test
    fun testTeleportTarget_BuiltInLevel1() {
        val layout = LevelLayout.buildLevelLayout(1)
        val targetPos = layout.path.pointAt((layout.safeHouseProgress - 0.005f).coerceAtLeast(0f))
        val safeHouseDoor = layout.path.pointAt(layout.safeHouseProgress)

        assertNotNull(targetPos)
        assertNotNull(safeHouseDoor)
        assertTrue("Distance between teleport target and safe house doorway must be <= 5m", targetPos.dst(safeHouseDoor) <= 5.0f)
    }

    @Test
    fun testTeleportTarget_CustomLevel3Questions() {
        val layout = LevelLayout.buildCustomLayout(themeLevel = 1, count = 3, seed = 1000L)
        val targetPos = layout.path.pointAt((layout.safeHouseProgress - 0.005f).coerceAtLeast(0f))
        val safeHouseDoor = layout.path.pointAt(layout.safeHouseProgress)

        assertNotNull(targetPos)
        assertNotNull(safeHouseDoor)
        assertTrue("Distance between teleport target and safe house doorway must be <= 5m", targetPos.dst(safeHouseDoor) <= 5.0f)
    }

    @Test
    fun testTeleportTarget_CustomLevel30Questions() {
        val layout = LevelLayout.buildCustomLayout(themeLevel = 5, count = 30, seed = 2000L)
        val targetPos = layout.path.pointAt((layout.safeHouseProgress - 0.005f).coerceAtLeast(0f))
        val safeHouseDoor = layout.path.pointAt(layout.safeHouseProgress)

        assertNotNull(targetPos)
        assertNotNull(safeHouseDoor)
        assertTrue("Distance between teleport target and safe house doorway must be <= 5m", targetPos.dst(safeHouseDoor) <= 5.0f)
    }
}
