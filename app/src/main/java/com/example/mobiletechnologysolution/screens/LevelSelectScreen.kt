package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.R
import com.example.mobiletechnologysolution.audio.MusicManager
import com.example.mobiletechnologysolution.data.AdminManager
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.db.SupabaseApiHelper
import com.example.mobiletechnologysolution.ui.UITheme
import com.example.mobiletechnologysolution.ui.UiKit
import com.example.mobiletechnologysolution.ui.UiPalette

/**
 * Level select ("Pilih Level"): 10 cards in a 5 x 2 grid. Each card shows the level number in the
 * level's theme colour, the map name, the maths topic, earned stars and a lock for locked levels.
 * The whole card is the touch target. Cloud progress sync is unchanged.
 */
class LevelSelectScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    override val useMenuBackground: Boolean = true

    private val rootTable = Table()
    private val levelsGridTable = Table()
    private val syncStatusLabel: Label
    private val starsLabel: Label
    private val skin = game.uiStyleFactory.skin

    init {
        screenName = "LEVEL SELECT SCREEN"

        stage.addActor(UiKit.scrim(skin, 0.72f).also { it.touchable = Touchable.disabled })
        rootTable.setFillParent(true)
        rootTable.pad(20f, UiKit.MARGIN, UiKit.MARGIN, UiKit.MARGIN)

        syncStatusLabel = Label("SYNC: memuat...", skin, "caption")
        syncStatusLabel.isVisible = GameConfig.SHOW_DEBUG_OVERLAY

        starsLabel = Label("0 / 30", skin, "hud")
        val starsChip = Table()
        starsChip.background = skin.getDrawable("chip-bg")
        starsChip.pad(0f, 20f, 0f, 22f)
        starsChip.add(Image(skin.getDrawable("star-on"))).size(34f).padRight(10f)
        starsChip.add(starsLabel)

        val topBar = UiKit.topBar(skin, "PILIH LEVEL", onBack = {
            Gdx.app.log("LevelSelect", "CLICK BACK -> Navigating to MainMenuScreen")
            game.audioManager.playClick()
            game.screenManager.showMainMenu()
        }, right = starsChip)
        topBar.getCell(starsChip)?.height(72f)

        rebuildGridTable()

        rootTable.add(topBar).growX().height(UiKit.TOUCH).row()
        rootTable.add(syncStatusLabel).left().padTop(2f).row()
        rootTable.add(levelsGridTable).expand().top().padTop(16f)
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
            syncStatusLabel.color = Color(UiPalette.CHALK_3)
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
                        syncStatusLabel.color = Color(UiPalette.CHALK_2)
                    } else {
                        val upStatus = SupabaseApiHelper.lastProgressUpStatus
                        val downStatus = SupabaseApiHelper.lastProgressDownStatus
                        syncStatusLabel.setText("SYNC: $upStatus, $downStatus, 0 level")
                        syncStatusLabel.color = Color(UiPalette.SALAH)
                    }
                }
            }
        }
    }

    private fun rebuildGridTable() {
        levelsGridTable.clear()
        // Fixed card size from the space left under the top bar, so the grid never overflows the screen
        val worldW = if (stage.viewport.worldWidth > 0f) stage.viewport.worldWidth else 1280f
        val worldH = if (stage.viewport.worldHeight > 0f) stage.viewport.worldHeight else 720f
        val cardW = (worldW - UiKit.MARGIN * 2 - 16f * 4) / 5f
        val cardH = (worldH - 20f - UiKit.MARGIN - UiKit.TOUCH - 16f - 16f) / 2f
        levelsGridTable.defaults().space(16f).size(cardW, cardH)

        val userId = game.userRepository?.getCurrentUser()?.id ?: -1L
        var totalStars = 0
        var nextLevel = -1
        for (i in 1..GameConfig.TOTAL_LEVELS) {
            val unlocked = game.progressManager.isLevelUnlocked(i, userId) || AdminManager.unlockAllLevels
            val stars = game.progressManager.getLevelStars(i, userId)
            totalStars += stars
            if (unlocked && stars == 0 && nextLevel == -1) nextLevel = i
        }
        if (nextLevel == -1) {
            nextLevel = (1..GameConfig.TOTAL_LEVELS).lastOrNull { game.progressManager.isLevelUnlocked(it, userId) || AdminManager.unlockAllLevels } ?: 1
        }
        starsLabel.setText("$totalStars / ${GameConfig.TOTAL_LEVELS * 3}")

        for (i in 1..GameConfig.TOTAL_LEVELS) {
            val info = GameConfig.getLevelInfo(i)
            val unlocked = game.progressManager.isLevelUnlocked(i, userId) || AdminManager.unlockAllLevels
            val stars = game.progressManager.getLevelStars(i, userId)
            levelsGridTable.add(levelCard(i, info.title.substringAfter(": "), info.topic, unlocked, stars, i == nextLevel))
            if (i % 5 == 0) levelsGridTable.row()
        }
    }

    private fun levelCard(number: Int, name: String, topic: String, unlocked: Boolean, stars: Int, isNext: Boolean): Table {
        val accent = UITheme.getThemeForLevel(number).primaryAccent
        val card = Table()
        card.background = when {
            isNext && unlocked -> game.uiStyleFactory.createPanel(22, Color.valueOf("16201CFF"), UiPalette.KUNING, 3)
            unlocked -> skin.getDrawable("panel-bg")
            else -> skin.getDrawable("dark-bg")
        }
        card.top()

        // Coloured band with the big level number
        val band = Table()
        band.background = game.uiStyleFactory.createPanel(20, Color(accent.r * 0.22f + 0.07f * 0.78f, accent.g * 0.22f + 0.1f * 0.78f, accent.b * 0.22f + 0.09f * 0.78f, 1f), null, 0)
        val num = Label(String.format("%02d", number), skin, "h2")
        num.color = if (unlocked) Color(accent) else Color(UiPalette.CHALK_3)
        band.add(num).left().expandX().padLeft(18f)
        when {
            !unlocked -> {
                val lock = Image(skin.getDrawable("lock-icon"))
                lock.color = Color(UiPalette.CHALK_2)
                band.add(lock).size(34f).right().padRight(16f)
            }
            isNext -> {
                val play = Table()
                play.background = skin.getDrawable("btn-primary")
                play.pad(0f, 14f, 0f, 14f)
                val icon = Image(skin.getDrawable("play-icon"))
                icon.color = Color(UiPalette.KUNING_INK)
                play.add(icon).size(22f).padRight(6f)
                play.add(Label("Main", skin, "button-small-ink"))
                band.add(play).height(50f).right().padRight(8f)
            }
            else -> {
                val starsRow = Table()
                for (st in 1..3) starsRow.add(Image(skin.getDrawable(if (st <= stars) "star-on" else "star-off"))).size(30f).padLeft(2f)
                band.add(starsRow).right().padRight(14f)
            }
        }
        card.add(band).growX().height(66f).pad(5f, 5f, 0f, 5f).row()

        val nameLabel = Label(name, skin, "h3")
        nameLabel.setWrap(true)
        if (!unlocked) nameLabel.color = Color(UiPalette.CHALK_3)
        card.add(nameLabel).growX().left().padLeft(20f).padRight(14f).padTop(10f).row()

        val topicLabel = Label(if (unlocked) topic else "Tamatkan level ${number - 1} dulu", skin, "label")
        topicLabel.setWrap(true)
        topicLabel.color = Color(if (unlocked) UiPalette.CHALK_2 else UiPalette.CHALK_3)
        card.add(topicLabel).growX().left().padLeft(20f).padRight(14f).padTop(4f).padBottom(12f).expandY().top().row()

        attachPlay(card, number, unlocked)
        return card
    }

    private fun attachPlay(actor: Table, number: Int, unlocked: Boolean) {
        actor.touchable = Touchable.enabled
        actor.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                if (!unlocked) {
                    game.audioManager.playClick()
                    return
                }
                Gdx.app.log("LevelSelect", "CLICK START L$number -> Navigating to GameScreen")
                game.audioManager.playClick()
                game.screenManager.showGame(number)
            }
        })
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
