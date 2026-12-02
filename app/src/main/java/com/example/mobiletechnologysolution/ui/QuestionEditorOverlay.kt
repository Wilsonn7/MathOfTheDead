package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Button
import com.badlogic.gdx.scenes.scene2d.ui.Image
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
        modalOverlay.background = skin.newDrawable("white", Color(0.024f, 0.04f, 0.035f, 0.82f))

        table.background = skin.getDrawable("panel-bg")
        table.pad(30f, 36f, 30f, 36f)

        val header = Label(if (initialText.isBlank()) "SOAL BARU" else "UBAH SOAL", skin, "h2")

        exprLabel = Label("", skin, "question-56")
        exprLabel.setEllipsis(true)
        previewLabel = Label("", skin, "question-56")
        errorLabel = Label("", skin, "body")
        errorLabel.color = Color(UiPalette.SALAH)
        errorLabel.setWrap(true)

        // Left column: expression, answer preview, error, actions
        val left = Table()
        left.top().left()
        left.add(header).left().padBottom(14f).row()
        left.add(Label("SOAL", skin, "label")).left().padBottom(6f).row()
        val exprBox = Table()
        exprBox.background = skin.getDrawable("field-focus")
        exprBox.pad(0f, 22f, 0f, 22f)
        exprBox.add(exprLabel).growX().minWidth(0f)
        left.add(exprBox).growX().height(110f).padBottom(14f).row()
        val ansRow = Table()
        ansRow.add(Label("JAWABAN", skin, "label")).left().padRight(16f)
        ansRow.add(previewLabel).left().expandX()
        left.add(ansRow).growX().padBottom(6f).row()
        left.add(errorLabel).growX().left().expandY().top().row()

        val saveBtn = TextButton("Simpan soal", skin, "primary")
        saveBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                val ans = computedAnswer
                if (ans == null) {
                    errorLabel.setText("Soal belum valid.")
                    return
                }
                onSave(currentExpr, ans)
            }
        })
        val cancelBtn = TextButton("Batal", skin, "secondary")
        cancelBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onCancel()
                dismiss()
            }
        })
        val actions = Table()
        actions.add(cancelBtn).growX().height(92f).padRight(14f).uniformX()
        actions.add(saveBtn).growX().height(92f).uniformX()
        left.add(actions).growX()

        // Right column: expression keypad (5 x 4, 92-unit keys)
        val keys = listOf(
            listOf("7", "8", "9", "+", "("),
            listOf("4", "5", "6", "-", ")"),
            listOf("1", "2", "3", "*", "^"),
            listOf("0", "/", "sqrt", "<-", "CLR")
        )
        val keypadTable = Table()
        keypadTable.defaults().space(10f).size(100f, 92f)
        for (row in keys) {
            for (k in row) {
                val isOp = k in listOf("+", "-", "*", "/", "^", "(", ")", "sqrt")
                val btn: Button = when (k) {
                    "<-" -> Button(skin.get("key-fn", TextButton.TextButtonStyle::class.java)).also { it.add(Image(skin.getDrawable("bksp-icon"))).size(44f) }
                    "CLR" -> TextButton("C", skin, "key-fn")
                    else -> TextButton(pretty(k), skin, if (isOp) "key-op" else "key")
                }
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

        table.add(left).width(560f).growY().padRight(32f)
        table.add(keypadTable).top()

        modalOverlay.add(table).center()
        updatePreview()
    }

    private fun pretty(k: String): String = when (k) {
        "*" -> "×"
        "/" -> "÷"
        "-" -> "−"
        "sqrt" -> "√"
        else -> k
    }

    private fun prettyExpr(e: String): String =
        e.replace("sqrt(", "√(").replace("*", " × ").replace("/", " ÷ ").replace("+", " + ").replace("-", " − ").replace("  ", " ").trim()

    fun setError(message: String) {
        errorLabel.setText(message)
    }

    private fun updatePreview() {
        if (currentExpr.isBlank()) {
            exprLabel.setText("")
            previewLabel.setText("?")
            previewLabel.color = Color(UiPalette.CHALK_3)
            errorLabel.setText("")
            computedAnswer = null
            return
        }

        exprLabel.setText(prettyExpr(currentExpr))

        val result = MathEvaluator.evaluate(currentExpr)
        if (result.isValid) {
            computedAnswer = result.value
            previewLabel.setText("= ${result.value}")
            previewLabel.color = Color(UiPalette.BENAR)
            errorLabel.setText("")
        } else {
            computedAnswer = null
            previewLabel.setText("belum valid")
            previewLabel.color = Color(UiPalette.SALAH)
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
