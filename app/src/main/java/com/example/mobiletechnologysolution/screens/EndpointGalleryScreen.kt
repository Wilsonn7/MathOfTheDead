package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.game.FppCamera
import com.example.mobiletechnologysolution.game.SafeHouseFactory

/**
 * Interactive 3D Endpoints Gallery Screen (Levels 2 - 10).
 * Allows inspecting all 9 architectural 3D endpoints rotating in 3D space with Next/Prev buttons.
 */
class EndpointGalleryScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    private val safeHouseFactory = SafeHouseFactory()
    private val modelBatch = ModelBatch()
    private val fppCamera = FppCamera(67f, 1280f, 720f)

    private var currentLevel = 2 // Levels 2 to 10
    private var currentInstance: ModelInstance? = null
    private var rotationAngle = 0f

    private val titleLabel: Label
    private val themeInfoLabel: Label

    init {
        screenName = "3D ENDPOINTS GALLERY"

        val rootTable = Table()
        rootTable.setFillParent(true)

        titleLabel = Label("3D ENDPOINTS GALLERY (LEVELS 2 - 10)", game.uiStyleFactory.skin, "title")
        titleLabel.setFontScale(1.8f)
        titleLabel.setColor(0.3f, 1.0f, 0.4f, 1.0f)

        themeInfoLabel = Label("", game.uiStyleFactory.skin)
        themeInfoLabel.setFontScale(1.1f)

        val prevBtn = TextButton("< PREV ENDPOINT", game.uiStyleFactory.skin)
        prevBtn.addListener(object : ClickListener() {
            override fun clicked(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, x: Float, y: Float) {
                currentLevel = if (currentLevel > 2) currentLevel - 1 else 10
                loadCurrentEndpoint()
            }
        })

        val nextBtn = TextButton("NEXT ENDPOINT >", game.uiStyleFactory.skin)
        nextBtn.addListener(object : ClickListener() {
            override fun clicked(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, x: Float, y: Float) {
                currentLevel = if (currentLevel < 10) currentLevel + 1 else 2
                loadCurrentEndpoint()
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
        rootTable.add(themeInfoLabel).center().expandY().row()
        rootTable.add(navTable).bottom().padBottom(15f).row()
        rootTable.add(backBtn).bottom().size(260f, 50f).padBottom(20f).row()

        stage.addActor(rootTable)

        loadCurrentEndpoint()
    }

    private fun loadCurrentEndpoint() {
        val spec = GameConfig.getLevelInfo(currentLevel)
        val theme = spec.environmentTheme
        val bounds = SafeHouseFactory.getBuildingBounds(theme)

        currentInstance = safeHouseFactory.createSafeHouseInstance(theme)

        themeInfoLabel.setText("LEVEL $currentLevel: ${spec.title.uppercase()}\nWidth: ${bounds.width}m | Height: ${bounds.height}m | Depth: ${bounds.depth}m | Door: ${bounds.doorWidth}m")
    }

    override fun render(delta: Float) {
        rotationAngle += delta * 25f

        // Clear GL
        Gdx.gl.glViewport(0, 0, Gdx.graphics.backBufferWidth, Gdx.graphics.backBufferHeight)
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.14f, 1.0f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)

        try {
            Gdx.gl.glEnable(GL20.GL_DEPTH_TEST)

            fppCamera.setPosition(0f, 2.5f, 12f, false, delta)
            fppCamera.lookAtTarget(0f, 2.0f, 0f)

            val inst = currentInstance
            if (inst != null) {
                inst.transform.setToTranslation(0f, 0f, 0f)
                inst.transform.rotate(0f, 1f, 0f, rotationAngle)

                modelBatch.begin(fppCamera.camera)
                modelBatch.render(inst)
                modelBatch.end()
            }
        } catch (e: Throwable) {
            Gdx.app.error("EndpointGallery", "Render error", e)
        }

        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST)

        super.render(delta)
    }

    override fun dispose() {
        modelBatch.dispose()
        safeHouseFactory.dispose()
        super.dispose()
    }
}
