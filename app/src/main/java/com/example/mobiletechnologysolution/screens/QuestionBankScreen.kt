package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.ui.TextField
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.db.QuestionEntity
import com.example.mobiletechnologysolution.db.QuestionRepository
import com.example.mobiletechnologysolution.db.SupabaseApiHelper
import com.example.mobiletechnologysolution.graphics.MenuBackground
import com.example.mobiletechnologysolution.ui.QuestionEditorOverlay
import com.example.mobiletechnologysolution.ui.UiKit
import com.example.mobiletechnologysolution.ui.UiPalette

/**
 * Question Bank CRUD Screen displaying questions owned by logged-in user.
 * Displays on-screen cloud sync status ("SYNC OK N soal" or "SYNC GAGAL HTTP <code>")
 * and handles one-time legacy local question sync to Supabase.
 */
class QuestionBankScreen(game: MathOfTheDeadGame) : BaseScreen(game) {

    private val menuBackground = MenuBackground()
    private val qRepo: QuestionRepository = game.questionRepository
    private val currentUser = game.userRepository.getCurrentUser()

    private val listTable = Table()
    private val searchField: TextField
    private val statusLabel: Label
    private val syncStatusLabel: Label
    private val backBtn: TextButton

    private var editorOverlay: QuestionEditorOverlay? = null

    init {
        screenName = "QUESTION BANK SCREEN"

        val skin = game.uiStyleFactory.skin
        stage.addActor(UiKit.scrim(skin, 0.72f).also { it.touchable = com.badlogic.gdx.scenes.scene2d.Touchable.disabled })

        val rootTable = Table()
        rootTable.setFillParent(true)
        rootTable.top().pad(20f, UiKit.MARGIN, UiKit.MARGIN, UiKit.MARGIN)

        backBtn = TextButton("", skin, "secondary")
        backBtn.clearChildren()
        backBtn.add(Image(skin.getDrawable("back-icon")).also { it.color = Color(UiPalette.CHALK) }).size(40f)
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                game.screenManager.showMainMenu()
            }
        })

        syncStatusLabel = Label(friendlySync(SupabaseApiHelper.lastQuestionsSyncStatus), skin, "label")
        val syncChip = Table()
        syncChip.background = skin.getDrawable("chip-bg")
        syncChip.pad(0f, 20f, 0f, 20f)
        syncChip.add(syncStatusLabel)

        val topBar = Table()
        topBar.add(backBtn).size(UiKit.TOUCH).padRight(24f)
        topBar.add(Label("BANK SOAL", skin, "h2")).left().expandX()
        if (currentUser != null) topBar.add(syncChip).height(72f)

        searchField = TextField("", skin)
        searchField.messageText = "Cari soal…"

        val addBtn = TextButton("Tambah soal", skin, "primary")
        withIcon(addBtn, "plus-icon")
        addBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                openQuestionEditor(null)
            }
        })

        statusLabel = Label("", skin, "body")
        statusLabel.color = Color(UiPalette.SALAH)

        val actionBar = Table()
        actionBar.add(searchField).growX().height(92f).padRight(16f)
        actionBar.add(addBtn).height(92f).minWidth(280f)

        val scrollPane = ScrollPane(listTable, skin)
        scrollPane.setFadeScrollBars(false)
        scrollPane.setScrollingDisabled(true, false)

        rootTable.add(topBar).growX().height(UiKit.TOUCH).row()

        if (currentUser == null) {
            val guestTable = UiKit.panel(skin, 32f, 40f)
            val icon = Image(skin.getDrawable("book-icon")); icon.color = Color(UiPalette.CHALK_3)
            guestTable.add(icon).size(80f).padBottom(12f).row()
            guestTable.add(Label("Masuk dulu untuk membuat soal", skin, "h3")).padBottom(6f).row()
            val guestL = Label("Soal buatanmu disimpan di akunmu dan bisa dipakai di Level Kustom.", skin, "body-dim")
            guestL.setWrap(true)
            guestL.setAlignment(com.badlogic.gdx.utils.Align.center)
            guestTable.add(guestL).width(560f).padBottom(20f).row()
            val loginBtn = TextButton("Masuk sekarang", skin, "primary")
            loginBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    game.screenManager.showLogin()
                }
            })
            guestTable.add(loginBtn).width(360f).height(UiKit.TOUCH)
            rootTable.add(guestTable).expand().center().row()
        } else {
            rootTable.add(actionBar).growX().padTop(16f).row()
            rootTable.add(statusLabel).left().padTop(4f).row()
            rootTable.add(scrollPane).grow().padTop(8f).row()
            loadQuestions()
        }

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
        inputMultiplexer.addProcessor(backKeyProcessor)
    }

    private fun loadQuestions() {
        val user = currentUser ?: return
        val query = searchField.text

        qRepo.getQuestionsForUser(user.id, query) { localQuestions ->
            renderQuestionsList(localQuestions)

            // Resolve remote Supabase users.id for user.username to guarantee Foreign Key validity
            SupabaseApiHelper.fetchRemoteUserId(user.username) { remoteUserId ->
                val targetOwnerId = remoteUserId ?: user.id

                SupabaseApiHelper.fetchRemoteQuestions(targetOwnerId) { isSuccess, code, remoteQuestions ->
                    if (isSuccess) {
                        val remoteTexts = remoteQuestions.map { it.text.trim() }.toSet()
                        val unsyncedLocal = localQuestions.filter { it.text.trim() !in remoteTexts }

                        if (unsyncedLocal.isNotEmpty()) {
                            syncStatusLabel.setText("Menyinkronkan ${unsyncedLocal.size} soal…")
                            syncStatusLabel.color = Color(UiPalette.KUNING)
                            var syncedCount = 0

                            for (unq in unsyncedLocal) {
                                SupabaseApiHelper.syncQuestion(unq, targetOwnerId) { success, _, _ ->
                                    if (success) syncedCount++
                                    val totalSynced = remoteQuestions.size + syncedCount
                                    syncStatusLabel.setText("Tersinkron · $totalSynced soal")
                                    syncStatusLabel.color = Color(UiPalette.BENAR)
                                }
                            }
                        } else {
                            syncStatusLabel.setText("Tersinkron · ${remoteQuestions.size} soal")
                            syncStatusLabel.color = Color(UiPalette.BENAR)
                        }
                    } else {
                        syncStatusLabel.setText("Gagal sinkron (HTTP $code)")
                        syncStatusLabel.color = Color(UiPalette.SALAH)
                    }
                }
            }
        }
    }

    private fun renderQuestionsList(questions: List<QuestionEntity>) {
        val skin = game.uiStyleFactory.skin
        listTable.clear()
        listTable.top()

        if (questions.isEmpty()) {
            val empty = Table()
            val icon = Image(skin.getDrawable("book-icon")); icon.color = Color(UiPalette.CHALK_3)
            empty.add(icon).size(96f).padBottom(12f).row()
            empty.add(Label("Belum ada soal", skin, "h3")).padBottom(6f).row()
            val txt = Label("Soal buatanmu bisa dipakai di Level Kustom dan dibagikan ke teman.", skin, "body-dim")
            txt.setWrap(true)
            txt.setAlignment(com.badlogic.gdx.utils.Align.center)
            empty.add(txt).width(620f).padBottom(18f).row()
            val first = TextButton("Buat soal pertama", skin, "secondary")
            withIcon(first, "plus-icon")
            first.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    openQuestionEditor(null)
                }
            })
            empty.add(first).height(UiKit.TOUCH).minWidth(360f)
            listTable.add(empty).expandX().center().padTop(40f)
            return
        }

        for (q in questions) {
            val rowTable = Table()
            rowTable.background = skin.getDrawable("panel-bg")
            rowTable.pad(10f, 26f, 10f, 12f)

            val textL = Label(q.text, skin, "h3")
            val ansL = Label("= ${q.answer}", skin, "h3")
            ansL.color = Color(UiPalette.BENAR)

            val editBtn = TextButton("Ubah", skin, "secondary-small")
            editBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    openQuestionEditor(q)
                }
            })
            val deleteBtn = TextButton("Hapus", skin, "ghost")
            deleteBtn.label.color = Color(UiPalette.SALAH)
            deleteBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    deleteQuestion(q)
                }
            })

            rowTable.add(textL).left()
            rowTable.add(ansL).left().padLeft(14f).expandX()
            rowTable.add(editBtn).width(150f).height(92f).padRight(10f)
            rowTable.add(deleteBtn).width(150f).height(92f)
            listTable.add(rowTable).growX().padBottom(10f).row()
        }
    }

    private fun withIcon(button: TextButton, icon: String) {
        val label = button.label
        button.clearChildren()
        val img = Image(game.uiStyleFactory.skin.getDrawable(icon))
        img.color = Color(button.style.fontColor)
        button.add(img).size(30f).padRight(12f)
        button.add(label)
        button.pad(0f, 26f, 0f, 30f)
    }

    private fun friendlySync(raw: String): String {
        val r = raw.trim()
        return when {
            r.isEmpty() -> "Belum sinkron"
            r.startsWith("SYNC OK") -> "Tersinkron" + (Regex("\\((\\d+)").find(r)?.groupValues?.get(1)?.let { " · $it soal" } ?: "")
            r.startsWith("SYNCING") -> "Menyinkronkan…"
            r.contains("GAGAL") -> "Gagal sinkron"
            else -> r
        }
    }

    private fun openQuestionEditor(q: QuestionEntity?) {
        val user = currentUser ?: return

        editorOverlay?.dismiss()
        val overlay = QuestionEditorOverlay(
            skin = game.uiStyleFactory.skin,
            initialText = q?.text ?: "",
            onSave = { expr, ans ->
                if (q == null) {
                    qRepo.insertQuestion(user.id, expr, ans) { success, msg, _ ->
                        if (success) {
                            editorOverlay?.dismiss()
                            editorOverlay = null
                            game.audioManager.playCorrect()
                            loadQuestions()
                        } else {
                            editorOverlay?.setError(msg)
                            game.audioManager.playWrong()
                        }
                    }
                } else {
                    qRepo.updateQuestion(q.id, user.id, expr, ans) { success, msg ->
                        if (success) {
                            editorOverlay?.dismiss()
                            editorOverlay = null
                            game.audioManager.playCorrect()
                            loadQuestions()
                        } else {
                            editorOverlay?.setError(msg)
                            game.audioManager.playWrong()
                        }
                    }
                }
            },
            onCancel = {
                editorOverlay?.dismiss()
                editorOverlay = null
            }
        )

        editorOverlay = overlay
        overlay.showInStage(stage)
    }

    private fun deleteQuestion(q: QuestionEntity) {
        val user = currentUser ?: return

        qRepo.deleteQuestion(q.id, user.id) { success, msg ->
            if (success) {
                game.audioManager.playCorrect()
                loadQuestions()
            } else {
                game.audioManager.playWrong()
                statusLabel.setText(msg)
            }
        }
    }

    override fun show() {
        super.show()
    }

    override fun render(delta: Float) {
        viewport.apply()
        game.spriteBatch.projectionMatrix = viewport.camera.combined
        game.spriteBatch.begin()
        menuBackground.updateAndRender(game.spriteBatch, viewport.worldWidth, viewport.worldHeight, delta)
        game.spriteBatch.end()

        stage.act(delta)
        stage.draw()

        if (com.example.mobiletechnologysolution.data.GameConfig.SHOW_DIAGNOSTICS) {
            renderDiagnosticOverlay()
        }
    }

    override fun dispose() {
        editorOverlay?.dismiss()
        menuBackground.dispose()
        super.dispose()
    }
}
