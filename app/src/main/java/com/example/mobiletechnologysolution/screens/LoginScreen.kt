package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.R
import com.example.mobiletechnologysolution.audio.MusicManager
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.graphics.MenuBackground
import com.example.mobiletechnologysolution.ui.DialogTitleHelper
import com.example.mobiletechnologysolution.utils.BootLog

/**
 * Account Login & Register Screen featuring native system input prompts (Gdx.input.getTextInput),
 * context-aware dialog titles ("Login" vs "Register"), password masking, and top-left BACK button.
 */
class LoginScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    private val menuBackground = MenuBackground()

    private val titleLabel: Label
    private val statusLabel: Label
    private val userBoxBtn: TextButton
    private val passBoxBtn: TextButton
    private val submitBtn: TextButton
    private val modeToggleBtn: TextButton
    private val backBtn: TextButton

    private var isRegisterMode: Boolean = false
    private var typedUsername: String = ""
    private var typedPassword: String = ""

    init {
        screenName = "LOGIN SCREEN"

        val rootTable = Table()
        rootTable.setFillParent(true)

        // Top-Left Back Button
        backBtn = TextButton("< BACK TO MAIN MENU", game.uiStyleFactory.skin)
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                Gdx.app.log("LoginScreen", "CLICK BACK -> Navigating to MainMenuScreen")
                game.audioManager.playClick()
                game.screenManager.showMainMenu()
            }
        })

        val topBar = Table()
        topBar.add(backBtn).size(220f, 48f).left().expandX()

        titleLabel = Label("PEMAIN LOGIN", game.uiStyleFactory.skin, "title")
        titleLabel.setFontScale(1.8f)
        titleLabel.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        val formTable = Table()
        formTable.background = game.uiStyleFactory.drawable("panel-bg")
        formTable.pad(20f)
        formTable.defaults().pad(6f).fillX()

        userBoxBtn = TextButton("USERNAME: [ _ ]", game.uiStyleFactory.skin)
        userBoxBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                promptNativeUsername()
            }
        })

        passBoxBtn = TextButton("PASSWORD: [ _ ]", game.uiStyleFactory.skin)
        passBoxBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                promptNativePassword()
            }
        })

        submitBtn = TextButton("MASUK AKUN", game.uiStyleFactory.skin, "green")
        submitBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                submitAccountForm()
            }
        })

        modeToggleBtn = TextButton("BELUM PUNYA AKUN? DAFTAR SEKARANG", game.uiStyleFactory.skin)
        modeToggleBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                isRegisterMode = !isRegisterMode
                statusLabel.setText("")

                if (isRegisterMode) {
                    titleLabel.setText("REGISTRASI AKUN BARU")
                    submitBtn.setText("DAFTAR SEKARANG")
                    modeToggleBtn.setText("SUDAH PUNYA AKUN? LOGIN SEKARANG")
                } else {
                    titleLabel.setText("PEMAIN LOGIN")
                    submitBtn.setText("MASUK AKUN")
                    modeToggleBtn.setText("BELUM PUNYA AKUN? DAFTAR SEKARANG")
                }
            }
        })

        // Enlarged, clear status message label
        statusLabel = Label("", game.uiStyleFactory.skin)
        statusLabel.setFontScale(1.15f)
        statusLabel.setColor(Color.RED)

        formTable.add(userBoxBtn).height(72f).row()
        formTable.add(passBoxBtn).height(72f).row()
        formTable.add(submitBtn).height(72f).row()
        formTable.add(modeToggleBtn).size(360f, 54f).row()
        formTable.add(statusLabel).center().padTop(8f).row()

        rootTable.add(topBar).fillX().padTop(10f).padLeft(15f).row()
        rootTable.add(titleLabel).padTop(10f).padBottom(15f).row()
        rootTable.add(formTable).width(480f).padBottom(15f).row()

        stage.addActor(rootTable)

        // Handle Android Back Key / ESC key
        val backKeyProcessor = object : InputAdapter() {
            override fun keyDown(keycode: Int): Boolean {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    game.screenManager.showMainMenu()
                    return true
                }
                return false
            }
        }
        inputMultiplexer.addProcessor(backKeyProcessor)

        updateFormDisplay()
    }

    private fun promptNativeUsername() {
        val dialogTitle = DialogTitleHelper.getDialogTitle(isRegisterMode = isRegisterMode, isAdminFlow = false)
        Gdx.input.getTextInput(object : Input.TextInputListener {
            override fun input(text: String) {
                Gdx.app.postRunnable {
                    typedUsername = text.trim()
                    updateFormDisplay()
                }
            }

            override fun canceled() {
            }
        }, dialogTitle, typedUsername, "Username")
    }

    private fun promptNativePassword() {
        val dialogTitle = DialogTitleHelper.getDialogTitle(isRegisterMode = isRegisterMode, isAdminFlow = false)
        Gdx.input.getTextInput(object : Input.TextInputListener {
            override fun input(text: String) {
                Gdx.app.postRunnable {
                    typedPassword = text.trim()
                    updateFormDisplay()
                }
            }

            override fun canceled() {
            }
        }, dialogTitle, typedPassword, "Password")
    }

    private fun updateFormDisplay() {
        val userStr = if (typedUsername.isEmpty()) "[ _ ]" else "[ $typedUsername ]"
        val passMasked = if (typedPassword.isEmpty()) "[ _ ]" else "[ ${"*".repeat(typedPassword.length)} ]"

        userBoxBtn.setText("USERNAME: $userStr")
        passBoxBtn.setText("PASSWORD: $passMasked")
    }

    private fun submitAccountForm() {
        if (typedUsername.length !in 3..16) {
            statusLabel.setText("Username harus 3 - 16 karakter!")
            statusLabel.setColor(Color.RED)
            game.audioManager.playWrong()
            return
        }
        if (typedPassword.length < 6) {
            statusLabel.setText("Password minimal 6 karakter!")
            statusLabel.setColor(Color.RED)
            game.audioManager.playWrong()
            return
        }

        statusLabel.setText(if (isRegisterMode) "Mendaftarkan akun..." else "Memproses login...")
        statusLabel.setColor(Color.YELLOW)

        if (isRegisterMode) {
            game.userRepository.register(typedUsername, typedPassword) { success, msg, user ->
                if (success) {
                    game.audioManager.playCorrect()
                    statusLabel.setText(msg)
                    statusLabel.setColor(Color.GREEN)
                    game.screenManager.showMainMenu()
                } else {
                    game.audioManager.playWrong()
                    statusLabel.setText(msg)
                    statusLabel.setColor(Color.RED)
                }
            }
        } else {
            game.userRepository.login(typedUsername, typedPassword) { success, msg, user ->
                if (success) {
                    game.audioManager.playCorrect()
                    statusLabel.setText(msg)
                    statusLabel.setColor(Color.GREEN)
                    game.screenManager.showMainMenu()
                } else {
                    game.audioManager.playWrong()
                    statusLabel.setText(msg)
                    statusLabel.setColor(Color.RED)
                }
            }
        }
    }

    override fun show() {
        super.show()
        MusicManager.playMenuMusic(R.raw.bgm_menu)
    }

    override fun render(delta: Float) {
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
        menuBackground.dispose()
        super.dispose()
    }
}
