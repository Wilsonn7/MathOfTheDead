package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.math.Vector3
import com.example.mobiletechnologysolution.data.GameConfig
import kotlin.math.abs

/**
 * Safe House Wall Collider and Door Threshold Trigger Manager.
 * Features widened door gap clearance (doorWidth + 0.6m) and single-step depenetration
 * eliminating player door jitter and push-right artifacts.
 */
class SafeHouseCollider(
    val theme: GameConfig.EnvironmentTheme,
    val centerPos: Vector3
) {

    data class AABB(
        val minX: Float, val maxX: Float,
        val minZ: Float, val maxZ: Float,
        val isDoorBarrier: Boolean = false
    ) {
        fun contains(x: Float, z: Float): Boolean {
            return x in minX..maxX && z in minZ..maxZ
        }
    }

    private val bounds = SafeHouseFactory.getBuildingBounds(theme)

    val width = bounds.width
    val depth = bounds.depth
    val doorWidth = bounds.doorWidth

    // Widened door gap for smooth threshold entry (doorWidth + 0.6m)
    val doorGapWidth = doorWidth + 0.6f

    // Building Wall Colliders centered at centerPos
    val backWall = AABB(
        minX = centerPos.x - width / 2f,
        maxX = centerPos.x + width / 2f,
        minZ = centerPos.z - depth / 2f - 0.5f,
        maxZ = centerPos.z - depth / 2f + 0.5f
    )

    val leftWall = AABB(
        minX = centerPos.x - width / 2f - 0.5f,
        maxX = centerPos.x - width / 2f + 0.5f,
        minZ = centerPos.z - depth / 2f,
        maxZ = centerPos.z + depth / 2f
    )

    val rightWall = AABB(
        minX = centerPos.x + width / 2f - 0.5f,
        maxX = centerPos.x + width / 2f + 0.5f,
        minZ = centerPos.z - depth / 2f,
        maxZ = centerPos.z + depth / 2f
    )

    val frontWallLeft = AABB(
        minX = centerPos.x - width / 2f,
        maxX = centerPos.x - doorGapWidth / 2f,
        minZ = centerPos.z + depth / 2f - 0.5f,
        maxZ = centerPos.z + depth / 2f + 0.5f
    )

    val frontWallRight = AABB(
        minX = centerPos.x + doorGapWidth / 2f,
        maxX = centerPos.x + width / 2f,
        minZ = centerPos.z + depth / 2f - 0.5f,
        maxZ = centerPos.z + depth / 2f + 0.5f
    )

    val doorBarrier = AABB(
        minX = centerPos.x - doorGapWidth / 2f,
        maxX = centerPos.x + doorGapWidth / 2f,
        minZ = centerPos.z + depth / 2f - 0.4f,
        maxZ = centerPos.z + depth / 2f + 0.4f,
        isDoorBarrier = true
    )

    // Door Threshold Trigger Zone (directly in front of front door)
    val triggerZone = AABB(
        minX = centerPos.x - doorWidth / 2f - 0.5f,
        maxX = centerPos.x + doorWidth / 2f + 0.5f,
        minZ = centerPos.z + depth / 2f + 0.1f,
        maxZ = centerPos.z + depth / 2f + 2.0f
    )

    val wallColliders = listOf(backWall, leftWall, rightWall, frontWallLeft, frontWallRight)

    fun isPlayerInsideBuilding(x: Float, z: Float): Boolean {
        val minX = centerPos.x - width / 2f
        val maxX = centerPos.x + width / 2f
        val minZ = centerPos.z - depth / 2f
        val maxZ = centerPos.z + depth / 2f
        return x in minX..maxX && z in minZ..maxZ
    }

    fun isPlayerInThresholdTriggerZone(x: Float, z: Float, isZombiesAlive: Boolean): Boolean {
        if (isZombiesAlive) return false
        return triggerZone.contains(x, z)
    }

    /**
     * Applies smooth sliding collision against safe house walls and locked door barrier
     * with single-step depenetration to prevent jittering or rightward pushing.
     */
    fun clampPlayerPosition(playerPos: Vector3, isZombiesAlive: Boolean): Vector3 {
        val targetX = playerPos.x
        var targetZ = playerPos.z

        val inThresholdLane = abs(targetX - centerPos.x) <= doorGapWidth / 2f

        // Prevent player from entering building interior
        if (isPlayerInsideBuilding(targetX, targetZ)) {
            targetZ = centerPos.z + depth / 2f + 0.6f
        }

        if (inThresholdLane) {
            // Player is walking straight into door threshold
            if (isZombiesAlive && doorBarrier.contains(targetX, targetZ)) {
                // Hold player in front of locked door smoothly
                targetZ = doorBarrier.maxZ + 0.3f
            }
        } else {
            // Player is hitting side walls
            val collidersToTest = wallColliders
            for (col in collidersToTest) {
                if (col.contains(targetX, targetZ)) {
                    if (abs(targetZ - col.minZ) < abs(targetZ - col.maxZ)) {
                        targetZ = col.minZ - 0.3f
                    } else {
                        targetZ = col.maxZ + 0.3f
                    }
                }
            }
        }

        return Vector3(targetX, playerPos.y, targetZ)
    }
}
