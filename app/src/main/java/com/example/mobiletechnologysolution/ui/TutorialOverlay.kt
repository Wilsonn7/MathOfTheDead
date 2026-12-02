package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Stack
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener

/**
 * Level 1 briefing: three illustrated steps (walk, look, answer) and a single "Siap!" button.
 * Tapping anywhere after one second also closes it (kept from the old overlay).
 */
class TutorialOverlay(private val skin: Skin, val onDismiss: () -> Unit) {

    /** Full-screen root (scrim + card). */
    val table = Table()
    val gotItBtn: TextButton = TextButton("Siap!", skin, "primary")
    /** The old overlay had a second button doing the same thing; kept as an alias for touch routing. */
    val skipBtn: TextButton get() = gotItBtn

    private var activeTimeSec: Float = 0f

    init {
        table.setFillParent(true)
        // Tinted background = scrim (actor alpha would also fade the card)
        table.background = skin.newDrawable("white", Color(0.024f, 0.04f, 0.035f, 0.62f))
        table.touchable = Touchable.enabled

        val card = Table()
        card.background = skin.getDrawable("panel-bg")
        card.pad(32f, 40f, 32f, 40f)

        val head = Table()
        head.add(Label("CARA BERTAHAN", skin, "h2")).left().expandX()
        head.add(Label("LEVEL 1 · PERUMAHAN", skin, "label")).right()
        card.add(head).growX().padBottom(24f).row()

        val steps = Table()
        steps.defaults().space(20f).grow().uniform()
        steps.add(step("1 · Jalan", "Geser lingkaran di kiri bawah untuk berjalan.", joystickArt()))
        steps.add(step("2 · Lihat sekitar", "Geser layar bagian kanan untuk menengok.", lookArt()))
        steps.add(step("3 · Jawab soal", "Dekati zombie. Benar: zombie hancur. Salah: nyawa berkurang satu.", answerArt()))
        card.add(steps).growX().height(300f).row()

        gotItBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                dismiss()
            }
        })
        card.add(gotItBtn).right().width(340f).height(UiKit.TOUCH).padTop(24f)

        table.add(card).width(1180f)

        // Fallback: tap anywhere after 1 s
        table.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                if (activeTimeSec >= 1.0f) dismiss()
            }
        })
    }

    private fun step(title: String, text: String, art: Actor): Table {
        val t = Table()
        t.background = skin.getDrawable("chip-bg")
        t.pad(22f, 24f, 22f, 24f)
        t.top().left()
        t.add(art).size(120f, 110f).left().row()
        t.add(Label(title, skin, "h3")).left().padTop(12f).row()
        val body = Label(text, skin, "body-dim")
        body.setWrap(true)
        t.add(body).growX().left().padTop(6f)
        return t
    }

    private fun joystickArt(): Actor {
        val st = Stack()
        val ring = Image(skin.getDrawable("ring")); ring.color = Color(UiPalette.CHALK).also { it.a = 0.6f }
        val knob = Table(); val dot = Image(skin.getDrawable("dot")); dot.color = Color(UiPalette.CHALK)
        knob.add(dot).size(44f).padBottom(28f)
        st.add(ring); st.add(knob)
        return st
    }

    private fun lookArt(): Actor {
        val t = Table()
        val l = Image(skin.getDrawable("back-icon")); l.color = Color(UiPalette.KUNING)
        val r = Image(skin.getDrawable("next-icon")); r.color = Color(UiPalette.KUNING)
        val eye = Image(skin.getDrawable("dot")); eye.color = Color(UiPalette.CHALK)
        t.add(l).size(44f); t.add(eye).size(36f).pad(0f, 6f, 0f, 6f); t.add(r).size(44f)
        return t
    }

    private fun answerArt(): Actor {
        val t = Table()
        val skull = Image(skin.getDrawable("skull-icon")); skull.color = Color(UiPalette.CHALK)
        t.add(skull).size(64f).padRight(12f)
        t.add(Label("7+5", skin, "stat"))
        t.add(Label("=12", skin, "stat").also { it.color = Color(UiPalette.KUNING) })
        return t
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
        stage.addActor(table)
    }

    fun hide() {
        table.remove()
    }
}
