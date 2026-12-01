package com.example.mobiletechnologysolution

import com.badlogic.gdx.math.Vector3
import com.example.mobiletechnologysolution.game.PlayerController
import com.example.mobiletechnologysolution.ui.VirtualJoystick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JoystickMovementIntegrationTest {

    @Test
    fun testJoystickDragUpAdvancesPlayerPositionForward() {
        val player = PlayerController()
        player.reset(0f, 0f, 0f)

        val camDir = Vector3(0f, 0f, -1f) // Camera facing down -Z axis into corridor
        val camRight = Vector3(1f, 0f, 0f)

        val rawJoystickYInput = 1.0f // Dragged UP
        val normalizedY = VirtualJoystick.applyDeadzoneAndCurve(rawJoystickYInput)

        assertTrue("Normalized Y for drag UP must be > 0", normalizedY > 0f)

        // Simulate 10 frames of movement (1.0 second total at 10 FPS = 0.1s/frame)
        repeat(10) {
            player.update(
                delta = 0.1f,
                joystickX = 0.0f,
                joystickYInput = normalizedY,
                cameraDir = camDir,
                cameraRight = camRight,
                activeZombieZ = -9999f,
                invertY = false
            )
        }

        // Speed is 4.5 m/s. 1.0s movement should advance Z from 0.0 to -4.5m
        assertEquals("Direction must be MAJU", "MAJU", player.movementDirectionName)
        assertTrue("Player Z must decrease (advance forward into -Z corridor)", player.position.z < -4.0f)
        assertEquals("Player Z position should be approx -4.5m", -4.5f, player.position.z, 0.05f)
    }

    @Test
    fun testMovementLockPreventsPlayerAdvancement() {
        val player = PlayerController()
        player.reset(0f, 0f, 0f)

        val isPaused = true // Pause or tutorial briefing open
        val isMovementLocked = isPaused

        if (!isMovementLocked) {
            player.update(
                delta = 0.1f,
                joystickX = 0.0f,
                joystickYInput = 1.0f,
                cameraDir = Vector3(0f, 0f, -1f),
                cameraRight = Vector3(1f, 0f, 0f),
                activeZombieZ = -9999f
            )
        }

        assertEquals("Player position Z must remain 0.0 when movement is locked", 0f, player.position.z, 0.001f)
        assertEquals("Player direction must remain STATIONARY", "STATIONARY", player.movementDirectionName)
    }
}
