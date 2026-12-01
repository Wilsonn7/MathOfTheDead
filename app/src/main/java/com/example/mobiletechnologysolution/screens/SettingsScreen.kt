package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Slider
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.R
import com.example.mobiletechnologysolution.audio.MusicManager
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.data.GameSettings
import java.util.Locale

/**
 * Settings Screen for audio volumes, BGM Mute toggle, camera look sensitivity,
 * joystick invert Y toggle, 3D Zombie/Endpoint/Level Gallery launchers,
 * and haptic feedback toggles.
 */
class SettingsScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    private val settings: GameSettings = game.progressManager.loadSettings()

    init {
        screenName = "SETTINGS SCREEN"

        val rootTable = Table()
        rootTable.setFillParent(true)

        val header = Label("AUDIO & CONTROLS SETTINGS", game.uiStyleFactory.skin, "title")
        header.setFontScale(1.8f)
        header.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        val panelTable = Table()
        panelTable.background = game.uiStyleFactory.drawable("panel-bg")
        panelTable.pad(15f)
        panelTable.defaults().padBottom(8f)

        // 1. Music Volume & Mute Toggle
        val muteBgmBtn = TextButton(if (MusicManager.isMuted) "BGM: MUTED (OFF)" else "BGM: MUSIC (ON)", game.uiStyleFactory.skin, "green")
        muteBgmBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                val isMuted = MusicManager.toggleMute()
                muteBgmBtn.setText(if (isMuted) "BGM: MUTED (OFF)" else "BGM: MUSIC (ON)")
            }
        })

        val musicLabel = Label("Music Volume: ${(settings.musicVolume * 100).toInt()}%", game.uiStyleFactory.skin)
        val musicSlider = Slider(0f, 1f, 0.05f, false, game.uiStyleFactory.skin)
        musicSlider.value = settings.musicVolume
        musicSlider.addListener(object : ClickListener() {
            override fun touchUp(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int) {
                settings.musicVolume = musicSlider.value
                musicLabel.setText("Music Volume: ${(settings.musicVolume * 100).toInt()}%")
            }
        })

        // 2. SFX Volume
        val sfxLabel = Label("SFX Volume: ${(settings.sfxVolume * 100).toInt()}%", game.uiStyleFactory.skin)
        val sfxSlider = Slider(0f, 1f, 0.05f, false, game.uiStyleFactory.skin)
        sfxSlider.value = settings.sfxVolume
        sfxSlider.addListener(object : ClickListener() {
            override fun touchUp(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int) {
                settings.sfxVolume = sfxSlider.value
                sfxLabel.setText("SFX Volume: ${(settings.sfxVolume * 100).toInt()}%")
            }
        })

        // 3. Camera Look Sensitivity
        val sensLabel = Label("Look Sensitivity: ${String.format(Locale.US, "%.2f", settings.lookSensitivity)}", game.uiStyleFactory.skin)
        val sensSlider = Slider(GameConfig.MIN_LOOK_SENSITIVITY, GameConfig.MAX_LOOK_SENSITIVITY, 0.05f, false, game.uiStyleFactory.skin)
        sensSlider.value = settings.lookSensitivity
        sensSlider.addListener(object : ClickListener() {
            override fun touchUp(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int) {
                settings.lookSensitivity = sensSlider.value
                sensLabel.setText("Look Sensitivity: ${String.format(Locale.US, "%.2f", settings.lookSensitivity)}")
            }
        })

        // 4. Invert Joystick Y Toggle
        val invertYBtn = TextButton(if (settings.invertJoystickY) "Invert Joystick Y: ON" else "Invert Joystick Y: OFF", game.uiStyleFactory.skin)
        invertYBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                settings.invertJoystickY = !settings.invertJoystickY
                invertYBtn.setText(if (settings.invertJoystickY) "Invert Joystick Y: ON" else "Invert Joystick Y: OFF")
            }
        })

        // 5. 3D Gallery Launchers
        val zombieGalleryBtn = TextButton("ZOMBIES 3D", game.uiStyleFactory.skin)
        zombieGalleryBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.screenManager.showZombieGallery()
            }
        })

        val endpointGalleryBtn = TextButton("3D ENDPOINTS GALLERY", game.uiStyleFactory.skin, "green")
        endpointGalleryBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.screenManager.showEndpointGallery()
            }
        })

        val levelGalleryBtn = TextButton("3D LEVELS GALLERY", game.uiStyleFactory.skin)
        levelGalleryBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.screenManager.showLevelGallery()
            }
        })

        // 6. Back / Save Button
        val saveBtn = TextButton("SAVE & RETURN", game.uiStyleFactory.skin)
        saveBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                Gdx.app.log("Settings", "CLICK SAVE & RETURN -> Navigating to MainMenuScreen")
                game.progressManager.saveSettings(settings)
                game.audioManager.updateSettings(settings)
                game.audioManager.playClick()
                game.screenManager.showMainMenu()
            }
        })

        panelTable.add(muteBgmBtn).size(260f, 38f).row()
        panelTable.add(musicLabel).left().row()
        panelTable.add(musicSlider).width(350f).row()

        panelTable.add(sfxLabel).left().row()
        panelTable.add(sfxSlider).width(350f).row()

        panelTable.add(sensLabel).left().row()
        panelTable.add(sensSlider).width(350f).row()

        val galleryTable = Table()
        galleryTable.defaults().pad(3f).size(160f, 38f)
        galleryTable.add(zombieGalleryBtn)
        galleryTable.add(endpointGalleryBtn)

        panelTable.add(invertYBtn).size(260f, 38f).row()
        panelTable.add(galleryTable).row()
        panelTable.add(levelGalleryBtn).size(260f, 38f).row()

        rootTable.add(header).top().padTop(10f).padBottom(5f).row()
        rootTable.add(panelTable).padBottom(10f).row()
        rootTable.add(saveBtn).size(220f, 44f)

        stage.addActor(rootTable)
    }

    override fun show() {
        super.show()
        MusicManager.playMenuMusic(R.raw.bgm_menu)
    }
}
