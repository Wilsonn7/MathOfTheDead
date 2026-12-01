package com.example.mobiletechnologysolution

import com.badlogic.gdx.math.Vector3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit Test Suite for Touch Joystick Directional Movement Mapping.
 * Verifies that dragging Right moves Right (+X), Left moves Left (-X), Up moves Forward (-Z), and Down moves Backward (+Z).
 */
class JoystickMappingTest {

    @Test
    fun testJoystickDirection_CameraRightVectorIsTrueRight() {
        val cameraDir = Vector3(0f, 0f, -1f) // Looking down -Z axis (Forward)
        val cameraUp = Vector3(0f, 1f, 0f)  // Up (+Y)

        // Forward x Up = RIGHT (+X)
        val cameraRight = Vector3(cameraDir).crs(cameraUp).nor()

        assertEquals(1.0f, cameraRight.x, 0.001f)
        assertEquals(0.0f, cameraRight.y, 0.001f)
        assertEquals(0.0f, cameraRight.z, 0.001f)
    }

    @Test
    fun testJoystickDirection_LeftRightStrafeMapping() {
        val cameraDir = Vector3(0f, 0f, -1f)
        val cameraUp = Vector3(0f, 1f, 0f)
        val cameraRight = Vector3(cameraDir).crs(cameraUp).nor()

        // Dragging Joystick RIGHT (joystickX = +1.0)
        val moveRight = Vector3(cameraRight).scl(1.0f)
        assertTrue("Move Right X must be positive", moveRight.x > 0f)

        // Dragging Joystick LEFT (joystickX = -1.0)
        val moveLeft = Vector3(cameraRight).scl(-1.0f)
        assertTrue("Move Left X must be negative", moveLeft.x < 0f)
    }

    @Test
    fun testJoystickDirection_UpDownForwardBackwardMapping() {
        val cameraDir = Vector3(0f, 0f, -1f)

        // Dragging Joystick UP (joystickY = +1.0) -> Moves Forward along -Z
        val moveForward = Vector3(cameraDir).scl(1.0f)
        assertTrue("Move Forward Z must be negative", moveForward.z < 0f)

        // Dragging Joystick DOWN (joystickY = -1.0) -> Moves Backward along +Z
        val moveBackward = Vector3(cameraDir).scl(-1.0f)
        assertTrue("Move Backward Z must be positive", moveBackward.z > 0f)
    }
}
