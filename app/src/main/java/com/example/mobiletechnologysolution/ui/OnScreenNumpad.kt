package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Button
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener

/**
 * Numpad inside the encounter card, laid out for the right thumb:
 *
 *   7 8 9 [hapus]
 *   4 5 6 [ ± ]
 *   1 2 3 [JAWAB]
 *   [  0  ] [JAWAB]
 *
 * Keys are ~110 x 92 world units (≈ 59 x 49 dp on a 1080p 450 dpi phone). Keys react on touch-down
 * (scene2d shows the pressed style immediately); the action fires on release like before.
 * Physical/Bluetooth keyboards still work through [keyboardInputProcessor].
 */
class OnScreenNumpad(
    skin: Skin,
    val onDigitTyped: (Char) -> Unit,
    val onBackspace: () -> Unit,
    val onSubmit: () -> Unit,
    val onMinusToggled: () -> Unit
) {

    val table = Table()
    val keyboardInputProcessor = PhysicalKeyboardProcessor()

    // Kept for older layout code and tests; the card now sizes the keys to fit.
    val BTN_WIDTH = 110f
    val BTN_HEIGHT = 92f
    val GAP = 10f
    val PAD = 0f

    val totalWidth = (4 * BTN_WIDTH) + (3 * GAP)
    val totalHeight = (4 * BTN_HEIGHT) + (3 * GAP)

    init {
        val digits = Table()
        // minSize(0): keys take whatever height the card has left (never their skin min size)
        digits.defaults().space(GAP).grow().uniform().minSize(0f)
        for (row in listOf("789", "456", "123")) {
            for (c in row) digits.add(key(skin, c.toString()) { onDigitTyped(c) })
            digits.row()
        }
        digits.add(key(skin, "0") { onDigitTyped('0') }).colspan(3)

        // Right column laid out by hand so "Jawab" is exactly two key rows tall (Table has no rowspan).
        val sideKeys = mutableListOf<com.badlogic.gdx.scenes.scene2d.Actor>()
        val side = object : com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup() {
            override fun layout() {
                if (sideKeys.size < 3) return
                val k = (height - 3 * GAP) / 4f
                sideKeys[0].setBounds(0f, height - k, width, k)
                sideKeys[1].setBounds(0f, height - 2 * k - GAP, width, k)
                sideKeys[2].setBounds(0f, 0f, width, 2 * k + GAP)
            }
        }

        val back = Button(skin.get("key", TextButton.TextButtonStyle::class.java))
        back.add(Image(skin.getDrawable("bksp-icon"))).size(46f)
        back.addListener(click { onBackspace() })

        val minus = TextButton("±", skin, "key-fn")
        minus.addListener(click { onMinusToggled() })

        val go = Button(skin.get("key-go", TextButton.TextButtonStyle::class.java))
        go.add(Image(skin.getDrawable("check-ink"))).size(44f).row()
        go.add(Label("Jawab", skin, "button-small-ink"))
        go.addListener(click { onSubmit() })

        sideKeys.add(back); sideKeys.add(minus); sideKeys.add(go)
        side.addActor(back); side.addActor(minus); side.addActor(go)

        table.add(digits).grow().padRight(GAP).minSize(0f)
        table.add(side).width(BTN_WIDTH).growY().minHeight(0f)
    }

    private fun key(skin: Skin, label: String, onClick: () -> Unit): TextButton {
        val btn = TextButton(label, skin, "key")
        btn.addListener(click(onClick))
        return btn
    }

    private fun click(onClick: () -> Unit) = object : ClickListener() {
        override fun clicked(event: InputEvent?, x: Float, y: Float) {
            onClick()
        }
    }

    /**
     * InputAdapter handling hardware keyboard & Bluetooth controller numeric input.
     */
    inner class PhysicalKeyboardProcessor : InputAdapter() {
        override fun keyDown(keycode: Int): Boolean {
            when (keycode) {
                Input.Keys.NUM_0, Input.Keys.NUMPAD_0 -> onDigitTyped('0')
                Input.Keys.NUM_1, Input.Keys.NUMPAD_1 -> onDigitTyped('1')
                Input.Keys.NUM_2, Input.Keys.NUMPAD_2 -> onDigitTyped('2')
                Input.Keys.NUM_3, Input.Keys.NUMPAD_3 -> onDigitTyped('3')
                Input.Keys.NUM_4, Input.Keys.NUMPAD_4 -> onDigitTyped('4')
                Input.Keys.NUM_5, Input.Keys.NUMPAD_5 -> onDigitTyped('5')
                Input.Keys.NUM_6, Input.Keys.NUMPAD_6 -> onDigitTyped('6')
                Input.Keys.NUM_7, Input.Keys.NUMPAD_7 -> onDigitTyped('7')
                Input.Keys.NUM_8, Input.Keys.NUMPAD_8 -> onDigitTyped('8')
                Input.Keys.NUM_9, Input.Keys.NUMPAD_9 -> onDigitTyped('9')
                Input.Keys.MINUS, Input.Keys.NUMPAD_SUBTRACT -> onMinusToggled()
                Input.Keys.BACKSPACE -> onBackspace()
                Input.Keys.ENTER, Input.Keys.NUMPAD_ENTER -> onSubmit()
                else -> return false
            }
            return true
        }
    }
}
