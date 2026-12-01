package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.ui.TextField
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.data.AdminManager

/**
 * Admin Login Dialog featuring Username & Password TextFields,
 * SHA-256 password hash verification, 5-attempt lockout guard, dark modal backdrop,
 * and Android soft keyboard support.
 */
class AdminLoginDialog(
    private val skin: Skin,
    private val onLoginSuccess: () -> Unit,
    private val onCancel: () -> Unit
) {

    val modalOverlay = Table()
    val dialogTable = Table()

    private val userField: TextField
    private val passField: TextField
    private val errorLabel: Label
    private var backdropTexture: Texture? = null

    val isVisible: Boolean
        get() = modalOverlay.isVisible && modalOverlay.hasParent()

    init {
        modalOverlay.setFillParent(true)
        modalOverlay.touchable = Touchable.enabled

        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color(0f, 0f, 0f, 0.75f))
        pixmap.fill()
        val tex = Texture(pixmap)
        pixmap.dispose()
        backdropTexture = tex

        val backdropImg = Image(tex)
        backdropImg.setFillParent(true)
        backdropImg.touchable = Touchable.enabled
        backdropImg.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                dismiss()
            }
        })

        modalOverlay.addActor(backdropImg)
        modalOverlay.add(dialogTable).center()

        dialogTable.background = skin.getDrawable("panel-bg")
        dialogTable.pad(20f)
        dialogTable.defaults().pad(8f)
        dialogTable.touchable = Touchable.enabled

        val headerLabel = Label("ADMIN LOGIN", skin, "title")
        headerLabel.setFontScale(1.4f)
        headerLabel.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        userField = TextField("", skin)
        userField.messageText = "Username"
        userField.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                Gdx.input.setOnscreenKeyboardVisible(true)
            }
        })

        passField = TextField("", skin)
        passField.messageText = "Password"
        passField.isPasswordMode = true
        passField.setPasswordCharacter('*')
        passField.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                Gdx.input.setOnscreenKeyboardVisible(true)
            }
        })

        errorLabel = Label("", skin)
        errorLabel.setColor(0.9f, 0.2f, 0.2f, 1.0f)

        val loginBtn = TextButton("LOGIN", skin, "green")
        loginBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                attemptLogin()
            }
        })

        val cancelBtn = TextButton("CANCEL", skin)
        cancelBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                dismiss()
            }
        })

        val btnTable = Table()
        btnTable.defaults().pad(5f).size(140f, 44f)
        btnTable.add(loginBtn)
        btnTable.add(cancelBtn)

        dialogTable.add(headerLabel).colspan(2).row()
        dialogTable.add(Label("Username:", skin)).left()
        dialogTable.add(userField).width(240f).row()
        dialogTable.add(Label("Password:", skin)).left()
        dialogTable.add(passField).width(240f).row()
        dialogTable.add(errorLabel).colspan(2).center().row()
        dialogTable.add(btnTable).colspan(2).padTop(10f).row()

        dialogTable.setSize(440f, 320f)
    }

    private fun attemptLogin() {
        if (AdminManager.isLockoutActive()) {
            val rem = AdminManager.getRemainingLockoutSeconds()
            errorLabel.setText("Login dikunci! Coba lagi $rem detik.")
            return
        }

        val u = userField.text.trim()
        val p = passField.text.trim()

        if (AdminManager.verifyLoginCredentials(u, p)) {
            AdminManager.setAdminLoggedIn()
            errorLabel.setText("")
            passField.text = ""
            Gdx.input.setOnscreenKeyboardVisible(false)
            onLoginSuccess()
        } else {
            AdminManager.failedAttempts++
            passField.text = ""

            if (AdminManager.failedAttempts >= 5) {
                AdminManager.lockoutUntilTimestamp = System.currentTimeMillis() + 30_000L
                errorLabel.setText("5x Salah! Login dikunci 30 detik.")
            } else {
                val left = 5 - AdminManager.failedAttempts
                errorLabel.setText("Login gagal! Sisa percobaan: $left")
            }
        }
    }

    fun handleKeyDown(keycode: Int): Boolean {
        if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
            dismiss()
            return true
        }
        return false
    }

    fun dismiss() {
        Gdx.input.setOnscreenKeyboardVisible(false)
        modalOverlay.isVisible = false
        modalOverlay.remove()
        onCancel()
    }

    fun showInStage(stage: Stage) {
        modalOverlay.isVisible = true
        modalOverlay.touchable = Touchable.enabled

        if (!modalOverlay.hasParent()) {
            stage.addActor(modalOverlay)
        }
        modalOverlay.toFront()

        stage.keyboardFocus = userField
        Gdx.input.setOnscreenKeyboardVisible(true)
    }

    fun hide() {
        Gdx.input.setOnscreenKeyboardVisible(false)
        modalOverlay.isVisible = false
        modalOverlay.remove()
        backdropTexture?.dispose()
        backdropTexture = null
    }
}
