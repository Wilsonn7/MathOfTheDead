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
import com.badlogic.gdx.utils.Align
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.ui.UiPalette
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.db.CustomLevelEntity
import com.example.mobiletechnologysolution.db.QuestionEntity
import com.example.mobiletechnologysolution.graphics.MenuBackground
import com.example.mobiletechnologysolution.utils.ShareCodeGenerator
import com.example.mobiletechnologysolution.utils.StepTrace

/**
 * Full-Screen Custom Level V2 Editor.
 * Eliminates all Scene2D CheckBox ChangeListener event cascades and modal backdrops.
 * Uses custom ClickListener toggles and LinkedHashSet<Long> selection state.
 */
class CreateCustomLevelScreen(
    game: MathOfTheDeadGame,
    private val editingLevel: CustomLevelEntity? = null
) : BaseScreen(game) {

    private val menuBackground = MenuBackground()
    private val currentUser = game.userRepository.getCurrentUser()

    private var levelName: String = editingLevel?.title ?: ""
    private var selectedMapTheme: Int = editingLevel?.themeLevel ?: 1
    private val selectedQuestionIds = LinkedHashSet<Long>()

    private val nameValueBtn: TextButton
    private val countLabel: Label
    private val statusLabel: Label
    private val mapGridTable = Table()
    private val questionsTable = Table()
    private val saveBtn: TextButton

    private val userBankQuestions = mutableListOf<QuestionEntity>()

    init {
        screenName = "CREATE CUSTOM LEVEL SCREEN V2"
        StepTrace.log("2. CreateCustomLevelScreen V2 constructor")

        val skin = game.uiStyleFactory.skin
        val dim = com.example.mobiletechnologysolution.ui.UiKit.scrim(skin, 0.78f)
        dim.touchable = com.badlogic.gdx.scenes.scene2d.Touchable.disabled
        stage.addActor(dim)

        val rootTable = Table()
        rootTable.setFillParent(true)
        rootTable.pad(20f, 24f, 24f, 24f)

        // Top bar
        val backBtn = TextButton("Batal", skin, "secondary-small")
        val backLbl = backBtn.label
        backBtn.clearChildren()
        backBtn.add(com.badlogic.gdx.scenes.scene2d.ui.Image(skin.getDrawable("back-icon")).also { it.color = Color(UiPalette.CHALK) }).size(34f).padRight(8f)
        backBtn.add(backLbl)
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                game.screenManager.showCustomLevelManager()
            }
        })
        val headerL = Label(if (editingLevel == null) "BUAT LEVEL" else "UBAH LEVEL", skin, "h2")
        val topBar = Table()
        topBar.add(backBtn).height(96f).minWidth(180f).padRight(24f)
        topBar.add(headerL).left().expandX()

        // 1 · Name
        val nameCard = Table()
        nameCard.background = skin.getDrawable("panel-bg")
        nameCard.pad(20f)
        nameCard.top()
        nameValueBtn = TextButton(levelName.ifEmpty { "Ketuk untuk isi nama" }, skin, "field")
        nameValueBtn.label.setAlignment(Align.left)
        nameValueBtn.label.setEllipsis(true)
        nameValueBtn.getLabelCell().padLeft(22f).padRight(22f).minWidth(0f)
        nameValueBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                promptLevelName()
            }
        })
        nameCard.add(Label("1 · NAMA LEVEL", skin, "label")).left().padBottom(10f).row()
        nameCard.add(nameValueBtn).growX().height(92f).row()
        nameCard.add(Label("1–30 huruf", skin, "caption")).left().padTop(8f).row()

        // 2 · Map
        val mapCard = Table()
        mapCard.background = skin.getDrawable("panel-bg")
        mapCard.pad(20f)
        mapCard.top()
        renderMapThemeGrid()
        mapCard.add(Label("2 · PILIH PETA", skin, "label")).left().padBottom(8f).row()
        mapCard.add(mapGridTable).grow().top()

        // 3 · Questions
        val rightCard = Table()
        rightCard.background = skin.getDrawable("panel-bg")
        rightCard.pad(20f)
        rightCard.top()

        countLabel = Label("0 / 30", skin, "label")

        val selectAllBtn = TextButton("Pilih semua", skin, "ghost")
        selectAllBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                selectAllQuestions()
            }
        })
        val clearAllBtn = TextButton("Kosongkan", skin, "ghost")
        clearAllBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                selectedQuestionIds.clear()
                refreshQuestionsUI()
                updateSaveButtonState()
            }
        })

        val qHeaderBar = Table()
        qHeaderBar.add(Label("3 · PILIH SOAL", skin, "label")).left().padRight(10f)
        qHeaderBar.add(countLabel).left().expandX()
        qHeaderBar.add(selectAllBtn).height(92f).padRight(8f)
        qHeaderBar.add(clearAllBtn).height(92f)

        val qScrollPane = ScrollPane(questionsTable, skin)
        qScrollPane.setFadeScrollBars(false)
        qScrollPane.setScrollingDisabled(true, false)

        rightCard.add(qHeaderBar).growX().padBottom(8f).row()
        rightCard.add(qScrollPane).grow().row()

        // Bottom bar
        statusLabel = Label("", skin, "body-dim")

        saveBtn = TextButton(if (editingLevel == null) "Simpan level" else "Simpan perubahan", skin, "primary")
        saveBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                if (saveBtn.isDisabled) return
                game.audioManager.playClick()
                saveCustomLevel()
            }
        })

        val bottomBar = Table()
        bottomBar.add(statusLabel).right().expandX().padRight(20f)
        if (editingLevel != null && !editingLevel.isReadOnly) {
            val deleteBtn = TextButton("Hapus level", skin, "ghost")
            deleteBtn.label.color = Color(UiPalette.SALAH)
            deleteBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    promptDeleteConfirmation()
                }
            })
            bottomBar.add(deleteBtn).height(96f).minWidth(200f).padRight(12f)
        }
        bottomBar.add(saveBtn).width(380f).height(96f)

        val contentSplit = Table()
        contentSplit.add(nameCard).width(340f).growY().padRight(16f)
        contentSplit.add(mapCard).growX().growY().uniformX().padRight(16f)
        contentSplit.add(rightCard).grow().uniformX()

        rootTable.add(topBar).growX().height(96f).padBottom(14f).row()
        rootTable.add(contentSplit).grow().padBottom(14f).row()
        rootTable.add(bottomBar).growX().row()

        stage.addActor(rootTable)

        // Android System Back Key Handler
        val backKeyProcessor = object : InputAdapter() {
            override fun keyDown(keycode: Int): Boolean {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    game.screenManager.showCustomLevelManager()
                    return true
                }
                return false
            }
        }
        inputMultiplexer.clear()
        inputMultiplexer.addProcessor(stage)
        inputMultiplexer.addProcessor(backKeyProcessor)

        loadInitialData()
    }

    private fun postToRenderThread(runnable: () -> Unit) {
        try {
            Gdx.app.postRunnable(runnable)
        } catch (_: Throwable) {
            runnable()
        }
    }

    private fun promptLevelName() {
        val currentName = levelName.ifEmpty { "Level Kustom" }
        Gdx.input.getTextInput(object : Input.TextInputListener {
            override fun input(text: String) {
                postToRenderThread {
                    val trimmed = text.trim()
                    if (trimmed.length in 1..30) {
                        levelName = trimmed
                        nameValueBtn.setText(levelName)
                        statusLabel.setText("")
                    } else {
                        statusLabel.setText("Nama level harus 1-30 karakter!")
                        statusLabel.color = Color(UiPalette.SALAH)
                    }
                    updateSaveButtonState()
                }
            }

            override fun canceled() {
                postToRenderThread {
                    updateSaveButtonState()
                }
            }
        }, "Nama Level", currentName, "Masukkan nama level...")
    }

    private fun renderMapThemeGrid() {
        mapGridTable.clear()
        mapGridTable.top()

        val themes = listOf(
            1 to "Perumahan",
            2 to "Rumah Sakit",
            3 to "Gudang",
            4 to "Hutan",
            5 to "Metro",
            6 to "Lab",
            7 to "Gereja",
            8 to "Pelabuhan",
            9 to "Kota Hancur",
            10 to "Bunker"
        )

        val grid = Table()
        grid.defaults().space(8f).growX().height(76f).uniformX()

        for ((idx, pair) in themes.withIndex()) {
            val themeNum = pair.first
            val themeName = pair.second
            val selected = selectedMapTheme == themeNum
            val mapBtn = TextButton("$themeNum. $themeName", game.uiStyleFactory.skin, if (selected) "primary-small" else "secondary-small")
            mapBtn.label.setEllipsis(true)
            mapBtn.getLabelCell().minWidth(0f)
            mapBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    selectedMapTheme = themeNum
                    renderMapThemeGrid()
                    updateSaveButtonState()
                }
            })
            grid.add(mapBtn).minWidth(0f)
            if ((idx + 1) % 2 == 0) grid.row()
        }

        mapGridTable.add(grid).growX().top()
    }

    private fun loadInitialData() {
        val user = currentUser ?: return

        // 1. Fetch user's Bank Soal
        game.questionRepository.getQuestionsForUser(user.id, "") { questions ->
            postToRenderThread {
                userBankQuestions.clear()
                userBankQuestions.addAll(questions)

                if (editingLevel != null) {
                    // Fetch existing questions for custom level being edited
                    game.customLevelRepository.getQuestionsForCustomLevel(editingLevel.id) { existingQs ->
                        postToRenderThread {
                            selectedQuestionIds.clear()
                            selectedQuestionIds.addAll(existingQs.map { it.id })
                            refreshQuestionsUI()
                            updateSaveButtonState()
                        }
                    }
                } else {
                    refreshQuestionsUI()
                    updateSaveButtonState()
                }
            }
        }
    }

    private fun refreshQuestionsUI() {
        questionsTable.clear()
        questionsTable.top()
        questionsTable.defaults().growX().padBottom(8f)

        if (userBankQuestions.isEmpty()) {
            val emptyL = Label("Bank soal masih kosong. Tambah soal dulu, lalu kembali ke sini.", game.uiStyleFactory.skin, "body-dim")
            emptyL.setWrap(true)
            emptyL.setAlignment(Align.center)

            val goToBankBtn = TextButton("Ke Bank Soal", game.uiStyleFactory.skin, "secondary-small")
            goToBankBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    game.screenManager.showQuestionBank()
                }
            })

            questionsTable.add(emptyL).width(380f).padTop(40f).padBottom(16f).row()
            questionsTable.add(goToBankBtn).height(92f).minWidth(260f).center().row()
            return
        }

        for (q in userBankQuestions) {
            val isSelected = selectedQuestionIds.contains(q.id)

            val rowTable = Table()
            rowTable.background = game.uiStyleFactory.drawable("panel-bg")
            rowTable.pad(14f, 20f, 14f, 20f)
            rowTable.background = game.uiStyleFactory.drawable(if (isSelected) "chip-bg" else "panel-bg")

            val box = com.badlogic.gdx.scenes.scene2d.ui.Image(game.uiStyleFactory.skin.get("check", com.badlogic.gdx.scenes.scene2d.ui.CheckBox.CheckBoxStyle::class.java).let { if (isSelected) it.checkboxOn else it.checkboxOff })
            val textL = Label("${q.text} = ${q.answer}", game.uiStyleFactory.skin, "h3")
            if (isSelected) textL.color = Color(UiPalette.KUNING)
            rowTable.touchable = com.badlogic.gdx.scenes.scene2d.Touchable.enabled
            rowTable.add(box).size(44f).padRight(16f)
            rowTable.add(textL).left().expandX()

            rowTable.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    if (selectedQuestionIds.contains(q.id)) {
                        selectedQuestionIds.remove(q.id)
                    } else {
                        if (selectedQuestionIds.size >= 30) {
                            statusLabel.setText("Maksimal 30 soal terpilih!")
                            statusLabel.color = Color(UiPalette.SALAH)
                            return
                        }
                        selectedQuestionIds.add(q.id)
                    }
                    refreshQuestionsUI()
                    updateSaveButtonState()
                }
            })

            questionsTable.add(rowTable).row()
        }

        val count = selectedQuestionIds.size
        countLabel.setText("$count / 30")
        countLabel.color = Color(if (count in 1..30) UiPalette.BENAR else UiPalette.CHALK_3)
    }

    private fun selectAllQuestions() {
        selectedQuestionIds.clear()
        for (q in userBankQuestions.take(30)) {
            selectedQuestionIds.add(q.id)
        }
        refreshQuestionsUI()
        updateSaveButtonState()
    }

    private fun updateSaveButtonState() {
        val isNameValid = levelName.trim().length in 1..30
        val isMapValid = selectedMapTheme in 1..10
        val isQuestionsValid = selectedQuestionIds.size in 1..30

        val isFormValid = isNameValid && isMapValid && isQuestionsValid
        saveBtn.isDisabled = !isFormValid
        saveBtn.color.a = if (isFormValid) 1f else 0.38f

        if (!isNameValid) {
            statusLabel.setText("Isi nama level dan pilih minimal 1 soal.")
            statusLabel.color = Color(UiPalette.KUNING)
        } else if (!isQuestionsValid) {
            statusLabel.setText("Pilih minimal 1 soal.")
            statusLabel.color = Color(UiPalette.KUNING)
        } else {
            statusLabel.setText("")
        }
    }

    private fun saveCustomLevel() {
        val user = currentUser ?: return
        val titleText = levelName.trim()
        val qIds = selectedQuestionIds.toList()

        if (titleText.isEmpty() || qIds.isEmpty()) {
            statusLabel.setText("Mohon lengkapi nama dan minimal 1 soal!")
            statusLabel.color = Color(UiPalette.SALAH)
            return
        }

        statusLabel.setText("MENYIMPAN LEVEL...")
        statusLabel.color = Color(UiPalette.KUNING)

        val shareCode = editingLevel?.shareCode?.ifEmpty { ShareCodeGenerator.generate() } ?: ShareCodeGenerator.generate()

        if (editingLevel == null) {
            game.customLevelRepository.createCustomLevel(user.id, titleText, selectedMapTheme, qIds, shareCode) { success, msg, newLevelId ->
                postToRenderThread {
                    if (success) {
                        game.audioManager.playCorrect()
                        showLevelCreatedDialog(titleText, shareCode, newLevelId)
                    } else {
                        game.audioManager.playWrong()
                        statusLabel.setText("GAGAL: $msg")
                        statusLabel.color = Color(UiPalette.SALAH)
                    }
                }
            }
        } else {
            game.customLevelRepository.updateCustomLevel(editingLevel.id, user.id, titleText, selectedMapTheme, qIds, shareCode) { success, msg ->
                postToRenderThread {
                    if (success) {
                        game.audioManager.playCorrect()
                        showLevelCreatedDialog(titleText, shareCode, editingLevel.id)
                    } else {
                        game.audioManager.playWrong()
                        statusLabel.setText("GAGAL: $msg")
                        statusLabel.color = Color(UiPalette.SALAH)
                    }
                }
            }
        }
    }

    private fun showLevelCreatedDialog(title: String, shareCode: String, levelId: Long) {
        val dialogTable = Table()
        dialogTable.background = game.uiStyleFactory.drawable("panel-bg")
        dialogTable.pad(32f, 40f, 32f, 40f)

        val headerL = Label("LEVEL DIBUAT!", game.uiStyleFactory.skin, "h2")
        headerL.color = Color(UiPalette.BENAR)

        val titleL = Label(title, game.uiStyleFactory.skin, "h3")

        val codeHeaderL = Label("KODE BERBAGI", game.uiStyleFactory.skin, "label")
        codeHeaderL.color = Color(UiPalette.CHALK_3)

        val codeValL = Label(shareCode, game.uiStyleFactory.skin, "h1")
        codeValL.color = Color(UiPalette.KUNING)

        val copyBtn = TextButton("Salin kode", game.uiStyleFactory.skin, "secondary-small")
        copyBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                Gdx.app.clipboard.contents = shareCode
                statusLabel.setText("Kode '$shareCode' disalin ke clipboard!")
                statusLabel.color = Color(UiPalette.BENAR)
            }
        })

        val playBtn = TextButton("Main", game.uiStyleFactory.skin, "primary-small")
        playBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                val createdLevel = CustomLevelEntity(
                    id = levelId,
                    ownerId = currentUser?.id ?: 0L,
                    title = title,
                    seed = System.currentTimeMillis(),
                    bestScore = 0,
                    createdAt = System.currentTimeMillis(),
                    questionCount = selectedQuestionIds.size,
                    themeLevel = selectedMapTheme,
                    shareCode = shareCode
                )
                game.screenManager.showCustomGame(createdLevel)
            }
        })

        val closeBtn = TextButton("Ke daftar", game.uiStyleFactory.skin, "secondary-small")
        closeBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                game.screenManager.showCustomLevelManager()
            }
        })

        dialogTable.add(headerL).center().padBottom(10f).row()
        dialogTable.add(titleL).center().padBottom(10f).row()
        dialogTable.add(codeHeaderL).center().row()
        dialogTable.add(codeValL).center().padBottom(15f).row()

        val btnRow = Table()
        btnRow.add(copyBtn).height(92f).minWidth(190f).padRight(12f)
        btnRow.add(playBtn).height(92f).minWidth(160f).padRight(12f)
        btnRow.add(closeBtn).height(92f).minWidth(190f)

        dialogTable.add(btnRow).center().row()

        val modalContainer = Table()
        modalContainer.setFillParent(true)
        modalContainer.touchable = com.badlogic.gdx.scenes.scene2d.Touchable.enabled
        modalContainer.background = game.uiStyleFactory.skin.newDrawable("white", Color(0.024f, 0.04f, 0.035f, 0.82f))
        modalContainer.add(dialogTable).width(680f).center()

        stage.addActor(modalContainer)
    }

    private fun promptDeleteConfirmation() {
        val lvl = editingLevel ?: return
        val user = currentUser ?: return

        Gdx.input.getTextInput(object : Input.TextInputListener {
            override fun input(inputStr: String) {
                postToRenderThread {
                    if (inputStr.trim().equals("YA", ignoreCase = true)) {
                        game.customLevelRepository.deleteCustomLevel(lvl.id, user.id) { success, msg ->
                            postToRenderThread {
                                if (success) {
                                    game.audioManager.playCorrect()
                                    game.screenManager.showCustomLevelManager()
                                } else {
                                    statusLabel.setText("GAGAL: $msg")
                                    statusLabel.color = Color(UiPalette.SALAH)
                                }
                            }
                        }
                    } else {
                        statusLabel.setText("Penghapusan dibatalkan.")
                        statusLabel.color = Color(UiPalette.CHALK_3)
                    }
                }
            }

            override fun canceled() {
            }
        }, "HAPUS LEVEL?", "", "Ketik 'YA' untuk menghapus level ini...")
    }

    override fun show() {
        super.show()
        inputMultiplexer.clear()
        inputMultiplexer.addProcessor(stage)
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
