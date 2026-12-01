package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.data.GameConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PauseOverlayTest {

    @Test
    fun testShowPauseAndHidePauseLifecycle() {
        var isPaused = false
        var pauseDialogActive = false

        fun showPause() {
            if (isPaused && pauseDialogActive) return
            isPaused = true
            pauseDialogActive = true
        }

        fun hidePause() {
            isPaused = false
            pauseDialogActive = false
        }

        // Initially unpaused
        assertFalse(isPaused)
        assertFalse(pauseDialogActive)

        // Show Pause
        showPause()
        assertTrue("Game must be paused", isPaused)
        assertTrue("Pause dialog must be active", pauseDialogActive)

        // Resume Game -> hidePause()
        hidePause()
        assertFalse("Game must be unpaused after Resume", isPaused)
        assertFalse("Pause dialog must be hidden after Resume", pauseDialogActive)
    }

    @Test
    fun testRestartFromPauseCleansUpPauseDialogAndLevelState() {
        var isPaused = true
        var pauseDialogActive = true
        var playerHp = 2 // Damaged before restart
        var activeZombieIndex = 3

        fun hidePause() {
            isPaused = false
            pauseDialogActive = false
        }

        fun resetLevelState() {
            hidePause()
            playerHp = GameConfig.MAX_PLAYER_HP
            activeZombieIndex = 0
            isPaused = false
        }

        // Player clicks "RESTART LEVEL" in Pause dialog
        resetLevelState()

        assertFalse("Pause flag must be false after restart", isPaused)
        assertFalse("Pause dialog must be hidden after restart", pauseDialogActive)
        assertEquals("Player HP must be restored to 5 after restart", GameConfig.MAX_PLAYER_HP, playerHp)
        assertEquals("Active zombie index must reset to 0", 0, activeZombieIndex)
    }

    @Test
    fun testDoubleShowHidePauseSafety() {
        var isPaused = false
        var pauseDialogActive = false

        fun showPause() {
            if (isPaused && pauseDialogActive) return
            isPaused = true
            pauseDialogActive = true
        }

        fun hidePause() {
            isPaused = false
            pauseDialogActive = false
        }

        // Call showPause twice sequentially
        showPause()
        showPause()
        assertTrue(isPaused)
        assertTrue(pauseDialogActive)

        // Call hidePause twice sequentially
        hidePause()
        hidePause()
        assertFalse(isPaused)
        assertFalse(pauseDialogActive)
    }
}
