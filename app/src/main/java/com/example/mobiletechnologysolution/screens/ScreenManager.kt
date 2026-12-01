package com.example.mobiletechnologysolution.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.utils.Disposable
import com.example.mobiletechnologysolution.MathOfTheDeadGame
import com.example.mobiletechnologysolution.db.CustomLevelEntity
import com.example.mobiletechnologysolution.game.CustomLevelSpec
import com.example.mobiletechnologysolution.game.LevelSource
import com.example.mobiletechnologysolution.utils.BootLog

/**
 * Screen Manager handling synchronous navigation and screen transitions.
 * Logs every navigation step to BootLog and catches creation errors gracefully onto screen error banners.
 */
class ScreenManager(val game: MathOfTheDeadGame) : Disposable {

    fun showSplash() {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> SplashScreen")
            BootLog.addStep("Nav_SplashScreen")
            val nextScreen = SplashScreen(game)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_SplashScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show Splash screen", e)
            BootLog.logFail("Nav_SplashScreen", e)
            (game.screen as? BaseScreen)?.lastError = "Splash Failed: ${e.localizedMessage}"
        }
    }

    fun showLogin() {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> LoginScreen")
            BootLog.addStep("Nav_LoginScreen")
            val nextScreen = LoginScreen(game)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_LoginScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show Login screen", e)
            BootLog.logFail("Nav_LoginScreen", e)
            (game.screen as? BaseScreen)?.lastError = "Login Failed: ${e.localizedMessage}"
        }
    }

    fun showMainMenu() {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> MainMenuScreen")
            BootLog.addStep("Nav_MainMenuScreen")
            val nextScreen = MainMenuScreen(game)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_MainMenuScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show MainMenu screen", e)
            BootLog.logFail("Nav_MainMenuScreen", e)
            (game.screen as? BaseScreen)?.lastError = "MainMenu Failed: ${e.localizedMessage}"
        }
    }

    fun showLevelSelect() {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> LevelSelectScreen")
            BootLog.addStep("Nav_LevelSelectScreen")
            val nextScreen = LevelSelectScreen(game)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_LevelSelectScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show LevelSelect screen", e)
            BootLog.logFail("Nav_LevelSelectScreen", e)
            (game.screen as? BaseScreen)?.lastError = "LevelSelect Failed: ${e.localizedMessage}"
        }
    }

    fun showQuestionBank() {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> QuestionBankScreen")
            BootLog.addStep("Nav_QuestionBankScreen")
            val nextScreen = QuestionBankScreen(game)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_QuestionBankScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show QuestionBank screen", e)
            BootLog.logFail("Nav_QuestionBankScreen", e)
            (game.screen as? BaseScreen)?.lastError = "QuestionBank Failed: ${e.localizedMessage}"
        }
    }

    fun showCustomLevelManager() {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> CustomLevelManagerScreen")
            BootLog.addStep("Nav_CustomLevelManagerScreen")
            val nextScreen = CustomLevelManagerScreen(game)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_CustomLevelManagerScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show CustomLevelManager screen", e)
            BootLog.logFail("Nav_CustomLevelManagerScreen", e)
            (game.screen as? BaseScreen)?.lastError = "CustomLevelManager Failed: ${e.localizedMessage}"
        }
    }

    fun showCreateCustomLevel(editingLevel: CustomLevelEntity? = null) {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> CreateCustomLevelScreen V2")
            BootLog.addStep("Nav_CreateCustomLevelScreen")
            val nextScreen = CreateCustomLevelScreen(game, editingLevel)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_CreateCustomLevelScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show CreateCustomLevel screen", e)
            BootLog.logFail("Nav_CreateCustomLevelScreen", e)
            (game.screen as? BaseScreen)?.lastError = "CreateCustomLevel Failed: ${e.localizedMessage}"
        }
    }

    fun showFriendGame(friendLevel: com.example.mobiletechnologysolution.db.FriendLevelEntity) {
        try {
            val customLvl = friendLevel.customLevel
            if (customLvl == null || friendLevel.questions.isEmpty()) {
                val errMsg = "Level ini belum punya soal atau sudah dihapus oleh pembuatnya."
                Gdx.app.error("ScreenManager", "Cannot launch Friend Game: $errMsg")
                (game.screen as? BaseScreen)?.lastError = errMsg
                game.audioManager.playWrong()
                return
            }

            Gdx.app.log("ScreenManager", "Navigating -> FriendGameScreen('${customLvl.title}', ID=${customLvl.id})")
            BootLog.addStep("Nav_FriendGameScreen_${customLvl.id}")

            val spec = CustomLevelSpec(
                levelId = customLvl.id,
                title = customLvl.title,
                themeLevel = customLvl.themeLevel,
                questions = friendLevel.questions,
                seed = customLvl.seed,
                isFriendLevel = true,
                friendUserId = friendLevel.userId
            )

            val nextScreen = GameScreen(
                game = game,
                levelNumber = customLvl.themeLevel,
                levelSource = LevelSource.Custom(spec)
            )
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_FriendGameScreen_${customLvl.id}")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show Friend Game screen", e)
            BootLog.logFail("ScreenManager", e)
            (game.screen as? BaseScreen)?.lastError = "FriendGame Failed: ${e.localizedMessage}"
        }
    }

    fun showGame(levelNumber: Int) {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> GameScreen(Level $levelNumber)")
            BootLog.addStep("Nav_GameScreen_$levelNumber")
            val nextScreen = GameScreen(game, levelNumber, LevelSource.BuiltIn(levelNumber))
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_GameScreen_$levelNumber")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show Game screen for level $levelNumber", e)
            BootLog.logFail("Nav_GameScreen_$levelNumber", e)
            (game.screen as? BaseScreen)?.lastError = "GameScreen $levelNumber Failed: ${e.localizedMessage}"
        }
    }

    fun showCustomGame(customLevel: CustomLevelEntity) {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> CustomGameScreen('${customLevel.title}', ID=${customLevel.id})")
            BootLog.addStep("Nav_CustomGameScreen_${customLevel.id}")

            game.customLevelRepository.getQuestionsForCustomLevel(customLevel.id) { questions ->
                val qCount = questions.size
                if (qCount < 3) {
                    val errMsg = "Butuh minimal 3 soal. Kamu baru punya $qCount."
                    Gdx.app.error("ScreenManager", "Cannot launch Custom Game: $errMsg")
                    (game.screen as? BaseScreen)?.lastError = errMsg
                    game.audioManager.playWrong()
                    return@getQuestionsForCustomLevel
                }

                val spec = CustomLevelSpec(
                    levelId = customLevel.id,
                    title = customLevel.title,
                    themeLevel = customLevel.themeLevel,
                    questions = questions,
                    seed = customLevel.seed
                )

                val nextScreen = GameScreen(
                    game = game,
                    levelNumber = customLevel.themeLevel,
                    levelSource = LevelSource.Custom(spec)
                )
                game.setScreen(nextScreen)
                BootLog.logOk("Nav_CustomGameScreen_${customLevel.id}")
            }
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show Custom Game screen", e)
            BootLog.logFail("Nav_CustomGameScreen_${customLevel.id}", e)
            (game.screen as? BaseScreen)?.lastError = "CustomGame Failed: ${e.localizedMessage}"
        }
    }

    fun showSettings() {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> SettingsScreen")
            BootLog.addStep("Nav_SettingsScreen")
            val nextScreen = SettingsScreen(game)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_SettingsScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show Settings screen", e)
            BootLog.logFail("Nav_SettingsScreen", e)
            (game.screen as? BaseScreen)?.lastError = "Settings Failed: ${e.localizedMessage}"
        }
    }

    fun showZombieGallery() {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> ZombieGalleryScreen")
            BootLog.addStep("Nav_ZombieGalleryScreen")
            val nextScreen = ZombieGalleryScreen(game)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_ZombieGalleryScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show Zombie Gallery screen", e)
            BootLog.logFail("Nav_ZombieGalleryScreen", e)
            (game.screen as? BaseScreen)?.lastError = "ZombieGallery Failed: ${e.localizedMessage}"
        }
    }

    fun showSafeHouseGallery() {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> SafeHouseGalleryScreen")
            BootLog.addStep("Nav_SafeHouseGalleryScreen")
            val nextScreen = SafeHouseGalleryScreen(game)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_SafeHouseGalleryScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show SafeHouse Gallery screen", e)
            BootLog.logFail("Nav_SafeHouseGalleryScreen", e)
            (game.screen as? BaseScreen)?.lastError = "SafeHouseGallery Failed: ${e.localizedMessage}"
        }
    }

    fun showEndpointGallery() {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> EndpointGalleryScreen")
            BootLog.addStep("Nav_EndpointGalleryScreen")
            val nextScreen = EndpointGalleryScreen(game)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_EndpointGalleryScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show Endpoint Gallery screen", e)
            BootLog.logFail("Nav_EndpointGalleryScreen", e)
            (game.screen as? BaseScreen)?.lastError = "EndpointGallery Failed: ${e.localizedMessage}"
        }
    }

    fun showLevelGallery() {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> LevelGalleryScreen")
            BootLog.addStep("Nav_LevelGalleryScreen")
            val nextScreen = LevelGalleryScreen(game)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_LevelGalleryScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show Level Gallery screen", e)
            BootLog.logFail("Nav_LevelGalleryScreen", e)
            (game.screen as? BaseScreen)?.lastError = "LevelGallery Failed: ${e.localizedMessage}"
        }
    }

    fun showLevelComplete(levelNumber: Int, hpRemaining: Int, accuracy: Float, elapsedTimeSeconds: Float) {
        try {
            Gdx.app.log("ScreenManager", "Navigating -> LevelCompleteScreen")
            BootLog.addStep("Nav_LevelCompleteScreen")
            val nextScreen = LevelCompleteScreen(game, levelNumber, hpRemaining, accuracy, elapsedTimeSeconds)
            game.setScreen(nextScreen)
            BootLog.logOk("Nav_LevelCompleteScreen")
        } catch (e: Throwable) {
            Gdx.app.error("ScreenManager", "Failed to show LevelComplete screen", e)
            BootLog.logFail("Nav_LevelCompleteScreen", e)
            (game.screen as? BaseScreen)?.lastError = "LevelComplete Failed: ${e.localizedMessage}"
        }
    }

    override fun dispose() {
        game.screen?.dispose()
    }
}
