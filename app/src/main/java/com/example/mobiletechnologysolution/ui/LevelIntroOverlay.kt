package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.example.mobiletechnologysolution.data.GameConfig

/**
 * Level intro: a slate card under the lives chip with "LEVEL n", the map name and the maths topic.
 * Fades in, stays ~1.4 s, fades out. Non-blocking: the player can move straight away.
 */
class LevelIntroOverlay(
    skin: Skin,
    val theme: UITheme,
    topic: String = GameConfig.getLevelInfo(theme.levelNumber).topic,
    name: String = GameConfig.getLevelInfo(theme.levelNumber).title.substringAfter(": ")
) {
    val table = Table()
    private var displayTimer: Float = 0f
    private val duration: Float = 2.2f

    val isFinished: Boolean
        get() = displayTimer >= duration

    init {
        table.background = skin.getDrawable("panel-bg")
        table.pad(20f, 30f, 22f, 34f)
        table.touchable = Touchable.disabled

        val lv = Label("LEVEL ${theme.levelNumber}", skin, "title")
        lv.color = Color(UiPalette.KUNING)
        table.add(lv).left().row()
        table.add(Label(name.uppercase(), skin, "h1")).left().padTop(2f).row()
        if (topic.isNotBlank()) table.add(Label(topic, skin, "body-dim")).left().padTop(2f).row()
        table.pack()
    }

    fun update(delta: Float) {
        if (displayTimer < duration) {
            displayTimer += delta
            val p = displayTimer / duration
            val alpha = when {
                p < 0.1f -> p / 0.1f
                p > 0.8f -> (1f - p) / 0.2f
                else -> 1f
            }.coerceIn(0f, 1f)
            table.color.a = alpha
            if (displayTimer >= duration) hide()
        }
    }

    fun showInStage(stage: Stage) {
        displayTimer = 0f
        table.color.a = 0f
        table.isVisible = true
        table.setPosition(24f, stage.viewport.worldHeight - 104f - table.height)
        if (!table.hasParent()) stage.addActor(table)
    }

    fun hide() {
        table.isVisible = false
        table.remove()
    }
}
