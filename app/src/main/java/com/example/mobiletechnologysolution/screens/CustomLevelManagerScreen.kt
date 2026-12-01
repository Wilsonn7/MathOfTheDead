package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.BuildConfig
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.db.CustomLevelEntity
import com.example.mobiletechnologysolution.db.CustomLevelRepository
import com.example.mobiletechnologysolution.db.FriendLevelEntity
import com.example.mobiletechnologysolution.db.SupabaseApiHelper
import com.example.mobiletechnologysolution.graphics.MenuBackground
import com.example.mobiletechnologysolution.utils.ShareCodeGenerator
import com.example.mobiletechnologysolution.utils.StepTrace

/**
 * Custom Level Manager CRUD Screen V2.
 * Features 2 distinct sections: "--- LEVEL SAYA ---" and "--- LEVEL TEMAN ---".
 * Manages account-scoped friend levels from Supabase friend_levels table with zero touch freeze risk.
 */
class CustomLevelManagerScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    private val menuBackground = MenuBackground()
    private val levelRepo: CustomLevelRepository = game.customLevelRepository
    private val currentUser = game.userRepository.getCurrentUser()

    private val listTable = Table()
    private val statusLabel: Label
    private val friendStatusLabel: Label
    private val cloudIconLabel: Label
    private val backBtn: TextButton

    private var currentOwnLevels: List<CustomLevelEntity> = emptyList()
    private var currentFriendLevels: List<FriendLevelEntity> = emptyList()

    init {
        screenName = "CUSTOM LEVEL MANAGER SCREEN"
        StepTrace.log("2. constructor layar dibuat")

        val rootTable = Table()
        rootTable.setFillParent(true)

        // Top-Left Back Button
        backBtn = TextButton("< BACK", game.uiStyleFactory.skin)
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                game.screenManager.showMainMenu()
            }
        })

        // ASCII Cloud Icon Status ([☁ OK], [☁ --], [☁ ERR])
        cloudIconLabel = Label("[☁ --]", game.uiStyleFactory.skin)
        cloudIconLabel.setFontScale(1.2f)
        cloudIconLabel.setColor(Color.LIGHT_GRAY)
        cloudIconLabel.isVisible = GameConfig.SHOW_DEBUG_OVERLAY

        val topBar = Table()
        topBar.add(backBtn).size(120f, 48f).left().expandX()
        topBar.add(cloudIconLabel).right().padRight(15f)

        // Real Gradle BuildConfig BUILD_TIME Stamp (Shown ONLY if SHOW_DIAGNOSTICS is true)
        if (GameConfig.SHOW_DIAGNOSTICS) {
            val buildStampLabel = Label("BUILD ${BuildConfig.BUILD_TIME}", game.uiStyleFactory.skin)
            buildStampLabel.setFontScale(0.85f)
            buildStampLabel.setColor(Color.YELLOW)
            topBar.add(buildStampLabel).right().padRight(15f)
        }

        val header = Label("CUSTOM LEVELS MANAGER (${currentUser?.username ?: "Guest"})", game.uiStyleFactory.skin, "title")
        header.setFontScale(1.6f)
        header.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        friendStatusLabel = Label("TEMAN: fetch belum dipanggil", game.uiStyleFactory.skin)
        friendStatusLabel.setFontScale(0.95f)
        friendStatusLabel.setColor(Color.LIGHT_GRAY)
        friendStatusLabel.isVisible = GameConfig.SHOW_DEBUG_OVERLAY

        statusLabel = Label("", game.uiStyleFactory.skin)
        statusLabel.setFontScale(1.1f)
        statusLabel.setColor(Color.RED)

        val createBtn = TextButton("+ BUAT LEVEL KUSTOM", game.uiStyleFactory.skin, "green")
        createBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                StepTrace.log("6. tombol buat level ditekan")
                game.screenManager.showCreateCustomLevel(null)
            }
        })

        val enterCodeBtn = TextButton("MASUKKAN KODE", game.uiStyleFactory.skin)
        enterCodeBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                promptEnterShareCode()
            }
        })

        val actionBar = Table()
        actionBar.add(createBtn).size(220f, 48f).padRight(10f)
        actionBar.add(enterCodeBtn).size(180f, 48f)

        val scrollPane = ScrollPane(listTable, game.uiStyleFactory.skin)
        scrollPane.setFadeScrollBars(false)

        rootTable.add(topBar).fillX().padTop(10f).padLeft(15f).row()
        rootTable.add(header).top().padTop(5f).padBottom(2f).row()
        rootTable.add(actionBar).center().padBottom(3f).row()
        rootTable.add(friendStatusLabel).center().padBottom(3f).row()
        rootTable.add(statusLabel).padBottom(5f).row()
        rootTable.add(scrollPane).expand().fill().padBottom(10f).row()

        stage.addActor(rootTable)

        // Handle Android Back Key / ESC key
        val backKeyProcessor = object : InputAdapter() {
            override fun keyDown(keycode: Int): Boolean {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    game.screenManager.showMainMenu()
                    return true
                }
                return false
            }
        }
        inputMultiplexer.clear()
        inputMultiplexer.addProcessor(stage)
        inputMultiplexer.addProcessor(backKeyProcessor)

        loadCustomLevels()
    }

    private fun postToRenderThread(runnable: () -> Unit) {
        try {
            Gdx.app.postRunnable(runnable)
        } catch (_: Throwable) {
            runnable()
        }
    }

    private fun updateCloudSyncIcon(status: String, color: Color) {
        postToRenderThread {
            cloudIconLabel.setText(status)
            cloudIconLabel.setColor(color)
        }
    }

    private fun loadCustomLevels() {
        val user = currentUser
        if (user == null) {
            friendStatusLabel.setText("TEMAN: fetch tidak dipanggil (user id = null)")
            return
        }

        StepTrace.log("5. data lokal dimuat")

        // 1. Load Local Own Levels
        levelRepo.getCustomLevelsForUser(user.id) { localLevels ->
            postToRenderThread {
                currentOwnLevels = localLevels
                renderCombinedSections()
            }
        }

        // 2. Resolve remote user ID independently for cloud operations
        SupabaseApiHelper.fetchRemoteUserId(user.username) { remoteUserId ->
            val targetOwnerId = remoteUserId ?: user.id

            // 3. Fetch Friend Levels INDEPENDENTLY (un-nested!)
            Gdx.app?.log("FriendLevels", "Triggering fetchFriendLevelsForUser for user_id=$targetOwnerId")
            SupabaseApiHelper.fetchFriendLevelsForUser(targetOwnerId) { friendSuccess, httpCode, friendMsg, friendLevelsList ->
                postToRenderThread {
                    if (friendSuccess) {
                        currentFriendLevels = friendLevelsList
                        friendStatusLabel.setText("TEMAN: GET HTTP $httpCode, ${friendLevelsList.size} level")
                        friendStatusLabel.setColor(Color.CYAN)
                        Gdx.app?.log("FriendLevels", "Rendered ${friendLevelsList.size} friend level cards onto UI")
                    } else {
                        friendStatusLabel.setText("TEMAN: GET HTTP $httpCode ($friendMsg)")
                        friendStatusLabel.setColor(Color.RED)
                        Gdx.app?.error("FriendLevels", "Fetch friend levels failed HTTP $httpCode: $friendMsg")
                    }
                    renderCombinedSections()
                }
            }

            // 4. Cloud Sync for Own Levels (if enabled)
            if (GameConfig.CUSTOM_LEVEL_CLOUD_SYNC) {
                updateCloudSyncIcon("[☁ ...]", Color.YELLOW)
                SupabaseApiHelper.fetchRemoteCustomLevels(targetOwnerId) { isSuccess, _, remoteLevels ->
                    if (isSuccess) {
                        val remoteTitles = remoteLevels.map { it.title.trim() }.toSet()
                        val unsyncedLocal = currentOwnLevels.filter { it.title.trim() !in remoteTitles }

                        if (unsyncedLocal.isNotEmpty()) {
                            for (unLvl in unsyncedLocal) {
                                game.customLevelRepository.getQuestionsForCustomLevel(unLvl.id) { unQs ->
                                    postToRenderThread {
                                        SupabaseApiHelper.syncCustomLevel(unLvl, unQs, targetOwnerId) { _, _, _ ->
                                            updateCloudSyncIcon("[☁ OK]", Color.GREEN)
                                        }
                                    }
                                }
                            }
                        } else {
                            updateCloudSyncIcon("[☁ OK]", Color.GREEN)
                        }
                    } else {
                        updateCloudSyncIcon("[☁ ERR]", Color.RED)
                    }
                }
            } else {
                updateCloudSyncIcon("[☁ --]", Color.LIGHT_GRAY)
            }
        }
    }

    private fun renderCombinedSections() {
        listTable.clear()
        listTable.defaults().pad(6f).fillX()

        // --- SECTION 1: LEVEL SAYA ---
        val ownHeader = Label("--- LEVEL SAYA ---", game.uiStyleFactory.skin, "title")
        ownHeader.setFontScale(1.1f)
        ownHeader.setColor(1.0f, 0.8f, 0.2f, 1.0f)
        listTable.add(ownHeader).left().padTop(5f).padBottom(5f).row()

        if (currentOwnLevels.isEmpty()) {
            val emptyOwn = Label("Belum ada Level Kustom. Klik '+ BUAT LEVEL KUSTOM'!", game.uiStyleFactory.skin)
            emptyOwn.setColor(Color.LIGHT_GRAY)
            listTable.add(emptyOwn).center().padBottom(10f).row()
        } else {
            for (lvl in currentOwnLevels) {
                val rowTable = Table()
                rowTable.background = game.uiStyleFactory.drawable("panel-bg")
                rowTable.pad(10f)

                val themeName = GameConfig.getLevelInfo(lvl.themeLevel).title.substringAfter(": ")
                val codeStr = if (lvl.shareCode.isNotEmpty()) " | KODE: ${lvl.shareCode}" else ""

                val infoL = Label("${lvl.title} (${lvl.questionCount} Soal - Map L${lvl.themeLevel}: $themeName$codeStr) - Best: ${lvl.bestScore} PTS", game.uiStyleFactory.skin)
                infoL.setFontScale(1.05f)
                infoL.setColor(Color.WHITE)

                val playBtn = TextButton("PLAY", game.uiStyleFactory.skin, "green")
                playBtn.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        if (lvl.questionCount < 1) {
                            statusLabel.setText("Butuh minimal 1 soal.")
                            statusLabel.setColor(Color.RED)
                            game.audioManager.playWrong()
                            return
                        }
                        game.audioManager.playClick()
                        game.screenManager.showCustomGame(lvl)
                    }
                })

                val editBtn = TextButton("EDIT", game.uiStyleFactory.skin)
                editBtn.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        game.audioManager.playClick()
                        game.screenManager.showCreateCustomLevel(lvl)
                    }
                })

                val deleteBtn = TextButton("HAPUS", game.uiStyleFactory.skin)
                deleteBtn.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        game.audioManager.playClick()
                        deleteOwnLevel(lvl)
                    }
                })

                val copyCodeBtn = TextButton("SALIN", game.uiStyleFactory.skin)
                copyCodeBtn.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        if (lvl.shareCode.isNotEmpty()) {
                            game.audioManager.playClick()
                            Gdx.app.clipboard.contents = lvl.shareCode
                            statusLabel.setText("Kode '${lvl.shareCode}' disalin ke clipboard!")
                            statusLabel.setColor(Color.GREEN)
                        }
                    }
                })

                val btnGroup = Table()
                btnGroup.defaults().pad(3f).size(70f, 38f)
                btnGroup.add(playBtn)
                btnGroup.add(editBtn)
                btnGroup.add(deleteBtn)
                if (lvl.shareCode.isNotEmpty()) {
                    btnGroup.add(copyCodeBtn)
                }

                rowTable.add(infoL).left().expandX()
                rowTable.add(btnGroup).right()

                listTable.add(rowTable).row()
            }
        }

        // --- SECTION 2: LEVEL TEMAN ---
        val friendHeader = Label("--- LEVEL TEMAN ---", game.uiStyleFactory.skin, "title")
        friendHeader.setFontScale(1.1f)
        friendHeader.setColor(0.3f, 0.8f, 1.0f, 1.0f)
        listTable.add(friendHeader).left().padTop(15f).padBottom(5f).row()

        if (currentFriendLevels.isEmpty()) {
            val emptyFriend = Label("Belum ada Level Teman. Klik MASUKKAN KODE!", game.uiStyleFactory.skin)
            emptyFriend.setColor(Color.LIGHT_GRAY)
            listTable.add(emptyFriend).center().padBottom(10f).row()
        } else {
            for (flvl in currentFriendLevels) {
                val rowTable = Table()
                rowTable.background = game.uiStyleFactory.drawable("panel-bg")
                rowTable.pad(10f)

                val customLvl = flvl.customLevel
                if (customLvl == null) {
                    val deletedL = Label("Level ini sudah dihapus oleh pembuatnya (Kode Level ID: ${flvl.levelId})", game.uiStyleFactory.skin)
                    deletedL.setColor(Color.RED)

                    val removeLinkBtn = TextButton("HAPUS", game.uiStyleFactory.skin)
                    removeLinkBtn.addListener(object : ClickListener() {
                        override fun clicked(event: InputEvent?, x: Float, y: Float) {
                            game.audioManager.playClick()
                            removeFriendLevelLink(flvl.userId, flvl.levelId)
                        }
                    })

                    rowTable.add(deletedL).left().expandX()
                    rowTable.add(removeLinkBtn).right().size(80f, 38f)
                } else {
                    val themeName = GameConfig.getLevelInfo(customLvl.themeLevel).title.substringAfter(": ")
                    val creatorStr = "oleh ${customLvl.creatorUsername}"
                    val codeStr = if (customLvl.shareCode.isNotEmpty()) " | KODE: ${customLvl.shareCode}" else ""

                    val infoL = Label("${customLvl.title} ($creatorStr) - ${customLvl.questionCount} Soal - Map L${customLvl.themeLevel}: $themeName$codeStr - Best: ${flvl.bestScore} PTS", game.uiStyleFactory.skin)
                    infoL.setFontScale(1.05f)
                    infoL.setColor(Color.CYAN)

                    val playBtn = TextButton("PLAY", game.uiStyleFactory.skin, "green")
                    playBtn.addListener(object : ClickListener() {
                        override fun clicked(event: InputEvent?, x: Float, y: Float) {
                            if (customLvl.questionCount <= 0) {
                                statusLabel.setText("Level ini belum punya soal.")
                                statusLabel.setColor(Color.RED)
                                game.audioManager.playWrong()
                                return
                            }
                            game.audioManager.playClick()
                            statusLabel.setText("MEMUAT SOAL LEVEL TEMAN...")
                            statusLabel.setColor(Color.YELLOW)

                            SupabaseApiHelper.fetchCustomLevelByShareCode(customLvl.shareCode) { success, msg, _, questions ->
                                postToRenderThread {
                                    if (success && questions.isNotEmpty()) {
                                        val fullFriendLevel = flvl.copy(questions = questions)
                                        game.screenManager.showFriendGame(fullFriendLevel)
                                    } else {
                                        statusLabel.setText(msg.ifEmpty { "Level ini belum punya soal." })
                                        statusLabel.setColor(Color.RED)
                                        game.audioManager.playWrong()
                                    }
                                }
                            }
                        }
                    })

                    val removeLinkBtn = TextButton("HAPUS", game.uiStyleFactory.skin)
                    removeLinkBtn.addListener(object : ClickListener() {
                        override fun clicked(event: InputEvent?, x: Float, y: Float) {
                            game.audioManager.playClick()
                            removeFriendLevelLink(flvl.userId, flvl.levelId)
                        }
                    })

                    val copyCodeBtn = TextButton("SALIN", game.uiStyleFactory.skin)
                    copyCodeBtn.addListener(object : ClickListener() {
                        override fun clicked(event: InputEvent?, x: Float, y: Float) {
                            if (customLvl.shareCode.isNotEmpty()) {
                                game.audioManager.playClick()
                                Gdx.app.clipboard.contents = customLvl.shareCode
                                statusLabel.setText("Kode '${customLvl.shareCode}' disalin!")
                                statusLabel.setColor(Color.GREEN)
                            }
                        }
                    })

                    val btnGroup = Table()
                    btnGroup.defaults().pad(3f).size(70f, 38f)
                    btnGroup.add(playBtn)
                    btnGroup.add(removeLinkBtn)
                    if (customLvl.shareCode.isNotEmpty()) {
                        btnGroup.add(copyCodeBtn)
                    }

                    rowTable.add(infoL).left().expandX()
                    rowTable.add(btnGroup).right()
                }

                listTable.add(rowTable).row()
            }
        }
    }

    private fun promptEnterShareCode() {
        val user = currentUser ?: return

        Gdx.input.getTextInput(object : Input.TextInputListener {
            override fun input(codeStr: String) {
                postToRenderThread {
                    val code = codeStr.trim().uppercase()
                    if (!ShareCodeGenerator.isValid(code)) {
                        statusLabel.setText("Kode '$code' tidak valid! Harus 6 karakter alfanumerik.")
                        statusLabel.setColor(Color.RED)
                        game.audioManager.playWrong()
                        return@postToRenderThread
                    }

                    statusLabel.setText("MENCARI LEVEL KODE '$code'...")
                    statusLabel.setColor(Color.YELLOW)

                    // Lookup custom level from Supabase by share_code
                    SupabaseApiHelper.fetchCustomLevelByShareCode(code) { success, msg, customLevel, _ ->
                        postToRenderThread {
                            if (success && customLevel != null) {
                                // Resolve user's remote cloud ID for friend_levels user_id FK
                                SupabaseApiHelper.fetchRemoteUserId(user.username) { remoteUserId ->
                                    val targetUserId = remoteUserId ?: user.id

                                    SupabaseApiHelper.addFriendLevel(targetUserId, customLevel.id) { addSuccess, addMsg ->
                                        postToRenderThread {
                                            if (addSuccess) {
                                                game.audioManager.playCorrect()
                                                statusLabel.setText("Level '${customLevel.title}' berhasil ditambahkan ke Level Teman!")
                                                statusLabel.setColor(Color.GREEN)
                                                loadCustomLevels()
                                            } else {
                                                game.audioManager.playWrong()
                                                statusLabel.setText(addMsg)
                                                statusLabel.setColor(Color.RED)
                                            }
                                        }
                                    }
                                }
                            } else {
                                game.audioManager.playWrong()
                                statusLabel.setText(msg.ifEmpty { "Kode '$code' tidak ditemukan!" })
                                statusLabel.setColor(Color.RED)
                            }
                        }
                    }
                }
            }

            override fun canceled() {
            }
        }, "MASUKKAN KODE LEVEL", "", "Ketik 6 karakter kode level...")
    }

    private fun deleteOwnLevel(lvl: CustomLevelEntity) {
        val user = currentUser ?: return

        Gdx.input.getTextInput(object : Input.TextInputListener {
            override fun input(inputStr: String) {
                postToRenderThread {
                    if (inputStr.trim().equals("YA", ignoreCase = true)) {
                        statusLabel.setText("MENGHAPUS LEVEL...")
                        statusLabel.setColor(Color.YELLOW)

                        levelRepo.deleteCustomLevel(lvl.id, user.id) { success, msg ->
                            postToRenderThread {
                                if (success) {
                                    game.audioManager.playCorrect()
                                    statusLabel.setText("Level dihapus dari cloud!")
                                    statusLabel.setColor(Color.GREEN)
                                    loadCustomLevels()
                                } else {
                                    game.audioManager.playWrong()
                                    statusLabel.setText("GAGAL: $msg")
                                    statusLabel.setColor(Color.RED)
                                }
                            }
                        }
                    } else {
                        statusLabel.setText("Penghapusan level dibatalkan.")
                        statusLabel.setColor(Color.LIGHT_GRAY)
                    }
                }
            }

            override fun canceled() {
            }
        }, "HAPUS LEVEL SAYA?", "", "Yakin hapus level ini? Level akan hilang untuk semua pemain. (Ketik YA)")
    }

    private fun removeFriendLevelLink(userId: Long, levelId: Long) {
        statusLabel.setText("MENGHAPUS LEVEL TEMAN...")
        statusLabel.setColor(Color.YELLOW)

        SupabaseApiHelper.removeFriendLevel(userId, levelId) { success, msg ->
            postToRenderThread {
                if (success) {
                    game.audioManager.playCorrect()
                    statusLabel.setText("Level Teman dihapus dari daftar!")
                    statusLabel.setColor(Color.GREEN)
                    loadCustomLevels()
                } else {
                    game.audioManager.playWrong()
                    statusLabel.setText("GAGAL: $msg")
                    statusLabel.setColor(Color.RED)
                }
            }
        }
    }

    override fun show() {
        super.show()
        StepTrace.log("3. show() dipanggil")
        inputMultiplexer.clear()
        inputMultiplexer.addProcessor(stage)
        StepTrace.log("4. input processor terpasang")
        loadCustomLevels()
    }

    override fun render(delta: Float) {
        viewport.apply()
        game.spriteBatch.projectionMatrix = viewport.camera.combined
        game.spriteBatch.begin()
        menuBackground.updateAndRender(game.spriteBatch, viewport.worldWidth, viewport.worldHeight, delta)
        game.spriteBatch.end()

        stage.act(delta)
        stage.draw()

        if (GameConfig.SHOW_DIAGNOSTICS) {
            renderDiagnosticOverlay()
        }
    }

    override fun dispose() {
        menuBackground.dispose()
        super.dispose()
    }
}
