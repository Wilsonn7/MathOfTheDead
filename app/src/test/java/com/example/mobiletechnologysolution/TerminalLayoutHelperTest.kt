package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.ui.TerminalLayoutHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit Tests for MathTerminalPanel & OnScreenNumpad Bottom Group Placement across 16:9, 18:9, 20:9, and 4:3 Aspect Ratios.
 */
class TerminalLayoutHelperTest {

    @Test
    fun testBottomGroup_CenteredAndDockedAboveBottomMargin() {
        val res = TerminalLayoutHelper.calculateBottomGroup(
            worldWidth = 1280f,
            worldHeight = 720f,
            requestedTermWidth = 440f,
            termHeight = 110f,
            numpadWidth = 232f,
            numpadHeight = 256f,
            safeInsetLeft = 0f,
            safeInsetRight = 0f,
            safeInsetBottom = 0f,
            joystickRightEdge = 160f
        )

        val groupWidth = 440f + 10f + 232f // 682f
        val expectedTermX = (1280f - groupWidth) / 2f // 299f
        val expectedNumpadX = expectedTermX + 440f + 10f // 749f
        val expectedY = 720f * 0.07f // 50.4f

        assertEquals(expectedTermX, res.termX, 0.01f)
        assertEquals(expectedNumpadX, res.numpadX, 0.01f)
        assertEquals(expectedY, res.termY, 0.01f)
        assertEquals(expectedY, res.numpadY, 0.01f)
    }

    @Test
    fun testBottomGroup_AspectRatiosClamping16by9To20by9() {
        val aspectRatios = listOf(
            Pair(1280f, 720f),  // 16:9
            Pair(1440f, 720f),  // 18:9
            Pair(1600f, 720f),  // 20:9
            Pair(960f, 720f)    // 4:3
        )

        for ((w, h) in aspectRatios) {
            val joyRight = w * 0.15f
            val res = TerminalLayoutHelper.calculateBottomGroup(
                worldWidth = w,
                worldHeight = h,
                requestedTermWidth = 440f,
                termHeight = 110f,
                numpadWidth = 232f,
                numpadHeight = 256f,
                joystickRightEdge = joyRight
            )

            val expectedY = h * 0.07f

            assertTrue("Term X must not overlap joystick", res.termX >= joyRight + 5f)
            assertTrue("Numpad right edge must not exceed screen width", res.numpadX + res.numpadWidth <= w)
            assertEquals("Both term and numpad share same Y bottom margin", res.termY, res.numpadY, 0.01f)
            assertEquals("Y sits at ~7% height bottom margin", expectedY, res.termY, 0.01f)
        }
    }
}
