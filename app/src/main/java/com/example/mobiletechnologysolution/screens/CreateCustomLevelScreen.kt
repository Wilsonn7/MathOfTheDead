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

        val rootTable = Table()
        rootTable.setFillParent(true)
        rootTable.pad(15f)

        // Top Bar
        val backBtn = TextButton("< BATAL", game.uiStyleFactory.skin)
        backBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                game.screenManager.showCustomLevelManager()
            }
        })

        val headerL = Label(if (editingLevel == null) "BUAT LEVEL KUSTOM V2" else "EDIT LEVEL KUSTOM", game.uiStyleFactory.skin, "title")
        headerL.setFontScale(1.4f)
        headerL.setColor(1.0f, 0.8f, 0.2f, 1.0f)

        val topBar = Table()
        topBar.add(backBtn).size(120f, 44f).left()
        topBar.add(headerL).center().expandX()
        topBar.add().size(120f, 44f) // balancer

        // Form Section Left (Name & Map Theme Selector)
        val leftCard = Table()
        leftCard.background = game.uiStyleFactory.drawable("panel-bg")
        leftCard.pad(12f)

        val nameHeaderL = Label("1. NAMA LEVEL:", game.uiStyleFactory.skin)
        nameHeaderL.setColor(Color.LIGHT_GRAY)

        nameValueBtn = TextButton(levelName.ifEmpty { "[ KETUK UNTUK ISI NAMA ]" }, game.uiStyleFactory.skin)
        nameValueBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                promptLevelName()
            }
        })

        val mapHeaderL = Label("2. PILIH MAP 3D (1 - 10):", game.uiStyleFactory.skin)
        mapHeaderL.setColor(Color.LIGHT_GRAY)

        renderMapThemeGrid()

        leftCard.add(nameHeaderL).left().fillX().row()
        leftCard.add(nameValueBtn).fillX().size(280f, 46f).padBottom(10f).row()
        leftCard.add(mapHeaderL).left().fillX().padBottom(5f).row()
        leftCard.add(mapGridTable).fillX().expandY().top().row()

        // Form Section Right (Question Bank Selection)
        val rightCard = Table()
        rightCard.background = game.uiStyleFactory.drawable("panel-bg")
        rightCard.pad(12f)

        val qHeaderL = Label("3. PILIH SOAL DARI BANK SOAL:", game.uiStyleFactory.skin)
        qHeaderL.setColor(Color.LIGHT_GRAY)

        countLabel = Label("Dipilih: 0 / 30", game.uiStyleFactory.skin)
        countLabel.setColor(Color.RED)

        val selectAllBtn = TextButton("PILIH SEMUA", game.uiStyleFactory.skin)
        selectAllBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                selectAllQuestions()
            }
        })

        val clearAllBtn = TextButton("KOSONGKAN", game.uiStyleFactory.skin)
        clearAllBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                selectedQuestionIds.clear()
                refreshQuestionsUI()
                updateSaveButtonState()
            }
        })

        val batchBar = Table()
        batchBar.add(selectAllBtn).size(110f, 38f).padRight(5f)
        batchBar.add(clearAllBtn).size(110f, 38f)

        val qHeaderBar = Table()
        qHeaderBar.add(qHeaderL).left().expandX()
        qHeaderBar.add(countLabel).right().padRight(10f)

        val qScrollPane = ScrollPane(questionsTable, game.uiStyleFactory.skin)
        qScrollPane.setFadeScrollBars(false)

        rightCard.add(qHeaderBar).fillX().padBottom(5f).row()
        rightCard.add(batchBar).left().padBottom(8f).row()
        rightCard.add(qScrollPane).expand().fill().row()

        // Bottom Action Bar
        statusLabel = Label("", game.uiStyleFactory.skin)
        statusLabel.setColor(Color.YELLOW)

        saveBtn = TextButton(if (editingLevel == null) "SIMPAN LEVEL" else "UPDATE LEVEL", game.uiStyleFactory.skin, "green")
        saveBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                saveCustomLevel()
            }
        })

        val bottomBar = Table()
        bottomBar.add(statusLabel).left().expandX()

        if (editingLevel != null && !editingLevel.isReadOnly) {
            val deleteBtn = TextButton("HAPUS LEVEL", game.uiStyleFactory.skin)
            deleteBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    promptDeleteConfirmation()
                }
            })
            bottomBar.add(deleteBtn).size(140f, 46f).padRight(10f)
        }

        bottomBar.add(saveBtn).size(160f, 46f).right()

        // Content Layout Split
        val contentSplit = Table()
        contentSplit.add(leftCard).width(300f).expandY().fillY().padRight(10f)
        contentSplit.add(rightCard).expand().fill()

        rootTable.add(topBar).fillX().padBottom(8f).row()
        rootTable.add(contentSplit).expand().fill().padBottom(8f).row()
        rootTable.add(bottomBar).fillX().row()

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
                        statusLabel.setColor(Color.RED)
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
        mapGridTable.defaults().pad(3f).fillX()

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
        grid.defaults().pad(2f).size(130f, 36f)

        for ((idx, pair) in themes.withIndex()) {
            val themeNum = pair.first
            val themeName = pair.second

            val btnStyle = if (selectedMapTheme == themeNum) "green" else "default"
            val mapBtn = TextButton("L$themeNum: $themeName", game.uiStyleFactory.skin, btnStyle)

            mapBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    selectedMapTheme = themeNum
                    renderMapThemeGrid()
                    updateSaveButtonState()
                }
            })

            grid.add(mapBtn)
            if ((idx + 1) % 2 == 0) grid.row()
        }

        mapGridTable.add(grid).top().left()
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
        questionsTable.defaults().pad(3f).fillX()

        if (userBankQuestions.isEmpty()) {
            val emptyL = Label("Bank Soal kosong. Tambah soal terlebih dahulu di Bank Soal!", game.uiStyleFactory.skin)
            emptyL.setColor(Color.RED)
            emptyL.setWrap(true)
            emptyL.setAlignment(Align.center)

            val goToBankBtn = TextButton("KE BANK SOAL", game.uiStyleFactory.skin, "green")
            goToBankBtn.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    game.screenManager.showQuestionBank()
                }
            })

            questionsTable.add(emptyL).width(360f).padBottom(10f).row()
            questionsTable.add(goToBankBtn).size(160f, 42f).center().row()
            return
        }

        for (q in userBankQuestions) {
            val isSelected = selectedQuestionIds.contains(q.id)

            val rowTable = Table()
            rowTable.background = game.uiStyleFactory.drawable("panel-bg")
            rowTable.pad(6f)

            val toggleBtn = TextButton(if (isSelected) "[ X ]" else "[   ]", game.uiStyleFactory.skin, if (isSelected) "green" else "default")
            val textL = Label("${q.text} = ${q.answer}", game.uiStyleFactory.skin)
            textL.setColor(if (isSelected) Color.GREEN else Color.WHITE)

            rowTable.add(toggleBtn).size(50f, 36f).padRight(8f)
            rowTable.add(textL).left().expandX()

            rowTable.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.audioManager.playClick()
                    if (selectedQuestionIds.contains(q.id)) {
                        selectedQuestionIds.remove(q.id)
                    } else {
                        if (selectedQuestionIds.size >= 30) {
                            statusLabel.setText("Maksimal 30 soal terpilih!")
                            statusLabel.setColor(Color.RED)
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
        countLabel.setText("Dipilih: $count / 30")
        countLabel.setColor(if (count in 1..30) Color.GREEN else Color.RED)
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

        if (!isNameValid) {
            statusLabel.setText("Isi Nama Level (1-30 karakter).")
            statusLabel.setColor(Color.YELLOW)
        } else if (!isQuestionsValid) {
            statusLabel.setText("Pilih minimal 1 soal dari Bank Soal.")
            statusLabel.setColor(Color.YELLOW)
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
            statusLabel.setColor(Color.RED)
            return
        }

        statusLabel.setText("MENYIMPAN LEVEL...")
        statusLabel.setColor(Color.YELLOW)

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
                        statusLabel.setColor(Color.RED)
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
                        statusLabel.setColor(Color.RED)
                    }
                }
            }
        }
    }

    private fun showLevelCreatedDialog(title: String, shareCode: String, levelId: Long) {
        val dialogTable = Table()
        dialogTable.background = game.uiStyleFactory.drawable("panel-bg")
        dialogTable.pad(20f)

        val headerL = Label("LEVEL DIBUAT!", game.uiStyleFactory.skin, "title")
        headerL.setColor(Color.GREEN)

        val titleL = Label("Judul: $title", game.uiStyleFactory.skin)
        titleL.setFontScale(1.1f)

        val codeHeaderL = Label("KODE BERBAGI LEVEL:", game.uiStyleFactory.skin)
        codeHeaderL.setColor(Color.LIGHT_GRAY)

        val codeValL = Label(shareCode, game.uiStyleFactory.skin, "title")
        codeValL.setFontScale(2.2f)
        codeValL.setColor(Color.YELLOW)

        val copyBtn = TextButton("SALIN KODE", game.uiStyleFactory.skin)
        copyBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.audioManager.playClick()
                Gdx.app.clipboard.contents = shareCode
                statusLabel.setText("Kode '$shareCode' disalin ke clipboard!")
                statusLabel.setColor(Color.GREEN)
            }
        })

        val playBtn = TextButton("MAIN", game.uiStyleFactory.skin, "green")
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

        val closeBtn = TextButton("KEMBALI KE DAFTAR", game.uiStyleFactory.skin)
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
        btnRow.add(copyBtn).size(130f, 44f).padRight(8f)
        btnRow.add(playBtn).size(130f, 44f).padRight(8f)
        btnRow.add(closeBtn).size(160f, 44f)

        dialogTable.add(btnRow).center().row()

        val modalContainer = Table()
        modalContainer.setFillParent(true)
        modalContainer.add(dialogTable).size(520f, 300f).center()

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
                                    statusLabel.setColor(Color.RED)
                                }
                            }
                        }
                    } else {
                        statusLabel.setText("Penghapusan dibatalkan.")
                        statusLabel.setColor(Color.LIGHT_GRAY)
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
