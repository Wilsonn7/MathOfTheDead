package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.R
import com.example.mobiletechnologysolution.audio.MusicManager
import com.example.mobiletechnologysolution.data.AdminManager
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.db.SupabaseApiHelper

/**
 * Level Select Screen displaying 10 official level cards + CUSTOM LEVELS section
 * with dynamic lock/unlock status, star ratings, and custom level launchers.
 * Displays real-time progress sync status: "SYNC: up HTTP 200, down HTTP 200, N level".
 */
class LevelSelectScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    private val rootTable = Table()
    private val levelsGridTable = Table()
    private val syncStatusLabel: Label

    init {
        screenName = "LEVEL SELECT SCREEN"
        rootTable.setFillParent(true)

        val header = Label("SELECT SURVIVAL LEVEL", game.uiStyleFactory.skin, "title")
        header.setFontScale(1.8f)
        header.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        syncStatusLabel = Label("SYNC: memuat...", game.uiStyleFactory.skin)
        syncStatusLabel.setFontScale(0.95f)
        syncStatusLabel.setColor(Color.CYAN)
        syncStatusLabel.isVisible = GameConfig.SHOW_DEBUG_OVERLAY

        rebuildGridTable()

        val scrollPane = ScrollPane(levelsGridTable, game.uiStyleFactory.skin)
        scrollPane.setFadeScrollBars(false)

        val backBtn = TextButton("BACK TO MAIN MENU", game.uiStyleFactory.skin)
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                Gdx.app.log("LevelSelect", "CLICK BACK -> Navigating to MainMenuScreen")
                game.audioManager.playClick()
                game.screenManager.showMainMenu()
            }
        })

        rootTable.add(header).top().padTop(10f).padBottom(2f).row()
        rootTable.add(syncStatusLabel).center().padBottom(6f).row()
        rootTable.add(scrollPane).expand().fill().padBottom(10f).row()
        rootTable.add(backBtn).bottom().size(260f, 50f).padBottom(15f)

        stage.addActor(rootTable)

        loadCloudProgress()
    }

    private fun postToRenderThread(runnable: () -> Unit) {
        try {
            Gdx.app.postRunnable(runnable)
        } catch (_: Throwable) {
            runnable()
        }
    }

    private fun loadCloudProgress() {
        val user = game.userRepository?.getCurrentUser()
        if (user == null) {
            syncStatusLabel.setText("SYNC: tidak dipanggil (user id = null)")
            syncStatusLabel.setColor(Color.LIGHT_GRAY)
            return
        }

        SupabaseApiHelper.fetchRemoteUserId(user.username) { remoteUserId ->
            val targetUserId = remoteUserId ?: user.id

            SupabaseApiHelper.fetchProgressForUser(targetUserId) { success, _, cloudProgressList ->
                postToRenderThread {
                    if (success) {
                        for (prog in cloudProgressList) {
                            // Merge cloud progress into local ProgressManager for account isolation
                            game.progressManager.setLevelStars(prog.levelNumber, prog.stars, user.id)
                            game.progressManager.saveHighScore(prog.levelNumber, prog.bestScore, user.id)
                            if (prog.levelNumber < GameConfig.TOTAL_LEVELS && prog.stars > 0) {
                                game.progressManager.unlockLevel(prog.levelNumber + 1, user.id)
                            }
                        }
                        rebuildGridTable()
                        val upStatus = SupabaseApiHelper.lastProgressUpStatus
                        val downStatus = SupabaseApiHelper.lastProgressDownStatus
                        syncStatusLabel.setText("SYNC: $upStatus, $downStatus, ${cloudProgressList.size} level")
                        syncStatusLabel.setColor(Color.CYAN)
                    } else {
                        val upStatus = SupabaseApiHelper.lastProgressUpStatus
                        val downStatus = SupabaseApiHelper.lastProgressDownStatus
                        syncStatusLabel.setText("SYNC: $upStatus, $downStatus, 0 level")
                        syncStatusLabel.setColor(Color.RED)
                    }
                }
            }
        }
    }

    private fun rebuildGridTable() {
        levelsGridTable.clear()

        // Calculate card dimensions dynamically from screen/stage viewport size
        val viewportW = if (stage.viewport.worldWidth > 0f) stage.viewport.worldWidth else 1280f
        val viewportH = if (stage.viewport.worldHeight > 0f) stage.viewport.worldHeight else 720f

        // Grid width target = ~92% of viewport width
        // Total horizontal spacing for 5 columns = 6 * 10f = 60f
        val cardWidth = ((viewportW * 0.92f - 60f) / 5f).coerceIn(180f, 250f)

        // Grid height target = available space between header (~60f) and back button (~70f)
        // Available height ~ viewportH - 130f
        // Total vertical spacing for 2 rows = 3 * 12f = 36f
        val cardHeight = ((((viewportH - 130f) * 0.88f) - 36f) / 2f).coerceIn(150f, 220f)

        levelsGridTable.defaults().pad(6f).size(cardWidth, cardHeight)

        val userId = game.userRepository?.getCurrentUser()?.id ?: -1L

        for (i in 1..GameConfig.TOTAL_LEVELS) {
            val info = GameConfig.getLevelInfo(i)
            val isUnlocked = game.progressManager.isLevelUnlocked(i, userId) || AdminManager.unlockAllLevels
            val stars = game.progressManager.getLevelStars(i, userId)

            val cardTable = Table()
            cardTable.background = game.uiStyleFactory.drawable(if (isUnlocked) "panel-bg" else "dark-bg")
            cardTable.pad(8f)

            // Title Label with text wrapping & alignment
            val levelTitleText = "L$i: ${info.title.substringAfter("Level $i: ")}"
            val titleLabel = Label(levelTitleText, game.uiStyleFactory.skin)
            titleLabel.setFontScale(1.0f)
            titleLabel.setWrap(true)
            titleLabel.setAlignment(Align.center)

            // Topic Label with text wrapping & alignment
            val topicText = info.title.substringAfter(": ")
            val topicLabel = Label(topicText, game.uiStyleFactory.skin)
            topicLabel.setFontScale(0.85f)
            topicLabel.setColor(0.7f, 0.9f, 1.0f, 1.0f)
            topicLabel.setWrap(true)
            topicLabel.setAlignment(Align.center)

            if (isUnlocked) {
                titleLabel.setColor(1.0f, 1.0f, 1.0f, 1.0f)

                val starString = StringBuilder("STARS: ")
                for (s in 1..3) {
                    starString.append(if (s <= stars) "*" else ".")
                }
                val starLabel = Label(starString.toString(), game.uiStyleFactory.skin)
                starLabel.setColor(1.0f, 0.85f, 0.1f, 1.0f)
                starLabel.setFontScale(0.95f)

                val playBtn = TextButton("START", game.uiStyleFactory.skin, "green")
                playBtn.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        Gdx.app.log("LevelSelect", "CLICK START L$i -> Navigating to GameScreen")
                        game.audioManager.playClick()
                        game.screenManager.showGame(i)
                    }
                })

                val btnWidth = (cardWidth * 0.80f).coerceAtLeast(120f)
                val btnHeight = 48f // Min 48dp comfortable touch target height

                cardTable.add(titleLabel).width(cardWidth - 16f).top().center().row()
                cardTable.add(topicLabel).width(cardWidth - 16f).top().center().padBottom(4f).row()
                cardTable.add(starLabel).center().padBottom(6f).row()
                cardTable.add(playBtn).size(btnWidth, btnHeight).bottom().center().row()
            } else {
                titleLabel.setColor(0.5f, 0.5f, 0.5f, 1.0f)
                val lockLabel = Label("[ LOCKED ]", game.uiStyleFactory.skin)
                lockLabel.setColor(0.8f, 0.2f, 0.2f, 1.0f)
                lockLabel.setFontScale(0.95f)

                cardTable.add(titleLabel).width(cardWidth - 16f).top().center().row()
                cardTable.add(topicLabel).width(cardWidth - 16f).top().center().padBottom(8f).row()
                cardTable.add(lockLabel).center().row()
            }

            levelsGridTable.add(cardTable)

            if (i % 5 == 0) {
                levelsGridTable.row()
            }
        }
    }

    override fun resize(width: Int, height: Int) {
        super.resize(width, height)
        rebuildGridTable()
    }

    override fun show() {
        super.show()
        MusicManager.playMenuMusic(R.raw.bgm_menu)
        loadCloudProgress()
    }
}
