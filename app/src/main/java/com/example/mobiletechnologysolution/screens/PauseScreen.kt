package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Slider
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import com.example.mobiletechnologysolution.audio.MusicManager
import com.example.mobiletechnologysolution.data.AdminConfig
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.data.GameSettings
import com.example.mobiletechnologysolution.ui.UiKit
import com.example.mobiletechnologysolution.ui.UiPalette
import java.util.Locale

/**
 * Pause ("Jeda"): dark scrim over the game, actions on the left (Lanjut, Ulang level, Menu utama),
 * quick settings on the right (music on/off, look sensitivity). Admin teleport stays admin-only.
 */
class PauseScreen(
    skin: Skin,
    val settings: GameSettings,
    val onResume: () -> Unit,
    val onRestart: () -> Unit,
    val onMainMenu: () -> Unit,
    val onTeleportToSafeHouse: (() -> Unit)? = null
) {
    /** Full-screen root: scrim background + card. */
    val table = Table()

    init {
        table.background = skin.newDrawable("white", Color(0.024f, 0.04f, 0.035f, 0.68f))
        table.touchable = Touchable.enabled

        val card = Table()
        card.background = skin.getDrawable("panel-bg")
        card.pad(36f, 40f, 36f, 40f)

        // Left: actions
        val left = Table()
        left.defaults().growX().height(UiKit.TOUCH).padBottom(14f)
        left.add(Label("JEDA", skin, "h1")).left().height(80f).padBottom(18f).row()
        left.add(UiKit.iconTextButton(skin, "play-icon", "Lanjut", "primary") { onResume() }).row()
        if (AdminConfig.isLoggedIn) {
            left.add(UiKit.button(skin, "Teleport ke rumah aman", "secondary-small") {
                onResume()
                onTeleportToSafeHouse?.invoke()
            }).row()
        }
        left.add(UiKit.iconTextButton(skin, "redo-icon", "Ulang level", "secondary") { onRestart() }).row()
        left.add(UiKit.iconTextButton(skin, "home-icon", "Menu utama", "secondary") { onMainMenu() }).padBottom(0f).row()

        // Right: quick settings
        val right = Table()
        right.top().left()

        val musicBtn = TextButton(if (MusicManager.isMuted) "Mati" else "Nyala", skin, if (MusicManager.isMuted) "secondary-small" else "primary-small")
        UiKit.onClick(musicBtn) {
            val muted = MusicManager.toggleMute()
            musicBtn.setText(if (muted) "Mati" else "Nyala")
            musicBtn.style = skin.get(if (muted) "secondary-small" else "primary-small", TextButton.TextButtonStyle::class.java)
        }
        val musicRow = Table()
        val note = Image(skin.getDrawable("music-icon")); note.color = Color(UiPalette.CHALK_2)
        musicRow.add(note).size(34f).padRight(14f)
        musicRow.add(Label("Musik", skin, "h3")).left().expandX()
        musicRow.add(musicBtn).width(150f).height(UiKit.TOUCH)
        right.add(musicRow).growX().padBottom(26f).row()

        val sensValue = Label(fmt(settings.lookSensitivity), skin, "h3")
        val sensHead = Table()
        sensHead.add(Label("Sensitivitas lihat", skin, "h3")).left().expandX()
        sensHead.add(sensValue).right()
        right.add(sensHead).growX().row()

        val slider = Slider(GameConfig.MIN_LOOK_SENSITIVITY, GameConfig.MAX_LOOK_SENSITIVITY, 0.05f, false, skin)
        slider.value = settings.lookSensitivity
        slider.addListener(object : ChangeListener() {
            override fun changed(event: ChangeEvent?, actor: Actor?) {
                settings.lookSensitivity = slider.value
                sensValue.setText(fmt(slider.value))
            }
        })
        right.add(slider).growX().height(UiKit.TOUCH).row()

        val divider = Image(skin.getDrawable("white"))
        divider.color = Color(UiPalette.LINE)

        card.add(left).width(420f).top()
        card.add(divider).width(2f).growY().pad(0f, 40f, 0f, 40f)
        card.add(right).width(420f).top().padTop(98f)

        table.add(card)
    }

    private fun fmt(v: Float) = String.format(Locale.US, "%.2f", v).replace('.', ',')

    fun showInStage(stage: Stage) {
        table.isVisible = true
        table.touchable = Touchable.enabled
        table.setFillParent(true)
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
