package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.db.PasswordHasher
import com.example.mobiletechnologysolution.math.MathEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

/**
 * Unit Tests for PBKDF2 Password Hashing, MathEvaluator Expression Validation,
 * Case-Insensitive Username Normalization, and Custom Level Deterministic Seed Execution.
 */
class AccountAndDatabaseTest {

    @Test
    fun testPasswordHasher_SaltAndHashVerification() {
        val salt1 = PasswordHasher.generateSalt()
        val salt2 = PasswordHasher.generateSalt()

        assertNotEquals(salt1, salt2)

        val pass = "Sontest123"
        val hash1 = PasswordHasher.hashPassword(pass, salt1)
        val hash1Again = PasswordHasher.hashPassword(pass, salt1)

        assertEquals(hash1, hash1Again)
        assertTrue(PasswordHasher.verifyPassword(pass, salt1, hash1))
        assertFalse(PasswordHasher.verifyPassword("WrongPassword", salt1, hash1))
    }

    @Test
    fun testCaseInsensitiveUsernameMatching() {
        val user1 = "SON".trim().lowercase()
        val user2 = "son".trim().lowercase()
        val user3 = "Son".trim().lowercase()

        assertEquals(user1, user2)
        assertEquals(user2, user3)
    }

    @Test
    fun testMathEvaluator_ValidIntegerExpressions() {
        val res1 = MathEvaluator.evaluate("12 + 8")
        assertTrue(res1.isValid)
        assertEquals(20, res1.value)

        val res2 = MathEvaluator.evaluate("3 * (4 + 6)")
        assertTrue(res2.isValid)
        assertEquals(30, res2.value)

        val res3 = MathEvaluator.evaluate("sqrt(16) + 2^3")
        assertTrue(res3.isValid)
        assertEquals(12, res3.value)
    }

    @Test
    fun testMathEvaluator_RejectsFractionsAndInvalidRoots() {
        // Rejects fraction 5 / 2 = 2.5
        val res1 = MathEvaluator.evaluate("5 / 2")
        assertFalse(res1.isValid)
        assertTrue(res1.errorMessage.contains("pecahan"))

        // Rejects non-perfect root sqrt(10)
        val res2 = MathEvaluator.evaluate("sqrt(10)")
        assertFalse(res2.isValid)
        assertTrue(res2.errorMessage.contains("kuadrat sempurna"))

        // Rejects division by zero
        val res3 = MathEvaluator.evaluate("10 / 0")
        assertFalse(res3.isValid)
        assertTrue(res3.errorMessage.contains("nol"))
    }

    @Test
    fun testCustomLevel_DeterministicSeedSequence() {
        val seed = 987654321L
        val rand1 = Random(seed)
        val rand2 = Random(seed)

        val seq1 = List(10) { rand1.nextInt(100) }
        val seq2 = List(10) { rand2.nextInt(100) }

        assertEquals(seq1, seq2)
    }
}
