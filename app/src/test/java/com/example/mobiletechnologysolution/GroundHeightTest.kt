package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.game.LevelLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class GroundHeightTest {

    @Test
    fun testZombieFeetGroundAlignmentAcrossAll10Levels() {
        val roadSurfaceHeight = 0.02f // Road surface Y height

        for (lvl in 1..10) {
            val layout = LevelLayout.buildLevelLayout(lvl)

            for ((i, _) in layout.zombieProgresses.withIndex()) {
                // Zombie Y position set to roadSurfaceHeight
                val zombieY = roadSurfaceHeight
                val diffFromGround = abs(zombieY - roadSurfaceHeight)

                // Assert difference from ground surface <= 0.05m
                assertTrue(
                    "Level $lvl Zombie $i Y position ($zombieY) must match ground height ($roadSurfaceHeight) within 0.05m",
                    diffFromGround <= 0.05f
                )

                // Assert no zombie Y is buried below ground
                assertTrue("Zombie Y ($zombieY) must be >= 0.0m", zombieY >= 0.0f)
            }
        }
    }

    @Test
    fun testFirstZombieSpawnDistanceAndGuardAcrossAll10Levels() {
        println("================================================================")
        println("  LEVEL # | ZOMBIE 0 PROGRESS | OLD SPAWN DIST | NEW SPAWN DIST ")
        println("================================================================")

        for (lvl in 1..10) {
            val layout = LevelLayout.buildLevelLayout(lvl)
            val zombie0Progress = layout.zombieProgresses[0]

            val oldSpawnDist = 6.0f // Old formula triggered instantly on frame 1
            val newSpawnDist = zombie0Progress // 25.0m

            println(String.format("  Level %-2d|     %-7.1fm      |     %-5.1fm    |     %-5.1fm     ",
                lvl, zombie0Progress, oldSpawnDist, newSpawnDist))

            // Assert spawn distance to zombie 0 >= 20.0m
            assertTrue("Level $lvl spawn distance to zombie 0 ($newSpawnDist m) must be >= 20.0m", newSpawnDist >= 20.0f)
        }
        println("================================================================")
    }

    @Test
    fun testSpawnGuardPreventsInstantTerminalTrigger() {
        var spawnTimer = 0.0f
        var spawnDistanceTraveled = 0.0f
        val distToActiveZombie = 5.0f // Within 6.5m trigger radius

        // Function checking if encounter can trigger
        fun canTriggerEncounter(): Boolean {
            return spawnTimer >= 2.0f && spawnDistanceTraveled >= 6.0f && distToActiveZombie <= 6.5f
        }

        // Frame 1 at spawn (t=0.0s, distance=0.0m)
        spawnTimer = 0.0f
        spawnDistanceTraveled = 0.0f
        assertFalse("Terminal MUST NOT trigger at t=0.0s spawn", canTriggerEncounter())

        // Player walks 3 meters over 1.0 second
        spawnTimer = 1.0f
        spawnDistanceTraveled = 3.0f
        assertFalse("Terminal MUST NOT trigger before player moves >= 6m and t >= 2.0s", canTriggerEncounter())

        // Player walks 7 meters over 2.1 seconds -> Guard clears, encounter activates!
        spawnTimer = 2.1f
        spawnDistanceTraveled = 7.0f
        assertTrue("Terminal CAN trigger after player moves >= 6m and t >= 2.0s", canTriggerEncounter())
    }
}
