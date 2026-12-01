package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.math.Vector3
import com.example.mobiletechnologysolution.data.GameConfig
import kotlin.math.abs

/**
 * Handles 3D Player movement, lateral sliding collision along LevelPath curves,
 * and restricts player advancement when an active zombie encounter is triggered.
 */
class PlayerController {

    val position = Vector3(0f, 0f, 0f)
    val velocity = Vector3()
    var isMoving: Boolean = false
        private set
    var movementDirectionName: String = "STATIONARY"
        private set

    fun reset(startX: Float = 0f, startY: Float = 0f, startZ: Float = 0f) {
        position.set(startX, startY, startZ)
        velocity.setZero()
        isMoving = false
        movementDirectionName = "STATIONARY"
    }

    /**
     * Updates player position along LevelPath curves with lateral sliding collision.
     */
    fun update(
        delta: Float,
        joystickX: Float,
        joystickYInput: Float,
        cameraDir: Vector3,
        cameraRight: Vector3,
        levelPath: LevelPath? = null,
        activeZombieProgress: Float = -9999f,
        activeZombieZ: Float = -9999f,
        invertY: Boolean = false
    ) {
        val joystickY = if (invertY) -joystickYInput else joystickYInput
        val effectiveZombieProgress = if (activeZombieProgress > -9000f) activeZombieProgress else activeZombieZ

        if (abs(joystickX) < 0.05f && abs(joystickY) < 0.05f) {
            velocity.setZero()
            isMoving = false
            movementDirectionName = "STATIONARY"
            return
        }

        isMoving = true
        val speed = GameConfig.DEFAULT_PLAYER_SPEED

        movementDirectionName = when {
            joystickY > 0.3f && abs(joystickX) < 0.3f -> "MAJU"
            joystickY < -0.3f && abs(joystickX) < 0.3f -> "MUNDUR"
            joystickX > 0.3f && abs(joystickY) < 0.3f -> "STRAFE KANAN"
            joystickX < -0.3f && abs(joystickY) < 0.3f -> "STRAFE KIRI"
            else -> "BERGERAK"
        }

        val flatDir = Vector3(cameraDir.x, 0f, cameraDir.z).nor()
        val flatRight = Vector3(cameraRight.x, 0f, cameraRight.z).nor()

        val moveVelocity = Vector3()
        moveVelocity.set(flatDir).scl(joystickY)
        moveVelocity.add(Vector3(flatRight).scl(joystickX))
        moveVelocity.scl(speed)

        val nextPosition = Vector3(position).add(moveVelocity.x * delta, 0f, moveVelocity.z * delta)

        if (levelPath != null) {
            val nextProj = levelPath.projectPlayer(nextPosition)

            // Encounter lock along path progress: block player if progress exceeds active zombie progress - 6.3m
            if (effectiveZombieProgress > -9000f) {
                val stopProgressThreshold = effectiveZombieProgress - 6.3f
                if (nextProj.progress > stopProgressThreshold) {
                    val currentProj = levelPath.projectPlayer(position)
                    if (currentProj.progress <= stopProgressThreshold) {
                        val clampedPathPoint = levelPath.pointAt(stopProgressThreshold)
                        val clampedOffset = nextProj.lateralOffset.coerceIn(-3.2f, 3.2f)
                        nextPosition.set(
                            clampedPathPoint.x + nextProj.right.x * clampedOffset,
                            position.y,
                            clampedPathPoint.z + nextProj.right.z * clampedOffset
                        )
                    }
                }
            }

            // Apply smooth lateral sliding collision along curves
            val clamped = levelPath.clampPlayerPosition(nextPosition, maxLateralOffset = 3.2f)
            position.set(clamped)
        } else {
            position.set(nextPosition)
        }
    }
}
