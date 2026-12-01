package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.game.FppCamera
import com.example.mobiletechnologysolution.game.ProceduralWorldBuilder

/**
 * Interactive 3D Level Environment Gallery Screen.
 * Allows inspecting 3D environments for all 10 levels with Next/Prev buttons.
 */
class LevelGalleryScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    private val worldBuilder = ProceduralWorldBuilder()
    private val modelBatch = ModelBatch()
    private val fppCamera = FppCamera(67f, 1280f, 720f)

    private var currentLevel = 1
    private var cameraProgress = 20f

    private val titleLabel: Label
    private val infoLabel: Label

    init {
        screenName = "3D LEVEL GALLERY"

        val rootTable = Table()
        rootTable.setFillParent(true)

        titleLabel = Label("3D LEVEL ENVIRONMENT GALLERY", game.uiStyleFactory.skin, "title")
        titleLabel.setFontScale(1.8f)
        titleLabel.setColor(0.3f, 1.0f, 0.4f, 1.0f)

        infoLabel = Label("", game.uiStyleFactory.skin)
        infoLabel.setFontScale(1.1f)

        val prevBtn = TextButton("< PREV LEVEL", game.uiStyleFactory.skin)
        prevBtn.addListener(object : ClickListener() {
            override fun clicked(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, x: Float, y: Float) {
                currentLevel = if (currentLevel > 1) currentLevel - 1 else GameConfig.TOTAL_LEVELS
                loadCurrentLevel()
            }
        })

        val nextBtn = TextButton("NEXT LEVEL >", game.uiStyleFactory.skin)
        nextBtn.addListener(object : ClickListener() {
            override fun clicked(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, x: Float, y: Float) {
                currentLevel = if (currentLevel < GameConfig.TOTAL_LEVELS) currentLevel + 1 else 1
                loadCurrentLevel()
            }
        })

        val backBtn = TextButton("BACK TO SETTINGS", game.uiStyleFactory.skin, "green")
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, x: Float, y: Float) {
                game.screenManager.showSettings()
            }
        })

        val navTable = Table()
        navTable.defaults().pad(10f).size(200f, 50f)
        navTable.add(prevBtn)
        navTable.add(nextBtn)

        rootTable.add(titleLabel).top().padTop(20f).row()
        rootTable.add(infoLabel).center().expandY().row()
        rootTable.add(navTable).bottom().padBottom(15f).row()
        rootTable.add(backBtn).bottom().size(260f, 50f).padBottom(20f).row()

        stage.addActor(rootTable)

        loadCurrentLevel()
    }

    private fun loadCurrentLevel() {
        val spec = GameConfig.getLevelInfo(currentLevel)
        worldBuilder.buildWorld(spec.environmentTheme, spec.zombieCount)

        infoLabel.setText("LEVEL $currentLevel: ${spec.title.uppercase()}\nTheme: ${spec.environmentTheme} | Path: ${spec.themeSpec.pathTextureType} | Terrain: ${spec.themeSpec.terrainTextureType}\nProps: ${spec.themeSpec.propWeights.keys.joinToString(", ")}")
    }

    override fun render(delta: Float) {
        cameraProgress += delta * 8.0f
        if (cameraProgress > 100f) cameraProgress = 10f

        // Clear GL
        Gdx.gl.glViewport(0, 0, Gdx.graphics.backBufferWidth, Gdx.graphics.backBufferHeight)
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.14f, 1.0f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)

        try {
            Gdx.gl.glEnable(GL20.GL_DEPTH_TEST)

            fppCamera.setPosition(0f, 2.0f, -cameraProgress, true, delta)

            modelBatch.begin(fppCamera.camera)
            worldBuilder.render(modelBatch, fppCamera.camera)
            modelBatch.end()
        } catch (e: Throwable) {
            Gdx.app.error("LevelGallery", "Render error", e)
        }

        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST)

        super.render(delta)
    }

    override fun dispose() {
        modelBatch.dispose()
        worldBuilder.dispose()
        super.dispose()
    }
}
