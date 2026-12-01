package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.ui.UITheme

/**
 * Game Over Screen displayed when Player HP reaches 0.
 * Offers Respawn button to restart the level with identical seeded questions.
 * Stylized using the active level's UITheme.
 */
class YouDiedScreen(
    skin: Skin,
    val onRespawn: () -> Unit,
    val onMainMenu: () -> Unit,
    val activeTheme: UITheme? = null
) {

    val table = Table()

    init {
        table.background = skin.getDrawable("dark-bg")
        table.pad(25f)
        table.defaults().padBottom(15f)

        val title = Label("YOU DIED", skin, "title")
        title.setFontScale(2.5f)
        title.setColor(activeTheme?.dangerHpColor ?: com.badlogic.gdx.graphics.Color(1.0f, 0.15f, 0.15f, 1.0f))

        val desc = Label("Your brain was devoured by zombies! Respawn to retry identical math sequence.", skin)
        desc.setFontScale(0.95f)
        desc.setColor(activeTheme?.textColor ?: com.badlogic.gdx.graphics.Color(0.9f, 0.7f, 0.7f, 1.0f))

        val respawnBtn = TextButton("RESPAWN (SAME SEED)", skin, "green")
        respawnBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onRespawn()
            }
        })

        val menuBtn = TextButton("MAIN MENU", skin)
        menuBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onMainMenu()
            }
        })

        table.add(title).center().padBottom(10f).row()
        table.add(desc).center().padBottom(25f).row()
        table.add(respawnBtn).size(280f, 54f).row()
        table.add(menuBtn).size(280f, 50f).row()
    }

    fun showInStage(stage: Stage) {
        table.setFillParent(false)
        table.setSize(580f, 340f)
        table.setPosition(
            (stage.width - table.width) / 2f,
            (stage.height - table.height) / 2f
        )
        stage.addActor(table)
    }

    fun hide() {
        table.remove()
    }
}
