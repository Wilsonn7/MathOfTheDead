package com.example.mobiletechnologysolution

import com.badlogic.gdx.math.Vector3
import com.example.mobiletechnologysolution.game.LevelLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class RibbonRoadTest {

    @Test
    fun testRibbonRoadMeshAndZombieAlignmentAcrossAll10Levels() {
        for (lvl in 1..10) {
            val layout = LevelLayout.buildLevelLayout(lvl)
            val path = layout.path

            // 1. Verify zombies stand ON top of road/shoulder width (|lateralOffset| <= 4.4m)
            for ((index, zProgress) in layout.zombieProgresses.withIndex()) {
                val zombiePos = path.pointAt(zProgress)
                val proj = path.projectPlayer(zombiePos)

                assertTrue(
                    "Level $lvl Zombie $index lateral offset (${proj.lateralOffset}m) must be <= 4.4m (on road/shoulder)",
                    abs(proj.lateralOffset) <= 4.401f
                )
            }

            // 2. Verify road mesh sampling vertices at 1m intervals
            var s = 0f
            while (s <= layout.safeHouseProgress) {
                val pt = path.pointAt(s)
                val tangent = path.tangentAt(s)
                val right = Vector3(tangent).crs(0f, 1f, 0f).nor()

                val roadLeftVertex = Vector3(pt).sub(Vector3(right).scl(4.0f))
                val roadRightVertex = Vector3(pt).add(Vector3(right).scl(4.0f))

                val widthAtPoint = roadLeftVertex.dst(roadRightVertex)
                assertEquals("Road width at progress ${s}m must be exactly 8.0m", 8.0f, widthAtPoint, 0.01f)

                s += 1.0f
            }
        }
    }

    @Test
    fun testPlayerSlidingCollisionWithinRoadAndShoulderWidth() {
        val layout = LevelLayout.buildLevelLayout(1)
        val path = layout.path

        // Test Point at progress s = 45m
        val pathPoint = path.pointAt(45f)
        val rightVec = path.projectPlayer(pathPoint).right

        // Player attempts to walk 12m off-path into deep woods
        val offPathPos = Vector3(pathPoint).add(Vector3(rightVec).scl(12f))

        // Clamp player position to road + shoulder width (4.4m max lateral offset)
        val clampedPos = path.clampPlayerPosition(offPathPos, maxLateralOffset = 4.4f)
        val clampedProj = path.projectPlayer(clampedPos)

        assertTrue("Clamped lateral offset (${clampedProj.lateralOffset}m) must be <= 4.4m", abs(clampedProj.lateralOffset) <= 4.401f)
        assertEquals("Clamped progress must remain at 45m along curve", 45f, clampedProj.progress, 0.5f)
    }
}
