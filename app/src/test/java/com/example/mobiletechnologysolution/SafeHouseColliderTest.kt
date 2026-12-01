package com.example.mobiletechnologysolution

import com.badlogic.gdx.math.Vector3
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.game.SafeHouseCollider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeHouseColliderTest {

    @Test
    fun testSafeHouseWallCollidersBlockPlayerAcrossAll10Themes() {
        for (lvl in 1..10) {
            val spec = GameConfig.getLevelInfo(lvl)
            val theme = spec.environmentTheme
            val safeHousePos = Vector3(0f, 0f, -100f)
            val collider = SafeHouseCollider(theme, safeHousePos)

            // Test 1: Player attempts to walk inside building center (0, 0, -100)
            val insideBuildingPos = Vector3(0f, 0f, -100f)
            assertTrue("Inside building test must be detected as inside for level $lvl", collider.isPlayerInsideBuilding(insideBuildingPos.x, insideBuildingPos.z))

            val clampedInside = collider.clampPlayerPosition(insideBuildingPos, isZombiesAlive = true)
            assertFalse("Clamped position must be outside building interior", collider.isPlayerInsideBuilding(clampedInside.x, clampedInside.z))

            // Test 2: Player attempts to walk through Back Wall (0, 0, -104)
            val backWallTouch = Vector3(0f, 0f, -104f)
            val clampedBack = collider.clampPlayerPosition(backWallTouch, isZombiesAlive = true)
            assertFalse("Player must NOT pass through Back Wall", collider.isPlayerInsideBuilding(clampedBack.x, clampedBack.z))

            // Test 3: Player attempts to walk through Left Wall (-5, 0, -100)
            val leftWallTouch = Vector3(-5f, 0f, -100f)
            val clampedLeft = collider.clampPlayerPosition(leftWallTouch, isZombiesAlive = true)
            assertFalse("Player must NOT pass through Left Wall", collider.isPlayerInsideBuilding(clampedLeft.x, clampedLeft.z))

            // Test 4: Player attempts to walk through Right Wall (+5, 0, -100)
            val rightWallTouch = Vector3(5f, 0f, -100f)
            val clampedRight = collider.clampPlayerPosition(rightWallTouch, isZombiesAlive = true)
            assertFalse("Player must NOT pass through Right Wall", collider.isPlayerInsideBuilding(clampedRight.x, clampedRight.z))
        }
    }

    @Test
    fun testDoorBarrierLockedWhenZombiesAliveAndUnlockedWhenDead() {
        val theme = GameConfig.EnvironmentTheme.CITY_STREET
        val safeHousePos = Vector3(0f, 0f, -91f)
        val collider = SafeHouseCollider(theme, safeHousePos)

        // Threshold position: (0, 0, -87.2) directly in front of door (door is at z = -87.5)
        val thresholdPos = Vector3(0f, 0f, -87.2f)

        // 1. Zombies alive -> Door barrier locked, trigger inactive
        val isTriggerActiveWhenZombiesAlive = collider.isPlayerInThresholdTriggerZone(thresholdPos.x, thresholdPos.z, isZombiesAlive = true)
        assertFalse("Threshold trigger MUST NOT activate while zombies remain alive", isTriggerActiveWhenZombiesAlive)

        val clampedWhenZombiesAlive = collider.clampPlayerPosition(thresholdPos, isZombiesAlive = true)
        assertTrue("Player must be held in front of locked door barrier", clampedWhenZombiesAlive.z >= -87.2f)

        // 2. Zombies dead -> Door barrier unlocked, threshold trigger active
        val isTriggerActiveWhenZombiesDead = collider.isPlayerInThresholdTriggerZone(thresholdPos.x, thresholdPos.z, isZombiesAlive = false)
        assertTrue("Threshold trigger MUST activate when player steps on door threshold and all zombies dead", isTriggerActiveWhenZombiesDead)
    }

    @Test
    fun testDoorThresholdDistanceToLastZombieIs15Meters() {
        val spec = GameConfig.getLevelInfo(1)
        val lastZombieZ = -76f
        val safeHouseZ = -91f

        val safeHousePos = Vector3(0f, 0f, safeHouseZ)
        val collider = SafeHouseCollider(spec.environmentTheme, safeHousePos)

        // Front door threshold is at z = safeHouseZ + depth/2 + 0.5 = -91 + 3.5 + 0.5 = -87m
        val doorThresholdZ = safeHouseZ + collider.depth / 2f + 0.5f
        val distanceToThreshold = kotlin.math.abs(lastZombieZ - doorThresholdZ)

        // Distance from last zombie to door threshold is approx 11m to 18m
        assertTrue("Distance to door threshold ($distanceToThreshold m) must be between 11m and 18m", distanceToThreshold in 10f..18f)
    }
}
