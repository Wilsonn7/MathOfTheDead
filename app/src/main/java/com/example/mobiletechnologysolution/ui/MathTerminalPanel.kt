package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.math.Interpolation
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Stack
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.example.mobiletechnologysolution.data.AdminConfig

/**
 * Encounter card ("kartu papan"): one slate card docked on the right, in the right-thumb zone.
 * Header (zombie n of m + topic), the question with the answer typed right after "=", then the numpad
 * (attached via [attachNumpad]). Correct = chalk tick, wrong = red strike + shake.
 *
 * [table] is the root positioned by GameScreen; the visible card slides inside it so per-frame layout
 * does not fight the enter/exit animations.
 */
class MathTerminalPanel(
    private val skin: Skin,
    var onSubmitCallback: (() -> Unit)? = null,
    var onSkipCallback: (() -> Unit)? = null
) {

    val table: Group = object : Group() {
        override fun sizeChanged() {
            card.setSize(width, height)
            if (!animating) card.setPosition(0f, 0f)
        }
    }

    private val card = Table()
    private var animating = false

    private val whoLabel = Label("ZOMBIE", skin, "label")
    private val whoRow = Table()
    private val topicLabel = Label("", skin, "label")
    private val topicPill = Table()
    private val messageLabel = Label("", skin, "ok")
    private val questionLabel = Label("?", skin, "question")
    private val answerLabel = Label("", skin, "answer")
    private val underline = Image(skin.getDrawable("white"))
    private val caret = Image(skin.getDrawable("white"))
    private val tick = Image(skin.getDrawable("check-icon"))
    private val strike = Image(skin.getDrawable("white"))
    private val hintLabel = Label("", skin, "caption")

    private val autoSolveBtn = TextButton("AUTO", skin, "secondary-small")
    private val skipBtn = TextButton("SKIP", skin, "secondary-small")

    private var numpadTable: Table? = null
    private var headerNormal: Table? = null
    private var headerMessage: Table? = null
    private var currentCorrectAnswer: Int = 0
    private var currentTheme: UITheme? = null
    private var zombieIndex = 1
    private var zombieTotal = 1

    var currentTypedString: String = ""
        private set

    companion object {
        const val CARD_WIDTH = 520f
        const val SLOT_MIN_WIDTH = 150f
        private const val INNER_PAD_X = 24f
        private val QUESTION_STYLES = listOf("question", "question-64", "question-56", "question-48")
    }

    init {
        card.background = skin.getDrawable("panel-bg")
        card.pad(20f, INNER_PAD_X, 24f, INNER_PAD_X)
        card.touchable = Touchable.enabled
        table.addActor(card)

        topicPill.background = skin.getDrawable("pill")
        topicPill.pad(2f, 16f, 2f, 16f)
        topicLabel.setEllipsis(true)
        topicPill.add(topicLabel).minWidth(0f).maxWidth(220f)

        underline.color = Color(UiPalette.KUNING)
        caret.color = Color(UiPalette.KUNING)
        caret.addAction(Actions.forever(Actions.sequence(Actions.alpha(1f), Actions.delay(0.5f), Actions.alpha(0f), Actions.delay(0.5f))))
        strike.color = Color(UiPalette.SALAH)
        tick.isVisible = false
        strike.isVisible = false
        hintLabel.color = UiPalette.BENAR

        autoSolveBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                currentTypedString = currentCorrectAnswer.toString()
                updateAnswerBox()
                onSubmitCallback?.invoke()
            }
        })
        skipBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onSkipCallback?.invoke()
            }
        })
        // Tapping the answer slot also submits (kept from the old panel)
        answerLabel.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onSubmitCallback?.invoke()
            }
        })

        rebuild()
    }

    /** Puts the numpad inside the card, under the question. */
    fun attachNumpad(numpad: Table) {
        numpadTable = numpad
        numpad.background = null
        rebuild()
    }

    private fun rebuild() {
        card.clearChildren()

        // Header: normal row (zombie n of m + topic) or, during feedback, the message across the full width
        val normalRow = Table()
        whoRow.clearChildren()
        val skull = Image(skin.getDrawable("skull-icon"))
        skull.color = Color(UiPalette.CHALK_2)
        whoRow.add(skull).size(28f).padRight(10f)
        whoRow.add(whoLabel)
        normalRow.add(whoRow).left().expandX().minWidth(0f)
        normalRow.add(topicPill).right().maxWidth(250f).minWidth(0f)
        headerNormal = normalRow
        val msgRow = Table()
        msgRow.add(messageLabel).left().expandX()
        msgRow.isVisible = false
        headerMessage = msgRow
        val header = Stack()
        header.add(normalRow)
        header.add(msgRow)
        card.add(header).growX().height(40f).row()

        val adminOn = AdminConfig.autoSolve || AdminConfig.skipZombie || AdminConfig.showAnswerHint
        if (adminOn) {
            val admin = Table()
            admin.defaults().padRight(8f).height(56f)
            if (AdminConfig.showAnswerHint) admin.add(hintLabel).padRight(16f)
            if (AdminConfig.autoSolve) admin.add(autoSolveBtn).width(120f)
            if (AdminConfig.skipZombie) admin.add(skipBtn).width(120f)
            card.add(admin).left().padTop(6f).row()
        }

        val slot = Stack()
        val slotLayer = Table()
        slotLayer.add(answerLabel).center()
        slotLayer.add(caret).size(6f, 60f).padLeft(4f)
        slot.add(slotLayer)
        val lineLayer = Table()
        lineLayer.add(underline).growX().height(7f).expandY().bottom().padBottom(4f)
        slot.add(lineLayer)
        val strikeLayer = Table()
        strikeLayer.add(strike).growX().height(8f)
        slot.add(strikeLayer)
        val tickLayer = Table()
        tickLayer.add(tick).size(110f)
        slot.add(tickLayer)

        val eq = Table()
        eq.add(questionLabel).padRight(14f)
        eq.add(slot).minWidth(SLOT_MIN_WIDTH).height(92f)
        card.add(eq).height(100f).padTop(10f).padBottom(14f).row()

        numpadTable?.let { card.add(it).grow().minSize(0f) }
    }

    fun applyTheme(theme: UITheme) {
        currentTheme = theme
        updateAnswerBox()
    }

    /** Sets the question. [index] / [total] and [topic] only feed the header. */
    fun setQuestion(displayMathString: String, correctAnswer: Int, index: Int = zombieIndex, total: Int = zombieTotal, topic: String = topicLabel.text.toString()) {
        currentCorrectAnswer = correctAnswer
        zombieIndex = index
        zombieTotal = total
        questionLabel.setText("$displayMathString =")
        whoLabel.setText("ZOMBIE $index DARI $total")
        topicLabel.setText(topic)
        topicPill.isVisible = topic.isNotBlank()
        hintLabel.setText(if (AdminConfig.showAnswerHint) "Jawaban: $correctAnswer" else "")
        fitQuestion()
        rebuild()
        clearAnswer()
    }

    /** Picks the largest question style that fits next to the answer slot (76 -> 48 units). */
    private fun fitQuestion() {
        val available = CARD_WIDTH - INNER_PAD_X * 2 - SLOT_MIN_WIDTH - 14f
        val layout = GlyphLayout()
        var chosen = QUESTION_STYLES.last()
        for (name in QUESTION_STYLES) {
            val style = skin.get(name, Label.LabelStyle::class.java)
            layout.setText(style.font, questionLabel.text)
            if (layout.width <= available) { chosen = name; break }
        }
        val style = skin.get(chosen, Label.LabelStyle::class.java)
        questionLabel.style = style
        answerLabel.style = Label.LabelStyle(style.font, Color(UiPalette.KUNING))
    }

    fun appendDigit(digit: Char) {
        if (currentTypedString.replace("-", "").length < 8) {
            currentTypedString += digit
            updateAnswerBox()
        }
    }

    fun toggleMinus() {
        currentTypedString = if (currentTypedString.startsWith("-")) currentTypedString.substring(1) else "-$currentTypedString"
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
        messageLabel.setText("")
        headerNormal?.isVisible = true
        headerMessage?.isVisible = false
        tick.isVisible = false
        tick.clearActions()
        strike.isVisible = false
        strike.clearActions()
        underline.color = Color(UiPalette.KUNING)
        caret.isVisible = true
        updateAnswerBox()
    }

    private fun updateAnswerBox() {
        answerLabel.setText(currentTypedString.replace("-", "−"))
        answerLabel.color = Color(UiPalette.KUNING)
    }

    fun flashCorrectFeedback() {
        answerLabel.color = Color(UiPalette.BENAR)
        underline.color = Color(UiPalette.BENAR)
        caret.isVisible = false
        headerNormal?.isVisible = false
        headerMessage?.isVisible = true
        messageLabel.style = skin.get("ok", Label.LabelStyle::class.java)
        messageLabel.setText("Tepat! Zombie hancur")
        tick.isVisible = true
        tick.clearActions()
        tick.setOrigin(Align.center)
        tick.color.a = 0f
        tick.setScale(0.6f)
        tick.addAction(Actions.parallel(Actions.fadeIn(0.18f), Actions.scaleTo(1f, 1f, 0.3f, Interpolation.swingOut)))
    }

    fun flashWrongFeedback() {
        answerLabel.color = Color(UiPalette.SALAH)
        underline.color = Color(UiPalette.SALAH)
        caret.isVisible = false
        headerNormal?.isVisible = false
        headerMessage?.isVisible = true
        messageLabel.style = skin.get("no", Label.LabelStyle::class.java)
        messageLabel.setText("Belum tepat, coba lagi")
        strike.isVisible = true
        strike.clearActions()
        strike.setOrigin(Align.left)
        strike.rotation = -8f
        strike.setScale(0f, 1f)
        strike.addAction(Actions.scaleTo(1f, 1f, 0.22f, Interpolation.pow2Out))
        shake()
    }

    /** Slides the card in from the right (same path it leaves by). */
    fun playEnter() {
        animating = true
        card.clearActions()
        card.setPosition(table.width + 40f, 0f)
        card.addAction(Actions.sequence(
            Actions.moveTo(0f, 0f, 0.42f, Interpolation.exp5Out),
            Actions.run { animating = false }
        ))
    }

    /** Slides the card out to the right, then runs [onDone]. */
    fun playExit(onDone: () -> Unit) {
        animating = true
        card.clearActions()
        card.addAction(Actions.sequence(
            Actions.moveTo(table.width + 40f, 0f, 0.32f, Interpolation.pow3In),
            Actions.run { animating = false; card.setPosition(0f, 0f); onDone() }
        ))
    }

    private fun shake() {
        if (animating) return
        animating = true
        card.clearActions()
        card.setPosition(0f, 0f)
        card.addAction(Actions.sequence(
            Actions.moveTo(-22f, 0f, 0.06f),
            Actions.moveTo(18f, 0f, 0.07f),
            Actions.moveTo(-12f, 0f, 0.07f),
            Actions.moveTo(7f, 0f, 0.07f),
            Actions.moveTo(-3f, 0f, 0.07f),
            Actions.moveTo(0f, 0f, 0.08f, Interpolation.pow2Out),
            Actions.run { animating = false }
        ))
    }

    /** True if [actor] is the card or inside it (used by GameScreen touch routing). */
    fun contains(actor: Actor?): Boolean {
        var a = actor
        while (a != null) {
            if (a === table) return true
            a = a.parent
        }
        return false
    }
}
