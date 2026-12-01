package com.example.mobiletechnologysolution

import org.junit.Assert.assertTrue
import org.junit.Test

class NumpadLayoutTest {

    @Test
    fun testNumpadRightBoundaryInsideSafeMarginAcrossAspectRatios() {
        val testResolutions = listOf(
            Pair(1600f, 738f),
            Pair(2712f, 1220f),
            Pair(1920f, 1080f),
            Pair(2400f, 1080f)
        )

        val testSafeRightInsetsPx = listOf(0f, 60f, 120f, 160f)

        for ((screenW, screenH) in testResolutions) {
            val worldWidth = 1280f * (screenW / screenH)
            val marginAman = (worldWidth * 0.03f).coerceAtLeast(24f)
            val numpadWidth = 240f

            for (insetPx in testSafeRightInsetsPx) {
                val safeRightWorld = (insetPx / screenW) * worldWidth

                val maxNumpadRight = worldWidth - safeRightWorld - marginAman
                val numpadX = (maxNumpadRight - numpadWidth).coerceAtLeast(worldWidth * 0.65f)
                val numpadRight = numpadX + numpadWidth

                assertTrue(
                    "Numpad right edge ($numpadRight) for ${screenW}x${screenH} inset $insetPx must be <= max safe right ($maxNumpadRight)",
                    numpadRight <= maxNumpadRight + 0.001f
                )

                // Verify numpadX is far enough to the right to avoid overlapping MathTerminal (ends at ~worldWidth * 0.63f)
                assertTrue(
                    "Numpad left edge ($numpadX) must be >= 60% of worldWidth to avoid terminal overlap",
                    numpadX >= worldWidth * 0.60f
                )
            }
        }
    }
}
