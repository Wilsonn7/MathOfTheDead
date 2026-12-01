package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.ui.DialogTitleHelper
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit Test Suite verifying context-aware system input dialog titles.
 * Ensures regular user login shows "Login", register shows "Register", and admin flow shows "Admin Login".
 */
class DialogTitleTest {

    @Test
    fun testDialogTitle_RegularUserLoginFlowReturnsLogin() {
        val title = DialogTitleHelper.getDialogTitle(isRegisterMode = false, isAdminFlow = false)
        assertEquals("Login", title)
    }

    @Test
    fun testDialogTitle_RegularUserRegisterFlowReturnsRegister() {
        val title = DialogTitleHelper.getDialogTitle(isRegisterMode = true, isAdminFlow = false)
        assertEquals("Register", title)
    }

    @Test
    fun testDialogTitle_AdminAuthFlowReturnsAdminLogin() {
        val title = DialogTitleHelper.getDialogTitle(isRegisterMode = false, isAdminFlow = true)
        assertEquals("Admin Login", title)
    }
}
