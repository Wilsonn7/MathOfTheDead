package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.ui.Touchpad
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Disposable
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sign

/**
 * Helper object for calculating joystick placement coordinates.
 */
object JoystickLayoutHelper {
    /**
     * Calculates the center position of the joystick relative to world viewport dimensions and safe insets.
     * Target: ~12% of world width, ~24% of world height.
     */
    fun calculateJoystickCenterPosition(
        worldWidth: Float,
        worldHeight: Float,
        safeInsetLeft: Float = 0f,
        safeInsetBottom: Float = 0f,
        userOffsetFraction: Float = 0f
    ): Vector2 {
        val centerX = (safeInsetLeft + (worldWidth * 0.12f) + (worldWidth * userOffsetFraction)).coerceIn(
            worldWidth * 0.05f,
            worldWidth * 0.35f
        )
        val centerY = (safeInsetBottom + (worldHeight * 0.24f)).coerceIn(
            worldHeight * 0.10f,
            worldHeight * 0.40f
        )
        return Vector2(centerX, centerY)
    }
}

/**
 * Custom Virtual Joystick widget built on Scene2D Touchpad.
 * Normalizes Y-axis (+1.0 = UP/FORWARD, -1.0 = DOWN/BACKWARD), applies 15% deadzone,
 * and smooth exponential response curve.
 */
class VirtualJoystick(val scale: Float = 1.0f) : Disposable {

    private val texturesToDispose = mutableListOf<Texture>()
    val touchpad: Touchpad
    val radius: Int = (70f * scale).toInt()

    companion object {
        const val DEADZONE = 0.15f

        fun applyDeadzoneAndCurve(rawVal: Float, deadzone: Float = DEADZONE): Float {
            val mag = abs(rawVal)
            if (mag < deadzone) return 0f

            val normalizedMag = ((mag - deadzone) / (1.0f - deadzone)).coerceIn(0f, 1f)
            val curvedMag = normalizedMag.toDouble().pow(1.2).toFloat()
            return sign(rawVal) * curvedMag
        }
    }

    init {
        val knobRadius = (30f * scale).toInt()

        val backgroundDrawable = createCircleDrawable(radius * 2, Color(0.047f, 0.07f, 0.063f, 0.38f), Color(0.949f, 0.933f, 0.89f, 0.45f))
        val knobDrawable = createCircleDrawable(knobRadius * 2, Color(0.949f, 0.933f, 0.89f, 0.95f), Color(0.85f, 0.83f, 0.78f, 1f))

        val touchpadStyle = Touchpad.TouchpadStyle().apply {
            background = backgroundDrawable
            knob = knobDrawable
        }

        touchpad = Touchpad(10f, touchpadStyle)
        touchpad.setSize(radius * 2f, radius * 2f)
    }

    private fun createCircleDrawable(size: Int, fillColor: Color, borderColor: Color): TextureRegionDrawable {
        // Drawn at 2x with soft edges so the ring stays smooth when scaled to the screen
        val n = size * 2
        val pixmap = Pixmap(n, n, Pixmap.Format.RGBA8888)
        pixmap.blending = Pixmap.Blending.None
        val c = (n - 1) / 2f
        val outer = c - 2f
        val ringW = 6f
        val tmp = Color()
        for (y in 0 until n) for (x in 0 until n) {
            val d = Math.sqrt(((x - c) * (x - c) + (y - c) * (y - c)).toDouble()).toFloat()
            val cov = (outer - d + 0.5f).coerceIn(0f, 1f)
            if (cov <= 0f) { pixmap.drawPixel(x, y, 0); continue }
            tmp.set(if (d > outer - ringW) borderColor else fillColor)
            tmp.a *= cov
            pixmap.drawPixel(x, y, Color.rgba8888(tmp))
        }

        val texture = Texture(pixmap)
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        pixmap.dispose()
        texturesToDispose.add(texture)
        return TextureRegionDrawable(TextureRegion(texture)).also { it.setMinSize(size.toFloat(), size.toFloat()) }
    }

    val knobPercentX: Float
        get() {
            val raw = touchpad.knobPercentX
            return applyDeadzoneAndCurve(raw)
        }

    /**
     * Normalized Y output:
     * +1.0 = Dragged UP (Forward)
     * -1.0 = Dragged DOWN (Backward)
     */
    val knobPercentY: Float
        get() {
            val raw = touchpad.knobPercentY
            return applyDeadzoneAndCurve(raw)
        }

    override fun dispose() {
        for (t in texturesToDispose) {
            t.dispose()
        }
        texturesToDispose.clear()
    }
}
