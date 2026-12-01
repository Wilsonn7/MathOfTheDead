package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.R
import com.example.mobiletechnologysolution.audio.MusicManager
import com.example.mobiletechnologysolution.data.AdminConfig
import com.example.mobiletechnologysolution.data.AdminManager
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.graphics.MenuBackground
import com.example.mobiletechnologysolution.ui.AdminPanelDialog
import com.example.mobiletechnologysolution.utils.BootLog
import com.example.mobiletechnologysolution.utils.InsetsProvider
import kotlin.math.sin

/**
 * Main Menu Screen featuring procedural 2D horror MenuBackground,
 * pulsing title animations, glassmorphic buttons, absolute top-left ADMIN button,
 * dynamic user account state (GUEST + LOGIN vs USER + LOGOUT), and navigation.
 */
class MainMenuScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    private val menuBackground = MenuBackground()

    private var sceneTimer: Float = 0f
    private val titleLabel: Label

    private val userLabel: Label
    private val accountAuthBtn: TextButton

    private val adminBtn: TextButton
    private val playBtn: TextButton
    private val qBankBtn: TextButton
    private val customLevelBtn: TextButton
    private val settingsBtn: TextButton
    private val exitBtn: TextButton

    private var adminPanelDialog: AdminPanelDialog? = null
    private var appLogoTexture: Texture? = null

    private var tempUsername: String = ""
    private var devTapCount: Int = 0
    private var lastDevTapTime: Long = 0L

    init {
        screenName = "MAIN MENU SCREEN"

        val rootTable = Table()
        rootTable.setFillParent(true)

        // Load App Logo Image
        try {
            val logoFile = Gdx.files.internal("app_icon.png")
            if (logoFile.exists()) {
                val tex = Texture(logoFile)
                appLogoTexture = tex
                val logoImg = Image(tex)
                rootTable.add(logoImg).size(90f, 90f).padBottom(5f).row()
            }
        } catch (e: Throwable) {
            Gdx.app.error("MainMenu", "Failed to load app_icon.png logo", e)
        }

        // Account Header Bar (GUEST + LOGIN vs USER: <name> + LOGOUT)
        val accountTable = Table()
        accountTable.background = game.uiStyleFactory.drawable("panel-bg")
        accountTable.pad(4f, 12f, 4f, 12f)

        userLabel = Label("GUEST", game.uiStyleFactory.skin)
        accountAuthBtn = TextButton("LOGIN", game.uiStyleFactory.skin)

        accountAuthBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                Gdx.app.log("MainMenu", "[MainMenu] accountAuthBtn clicked")
                game.audioManager.playClick()
                if (game.userRepository.getCurrentUser() != null) {
                    game.userRepository.logout()
                    updateAccountHeaderState()
                    lastError = "LOGOUT SUKSES"
                } else {
                    game.screenManager.showLogin()
                }
            }
        })

        accountTable.add(userLabel).padRight(12f)
        accountTable.add(accountAuthBtn).size(100f, 36f)

        titleLabel = Label(GameConfig.GAME_TITLE, game.uiStyleFactory.skin, "title")
        titleLabel.setFontScale(2.4f)
        titleLabel.setColor(1.0f, 0.2f, 0.2f, 1.0f)

        playBtn = TextButton("PLAY GAME", game.uiStyleFactory.skin, "green")
        playBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onPlayClicked()
            }
        })

        qBankBtn = TextButton("BANK SOAL", game.uiStyleFactory.skin)
        qBankBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onQBankClicked()
            }
        })

        customLevelBtn = TextButton("LEVEL KUSTOM", game.uiStyleFactory.skin)
        customLevelBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onCustomLevelClicked()
            }
        })

        settingsBtn = TextButton("SETTINGS", game.uiStyleFactory.skin)
        settingsBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onSettingsClicked()
            }
        })

        exitBtn = TextButton("EXIT", game.uiStyleFactory.skin)
        exitBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onExitClicked()
            }
        })

        rootTable.add(accountTable).padBottom(10f).row()
        rootTable.add(titleLabel).padBottom(20f).row()

        val mainBtns = Table()
        mainBtns.defaults().pad(4f).size(300f, 52f)
        mainBtns.add(playBtn).row()
        mainBtns.add(qBankBtn).row()
        mainBtns.add(customLevelBtn).row()

        val subBtns = Table()
        subBtns.defaults().pad(4f).size(146f, 44f)
        subBtns.add(settingsBtn)
        subBtns.add(exitBtn)

        rootTable.add(mainBtns).row()
        rootTable.add(subBtns).padTop(4f).row()

        stage.addActor(rootTable)

        // Absolute Top-Left ADMIN Button
        adminBtn = TextButton(if (AdminManager.isAdmin) "ADMIN ON" else "ADMIN", game.uiStyleFactory.skin)
        updateAdminButtonState()

        adminBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onAdminClicked()
            }
        })

        setupAdminButtonPosition()

        // Direct Touch Processor for Admin Dialog Keys & Dev 5-Tap Toggle
        val directTouchProcessor = object : InputAdapter() {
            override fun keyDown(keycode: Int): Boolean {
                if (adminPanelDialog?.isVisible == true) {
                    return adminPanelDialog!!.handleKeyDown(keycode)
                }
                return false
            }

            override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                if (adminPanelDialog?.isVisible == true) {
                    return false
                }

                // 5-Tap Developer Toggle in Top-Right Corner
                if (screenX > Gdx.graphics.width - 200 && screenY < 200) {
                    val now = System.currentTimeMillis()
                    if (now - lastDevTapTime < 2000L) {
                        devTapCount++
                    } else {
                        devTapCount = 1
                    }
                    lastDevTapTime = now

                    if (devTapCount >= 5) {
                        devTapCount = 0
                        GameConfig.SHOW_DIAGNOSTICS = !GameConfig.SHOW_DIAGNOSTICS
                        val prefs = Gdx.app.getPreferences("math_of_the_dead_preferences_v3")
                        prefs.putBoolean("show_diagnostics_dev", GameConfig.SHOW_DIAGNOSTICS)
                        prefs.flush()
                        val devMsg = "DEV TOGGLE -> SHOW_DIAGNOSTICS: ${if (GameConfig.SHOW_DIAGNOSTICS) "ON" else "OFF"}"
                        Gdx.app.log("MainMenu", devMsg)
                        lastError = devMsg
                    }
                }
                return false
            }
        }

        inputMultiplexer.clear()
        inputMultiplexer.addProcessor(stage)
        inputMultiplexer.addProcessor(directTouchProcessor)

        updateAccountHeaderState()
        BootLog.logOk("12_MainMenuScreen")
    }

    private fun updateAccountHeaderState() {
        val currentUser = game.userRepository.getCurrentUser()
        if (currentUser != null) {
            userLabel.setText("USER: ${currentUser.username}")
            userLabel.setColor(Color.GREEN)
            accountAuthBtn.setText("LOGOUT")
        } else {
            userLabel.setText("GUEST")
            userLabel.setColor(Color.YELLOW)
            accountAuthBtn.setText("LOGIN")
        }
    }

    private fun setupAdminButtonPosition() {
        val wWidth = viewport.worldWidth
        val wHeight = viewport.worldHeight

        val safeInsetLeftPx = InsetsProvider.getEffectiveInsetLeft()
        val safeInsetTopPx = InsetsProvider.getEffectiveInsetTop()

        val screenW = Gdx.graphics.width.toFloat().coerceAtLeast(1f)
        val screenH = Gdx.graphics.height.toFloat().coerceAtLeast(1f)

        val safeLeftWorld = (safeInsetLeftPx / screenW) * wWidth
        val safeTopWorld = (safeInsetTopPx / screenH) * wHeight

        val btnWidth = 120f
        val btnHeight = 48f

        val x = safeLeftWorld + (wWidth * 0.02f)
        val y = wHeight - safeTopWorld - btnHeight - (wHeight * 0.03f)

        adminBtn.setBounds(x, y, btnWidth, btnHeight)
        adminBtn.isVisible = AdminConfig.ADMIN_MODE_ENABLED

        if (!adminBtn.hasParent()) {
            stage.addActor(adminBtn)
        }
    }

    override fun show() {
        super.show()
        updateAccountHeaderState()
        MusicManager.playMenuMusic(R.raw.bgm_menu)
    }

    override fun resize(width: Int, height: Int) {
        super.resize(width, height)
        setupAdminButtonPosition()
    }

    private fun updateAdminButtonState() {
        if (AdminManager.isAdmin) {
            adminBtn.setText("ADMIN ON")
            adminBtn.label.setColor(Color(0.2f, 0.85f, 0.35f, 1f))
        } else {
            adminBtn.setText("ADMIN")
            adminBtn.label.setColor(Color.WHITE)
        }
    }

    private fun onAdminClicked() {
        game.audioManager.playClick()

        if (AdminManager.isAdmin) {
            showAdminPanel()
        } else {
            startNativeAdminLogin()
        }
    }

    private fun startNativeAdminLogin() {
        if (AdminManager.isLockoutActive()) {
            val rem = AdminManager.getRemainingLockoutSeconds()
            lastError = "Login dikunci! Coba lagi $rem detik."
            return
        }

        tempUsername = ""

        Gdx.input.getTextInput(object : Input.TextInputListener {
            override fun input(usernameInput: String) {
                tempUsername = usernameInput.trim()

                Gdx.app.postRunnable {
                    promptPassword()
                }
            }

            override fun canceled() {
                Gdx.app.postRunnable {
                    Gdx.app.log("MainMenu", "Admin Login username prompt canceled")
                    BootLog.addStep("AdminLogin_Canceled")
                }
            }
        }, "Admin Login", "", "Username")
    }

    private fun promptPassword() {
        val currentUsername = tempUsername

        Gdx.input.getTextInput(object : Input.TextInputListener {
            override fun input(passwordInput: String) {
                val pass = passwordInput.trim()

                Gdx.app.postRunnable {
                    val result = AdminManager.verifyLoginCredentialsDetailed(currentUsername, pass)

                    if (result.isSuccess) {
                        AdminManager.setAdminLoggedIn()
                        updateAdminButtonState()
                        lastError = ""

                        Gdx.app.log("MainMenu", "Admin login success")
                        BootLog.addStep("AdminLogin_Success")
                        BootLog.logOk("AdminLogin_Success")

                        showAdminPanel()
                    } else {
                        AdminManager.failedAttempts++
                        if (AdminManager.failedAttempts >= 5) {
                            AdminManager.lockoutUntilTimestamp = System.currentTimeMillis() + 30_000L
                            lastError = "Login dikunci! 5x Salah, coba lagi 30 detik."
                        } else {
                            lastError = "Login gagal"
                        }
                        Gdx.app.log("MainMenu", "Admin login failed: ${result.reason}")
                        BootLog.addStep("AdminLogin_Failed")
                    }
                }
            }

            override fun canceled() {
                Gdx.app.postRunnable {
                    Gdx.app.log("MainMenu", "Admin Login password prompt canceled")
                    BootLog.addStep("AdminLogin_Canceled")
                }
            }
        }, "Admin Login", "", "Password")
    }

    private fun showAdminPanel() {
        try {
            adminPanelDialog?.hide()
            val dialog = AdminPanelDialog(
                skin = game.uiStyleFactory.skin,
                onLogout = {
                    adminPanelDialog?.hide()
                    adminPanelDialog = null
                    updateAdminButtonState()
                },
                onResetProgressConfirm = {
                    game.progressManager.resetAllProgress()
                    game.audioManager.playClick()
                    lastError = "ALL PROGRESS RESET TO 0!"
                },
                onClose = {
                    adminPanelDialog?.hide()
                    adminPanelDialog = null
                    updateAdminButtonState()
                }
            )
            adminPanelDialog = dialog
            dialog.showInStage(stage)
        } catch (e: Throwable) {
            Gdx.app.error("MainMenu", "Error showing Admin Panel dialog", e)
            lastError = "Admin Panel Error: ${e.localizedMessage}"
        }
    }

    private fun onPlayClicked() {
        val msg = "CLICK PLAY GAME -> Navigating to LevelSelect"
        Gdx.app.log("MainMenu", msg)
        game.audioManager.playClick()
        game.screenManager.showLevelSelect()
    }

    private fun onQBankClicked() {
        val msg = "[MainMenu] CLICK BANK SOAL -> Navigating to QuestionBankScreen"
        Gdx.app.log("MainMenu", msg)
        game.audioManager.playClick()
        game.screenManager.showQuestionBank()
    }

    private fun onCustomLevelClicked() {
        val msg = "[MainMenu] CLICK LEVEL KUSTOM -> Navigating to CustomLevelManagerScreen"
        Gdx.app.log("MainMenu", msg)
        game.audioManager.playClick()
        game.screenManager.showCustomLevelManager()
    }

    private fun onSettingsClicked() {
        val msg = "CLICK SETTINGS -> Navigating to SettingsScreen"
        Gdx.app.log("MainMenu", msg)
        game.audioManager.playClick()
        game.screenManager.showSettings()
    }

    private fun onExitClicked() {
        val msg = "CLICK EXIT -> Exiting App"
        Gdx.app.log("MainMenu", msg)
        game.audioManager.playClick()
        Gdx.app.exit()
    }

    override fun render(delta: Float) {
        sceneTimer += delta

        updateAdminButtonState()
        updateAccountHeaderState()

        val pulse = sin(sceneTimer * 3.5f) * 0.15f + 0.85f
        titleLabel.setColor(1.0f, 0.2f * pulse, 0.2f * pulse, 1.0f)

        viewport.apply()
        game.spriteBatch.projectionMatrix = viewport.camera.combined
        game.spriteBatch.begin()
        menuBackground.updateAndRender(game.spriteBatch, viewport.worldWidth, viewport.worldHeight, delta)
        game.spriteBatch.end()

        stage.act(delta)
        stage.draw()

        if (GameConfig.SHOW_DIAGNOSTICS) {
            renderDiagnosticOverlay()
        }
    }

    override fun dispose() {
        adminPanelDialog?.hide()
        menuBackground.dispose()
        appLogoTexture?.dispose()
        appLogoTexture = null
        super.dispose()
    }
}
