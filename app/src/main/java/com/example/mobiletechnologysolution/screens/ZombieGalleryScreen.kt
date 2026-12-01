package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g3d.Environment
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.game.FppCamera
import com.example.mobiletechnologysolution.math.MathExpression
import com.example.mobiletechnologysolution.zombies.ZombieEntity
import com.example.mobiletechnologysolution.zombies.ZombieModelFactory
import com.example.mobiletechnologysolution.zombies.ZombieType

/**
 * 3D Zombie Gallery Preview Screen.
 * Renders all 10 distinct zombie types lined up in 3D space with rotating animation and character labels.
 */
class ZombieGalleryScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    private val fppCamera = FppCamera(67f, 1280f, 720f)
    private val zombieFactory = ZombieModelFactory()
    private val zombies = mutableListOf<ZombieEntity>()
    private val environment = Environment()

    private var currentTypeIndex = 0
    private var rotateAngle = 0f

    private val typeNameLabel: Label

    init {
        screenName = "ZOMBIE GALLERY 3D"

        environment.set(ColorAttribute(ColorAttribute.AmbientLight, Color(0.6f, 0.6f, 0.6f, 1f)))
        environment.add(DirectionalLight().set(Color(1f, 0.9f, 0.8f, 1f), Vector3(-0.4f, -0.8f, -0.4f)))

        // Spawn all 10 zombie types lined up
        val dummyExpr = MathExpression("1 + 1", "1 + 1", 2, 1, 0)
        val allTypes = ZombieType.values()

        for (i in allTypes.indices) {
            val type = allTypes[i]
            val instance = zombieFactory.createInstance(type)
            val pos = Vector3(0f, 0f, -6f)
            val zombie = ZombieEntity(i, type, instance, dummyExpr, pos)
            zombies.add(zombie)
        }

        // Setup UI
        val rootTable = Table()
        rootTable.setFillParent(true)

        val header = Label("3D ZOMBIE GALLERY (10 TYPES)", game.uiStyleFactory.skin, "title")
        header.setFontScale(1.6f)
        header.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        typeNameLabel = Label("", game.uiStyleFactory.skin, "title")
        typeNameLabel.setFontScale(1.4f)
        typeNameLabel.setColor(0.3f, 1.0f, 0.4f, 1.0f)

        val buttonsTable = Table()
        buttonsTable.defaults().pad(10f).size(160f, 48f)

        val prevBtn = TextButton("< PREV", game.uiStyleFactory.skin)
        prevBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                currentTypeIndex = (currentTypeIndex - 1 + zombies.size) % zombies.size
                updateTypeLabel()
            }
        })

        val nextBtn = TextButton("NEXT >", game.uiStyleFactory.skin, "green")
        nextBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                currentTypeIndex = (currentTypeIndex + 1) % zombies.size
                updateTypeLabel()
            }
        })

        val backBtn = TextButton("< MAIN MENU", game.uiStyleFactory.skin)
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.screenManager.showMainMenu()
            }
        })

        buttonsTable.add(prevBtn)
        buttonsTable.add(nextBtn)
        buttonsTable.add(backBtn)

        rootTable.add(header).top().padTop(15f).row()
        rootTable.add().expandY().row()
        rootTable.add(typeNameLabel).bottom().padBottom(10f).row()
        rootTable.add(buttonsTable).bottom().padBottom(20f)

        stage.addActor(rootTable)
        updateTypeLabel()
    }

    private fun updateTypeLabel() {
        val currentZombie = zombies.getOrNull(currentTypeIndex)
        if (currentZombie != null) {
            typeNameLabel.setText("${currentTypeIndex + 1}/10: ${currentZombie.type.typeName}")
        }
    }

    override fun render(delta: Float) {
        rotateAngle += delta * 45f

        // 1. Clear GL
        Gdx.gl.glViewport(0, 0, Gdx.graphics.backBufferWidth, Gdx.graphics.backBufferHeight)
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.14f, 1.0f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)

        // 2. Render Active 3D Zombie Model
        try {
            Gdx.gl.glEnable(GL20.GL_DEPTH_TEST)
            Gdx.gl.glDisable(GL20.GL_BLEND)

            fppCamera.camera.position.set(0f, 1.5f, 0f)
            fppCamera.camera.lookAt(0f, 1.2f, -6f)
            fppCamera.camera.update()

            val activeZombie = zombies.getOrNull(currentTypeIndex)
            if (activeZombie != null) {
                activeZombie.instance.transform.setToTranslation(0f, 0f, -6f)
                activeZombie.instance.transform.rotate(Vector3.Y, rotateAngle)
                activeZombie.instance.transform.scl(activeZombie.type.widthScale, activeZombie.type.heightScale, activeZombie.type.widthScale)

                game.modelBatch.begin(fppCamera.camera)
                game.modelBatch.render(activeZombie.instance, environment)
                game.modelBatch.end()
            }
        } catch (e: Throwable) {
            Gdx.app.error("ZombieGallery", "3D Render Error", e)
        }

        // 3. Reset GL for 2D
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST)
        Gdx.gl.glEnable(GL20.GL_BLEND)

        super.render(delta)
    }

    override fun dispose() {
        zombieFactory.dispose()
        super.dispose()
    }
}
