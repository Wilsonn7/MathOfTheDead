package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table

/**
 * Sleek 1.5s Level Intro Banner Overlay displaying level title with smooth fade animation.
 * NON-BLOCKING: Does NOT lock player joystick/movement controls so gameplay starts instantly.
 */
class LevelIntroOverlay(
    skin: Skin,
    val theme: UITheme
) {

    val table = Table()
    private val titleLabel: Label
    private val subTitleLabel: Label
    private var displayTimer: Float = 0f
    private val duration: Float = 1.8f

    val isFinished: Boolean
        get() = displayTimer >= duration

    init {
        table.background = skin.getDrawable("panel-bg")
        table.pad(15f, 30f, 15f, 30f)
        table.touchable = Touchable.disabled // Non-blocking!

        titleLabel = Label("LEVEL ${theme.levelNumber}", skin, "title")
        titleLabel.setFontScale(1.8f)
        titleLabel.setColor(theme.primaryAccent)

        subTitleLabel = Label(theme.levelTitle.substringAfter(": "), skin)
        subTitleLabel.setFontScale(1.1f)
        subTitleLabel.setColor(theme.textColor)

        table.add(titleLabel).center().row()
        table.add(subTitleLabel).center().padTop(4f).row()
        table.setSize(440f, 110f)
    }

    fun update(delta: Float) {
        if (displayTimer < duration) {
            displayTimer += delta
            val progress = displayTimer / duration

            // Alpha fade in (0.0 to 0.2s) and fade out (1.4s to 1.8s)
            val alpha = when {
                progress < 0.15f -> progress / 0.15f
                progress > 0.8f -> (1.0f - progress) / 0.2f
                else -> 1.0f
            }.coerceIn(0f, 1f)

            table.color.a = alpha
            if (displayTimer >= duration) {
                hide()
            }
        }
    }

    fun showInStage(stage: Stage) {
        displayTimer = 0f
        table.color.a = 0f
        table.isVisible = true

        val w = stage.viewport.worldWidth
        val h = stage.viewport.worldHeight
        table.setPosition((w - table.width) / 2f, h - table.height - 80f)

        if (!table.hasParent()) {
            stage.addActor(table)
        }
    }

    fun hide() {
        table.isVisible = false
        table.remove()
    }
}
