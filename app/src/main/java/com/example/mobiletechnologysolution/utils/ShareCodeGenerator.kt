package com.example.mobiletechnologysolution.utils

import java.security.SecureRandom

/**
 * Utility for generating 6-character unique share codes for Custom Levels.
 * Excludes ambiguous characters (0, O, 1, I, L) for crystal-clear readability.
 */
object ShareCodeGenerator {

    private const val ALPHABET = "23456789ABCDEFGHJKMNPQRSTUVWXYZ"
    private val random = SecureRandom()

    fun generate(): String {
        val sb = StringBuilder(6)
        for (i in 0 until 6) {
            val idx = random.nextInt(ALPHABET.length)
            sb.append(ALPHABET[idx])
        }
        return sb.toString()
    }

    fun isValid(code: String): Boolean {
        val trimmed = code.trim().uppercase()
        if (trimmed.length != 6) return false
        return trimmed.all { it in ALPHABET }
    }
}
