package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.utils.BootLog

/**
 * Animated Horror-Arcade Splash Screen.
 */
class SplashScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    private val titleLabel = Label(GameConfig.GAME_TITLE, game.uiStyleFactory.skin, "title")
    private val subTitleLabel = Label("FIRST-PERSON ZOMBIE MATH SURVIVAL", game.uiStyleFactory.skin)
    private val loadingLabel = Label("LOADING PROCEDURAL ASSETS...", game.uiStyleFactory.skin)

    private var timer: Float = 0f
    private var isTransitioned: Boolean = false

    init {
        screenName = "SPLASH SCREEN"

        val table = Table()
        table.setFillParent(true)

        titleLabel.setFontScale(2.2f)
        titleLabel.setColor(1.0f, 0.25f, 0.25f, 1.0f)

        subTitleLabel.setFontScale(1.1f)
        subTitleLabel.setColor(0.9f, 0.8f, 0.2f, 1.0f)

        loadingLabel.setColor(0.6f, 0.8f, 0.6f, 1.0f)

        table.add(titleLabel).padBottom(10f).row()
        table.add(subTitleLabel).padBottom(40f).row()
        table.add(loadingLabel).row()

        stage.addActor(table)
    }

    override fun render(delta: Float) {
        timer += delta

        // Pulsating title color
        val pulse = (Math.sin(timer * 6.0) * 0.2 + 0.8).toFloat()
        titleLabel.setColor(1.0f * pulse, 0.25f, 0.25f, 1.0f)

        // Force transition if duration >= 2.0s
        if (timer >= 2.0f && !isTransitioned) {
            isTransitioned = true
            BootLog.logOk("11_SplashScreen")
            game.screenManager.showMainMenu()
            return
        }

        super.render(delta)
    }
}
