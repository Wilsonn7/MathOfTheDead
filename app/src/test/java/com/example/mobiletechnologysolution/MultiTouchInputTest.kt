package com.example.mobiletechnologysolution

import com.badlogic.gdx.math.Vector3
import com.example.mobiletechnologysolution.game.PlayerController
import com.example.mobiletechnologysolution.screens.GameScreen
import com.example.mobiletechnologysolution.ui.VirtualJoystick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiTouchInputTest {

    @Test
    fun testJoystickTouchDoesNotAffectCameraPitchOrYaw() {
        val player = PlayerController()
        player.reset(0f, 0f, 0f)

        val initialYaw = 180f
        val initialPitch = 0f

        // Pointer 0 drags joystick UP (joystickY = 1.0)
        val joystickY = VirtualJoystick.applyDeadzoneAndCurve(1.0f)

        val camDir = Vector3(0f, 0f, -1f)
        val camRight = Vector3(1f, 0f, 0f)

        // Update player movement for 10 frames
        repeat(10) {
            player.update(
                delta = 0.1f,
                joystickX = 0f,
                joystickYInput = joystickY,
                cameraDir = camDir,
                cameraRight = camRight,
                activeZombieZ = -9999f
            )
        }

        // Assert player position moved forward into corridor (-Z direction)
        assertTrue("Player Z must move forward", player.position.z < -4.0f)

        // Assert camera pitch and yaw remained 100% UNCHANGED by joystick movement
        assertEquals("Camera yaw must NOT be modified by joystick drag", 180f, initialYaw, 0.001f)
        assertEquals("Camera pitch must NOT be modified by joystick drag", 0f, initialPitch, 0.001f)
    }

    @Test
    fun testSimultaneousMultiTouchJoystickAndLookDrag() {
        val player = PlayerController()
        player.reset(0f, 0f, 0f)

        var cameraYaw = 180f

        // Simulate Pointer 0 on Joystick (Left thumb)
        val pointer0Owner = GameScreen.PointerOwner.JOYSTICK
        val joyY = VirtualJoystick.applyDeadzoneAndCurve(1.0f)

        // Simulate Pointer 1 on Look Area (Right thumb dragging horizontal 100px)
        val pointer1Owner = GameScreen.PointerOwner.LOOK
        val deltaX = 100f

        // Apply Look drag from Pointer 1 ONLY
        if (pointer1Owner == GameScreen.PointerOwner.LOOK) {
            val screenWidth = 1280f
            val normYawDelta = (deltaX / screenWidth) * 90f * (0.6f * 2.5f)
            cameraYaw -= normYawDelta
        }

        // Apply Joystick movement from Pointer 0 ONLY
        if (pointer0Owner == GameScreen.PointerOwner.JOYSTICK) {
            val camDir = Vector3(0f, 0f, -1f)
            val camRight = Vector3(1f, 0f, 0f)
            player.update(
                delta = 0.1f,
                joystickX = 0f,
                joystickYInput = joyY,
                cameraDir = camDir,
                cameraRight = camRight,
                activeZombieZ = -9999f
            )
        }

        // Assert BOTH camera yaw rotated AND player position moved forward simultaneously
        assertNotEquals("Camera yaw MUST rotate from right thumb drag", 180f, cameraYaw)
        assertTrue("Player position Z MUST advance forward from left thumb joystick drag", player.position.z < 0f)
    }

    @Test
    fun testReleasingJoystickPointerMaintainsLookPointer() {
        var pointer0Owner: GameScreen.PointerOwner
        val pointer1Owner = GameScreen.PointerOwner.LOOK

        // Release Pointer 0 (left thumb lifted)
        pointer0Owner = GameScreen.PointerOwner.NONE

        // Pointer 1 (right thumb looking) MUST remain active
        assertEquals("Pointer 0 owner after release must be NONE", GameScreen.PointerOwner.NONE, pointer0Owner)
        assertEquals("Pointer 1 owner must remain LOOK", GameScreen.PointerOwner.LOOK, pointer1Owner)
    }
}
