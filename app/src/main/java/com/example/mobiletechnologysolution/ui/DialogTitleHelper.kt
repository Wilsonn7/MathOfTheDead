package com.example.mobiletechnologysolution.ui

/**
 * Context-Aware System Input Dialog Title Helper.
 * Determines explicit titles ("Login", "Register", "Admin Login") per flow without hardcoding.
 */
object DialogTitleHelper {

    fun getDialogTitle(isRegisterMode: Boolean = false, isAdminFlow: Boolean = false): String {
        return when {
            isAdminFlow -> "Admin Login"
            isRegisterMode -> "Register"
            else -> "Login"
        }
    }
}
