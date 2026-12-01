package com.example.mobiletechnologysolution

import com.badlogic.gdx.math.Vector3
import com.example.mobiletechnologysolution.game.PlayerController
import com.example.mobiletechnologysolution.ui.VirtualJoystick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JoystickTest {

    @Test
    fun testJoystickDeadzone() {
        // Below 15% deadzone should return 0
        assertEquals("0.05 below 0.15 deadzone should be 0", 0f, VirtualJoystick.applyDeadzoneAndCurve(0.05f), 0.001f)
        assertEquals("-0.10 below 0.15 deadzone should be 0", 0f, VirtualJoystick.applyDeadzoneAndCurve(-0.10f), 0.001f)
    }

    @Test
    fun testJoystickDirection() {
        // Full drag UP should produce positive value (+1.0)
        val upValue = VirtualJoystick.applyDeadzoneAndCurve(1.0f)
        assertTrue("Drag UP should produce positive value", upValue > 0f)
        assertEquals("Full drag UP should produce 1.0", 1.0f, upValue, 0.001f)

        // Full drag DOWN should produce negative value (-1.0)
        val downValue = VirtualJoystick.applyDeadzoneAndCurve(-1.0f)
        assertTrue("Drag DOWN should produce negative value", downValue < 0f)
        assertEquals("Full drag DOWN should produce -1.0", -1.0f, downValue, 0.001f)
    }

    @Test
    fun testPlayerControllerForwardMovementAlignment() {
        val player = PlayerController()
        player.reset(0f, 0f, 0f)

        val camDir = Vector3(0f, 0f, -1f) // Camera looking into corridor
        val camRight = Vector3(1f, 0f, 0f) // Camera right

        val initialZ = player.position.z

        // Drag UP (joystickY = 1.0)
        player.update(
            delta = 0.1f,
            joystickX = 0.0f,
            joystickYInput = 1.0f,
            cameraDir = camDir,
            cameraRight = camRight,
            activeZombieZ = -9999f,
            invertY = false
        )

        val displacementZ = player.position.z - initialZ

        // Since camera faces -Z, moving forward means displacement is in -Z direction (dot product with camDir is positive)
        val displacementVec = Vector3(0f, 0f, displacementZ)
        val dotProduct = displacementVec.dot(camDir)

        assertTrue("Movement displacement must align with camera direction (dot product > 0)", dotProduct > 0f)
        assertEquals("Direction diagnostic name must be MAJU", "MAJU", player.movementDirectionName)
    }

    @Test
    fun testPlayerControllerStrafeMovementAlignment() {
        val player = PlayerController()
        player.reset(0f, 0f, 0f)

        val camDir = Vector3(0f, 0f, -1f)
        val camRight = Vector3(1f, 0f, 0f)

        val initialX = player.position.x

        // Drag RIGHT (joystickX = 1.0)
        player.update(
            delta = 0.1f,
            joystickX = 1.0f,
            joystickYInput = 0.0f,
            cameraDir = camDir,
            cameraRight = camRight,
            activeZombieZ = -9999f,
            invertY = false
        )

        val displacementX = player.position.x - initialX
        val displacementVec = Vector3(displacementX, 0f, 0f)
        val dotProduct = displacementVec.dot(camRight)

        assertTrue("Strafe displacement must align with camera right vector (dot product > 0)", dotProduct > 0f)
        assertEquals("Direction diagnostic name must be STRAFE KANAN", "STRAFE KANAN", player.movementDirectionName)
    }
}
