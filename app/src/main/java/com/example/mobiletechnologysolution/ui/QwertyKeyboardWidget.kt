package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener

/**
 * On-Screen Game-Styled Touch QWERTY Keyboard Widget.
 * Supports direct touch interaction on QWERTY keys + physical keyboard input fallback.
 */
class QwertyKeyboardWidget(
    skin: Skin,
    val onCharTyped: (Char) -> Unit,
    val onBackspace: () -> Unit,
    val onClear: () -> Unit,
    val onSubmit: () -> Unit
) {

    val table = Table()

    init {
        table.background = skin.getDrawable("panel-bg")
        table.pad(8f)

        val rowNum = listOf('1', '2', '3', '4', '5', '6', '7', '8', '9', '0')
        val row1 = listOf('Q', 'W', 'E', 'R', 'T', 'Y', 'U', 'I', 'O', 'P')
        val row2 = listOf('A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L')
        val row3 = listOf('Z', 'X', 'C', 'V', 'B', 'N', 'M')

        // 1. Number Row
        val tNum = Table()
        tNum.defaults().pad(2f).size(36f, 36f)
        for (c in rowNum) {
            val btn = TextButton(c.toString(), skin)
            btn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    onCharTyped(c)
                }
            })
            tNum.add(btn)
        }

        // 2. QWERTY Row 1
        val t1 = Table()
        t1.defaults().pad(2f).size(36f, 36f)
        for (c in row1) {
            val btn = TextButton(c.toString(), skin)
            btn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    onCharTyped(c)
                }
            })
            t1.add(btn)
        }

        // 3. QWERTY Row 2
        val t2 = Table()
        t2.defaults().pad(2f).size(36f, 36f)
        for (c in row2) {
            val btn = TextButton(c.toString(), skin)
            btn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    onCharTyped(c)
                }
            })
            t2.add(btn)
        }

        // 4. QWERTY Row 3 + Backspace
        val t3 = Table()
        t3.defaults().pad(2f).size(36f, 36f)
        for (c in row3) {
            val btn = TextButton(c.toString(), skin)
            btn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    onCharTyped(c)
                }
            })
            t3.add(btn)
        }
        val backBtn = TextButton("<-", skin)
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onBackspace()
            }
        })
        t3.add(backBtn).size(52f, 36f)

        // 5. Action Bar (Clear / Submit)
        val tAct = Table()
        tAct.defaults().pad(3f).height(38f)

        val clearBtn = TextButton("CLEAR", skin)
        clearBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onClear()
            }
        })

        val submitBtn = TextButton("SUBMIT", skin, "green")
        submitBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onSubmit()
            }
        })

        tAct.add(clearBtn).width(110f)
        tAct.add(submitBtn).width(140f)

        table.add(tNum).row()
        table.add(t1).row()
        table.add(t2).row()
        table.add(t3).row()
        table.add(tAct).padTop(4f).row()
    }
}
