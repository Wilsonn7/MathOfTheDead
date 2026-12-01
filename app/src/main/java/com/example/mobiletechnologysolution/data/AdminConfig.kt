package com.example.mobiletechnologysolution.data

/**
 * Delegation wrapper pointing to AdminManager (Single Source of Truth).
 */
object AdminConfig {

    var ADMIN_MODE_ENABLED: Boolean = true

    val isLoggedIn: Boolean
        get() = AdminManager.isAdmin

    val unlockAllLevels: Boolean
        get() = AdminManager.unlockAllLevels

    val showAnswerHint: Boolean
        get() = AdminManager.showAnswerHint

    val godMode: Boolean
        get() = AdminManager.godMode

    val autoSolve: Boolean
        get() = AdminManager.autoSolve

    val skipZombie: Boolean
        get() = AdminManager.skipZombie

    fun isLockoutActive(): Boolean = AdminManager.isLockoutActive()

    fun getRemainingLockoutSeconds(): Int = AdminManager.getRemainingLockoutSeconds()

    fun logout() = AdminManager.logout()
}
