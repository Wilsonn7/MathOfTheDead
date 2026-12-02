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
import com.example.mobiletechnologysolution.ui.UiKit
import com.example.mobiletechnologysolution.ui.UiPalette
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

        val skin = game.uiStyleFactory.skin

        // Left: poster title, tagline and the main actions
        val left = Table()
        left.setFillParent(true)
        left.left().bottom().pad(36f, 96f, 48f, 0f)

        var logoImg: Image? = null
        try {
            val logoFile = Gdx.files.internal("app_icon.png")
            if (logoFile.exists()) {
                val tex = Texture(logoFile)
                appLogoTexture = tex
                logoImg = Image(tex)
            }
        } catch (e: Throwable) {
            Gdx.app.error("MainMenu", "Failed to load app_icon.png logo", e)
        }
        logoImg?.let { logo ->
            // Admin login is behind a 2-second long-press on the logo (same login flow as before)
            logo.addListener(object : com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener(20f, 0.4f, 1.6f, 0.15f) {
                override fun longPress(actor: com.badlogic.gdx.scenes.scene2d.Actor?, x: Float, y: Float): Boolean {
                    if (AdminConfig.ADMIN_MODE_ENABLED) onAdminClicked()
                    return true
                }
            })
            left.add(logo).size(80f).left().padBottom(18f).row()
        }

        val small = Label("MATH OF THE", skin, "h2")
        titleLabel = Label("DEAD", skin, "display")
        val underline = Image(skin.getDrawable("white"))
        underline.color = Color(UiPalette.KUNING)
        val tagline = Label("Jawab soalnya, hancurkan zombinya.", skin, "body-dim")
        left.add(small).left().row()
        left.add(titleLabel).left().padTop(-6f).row()
        left.add(underline).left().width(470f).height(9f).padTop(-4f).row()
        left.add(tagline).left().padTop(12f).padBottom(30f).row()

        playBtn = TextButton("MAIN", skin, "primary")
        withIcon(playBtn, "play-icon", 30f)
        UiKit.onClick(playBtn) { onPlayClicked() }

        qBankBtn = TextButton("Bank Soal", skin, "secondary-small")
        withIcon(qBankBtn, "book-icon", 32f)
        UiKit.onClick(qBankBtn) { onQBankClicked() }

        customLevelBtn = TextButton("Level Kustom", skin, "secondary-small")
        withIcon(customLevelBtn, "grid-icon", 32f)
        UiKit.onClick(customLevelBtn) { onCustomLevelClicked() }

        val row2 = Table()
        row2.add(qBankBtn).width(316f).height(UiKit.TOUCH).padRight(16f)
        row2.add(customLevelBtn).width(316f).height(UiKit.TOUCH)
        left.add(playBtn).left().width(648f).height(UiKit.TOUCH).padBottom(16f).row()
        left.add(row2).left()
        stage.addActor(left)

        // Top right: account chip + settings
        userLabel = Label("Tamu", skin, "h3")
        accountAuthBtn = TextButton("Masuk", skin, "ghost")
        UiKit.onClick(accountAuthBtn) {
            Gdx.app.log("MainMenu", "[MainMenu] accountAuthBtn clicked")
            game.audioManager.playClick()
            if (game.userRepository.getCurrentUser() != null) {
                game.userRepository.logout()
                updateAccountHeaderState()
                lastError = ""
            } else {
                game.screenManager.showLogin()
            }
        }
        val accountChip = Table()
        accountChip.background = skin.getDrawable("chip-bg")
        accountChip.pad(0f, 22f, 0f, 8f)
        accountChip.add(userLabel).padRight(14f)
        accountChip.add(accountAuthBtn).height(72f).minWidth(150f)

        settingsBtn = TextButton("", skin, "secondary")
        settingsBtn.clearChildren()
        settingsBtn.add(Image(skin.getDrawable("sliders-icon")).also { it.color = Color(UiPalette.CHALK) }).size(40f)
        UiKit.onClick(settingsBtn) { onSettingsClicked() }

        val topRight = Table()
        topRight.setFillParent(true)
        topRight.top().right().pad(24f)
        topRight.add(accountChip).height(UiKit.TOUCH).padRight(12f)
        topRight.add(settingsBtn).size(UiKit.TOUCH)
        stage.addActor(topRight)

        // Bottom right: quit
        exitBtn = TextButton("Keluar game", skin, "ghost")
        withIcon(exitBtn, "exit-icon", 30f)
        UiKit.onClick(exitBtn) { onExitClicked() }
        val bottomRight = Table()
        bottomRight.setFillParent(true)
        bottomRight.bottom().right().pad(24f)
        bottomRight.add(exitBtn).height(UiKit.TOUCH).minWidth(240f)
        stage.addActor(bottomRight)

        // Absolute Top-Left ADMIN Button
        adminBtn = TextButton(if (AdminManager.isAdmin) "ADMIN ON" else "ADMIN", game.uiStyleFactory.skin, "ghost")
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
            userLabel.setText(currentUser.username)
            accountAuthBtn.setText("Keluar akun")
        } else {
            userLabel.setText("Tamu")
            accountAuthBtn.setText("Masuk")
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

        // The admin entry is the long-press on the logo; this chip only shows while admin mode is on
        val btnWidth = 200f
        val btnHeight = UiKit.TOUCH

        val x = safeLeftWorld + 96f + 80f + 20f
        val y = wHeight - safeTopWorld - btnHeight - 30f

        adminBtn.setBounds(x, y, btnWidth, btnHeight)
        adminBtn.isVisible = AdminConfig.ADMIN_MODE_ENABLED && AdminManager.isAdmin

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
            adminBtn.label.color = Color(UiPalette.BENAR)
        } else {
            adminBtn.setText("ADMIN")
            adminBtn.label.color = Color(UiPalette.CHALK_2)
        }
        adminBtn.isVisible = AdminConfig.ADMIN_MODE_ENABLED && AdminManager.isAdmin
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

    /** Puts an icon in front of a TextButton's label, tinted like the label. */
    private fun withIcon(button: TextButton, icon: String, size: Float) {
        val label = button.label
        button.clearChildren()
        val img = Image(game.uiStyleFactory.skin.getDrawable(icon))
        img.color = Color(button.style.fontColor)
        button.add(img).size(size).padRight(14f)
        button.add(label)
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
