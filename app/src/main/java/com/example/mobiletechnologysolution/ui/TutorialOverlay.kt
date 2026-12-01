package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener

/**
 * Level 1 Tutorial Overlay explaining Joystick movement, Touch Look drag,
 * zombie encounter trigger radius, and Numpad math input using 100% Pure ASCII characters.
 */
class TutorialOverlay(skin: Skin, val onDismiss: () -> Unit) {

    val table = Table()
    val gotItBtn: TextButton
    val skipBtn: TextButton

    private var activeTimeSec: Float = 0f

    init {
        table.background = skin.getDrawable("panel-bg")
        table.pad(20f)

        val title = Label("MISSION BRIEFING & CONTROLS", skin, "title")
        title.setColor(1.0f, 0.8f, 0.2f, 1.0f)
        title.setFontScale(1.4f)

        val step1 = Label("1. JOYSTICK (Bottom Left): Drag to walk forward down the corridor.", skin)
        val step2 = Label("2. TOUCH LOOK (Right Screen): Drag empty right area to look around.", skin)
        val step3 = Label("3. ZOMBIE ENCOUNTER: Approach zombies to trigger math terminal lock.", skin)
        val step4 = Label("4. INPUT ANSWER: Type digits using Numpad or keyboard and press OK.", skin)
        val step5 = Label("  * Correct Answer = Zombie disintegrates!\n  * Wrong Answer = Take 1 HP damage and zombie lunges!", skin)
        step5.setColor(1.0f, 0.4f, 0.4f, 1.0f)

        val buttonsTable = Table()
        buttonsTable.defaults().pad(6f)

        gotItBtn = TextButton("UNDERSTOOD - START SURVIVAL", skin, "green")
        gotItBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                dismiss()
            }
        })

        skipBtn = TextButton("SKIP TUTORIAL [X]", skin)
        skipBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                dismiss()
            }
        })

        buttonsTable.add(gotItBtn).size(300f, 48f)
        buttonsTable.add(skipBtn).size(180f, 48f)

        table.add(title).padBottom(15f).row()
        table.add(step1).left().padBottom(8f).row()
        table.add(step2).left().padBottom(8f).row()
        table.add(step3).left().padBottom(8f).row()
        table.add(step4).left().padBottom(8f).row()
        table.add(step5).left().padBottom(18f).row()
        table.add(buttonsTable).center()

        // Fallback tap handler on background table
        table.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                if (activeTimeSec >= 1.0f) {
                    dismiss()
                }
            }
        })
    }

    fun update(delta: Float) {
        activeTimeSec += delta
    }

    fun dismiss() {
        Gdx.app.log("TutorialOverlay", "Dismissing tutorial overlay")
        hide()
        onDismiss()
    }

    fun showInStage(stage: Stage) {
        table.setFillParent(false)
        table.setSize(680f, 380f)
        table.setPosition(
            (stage.width - table.width) / 2f,
            (stage.height - table.height) / 2f
        )
        stage.addActor(table)
    }

    fun hide() {
        table.remove()
    }
}
