package com.example.mobiletechnologysolution

import com.badlogic.gdx.math.Vector3
import com.example.mobiletechnologysolution.game.LevelLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class LevelPathTest {

    @Test
    fun testLevelPathLayoutsAcrossAll10Levels() {
        println("=========================================================================================================")
        println("  LEVEL # | ZOMBIES | TOTAL LENGTH | TURNS | INTERSECTIONS | AREAS | LAST ZOMBIE PROGRESS | SAFE HOUSE PROGRESS ")
        println("=========================================================================================================")

        for (lvl in 1..10) {
            val layout = LevelLayout.buildLevelLayout(lvl)
            val path = layout.path

            val count = layout.zombieProgresses.size
            val lastZombieProgress = layout.zombieProgresses.last()
            val safeHouseProgress = layout.safeHouseProgress
            val distToSafeHouse = safeHouseProgress - lastZombieProgress

            println(String.format("  Level %-2d|   %-2d    |   %-7.1fm   |  %-2d   |       %-2d      |   %-2d  |       %-7.1fm       |      %-7.1fm       ",
                lvl, count, path.totalLength, layout.turnsCount, layout.intersectionsCount, layout.areasCount, lastZombieProgress, safeHouseProgress))

            // Assertions
            assertTrue("Total path length (${path.totalLength}m) must be > safe house progress (${safeHouseProgress}m)", path.totalLength > safeHouseProgress)
            assertEquals("Distance from last zombie to safe house must be exactly 15m", 15.0f, distToSafeHouse, 0.01f)
            assertTrue("Turns count must be >= 3", layout.turnsCount >= 3)
            assertTrue("Intersections count must be >= 1", layout.intersectionsCount >= 1)
        }
        println("=========================================================================================================")
    }

    @Test
    fun testLevelPathPlayerProjectionAndSlidingCollision() {
        val layout = LevelLayout.buildLevelLayout(1)
        val path = layout.path

        // Test Point at progress s = 30m
        val pathPoint = path.pointAt(30f)
        val rightVec = path.projectPlayer(pathPoint).right

        // Offset player laterally by 10m to the right (outside 4m path half-width)
        val offPathPlayerPos = Vector3(pathPoint).add(Vector3(rightVec).scl(10f))

        val proj = path.projectPlayer(offPathPlayerPos)
        assertEquals("Projected progress should be approx 30m", 30f, proj.progress, 0.5f)
        assertEquals("Lateral offset should be approx +10m", 10f, proj.lateralOffset, 0.5f)

        // Test Lateral Sliding Collision Clamping
        val clampedPos = path.clampPlayerPosition(offPathPlayerPos, maxLateralOffset = 3.2f)
        val clampedProj = path.projectPlayer(clampedPos)

        assertTrue("Clamped lateral offset must be <= 3.2m", abs(clampedProj.lateralOffset) <= 3.201f)
        assertEquals("Clamped progress must remain at approx 30m", 30f, clampedProj.progress, 0.5f)
    }
}
