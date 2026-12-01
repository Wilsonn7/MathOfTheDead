package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener

/**
 * On-screen touch keypad and physical keyboard input listener using 100% Pure ASCII characters.
 * Computes exact panel dimensions from internal button grid to prevent button or text overflow.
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

    // Exact grid dimensions
    val BTN_WIDTH = 68f
    val BTN_HEIGHT = 44f
    val GAP = 4f
    val PAD = 10f

    val totalWidth = (3 * BTN_WIDTH) + (2 * GAP) + (2 * PAD) // 232f
    val totalHeight = (5 * BTN_HEIGHT) + (4 * GAP) + (2 * PAD) // 256f

    init {
        table.background = skin.getDrawable("panel-bg")
        table.pad(PAD)
        table.defaults().space(GAP).size(BTN_WIDTH, BTN_HEIGHT)

        // Row 1: 7 8 9
        addButton(skin, "7") { onDigitTyped('7') }
        addButton(skin, "8") { onDigitTyped('8') }
        addButton(skin, "9") { onDigitTyped('9') }
        table.row()

        // Row 2: 4 5 6
        addButton(skin, "4") { onDigitTyped('4') }
        addButton(skin, "5") { onDigitTyped('5') }
        addButton(skin, "6") { onDigitTyped('6') }
        table.row()

        // Row 3: 1 2 3
        addButton(skin, "1") { onDigitTyped('1') }
        addButton(skin, "2") { onDigitTyped('2') }
        addButton(skin, "3") { onDigitTyped('3') }
        table.row()

        // Row 4: - 0 DEL
        val minusBtn = TextButton("-", skin)
        minusBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onMinusToggled()
            }
        })
        table.add(minusBtn)

        addButton(skin, "0") { onDigitTyped('0') }

        val backBtn = TextButton("DEL", skin)
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onBackspace()
            }
        })
        table.add(backBtn)
        table.row()

        // Row 5: OK (Full-width 3-column span green button)
        val submitBtn = TextButton("OK", skin, "green")
        submitBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onSubmit()
            }
        })
        table.add(submitBtn).colspan(3).fillX().height(BTN_HEIGHT)
    }

    private fun addButton(skin: Skin, label: String, onClick: () -> Unit) {
        val btn = TextButton(label, skin)
        btn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onClick()
            }
        })
        table.add(btn)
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
