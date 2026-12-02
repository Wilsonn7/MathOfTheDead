package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.math.Vector2

/**
 * Fixed Bottom Group Layout & Safe Area Clamping Helper for MathTerminalPanel & OnScreenNumpad.
 * Centers the question panel and adjacent numpad as a single horizontal group docked
 * above the bottom safe margin (~7% viewport height) across 16:9, 18:9, 20:9, and 4:3 viewports.
 */
object TerminalLayoutHelper {

    data class BottomGroupResult(
        val termX: Float,
        val termY: Float,
        val termWidth: Float,
        val termHeight: Float,
        val numpadX: Float,
        val numpadY: Float,
        val numpadWidth: Float,
        val numpadHeight: Float
    )

    fun calculateBottomGroup(
        worldWidth: Float,
        worldHeight: Float,
        requestedTermWidth: Float = 440f,
        termHeight: Float = 130f,
        numpadWidth: Float = 232f,
        numpadHeight: Float = 256f,
        safeInsetLeft: Float = 0f,
        safeInsetRight: Float = 0f,
        safeInsetBottom: Float = 0f,
        joystickRightEdge: Float = 160f
    ): BottomGroupResult {
        val gap = 10f
        val bottomMargin = safeInsetBottom + (worldHeight * 0.07f).coerceAtLeast(45f)

        val minGroupX = (joystickRightEdge + 12f).coerceAtLeast(safeInsetLeft + 15f)
        val maxGroupRight = worldWidth - safeInsetRight - 15f
        val maxAvailableWidth = (maxGroupRight - minGroupX).coerceAtLeast(300f)

        val actualTermWidth = requestedTermWidth.coerceAtMost(maxAvailableWidth - numpadWidth - gap).coerceAtLeast(200f)
        val groupTotalWidth = actualTermWidth + gap + numpadWidth

        val preferredGroupX = (worldWidth - groupTotalWidth) / 2f
        val clampedGroupX = preferredGroupX.coerceIn(minGroupX, (maxGroupRight - groupTotalWidth).coerceAtLeast(minGroupX))

        val termX = clampedGroupX
        val numpadX = clampedGroupX + actualTermWidth + gap

        val termY = bottomMargin
        val numpadY = bottomMargin

        return BottomGroupResult(
            termX = termX,
            termY = termY,
            termWidth = actualTermWidth,
            termHeight = termHeight,
            numpadX = numpadX,
            numpadY = numpadY,
            numpadWidth = numpadWidth,
            numpadHeight = numpadHeight
        )
    }

    data class CardRect(val x: Float, val y: Float, val width: Float, val height: Float)

    /**
     * Encounter card docked on the right, below the HUD row (redesign). The card keeps a fixed width
     * so the zombie in the centre of the 3D view stays visible; height fills from [bottomMargin] up to
     * [topReserved] below the top edge.
     */
    fun calculateRightCard(
        worldWidth: Float,
        worldHeight: Float,
        cardWidth: Float = 520f,
        safeInsetRight: Float = 0f,
        safeInsetBottom: Float = 0f,
        sideMargin: Float = 24f,
        bottomMargin: Float = 16f,
        topReserved: Float = 104f
    ): CardRect {
        val x = worldWidth - safeInsetRight - sideMargin - cardWidth
        val y = safeInsetBottom + bottomMargin
        val h = (worldHeight - topReserved - y).coerceAtLeast(420f)
        return CardRect(x, y, cardWidth, h)
    }

    fun calculateTerminalPosition(
        worldWidth: Float,
        worldHeight: Float,
        termWidth: Float,
        termHeight: Float,
        safeInsetLeft: Float = 0f,
        safeInsetRight: Float = 0f,
        safeInsetBottom: Float = 0f,
        joystickRightEdge: Float = 0f,
        numpadLeftEdge: Float = 0f
    ): Vector2 {
        val res = calculateBottomGroup(
            worldWidth = worldWidth,
            worldHeight = worldHeight,
            requestedTermWidth = termWidth,
            termHeight = termHeight,
            safeInsetLeft = safeInsetLeft,
            safeInsetRight = safeInsetRight,
            safeInsetBottom = safeInsetBottom,
            joystickRightEdge = joystickRightEdge
        )
        return Vector2(res.termX, res.termY)
    }
}
