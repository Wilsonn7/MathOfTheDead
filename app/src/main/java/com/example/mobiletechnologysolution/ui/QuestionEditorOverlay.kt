package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.math.MathEvaluator

/**
 * Question Expression Keypad Editor Overlay.
 * Evaluates answer live via MathEvaluator preview, rejecting fractions, non-perfect roots, or div-by-zero.
 * Clean non-recursive dismiss() prevents UI freezes on save/cancel.
 */
class QuestionEditorOverlay(
    val skin: Skin,
    val initialText: String = "",
    val onSave: (String, Int) -> Unit,
    val onCancel: () -> Unit
) {

    val modalOverlay = Table()
    val table = Table()

    private var currentExpr = initialText
    private var computedAnswer: Int? = null

    private val exprLabel: Label
    private val previewLabel: Label
    private val errorLabel: Label

    init {
        modalOverlay.setFillParent(true)
        modalOverlay.touchable = Touchable.enabled

        table.background = skin.getDrawable("panel-bg")
        table.pad(15f)
        table.defaults().pad(4f)

        val header = Label("QUESTION EDITOR", skin, "title")
        header.setFontScale(1.4f)
        header.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        exprLabel = Label("Expression: [ _ ]", skin)
        exprLabel.setFontScale(1.1f)

        previewLabel = Label("Answer Preview: ?", skin)
        previewLabel.setFontScale(1.1f)
        previewLabel.setColor(Color.GREEN)

        errorLabel = Label("", skin)
        errorLabel.setColor(Color.RED)

        // Expression Keypad
        val keys = listOf(
            listOf("7", "8", "9", "+", "("),
            listOf("4", "5", "6", "-", ")"),
            listOf("1", "2", "3", "*", "^"),
            listOf("0", "/", "sqrt", "<-", "CLR")
        )

        val keypadTable = Table()
        keypadTable.defaults().pad(2f).size(52f, 38f)

        for (row in keys) {
            for (k in row) {
                val btn = TextButton(k, skin)
                btn.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        when (k) {
                            "<-" -> {
                                if (currentExpr.isNotEmpty()) {
                                    currentExpr = currentExpr.substring(0, currentExpr.length - 1)
                                }
                            }
                            "CLR" -> currentExpr = ""
                            "sqrt" -> currentExpr += "sqrt("
                            else -> if (currentExpr.length < 32) currentExpr += k
                        }
                        updatePreview()
                    }
                })
                keypadTable.add(btn)
            }
            keypadTable.row()
        }

        val saveBtn = TextButton("SAVE QUESTION", skin, "green")
        saveBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                val ans = computedAnswer
                if (ans == null) {
                    errorLabel.setText("Ekspresi tidak valid!")
                    return
                }
                onSave(currentExpr, ans)
            }
        })

        val cancelBtn = TextButton("CANCEL", skin)
        cancelBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onCancel()
                dismiss()
            }
        })

        val actionTable = Table()
        actionTable.defaults().pad(4f).size(150f, 40f)
        actionTable.add(saveBtn)
        actionTable.add(cancelBtn)

        table.add(header).colspan(2).row()
        table.add(exprLabel).colspan(2).left().row()
        table.add(previewLabel).colspan(2).left().row()
        table.add(errorLabel).colspan(2).center().row()
        table.add(keypadTable).colspan(2).padTop(4f).row()
        table.add(actionTable).colspan(2).padTop(6f).row()

        modalOverlay.add(table).center()
        updatePreview()
    }

    fun setError(message: String) {
        errorLabel.setText(message)
    }

    private fun updatePreview() {
        if (currentExpr.isBlank()) {
            exprLabel.setText("Expression: [ _ ]")
            previewLabel.setText("Answer Preview: ?")
            errorLabel.setText("")
            computedAnswer = null
            return
        }

        exprLabel.setText("Expression: [ $currentExpr ]")

        val result = MathEvaluator.evaluate(currentExpr)
        if (result.isValid) {
            computedAnswer = result.value
            previewLabel.setText("Answer Preview: = ${result.value}")
            previewLabel.setColor(Color.GREEN)
            errorLabel.setText("")
        } else {
            computedAnswer = null
            previewLabel.setText("Answer Preview: INVALID")
            previewLabel.setColor(Color.RED)
            errorLabel.setText(result.errorMessage)
        }
    }

    fun showInStage(stage: Stage) {
        modalOverlay.isVisible = true
        if (!modalOverlay.hasParent()) {
            stage.addActor(modalOverlay)
        }
    }

    fun dismiss() {
        modalOverlay.isVisible = false
        modalOverlay.remove()
    }
}
