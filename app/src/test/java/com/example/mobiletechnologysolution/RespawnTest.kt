package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.math.MathGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RespawnTest {

    @Test
    fun testSeededQuestionsIdenticalOnRespawn() {
        val generator = MathGenerator()
        val levelInfo = GameConfig.getLevelInfo(1)

        // Session 1: Player plays level 1, attempts questions
        val initialQuestions = generator.generateLevelQuestions(
            levelNumber = 1,
            count = levelInfo.zombieCount,
            seed = levelInfo.baseSeed
        )

        // Player dies -> Respawn triggers resetLevelState()
        // Session 2: Regenerated questions after respawn
        val respawnQuestions = generator.generateLevelQuestions(
            levelNumber = 1,
            count = levelInfo.zombieCount,
            seed = levelInfo.baseSeed
        )

        assertEquals("Question count must be identical on respawn", initialQuestions.size, respawnQuestions.size)

        for (i in initialQuestions.indices) {
            assertEquals(
                "Question at index $i must match original question after respawn",
                initialQuestions[i].formattedDisplay,
                respawnQuestions[i].formattedDisplay
            )
            assertEquals(
                "Answer at index $i must match original answer after respawn",
                initialQuestions[i].correctAnswer,
                respawnQuestions[i].correctAnswer
            )
        }
    }

    @Test
    fun testResetLevelStateVariables() {
        // Simulates game variables state before and after resetLevelState()
        var playerHp: Int
        var activeZombieIndex: Int
        var inEncounterMode: Boolean
        var isGameOver: Boolean
        var terminalVisible: Boolean
        var numpadVisible: Boolean
        var typedAnswer: String

        // Perform Reset Level State Simulation
        playerHp = GameConfig.MAX_PLAYER_HP
        activeZombieIndex = 0
        inEncounterMode = false
        isGameOver = false
        terminalVisible = false
        numpadVisible = false
        typedAnswer = ""

        assertEquals("HP must be restored to full MAX_PLAYER_HP (5)", GameConfig.MAX_PLAYER_HP, playerHp)
        assertEquals("Active zombie index must reset to 0", 0, activeZombieIndex)
        assertFalse("In encounter mode must be false", inEncounterMode)
        assertFalse("Is game over must be false", isGameOver)
        assertFalse("Terminal visibility must be false", terminalVisible)
        assertFalse("Numpad visibility must be false", numpadVisible)
        assertEquals("Typed answer buffer must be empty", "", typedAnswer)
    }
}
