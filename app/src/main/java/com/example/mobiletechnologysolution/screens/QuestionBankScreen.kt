package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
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

        val topBar = Table()
        topBar.add(backBtn).size(120f, 48f).left().expandX()

        val header = Label("BANK SOAL (${currentUser?.username ?: "Guest"})", game.uiStyleFactory.skin, "title")
        header.setFontScale(1.8f)
        header.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        syncStatusLabel = Label(SupabaseApiHelper.lastQuestionsSyncStatus, game.uiStyleFactory.skin)
        syncStatusLabel.setFontScale(0.95f)
        syncStatusLabel.setColor(Color.CYAN)

        searchField = TextField("", game.uiStyleFactory.skin)
        searchField.messageText = "Cari Soal..."

        val addBtn = TextButton("+ TAMBAH SOAL", game.uiStyleFactory.skin, "green")
        addBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                openQuestionEditor(null)
            }
        })

        statusLabel = Label("", game.uiStyleFactory.skin)
        statusLabel.setColor(Color.RED)

        val actionBar = Table()
        actionBar.defaults().pad(4f)
        actionBar.add(searchField).width(240f)
        actionBar.add(addBtn).size(160f, 44f)

        val scrollPane = ScrollPane(listTable, game.uiStyleFactory.skin)
        scrollPane.setFadeScrollBars(false)

        rootTable.add(topBar).fillX().padTop(10f).padLeft(15f).row()
        rootTable.add(header).top().padTop(5f).padBottom(2f).row()
        rootTable.add(syncStatusLabel).center().padBottom(6f).row()

        if (currentUser == null) {
            // Guest Prompt Layout
            val guestTable = Table()
            guestTable.background = game.uiStyleFactory.drawable("panel-bg")
            guestTable.pad(20f)

            val guestL = Label("Silakan LOGIN terlebih dahulu untuk mengelola Bank Soal!", game.uiStyleFactory.skin)
            guestL.setFontScale(1.1f)
            guestL.setColor(Color.YELLOW)

            val loginBtn = TextButton("LOGIN SEKARANG", game.uiStyleFactory.skin, "green")
            loginBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    game.screenManager.showLogin()
                }
            })

            guestTable.add(guestL).padBottom(15f).row()
            guestTable.add(loginBtn).size(220f, 50f)

            rootTable.add(guestTable).center().padTop(30f).row()
        } else {
            rootTable.add(actionBar).padBottom(5f).row()
            rootTable.add(statusLabel).padBottom(5f).row()
            rootTable.add(scrollPane).expand().fill().padBottom(10f).row()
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
                            syncStatusLabel.setText("SYNCING (${unsyncedLocal.size} soal lokal)...")
                            syncStatusLabel.setColor(Color.YELLOW)
                            var syncedCount = 0

                            for (unq in unsyncedLocal) {
                                SupabaseApiHelper.syncQuestion(unq, targetOwnerId) { success, _, _ ->
                                    if (success) syncedCount++
                                    val totalSynced = remoteQuestions.size + syncedCount
                                    syncStatusLabel.setText("SYNC OK ($totalSynced soal cloud)")
                                    syncStatusLabel.setColor(Color.GREEN)
                                }
                            }
                        } else {
                            syncStatusLabel.setText("SYNC OK (${remoteQuestions.size} soal cloud)")
                            syncStatusLabel.setColor(Color.GREEN)
                        }
                    } else {
                        syncStatusLabel.setText("SYNC GAGAL HTTP $code")
                        syncStatusLabel.setColor(Color.RED)
                    }
                }
            }
        }
    }

    private fun renderQuestionsList(questions: List<QuestionEntity>) {
        listTable.clear()
        listTable.defaults().pad(6f).fillX()

        if (questions.isEmpty()) {
            val emptyL = Label("Belum ada soal. Klik '+ TAMBAH SOAL' untuk membuat soal baru!", game.uiStyleFactory.skin)
            emptyL.setColor(Color.LIGHT_GRAY)
            listTable.add(emptyL).center()
            return
        }

        for (q in questions) {
            val rowTable = Table()
            rowTable.background = game.uiStyleFactory.drawable("panel-bg")
            rowTable.pad(8f)

            val textL = Label("${q.text} = ${q.answer}", game.uiStyleFactory.skin)
            textL.setFontScale(1.1f)
            textL.setColor(Color.WHITE)

            val editBtn = TextButton("EDIT", game.uiStyleFactory.skin)
            editBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    openQuestionEditor(q)
                }
            })

            val deleteBtn = TextButton("HAPUS", game.uiStyleFactory.skin)
            deleteBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    deleteQuestion(q)
                }
            })

            val btnGroup = Table()
            btnGroup.defaults().pad(3f).size(80f, 36f)
            btnGroup.add(editBtn)
            btnGroup.add(deleteBtn)

            rowTable.add(textL).left().expandX()
            rowTable.add(btnGroup).right()

            listTable.add(rowTable).row()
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
