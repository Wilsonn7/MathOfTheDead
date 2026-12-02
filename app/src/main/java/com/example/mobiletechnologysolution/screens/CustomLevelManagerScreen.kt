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
import com.example.mobiletechnologysolution.ui.UiPalette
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

        val skin = game.uiStyleFactory.skin
        val dim = com.example.mobiletechnologysolution.ui.UiKit.scrim(skin, 0.72f)
        dim.touchable = com.badlogic.gdx.scenes.scene2d.Touchable.disabled
        stage.addActor(dim)

        val rootTable = Table()
        rootTable.setFillParent(true)
        rootTable.top().pad(20f, 24f, 24f, 24f)

        backBtn = TextButton("", skin, "secondary")
        backBtn.clearChildren()
        backBtn.add(com.badlogic.gdx.scenes.scene2d.ui.Image(skin.getDrawable("back-icon")).also { it.color = Color(UiPalette.CHALK) }).size(40f)
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                game.screenManager.showMainMenu()
            }
        })

        cloudIconLabel = Label("[☁ --]", skin, "caption")
        cloudIconLabel.isVisible = GameConfig.SHOW_DEBUG_OVERLAY

        val createBtn = TextButton("Buat level", skin, "primary-small")
        iconize(createBtn, "plus-icon")
        createBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                StepTrace.log("6. tombol buat level ditekan")
                game.screenManager.showCreateCustomLevel(null)
            }
        })

        val enterCodeBtn = TextButton("Masukkan kode", skin, "secondary-small")
        iconize(enterCodeBtn, "key-icon")
        enterCodeBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                promptEnterShareCode()
            }
        })

        val topBar = Table()
        topBar.add(backBtn).size(96f).padRight(24f)
        topBar.add(Label("LEVEL KUSTOM", skin, "h2")).left().expandX()
        topBar.add(cloudIconLabel).padRight(12f)
        if (GameConfig.SHOW_DIAGNOSTICS) {
            topBar.add(Label("BUILD ${BuildConfig.BUILD_TIME}", skin, "caption")).padRight(12f)
        }
        topBar.add(enterCodeBtn).height(96f).padRight(12f)
        topBar.add(createBtn).height(96f)

        friendStatusLabel = Label("TEMAN: fetch belum dipanggil", skin, "caption")
        friendStatusLabel.isVisible = GameConfig.SHOW_DEBUG_OVERLAY

        statusLabel = Label("", skin, "body")
        statusLabel.color = Color(UiPalette.SALAH)

        val scrollPane = ScrollPane(listTable, skin)
        scrollPane.setFadeScrollBars(false)
        scrollPane.setScrollingDisabled(true, false)

        rootTable.add(topBar).growX().height(96f).row()
        rootTable.add(friendStatusLabel).left().row()
        rootTable.add(statusLabel).left().padTop(4f).row()
        rootTable.add(scrollPane).grow().padTop(8f).row()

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
            // Guest: explain why the list is empty and offer to sign in
            listTable.clear()
            listTable.top()
            val guest = emptyState("grid-icon", "Masuk dulu untuk membuat level", "Level kustom disimpan di akunmu dan bisa dibagikan ke teman lewat kode.")
            listTable.add(guest).growX().padTop(30f).row()
            val loginBtn = TextButton("Masuk sekarang", game.uiStyleFactory.skin, "primary")
            loginBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    game.screenManager.showLogin()
                }
            })
            listTable.add(loginBtn).width(360f).height(96f).padTop(16f)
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
                        friendStatusLabel.color = Color(UiPalette.CHALK_2)
                        Gdx.app?.log("FriendLevels", "Rendered ${friendLevelsList.size} friend level cards onto UI")
                    } else {
                        friendStatusLabel.setText("TEMAN: GET HTTP $httpCode ($friendMsg)")
                        friendStatusLabel.color = Color(UiPalette.SALAH)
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

    private fun iconize(button: TextButton, icon: String) {
        val label = button.label
        button.clearChildren()
        val img = com.badlogic.gdx.scenes.scene2d.ui.Image(game.uiStyleFactory.skin.getDrawable(icon))
        img.color = Color(button.style.fontColor)
        button.add(img).size(30f).padRight(12f)
        button.add(label)
        button.pad(0f, 24f, 0f, 28f)
    }

    private fun rowInfo(title: String, detail: String): Table {
        val skin = game.uiStyleFactory.skin
        val t = Table()
        val titleL = Label(title, skin, "h3")
        titleL.setEllipsis(true)
        val detailL = Label(detail, skin, "label")
        detailL.setWrap(true)
        t.add(titleL).left().growX().minWidth(0f).row()
        t.add(detailL).left().growX()
        return t
    }

    private fun emptyState(icon: String, title: String, text: String): Table {
        val skin = game.uiStyleFactory.skin
        val t = Table()
        t.background = skin.getDrawable("panel-bg")
        t.pad(24f)
        val img = com.badlogic.gdx.scenes.scene2d.ui.Image(skin.getDrawable(icon))
        img.color = Color(UiPalette.CHALK_3)
        t.add(img).size(64f).padRight(22f)
        val col = Table()
        col.add(Label(title, skin, "h3")).left().row()
        val body = Label(text, skin, "body-dim")
        body.setWrap(true)
        col.add(body).left().growX()
        t.add(col).growX().left()
        return t
    }

    private fun renderCombinedSections() {
        listTable.clear()
        listTable.top()
        listTable.defaults().growX().padBottom(10f)

        // --- SECTION 1: LEVEL SAYA ---
        val ownHeader = Label("LEVEL BUATANKU", game.uiStyleFactory.skin, "label")
        listTable.add(ownHeader).left().padTop(4f).padBottom(4f).row()

        if (currentOwnLevels.isEmpty()) {
            listTable.add(emptyState("grid-icon", "Belum ada level", "Tekan \"Buat level\", pilih peta dan soal dari bank soalmu.")).growX().padBottom(10f).row()
        } else {
            for (lvl in currentOwnLevels) {
                val rowTable = Table()
                rowTable.background = game.uiStyleFactory.drawable("panel-bg")
                rowTable.pad(12f, 26f, 12f, 14f)

                val themeName = GameConfig.getLevelInfo(lvl.themeLevel).title.substringAfter(": ")
                val codeStr = if (lvl.shareCode.isNotEmpty()) " · Kode: ${lvl.shareCode}" else ""

                val infoL = rowInfo(lvl.title, "${lvl.questionCount} soal · Peta: $themeName$codeStr · Skor terbaik: ${lvl.bestScore}")

                val playBtn = TextButton("Main", game.uiStyleFactory.skin, "primary-small")
                playBtn.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        if (lvl.questionCount < 1) {
                            statusLabel.setText("Butuh minimal 1 soal.")
                            statusLabel.color = Color(UiPalette.SALAH)
                            game.audioManager.playWrong()
                            return
                        }
                        game.audioManager.playClick()
                        game.screenManager.showCustomGame(lvl)
                    }
                })

                val editBtn = TextButton("Ubah", game.uiStyleFactory.skin, "secondary-small")
                editBtn.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        game.audioManager.playClick()
                        game.screenManager.showCreateCustomLevel(lvl)
                    }
                })

                val deleteBtn = TextButton("Hapus", game.uiStyleFactory.skin, "ghost").also { it.label.color = Color(UiPalette.SALAH) }
                deleteBtn.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        game.audioManager.playClick()
                        deleteOwnLevel(lvl)
                    }
                })

                val copyCodeBtn = TextButton("Salin kode", game.uiStyleFactory.skin, "ghost")
                copyCodeBtn.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        if (lvl.shareCode.isNotEmpty()) {
                            game.audioManager.playClick()
                            Gdx.app.clipboard.contents = lvl.shareCode
                            statusLabel.setText("Kode '${lvl.shareCode}' disalin ke clipboard!")
                            statusLabel.color = Color(UiPalette.BENAR)
                        }
                    }
                })

                val btnGroup = Table()
                btnGroup.defaults().padLeft(10f).height(92f).minWidth(130f)
                btnGroup.add(playBtn)
                btnGroup.add(editBtn)
                btnGroup.add(deleteBtn)
                if (lvl.shareCode.isNotEmpty()) {
                    btnGroup.add(copyCodeBtn)
                }

                rowTable.add(infoL).left().expandX().fillX().minWidth(0f)
                rowTable.add(btnGroup).right()

                listTable.add(rowTable).row()
            }
        }

        // --- SECTION 2: LEVEL TEMAN ---
        val friendHeader = Label("LEVEL TEMAN", game.uiStyleFactory.skin, "label")
        listTable.add(friendHeader).left().padTop(16f).padBottom(4f).row()

        if (currentFriendLevels.isEmpty()) {
            listTable.add(emptyState("key-icon", "Belum ada level teman", "Minta kode dari temanmu, lalu tekan \"Masukkan kode\".")).growX().padBottom(10f).row()
        } else {
            for (flvl in currentFriendLevels) {
                val rowTable = Table()
                rowTable.background = game.uiStyleFactory.drawable("panel-bg")
                rowTable.pad(12f, 26f, 12f, 14f)

                val customLvl = flvl.customLevel
                if (customLvl == null) {
                    val deletedL = rowInfo("Level sudah dihapus", "Pembuatnya menghapus level ini (ID ${flvl.levelId}).")

                    val removeLinkBtn = TextButton("Hapus", game.uiStyleFactory.skin, "ghost").also { it.label.color = Color(UiPalette.SALAH) }
                    removeLinkBtn.addListener(object : ClickListener() {
                        override fun clicked(event: InputEvent?, x: Float, y: Float) {
                            game.audioManager.playClick()
                            removeFriendLevelLink(flvl.userId, flvl.levelId)
                        }
                    })

                    rowTable.add(deletedL).left().expandX().fillX().minWidth(0f)
                    rowTable.add(removeLinkBtn).right().height(92f).minWidth(130f)
                } else {
                    val themeName = GameConfig.getLevelInfo(customLvl.themeLevel).title.substringAfter(": ")
                    val creatorStr = "oleh ${customLvl.creatorUsername}"
                    val codeStr = if (customLvl.shareCode.isNotEmpty()) " · Kode: ${customLvl.shareCode}" else ""

                    val infoL = rowInfo(customLvl.title, "$creatorStr · ${customLvl.questionCount} soal · Peta: $themeName$codeStr · Skor terbaik: ${flvl.bestScore}")

                    val playBtn = TextButton("Main", game.uiStyleFactory.skin, "primary-small")
                    playBtn.addListener(object : ClickListener() {
                        override fun clicked(event: InputEvent?, x: Float, y: Float) {
                            if (customLvl.questionCount <= 0) {
                                statusLabel.setText("Level ini belum punya soal.")
                                statusLabel.color = Color(UiPalette.SALAH)
                                game.audioManager.playWrong()
                                return
                            }
                            game.audioManager.playClick()
                            statusLabel.setText("Memuat soal level teman…")
                            statusLabel.color = Color(UiPalette.KUNING)

                            SupabaseApiHelper.fetchCustomLevelByShareCode(customLvl.shareCode) { success, msg, _, questions ->
                                postToRenderThread {
                                    if (success && questions.isNotEmpty()) {
                                        val fullFriendLevel = flvl.copy(questions = questions)
                                        game.screenManager.showFriendGame(fullFriendLevel)
                                    } else {
                                        statusLabel.setText(msg.ifEmpty { "Level ini belum punya soal." })
                                        statusLabel.color = Color(UiPalette.SALAH)
                                        game.audioManager.playWrong()
                                    }
                                }
                            }
                        }
                    })

                    val removeLinkBtn = TextButton("Hapus", game.uiStyleFactory.skin, "ghost").also { it.label.color = Color(UiPalette.SALAH) }
                    removeLinkBtn.addListener(object : ClickListener() {
                        override fun clicked(event: InputEvent?, x: Float, y: Float) {
                            game.audioManager.playClick()
                            removeFriendLevelLink(flvl.userId, flvl.levelId)
                        }
                    })

                    val copyCodeBtn = TextButton("Salin kode", game.uiStyleFactory.skin, "ghost")
                    copyCodeBtn.addListener(object : ClickListener() {
                        override fun clicked(event: InputEvent?, x: Float, y: Float) {
                            if (customLvl.shareCode.isNotEmpty()) {
                                game.audioManager.playClick()
                                Gdx.app.clipboard.contents = customLvl.shareCode
                                statusLabel.setText("Kode '${customLvl.shareCode}' disalin!")
                                statusLabel.color = Color(UiPalette.BENAR)
                            }
                        }
                    })

                    val btnGroup = Table()
                    btnGroup.defaults().padLeft(10f).height(92f).minWidth(130f)
                    btnGroup.add(playBtn)
                    btnGroup.add(removeLinkBtn)
                    if (customLvl.shareCode.isNotEmpty()) {
                        btnGroup.add(copyCodeBtn)
                    }

                    rowTable.add(infoL).left().expandX().fillX().minWidth(0f)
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
                        statusLabel.color = Color(UiPalette.SALAH)
                        game.audioManager.playWrong()
                        return@postToRenderThread
                    }

                    statusLabel.setText("MENCARI LEVEL KODE '$code'...")
                    statusLabel.color = Color(UiPalette.KUNING)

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
                                                statusLabel.color = Color(UiPalette.BENAR)
                                                loadCustomLevels()
                                            } else {
                                                game.audioManager.playWrong()
                                                statusLabel.setText(addMsg)
                                                statusLabel.color = Color(UiPalette.SALAH)
                                            }
                                        }
                                    }
                                }
                            } else {
                                game.audioManager.playWrong()
                                statusLabel.setText(msg.ifEmpty { "Kode '$code' tidak ditemukan!" })
                                statusLabel.color = Color(UiPalette.SALAH)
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
                        statusLabel.color = Color(UiPalette.KUNING)

                        levelRepo.deleteCustomLevel(lvl.id, user.id) { success, msg ->
                            postToRenderThread {
                                if (success) {
                                    game.audioManager.playCorrect()
                                    statusLabel.setText("Level dihapus dari cloud!")
                                    statusLabel.color = Color(UiPalette.BENAR)
                                    loadCustomLevels()
                                } else {
                                    game.audioManager.playWrong()
                                    statusLabel.setText("GAGAL: $msg")
                                    statusLabel.color = Color(UiPalette.SALAH)
                                }
                            }
                        }
                    } else {
                        statusLabel.setText("Penghapusan level dibatalkan.")
                        statusLabel.color = Color(UiPalette.CHALK_3)
                    }
                }
            }

            override fun canceled() {
            }
        }, "HAPUS LEVEL SAYA?", "", "Yakin hapus level ini? Level akan hilang untuk semua pemain. (Ketik YA)")
    }

    private fun removeFriendLevelLink(userId: Long, levelId: Long) {
        statusLabel.setText("MENGHAPUS LEVEL TEMAN...")
        statusLabel.color = Color(UiPalette.KUNING)

        SupabaseApiHelper.removeFriendLevel(userId, levelId) { success, msg ->
            postToRenderThread {
                if (success) {
                    game.audioManager.playCorrect()
                    statusLabel.setText("Level Teman dihapus dari daftar!")
                    statusLabel.color = Color(UiPalette.BENAR)
                    loadCustomLevels()
                } else {
                    game.audioManager.playWrong()
                    statusLabel.setText("GAGAL: $msg")
                    statusLabel.color = Color(UiPalette.SALAH)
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
