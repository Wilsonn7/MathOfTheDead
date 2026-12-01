package com.example.mobiletechnologysolution.utils

import com.badlogic.gdx.Gdx

/**
 * Singleton provider combining LibGDX Gdx.graphics safe insets
 * with native Android WindowInsets (System Bars + Display Cutout) for 100% accurate safe boundaries.
 */
object InsetsProvider {
    var androidInsetLeft: Int = 0
    var androidInsetRight: Int = 0
    var androidInsetTop: Int = 0
    var androidInsetBottom: Int = 0

    fun getEffectiveInsetLeft(): Float {
        val gdxInset = try { Gdx.graphics.safeInsetLeft } catch (_: Throwable) { 0 }
        return Math.max(gdxInset.toFloat(), androidInsetLeft.toFloat())
    }

    fun getEffectiveInsetRight(): Float {
        val gdxInset = try { Gdx.graphics.safeInsetRight } catch (_: Throwable) { 0 }
        return Math.max(gdxInset.toFloat(), androidInsetRight.toFloat())
    }

    fun getEffectiveInsetTop(): Float {
        val gdxInset = try { Gdx.graphics.safeInsetTop } catch (_: Throwable) { 0 }
        return Math.max(gdxInset.toFloat(), androidInsetTop.toFloat())
    }

    fun getEffectiveInsetBottom(): Float {
        val gdxInset = try { Gdx.graphics.safeInsetBottom } catch (_: Throwable) { 0 }
        return Math.max(gdxInset.toFloat(), androidInsetBottom.toFloat())
    }
}
