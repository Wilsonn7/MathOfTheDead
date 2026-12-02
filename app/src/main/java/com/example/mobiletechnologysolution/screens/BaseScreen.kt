package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.data.GameConfig

/**
 * Base Screen class for all UI and gameplay screens.
 * Uses ExtendViewport(1280, 720) for 100% unified 2D world scaling across all aspect ratios.
 * Displays Version Stamp, Real-Time Touch Diagnostics, and Prominent Red Error Banners.
 */
abstract class BaseScreen(val game: MathOfTheDeadGame) : ScreenAdapter() {

    companion object {
        const val BUILD_STAMP = "BUILD 2026.10.09-v1.0.3"
    }

    val viewport = ExtendViewport(1280f, 720f)

    /** Screens that set this draw the animated moon + skyline behind their UI (with a dark scrim on top). */
    protected open val useMenuBackground: Boolean = false
    private var sharedMenuBackground: com.example.mobiletechnologysolution.graphics.MenuBackground? = null
    val stage = Stage(viewport, game.spriteBatch)
    val inputMultiplexer = InputMultiplexer()

    var screenName: String = this.javaClass.simpleName
    var lastError: String = ""
    var lastTouchInfo: String = "Touch: NONE"

    private val touchDebugProcessor = object : InputAdapter() {
        override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
            val worldCoords = viewport.unproject(Vector2(screenX.toFloat(), screenY.toFloat()))
            val hitActor = stage.hit(worldCoords.x, worldCoords.y, true)
            val actorName = hitActor?.javaClass?.simpleName ?: "NONE"

            lastTouchInfo = "TOUCH_DOWN raw($screenX,$screenY) -> world(${worldCoords.x.toInt()},${worldCoords.y.toInt()}) [Hit: $actorName]"
            Gdx.app.log("TouchInput", lastTouchInfo)
            return false
        }

        override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
            val worldCoords = viewport.unproject(Vector2(screenX.toFloat(), screenY.toFloat()))
            val hitActor = stage.hit(worldCoords.x, worldCoords.y, true)
            val actorName = hitActor?.javaClass?.simpleName ?: "NONE"

            lastTouchInfo = "TOUCH_UP raw($screenX,$screenY) -> world(${worldCoords.x.toInt()},${worldCoords.y.toInt()}) [Hit: $actorName]"
            Gdx.app.log("TouchInput", lastTouchInfo)
            return false
        }
    }

    init {
        inputMultiplexer.addProcessor(touchDebugProcessor)
        inputMultiplexer.addProcessor(stage)
    }

    override fun show() {
        viewport.update(Gdx.graphics.width, Gdx.graphics.height, true)
        stage.viewport.update(Gdx.graphics.width, Gdx.graphics.height, true)
        Gdx.input.inputProcessor = inputMultiplexer
    }

    protected open fun clearScreen() {
        Gdx.gl.glClearColor(0.18f, 0.18f, 0.24f, 1.0f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
    }

    override fun render(delta: Float) {
        com.example.mobiletechnologysolution.utils.FreezeWatchdog.onRenderHeartbeat()
        clearScreen()
        viewport.apply()

        if (Gdx.input.inputProcessor != inputMultiplexer) {
            Gdx.input.inputProcessor = inputMultiplexer
        }

        if (useMenuBackground) {
            try {
                val bg = sharedMenuBackground ?: com.example.mobiletechnologysolution.graphics.MenuBackground().also { sharedMenuBackground = it }
                game.spriteBatch.projectionMatrix = viewport.camera.combined
                game.spriteBatch.begin()
                bg.updateAndRender(game.spriteBatch, viewport.worldWidth, viewport.worldHeight, delta)
                game.spriteBatch.end()
            } catch (e: Throwable) {
                Gdx.app.error("BaseScreen", "Menu background failed on $screenName", e)
            }
        }

        try {
            stage.act(delta)
            stage.draw()
        } catch (e: Throwable) {
            Gdx.app.error("BaseScreen", "Error rendering Stage UI on $screenName", e)
            lastError = e.localizedMessage ?: e.toString()
        }

        // Always render prominent error banner if lastError is not empty
        if (lastError.isNotEmpty()) {
            renderErrorBanner()
        }

        if (GameConfig.SHOW_DIAGNOSTICS) {
            renderDiagnosticOverlay()
        }
    }

    protected fun renderErrorBanner() {
        try {
            if (game.spriteBatch.isDrawing) game.spriteBatch.end()
            game.spriteBatch.begin()
            // Shared fonts are already scaled to world units: never change their scale here
            val font = game.uiStyleFactory.bodyFont
            font.color = Color.RED
            font.draw(game.spriteBatch, "ERROR: $lastError", 20f, viewport.worldHeight - 15f)
            game.spriteBatch.end()
        } catch (_: Throwable) {
        }
    }

    protected fun renderDiagnosticOverlay() {
        try {
            if (game.spriteBatch.isDrawing) game.spriteBatch.end()
            game.spriteBatch.begin()
            val font = game.uiStyleFactory.labelFont
            font.color = Color.YELLOW

            val fps = Gdx.graphics.framesPerSecond
            val wWidth = viewport.worldWidth.toInt()
            val wHeight = viewport.worldHeight.toInt()

            // Header line with Version Stamp
            val info = "$BUILD_STAMP | $screenName | FPS: $fps | World: ${wWidth}x${wHeight} | Screen: ${Gdx.graphics.width}x${Gdx.graphics.height}"
            font.draw(game.spriteBatch, info, 15f, viewport.worldHeight - 40f)

            // Touch info line
            font.color = Color.LIGHT_GRAY
            font.draw(game.spriteBatch, lastTouchInfo, 15f, viewport.worldHeight - 60f)

            // Supabase Status Banner (Under SHOW_DIAGNOSTICS - No keys or passwords shown)
            font.color = Color.CYAN
            font.draw(game.spriteBatch, "CLOUD SYNC: ${com.example.mobiletechnologysolution.db.SupabaseApiHelper.lastQuestionsSyncStatus}", 15f, viewport.worldHeight - 80f)

            game.spriteBatch.end()
        } catch (_: Throwable) {
        }
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        sharedMenuBackground?.dispose()
        sharedMenuBackground = null
        stage.dispose()
    }
}
