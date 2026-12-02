package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.utils.Align
import com.example.mobiletechnologysolution.ui.UITheme
import com.example.mobiletechnologysolution.ui.UiKit
import com.example.mobiletechnologysolution.ui.UiPalette

/**
 * Game over ("Kamu tergigit!"): full dark-red scrim, encounter UI already hidden by GameScreen.
 * "Coba lagi" restarts with the same seed (same questions), "Pilih level" goes back.
 */
class YouDiedScreen(
    skin: Skin,
    val onRespawn: () -> Unit,
    val onMainMenu: () -> Unit,
    val activeTheme: UITheme? = null,
    zombiesBeaten: Int = -1,
    zombiesTotal: Int = -1
) {
    /** Full-screen root: scrim + card. */
    val table = Table()

    init {
        table.background = skin.newDrawable("white", Color(0.12f, 0.01f, 0.01f, 0.82f))
        table.touchable = Touchable.enabled

        val card = Table()
        card.background = skin.getDrawable("panel-bg")
        card.pad(40f, 48f, 40f, 48f)

        val title = Label("KAMU TERGIGIT!", skin, "h1")
        title.color = Color(UiPalette.SALAH)
        card.add(title).padBottom(14f).row()

        val where = if (zombiesBeaten >= 0) "Nyawamu habis di zombie ke-${zombiesBeaten + 1}. " else ""
        val desc = Label("${where}Soalnya akan sama persis, jadi kamu pasti bisa.", skin, "body-dim")
        desc.setWrap(true)
        desc.setAlignment(Align.center)
        card.add(desc).width(640f).padBottom(22f).row()

        if (zombiesBeaten >= 0 && zombiesTotal > 0) {
            val stats = Table()
            stats.defaults().growX().height(110f).uniformX()
            stats.add(statBox(skin, "0 / 5", "Nyawa")).padRight(14f)
            stats.add(statBox(skin, "$zombiesBeaten / $zombiesTotal", "Zombie dikalahkan"))
            card.add(stats).width(640f).padBottom(24f).row()
        }

        val buttons = Table()
        val retry = Table()
        retry.add(Label("Coba lagi", skin, "button-ink")).row()
        retry.add(Label("soalnya sama", skin, "button-small-ink").also { it.color = Color(UiPalette.KUNING_INK).also { c -> c.a = 0.75f } })
        val retryBtn = com.badlogic.gdx.scenes.scene2d.ui.Button(skin.get("primary", com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle::class.java))
        retryBtn.add(retry)
        UiKit.onClick(retryBtn) { onRespawn() }
        buttons.add(retryBtn).width(310f).height(112f).padRight(16f)
        buttons.add(UiKit.button(skin, "Pilih level", "secondary") { onMainMenu() }).width(310f).height(112f)
        card.add(buttons)

        table.add(card)
    }

    private fun statBox(skin: Skin, value: String, label: String): Table {
        val t = Table()
        t.background = skin.getDrawable("chip-bg")
        t.add(Label(value, skin, "stat")).row()
        t.add(Label(label.uppercase(), skin, "label"))
        return t
    }

    fun showInStage(stage: Stage) {
        table.setFillParent(true)
        stage.addActor(table)
    }

    fun hide() {
        table.remove()
    }
}
