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
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.data.AdminManager
import com.example.mobiletechnologysolution.utils.BootLog

/**
 * Modal Admin Control Panel Dialog with dark backdrop container,
 * full admin toggles, and Android Back key support.
 */
class AdminPanelDialog(
    private val skin: Skin,
    private val onLogout: () -> Unit,
    private val onResetProgressConfirm: () -> Unit,
    private val onClose: () -> Unit
) {

    val modalOverlay = Table()
    val dialogTable = Table()
    private var confirmResetTable: Table? = null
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

        buildMainTable()
    }

    private fun buildMainTable() {
        dialogTable.clear()
        dialogTable.background = skin.getDrawable("panel-bg")
        dialogTable.pad(15f)
        dialogTable.defaults().pad(4f)
        dialogTable.touchable = Touchable.enabled

        val header = Label("ADMIN CONTROL PANEL", skin, "title")
        header.setFontScale(1.4f)
        header.setColor(0.3f, 1.0f, 0.4f, 1.0f)

        // 1. UNLOCK ALL LEVELS
        val unlockBtn = TextButton(getToggleText("UNLOCK ALL LEVELS", AdminManager.unlockAllLevels), skin)
        unlockBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                AdminManager.unlockAllLevels = !AdminManager.unlockAllLevels
                unlockBtn.setText(getToggleText("UNLOCK ALL LEVELS", AdminManager.unlockAllLevels))
            }
        })

        // 2. SHOW ANSWER
        val showAnswerBtn = TextButton(getToggleText("SHOW ANSWER HINT", AdminManager.showAnswerHint), skin)
        showAnswerBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                AdminManager.showAnswerHint = !AdminManager.showAnswerHint
                showAnswerBtn.setText(getToggleText("SHOW ANSWER HINT", AdminManager.showAnswerHint))
            }
        })

        // 3. GOD MODE
        val godBtn = TextButton(getToggleText("GOD MODE (NO HP LOSS)", AdminManager.godMode), skin)
        godBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                AdminManager.godMode = !AdminManager.godMode
                godBtn.setText(getToggleText("GOD MODE (NO HP LOSS)", AdminManager.godMode))
            }
        })

        // 4. AUTO SOLVE
        val autoBtn = TextButton(getToggleText("AUTO SOLVE BUTTON", AdminManager.autoSolve), skin)
        autoBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                AdminManager.autoSolve = !AdminManager.autoSolve
                autoBtn.setText(getToggleText("AUTO SOLVE BUTTON", AdminManager.autoSolve))
            }
        })

        // 5. SKIP ZOMBIE
        val skipBtn = TextButton(getToggleText("SKIP ZOMBIE BUTTON", AdminManager.skipZombie), skin)
        skipBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                AdminManager.skipZombie = !AdminManager.skipZombie
                skipBtn.setText(getToggleText("SKIP ZOMBIE BUTTON", AdminManager.skipZombie))
            }
        })

        // 6. RESET PROGRESS
        val resetBtn = TextButton("RESET ALL PROGRESS", skin)
        resetBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                showResetConfirm()
            }
        })

        // 7. LOGOUT
        val logoutBtn = TextButton("LOGOUT ADMIN", skin)
        logoutBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                AdminManager.logout()
                dismiss()
                onLogout()
            }
        })

        // 8. CLOSE
        val closeBtn = TextButton("CLOSE PANEL", skin, "green")
        closeBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                dismiss()
            }
        })

        dialogTable.add(header).colspan(2).row()
        dialogTable.add(unlockBtn).size(220f, 38f)
        dialogTable.add(showAnswerBtn).size(220f, 38f).row()
        dialogTable.add(godBtn).size(220f, 38f)
        dialogTable.add(autoBtn).size(220f, 38f).row()
        dialogTable.add(skipBtn).size(220f, 38f)
        dialogTable.add(resetBtn).size(220f, 38f).row()

        val bottomTable = Table()
        bottomTable.defaults().pad(4f).size(180f, 42f)
        bottomTable.add(logoutBtn)
        bottomTable.add(closeBtn)

        dialogTable.add(bottomTable).colspan(2).padTop(8f).row()
        dialogTable.setSize(480f, 320f)
    }

    private fun showResetConfirm() {
        val stage = dialogTable.stage ?: return

        val confirmT = Table()
        confirmResetTable = confirmT
        confirmT.background = skin.getDrawable("panel-bg")
        confirmT.pad(20f)
        confirmT.defaults().pad(10f)

        val warningL = Label("RESET SEMUA PROGRESS LEVEL & BINTANG?", skin)
        warningL.setColor(0.9f, 0.2f, 0.2f, 1f)

        val yesBtn = TextButton("YA, RESET", skin)
        yesBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                confirmT.remove()
                onResetProgressConfirm()
            }
        })

        val noBtn = TextButton("TIDAK, BATAL", skin, "green")
        noBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                confirmT.remove()
            }
        })

        val btnRow = Table()
        btnRow.defaults().pad(5f).size(150f, 44f)
        btnRow.add(yesBtn)
        btnRow.add(noBtn)

        confirmT.add(warningL).row()
        confirmT.add(btnRow).row()
        confirmT.setSize(420f, 200f)

        val w = stage.viewport.worldWidth
        val h = stage.viewport.worldHeight
        confirmT.setPosition((w - confirmT.width) / 2f, (h - confirmT.height) / 2f)
        stage.addActor(confirmT)
    }

    private fun getToggleText(name: String, state: Boolean): String {
        return if (state) "$name: ON" else "$name: OFF"
    }

    fun handleKeyDown(keycode: Int): Boolean {
        if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
            dismiss()
            return true
        }
        return false
    }

    fun dismiss() {
        confirmResetTable?.remove()
        confirmResetTable = null
        modalOverlay.isVisible = false
        modalOverlay.remove()
        onClose()
    }

    fun showInStage(stage: Stage) {
        buildMainTable()
        modalOverlay.isVisible = true
        modalOverlay.touchable = Touchable.enabled

        if (!modalOverlay.hasParent()) {
            stage.addActor(modalOverlay)
        }
        modalOverlay.toFront()

        Gdx.app.log("AdminPanelDialog", "Admin Panel Dialog Shown in Stage")
        BootLog.addStep("AdminPanel_Shown")
    }

    fun hide() {
        confirmResetTable?.remove()
        confirmResetTable = null
        modalOverlay.isVisible = false
        modalOverlay.remove()
        backdropTexture?.dispose()
        backdropTexture = null
    }
}
