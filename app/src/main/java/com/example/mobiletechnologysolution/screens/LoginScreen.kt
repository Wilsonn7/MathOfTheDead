package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.utils.Align
import com.example.mobiletechnologysolution.ui.UiKit
import com.example.mobiletechnologysolution.ui.UiPalette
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

        val skin = game.uiStyleFactory.skin
        val rootTable = Table()
        rootTable.setFillParent(true)
        rootTable.background = skin.newDrawable("white", Color(0.024f, 0.04f, 0.035f, 0.5f))

        backBtn = TextButton("Kembali", skin, "secondary-small")
        val backLbl = backBtn.label
        backBtn.clearChildren()
        backBtn.add(Image(skin.getDrawable("back-icon")).also { it.color = Color(UiPalette.CHALK) }).size(34f).padRight(8f)
        backBtn.add(backLbl)
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                Gdx.app.log("LoginScreen", "CLICK BACK -> Navigating to MainMenuScreen")
                game.audioManager.playClick()
                game.screenManager.showMainMenu()
            }
        })
        val topLeft = Table()
        topLeft.setFillParent(true)
        topLeft.top().left().pad(24f)
        topLeft.add(backBtn).height(UiKit.TOUCH).minWidth(200f)

        titleLabel = Label("MASUK", skin, "h2")

        val formTable = Table()
        formTable.background = skin.getDrawable("panel-bg")
        formTable.pad(26f, 44f, 22f, 44f)
        formTable.defaults().growX()

        userBoxBtn = TextButton("", skin, "field")
        userBoxBtn.label.setAlignment(Align.left)
        userBoxBtn.getLabelCell().padLeft(26f).padRight(26f)
        userBoxBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                promptNativeUsername()
            }
        })

        passBoxBtn = TextButton("", skin, "field")
        passBoxBtn.label.setAlignment(Align.left)
        passBoxBtn.getLabelCell().padLeft(26f).padRight(26f)
        passBoxBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                promptNativePassword()
            }
        })

        submitBtn = TextButton("Masuk", skin, "primary")
        submitBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                submitAccountForm()
            }
        })

        modeToggleBtn = TextButton("Belum punya akun? Daftar", skin, "ghost")
        modeToggleBtn.style = TextButton.TextButtonStyle(modeToggleBtn.style).also { it.up = null; it.down = null }
        modeToggleBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                isRegisterMode = !isRegisterMode
                statusLabel.setText("")
                if (isRegisterMode) {
                    titleLabel.setText("DAFTAR")
                    submitBtn.setText("Buat akun")
                    modeToggleBtn.setText("Sudah punya akun? Masuk")
                } else {
                    titleLabel.setText("MASUK")
                    submitBtn.setText("Masuk")
                    modeToggleBtn.setText("Belum punya akun? Daftar")
                }
            }
        })

        statusLabel = Label("", skin, "body")
        statusLabel.setWrap(true)
        statusLabel.setAlignment(Align.center)

        formTable.add(titleLabel).left().padBottom(12f).row()
        formTable.add(Label("NAMA PENGGUNA", skin, "label")).left().padBottom(8f).row()
        formTable.add(userBoxBtn).height(92f).padBottom(12f).row()
        formTable.add(Label("KATA SANDI", skin, "label")).left().padBottom(8f).row()
        formTable.add(passBoxBtn).height(92f).padBottom(8f).row()
        formTable.add(statusLabel).padBottom(8f).row()
        formTable.add(submitBtn).height(92f).padBottom(4f).row()
        formTable.add(modeToggleBtn).height(92f)

        rootTable.add(formTable).width(640f)

        stage.addActor(rootTable)
        stage.addActor(topLeft)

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
        userBoxBtn.setText(if (typedUsername.isEmpty()) "Ketuk untuk isi" else typedUsername)
        userBoxBtn.label.color = Color(if (typedUsername.isEmpty()) UiPalette.CHALK_3 else UiPalette.CHALK)
        passBoxBtn.setText(if (typedPassword.isEmpty()) "Ketuk untuk isi" else "•".repeat(typedPassword.length))
        passBoxBtn.label.color = Color(if (typedPassword.isEmpty()) UiPalette.CHALK_3 else UiPalette.CHALK)
    }

    private fun submitAccountForm() {
        if (typedUsername.length !in 3..16) {
            statusLabel.setText("Nama pengguna harus 3–16 huruf.")
            statusLabel.color = Color(UiPalette.SALAH)
            game.audioManager.playWrong()
            return
        }
        if (typedPassword.length < 6) {
            statusLabel.setText("Kata sandi minimal 6 huruf.")
            statusLabel.color = Color(UiPalette.SALAH)
            game.audioManager.playWrong()
            return
        }

        statusLabel.setText(if (isRegisterMode) "Mendaftarkan akun..." else "Memproses login...")
        statusLabel.color = Color(UiPalette.KUNING)

        if (isRegisterMode) {
            game.userRepository.register(typedUsername, typedPassword) { success, msg, user ->
                if (success) {
                    game.audioManager.playCorrect()
                    statusLabel.setText(msg)
                    statusLabel.color = Color(UiPalette.BENAR)
                    game.screenManager.showMainMenu()
                } else {
                    game.audioManager.playWrong()
                    statusLabel.setText(msg)
                    statusLabel.color = Color(UiPalette.SALAH)
                }
            }
        } else {
            game.userRepository.login(typedUsername, typedPassword) { success, msg, user ->
                if (success) {
                    game.audioManager.playCorrect()
                    statusLabel.setText(msg)
                    statusLabel.color = Color(UiPalette.BENAR)
                    game.screenManager.showMainMenu()
                } else {
                    game.audioManager.playWrong()
                    statusLabel.setText(msg)
                    statusLabel.color = Color(UiPalette.SALAH)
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
