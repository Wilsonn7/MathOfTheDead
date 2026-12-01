package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.data.AdminConfig

/**
 * Sci-Fi / Arcade Math Terminal Overlay Panel using 100% Pure ASCII characters.
 * Displays title header, formatted question expression, typed answer box [ _ ],
 * flash feedback messages, and admin controls inside a single unified panel box with generous top/bottom padding.
 * Stylized dynamically using the active level's UITheme.
 */
class MathTerminalPanel(
    skin: Skin,
    var onSubmitCallback: (() -> Unit)? = null,
    var onSkipCallback: (() -> Unit)? = null
) {

    val table = Table()

    private val titleLabel = Label("TERMINAL LOCK: ANSWER TO DISINTEGRATE", skin)
    private val questionLabel = Label("?", skin, "title")
    private val hintLabel = Label("", skin)
    private val answerBoxLabel = Label("[ _ ]", skin, "title")
    private val statusLabel = Label("", skin)

    private val autoSolveBtn: TextButton
    private val skipBtn: TextButton

    private var currentCorrectAnswer: Int = 0
    private var currentTheme: UITheme? = null

    var currentTypedString: String = ""
        private set

    init {
        table.background = skin.getDrawable("panel-bg")
        table.pad(16f, 15f, 16f, 15f)

        titleLabel.setFontScale(0.75f)
        titleLabel.setColor(0.8f, 0.8f, 0.9f, 1f)

        questionLabel.setFontScale(1.35f)
        questionLabel.setColor(1f, 0.9f, 0.3f, 1f)

        hintLabel.setFontScale(0.8f)
        hintLabel.setColor(Color(0.2f, 0.85f, 0.35f, 1f))

        answerBoxLabel.setFontScale(1.5f)
        answerBoxLabel.setColor(0.3f, 1f, 0.4f, 1f)

        statusLabel.setFontScale(0.90f)

        // Admin In-Game Auto Solve Button
        autoSolveBtn = TextButton("AUTO SOLVE", skin, "green")
        autoSolveBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                currentTypedString = currentCorrectAnswer.toString()
                updateAnswerBox()
                onSubmitCallback?.invoke()
            }
        })

        // Admin In-Game Skip Zombie Button
        skipBtn = TextButton("SKIP ZOMBIE", skin)
        skipBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onSkipCallback?.invoke()
            }
        })

        // Tap answer box to submit
        answerBoxLabel.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onSubmitCallback?.invoke()
            }
        })

        val adminRowTable = Table()
        adminRowTable.defaults().pad(2f).size(110f, 28f)
        adminRowTable.add(autoSolveBtn)
        adminRowTable.add(skipBtn)

        table.add(titleLabel).center().padTop(6f).padBottom(6f).row()
        table.add(questionLabel).center().padTop(4f).padBottom(6f).row()
        table.add(hintLabel).center().padBottom(4f).row()
        table.add(answerBoxLabel).center().padTop(2f).padBottom(6f).row()
        table.add(adminRowTable).center().padBottom(4f).row()
        table.add(statusLabel).center().padBottom(4f).row()
    }

    fun applyTheme(theme: UITheme) {
        currentTheme = theme
        titleLabel.setColor(theme.primaryAccent)
        questionLabel.setColor(theme.primaryAccent)
        hintLabel.setColor(theme.successColor)
        updateAnswerBox()
    }

    fun setQuestion(displayMathString: String, correctAnswer: Int) {
        currentCorrectAnswer = correctAnswer
        questionLabel.setText(displayMathString)

        if (AdminConfig.showAnswerHint) {
            hintLabel.setText("HINT: Answer = $correctAnswer")
            hintLabel.isVisible = true
        } else {
            hintLabel.setText("")
            hintLabel.isVisible = false
        }

        autoSolveBtn.isVisible = AdminConfig.autoSolve
        skipBtn.isVisible = AdminConfig.skipZombie

        clearAnswer()
    }

    fun appendDigit(digit: Char) {
        if (currentTypedString.length < 8) {
            currentTypedString += digit
            updateAnswerBox()
        }
    }

    fun toggleMinus() {
        if (currentTypedString.startsWith("-")) {
            currentTypedString = currentTypedString.substring(1)
        } else {
            currentTypedString = "-$currentTypedString"
        }
        updateAnswerBox()
    }

    fun backspace() {
        if (currentTypedString.isNotEmpty()) {
            currentTypedString = currentTypedString.substring(0, currentTypedString.length - 1)
            updateAnswerBox()
        }
    }

    fun clearAnswer() {
        currentTypedString = ""
        statusLabel.setText("")
        updateAnswerBox()
    }

    private fun updateAnswerBox() {
        val activeCol = currentTheme?.primaryAccent ?: Color(0.2f, 1.0f, 0.4f, 1f)
        if (currentTypedString.isEmpty()) {
            answerBoxLabel.setText("[ _ ]")
            answerBoxLabel.setColor(0.6f, 0.8f, 0.6f, 1f)
        } else {
            answerBoxLabel.setText("[ $currentTypedString ]")
            answerBoxLabel.setColor(activeCol)
        }
    }

    fun flashCorrectFeedback() {
        val succCol = currentTheme?.successColor ?: Color(0.2f, 1.0f, 0.3f, 1f)
        statusLabel.setText("CORRECT! DISINTEGRATING ZOMBIE...")
        statusLabel.setColor(succCol)
        answerBoxLabel.setColor(succCol)
    }

    fun flashWrongFeedback() {
        val dangerCol = currentTheme?.dangerHpColor ?: Color(1.0f, 0.2f, 0.2f, 1f)
        statusLabel.setText("WRONG ANSWER! HP DAMAGE INFLICTED!")
        statusLabel.setColor(dangerCol)
        answerBoxLabel.setColor(dangerCol)
    }
}
