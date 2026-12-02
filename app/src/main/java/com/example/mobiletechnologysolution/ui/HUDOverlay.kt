package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.math.Interpolation
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.Viewport
import com.example.mobiletechnologysolution.data.GameConfig
import java.util.Locale

/**
 * Gameplay HUD ("Papan Tulis Darurat").
 *
 * Top-left: lives as five tally marks (four upright + one across). Top-right: elapsed time, zombies left
 * (one ring per zombie, crossed out when beaten; a number once there are more than 8) and a 96-unit pause
 * button. The centre of the top edge stays empty so the 3D view is not covered.
 */
class HUDOverlay(
    viewport: Viewport,
    batch: SpriteBatch,
    private val skin: Skin,
    val onPauseClicked: () -> Unit
) {

    val stage: Stage = Stage(viewport, batch)
    val pauseBtn: TextButton = TextButton("", skin, "pause-btn")
    val topBarTable = Table()

    private val hpChip = Table()
    private val heart = Image(skin.getDrawable("heart-icon"))
    private val tally = TallyActor(skin)
    private val timerLabel = Label("00:00", skin, "hud")
    private val zombieChip = Table()
    private val pipsTable = Table()
    private val zombieCountLabel = Label("", skin, "hud")
    private val levelTitleLabel = Label("", skin, "label") // kept for API; the intro banner shows the title
    private val glbDebugLabel = Label("", skin, "caption")
    private val banner = Table()

    private var currentTheme: UITheme? = null
    private var flashTimer: Float = 0f
    private var shakeTimer: Float = 0f
    private var levelTitleAlphaTimer: Float = 0f
    private var lastHp = GameConfig.MAX_PLAYER_HP

    var shakeX: Float = 0f
        private set
    var shakeY: Float = 0f
        private set

    private var vignetteTexture: Texture? = null
    /** Full-screen red edge flash shown when the player takes damage. */
    private val damageVignette: Image = createVignetteTexture()?.let { Image(it) } ?: Image()

    init {
        damageVignette.setFillParent(true)
        damageVignette.touchable = Touchable.disabled
        damageVignette.color.a = 0f
        stage.addActor(damageVignette)

        // Lives chip
        hpChip.background = skin.getDrawable("chip-bg")
        hpChip.pad(0f, 20f, 0f, 26f)
        hpChip.add(heart).size(38f).padRight(16f)
        hpChip.add(tally).size(120f, 46f)

        // Timer chip
        val timerChip = Table()
        timerChip.background = skin.getDrawable("chip-bg")
        timerChip.pad(0f, 24f, 0f, 24f)
        timerChip.add(timerLabel)

        // Zombies chip
        zombieChip.background = skin.getDrawable("chip-bg")
        zombieChip.pad(0f, 22f, 0f, 24f)
        val skull = Image(skin.getDrawable("skull-icon"))
        zombieChip.add(skull).size(32f).padRight(14f)
        zombieChip.add(pipsTable)
        zombieChip.add(zombieCountLabel)

        pauseBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onPauseClicked()
            }
        })

        val right = Table()
        right.defaults().padLeft(12f)
        right.add(timerChip).height(72f)
        right.add(zombieChip).height(72f)
        right.add(pauseBtn).size(96f)

        topBarTable.pad(12f, 24f, 0f, 24f)
        topBarTable.add(hpChip).height(72f).left().top().padTop(4f)
        topBarTable.add().expandX()
        topBarTable.add(right).right().top()

        val rootTable = Table()
        rootTable.setFillParent(true)
        rootTable.add(topBarTable).top().growX().row()
        rootTable.add(glbDebugLabel).top().left().padLeft(24f).padTop(4f).expandY().row()
        stage.addActor(rootTable)

        // "Zombie menghadang!" quarantine-tape banner
        banner.background = skin.getDrawable("tape")
        banner.pad(10f, 22f, 10f, 22f)
        val bannerLabel = Table()
        bannerLabel.background = skin.getDrawable("tape-label")
        bannerLabel.pad(2f, 14f, 2f, 14f)
        bannerLabel.add(Label("Zombie menghadang! Jawab untuk bertahan", skin, "button-small-ink"))
        banner.add(bannerLabel)
        banner.pack()
        banner.isVisible = false
        banner.touchable = Touchable.disabled
        stage.addActor(banner)

        updateHP(GameConfig.MAX_PLAYER_HP)
        updateZombieCount(0, 0)
    }

    fun updateGLBDebugText(text: String) {
        if (GameConfig.SHOW_DEBUG_OVERLAY) {
            glbDebugLabel.isVisible = true
            glbDebugLabel.setText(text)
        } else {
            glbDebugLabel.isVisible = false
        }
    }

    fun applyTheme(theme: UITheme) {
        currentTheme = theme
    }

    fun updateHP(currentHp: Int, maxHp: Int = GameConfig.MAX_PLAYER_HP) {
        val hp = currentHp.coerceIn(0, maxHp)
        if (hp < lastHp) tally.erase(hp) else tally.set(hp)
        lastHp = hp
        val low = hp <= 2
        hpChip.background = skin.getDrawable(if (low) "chip-danger" else "chip-bg")
        heart.clearActions()
        heart.setOrigin(Align.center)
        heart.setScale(1f)
        if (low && hp > 0) {
            heart.addAction(Actions.forever(Actions.sequence(
                Actions.scaleTo(1.18f, 1.18f, 0.15f, Interpolation.pow2Out),
                Actions.scaleTo(1f, 1f, 0.15f, Interpolation.pow2In),
                Actions.delay(0.7f)
            )))
        }
    }

    fun setLevelTitle(title: String) {
        levelTitleLabel.setText(title.uppercase(Locale.US))
        levelTitleAlphaTimer = 0f
    }

    /** [remaining] zombies still to beat out of [total]. */
    fun updateZombieCount(remaining: Int, total: Int) {
        val dead = (total - remaining).coerceAtLeast(0)
        pipsTable.clearChildren()
        if (total in 1..8) {
            zombieCountLabel.setText("")
            for (i in 0 until total) {
                val pip = PipActor(skin, dead = i < dead, next = i == dead)
                pipsTable.add(pip).size(24f).padRight(if (i < total - 1) 8f else 0f)
            }
        } else {
            zombieCountLabel.setText(if (total > 0) "$dead / $total" else "")
        }
        zombieChip.invalidateHierarchy()
    }

    fun updateTimer(elapsedSeconds: Float) {
        val mins = (elapsedSeconds / 60).toInt()
        val secs = (elapsedSeconds % 60).toInt()
        timerLabel.setText(String.format(Locale.US, "%02d:%02d", mins, secs))
    }

    fun triggerDamageFlash() {
        flashTimer = 0.4f
        shakeTimer = 0.35f
    }

    /** Shows the quarantine-tape banner for 1.6 s under the lives chip. */
    fun showEncounterBanner() {
        banner.clearActions()
        banner.isVisible = true
        banner.pack()
        val y = stage.viewport.worldHeight - 108f - banner.height
        banner.setPosition(-banner.width, y)
        banner.color.a = 1f
        banner.addAction(Actions.sequence(
            Actions.moveTo(24f, y, 0.3f, Interpolation.exp5Out),
            Actions.delay(1.0f),
            Actions.fadeOut(0.3f),
            Actions.visible(false)
        ))
    }

    /**
     * Advances damage flash and shake. Does not act the stage (GameScreen calls stage.act itself),
     * so it is safe to call once per frame.
     */
    fun tickEffects(delta: Float) {
        if (flashTimer > 0f) {
            flashTimer = (flashTimer - delta).coerceAtLeast(0f)
        }
        damageVignette.color.a = (flashTimer / 0.4f).coerceIn(0f, 1f)
        if (shakeTimer > 0f) {
            shakeTimer -= delta
            shakeX = (Math.random().toFloat() * 2f - 1f) * 12f * (shakeTimer / 0.35f)
            shakeY = (Math.random().toFloat() * 2f - 1f) * 12f * (shakeTimer / 0.35f)
        } else {
            shakeX = 0f
            shakeY = 0f
        }
    }

    fun update(delta: Float) {
        tickEffects(delta)
        stage.act(delta)
    }

    fun draw() {
        stage.draw()
    }

    fun dispose() {
        vignetteTexture?.dispose()
        vignetteTexture = null
    }

    private fun createVignetteTexture(): Texture? {
        if (Gdx.gl == null) return null // headless unit tests
        val size = 128
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.blending = Pixmap.Blending.None
        val c = (size - 1) / 2f
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = (x - c) / c
                val dy = (y - c) / c
                val d = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
                val t = ((d - 0.55f) / 0.5f).coerceIn(0f, 1f)
                pixmap.setColor(1f, 0.16f, 0.16f, t * t * 0.85f)
                pixmap.drawPixel(x, y)
            }
        }
        val tex = Texture(pixmap)
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        pixmap.dispose()
        vignetteTexture = tex
        return tex
    }

    /** Five chalk tally strokes; lost lives fade to a faint dashed trace. */
    private class TallyActor(skin: Skin) : Actor() {
        private val region: TextureRegion = (skin.getDrawable("white") as TextureRegionDrawable).region
        private var hp = GameConfig.MAX_PLAYER_HP
        private var erasingIndex = -1
        private var eraseT = 0f

        fun set(value: Int) { hp = value; erasingIndex = -1 }

        fun erase(newHp: Int) {
            // Stroke order: 4 uprights (index 0..3) then the cross stroke (index 4) is the 5th life.
            erasingIndex = newHp.coerceIn(0, 4)
            hp = newHp
            eraseT = 0f
        }

        override fun act(delta: Float) {
            super.act(delta)
            if (erasingIndex >= 0) {
                eraseT += delta
                if (eraseT >= 0.5f) erasingIndex = -1
            }
        }

        override fun draw(batch: Batch, parentAlpha: Float) {
            val sx = width / 120f
            val sy = height / 46f
            val stroke = 7f * sx
            for (i in 0 until 5) {
                val alive = i < hp
                val c = Color(UiPalette.CHALK)
                if (!alive) c.a = 0.16f
                if (i == erasingIndex) {
                    val t = (eraseT / 0.5f).coerceIn(0f, 1f)
                    c.set(UiPalette.SALAH)
                    c.a = if (t < 0.55f) 1f else 1f - (t - 0.55f) / 0.45f * 0.84f
                }
                c.a *= parentAlpha * color.a
                batch.setColor(c)
                if (i < 4) {
                    val cx = x + (14f + i * 22f) * sx
                    batch.draw(region, cx - stroke / 2f, y + 5f * sy, stroke, 36f * sy)
                } else {
                    // cross stroke from (4, 12) to (92, 36) in a 120x46 box (y up)
                    val ax = 4f * sx; val ay = 12f * sy
                    val bx = 92f * sx; val by = 36f * sy
                    val len = Math.hypot((bx - ax).toDouble(), (by - ay).toDouble()).toFloat()
                    val ang = Math.toDegrees(Math.atan2((by - ay).toDouble(), (bx - ax).toDouble())).toFloat()
                    batch.draw(region, x + ax, y + ay - stroke / 2f, 0f, stroke / 2f, len, stroke, 1f, 1f, ang)
                }
            }
            batch.setColor(Color.WHITE)
        }
    }

    /** One zombie marker: a chalk ring, yellow for the next zombie, crossed out in green when beaten. */
    private class PipActor(skin: Skin, private val dead: Boolean, private val next: Boolean) : Actor() {
        private val ring = skin.getDrawable("ring")
        private val dot = skin.getDrawable("dot")
        private val white: TextureRegion = (skin.getDrawable("white") as TextureRegionDrawable).region

        override fun draw(batch: Batch, parentAlpha: Float) {
            val a = parentAlpha * color.a
            if (next) {
                batch.setColor(1f, 0.82f, 0.25f, 0.25f * a)
                dot.draw(batch, x + 3f, y + 3f, width - 6f, height - 6f)
            }
            val c = when {
                dead -> Color(UiPalette.CHALK_3)
                next -> Color(UiPalette.KUNING)
                else -> Color(UiPalette.CHALK)
            }
            c.a = (if (dead) 0.6f else 1f) * a
            batch.setColor(c)
            ring.draw(batch, x, y, width, height)
            if (dead) {
                batch.setColor(UiPalette.BENAR.r, UiPalette.BENAR.g, UiPalette.BENAR.b, a)
                val len = width * 1.05f
                batch.draw(white, x + width / 2f - len / 2f, y + height / 2f - 2f, len / 2f, 2f, len, 4f, 1f, 1f, 45f)
                batch.draw(white, x + width / 2f - len / 2f, y + height / 2f - 2f, len / 2f, 2f, len, 4f, 1f, 1f, -45f)
            }
            batch.setColor(Color.WHITE)
        }
    }
}
