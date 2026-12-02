package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Slider
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.ui.TextField
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Disposable
import com.example.mobiletechnologysolution.utils.BootLog
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * "Papan Tulis Darurat" design system (see design-review/review.md).
 *
 * Everything is sized in ExtendViewport(1280, 720) world units. Fonts are rasterised by FreeType at the
 * device's real pixel size and scaled back to world units, so text stays sharp on every screen density.
 * Panels and buttons are rounded NinePatches built at 2x and scaled down, so borders never stretch.
 */
object UiPalette {
    val SLATE_950 = Color.valueOf("0C1210FF")
    val SLATE_900 = Color.valueOf("131B18FF")
    val SLATE_850 = Color.valueOf("17211DFF")
    val SLATE_800 = Color.valueOf("1F2B26FF")
    val KEY = Color.valueOf("202D27FF")
    val SLATE_700 = Color.valueOf("2C3B34FF")
    val CHALK = Color.valueOf("F2EEE3FF")
    val CHALK_2 = Color.valueOf("BEBAADFF")
    val CHALK_3 = Color.valueOf("8E8C82FF")
    val LINE = Color(0.949f, 0.933f, 0.89f, 0.14f)
    val LINE_2 = Color(0.949f, 0.933f, 0.89f, 0.28f)
    val KUNING = Color.valueOf("FFD23FFF")
    val KUNING_INK = Color.valueOf("221B02FF")
    val KUNING_PRESS = Color.valueOf("E9BA12FF")
    val BENAR = Color.valueOf("63E296FF")
    val SALAH = Color.valueOf("FF5C5CFF")
    val SCRIM = Color(0.024f, 0.04f, 0.035f, 0.68f)
    val CHIP = Color(0.047f, 0.07f, 0.063f, 0.86f)
}

class UIStyleFactory : Disposable {

    val skin: Skin = Skin()

    /** World-unit -> pixel factor used when rasterising fonts. */
    private val pxPerUnit: Float = computePxPerUnit()

    private val fontFiles = mutableMapOf<String, FreeTypeFontGenerator>()
    private val generatedFonts = mutableListOf<BitmapFont>()

    // ---- Fonts (sizes in world units) ----
    val bodyFont: BitmapFont = font("Baloo2-SemiBold.ttf", 26f)
    val labelFont: BitmapFont = font("Baloo2-Bold.ttf", 22f)
    val buttonFont: BitmapFont = font("Baloo2-ExtraBold.ttf", 34f)
    val buttonSmallFont: BitmapFont = font("Baloo2-ExtraBold.ttf", 28f)
    val hudFont: BitmapFont = font("Baloo2-ExtraBold.ttf", 30f)
    val statFont: BitmapFont = font("Baloo2-ExtraBold.ttf", 44f)
    val keyFont: BitmapFont = font("Baloo2-ExtraBold.ttf", 52f)
    val h3Font: BitmapFont = font("Baloo2-ExtraBold.ttf", 34f)
    val titleDisplayFont: BitmapFont = font("Bungee-Regular.ttf", 48f)
    val h1Font: BitmapFont = font("Bungee-Regular.ttf", 64f)
    val displayFont: BitmapFont = font("Bungee-Regular.ttf", 120f)

    /** Question fonts from largest to smallest; long expressions step down until they fit (never below 48). */
    val questionFonts: List<BitmapFont> = listOf(76f, 64f, 56f, 48f).map { font("Baloo2-ExtraBold.ttf", it) }

    /** Kept for older screens and BaseScreen overlays. */
    val defaultFont: BitmapFont = font("Baloo2-Bold.ttf", 22f)
    val titleFont: BitmapFont = font("Bungee-Regular.ttf", 30f)

    private val createdTextures = mutableListOf<Texture>()
    private val fallbackDrawable: Drawable

    init {
        skin.add("default-font", defaultFont, BitmapFont::class.java)
        skin.add("title-font", titleFont, BitmapFont::class.java)

        // ---------- Surfaces ----------
        val panel = roundedPatch(22, Color.valueOf("18221EFF"), Color.valueOf("121A17FF"), UiPalette.LINE, 2)
        val panelDark = roundedPatch(22, Color(0.055f, 0.08f, 0.075f, 0.96f), Color(0.04f, 0.06f, 0.055f, 0.96f), UiPalette.LINE, 2)
        val chip = roundedPatch(20, UiPalette.CHIP, UiPalette.CHIP, UiPalette.LINE, 2)
        val field = roundedPatch(18, Color.valueOf("0E1513FF"), Color.valueOf("0E1513FF"), UiPalette.LINE_2, 2)
        val fieldFocus = roundedPatch(18, Color.valueOf("0E1513FF"), Color.valueOf("0E1513FF"), UiPalette.KUNING, 3)
        val scrim = createSolidDrawable(UiPalette.SCRIM, 4, 4)
        val white = createSolidDrawable(Color.WHITE, 4, 4)

        skin.add("panel-bg", panel, Drawable::class.java)
        skin.add("dark-bg", panelDark, Drawable::class.java)
        skin.add("chip-bg", chip, Drawable::class.java)
        skin.add("field-bg", field, Drawable::class.java)
        skin.add("field-focus", fieldFocus, Drawable::class.java)
        skin.add("scrim", scrim, Drawable::class.java)
        skin.add("white", white, Drawable::class.java)

        // ---------- Buttons ----------
        val primaryUp = roundedPatch(20, UiPalette.KUNING, UiPalette.KUNING, null, 0, bevel = 5)
        val primaryDown = roundedPatch(20, UiPalette.KUNING_PRESS, UiPalette.KUNING_PRESS, null, 0, bevel = 3)
        val secondaryUp = roundedPatch(20, UiPalette.SLATE_800, UiPalette.SLATE_800, UiPalette.LINE_2, 2, bevel = 5)
        val secondaryDown = roundedPatch(20, UiPalette.SLATE_700, UiPalette.SLATE_700, UiPalette.LINE_2, 2, bevel = 3)
        val ghostUp = roundedPatch(20, Color.CLEAR, Color.CLEAR, UiPalette.LINE, 2)
        val ghostDown = roundedPatch(20, Color(1f, 1f, 1f, 0.06f), Color(1f, 1f, 1f, 0.06f), UiPalette.LINE_2, 2)
        val keyUp = roundedPatch(18, UiPalette.KEY, UiPalette.KEY, UiPalette.LINE, 2, bevel = 5)
        val keyDown = roundedPatch(18, UiPalette.SLATE_700, UiPalette.SLATE_700, UiPalette.LINE, 2, bevel = 2)
        val keyGoUp = roundedPatch(18, UiPalette.KUNING, UiPalette.KUNING, null, 0, bevel = 6)
        val keyGoDown = roundedPatch(18, UiPalette.KUNING_PRESS, UiPalette.KUNING_PRESS, null, 0, bevel = 2)

        skin.add("btn-primary", primaryUp, Drawable::class.java)
        skin.add("btn-secondary", secondaryUp, Drawable::class.java)
        skin.add("key-up", keyUp, Drawable::class.java)

        val disabledInk = Color(UiPalette.CHALK).also { it.a = 0.38f }
        fun buttonStyle(up: Drawable, down: Drawable, ink: Color, f: BitmapFont = buttonFont) = TextButton.TextButtonStyle().apply {
            font = f
            fontColor = ink
            downFontColor = ink
            disabledFontColor = disabledInk
            this.up = up
            this.down = down
            disabled = up
        }

        val primary = buttonStyle(primaryUp, primaryDown, UiPalette.KUNING_INK)
        val secondary = buttonStyle(secondaryUp, secondaryDown, UiPalette.CHALK)
        skin.add("default", secondary, TextButton.TextButtonStyle::class.java)
        skin.add("secondary", secondary, TextButton.TextButtonStyle::class.java)
        skin.add("green", primary, TextButton.TextButtonStyle::class.java) // legacy name for the primary action
        skin.add("primary", primary, TextButton.TextButtonStyle::class.java)
        skin.add("primary-small", buttonStyle(primaryUp, primaryDown, UiPalette.KUNING_INK, buttonSmallFont), TextButton.TextButtonStyle::class.java)
        skin.add("secondary-small", buttonStyle(secondaryUp, secondaryDown, UiPalette.CHALK, buttonSmallFont), TextButton.TextButtonStyle::class.java)
        skin.add("ghost", buttonStyle(ghostUp, ghostDown, UiPalette.CHALK_2, buttonSmallFont), TextButton.TextButtonStyle::class.java)
        skin.add("key", buttonStyle(keyUp, keyDown, UiPalette.CHALK, keyFont), TextButton.TextButtonStyle::class.java)
        skin.add("key-fn", buttonStyle(keyUp, keyDown, UiPalette.CHALK_2, buttonFont), TextButton.TextButtonStyle::class.java)
        skin.add("key-op", buttonStyle(keyUp, keyDown, UiPalette.KUNING, buttonFont), TextButton.TextButtonStyle::class.java)
        skin.add("key-go", buttonStyle(keyGoUp, keyGoDown, UiPalette.KUNING_INK, buttonFont), TextButton.TextButtonStyle::class.java)

        // Pause: round chip with two bars
        val pauseUp = createRoundIconDrawable(UiPalette.CHIP, UiPalette.LINE, UiPalette.CHALK, 96)
        val pauseDown = createRoundIconDrawable(Color(0.17f, 0.23f, 0.2f, 0.95f), UiPalette.LINE_2, UiPalette.CHALK, 96)
        skin.add("pause-up", pauseUp, Drawable::class.java)
        skin.add("pause-down", pauseDown, Drawable::class.java)
        skin.add("pause-btn", TextButton.TextButtonStyle().apply {
            font = buttonFont
            fontColor = Color.CLEAR
            up = pauseUp
            down = pauseDown
        }, TextButton.TextButtonStyle::class.java)

        // ---------- Icons ----------
        val heart = createHeartDrawable(UiPalette.SALAH)
        skin.add("heart-icon", heart, Drawable::class.java)
        skin.add("medical-cross", heart, Drawable::class.java) // legacy name used by the old HUD
        skin.add("skull-icon", createSkullDrawable(UiPalette.CHALK), Drawable::class.java)
        skin.add("lock-icon", createLockDrawable(UiPalette.CHALK_2), Drawable::class.java)
        skin.add("star-on", createStarDrawable(UiPalette.KUNING), Drawable::class.java)
        skin.add("star-off", createStarDrawable(Color(0.949f, 0.933f, 0.89f, 0.22f)), Drawable::class.java)
        skin.add("check-icon", createCheckDrawable(UiPalette.BENAR), Drawable::class.java)
        skin.add("check-ink", createCheckDrawable(UiPalette.KUNING_INK), Drawable::class.java)

        fallbackDrawable = createSolidDrawable(Color(0.3f, 0.3f, 0.3f, 0.9f))
        skin.add("fallback", fallbackDrawable, Drawable::class.java)

        // ---------- Labels ----------
        fun label(name: String, f: BitmapFont, c: Color) = skin.add(name, Label.LabelStyle(f, Color(c)), Label.LabelStyle::class.java)
        label("default", defaultFont, UiPalette.CHALK)
        label("title", titleFont, UiPalette.CHALK)
        label("body", bodyFont, UiPalette.CHALK)
        label("body-dim", bodyFont, UiPalette.CHALK_2)
        label("label", labelFont, UiPalette.CHALK_2)
        label("caption", labelFont, UiPalette.CHALK_3)
        label("h3", h3Font, UiPalette.CHALK)
        label("h2", titleDisplayFont, UiPalette.CHALK)
        label("h1", h1Font, UiPalette.CHALK)
        label("display", displayFont, UiPalette.CHALK)
        label("hud", hudFont, UiPalette.CHALK)
        label("stat", statFont, UiPalette.CHALK)
        label("key", keyFont, UiPalette.CHALK)
        label("question", questionFonts[0], UiPalette.CHALK)
        label("answer", questionFonts[0], UiPalette.KUNING)

        // ---------- Slider ----------
        val track = roundedPatch(5, Color(0.949f, 0.933f, 0.89f, 0.16f), Color(0.949f, 0.933f, 0.89f, 0.16f), null, 0)
        val trackFill = roundedPatch(5, UiPalette.KUNING, UiPalette.KUNING, null, 0)
        val knob = createCircleDrawable(UiPalette.CHALK, 52)
        val sliderStyle = Slider.SliderStyle().apply {
            background = track.also { it.minHeight = 10f }
            knobBefore = trackFill.also { it.minHeight = 10f }
            this.knob = knob
        }
        skin.add("default-horizontal", sliderStyle, Slider.SliderStyle::class.java)
        skin.add("default", sliderStyle, Slider.SliderStyle::class.java)

        // ---------- ScrollPane ----------
        val scrollKnob = roundedPatch(4, Color(0.949f, 0.933f, 0.89f, 0.3f), Color(0.949f, 0.933f, 0.89f, 0.3f), null, 0)
        skin.add("default", ScrollPane.ScrollPaneStyle().apply {
            vScrollKnob = scrollKnob.also { it.minWidth = 8f }
            hScrollKnob = scrollKnob
        }, ScrollPane.ScrollPaneStyle::class.java)

        // ---------- CheckBox ----------
        val boxOff = createCheckboxDrawable(false)
        val boxOn = createCheckboxDrawable(true)
        val checkBoxStyle = CheckBox.CheckBoxStyle().apply {
            font = bodyFont
            fontColor = UiPalette.CHALK
            checkboxOn = boxOn
            checkboxOff = boxOff
        }
        skin.add("default", checkBoxStyle, CheckBox.CheckBoxStyle::class.java)
        skin.add("check", checkBoxStyle, CheckBox.CheckBoxStyle::class.java)

        // ---------- TextField ----------
        val textFieldStyle = TextField.TextFieldStyle().apply {
            font = bodyFont
            fontColor = UiPalette.CHALK
            focusedFontColor = UiPalette.CHALK
            messageFontColor = UiPalette.CHALK_3
            background = field
            focusedBackground = fieldFocus
            cursor = createSolidDrawable(UiPalette.KUNING, 4, 40).also { it.minWidth = 4f; it.minHeight = 40f }
            selection = createSolidDrawable(Color(1f, 0.82f, 0.25f, 0.35f), 4, 4)
        }
        skin.add("default", textFieldStyle, TextField.TextFieldStyle::class.java)
    }

    // =====================================================================
    // Public helpers
    // =====================================================================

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

    /** Rounded panel in the design system's surface colours (fill top -> bottom, optional border). */
    fun createPanel(radius: Int, fill: Color, border: Color? = UiPalette.LINE, borderWidth: Int = 2): NinePatchDrawable =
        roundedPatch(radius, fill, fill, border, borderWidth)

    /** Kept for older code: now returns a rounded, non-stretching panel. */
    fun createBorderedDrawable(bgColor: Color, borderColor: Color, borderWidth: Int): Drawable =
        roundedPatch(12, bgColor, bgColor, borderColor, borderWidth)

    // =====================================================================
    // Fonts
    // =====================================================================

    private fun computePxPerUnit(): Float {
        val g = Gdx.graphics ?: return 1f
        val w = g.width.toFloat().coerceAtLeast(1f)
        val h = g.height.toFloat().coerceAtLeast(1f)
        // ExtendViewport(1280, 720) keeps the min world size visible, so pixels per unit is the smaller ratio
        // of the landscape screen; works for portrait-at-boot too.
        val longSide = max(w, h)
        val shortSide = min(w, h)
        return min(longSide / 1280f, shortSide / 720f).coerceIn(0.5f, 4f)
    }

    private fun font(file: String, sizeUnits: Float): BitmapFont {
        return try {
            val gen = fontFiles.getOrPut(file) { FreeTypeFontGenerator(Gdx.files.internal("fonts/$file")) }
            val param = FreeTypeFontGenerator.FreeTypeFontParameter().apply {
                size = (sizeUnits * pxPerUnit).toInt().coerceAtLeast(8)
                characters = FreeTypeFontGenerator.DEFAULT_CHARS + "×÷±−√²³•…–—‘’“”←→↑↓"
                minFilter = Texture.TextureFilter.Linear
                magFilter = Texture.TextureFilter.Linear
                kerning = true
                incremental = false
            }
            val f = gen.generateFont(param)
            f.data.setScale(1f / pxPerUnit)
            f.setUseIntegerPositions(false)
            f.data.markupEnabled = false
            generatedFonts.add(f)
            f
        } catch (t: Throwable) {
            Gdx.app?.error("UIStyleFactory", "Font '$file' failed, using built-in font", t)
            BitmapFont().also { it.data.setScale(sizeUnits / 15f); generatedFonts.add(it) }
        }
    }

    // =====================================================================
    // Drawable builders (all rasterised at 2x for smooth corners)
    // =====================================================================

    /**
     * Rounded-rectangle NinePatch. [radius] and [borderWidth] are in world units. [bevel] darkens the bottom
     * edge (a "thickness" that reads as pressable).
     */
    private fun roundedPatch(radius: Int, top: Color, bottom: Color, border: Color?, borderWidth: Int, bevel: Int = 0): NinePatchDrawable {
        val s = 2 // supersample
        val r = radius * s
        val size = r * 2 + 8 * s // 4s px of stretchable centre on each axis
        val bw = borderWidth * s
        val bv = bevel * s
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.blending = Pixmap.Blending.None
        val tmp = Color()
        for (y in 0 until size) {
            val t = y / (size - 1f)
            for (x in 0 until size) {
                val d = roundedRectDistance(x + 0.5f, y + 0.5f, size.toFloat(), size.toFloat(), r.toFloat())
                val coverage = (0.5f - d).coerceIn(0f, 1f)
                if (coverage <= 0f) {
                    pixmap.drawPixel(x, y, 0)
                    continue
                }
                tmp.set(top).lerp(bottom, t)
                if (bv > 0 && y >= size - bv - r / 2 && d > -bv.toFloat() && y > size / 2) {
                    tmp.mul(0.82f, 0.82f, 0.82f, 1f)
                }
                if (border != null && bw > 0 && d > -bw) {
                    blendOver(tmp, border)
                }
                tmp.a *= coverage
                pixmap.drawPixel(x, y, Color.rgba8888(tmp))
            }
        }
        val texture = Texture(pixmap)
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        pixmap.dispose()
        createdTextures.add(texture)
        val edge = r + 2 * s
        val patch = NinePatch(TextureRegion(texture), edge, edge, edge, edge)
        patch.scale(1f / s, 1f / s)
        return NinePatchDrawable(patch)
    }

    /** Signed distance from point to a rounded rect filling (0,0)-(w,h); negative inside. */
    private fun roundedRectDistance(px: Float, py: Float, w: Float, h: Float, r: Float): Float {
        val cx = w / 2f
        val cy = h / 2f
        val qx = kotlin.math.abs(px - cx) - (cx - r)
        val qy = kotlin.math.abs(py - cy) - (cy - r)
        val ox = max(qx, 0f)
        val oy = max(qy, 0f)
        return sqrt(ox * ox + oy * oy) + min(max(qx, qy), 0f) - r
    }

    private fun blendOver(base: Color, over: Color) {
        val a = over.a
        base.r = base.r * (1f - a) + over.r * a
        base.g = base.g * (1f - a) + over.g * a
        base.b = base.b * (1f - a) + over.b * a
        base.a = max(base.a, a)
    }

    /** Draws an icon at 2x into a square pixmap via a coverage function and returns a drawable of [sizeUnits]. */
    private fun iconDrawable(sizeUnits: Int, color: Color, coverage: (x: Float, y: Float) -> Float): TextureRegionDrawable {
        val s = 2
        val n = sizeUnits * s
        val pixmap = Pixmap(n, n, Pixmap.Format.RGBA8888)
        pixmap.blending = Pixmap.Blending.None
        val c = Color()
        for (y in 0 until n) for (x in 0 until n) {
            // sample in a 0..1 space, y down
            val a = coverage((x + 0.5f) / n, (y + 0.5f) / n).coerceIn(0f, 1f)
            c.set(color); c.a *= a
            pixmap.drawPixel(x, y, Color.rgba8888(c))
        }
        val texture = Texture(pixmap)
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        pixmap.dispose()
        createdTextures.add(texture)
        return TextureRegionDrawable(TextureRegion(texture)).also { it.setMinSize(sizeUnits.toFloat(), sizeUnits.toFloat()) }
    }

    private fun edge(d: Float, n: Float) = (0.5f - d * n).coerceIn(0f, 1f) // d in 0..1 space, n = pixels across

    private fun circleDist(x: Float, y: Float, cx: Float, cy: Float, r: Float): Float {
        val dx = x - cx; val dy = y - cy
        return sqrt(dx * dx + dy * dy) - r
    }

    private fun segDist(x: Float, y: Float, ax: Float, ay: Float, bx: Float, by: Float, w: Float): Float {
        val pax = x - ax; val pay = y - ay; val bax = bx - ax; val bay = by - ay
        val h = ((pax * bax + pay * bay) / (bax * bax + bay * bay)).coerceIn(0f, 1f)
        val dx = pax - bax * h; val dy = pay - bay * h
        return sqrt(dx * dx + dy * dy) - w
    }

    private fun createCircleDrawable(color: Color, sizeUnits: Int) =
        iconDrawable(sizeUnits, color) { x, y -> edge(circleDist(x, y, 0.5f, 0.5f, 0.46f), sizeUnits * 2f) }

    private fun createRoundIconDrawable(fill: Color, border: Color, bars: Color, sizeUnits: Int): TextureRegionDrawable {
        val s = 2
        val n = sizeUnits * s
        val pixmap = Pixmap(n, n, Pixmap.Format.RGBA8888)
        pixmap.blending = Pixmap.Blending.None
        val c = Color()
        for (y in 0 until n) for (x in 0 until n) {
            val fx = (x + 0.5f) / n; val fy = (y + 0.5f) / n
            val d = circleDist(fx, fy, 0.5f, 0.5f, 0.48f)
            val cov = edge(d, n.toFloat())
            if (cov <= 0f) { pixmap.drawPixel(x, y, 0); continue }
            c.set(fill)
            if (d > -2f * s / n) blendOver(c, border)
            val bar = min(
                segDist(fx, fy, 0.41f, 0.36f, 0.41f, 0.64f, 0.045f),
                segDist(fx, fy, 0.59f, 0.36f, 0.59f, 0.64f, 0.045f)
            )
            val barCov = edge(bar, n.toFloat())
            if (barCov > 0f) { val b = Color(bars); b.a = barCov; blendOver(c, b) }
            c.a *= cov
            pixmap.drawPixel(x, y, Color.rgba8888(c))
        }
        val texture = Texture(pixmap)
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        pixmap.dispose()
        createdTextures.add(texture)
        return TextureRegionDrawable(TextureRegion(texture)).also { it.setMinSize(sizeUnits.toFloat(), sizeUnits.toFloat()) }
    }

    private fun createHeartDrawable(color: Color) = iconDrawable(40, color) { x, y ->
        // two circles + a triangle point
        val c1 = circleDist(x, y, 0.32f, 0.36f, 0.2f)
        val c2 = circleDist(x, y, 0.68f, 0.36f, 0.2f)
        val inTri = y > 0.38f && y < 0.9f && kotlin.math.abs(x - 0.5f) < (0.9f - y) * 0.92f
        val d = if (inTri) -1f else min(c1, c2)
        edge(d, 80f)
    }

    private fun createSkullDrawable(color: Color) = iconDrawable(36, color) { x, y ->
        val head = circleDist(x, y, 0.5f, 0.42f, 0.36f)
        val jaw = if (x > 0.3f && x < 0.7f && y > 0.55f && y < 0.9f) -1f else 1f
        var cov = edge(min(head, jaw), 72f)
        val eye = min(circleDist(x, y, 0.36f, 0.45f, 0.1f), circleDist(x, y, 0.64f, 0.45f, 0.1f))
        if (eye < 0f) cov = 0f
        if (y > 0.74f && y < 0.9f && (kotlin.math.abs(x - 0.43f) < 0.025f || kotlin.math.abs(x - 0.57f) < 0.025f)) cov = 0f
        cov
    }

    private fun createLockDrawable(color: Color) = iconDrawable(40, color) { x, y ->
        val body = if (x > 0.2f && x < 0.8f && y > 0.45f && y < 0.9f) 1f else 0f
        val ring = kotlin.math.abs(circleDist(x, y, 0.5f, 0.42f, 0.2f)) - 0.05f
        val shackle = if (y < 0.48f) edge(ring, 80f) else 0f
        max(body, shackle)
    }

    private fun createStarDrawable(color: Color) = iconDrawable(48, color) { x, y ->
        // 5-point star via polar test
        val dx = x - 0.5f; val dy = y - 0.53f
        val ang = Math.atan2(dy.toDouble(), dx.toDouble()) + Math.PI / 2
        val k = ((ang % (2 * Math.PI / 5)) + 2 * Math.PI / 5) % (2 * Math.PI / 5) - Math.PI / 5
        val rOuter = 0.46f; val rInner = 0.2f
        val t = (kotlin.math.abs(k) / (Math.PI / 5)).toFloat()
        val rr = rInner + (rOuter - rInner) * t
        edge(sqrt(dx * dx + dy * dy) - rr, 96f)
    }

    private fun createCheckDrawable(color: Color) = iconDrawable(44, color) { x, y ->
        val d = min(segDist(x, y, 0.18f, 0.52f, 0.4f, 0.74f, 0.07f), segDist(x, y, 0.4f, 0.74f, 0.84f, 0.26f, 0.07f))
        edge(d, 88f)
    }

    private fun createCheckboxDrawable(on: Boolean): Drawable {
        val box = roundedPatch(10, if (on) UiPalette.KUNING else Color.valueOf("0E1513FF"), if (on) UiPalette.KUNING else Color.valueOf("0E1513FF"), if (on) null else UiPalette.LINE_2, 2)
        box.minWidth = 44f
        box.minHeight = 44f
        if (!on) return box
        val check = createCheckDrawable(UiPalette.KUNING_INK)
        return object : com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable() {
            init { minWidth = 44f; minHeight = 44f }
            override fun draw(batch: com.badlogic.gdx.graphics.g2d.Batch, x: Float, y: Float, width: Float, height: Float) {
                box.draw(batch, x, y, width, height)
                check.draw(batch, x + 4f, y + 4f, width - 8f, height - 8f)
            }
        }
    }

    override fun dispose() {
        skin.dispose()
        for (f in generatedFonts) {
            try { f.dispose() } catch (_: Throwable) {}
        }
        generatedFonts.clear()
        for (g in fontFiles.values) {
            try { g.dispose() } catch (_: Throwable) {}
        }
        fontFiles.clear()
        for (tex in createdTextures) {
            tex.dispose()
        }
        createdTextures.clear()
    }
}
