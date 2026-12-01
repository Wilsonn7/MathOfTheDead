package com.example.mobiletechnologysolution.data

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Preferences

/**
 * Single Source of Truth for Admin Mode State & Security Credential Verification.
 * Reads/writes Preferences("admin_v1").
 */
object AdminManager {

    const val PREF_KEY = "admin_v1"

    private const val EXPECTED_USERNAME = "Son"
    private const val EXPECTED_PASSWORD = "Sontest"

    data class VerificationResult(
        val isSuccess: Boolean,
        val reason: String
    )

    private fun getPrefs(): Preferences {
        return Gdx.app.getPreferences(PREF_KEY)
    }

    var isAdmin: Boolean
        get() = AdminConfig.ADMIN_MODE_ENABLED && getPrefs().getBoolean("isAdmin", false)
        set(value) {
            val p = getPrefs()
            p.putBoolean("isAdmin", value)
            p.flush()
        }

    var unlockAllLevels: Boolean
        get() = isAdmin && getPrefs().getBoolean("unlockAllLevels", true)
        set(value) {
            val p = getPrefs()
            p.putBoolean("unlockAllLevels", value)
            p.flush()
        }

    var showAnswerHint: Boolean
        get() = isAdmin && getPrefs().getBoolean("showAnswerHint", true)
        set(value) {
            val p = getPrefs()
            p.putBoolean("showAnswerHint", value)
            p.flush()
        }

    var godMode: Boolean
        get() = isAdmin && getPrefs().getBoolean("godMode", true)
        set(value) {
            val p = getPrefs()
            p.putBoolean("godMode", value)
            p.flush()
        }

    var autoSolve: Boolean
        get() = isAdmin && getPrefs().getBoolean("autoSolve", true)
        set(value) {
            val p = getPrefs()
            p.putBoolean("autoSolve", value)
            p.flush()
        }

    var skipZombie: Boolean
        get() = isAdmin && getPrefs().getBoolean("skipZombie", true)
        set(value) {
            val p = getPrefs()
            p.putBoolean("skipZombie", value)
            p.flush()
        }

    var failedAttempts: Int
        get() = getPrefs().getInteger("failedAttempts", 0)
        set(value) {
            val p = getPrefs()
            p.putInteger("failedAttempts", value)
            p.flush()
        }

    var lockoutUntilTimestamp: Long
        get() = getPrefs().getLong("lockoutUntilTimestamp", 0L)
        set(value) {
            val p = getPrefs()
            p.putLong("lockoutUntilTimestamp", value)
            p.flush()
        }

    fun isLockoutActive(): Boolean {
        val now = System.currentTimeMillis()
        if (now < lockoutUntilTimestamp) {
            return true
        }
        if (lockoutUntilTimestamp > 0L && now >= lockoutUntilTimestamp) {
            failedAttempts = 0
            lockoutUntilTimestamp = 0L
        }
        return false
    }

    fun getRemainingLockoutSeconds(): Int {
        val now = System.currentTimeMillis()
        val remaining = (lockoutUntilTimestamp - now) / 1000L
        return remaining.coerceAtLeast(0L).toInt()
    }

    fun verifyLoginCredentialsDetailed(userInputUser: String, userInputPass: String): VerificationResult {
        val cleanUser = userInputUser.trim().replace("\u00A0", "").replace("\n", "").replace("\r", "")
        val cleanPass = userInputPass.trim().replace("\u00A0", "").replace("\n", "").replace("\r", "")

        if (cleanUser.isEmpty()) {
            return VerificationResult(false, "input kosong")
        }
        if (cleanPass.isEmpty()) {
            return VerificationResult(false, "input kosong")
        }
        if (!cleanUser.equals(EXPECTED_USERNAME, ignoreCase = true)) {
            return VerificationResult(false, "username beda")
        }
        if (cleanPass != EXPECTED_PASSWORD) {
            return VerificationResult(false, "password beda")
        }

        return VerificationResult(true, "ok")
    }

    fun verifyLoginCredentials(user: String, pass: String): Boolean {
        return verifyLoginCredentialsDetailed(user, pass).isSuccess
    }

    fun setAdminLoggedIn() {
        val p = getPrefs()
        p.putBoolean("isAdmin", true)
        p.putBoolean("unlockAllLevels", true)
        p.putBoolean("showAnswerHint", true)
        p.putBoolean("godMode", true)
        p.putBoolean("autoSolve", true)
        p.putBoolean("skipZombie", true)
        p.putInteger("failedAttempts", 0)
        p.putLong("lockoutUntilTimestamp", 0L)
        p.flush()
    }

    fun logout() {
        val p = getPrefs()
        p.putBoolean("isAdmin", false)
        p.putBoolean("unlockAllLevels", false)
        p.putBoolean("showAnswerHint", false)
        p.putBoolean("godMode", false)
        p.putBoolean("autoSolve", false)
        p.putBoolean("skipZombie", false)
        p.flush()
    }
}
