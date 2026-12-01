package com.example.mobiletechnologysolution.math

import kotlin.math.sqrt

/**
 * Independent Math Expression Evaluator.
 * Parses infix expressions with +, -, *, /, ^, sqrt(), and parentheses.
 * Validates that results are exact integers, non-fractional, non-div-by-zero, and non-negative roots.
 */
object MathEvaluator {

    data class EvalResult(
        val isValid: Boolean,
        val value: Int,
        val errorMessage: String
    )

    fun evaluate(expression: String): EvalResult {
        val clean = expression.trim().replace(" ", "")
        if (clean.isBlank()) return EvalResult(false, 0, "Soal tidak boleh kosong")

        return try {
            val parser = Parser(clean)
            val valDouble = parser.parseExpression()

            if (!valDouble.isFinite()) {
                return EvalResult(false, 0, "Hasil tidak terdefinisi / Pembagian nol")
            }

            val valInt = valDouble.toInt()
            if (abs(valDouble - valInt) > 1e-6) {
                return EvalResult(false, 0, "Hasil harus bilangan bulat (bukan pecahan)")
            }

            EvalResult(true, valInt, "")
        } catch (e: Throwable) {
            EvalResult(false, 0, "Sintaks soal tidak valid: ${e.localizedMessage}")
        }
    }

    private fun abs(d: Double): Double = if (d < 0) -d else d

    private class Parser(val str: String) {
        var pos = -1
        var ch = -1

        fun nextChar() {
            pos++
            ch = if (pos < str.length) str[pos].code else -1
        }

        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parseExpression(): Double {
            nextChar()
            val x = parseTerm()
            if (pos < str.length) throw RuntimeException("Karakter tidak dikenal '${str[pos]}'")
            return x
        }

        fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                if (eat('+'.code)) x += parseFactor()
                else if (eat('-'.code)) x -= parseFactor()
                else return x
            }
        }

        fun parseFactor(): Double {
            var x = parsePower()
            while (true) {
                if (eat('*'.code)) x *= parsePower()
                else if (eat('/'.code)) {
                    val divisor = parsePower()
                    if (divisor == 0.0) throw RuntimeException("Pembagian dengan nol!")
                    x /= divisor
                } else return x
            }
        }

        fun parsePower(): Double {
            var x = parsePrimary()
            if (eat('^'.code)) {
                val exponent = parsePower()
                x = Math.pow(x, exponent)
            }
            return x
        }

        fun parsePrimary(): Double {
            if (eat('+'.code)) return parsePrimary()
            if (eat('-'.code)) return -parsePrimary()

            var x: Double
            val startPos = pos

            if (eat('('.code)) {
                x = parseTerm()
                if (!eat(')'.code)) throw RuntimeException("Kurung ')' hilang")
            } else if (ch >= '0'.code && ch <= '9'.code) {
                while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                x = str.substring(startPos, pos).toDouble()
            } else if (ch >= 'a'.code && ch <= 'z'.code) {
                while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                val func = str.substring(startPos, pos)
                if (func == "sqrt") {
                    x = parsePrimary()
                    if (x < 0) throw RuntimeException("Akar bilangan negatif!")
                    val root = sqrt(x)
                    val rootInt = root.toInt()
                    if (abs(root - rootInt) > 1e-6) throw RuntimeException("Akar harus kuadrat sempurna!")
                    x = root
                } else {
                    throw RuntimeException("Fungsi '$func' tidak dikenal")
                }
            } else {
                throw RuntimeException("Ekspektasi angka atau '('")
            }

            return x
        }
    }
}
