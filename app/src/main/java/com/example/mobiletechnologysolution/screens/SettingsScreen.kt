package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Slider
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.R
import com.example.mobiletechnologysolution.audio.MusicManager
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.data.GameSettings
import com.example.mobiletechnologysolution.ui.UiKit
import com.example.mobiletechnologysolution.ui.UiPalette
import java.util.Locale

/**
 * Settings ("Pengaturan"): two groups, Suara (music on/off, music volume, effects volume) and
 * Kontrol (look sensitivity, invert joystick). The three 3D galleries live in a small developer row.
 * Settings are saved when leaving through the back button or the system Back key.
 */
class SettingsScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    override val useMenuBackground: Boolean = true

    private val settings: GameSettings = game.progressManager.loadSettings()

    init {
        screenName = "SETTINGS SCREEN"
        val skin = game.uiStyleFactory.skin

        stage.addActor(UiKit.scrim(skin, 0.72f).also { it.touchable = Touchable.disabled })

        val root = Table()
        root.setFillParent(true)
        root.top().pad(20f, UiKit.MARGIN, UiKit.MARGIN, UiKit.MARGIN)

        root.add(UiKit.topBar(skin, "PENGATURAN", onBack = { saveAndLeave() })).growX().height(UiKit.TOUCH).colspan(2).row()

        // ---- Suara ----
        val sound = UiKit.panel(skin, 24f, 32f)
        sound.top()
        sound.add(UiKit.sectionLabel(skin, "Suara")).left().padBottom(6f).row()

        val musicBtn = TextButton(if (MusicManager.isMuted) "Mati" else "Nyala", skin, if (MusicManager.isMuted) "secondary-small" else "primary-small")
        UiKit.onClick(musicBtn) {
            val muted = MusicManager.toggleMute()
            musicBtn.setText(if (muted) "Mati" else "Nyala")
            musicBtn.style = skin.get(if (muted) "secondary-small" else "primary-small", TextButton.TextButtonStyle::class.java)
        }
        sound.add(row(skin, "Musik", null, musicBtn, 150f)).growX().row()
        sound.add(sliderRow(skin, "Volume musik", 0f, 1f, settings.musicVolume, { "${(it * 100).toInt()}%" }) { settings.musicVolume = it }).growX().row()
        sound.add(sliderRow(skin, "Volume efek", 0f, 1f, settings.sfxVolume, { "${(it * 100).toInt()}%" }) { settings.sfxVolume = it }).growX().row()

        // ---- Kontrol ----
        val control = UiKit.panel(skin, 24f, 32f)
        control.top()
        control.add(UiKit.sectionLabel(skin, "Kontrol")).left().padBottom(6f).row()
        control.add(sliderRow(skin, "Sensitivitas lihat", GameConfig.MIN_LOOK_SENSITIVITY, GameConfig.MAX_LOOK_SENSITIVITY, settings.lookSensitivity,
            { String.format(Locale.US, "%.2f", it).replace('.', ',') }) { settings.lookSensitivity = it }).growX().row()

        val invertBtn = TextButton(if (settings.invertJoystickY) "Nyala" else "Mati", skin, if (settings.invertJoystickY) "primary-small" else "secondary-small")
        UiKit.onClick(invertBtn) {
            settings.invertJoystickY = !settings.invertJoystickY
            invertBtn.setText(if (settings.invertJoystickY) "Nyala" else "Mati")
            invertBtn.style = skin.get(if (settings.invertJoystickY) "primary-small" else "secondary-small", TextButton.TextButtonStyle::class.java)
        }
        control.add(row(skin, "Balik arah joystick", "Dorong ke atas = mundur", invertBtn, 150f)).growX().row()
        val note = Label("Ukuran dan posisi joystick tetap mengikuti pengaturan yang sudah ada.", skin, "caption")
        note.setWrap(true)
        control.add(note).growX().left().padTop(8f).row()

        root.add(sound).grow().padTop(16f).padRight(10f)
        root.add(control).grow().padTop(16f).padLeft(10f).row()

        // ---- Developer galleries ----
        val dev = Table()
        dev.add(UiKit.sectionLabel(skin, "Untuk developer").also { it.color = Color(UiPalette.CHALK_3) }).padRight(16f)
        dev.add(UiKit.button(skin, "Galeri zombie", "ghost") { game.screenManager.showZombieGallery() }).height(92f).padRight(12f)
        dev.add(UiKit.button(skin, "Galeri titik akhir", "ghost") { game.screenManager.showEndpointGallery() }).height(92f).padRight(12f)
        dev.add(UiKit.button(skin, "Galeri level", "ghost") { game.screenManager.showLevelGallery() }).height(92f)
        root.add(dev).left().colspan(2).padTop(16f)

        stage.addActor(root)

        inputMultiplexer.addProcessor(object : InputAdapter() {
            override fun keyDown(keycode: Int): Boolean {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    saveAndLeave()
                    return true
                }
                return false
            }
        })
    }

    private fun saveAndLeave() {
        Gdx.app.log("Settings", "Leaving settings -> saving and navigating to MainMenuScreen")
        game.progressManager.saveSettings(settings)
        game.audioManager.updateSettings(settings)
        game.audioManager.playClick()
        game.screenManager.showMainMenu()
    }

    private fun row(skin: com.badlogic.gdx.scenes.scene2d.ui.Skin, title: String, sub: String?, control: Actor, controlWidth: Float): Table {
        val t = Table()
        val text = Table()
        text.add(Label(title, skin, "h3")).left().row()
        if (sub != null) text.add(Label(sub, skin, "caption")).left()
        t.add(text).left().expandX()
        t.add(control).width(controlWidth).height(UiKit.TOUCH)
        t.padTop(8f).padBottom(8f)
        return t
    }

    private fun sliderRow(
        skin: com.badlogic.gdx.scenes.scene2d.ui.Skin,
        title: String,
        min: Float,
        max: Float,
        value: Float,
        format: (Float) -> String,
        onChange: (Float) -> Unit
    ): Table {
        val t = Table()
        val valueLabel = Label(format(value), skin, "h3")
        val slider = Slider(min, max, 0.05f, false, skin)
        slider.value = value
        slider.addListener(object : ChangeListener() {
            override fun changed(event: ChangeEvent?, actor: Actor?) {
                onChange(slider.value)
                valueLabel.setText(format(slider.value))
            }
        })
        t.add(Label(title, skin, "h3")).left().width(300f)
        t.add(slider).growX().height(UiKit.TOUCH).padLeft(12f).padRight(16f)
        t.add(valueLabel).right().width(90f)
        return t
    }

    override fun show() {
        super.show()
        MusicManager.playMenuMusic(R.raw.bgm_menu)
    }
}
