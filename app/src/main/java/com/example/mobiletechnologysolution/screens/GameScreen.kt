package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.R
import com.example.mobiletechnologysolution.audio.MusicManager
import com.example.mobiletechnologysolution.data.AdminConfig
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.data.GameSettings
import com.example.mobiletechnologysolution.game.FppCamera
import com.example.mobiletechnologysolution.game.LevelLayout
import com.example.mobiletechnologysolution.game.LevelSource
import com.example.mobiletechnologysolution.game.ParticleSystem3D
import com.example.mobiletechnologysolution.game.PlayerController
import com.example.mobiletechnologysolution.game.ProceduralWorldBuilder
import com.example.mobiletechnologysolution.game.SafeHouseCollider
import com.example.mobiletechnologysolution.math.MathExpression
import com.example.mobiletechnologysolution.math.MathGenerator
import com.example.mobiletechnologysolution.ui.HUDOverlay
import com.example.mobiletechnologysolution.ui.JoystickLayoutHelper
import com.example.mobiletechnologysolution.ui.LevelIntroOverlay
import com.example.mobiletechnologysolution.ui.MathTerminalPanel
import com.example.mobiletechnologysolution.ui.OnScreenNumpad
import com.example.mobiletechnologysolution.ui.TerminalLayoutHelper
import com.example.mobiletechnologysolution.ui.TutorialOverlay
import com.example.mobiletechnologysolution.ui.UITheme
import com.example.mobiletechnologysolution.ui.VirtualJoystick
import com.example.mobiletechnologysolution.utils.BootLog
import com.example.mobiletechnologysolution.utils.InsetsProvider
import com.example.mobiletechnologysolution.zombies.ZombieEntity
import com.example.mobiletechnologysolution.zombies.ZombieModelFactory
import com.example.mobiletechnologysolution.zombies.ZombieType
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Main 3D FPP Gameplay Loop Screen.
 * Supports both Built-In Levels (1..10) and Custom Levels with deterministic custom questions,
 * custom themes (1..10), custom zombie counts (1 zombie = 1 question), and same-seed respawn.
 */
class GameScreen(
    game: MathOfTheDeadGame,
    val levelNumber: Int,
    val levelSource: LevelSource = LevelSource.BuiltIn(levelNumber)
) : BaseScreen(game) {

    companion object {
        /** How long the solved question stays on screen (with the correct-answer feedback) before it hides. */
        const val CORRECT_FEEDBACK_HOLD_SECONDS = 0.6f
        /** How long the wrong-answer feedback shows before the answer box is cleared. */
        const val WRONG_FEEDBACK_SECONDS = 0.7f
    }

    enum class PointerOwner {
        NONE,
        JOYSTICK,
        LOOK,
        UI
    }

    private val customSpec = (levelSource as? LevelSource.Custom)?.spec
    private val activeThemeLevel = customSpec?.themeLevel ?: levelNumber
    private val activeTitle = customSpec?.title ?: GameConfig.getLevelInfo(levelNumber).title
    private val activeZombieCount = customSpec?.questions?.size ?: GameConfig.getLevelInfo(levelNumber).zombieCount

    private val levelInfo = GameConfig.getLevelInfo(activeThemeLevel)
    private val settings: GameSettings = game.progressManager.loadSettings()
    private val levelLayout: LevelLayout = if (customSpec != null) {
        LevelLayout.buildCustomLayout(customSpec.themeLevel, activeZombieCount, customSpec.seed)
    } else {
        LevelLayout.buildLevelLayout(levelNumber)
    }
    private val safeHouseCollider: SafeHouseCollider

    // 3D Engine Components
    private val fppCamera = FppCamera(67f, 1280f, 720f)
    private val worldBuilder = ProceduralWorldBuilder()
    private val zombieFactory = ZombieModelFactory()
    private val particleSystem = ParticleSystem3D()
    private val playerController = PlayerController()
    private val mathGenerator = MathGenerator()
    private val shapeRenderer = ShapeRenderer()

    private val levelTheme = UITheme.getThemeForLevel(activeThemeLevel)
    private var levelIntroOverlay: LevelIntroOverlay? = null

    // UI Overlays
    private val hudOverlay = HUDOverlay(viewport, game.spriteBatch, game.uiStyleFactory.skin) {
        if (isPaused) hidePause() else showPause()
    }
    private val joystick = VirtualJoystick(settings.joystickSizeScale)
    private val numpad: OnScreenNumpad
    private val mathTerminal: MathTerminalPanel
    private var pauseDialog: PauseScreen? = null
    private var diedDialog: YouDiedScreen? = null
    private var tutorialOverlay: TutorialOverlay? = null

    // Game State & Spawn Distance Guards
    private val zombies = mutableListOf<ZombieEntity>()
    /** Scenery-only zombies (never part of encounters or progress). */
    private val ambientZombies = mutableListOf<com.example.mobiletechnologysolution.zombies.AmbientZombie>()
    private var activeZombieIndex: Int = 0
    private var playerHp: Int = GameConfig.MAX_PLAYER_HP
    private var totalAnswersAttempted: Int = 0
    private var correctAnswersCount: Int = 0
    private var elapsedTimeSeconds: Float = 0f
    // Feedback timers (UI only, no gameplay change):
    // wrongFeedbackTimer > 0 = wrong-answer flash showing, answer is cleared when it reaches 0.
    // correctHideTimer > 0 = correct-answer panel held on screen, hidden when it reaches 0.
    private var wrongFeedbackTimer: Float = 0f
    private var correctHideTimer: Float = 0f
    private var spawnTimer: Float = 0f
    private var spawnDistanceTraveled: Float = 0f

    var isPaused: Boolean = false
    var isGameOver: Boolean = false
    var isLevelComplete: Boolean = false
    private var inEncounterMode: Boolean = false
    private var hasLoggedFirstFrame: Boolean = false

    val isMovementLocked: Boolean
        get() = isPaused || isGameOver || isLevelComplete || (tutorialOverlay?.table?.hasParent() == true)

    // --- Multi-Touch Pointer Ownership System ---
    val pointerOwner = Array(6) { PointerOwner.NONE }
    val lastTouchX = FloatArray(6)
    val lastTouchY = FloatArray(6)
    var joyPointerId = -1
    var lookPointerId = -1

    // Absolute UI Layout Centers & Bounds
    private var joyCenterX = 0f
    private var joyCenterY = 0f
    private var numpadX = 0f
    private var numpadY = 0f
    private var maxNumpadRight = 0f

    init {
        screenName = "GAME $activeTitle"

        if (customSpec != null) {
            val qListText = customSpec.questions.map { it.text }
            Gdx.app.log("CustomGame", "Starting Custom Level: title='${customSpec.title}', themeLevel=${customSpec.themeLevel}, count=${customSpec.questions.size}, questions=$qListText")
            BootLog.addStep("CustomGame_Started")
        }

        val safeHousePos = levelLayout.path.pointAt(levelLayout.safeHouseProgress)
        safeHouseCollider = SafeHouseCollider(levelInfo.environmentTheme, safeHousePos)

        // Setup Math Terminal Callbacks
        mathTerminal = MathTerminalPanel(
            skin = game.uiStyleFactory.skin,
            onSubmitCallback = { validateAnswer() },
            onSkipCallback = { skipActiveZombie() }
        )

        // Setup Numpad Callbacks
        numpad = OnScreenNumpad(
            skin = game.uiStyleFactory.skin,
            onDigitTyped = { digit ->
                if (inEncounterMode && !isPaused && !isGameOver) {
                    game.audioManager.playClick()
                    mathTerminal.appendDigit(digit)
                }
            },
            onBackspace = {
                if (inEncounterMode && !isPaused && !isGameOver) {
                    game.audioManager.playClick()
                    mathTerminal.backspace()
                }
            },
            onSubmit = {
                if (inEncounterMode && !isPaused && !isGameOver) {
                    validateAnswer()
                }
            },
            onMinusToggled = {
                if (inEncounterMode && !isPaused && !isGameOver) {
                    game.audioManager.playClick()
                    mathTerminal.toggleMinus()
                }
            }
        )

        mathTerminal.attachNumpad(numpad.table)
        hudOverlay.applyTheme(levelTheme)
        mathTerminal.applyTheme(levelTheme)

        // Show non-blocking Level Intro Banner
        levelIntroOverlay = LevelIntroOverlay(game.uiStyleFactory.skin, levelTheme)
        levelIntroOverlay?.showInStage(hudOverlay.stage)

        // Initial setup of level state & zombies
        initLevel()

        // Setup Absolute UI Layout
        setupUILayout()

        // Setup InputMultiplexer with Pointer Ownership System
        setupInputMultiplexer()

        // Show Level 1 Briefing Tutorial if starting Level 1 built-in
        if (levelNumber == 1 && customSpec == null) {
            tutorialOverlay = TutorialOverlay(game.uiStyleFactory.skin) {
                tutorialOverlay?.hide()
                isPaused = false
                Gdx.app.log("GameScreen", "Tutorial dismissed -> Gameplay activated")
                BootLog.addStep("TutorialDismiss")
                BootLog.logOk("Tutorial dismissed -> Gameplay activated")
            }
            tutorialOverlay?.showInStage(hudOverlay.stage)
            isPaused = true
        }
    }

    private fun setupInputMultiplexer() {
        inputMultiplexer.clear()

        val multiTouchProcessor = object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                if (pointer !in pointerOwner.indices) return false

                val worldCoords = viewport.unproject(Vector2(screenX.toFloat(), screenY.toFloat()))
                val hitActor = hudOverlay.stage.hit(worldCoords.x, worldCoords.y, true)

                if (hitActor != null) {
                    val tut = tutorialOverlay
                    if (tut != null && tut.table.hasParent()) {
                        if (isActorInHierarchy(hitActor, tut.gotItBtn) || isActorInHierarchy(hitActor, tut.skipBtn)) {
                            pointerOwner[pointer] = PointerOwner.UI
                            return false
                        }
                    }
                    if (isActorInHierarchy(hitActor, hudOverlay.pauseBtn)) {
                        pointerOwner[pointer] = PointerOwner.UI
                        return false
                    }
                    if (pauseDialog != null && isActorInHierarchy(hitActor, pauseDialog!!.table)) {
                        pointerOwner[pointer] = PointerOwner.UI
                        return false
                    }
                }

                val distToJoyCenter = sqrt((worldCoords.x - joyCenterX) * (worldCoords.x - joyCenterX) +
                        (worldCoords.y - joyCenterY) * (worldCoords.y - joyCenterY))

                if (distToJoyCenter <= joystick.radius * 1.5f && !isPaused) {
                    pointerOwner[pointer] = PointerOwner.JOYSTICK
                    joyPointerId = pointer
                    lastTouchX[pointer] = screenX.toFloat()
                    lastTouchY[pointer] = screenY.toFloat()
                    return false
                }

                if (hitActor != null && (isActorInHierarchy(hitActor, numpad.table) || isActorInHierarchy(hitActor, mathTerminal.table))) {
                    pointerOwner[pointer] = PointerOwner.UI
                    return false
                }

                if (!isPaused && !isGameOver) {
                    pointerOwner[pointer] = PointerOwner.LOOK
                    lookPointerId = pointer
                    lastTouchX[pointer] = screenX.toFloat()
                    lastTouchY[pointer] = screenY.toFloat()
                    return true
                }

                return false
            }

            override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
                if (pointer !in pointerOwner.indices) return false

                if (pointerOwner[pointer] == PointerOwner.LOOK && pointer == lookPointerId && !isPaused) {
                    val deltaX = screenX.toFloat() - lastTouchX[pointer]
                    val deltaY = screenY.toFloat() - lastTouchY[pointer]

                    fppCamera.updateLook(deltaX, deltaY, settings.lookSensitivity)

                    lastTouchX[pointer] = screenX.toFloat()
                    lastTouchY[pointer] = screenY.toFloat()
                    return true
                }
                return false
            }

            override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                if (pointer !in pointerOwner.indices) return false

                if (pointer == joyPointerId) {
                    joyPointerId = -1
                }
                if (pointer == lookPointerId) {
                    lookPointerId = -1
                }

                val worldCoords = viewport.unproject(Vector2(screenX.toFloat(), screenY.toFloat()))
                val hitActor = hudOverlay.stage.hit(worldCoords.x, worldCoords.y, true)

                if (hitActor != null) {
                    val tut = tutorialOverlay
                    if (tut != null && tut.table.hasParent()) {
                        if (isActorInHierarchy(hitActor, tut.gotItBtn) || isActorInHierarchy(hitActor, tut.skipBtn)) {
                            tut.dismiss()
                        }
                    }
                    if (isActorInHierarchy(hitActor, hudOverlay.pauseBtn)) {
                        if (isPaused) hidePause() else showPause()
                    }
                }

                pointerOwner[pointer] = PointerOwner.NONE
                lastTouchX[pointer] = 0f
                lastTouchY[pointer] = 0f
                return false
            }

            override fun keyDown(keycode: Int): Boolean {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    val tut = tutorialOverlay
                    if (tut != null && tut.table.hasParent()) {
                        tut.dismiss()
                    } else if (isPaused) {
                        hidePause()
                    } else {
                        showPause()
                    }
                    return true
                }
                return false
            }
        }

        inputMultiplexer.addProcessor(multiTouchProcessor)
        inputMultiplexer.addProcessor(hudOverlay.stage)
        inputMultiplexer.addProcessor(numpad.keyboardInputProcessor)
        inputMultiplexer.addProcessor(stage)
    }

    private fun isActorInHierarchy(child: Actor, targetParent: Actor): Boolean {
        var current: Actor? = child
        while (current != null) {
            if (current == targetParent) return true
            current = current.parent
        }
        return false
    }

    private fun initLevel() {
        resetLevelState()
    }

    private fun resetLevelState() {
        hidePause()

        playerHp = GameConfig.MAX_PLAYER_HP
        activeZombieIndex = 0
        totalAnswersAttempted = 0
        correctAnswersCount = 0
        elapsedTimeSeconds = 0f
        wrongFeedbackTimer = 0f
        correctHideTimer = 0f
        spawnTimer = 0f
        spawnDistanceTraveled = 0f

        isPaused = false
        isGameOver = false
        isLevelComplete = false
        inEncounterMode = false

        playerController.reset(0f, 0f, 0f)
        fppCamera.setPosition(0f, 0f, 0f, false, 0f)
        fppCamera.lookAtTarget(0f, 1.65f, -1f)

        joyPointerId = -1
        lookPointerId = -1
        for (i in pointerOwner.indices) {
            pointerOwner[i] = PointerOwner.NONE
            lastTouchX[i] = 0f
            lastTouchY[i] = 0f
        }

        diedDialog?.hide()

        mathTerminal.clearAnswer()
        mathTerminal.table.isVisible = false
        mathTerminal.table.touchable = Touchable.disabled

        numpad.table.isVisible = false
        numpad.table.touchable = Touchable.disabled

        hudOverlay.updateHP(playerHp)
        hudOverlay.setLevelTitle(activeTitle)
        hudOverlay.updateZombieCount(activeZombieCount, activeZombieCount)
        hudOverlay.updateTimer(0f)

        if (customSpec != null) {
            worldBuilder.buildCustomWorld(activeThemeLevel, levelLayout)
        } else {
            worldBuilder.buildWorld(levelInfo.environmentTheme, activeZombieCount)
        }

        // Generate or Extract Questions: MUST NOT call MathGenerator for Custom Levels!
        val questions: List<MathExpression> = if (customSpec != null) {
            customSpec.questions.mapIndexed { idx, q ->
                MathExpression(q.text, "${q.text} = ?", q.answer, customSpec.themeLevel, idx)
            }
        } else {
            mathGenerator.generateLevelQuestions(
                levelNumber = levelNumber,
                count = activeZombieCount,
                seed = levelInfo.baseSeed
            )
        }

        zombies.clear()
        for (i in 0 until activeZombieCount) {
            val type = ZombieType.getTypeForLevel(activeThemeLevel, i, activeZombieCount)
            val visual = zombieFactory.createVisual(type, activeThemeLevel)
            val instance = visual.instance
            val groundY = ZombieEntity.getGroundYForLevel(activeThemeLevel)
            val zProgress = levelLayout.zombieProgresses[i]
            val spawnPos = levelLayout.path.pointAt(zProgress)
            spawnPos.y = groundY

            val zombie = ZombieEntity(i, type, instance, questions[i], spawnPos, visual)
            zombies.add(zombie)
        }

        // Background zombies around the district (visual only)
        ambientZombies.clear()
        try {
            val spots = com.example.mobiletechnologysolution.game.DistrictDresser.ambientSpots(
                activeThemeLevel, levelLayout.path, levelLayout.safeHouseProgress, levelLayout.zombieProgresses,
                java.util.Random(levelInfo.baseSeed + 4242L)
            )
            val groundY = ZombieEntity.getGroundYForLevel(activeThemeLevel)
            for ((idx, spot) in spots.withIndex()) {
                val t = ZombieType.getTypeForLevel(activeThemeLevel, idx, spots.size + 1).let { if (it == ZombieType.BOSS) ZombieType.SOLDIER else it }
                val v = zombieFactory.createVisual(t, activeThemeLevel)
                if (!v.hasAnimations) continue
                spot.position.y = groundY
                ambientZombies.add(com.example.mobiletechnologysolution.zombies.AmbientZombie(v, spot.position, spot.yawDeg, spot.mode, levelInfo.baseSeed + idx * 31L))
            }
        } catch (e: Throwable) {
            Gdx.app.error("GameScreen", "Ambient zombies failed", e)
        }

        val logMsg = "RESPAWN -> resetLevelState COMPLETE: title='$activeTitle', hp=$playerHp, zombies=${zombies.size}"
        Gdx.app.log("GameScreen", logMsg)
        BootLog.addStep("RespawnReset")
        BootLog.logOk(logMsg)
    }

    private fun setupUILayout() {
        val wWidth = viewport.worldWidth
        val wHeight = viewport.worldHeight

        val safeInsetLeftPx = InsetsProvider.getEffectiveInsetLeft()
        val safeInsetRightPx = InsetsProvider.getEffectiveInsetRight()
        val safeInsetBottomPx = InsetsProvider.getEffectiveInsetBottom()

        val screenW = Gdx.graphics.width.toFloat().coerceAtLeast(1f)
        val safeLeftWorld = (safeInsetLeftPx / screenW) * wWidth
        val safeRightWorld = (safeInsetRightPx / screenW) * wWidth
        val safeBottomWorld = (safeInsetBottomPx / Gdx.graphics.height.toFloat().coerceAtLeast(1f)) * wHeight

        // 1. Position Joystick (Left Bottom)
        val centerVec = JoystickLayoutHelper.calculateJoystickCenterPosition(
            worldWidth = wWidth,
            worldHeight = wHeight,
            safeInsetLeft = safeLeftWorld,
            safeInsetBottom = safeBottomWorld,
            userOffsetFraction = settings.joystickPosXOffset
        )

        joyCenterX = centerVec.x
        joyCenterY = centerVec.y

        val joyX = joyCenterX - joystick.radius
        val joyY = joyCenterY - joystick.radius
        val joystickRightEdge = joyX + (joystick.radius * 2f)

        joystick.touchpad.setPosition(joyX, joyY)
        if (!joystick.touchpad.hasParent()) {
            hudOverlay.stage.addActor(joystick.touchpad)
        }

        // 2. Encounter card (question + numpad) docked on the right, below the HUD row
        val card = TerminalLayoutHelper.calculateRightCard(
            worldWidth = wWidth,
            worldHeight = wHeight,
            cardWidth = com.example.mobiletechnologysolution.ui.MathTerminalPanel.CARD_WIDTH,
            safeInsetRight = safeRightWorld,
            safeInsetBottom = safeBottomWorld
        )
        mathTerminal.table.setPosition(card.x, card.y)
        mathTerminal.table.setSize(card.width, card.height)
        if (!mathTerminal.table.hasParent()) {
            hudOverlay.stage.addActor(mathTerminal.table)
        }
        numpadX = card.x
        numpadY = card.y
        maxNumpadRight = card.x + card.width

        // The joystick fades back while the player is answering
        joystick.touchpad.color.a = if (inEncounterMode) 0.28f else 1f
    }

    override fun show() {
        super.show()
        MusicManager.playGameplayMusic(R.raw.bgm_gameplay)
    }

    override fun render(delta: Float) {
        try {
            com.example.mobiletechnologysolution.utils.FreezeWatchdog.onRenderHeartbeat()
            // Clamp delta time <= 1/30s to prevent camera/physics teleport jitter on first frames
            val clampedDelta = Math.min(delta, 1f / 30f)

            // 1. Clear Screen to Dark Atmosphere
            Gdx.gl.glClearColor(0.05f, 0.05f, 0.08f, 1.0f)
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)

            viewport.apply()

            if (!isPaused && !isGameOver && !isLevelComplete) {
                elapsedTimeSeconds += clampedDelta
                hudOverlay.updateTimer(elapsedTimeSeconds)

                spawnTimer += clampedDelta
                particleSystem.update(clampedDelta)
                updateFeedbackTimers(clampedDelta)
            }
            hudOverlay.tickEffects(clampedDelta)

            setupUILayout()

            // Update player & camera position/vectors
            var moveInputX = 0f
            var moveInputY = 0f

            if (!isMovementLocked) {
                if (joyPointerId != -1) {
                    moveInputX = joystick.knobPercentX
                    moveInputY = joystick.knobPercentY
                } else if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.S) ||
                    Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.D)
                ) {
                    if (Gdx.input.isKeyPressed(Input.Keys.W)) moveInputY += 1f
                    if (Gdx.input.isKeyPressed(Input.Keys.S)) moveInputY -= 1f
                    if (Gdx.input.isKeyPressed(Input.Keys.A)) moveInputX -= 1f
                    if (Gdx.input.isKeyPressed(Input.Keys.D)) moveInputX += 1f
                }

                val oldPos = Vector3(playerController.position)
                val cameraDir = fppCamera.camera.direction
                // True Right vector: Forward x Up = RIGHT (+X)
                val cameraRight = Vector3(cameraDir).crs(fppCamera.camera.up).nor()

                playerController.update(clampedDelta, moveInputX, moveInputY, cameraDir, cameraRight, levelLayout.path)
                val deltaDist = playerController.position.dst(oldPos)
                spawnDistanceTraveled += deltaDist
            }

            fppCamera.setPosition(
                playerController.position.x,
                playerController.position.y,
                playerController.position.z,
                playerController.isMoving,
                clampedDelta
            )

            val isZombiesAlive = activeZombieIndex < zombies.size
            val clampedPos = safeHouseCollider.clampPlayerPosition(playerController.position, isZombiesAlive)
            playerController.position.set(clampedPos)

            val playerPos = fppCamera.camera.position
            for (z in zombies) {
                z.update(clampedDelta, playerPos)
            }
            for (a in ambientZombies) {
                // Only animate background zombies near the player (cheap on phones)
                a.update(clampedDelta, a.position.dst2(playerPos) < 45f * 45f)
            }

            val canTriggerEncounter = spawnTimer >= 2.0f && spawnDistanceTraveled >= 6.0f
            val activeZombie = zombies.getOrNull(activeZombieIndex)

            if (canTriggerEncounter && (activeZombie != null) && activeZombie.isAlive()) {
                val distToActiveZombie = playerPos.dst(activeZombie.position)
                if (distToActiveZombie <= GameConfig.ZOMBIE_TRIGGER_RADIUS && !inEncounterMode) {
                    inEncounterMode = true
                    activeZombie.triggerEncounter()
                    correctHideTimer = 0f
                    wrongFeedbackTimer = 0f

                    fppCamera.lookAtTarget(activeZombie.position.x, activeZombie.position.y + 1.5f, activeZombie.position.z)

                    mathTerminal.setQuestion(
                        activeZombie.mathExpression.formattedDisplay,
                        activeZombie.mathExpression.correctAnswer,
                        index = activeZombieIndex + 1,
                        total = activeZombieCount,
                        topic = if (customSpec != null) "Level kustom" else levelInfo.topic
                    )
                    mathTerminal.table.isVisible = true
                    mathTerminal.table.touchable = Touchable.enabled
                    numpad.table.isVisible = true
                    numpad.table.touchable = Touchable.enabled
                    mathTerminal.playEnter()
                    hudOverlay.showEncounterBanner()
                }
            }

            if (safeHouseCollider.isPlayerInThresholdTriggerZone(playerController.position.x, playerController.position.z, isZombiesAlive)) {
                triggerLevelVictory()
            }

            // Single-Frame First Render Diagnostic Logging
            if (!hasLoggedFirstFrame) {
                hasLoggedFirstFrame = true
                val firstLog = "FIRST FRAME RENDER: title='$activeTitle', theme=$activeThemeLevel, camPos=${fppCamera.camera.position}, camDir=${fppCamera.camera.direction}, zombies=${zombies.size}, identity=${worldBuilder.activeIdentity?.themeName}"
                Gdx.app.log("GameScreenRender", firstLog)
                BootLog.addStep("GameScreenRender_FirstFrame")
                BootLog.logOk(firstLog)
            }

            // 2. 3D ModelBatch Pass
            if (game.spriteBatch.isDrawing) {
                game.spriteBatch.end()
            }

            game.modelBatch.begin(fppCamera.camera)
            worldBuilder.render(game.modelBatch, fppCamera.camera)

            for (z in zombies) {
                if (z.shouldRender()) {
                    game.modelBatch.render(z.instance, worldBuilder.environment)
                }
            }
            for (a in ambientZombies) {
                if (a.position.dst2(playerPos) < 70f * 70f) game.modelBatch.render(a.instance, worldBuilder.environment)
            }

            particleSystem.render(game.modelBatch)
            game.modelBatch.end()

            // 3. 2D HUD & Stage Render Pass
            if (game.spriteBatch.isDrawing) {
                game.spriteBatch.end()
            }

            val pathLen = levelLayout.path.totalLength
            val glbCalled = if (worldBuilder.glbDipanggil) "ya" else "tidak"
            val origH = worldBuilder.firstPropOrigHeight
            val scaleF = worldBuilder.firstPropScaleFactor
            val finalH = worldBuilder.firstPropFinalHeight
            val minInnerX = worldBuilder.firstPropMinInnerX

            hudOverlay.updateGLBDebugText(
                "BUILD-V3 L$levelNumber: glbDipanggil=$glbCalled, len=${String.format(Locale.US, "%.1f", pathLen)}m, placed=${worldBuilder.glbPlacedInstancesCount}, rendered=${worldBuilder.glbRenderedInstancesCount}\n1stProp: origH=${String.format(Locale.US, "%.2f", origH)}m, scaleF=${String.format(Locale.US, "%.2f", scaleF)}, finalH=${String.format(Locale.US, "%.2f", finalH)}m, minInnerX=${String.format(Locale.US, "%.2f", minInnerX)}m"
            )

            hudOverlay.stage.act(clampedDelta)
            hudOverlay.stage.draw()

            stage.act(clampedDelta)
            stage.draw()

            if (levelIntroOverlay != null) {
                levelIntroOverlay?.update(clampedDelta)
                if (levelIntroOverlay?.isFinished == true) {
                    levelIntroOverlay = null
                }
            }

            // Always render error or diagnostics overlays at end of frame
            if (lastError.isNotEmpty()) {
                renderErrorBanner()
            }

            if (GameConfig.SHOW_DIAGNOSTICS) {
                renderDiagnosticOverlay()
            }

        } catch (e: Throwable) {
            Gdx.app.error("GameScreen", "CRITICAL RENDER EXCEPTION on $screenName", e)
            lastError = "Render Error: ${e.localizedMessage}"
            BootLog.logFail("GameScreenRender", e)
        }
    }

    private fun validateAnswer() {
        val activeZombie = zombies.getOrNull(activeZombieIndex) ?: return
        val typedAnswerStr = mathTerminal.currentTypedString

        if (typedAnswerStr.isBlank() || typedAnswerStr == "-") return
        // Ignore re-submits while the wrong-answer feedback is still on screen (prevents double HP loss from a double tap)
        if (wrongFeedbackTimer > 0f) return

        totalAnswersAttempted++
        val typedInt = typedAnswerStr.toIntOrNull()

        if (typedInt == activeZombie.mathExpression.correctAnswer) {
            correctAnswersCount++
            game.audioManager.playCorrect()
            game.audioManager.playZombieDeath()

            mathTerminal.flashCorrectFeedback()

            activeZombie.triggerDeath()
            particleSystem.spawnBurst(activeZombie.position.x, activeZombie.position.y + 1.2f, activeZombie.position.z, activeZombie.type.skinColor, 25)

            // Keep the panel visible (input disabled) so the player sees the "correct" feedback, then hide it.
            mathTerminal.table.touchable = Touchable.disabled
            numpad.table.touchable = Touchable.disabled
            correctHideTimer = CORRECT_FEEDBACK_HOLD_SECONDS
            inEncounterMode = false

            activeZombieIndex++
            val remainingZombies = (zombies.size - activeZombieIndex).coerceAtLeast(0)
            hudOverlay.updateZombieCount(remainingZombies, activeZombieCount)

        } else {
            game.audioManager.playWrong()
            game.audioManager.playDamage()
            mathTerminal.flashWrongFeedback()
            activeZombie.triggerLungeAttack()
            wrongFeedbackTimer = WRONG_FEEDBACK_SECONDS
            try { Gdx.input.vibrate(60) } catch (_: Throwable) {}

            if (AdminConfig.godMode) {
                hudOverlay.triggerDamageFlash()
            } else {
                playerHp--
                hudOverlay.updateHP(playerHp)
                hudOverlay.triggerDamageFlash()

                if (playerHp <= 0) {
                    triggerGameOver()
                }
            }
        }
    }

    private fun skipActiveZombie() {
        val activeZombie = zombies.getOrNull(activeZombieIndex) ?: return

        correctAnswersCount++
        totalAnswersAttempted++
        game.audioManager.playZombieDeath()

        activeZombie.triggerDeath()
        particleSystem.spawnBurst(activeZombie.position.x, activeZombie.position.y + 1.2f, activeZombie.position.z, activeZombie.type.skinColor, 25)

        mathTerminal.table.isVisible = false
        mathTerminal.table.touchable = Touchable.disabled
        numpad.table.isVisible = false
        numpad.table.touchable = Touchable.disabled
        inEncounterMode = false

        activeZombieIndex++
        val remainingZombies = (zombies.size - activeZombieIndex).coerceAtLeast(0)
        hudOverlay.updateZombieCount(remainingZombies, activeZombieCount)
    }

    private fun updateFeedbackTimers(delta: Float) {
        if (correctHideTimer > 0f) {
            correctHideTimer -= delta
            if (correctHideTimer <= 0f) {
                correctHideTimer = 0f
                if (!inEncounterMode) mathTerminal.playExit { if (!inEncounterMode) hideEncounterUi() }
            }
        }
        if (wrongFeedbackTimer > 0f) {
            wrongFeedbackTimer -= delta
            if (wrongFeedbackTimer <= 0f) {
                wrongFeedbackTimer = 0f
                if (inEncounterMode && !isGameOver) mathTerminal.clearAnswer()
            }
        }
    }

    private fun hideEncounterUi() {
        correctHideTimer = 0f
        wrongFeedbackTimer = 0f
        mathTerminal.table.isVisible = false
        mathTerminal.table.touchable = Touchable.disabled
        numpad.table.isVisible = false
        numpad.table.touchable = Touchable.disabled
    }

    private fun triggerGameOver() {
        isGameOver = true
        hideEncounterUi()
        diedDialog = YouDiedScreen(
            skin = game.uiStyleFactory.skin,
            onRespawn = {
                resetLevelState()
            },
            onMainMenu = {
                game.screenManager.showLevelSelect()
            },
            activeTheme = levelTheme,
            zombiesBeaten = activeZombieIndex,
            zombiesTotal = activeZombieCount
        )
        diedDialog?.showInStage(hudOverlay.stage)
    }

    private fun triggerLevelVictory() {
        isLevelComplete = true
        val accuracy = if (totalAnswersAttempted > 0) correctAnswersCount.toFloat() / totalAnswersAttempted else 1.0f

        val starsEarned = if (playerHp >= 5) 3 else if (playerHp >= 3) 2 else 1

        if (customSpec != null) {
            val calculatedScore = (playerHp * 500) + ((accuracy * 1000).toInt()) + Math.max(0, (300 - elapsedTimeSeconds).toInt() * 10)
            game.customLevelRepository.updateCustomLevelBestScore(customSpec.levelId, calculatedScore)
        } else {
            val user = game.userRepository.getCurrentUser()
            val userId = user?.id ?: -1L
            val calculatedScore = ((playerHp * 200) + (accuracy * 300)).toInt()

            game.progressManager.completeLevel(levelNumber, starsEarned, calculatedScore, userId)

            if (user != null && user.id > 0) {
                game.progressRepository.saveProgress(user.id, levelNumber, starsEarned, calculatedScore, elapsedTimeSeconds) { _ -> }
            }
        }

        game.setScreen(LevelCompleteScreen(game, levelNumber, playerHp, accuracy, elapsedTimeSeconds, customSpec))
    }

    private fun teleportToSafeHouse() {
        hidePause()

        val targetPos = levelLayout.path.pointAt((levelLayout.safeHouseProgress - 0.005f).coerceAtLeast(0f))
        playerController.position.set(targetPos)
        playerController.reset(targetPos.x, targetPos.y, targetPos.z)

        val safeHousePos = levelLayout.path.pointAt(levelLayout.safeHouseProgress)
        fppCamera.setPosition(targetPos.x, targetPos.y, targetPos.z, false, elapsedTimeSeconds)
        fppCamera.lookAtTarget(safeHousePos.x, safeHousePos.y + 1.5f, safeHousePos.z)

        inEncounterMode = false
        mathTerminal.clearAnswer()
        mathTerminal.table.isVisible = false
        mathTerminal.table.touchable = Touchable.disabled
        numpad.table.isVisible = false
        numpad.table.touchable = Touchable.disabled

        val logMsg = "ADMIN TELEPORT -> Teleported to Safe House at $targetPos for '$activeTitle'"
        Gdx.app.log("GameScreen", logMsg)
        BootLog.addStep("AdminTeleport")
        BootLog.logOk(logMsg)
    }

    private fun showPause() {
        if (isGameOver || isLevelComplete) return
        if (isPaused && pauseDialog != null) return

        isPaused = true

        hidePause()

        val dialog = PauseScreen(
            skin = game.uiStyleFactory.skin,
            settings = settings,
            onResume = {
                hidePause()
            },
            onRestart = {
                hidePause()
                resetLevelState()
            },
            onMainMenu = {
                hidePause()
                game.screenManager.showLevelSelect()
            },
            onTeleportToSafeHouse = {
                teleportToSafeHouse()
            }
        )
        pauseDialog = dialog
        dialog.showInStage(hudOverlay.stage)
    }

    private fun hidePause() {
        pauseDialog?.hide()
        pauseDialog = null
        isPaused = false
    }

    override fun dispose() {
        particleSystem.dispose()
        hudOverlay.dispose()
        worldBuilder.dispose()
        zombieFactory.dispose()
        shapeRenderer.dispose()
        levelIntroOverlay = null
        super.dispose()
    }
}
