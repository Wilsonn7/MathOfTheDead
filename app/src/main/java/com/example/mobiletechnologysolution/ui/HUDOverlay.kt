package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.viewport.Viewport
import com.example.mobiletechnologysolution.data.GameConfig
import java.util.Locale

/**
 * Main Gameplay HUD Overlay using 100% Pure ASCII characters and procedural icons.
 * Stylized dynamically using the active level's UITheme.
 */
class HUDOverlay(
    viewport: Viewport,
    batch: SpriteBatch,
    skin: Skin,
    val onPauseClicked: () -> Unit
) {

    val stage: Stage = Stage(viewport, batch)
    val pauseBtn: TextButton
    val topBarTable = Table()

    private val hpLabel = Label("5/5", skin)
    private val hpBarLabel = Label("[ ||||| ]", skin)
    private val levelTitleLabel = Label("", skin)
    private val zombieCountLabel = Label("6/6", skin)
    private val timerLabel = Label("00:00", skin)

    private var currentTheme: UITheme? = null
    private var flashTimer: Float = 0f
    private var shakeTimer: Float = 0f
    private var levelTitleAlphaTimer: Float = 4.0f

    var shakeX: Float = 0f
        private set
    var shakeY: Float = 0f
        private set

    private val glbDebugLabel = Label("", skin)

    init {
        val rootTable = Table()
        rootTable.setFillParent(true)

        topBarTable.pad(10f)

        // 1. TOP-LEFT: Medical Cross Icon + HP Segment Bar
        val hpContainer = Table()
        hpContainer.background = skin.getDrawable("panel-bg")
        hpContainer.pad(6f, 10f, 6f, 10f)

        val medicalCrossIcon = Image(skin.getDrawable("medical-cross"))
        hpLabel.setColor(1.0f, 0.3f, 0.3f, 1.0f)
        hpLabel.setFontScale(1.1f)

        hpBarLabel.setColor(0.9f, 0.2f, 0.2f, 1.0f)
        hpBarLabel.setFontScale(1.2f)

        hpContainer.add(medicalCrossIcon).size(26f, 26f).padRight(8f)
        hpContainer.add(hpLabel).padRight(8f)
        hpContainer.add(hpBarLabel)

        // 2. TOP-CENTER: Subtle Level Title
        levelTitleLabel.setColor(0.9f, 0.9f, 1.0f, 1.0f)
        levelTitleLabel.setFontScale(1.0f)

        // 3. TOP-RIGHT: Toxic Green Skull Icon + Zombie Count + Timer
        val rightContainer = Table()
        rightContainer.background = skin.getDrawable("panel-bg")
        rightContainer.pad(6f, 10f, 6f, 10f)

        val skullIcon = Image(skin.getDrawable("skull-icon"))
        zombieCountLabel.setColor(0.3f, 1.0f, 0.4f, 1.0f)
        zombieCountLabel.setFontScale(1.1f)

        timerLabel.setColor(0.9f, 0.9f, 0.9f, 1.0f)
        timerLabel.setFontScale(1.0f)

        rightContainer.add(skullIcon).size(26f, 26f).padRight(6f)
        rightContainer.add(zombieCountLabel).padRight(12f)
        rightContainer.add(timerLabel)

        // 4. TOP-RIGHT: Sleek Circular Pause Button
        pauseBtn = TextButton("", skin, "pause-btn")
        pauseBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onPauseClicked()
            }
        })

        glbDebugLabel.setFontScale(0.75f)
        glbDebugLabel.setColor(Color.GREEN)

        val debugTable = Table()
        debugTable.add(glbDebugLabel).left()

        topBarTable.add(hpContainer).left().expandX()
        topBarTable.add(levelTitleLabel).center().expandX()
        topBarTable.add(rightContainer).right().padRight(15f)
        topBarTable.add(pauseBtn).right().size(50f, 50f)

        rootTable.add(topBarTable).top().fillX().row()
        rootTable.add(debugTable).top().left().padLeft(15f).padTop(2f).expandY().row()
        stage.addActor(rootTable)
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
        hpLabel.setColor(theme.dangerHpColor)
        hpBarLabel.setColor(theme.dangerHpColor)
        levelTitleLabel.setColor(theme.primaryAccent)
        zombieCountLabel.setColor(theme.successColor)
        timerLabel.setColor(theme.textColor)
    }

    fun updateHP(currentHp: Int, maxHp: Int = GameConfig.MAX_PLAYER_HP) {
        val hpBar = StringBuilder("[")
        for (i in 0 until maxHp) {
            if (i < currentHp) {
                hpBar.append(" |")
            } else {
                hpBar.append(" .")
            }
        }
        hpBar.append(" ]")
        hpBarLabel.setText(hpBar.toString())
        hpLabel.setText("$currentHp/$maxHp")

        val dangerCol = currentTheme?.dangerHpColor ?: Color.WHITE
        if (currentHp <= 2) {
            hpBarLabel.setColor(1.0f, 0.1f, 0.1f, 1.0f)
        } else {
            hpBarLabel.setColor(dangerCol)
        }
    }

    fun setLevelTitle(title: String) {
        levelTitleLabel.setText(title.uppercase(Locale.US))
        levelTitleAlphaTimer = 4.0f
        val col = currentTheme?.primaryAccent ?: Color.WHITE
        levelTitleLabel.setColor(col)
    }

    fun updateZombieCount(remaining: Int, total: Int) {
        zombieCountLabel.setText("ZOMBIES: $remaining/$total")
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

    fun update(delta: Float) {
        if (flashTimer > 0f) {
            flashTimer -= delta
        }
        if (shakeTimer > 0f) {
            shakeTimer -= delta
            shakeX = (Math.random().toFloat() * 2f - 1f) * 12f * (shakeTimer / 0.35f)
            shakeY = (Math.random().toFloat() * 2f - 1f) * 12f * (shakeTimer / 0.35f)
        } else {
            shakeX = 0f
            shakeY = 0f
        }

        if (levelTitleAlphaTimer > 0f) {
            levelTitleAlphaTimer -= delta
            if (levelTitleAlphaTimer <= 1.0f) {
                val alpha = (levelTitleAlphaTimer / 1.0f).coerceIn(0.25f, 1.0f)
                val baseCol = currentTheme?.primaryAccent ?: Color.WHITE
                levelTitleLabel.setColor(baseCol.r, baseCol.g, baseCol.b, alpha)
            }
        }

        stage.act(delta)
    }

    fun draw() {
        stage.draw()
    }
}
