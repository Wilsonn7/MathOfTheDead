package com.example.mobiletechnologysolution

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.example.mobiletechnologysolution.audio.AudioManager
import com.example.mobiletechnologysolution.data.ProgressManager
import com.example.mobiletechnologysolution.db.CustomLevelRepository
import com.example.mobiletechnologysolution.db.ProgressRepository
import com.example.mobiletechnologysolution.db.QuestionRepository
import com.example.mobiletechnologysolution.db.UserRepository
import com.example.mobiletechnologysolution.screens.LevelCompleteScreen
import com.example.mobiletechnologysolution.screens.LevelSelectScreen
import com.example.mobiletechnologysolution.screens.PauseScreen
import com.example.mobiletechnologysolution.screens.ScreenManager
import com.example.mobiletechnologysolution.screens.SettingsScreen
import com.example.mobiletechnologysolution.screens.YouDiedScreen
import com.example.mobiletechnologysolution.ui.UIStyleFactory
import com.example.mobiletechnologysolution.utils.BootLog

/**
 * Main Entry Point for "MATH OF THE DEAD".
 * Features direct Proof-Of-Life Boot OK rendering, real-time BootLog diagnostics,
 * Non-Null Database Repositories Injection, and automated Screen Self-Tests.
 */
class MathOfTheDeadGame(
    val userRepository: UserRepository,
    val questionRepository: QuestionRepository,
    val customLevelRepository: CustomLevelRepository,
    val progressRepository: ProgressRepository
) : Game() {

    // Proof-Of-Life Boot Render Assets
    private lateinit var bootBatch: SpriteBatch
    private lateinit var bootFont: BitmapFont

    // Global Managers
    lateinit var spriteBatch: SpriteBatch
        private set
    lateinit var modelBatch: ModelBatch
        private set

    lateinit var progressManager: ProgressManager
        private set
    lateinit var audioManager: AudioManager
        private set
    lateinit var uiStyleFactory: UIStyleFactory
        private set
    lateinit var screenManager: ScreenManager
        private set

    override fun create() {
        // --- LANGKAH 1: PROOF OF LIFE ---
        try {
            BootLog.startStep("01_SpriteBatch_Font")
            bootBatch = SpriteBatch()
            bootFont = BitmapFont()
            spriteBatch = bootBatch
            BootLog.logOk("01_SpriteBatch_Font")
        } catch (t: Throwable) {
            BootLog.logFail("01_SpriteBatch_Font", t)
        }

        // --- LANGKAH 2: BOOT LOG SYSTEMATIC INIT ---

        // 2. ProgressManager
        try {
            BootLog.startStep("02_ProgressManager")
            progressManager = ProgressManager()
            BootLog.logOk("02_ProgressManager")
        } catch (t: Throwable) {
            BootLog.logFail("02_ProgressManager", t)
        }

        // 3. AudioManager
        try {
            BootLog.startStep("03_AudioManager")
            audioManager = AudioManager()
            if (::progressManager.isInitialized) {
                audioManager.updateSettings(progressManager.loadSettings())
            }
            BootLog.logOk("03_AudioManager")
        } catch (t: Throwable) {
            BootLog.logFail("03_AudioManager", t)
        }

        // 4. UIStyleFactory
        try {
            BootLog.startStep("04_UIStyleFactory")
            uiStyleFactory = UIStyleFactory()
            BootLog.logOk("04_UIStyleFactory")
        } catch (t: Throwable) {
            BootLog.logFail("04_UIStyleFactory", t)
        }

        // 5. ModelBatch
        try {
            BootLog.startStep("05_ModelBatch")
            modelBatch = ModelBatch()
            BootLog.logOk("05_ModelBatch")
        } catch (t: Throwable) {
            BootLog.logFail("05_ModelBatch", t)
        }

        // 10. ScreenManager
        try {
            BootLog.startStep("10_ScreenManager")
            screenManager = ScreenManager(this)
            BootLog.logOk("10_ScreenManager")
        } catch (t: Throwable) {
            BootLog.logFail("10_ScreenManager", t)
        }

        // 11. Run Automated Screen Self-Tests
        runScreenSelfTests()

        // 12. Auto-Login Check or Launch Login Screen
        try {
            BootLog.startStep("11_AutoLoginCheck")
            userRepository.getAutoLoginUser { user ->
                if (user != null) {
                    Gdx.app.log("MathOfTheDeadGame", "Auto-logged in as user: ${user.username}")
                    screenManager.showMainMenu()
                } else {
                    screenManager.showLogin()
                }
            }
            BootLog.logOk("11_AutoLoginCheck")
        } catch (t: Throwable) {
            BootLog.logFail("11_AutoLoginCheck", t)
            screenManager.showLogin()
        }
    }

    private fun runScreenSelfTests() {
        val tests = mapOf<String, () -> Any>(
            "SelfTest_LevelSelect" to { LevelSelectScreen(this) },
            "SelfTest_Settings" to { SettingsScreen(this) },
            "SelfTest_Pause" to { PauseScreen(uiStyleFactory.skin, progressManager.loadSettings(), {}, {}, {}) },
            "SelfTest_YouDied" to { YouDiedScreen(uiStyleFactory.skin, {}, {}) },
            "SelfTest_LevelComplete" to { LevelCompleteScreen(this, 1, 5, 1.0f, 30f) }
        )

        for ((testName, factory) in tests) {
            try {
                BootLog.startStep(testName)
                val testObj = factory()
                BootLog.logOk(testName)
                if (testObj is Screen) {
                    testObj.dispose()
                }
            } catch (t: Throwable) {
                Gdx.app.error("MathOfTheDeadGame", "Self-test failed for $testName", t)
                BootLog.logFail(testName, t)
            }
        }
    }

    override fun render() {
        // Clear screen with DARK RED (0.5, 0.05, 0.05)
        Gdx.gl.glClearColor(0.5f, 0.05f, 0.05f, 1.0f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)

        // Draw Proof-Of-Life Boot OK Overlay
        if (::bootBatch.isInitialized && ::bootFont.isInitialized) {
            try {
                bootBatch.begin()
                bootFont.color = Color.YELLOW
                bootFont.data.setScale(1.1f)

                // Header
                bootFont.draw(bootBatch, "MATH OF THE DEAD - BOOT OK", 20f, Gdx.graphics.height - 20f)

                // Status line
                bootFont.color = Color.CYAN
                bootFont.data.setScale(0.85f)
                val activeScreenName = screen?.javaClass?.simpleName ?: "NONE"
                val statusText = "FPS: ${Gdx.graphics.framesPerSecond} | Res: ${Gdx.graphics.width}x${Gdx.graphics.height} | Screen: $activeScreenName"
                bootFont.draw(bootBatch, statusText, 20f, Gdx.graphics.height - 45f)

                // Render BootLog steps list
                var yPos = Gdx.graphics.height - 75f
                for (step in BootLog.getSteps()) {
                    when (step.status) {
                        BootLog.StepStatus.OK -> bootFont.color = Color.GREEN
                        BootLog.StepStatus.FAIL -> bootFont.color = Color.RED
                        BootLog.StepStatus.RUNNING, BootLog.StepStatus.STUCK -> bootFont.color = Color.YELLOW
                        BootLog.StepStatus.PENDING -> bootFont.color = Color.LIGHT_GRAY
                    }
                    val line = "* [${step.status}] ${step.name} (${step.durationMs}ms) ${step.errorMsg}"
                    bootFont.draw(bootBatch, line, 20f, yPos)
                    yPos -= 22f
                    if (yPos < 20f) break
                }

                bootBatch.end()
            } catch (t: Throwable) {
                Gdx.app.error("MathOfTheDeadGame", "Boot overlay render error", t)
            }
        }

        // Render Active Screen
        try {
            super.render()
        } catch (t: Throwable) {
            Gdx.app.error("MathOfTheDeadGame", "Error in active screen render loop", t)
            BootLog.logFail("ScreenRenderLoop", t)
        }

        BootLog.updateStuckCheck()
    }

    override fun dispose() {
        try {
            if (::screenManager.isInitialized) screenManager.dispose()
            if (::uiStyleFactory.isInitialized) uiStyleFactory.dispose()
            if (::audioManager.isInitialized) audioManager.dispose()
            if (::modelBatch.isInitialized) modelBatch.dispose()
            if (::bootBatch.isInitialized) bootBatch.dispose()
            if (::bootFont.isInitialized) bootFont.dispose()
        } catch (t: Throwable) {
            Gdx.app.error("MathOfTheDeadGame", "Error during dispose", t)
        }
        super.dispose()
    }
}
