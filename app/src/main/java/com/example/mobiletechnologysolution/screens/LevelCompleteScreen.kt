package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.math.Interpolation
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.example.mobiletechnologysolution.ui.UiKit
import com.example.mobiletechnologysolution.ui.UiPalette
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
    private val starImages = mutableListOf<Image>()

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

        val skin = game.uiStyleFactory.skin
        val rootTable = Table()
        rootTable.setFillParent(true)
        rootTable.background = skin.newDrawable("white", Color(0.024f, 0.04f, 0.035f, 0.55f))

        val card = Table()
        card.background = skin.getDrawable("panel-bg")
        card.pad(34f, 48f, 38f, 48f)

        val kicker = if (customSpec != null) "LEVEL KUSTOM · ${customSpec.title.uppercase()}"
                     else "LEVEL $levelNumber · ${GameConfig.getLevelInfo(levelNumber).title.substringAfter(": ").uppercase()}"
        val kickerLabel = Label(kicker, skin, "label")
        kickerLabel.color = Color(UiPalette.KUNING)
        card.add(kickerLabel).padBottom(6f).row()
        card.add(Label("SAMPAI DI RUMAH AMAN", skin, "h1")).padBottom(10f).row()

        val starsRow = Table()
        for (i in 0 until 3) {
            val img = Image(skin.getDrawable("star-off"))
            img.setOrigin(62f, 62f)
            starImages.add(img)
            starsRow.add(img).size(124f).pad(0f, 13f, 0f, 13f)
        }
        card.add(starsRow).padBottom(18f).row()

        val mins = elapsedTimeSeconds.toInt() / 60
        val secs = elapsedTimeSeconds.toInt() % 60
        val stats = Table()
        stats.defaults().width(178f).height(110f).padRight(12f)
        stats.add(statBox("$hpRemaining / ${GameConfig.MAX_PLAYER_HP}", "Nyawa"))
        stats.add(statBox("${(accuracy * 100f).toInt()}%", "Akurasi"))
        stats.add(statBox(String.format(Locale.US, "%d:%02d", mins, secs), "Waktu"))
        stats.add(statBox(String.format(Locale.GERMANY, "%,d", calculatedScore), "Skor")).padRight(0f)
        card.add(stats).padBottom(26f).row()

        val buttons = Table()
        val menuBtnText = if (customSpec != null) "Level kustom" else "Pilih level"
        buttons.add(UiKit.button(skin, menuBtnText, "secondary") {
            game.audioManager.playClick()
            if (customSpec != null) game.screenManager.showCustomLevelManager() else game.screenManager.showLevelSelect()
        }).width(250f).height(UiKit.TOUCH)
        if (customSpec == null && levelNumber < GameConfig.TOTAL_LEVELS) {
            val nextBtn = TextButton("Level berikutnya", skin, "primary")
            val lbl = nextBtn.label
            nextBtn.clearChildren()
            nextBtn.add(lbl).padRight(12f)
            nextBtn.add(Image(skin.getDrawable("next-icon")).also { it.color = Color(UiPalette.KUNING_INK) }).size(30f)
            UiKit.onClick(nextBtn) {
                game.audioManager.playClick()
                game.screenManager.showGame(levelNumber + 1)
            }
            buttons.add(nextBtn).width(420f).height(UiKit.TOUCH).padLeft(16f)
        }
        card.add(buttons)

        rootTable.add(card)
        stage.addActor(rootTable)
    }

    private fun statBox(value: String, label: String): Table {
        val skin = game.uiStyleFactory.skin
        val t = Table()
        t.background = skin.getDrawable("chip-bg")
        t.add(Label(value, skin, "stat")).row()
        t.add(Label(label.uppercase(), skin, "label"))
        return t
    }

    override fun render(delta: Float) {
        if (revealedStars < targetStars) {
            starAnimTimer += delta
            val nextStarTime = 0.3f + (revealedStars * 0.4f)
            if (starAnimTimer >= nextStarTime) {
                // "Stamp" the next star: big and rotated, then settles with a small bounce
                val img = starImages[revealedStars]
                img.drawable = game.uiStyleFactory.skin.getDrawable("star-on")
                img.setScale(2.2f)
                img.rotation = -14f
                img.color.a = 0f
                img.addAction(Actions.parallel(
                    Actions.fadeIn(0.18f),
                    Actions.scaleTo(1f, 1f, 0.5f, Interpolation.swingOut),
                    Actions.rotateTo(0f, 0.5f, Interpolation.swingOut)
                ))
                revealedStars++
                game.audioManager.playCorrect()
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
