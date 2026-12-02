package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Button
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.Drawable

/**
 * Small building blocks shared by the redesigned screens ("Papan Tulis Darurat").
 * Sizes are world units of ExtendViewport(1280, 720); touch targets are at least 92 units (≈ 49 dp).
 */
object UiKit {

    const val TOUCH = 96f
    const val MARGIN = 24f

    fun onClick(actor: Actor, action: () -> Unit): Actor {
        actor.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                action()
            }
        })
        return actor
    }

    /** Text button in one of the skin styles ("primary", "secondary", "ghost", ...). */
    fun button(skin: Skin, text: String, style: String = "secondary", action: (() -> Unit)? = null): TextButton {
        val b = TextButton(text, skin, style)
        b.label.setWrap(false)
        if (action != null) onClick(b, action)
        return b
    }

    /** Button with an icon on the left of its label. */
    fun iconTextButton(skin: Skin, icon: String, text: String, style: String = "secondary", iconSize: Float = 36f, action: (() -> Unit)? = null): Button {
        val ts = skin.get(style, TextButton.TextButtonStyle::class.java)
        val b = Button(ts)
        val img = Image(skin.getDrawable(icon))
        img.color = Color(ts.fontColor)
        b.add(img).size(iconSize).padRight(14f)
        b.add(Label(text, Label.LabelStyle(ts.font, Color(ts.fontColor))))
        b.pad(0f, 32f, 0f, 36f)
        if (action != null) onClick(b, action)
        return b
    }

    /** Round-ish square icon button (back, settings ...). */
    fun iconButton(skin: Skin, icon: String, style: String = "secondary", iconSize: Float = 40f, action: (() -> Unit)? = null): Button {
        val ts = skin.get(style, TextButton.TextButtonStyle::class.java)
        val b = Button(ts)
        val img = Image(skin.getDrawable(icon))
        img.color = Color(ts.fontColor)
        b.add(img).size(iconSize)
        if (action != null) onClick(b, action)
        return b
    }

    /** "‹ Kembali" style back button; uses the chevron icon from the skin. */
    fun backButton(skin: Skin, action: () -> Unit): Button = iconButton(skin, "back-icon", "secondary", 40f, action)

    /** Screen top bar: back button, Bungee title, optional right-side actor. */
    fun topBar(skin: Skin, title: String, onBack: (() -> Unit)?, right: Actor? = null): Table {
        val bar = Table()
        if (onBack != null) bar.add(backButton(skin, onBack)).size(TOUCH).padRight(24f)
        bar.add(Label(title, skin, "h2")).left()
        bar.add().expandX()
        if (right != null) bar.add(right).right()
        return bar
    }

    /** Full-screen dimming layer that also swallows touches behind dialogs. */
    fun scrim(skin: Skin, alpha: Float = 0.68f, tint: Color? = null): Image {
        val img = Image(skin.getDrawable("white"))
        img.color = Color(tint ?: Color(0.024f, 0.04f, 0.035f, 1f)).also { it.a = alpha }
        img.setFillParent(true)
        img.touchable = Touchable.enabled
        return img
    }

    /** Slate panel table with standard padding. */
    fun panel(skin: Skin, padV: Float = 32f, padH: Float = 40f, dark: Boolean = false): Table {
        val t = Table()
        t.background = skin.getDrawable(if (dark) "dark-bg" else "panel-bg")
        t.pad(padV, padH, padV, padH)
        return t
    }

    /** Pill-shaped chip (status, counters). */
    fun chip(skin: Skin, actor: Actor): Table {
        val t = Table()
        t.background = skin.getDrawable("chip-bg")
        t.pad(0f, 22f, 0f, 22f)
        t.add(actor)
        return t
    }

    /** Uppercase small label used above groups ("SUARA", "KONTROL"). */
    fun sectionLabel(skin: Skin, text: String): Label = Label(text.uppercase(), skin, "label")

    fun drawable(skin: Skin, name: String): Drawable = skin.getDrawable(name)
}
