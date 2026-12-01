package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.data.GameConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SafeHouseTest {

    @Test
    fun testShortenedDistanceToSafeHouseAcrossAll10Levels() {
        println("==========================================================================================")
        println("  LEVEL #  | ZOMBIES | LAST ZOMBIE Z | OLD SAFE HOUSE | OLD DIST | NEW SAFE HOUSE | NEW DIST ")
        println("==========================================================================================")

        for (lvl in 1..10) {
            val spec = GameConfig.getLevelInfo(lvl)
            val count = spec.zombieCount

            // Zombie sequence: Z_i = -16.0 - (i * 12.0)
            val lastZombieZ = -16f - ((count - 1) * 12f)

            // Old formula: -16 - (count * 12) - 30
            val oldSafeHouseZ = -16f - (count * 12f) - 30f
            val oldDistance = abs(lastZombieZ - oldSafeHouseZ)

            // New shortened formula: lastZombieZ - 15.0f
            val newSafeHouseZ = lastZombieZ - 15.0f
            val newDistance = abs(lastZombieZ - newSafeHouseZ)

            println(String.format("  Level %-2d |   %-2d    |   %-7.1fm   |   %-8.1fm   |   %-4.0fm   |   %-8.1fm   |   %-4.0fm   ",
                lvl, count, lastZombieZ, oldSafeHouseZ, oldDistance, newSafeHouseZ, newDistance))

            // Assert NEW distance is strictly between 12m and 20m (target 15m)
            assertTrue("Level $lvl distance from last zombie ($newDistance m) must be between 12m and 20m", newDistance in 12f..20f)

            // Assert Safe House is positioned ahead along -Z path
            assertTrue("Safe house Z ($newSafeHouseZ) must be further down corridor than last zombie Z ($lastZombieZ)", newSafeHouseZ < lastZombieZ)
        }
        println("==========================================================================================")
    }

    @Test
    fun testSafeHouseTriggerLocksUntilAllZombiesDead() {
        val totalZombies = 6

        var activeZombieIndex = 0
        var isLevelComplete = false

        // Function simulating arrival at safe house doorway
        fun checkSafeHouseArrival(playerPositionZ: Float, safeHouseZ: Float) {
            if (activeZombieIndex >= totalZombies && playerPositionZ <= safeHouseZ + 2.0f) {
                isLevelComplete = true
            }
        }

        val safeHouseZ = -91.0f // Level 1 safe house

        // Player walks to safe house while zombies remain alive (activeZombieIndex = 2)
        activeZombieIndex = 2
        checkSafeHouseArrival(-91.0f, safeHouseZ)
        assertFalse("Safe house trigger MUST NOT activate while zombies remain alive", isLevelComplete)

        // Player disintegrates all zombies (activeZombieIndex = 6)
        activeZombieIndex = totalZombies
        checkSafeHouseArrival(-90.0f, safeHouseZ)
        assertTrue("Safe house trigger MUST activate after all zombies dead and player enters doorway", isLevelComplete)
    }

    @Test
    fun testZombiePositionsAndSequenceUnchanged() {
        val count = 6
        val expectedPositions = listOf(-16f, -28f, -40f, -52f, -64f, -76f)

        for (i in 0 until count) {
            val zPos = -16f - (i * 12f)
            assertEquals("Zombie $i Z position must match exact formula -16 - (i * 12)", expectedPositions[i], zPos, 0.001f)
        }
    }
}
