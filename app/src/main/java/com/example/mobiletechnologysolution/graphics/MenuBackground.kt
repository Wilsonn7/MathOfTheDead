package com.example.mobiletechnologysolution.graphics

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.utils.Disposable
import kotlin.math.sin

/**
 * 2D Procedural Horror Background Manager.
 * Renders night sky gradient, glowing moon, twinkling stars, 3 parallax silhouette layers,
 * zombie silhouettes, layered fog, floating embers, lightning flashes, and dark edge vignette.
 * Features optional file fallback for assets/backgrounds/menu_bg.png.
 */
class MenuBackground : Disposable {

    private var customBgTexture: Texture? = null

    private val skyTexture: Texture
    private val moonTexture: Texture
    private val cityTexture: Texture
    private val treesTexture: Texture
    private val foregroundTexture: Texture
    private val fogTexture: Texture
    private val vignetteTexture: Texture

    private var timer: Float = 0f
    private var lightningFlashTimer: Float = 0f
    private var lightningAlpha: Float = 0f

    // Twinkling Stars (30 fixed positions)
    private val starX = FloatArray(30)
    private val starY = FloatArray(30)
    private val starPhase = FloatArray(30)

    // Floating Embers (Pooled, 80 particles max)
    private class Ember(
        var x: Float = 0f,
        var y: Float = 0f,
        var speedX: Float = 0f,
        var speedY: Float = 0f,
        var size: Float = 2f,
        var alpha: Float = 1f,
        var life: Float = 0f,
        var maxLife: Float = 1f
    )

    private val embers = Array(80) { Ember() }

    // Background Zombie Silhouettes
    private class ZombieSil(
        var x: Float = 0f,
        var speed: Float = 10f,
        var scale: Float = 1f,
        var direction: Int = 1
    )

    private val zombies = arrayOf(
        ZombieSil(x = 200f, speed = 12f, scale = 0.8f, direction = 1),
        ZombieSil(x = 700f, speed = 9f, scale = 1.0f, direction = -1),
        ZombieSil(x = 1100f, speed = 14f, scale = 0.7f, direction = 1)
    )

    init {
        // 1. Try loading custom menu_bg.png asset fallback if present
        try {
            val bgFile = Gdx.files.internal("backgrounds/menu_bg.png")
            if (bgFile.exists()) {
                customBgTexture = Texture(bgFile)
            }
        } catch (_: Throwable) {
            customBgTexture = null
        }

        // 2. Generate Procedural Textures
        skyTexture = createSkyGradientTexture()
        moonTexture = createMoonTexture()
        cityTexture = createCitySilhouetteTexture()
        treesTexture = createTreesSilhouetteTexture()
        foregroundTexture = createForegroundSilhouetteTexture()
        fogTexture = createFogTexture()
        vignetteTexture = createVignetteTexture()

        // Initialize Stars
        for (i in starX.indices) {
            starX[i] = MathUtils.random(0f, 1600f)
            starY[i] = MathUtils.random(300f, 720f)
            starPhase[i] = MathUtils.random(0f, 6.28f)
        }

        // Initialize Embers
        for (ember in embers) {
            respawnEmber(ember, 1600f, 720f, true)
        }
    }

    private fun respawnEmber(e: Ember, wWidth: Float, wHeight: Float, initial: Boolean) {
        e.x = MathUtils.random(0f, wWidth)
        e.y = if (initial) MathUtils.random(0f, wHeight) else -10f
        e.speedX = MathUtils.random(-15f, 15f)
        e.speedY = MathUtils.random(20f, 55f)
        e.size = MathUtils.random(2f, 5f)
        e.alpha = MathUtils.random(0.4f, 0.9f)
        e.life = 0f
        e.maxLife = MathUtils.random(3f, 7f)
    }

    private fun createSkyGradientTexture(): Texture {
        val pixmap = Pixmap(1, 256, Pixmap.Format.RGBA8888)
        for (y in 0 until 256) {
            val ratio = y / 255f
            val r = MathUtils.lerp(0.04f, 0.22f, ratio * ratio) // Blood red glow near horizon (bottom)
            val g = MathUtils.lerp(0.04f, 0.05f, ratio)
            val b = MathUtils.lerp(0.12f, 0.05f, ratio)
            pixmap.setColor(r, g, b, 1.0f)
            pixmap.drawPixel(0, y)
        }
        val texture = Texture(pixmap)
        pixmap.dispose()
        return texture
    }

    private fun createMoonTexture(): Texture {
        val size = 128
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.CLEAR)
        pixmap.fill()

        val center = size / 2f
        val radius = 38f

        // Moon Aura Glow
        for (r in 60 downTo 38) {
            val alpha = ((60 - r) / 22f) * 0.25f
            pixmap.setColor(0.9f, 0.85f, 0.7f, alpha)
            pixmap.fillCircle(center.toInt(), center.toInt(), r)
        }

        // Moon Disk
        pixmap.setColor(0.95f, 0.92f, 0.85f, 0.95f)
        pixmap.fillCircle(center.toInt(), center.toInt(), radius.toInt())

        // Moon Craters
        pixmap.setColor(0.82f, 0.78f, 0.70f, 0.5f)
        pixmap.fillCircle((center - 10).toInt(), (center - 8).toInt(), 8)
        pixmap.fillCircle((center + 12).toInt(), (center + 10).toInt(), 6)
        pixmap.fillCircle((center + 5).toInt(), (center - 15).toInt(), 5)

        val texture = Texture(pixmap)
        pixmap.dispose()
        return texture
    }

    private fun createCitySilhouetteTexture(): Texture {
        val w = 1024
        val h = 128
        val pixmap = Pixmap(w, h, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.CLEAR)
        pixmap.fill()

        pixmap.setColor(0.06f, 0.06f, 0.10f, 0.9f)
        var x = 0
        while (x < w) {
            val bWidth = MathUtils.random(30, 80)
            val bHeight = MathUtils.random(40, 110)
            pixmap.fillRectangle(x, h - bHeight, bWidth, bHeight)

            // Antennas
            if (MathUtils.randomBoolean(0.3f)) {
                pixmap.fillRectangle(x + bWidth / 2, h - bHeight - 15, 2, 15)
            }
            x += bWidth + MathUtils.random(2, 10)
        }

        val texture = Texture(pixmap)
        pixmap.dispose()
        return texture
    }

    private fun createTreesSilhouetteTexture(): Texture {
        val w = 1024
        val h = 128
        val pixmap = Pixmap(w, h, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.CLEAR)
        pixmap.fill()

        pixmap.setColor(0.04f, 0.04f, 0.07f, 0.95f)
        var x = 0
        while (x < w) {
            val height = MathUtils.random(50, 100)
            // Tree trunk
            pixmap.fillRectangle(x + 12, h - height, 6, height)
            // Branches
            pixmap.fillRectangle(x + 2, h - height + 20, 12, 3)
            pixmap.fillRectangle(x + 16, h - height + 35, 12, 3)
            x += MathUtils.random(40, 90)
        }

        val texture = Texture(pixmap)
        pixmap.dispose()
        return texture
    }

    private fun createForegroundSilhouetteTexture(): Texture {
        val w = 1024
        val h = 128
        val pixmap = Pixmap(w, h, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.CLEAR)
        pixmap.fill()

        pixmap.setColor(0.02f, 0.02f, 0.04f, 1.0f)
        pixmap.fillRectangle(0, h - 30, w, 30) // Ground line

        // Abandoned car silhouettes & fences
        var x = 50
        while (x < w) {
            if (x % 300 < 100) {
                // Car body
                pixmap.fillRectangle(x, h - 45, 60, 20)
                pixmap.fillRectangle(x + 12, h - 60, 36, 16)
            } else {
                // Fence posts
                pixmap.fillRectangle(x, h - 50, 3, 22)
                pixmap.fillRectangle(x, h - 42, 25, 2)
                pixmap.fillRectangle(x, h - 34, 25, 2)
            }
            x += 60
        }

        val texture = Texture(pixmap)
        pixmap.dispose()
        return texture
    }

    private fun createFogTexture(): Texture {
        val size = 64
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        val center = size / 2f
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = x - center
                val dy = y - center
                val dist = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
                val alpha = (1.0f - (dist / center)).coerceIn(0f, 1f)
                pixmap.setColor(0.3f, 0.08f, 0.08f, alpha * 0.25f)
                pixmap.drawPixel(x, y)
            }
        }
        val texture = Texture(pixmap)
        pixmap.dispose()
        return texture
    }

    private fun createVignetteTexture(): Texture {
        val size = 256
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        val center = size / 2f
        val maxDist = center * 1.3f
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = x - center
                val dy = y - center
                val dist = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
                val alpha = (dist / maxDist).coerceIn(0f, 1f)
                val darkAlpha = (alpha * alpha * 0.85f).coerceIn(0f, 0.85f)
                pixmap.setColor(0f, 0f, 0f, darkAlpha)
                pixmap.drawPixel(x, y)
            }
        }
        val texture = Texture(pixmap)
        pixmap.dispose()
        return texture
    }

    fun updateAndRender(batch: SpriteBatch, worldWidth: Float, worldHeight: Float, delta: Float) {
        timer += delta

        // Random Lightning Flash Timer
        lightningFlashTimer += delta
        if (lightningFlashTimer > 8.0f && MathUtils.randomBoolean(0.02f)) {
            lightningFlashTimer = 0f
            lightningAlpha = MathUtils.random(0.2f, 0.45f)
        } else if (lightningAlpha > 0f) {
            lightningAlpha -= delta * 3.0f
        }

        // Update Zombie Silhouettes
        for (z in zombies) {
            z.x += z.speed * z.direction * delta
            if (z.direction > 0 && z.x > worldWidth + 50f) {
                z.x = -50f
            } else if (z.direction < 0 && z.x < -50f) {
                z.x = worldWidth + 50f
            }
        }

        // Render Background
        val customTex = customBgTexture
        if (customTex != null) {
            // Asset File Fallback: Cover screen with menu_bg.png
            batch.draw(customTex, 0f, 0f, worldWidth, worldHeight)
        } else {
            // Full Procedural Horror Scene

            // 1. Sky Gradient
            batch.draw(skyTexture, 0f, 0f, worldWidth, worldHeight)

            // 2. Glowing Moon
            val moonSize = 130f
            val moonX = worldWidth * 0.72f
            val moonY = worldHeight * 0.58f
            batch.draw(moonTexture, moonX, moonY, moonSize, moonSize)

            // 3. Twinkling Stars
            batch.setColor(1f, 1f, 1f, 0.8f)
            for (i in starX.indices) {
                val twinkle = (sin(timer * 2.5f + starPhase[i]) * 0.4f + 0.6f).coerceIn(0.2f, 1f)
                val sx = (starX[i] / 1600f) * worldWidth
                val sy = (starY[i] / 720f) * worldHeight
                batch.setColor(0.9f, 0.9f, 1f, twinkle)
                batch.draw(fogTexture, sx, sy, 3f, 3f)
            }
            batch.setColor(Color.WHITE)

            // 4. Parallax Layer 1: Distant City Skyline
            val cityOffset = (timer * 6f) % worldWidth
            batch.draw(cityTexture, -cityOffset, worldHeight * 0.15f, worldWidth, worldHeight * 0.35f)
            batch.draw(cityTexture, worldWidth - cityOffset, worldHeight * 0.15f, worldWidth, worldHeight * 0.35f)

            // 5. Parallax Layer 2: Dead Trees
            val treeOffset = (timer * 12f) % worldWidth
            batch.draw(treesTexture, -treeOffset, worldHeight * 0.08f, worldWidth, worldHeight * 0.30f)
            batch.draw(treesTexture, worldWidth - treeOffset, worldHeight * 0.08f, worldWidth, worldHeight * 0.30f)

            // 6. Zombie Silhouettes
            batch.setColor(0.03f, 0.03f, 0.05f, 0.95f)
            for (z in zombies) {
                val swayY = sin(timer * 6.0f + z.x) * 3f
                val zWidth = 32f * z.scale
                val zHeight = 56f * z.scale
                val zY = (worldHeight * 0.08f) + swayY
                batch.draw(fogTexture, z.x, zY, zWidth, zHeight)
            }
            batch.setColor(Color.WHITE)

            // 7. Parallax Layer 3: Foreground Car & Fence
            val fgOffset = (timer * 20f) % worldWidth
            batch.draw(foregroundTexture, -fgOffset, 0f, worldWidth, worldHeight * 0.22f)
            batch.draw(foregroundTexture, worldWidth - fgOffset, 0f, worldWidth, worldHeight * 0.22f)
        }

        // 8. Layered Moving Fog Clouds
        batch.setColor(0.4f, 0.1f, 0.1f, 0.35f)
        val fog1X = (timer * 18f) % worldWidth
        val fog2X = (timer * 28f) % worldWidth
        batch.draw(fogTexture, -fog1X, 20f, worldWidth * 0.8f, 180f)
        batch.draw(fogTexture, worldWidth - fog1X, 20f, worldWidth * 0.8f, 180f)
        batch.draw(fogTexture, -fog2X, 60f, worldWidth * 0.6f, 140f)
        batch.draw(fogTexture, worldWidth - fog2X, 60f, worldWidth * 0.6f, 140f)

        // 9. Floating Embers
        for (e in embers) {
            e.y += e.speedY * delta
            e.x += e.speedX * delta + sin(timer * 2f + e.y * 0.05f) * 12f * delta
            e.life += delta

            if (e.y > worldHeight || e.life >= e.maxLife) {
                respawnEmber(e, worldWidth, worldHeight, false)
            }

            val lifeRatio = (e.life / e.maxLife).coerceIn(0f, 1f)
            val fadeAlpha = sin(lifeRatio * MathUtils.PI) * e.alpha

            batch.setColor(1.0f, 0.45f, 0.15f, fadeAlpha) // Orange ember glow
            batch.draw(fogTexture, e.x, e.y, e.size, e.size)
        }

        // 10. Lightning Flash Overlay
        if (lightningAlpha > 0f) {
            batch.setColor(0.85f, 0.9f, 1.0f, lightningAlpha)
            batch.draw(skyTexture, 0f, 0f, worldWidth, worldHeight)
        }

        // 11. Dark Vignette Edge Framing
        batch.setColor(1f, 1f, 1f, 1f)
        batch.draw(vignetteTexture, 0f, 0f, worldWidth, worldHeight)
    }

    override fun dispose() {
        customBgTexture?.dispose()
        skyTexture.dispose()
        moonTexture.dispose()
        cityTexture.dispose()
        treesTexture.dispose()
        foregroundTexture.dispose()
        fogTexture.dispose()
        vignetteTexture.dispose()
    }
}
