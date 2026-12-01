package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.db.SupabaseApiHelper
import com.example.mobiletechnologysolution.game.CustomLevelSpec
import com.example.mobiletechnologysolution.graphics.MenuBackground
import java.util.Locale

/**
 * Screen displayed upon successful completion of a Level or Custom Level.
 * Saves calculated high score to friend_levels / custom_levels without polluting built-in levels 1..10.
 */
class LevelCompleteScreen(
    game: MathOfTheDeadGame,
    private val levelNumber: Int,
    private val hpRemaining: Int,
    private val accuracy: Float,
    private val elapsedTimeSeconds: Float,
    private val customSpec: CustomLevelSpec? = null
) : BaseScreen(game) {

    private val menuBackground = MenuBackground()
    private val starLabel: Label

    private var starAnimTimer = 0f
    private var revealedStars = 0
    private val targetStars: Int

    init {
        screenName = "LEVEL COMPLETE SCREEN"

        targetStars = when {
            hpRemaining >= 4 && accuracy >= 0.85f -> 3
            hpRemaining >= 2 && accuracy >= 0.60f -> 2
            else -> 1
        }

        val calculatedScore = (hpRemaining * 500) + ((accuracy * 1000).toInt()) + Math.max(0, (300 - elapsedTimeSeconds).toInt() * 10)

        if (customSpec != null) {
            // Save best score specifically for Custom Level without touching regular level progress
            if (customSpec.isFriendLevel) {
                SupabaseApiHelper.updateFriendLevelBestScore(customSpec.friendUserId, customSpec.levelId, calculatedScore)
            } else {
                game.customLevelRepository.updateCustomLevelBestScore(customSpec.levelId, calculatedScore)
            }
        } else {
            // Save progress & unlock next level for Built-In Levels locally
            val currentUser = game.userRepository.getCurrentUser()
            game.progressManager.completeLevel(levelNumber, targetStars, calculatedScore, currentUser?.id ?: -1L)

            // Trigger background cloud sync to Supabase /rest/v1/progress
            if (currentUser != null) {
                SupabaseApiHelper.fetchRemoteUserId(currentUser.username) { remoteUserId ->
                    val targetUserId = remoteUserId ?: currentUser.id
                    SupabaseApiHelper.syncProgress(
                        userId = targetUserId,
                        levelNumber = levelNumber,
                        stars = targetStars,
                        bestScore = calculatedScore,
                        bestTimeSeconds = elapsedTimeSeconds,
                        username = currentUser.username
                    )
                }
            }
        }

        val rootTable = Table()
        rootTable.setFillParent(true)

        val panelTable = Table()
        panelTable.background = game.uiStyleFactory.drawable("panel-bg")
        panelTable.pad(30f)

        val titleText = if (customSpec != null) "CUSTOM LEVEL COMPLETE: ${customSpec.title}" else "LEVEL COMPLETE - SAFE HOUSE REACHED!"
        val title = Label(titleText, game.uiStyleFactory.skin, "title")
        title.setFontScale(1.3f)
        title.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        starLabel = Label("STARS: . . .", game.uiStyleFactory.skin, "title")
        starLabel.setFontScale(2.2f)
        starLabel.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        val hpStat = Label("HP Remaining: $hpRemaining / ${GameConfig.MAX_PLAYER_HP}", game.uiStyleFactory.skin)
        val accStat = Label("Accuracy: ${String.format(Locale.US, "%.1f", accuracy * 100f)}%", game.uiStyleFactory.skin)
        val timeStat = Label("Time Taken: ${elapsedTimeSeconds.toInt()}s", game.uiStyleFactory.skin)
        val scoreStat = Label("Total Score: $calculatedScore PTS", game.uiStyleFactory.skin)
        scoreStat.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        panelTable.add(title).padBottom(15f).row()
        panelTable.add(starLabel).padBottom(20f).row()
        panelTable.add(hpStat).padBottom(6f).row()
        panelTable.add(accStat).padBottom(6f).row()
        panelTable.add(timeStat).padBottom(6f).row()
        panelTable.add(scoreStat).padBottom(25f).row()

        val buttonsTable = Table()
        buttonsTable.defaults().pad(8f).size(240f, 50f)

        if (customSpec == null && levelNumber < GameConfig.TOTAL_LEVELS) {
            val nextBtn = TextButton("NEXT LEVEL >", game.uiStyleFactory.skin, "green")
            nextBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    game.screenManager.showGame(levelNumber + 1)
                }
            })
            buttonsTable.add(nextBtn)
        }

        val menuBtnText = if (customSpec != null) "KEMBALI KE LEVEL KUSTOM" else "KEMBALI KE LEVEL SELECT"
        val menuBtn = TextButton(menuBtnText, game.uiStyleFactory.skin)
        menuBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                if (customSpec != null) {
                    game.screenManager.showCustomLevelManager()
                } else {
                    game.screenManager.showLevelSelect()
                }
            }
        })
        buttonsTable.add(menuBtn)

        panelTable.add(buttonsTable).row()
        rootTable.add(panelTable)

        stage.addActor(rootTable)
    }

    override fun render(delta: Float) {
        if (revealedStars < targetStars) {
            starAnimTimer += delta
            val nextStarTime = 0.3f + (revealedStars * 0.4f)
            if (starAnimTimer >= nextStarTime) {
                revealedStars++
                game.audioManager.playCorrect()

                val starString = StringBuilder("STARS: ")
                for (i in 1..3) {
                    starString.append(if (i <= revealedStars) "*" else ".")
                }
                starLabel.setText(starString.toString())
            }
        }

        viewport.apply()
        game.spriteBatch.projectionMatrix = viewport.camera.combined
        game.spriteBatch.begin()
        menuBackground.updateAndRender(game.spriteBatch, viewport.worldWidth, viewport.worldHeight, delta)
        game.spriteBatch.end()

        stage.act(delta)
        stage.draw()
    }

    override fun dispose() {
        menuBackground.dispose()
        super.dispose()
    }
}
