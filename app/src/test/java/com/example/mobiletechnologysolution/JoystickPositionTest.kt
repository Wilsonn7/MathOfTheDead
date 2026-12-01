package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.ui.JoystickLayoutHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JoystickPositionTest {

    @Test
    fun testJoystickBasePositionNoInset() {
        val center = JoystickLayoutHelper.calculateJoystickCenterPosition(
            worldWidth = 1280f,
            worldHeight = 720f,
            safeInsetLeft = 0f,
            safeInsetBottom = 0f,
            userOffsetFraction = 0f
        )

        // Exact target: 12% world width, 24% world height
        assertEquals("X ratio with zero inset should be 12%", 0.12f, center.x / 1280f, 0.001f)
        assertEquals("Y ratio with zero inset should be 24%", 0.24f, center.y / 720f, 0.001f)
    }

    @Test
    fun testJoystickPositionRatiosAcrossResolutions() {
        val testResolutions = listOf(
            Pair(2712f, 1220f),
            Pair(1920f, 1080f),
            Pair(2400f, 1080f),
            Pair(1280f, 720f)
        )

        val testSafeInsets = listOf(0f, 30f, 60f, 120f)

        for ((width, height) in testResolutions) {
            for (safeInset in testSafeInsets) {
                val center = JoystickLayoutHelper.calculateJoystickCenterPosition(
                    worldWidth = width,
                    worldHeight = height,
                    safeInsetLeft = safeInset,
                    safeInsetBottom = safeInset,
                    userOffsetFraction = 0f
                )

                val ratioX = center.x / width
                val ratioY = center.y / height

                assertTrue(
                    "centerX/width ratio ($ratioX) for ${width}x${height} inset $safeInset must be between 0.10 and 0.25",
                    ratioX in 0.10f..0.25f
                )
                assertTrue(
                    "centerY/height ratio ($ratioY) for ${width}x${height} inset $safeInset must be between 0.20 and 0.40",
                    ratioY in 0.20f..0.40f
                )
            }
        }
    }
}
