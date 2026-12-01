package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Slider
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.audio.MusicManager
import com.example.mobiletechnologysolution.data.AdminConfig
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.data.GameSettings
import java.util.Locale

/**
 * Pause Overlay Dialog featuring in-game Camera Look Sensitivity adjustment,
 * BGM Mute/Unmute toggle, and Admin Teleport to Safe House shortcut button.
 */
class PauseScreen(
    skin: Skin,
    val settings: GameSettings,
    val onResume: () -> Unit,
    val onRestart: () -> Unit,
    val onMainMenu: () -> Unit,
    val onTeleportToSafeHouse: (() -> Unit)? = null
) {

    val table = Table()

    init {
        table.background = skin.getDrawable("panel-bg")
        table.pad(20f)

        val title = Label("GAME PAUSED", skin, "title")
        title.setFontScale(1.5f)
        title.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        val muteBgmBtn = TextButton(if (MusicManager.isMuted) "BGM: MUTED (OFF)" else "BGM: MUSIC (ON)", skin)
        muteBgmBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                val isMuted = MusicManager.toggleMute()
                muteBgmBtn.setText(if (isMuted) "BGM: MUTED (OFF)" else "BGM: MUSIC (ON)")
            }
        })

        val sensLabel = Label("Look Sensitivity: ${String.format(Locale.US, "%.2f", settings.lookSensitivity)}", skin)
        val sensSlider = Slider(GameConfig.MIN_LOOK_SENSITIVITY, GameConfig.MAX_LOOK_SENSITIVITY, 0.05f, false, skin)
        sensSlider.value = settings.lookSensitivity
        sensSlider.addListener(object : ClickListener() {
            override fun touchUp(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int) {
                settings.lookSensitivity = sensSlider.value
                sensLabel.setText("Look Sensitivity: ${String.format(Locale.US, "%.2f", settings.lookSensitivity)}")
            }
        })

        val resumeBtn = TextButton("RESUME GAME", skin, "green")
        resumeBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onResume()
            }
        })

        val restartBtn = TextButton("RESTART LEVEL", skin)
        restartBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onRestart()
            }
        })

        val menuBtn = TextButton("MAIN MENU", skin)
        menuBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onMainMenu()
            }
        })

        val teleportBtn = TextButton("TELEPORT TO SAFE HOUSE", skin, "green")
        teleportBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onResume()
                onTeleportToSafeHouse?.invoke()
            }
        })

        table.add(title).center().padBottom(10f).row()
        table.add(muteBgmBtn).size(240f, 36f).padBottom(6f).row()
        table.add(sensLabel).left().padBottom(4f).row()
        table.add(sensSlider).width(300f).padBottom(10f).row()

        val buttonsTable = Table()
        buttonsTable.defaults().pad(4f).size(240f, 40f)
        buttonsTable.add(resumeBtn).row()

        if (AdminConfig.isLoggedIn) {
            buttonsTable.add(teleportBtn).row()
        }

        buttonsTable.add(restartBtn).row()
        buttonsTable.add(menuBtn).row()

        table.add(buttonsTable).center()
    }

    fun showInStage(stage: Stage) {
        table.isVisible = true
        table.touchable = Touchable.enabled
        table.setFillParent(false)
        table.setSize(440f, 420f)
        table.setPosition(
            (stage.width - table.width) / 2f,
            (stage.height - table.height) / 2f
        )
        if (!table.hasParent()) {
            stage.addActor(table)
        }
    }

    fun hide() {
        table.isVisible = false
        table.touchable = Touchable.disabled
        table.remove()
    }
}
