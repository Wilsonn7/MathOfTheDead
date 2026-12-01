package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Slider
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.ui.TextField
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Disposable
import com.example.mobiletechnologysolution.utils.BootLog

/**
 * Procedural UI Style Factory with 100% Exception-Free Safe Resource Lookup Helpers.
 * All drawables and styles are registered explicitly.
 */
class UIStyleFactory : Disposable {

    val skin: Skin = Skin()
    val defaultFont: BitmapFont = BitmapFont()
    val titleFont: BitmapFont = BitmapFont()

    private val createdTextures = mutableListOf<Texture>()
    private val fallbackDrawable: Drawable

    init {
        defaultFont.data.setScale(1.2f)
        titleFont.data.setScale(2.0f)

        skin.add("default-font", defaultFont, BitmapFont::class.java)
        skin.add("title-font", titleFont, BitmapFont::class.java)

        // 1. Create solid color & bordered drawables
        val darkBg = createSolidDrawable(Color(0.08f, 0.08f, 0.12f, 0.85f))
        val panelBg = createBorderedDrawable(
            Color(0.10f, 0.10f, 0.16f, 0.85f),
            Color(0.8f, 0.2f, 0.2f, 1.0f),
            2
        )
        val buttonUp = createBorderedDrawable(
            Color(0.20f, 0.20f, 0.28f, 0.95f),
            Color(0.7f, 0.2f, 0.2f, 1.0f),
            2
        )
        val buttonDown = createBorderedDrawable(
            Color(0.40f, 0.10f, 0.10f, 0.95f),
            Color(1.0f, 0.3f, 0.3f, 1.0f),
            3
        )
        val buttonGreen = createBorderedDrawable(
            Color(0.10f, 0.35f, 0.15f, 0.95f),
            Color(0.2f, 0.9f, 0.3f, 1.0f),
            2
        )

        // 2. Procedural Medical Cross Icon (Red & White)
        val medicalCrossDrawable = createMedicalCrossDrawable()
        skin.add("medical-cross", medicalCrossDrawable, Drawable::class.java)

        // 3. Procedural Skull Icon (Toxic Green)
        val skullDrawable = createSkullDrawable()
        skin.add("skull-icon", skullDrawable, Drawable::class.java)

        // 4. Procedural Circular Pause Button Drawables
        val pauseUp = createPauseIconDrawable(Color(0.15f, 0.15f, 0.22f, 0.75f), Color(0.8f, 0.2f, 0.2f, 0.9f))
        val pauseDown = createPauseIconDrawable(Color(0.40f, 0.10f, 0.10f, 0.95f), Color(1.0f, 0.4f, 0.4f, 1.0f))
        skin.add("pause-up", pauseUp, Drawable::class.java)
        skin.add("pause-down", pauseDown, Drawable::class.java)

        fallbackDrawable = createSolidDrawable(Color(0.3f, 0.3f, 0.3f, 0.9f))

        skin.add("dark-bg", darkBg, Drawable::class.java)
        skin.add("panel-bg", panelBg, Drawable::class.java)
        skin.add("fallback", fallbackDrawable, Drawable::class.java)

        skin.add("dark-bg", darkBg, TextureRegionDrawable::class.java)
        skin.add("panel-bg", panelBg, TextureRegionDrawable::class.java)

        // TextButton Styles
        val buttonStyle = TextButton.TextButtonStyle().apply {
            font = defaultFont
            fontColor = Color.WHITE
            downFontColor = Color.YELLOW
            up = buttonUp
            down = buttonDown
        }
        skin.add("default", buttonStyle, TextButton.TextButtonStyle::class.java)

        val greenButtonStyle = TextButton.TextButtonStyle().apply {
            font = defaultFont
            fontColor = Color.WHITE
            downFontColor = Color.YELLOW
            up = buttonGreen
            down = buttonDown
        }
        skin.add("green", greenButtonStyle, TextButton.TextButtonStyle::class.java)

        val pauseButtonStyle = TextButton.TextButtonStyle().apply {
            font = defaultFont
            fontColor = Color.CLEAR
            up = pauseUp
            down = pauseDown
        }
        skin.add("pause-btn", pauseButtonStyle, TextButton.TextButtonStyle::class.java)

        // Label Styles
        val labelStyle = Label.LabelStyle().apply {
            font = defaultFont
            fontColor = Color.WHITE
        }
        skin.add("default", labelStyle, Label.LabelStyle::class.java)

        val titleLabelStyle = Label.LabelStyle().apply {
            font = titleFont
            fontColor = Color(1.0f, 0.25f, 0.25f, 1.0f)
        }
        skin.add("title", titleLabelStyle, Label.LabelStyle::class.java)

        // Slider Styles
        val sliderBackground = createSolidDrawable(Color(0.2f, 0.2f, 0.25f, 1f), 200, 12)
        val sliderKnob = createSolidDrawable(Color(0.9f, 0.2f, 0.2f, 1f), 24, 28)

        val sliderStyle = Slider.SliderStyle().apply {
            background = sliderBackground
            knob = sliderKnob
        }
        skin.add("default-horizontal", sliderStyle, Slider.SliderStyle::class.java)
        skin.add("default", sliderStyle, Slider.SliderStyle::class.java)

        // ScrollPane Style
        val scrollPaneStyle = ScrollPane.ScrollPaneStyle()
        skin.add("default", scrollPaneStyle, ScrollPane.ScrollPaneStyle::class.java)

        // CheckBox Styles
        val checkBoxStyle = CheckBox.CheckBoxStyle().apply {
            font = defaultFont
            fontColor = Color.WHITE
            checkboxOn = buttonGreen
            checkboxOff = buttonUp
        }
        skin.add("default", checkBoxStyle, CheckBox.CheckBoxStyle::class.java)

        // Custom High-Contrast Red Box / Green Checkmark Style for Custom Levels
        val checkStyle = CheckBox.CheckBoxStyle().apply {
            font = defaultFont
            fontColor = Color.WHITE
            checkboxOff = createEmptyBoxDrawable()
            checkboxOn = createCheckmarkDrawable()
        }
        skin.add("check", checkStyle, CheckBox.CheckBoxStyle::class.java)

        // TextField Styles
        val textCursor = createSolidDrawable(Color.YELLOW, 2, 24)
        val textSelection = createSolidDrawable(Color(0.2f, 0.4f, 0.8f, 0.6f), 16, 24)

        val textFieldStyle = TextField.TextFieldStyle().apply {
            font = defaultFont
            fontColor = Color.WHITE
            focusedFontColor = Color.YELLOW
            background = buttonUp
            focusedBackground = buttonDown
            cursor = textCursor
            selection = textSelection
        }
        skin.add("default", textFieldStyle, TextField.TextFieldStyle::class.java)
    }

    private fun createEmptyBoxDrawable(): TextureRegionDrawable {
        val size = 40
        val borderWidth = 3
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color(0.8f, 0.2f, 0.2f, 1.0f)) // Red border
        pixmap.fill()
        pixmap.setColor(Color(0.10f, 0.10f, 0.16f, 0.95f)) // Dark background
        pixmap.fillRectangle(
            borderWidth,
            borderWidth,
            size - borderWidth * 2,
            size - borderWidth * 2
        )
        val texture = Texture(pixmap)
        pixmap.dispose()
        createdTextures.add(texture)
        return TextureRegionDrawable(TextureRegion(texture))
    }

    private fun createCheckmarkDrawable(): TextureRegionDrawable {
        val size = 40
        val borderWidth = 3
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color(0.8f, 0.2f, 0.2f, 1.0f)) // Red border
        pixmap.fill()
        pixmap.setColor(Color(0.10f, 0.10f, 0.16f, 0.95f)) // Dark background
        pixmap.fillRectangle(
            borderWidth,
            borderWidth,
            size - borderWidth * 2,
            size - borderWidth * 2
        )

        // Thick Green Checkmark
        pixmap.setColor(Color(0.2f, 0.95f, 0.35f, 1.0f))
        for (t in -2..2) {
            pixmap.drawLine(8 + t, 20, 16 + t, 28)
            pixmap.drawLine(8, 20 + t, 16, 28 + t)
            pixmap.drawLine(16 + t, 28, 32 + t, 10)
            pixmap.drawLine(16, 28 + t, 32, 10 + t)
        }

        val texture = Texture(pixmap)
        pixmap.dispose()
        createdTextures.add(texture)
        return TextureRegionDrawable(TextureRegion(texture))
    }

    private fun createMedicalCrossDrawable(): TextureRegionDrawable {
        val size = 32
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.CLEAR)
        pixmap.fill()

        // Red Circle Background
        pixmap.setColor(Color(0.85f, 0.15f, 0.15f, 0.95f))
        pixmap.fillCircle(size / 2, size / 2, size / 2 - 1)

        // White Cross
        pixmap.setColor(Color.WHITE)
        pixmap.fillRectangle(12, 6, 8, 20)
        pixmap.fillRectangle(6, 12, 20, 8)

        val texture = Texture(pixmap)
        pixmap.dispose()
        createdTextures.add(texture)
        return TextureRegionDrawable(TextureRegion(texture))
    }

    private fun createSkullDrawable(): TextureRegionDrawable {
        val size = 32
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.CLEAR)
        pixmap.fill()

        // Toxic Green Skull Head
        pixmap.setColor(Color(0.2f, 0.95f, 0.3f, 0.95f))
        pixmap.fillCircle(16, 13, 11)
        pixmap.fillRectangle(10, 19, 12, 8)

        // Black Eye Sockets
        pixmap.setColor(Color(0.08f, 0.08f, 0.12f, 1f))
        pixmap.fillCircle(12, 13, 3)
        pixmap.fillCircle(20, 13, 3)

        // Teeth lines
        pixmap.setColor(Color(0.08f, 0.08f, 0.12f, 1f))
        pixmap.fillRectangle(13, 21, 2, 5)
        pixmap.fillRectangle(17, 21, 2, 5)

        val texture = Texture(pixmap)
        pixmap.dispose()
        createdTextures.add(texture)
        return TextureRegionDrawable(TextureRegion(texture))
    }

    private fun createPauseIconDrawable(bgColor: Color, borderColor: Color): TextureRegionDrawable {
        val size = 48
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.CLEAR)
        pixmap.fill()

        // Outer Border
        pixmap.setColor(borderColor)
        pixmap.fillCircle(size / 2, size / 2, size / 2 - 1)

        // Background
        pixmap.setColor(bgColor)
        pixmap.fillCircle(size / 2, size / 2, size / 2 - 3)

        // Two Vertical Pause Bars
        pixmap.setColor(Color.WHITE)
        pixmap.fillRectangle(15, 13, 6, 22)
        pixmap.fillRectangle(27, 13, 6, 22)

        val texture = Texture(pixmap)
        pixmap.dispose()
        createdTextures.add(texture)
        return TextureRegionDrawable(TextureRegion(texture))
    }

    fun drawable(name: String): Drawable {
        val found = skin.optional(name, Drawable::class.java)
        if (found != null) return found

        val warningMsg = "MISSING DRAWABLE: '$name' -> Using Fallback Drawable"
        Gdx.app.error("UIStyleFactory", warningMsg)
        BootLog.addStep("Warn_$name")
        BootLog.logFail("Warn_$name", RuntimeException(warningMsg))
        return fallbackDrawable
    }

    fun labelStyle(name: String = "default"): Label.LabelStyle {
        val found = skin.optional(name, Label.LabelStyle::class.java)
        if (found != null) return found
        return skin.get("default", Label.LabelStyle::class.java)
    }

    fun textButtonStyle(name: String = "default"): TextButton.TextButtonStyle {
        val found = skin.optional(name, TextButton.TextButtonStyle::class.java)
        if (found != null) return found
        return skin.get("default", TextButton.TextButtonStyle::class.java)
    }

    fun createSolidDrawable(color: Color, width: Int = 16, height: Int = 16): TextureRegionDrawable {
        val pixmap = Pixmap(width, height, Pixmap.Format.RGBA8888)
        pixmap.setColor(color)
        pixmap.fill()
        val texture = Texture(pixmap)
        pixmap.dispose()
        createdTextures.add(texture)
        return TextureRegionDrawable(TextureRegion(texture))
    }

    fun createBorderedDrawable(bgColor: Color, borderColor: Color, borderWidth: Int): TextureRegionDrawable {
        val width = 32
        val height = 32
        val pixmap = Pixmap(width, height, Pixmap.Format.RGBA8888)
        pixmap.setColor(borderColor)
        pixmap.fill()
        pixmap.setColor(bgColor)
        pixmap.fillRectangle(
            borderWidth,
            borderWidth,
            width - borderWidth * 2,
            height - borderWidth * 2
        )
        val texture = Texture(pixmap)
        pixmap.dispose()
        createdTextures.add(texture)
        return TextureRegionDrawable(TextureRegion(texture))
    }

    override fun dispose() {
        defaultFont.dispose()
        titleFont.dispose()
        for (t in createdTextures) {
            t.dispose()
        }
        createdTextures.clear()
        skin.dispose()
    }
}
