package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.PerspectiveCamera
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Vector3

/**
 * First-Person Perspective (FPP) Camera Manager.
 * Manages screen-normalized yaw/pitch look with exponential smoothing and angle clamping.
 */
class FppCamera(fovY: Float, viewportWidth: Float, viewportHeight: Float) {

    val camera: PerspectiveCamera = try {
        PerspectiveCamera(fovY, viewportWidth, viewportHeight).apply {
            near = 0.1f
            far = 300.0f
            position.set(0f, EYE_HEIGHT, 0f)
            lookAt(0f, EYE_HEIGHT, -1f)
            safeUpdate()
        }
    } catch (_: UnsatisfiedLinkError) {
        PerspectiveCamera(fovY, viewportWidth, viewportHeight)
    }

    var yaw: Float = 180f // Looking forward along -Z axis by default
        private set
    var pitch: Float = 0f
        private set

    private var targetYaw: Float = 180f
    private var targetPitch: Float = 0f

    private var bobTimer: Float = 0f
    private val direction = Vector3()
    private val up = Vector3(0f, 1f, 0f)

    companion object {
        const val EYE_HEIGHT = 1.65f
        const val PITCH_MIN = -70f
        const val PITCH_MAX = 70f
        const val FOV_HORIZONTAL_DEG = 90f
    }

    private fun PerspectiveCamera.safeUpdate() {
        try {
            update()
        } catch (_: UnsatisfiedLinkError) {
            // Headless JVM unit test fallback
        }
    }

    fun updateLook(deltaXPixels: Float, deltaYPixels: Float, sensitivity: Float) {
        val screenWidth = if (Gdx.graphics != null && Gdx.graphics.width > 0) Gdx.graphics.width.toFloat() else 1280f
        val screenHeight = if (Gdx.graphics != null && Gdx.graphics.height > 0) Gdx.graphics.height.toFloat() else 720f

        // Screen-normalized sensitivity formula
        val normYawDelta = (deltaXPixels / screenWidth) * FOV_HORIZONTAL_DEG * (sensitivity * 2.5f)
        val normPitchDelta = (deltaYPixels / screenHeight) * (FOV_HORIZONTAL_DEG * 0.75f) * (sensitivity * 2.5f)

        targetYaw -= normYawDelta
        targetPitch = MathUtils.clamp(targetPitch - normPitchDelta, PITCH_MIN, PITCH_MAX)

        // Normalize target yaw
        while (targetYaw < 0f) targetYaw += 360f
        while (targetYaw >= 360f) targetYaw -= 360f

        yaw = targetYaw
        pitch = targetPitch
    }

    fun updateCameraVectors(delta: Float) {
        // Smooth lerp look filter
        yaw = MathUtils.lerpAngleDeg(yaw, targetYaw, delta * 12.0f)
        pitch = MathUtils.lerp(pitch, targetPitch, delta * 12.0f)

        val cosPitch = MathUtils.cosDeg(pitch)
        val sinPitch = MathUtils.sinDeg(pitch)
        val cosYaw = MathUtils.cosDeg(yaw)
        val sinYaw = MathUtils.sinDeg(yaw)

        direction.x = -sinYaw * cosPitch
        direction.y = sinPitch
        direction.z = -cosYaw * cosPitch

        camera.direction.set(direction).nor()
        camera.up.set(up)
        camera.safeUpdate()
    }

    fun setPosition(x: Float, y: Float, z: Float, isMoving: Boolean, delta: Float) {
        if (isMoving) {
            bobTimer += delta * 9.0f
        } else {
            bobTimer = MathUtils.lerp(bobTimer, 0f, delta * 5.0f)
        }

        val bobOffsetY = MathUtils.sin(bobTimer) * 0.06f
        val bobOffsetX = MathUtils.cos(bobTimer * 0.5f) * 0.03f

        camera.position.set(x + bobOffsetX, y + EYE_HEIGHT + bobOffsetY, z)
        updateCameraVectors(delta)
    }

    fun lookAtTarget(targetX: Float, targetY: Float, targetZ: Float) {
        val dx = targetX - camera.position.x
        val dy = targetY - camera.position.y
        val dz = targetZ - camera.position.z

        targetYaw = MathUtils.atan2(-dx, -dz) * MathUtils.radiansToDegrees
        val distXZ = Math.sqrt((dx * dx + dz * dz).toDouble()).toFloat()
        targetPitch = MathUtils.atan2(dy, distXZ) * MathUtils.radiansToDegrees
        targetPitch = MathUtils.clamp(targetPitch, PITCH_MIN, PITCH_MAX)

        yaw = targetYaw
        pitch = targetPitch
        updateCameraVectors(0.16f)
    }

    fun resize(width: Float, height: Float) {
        camera.viewportWidth = width
        camera.viewportHeight = height
        camera.safeUpdate()
    }
}
