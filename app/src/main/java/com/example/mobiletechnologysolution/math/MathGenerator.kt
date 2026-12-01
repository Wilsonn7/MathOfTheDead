package com.example.mobiletechnologysolution.math

import java.util.Random

/**
 * Procedural mathematical expression generator.
 * Guarantees integer-only answers, non-ambiguous expressions, no duplicates per level,
 * 100% Pure ASCII display strings, and deterministic output when supplied with a fixed seed.
 */
class MathGenerator {

    /**
     * Generates a sequence of unique mathematical problems for a level using a fixed seed.
     */
    fun generateLevelQuestions(
        levelNumber: Int,
        count: Int,
        seed: Long
    ): List<MathExpression> {
        val random = Random(seed)
        val questions = mutableListOf<MathExpression>()
        val usedDisplays = mutableSetOf<String>()

        var attempts = 0
        while (questions.size < count && attempts < count * 50) {
            attempts++
            val expr = generateSingleQuestion(levelNumber, questions.size, random)

            // Ensure no duplicate math expressions within the same level
            if (!usedDisplays.contains(expr.formattedDisplay)) {
                usedDisplays.add(expr.formattedDisplay)
                questions.add(expr)
            }
        }

        return questions
    }

    private fun generateSingleQuestion(
        levelNumber: Int,
        questionIndex: Int,
        random: Random
    ): MathExpression {
        return when (levelNumber) {
            1 -> generateLevel1(questionIndex, random)
            2 -> generateLevel2(questionIndex, random)
            3 -> generateLevel3(questionIndex, random)
            4 -> generateLevel4(questionIndex, random)
            5 -> generateLevel5(questionIndex, random)
            6 -> generateLevel6(questionIndex, random)
            7 -> generateLevel7(questionIndex, random)
            8 -> generateLevel8(questionIndex, random)
            9 -> generateLevel9(questionIndex, random)
            10 -> generateLevel10(questionIndex, random)
            else -> generateLevel1(questionIndex, random)
        }
    }

    // Level 1: Simple Addition (+)
    private fun generateLevel1(index: Int, random: Random): MathExpression {
        val a = random.nextInt(40) + 1
        val b = random.nextInt(40) + 1
        val ans = a + b
        val display = "$a + $b"
        return MathExpression("$a + $b", display, ans, 1, index)
    }

    // Level 2: Subtraction (-)
    private fun generateLevel2(index: Int, random: Random): MathExpression {
        val a = random.nextInt(60) + 5
        val b = random.nextInt(60) + 5
        val ans = a - b
        val display = "$a - $b"
        return MathExpression("$a - $b", display, ans, 2, index)
    }

    // Level 3: Multiplication (*)
    private fun generateLevel3(index: Int, random: Random): MathExpression {
        val type = random.nextInt(2)
        val a: Int
        val b: Int
        if (type == 0) {
            a = random.nextInt(11) + 2 // 2 to 12
            b = random.nextInt(11) + 2
        } else {
            a = random.nextInt(15) + 10 // 10 to 24
            b = random.nextInt(8) + 2  // 2 to 9
        }
        val ans = a * b
        val display = "$a * $b"
        return MathExpression("$a * $b", display, ans, 3, index)
    }

    // Level 4: Exact Division (/)
    private fun generateLevel4(index: Int, random: Random): MathExpression {
        val divisor = random.nextInt(11) + 2 // 2 to 12
        val quotient = random.nextInt(15) + 2 // 2 to 16
        val dividend = divisor * quotient
        val display = "$dividend / $divisor"
        return MathExpression("$dividend / $divisor", display, quotient, 4, index)
    }

    // Level 5: Mixed 2 Operations (+ - * /)
    private fun generateLevel5(index: Int, random: Random): MathExpression {
        val opType = random.nextInt(3)
        return when (opType) {
            0 -> { // a + b * c
                val b = random.nextInt(8) + 2
                val c = random.nextInt(8) + 2
                val a = random.nextInt(30) + 1
                val ans = a + (b * c)
                val display = "$a + $b * $c"
                MathExpression("$a + $b * $c", display, ans, 5, index)
            }
            1 -> { // a * b - c
                val a = random.nextInt(9) + 2
                val b = random.nextInt(9) + 2
                val c = random.nextInt(a * b - 1) + 1
                val ans = (a * b) - c
                val display = "$a * $b - $c"
                MathExpression("$a * $b - $c", display, ans, 5, index)
            }
            else -> { // a / b + c
                val b = random.nextInt(8) + 2
                val q = random.nextInt(10) + 2
                val a = b * q
                val c = random.nextInt(25) + 1
                val ans = q + c
                val display = "$a / $b + $c"
                MathExpression("$a / $b + $c", display, ans, 5, index)
            }
        }
    }

    // Level 6: Exponents / Powers (^)
    private fun generateLevel6(index: Int, random: Random): MathExpression {
        val type = random.nextInt(2)
        if (type == 0) { // a^2 + b
            val base = random.nextInt(11) + 2 // 2 to 12
            val b = random.nextInt(30) + 1
            val ans = (base * base) + b
            val display = "$base^2 + $b"
            return MathExpression("$base^2 + $b", display, ans, 6, index)
        } else { // a^3 - b
            val base = random.nextInt(5) + 2 // 2 to 6
            val b = random.nextInt(20) + 1
            val ans = (base * base * base) - b
            val display = "$base^3 - $b"
            return MathExpression("$base^3 - $b", display, ans, 6, index)
        }
    }

    // Level 7: Perfect Square Roots (SQRT)
    private fun generateLevel7(index: Int, random: Random): MathExpression {
        val perfectSquares = intArrayOf(4, 9, 16, 25, 36, 49, 64, 81, 100, 121, 144, 169, 196, 225, 256, 289, 324, 361, 400)
        val sq = perfectSquares[random.nextInt(perfectSquares.size)]
        val root = Math.sqrt(sq.toDouble()).toInt()

        val type = random.nextInt(2)
        if (type == 0) { // SQRT(sq) + b
            val b = random.nextInt(30) + 1
            val ans = root + b
            val display = "SQRT($sq) + $b"
            return MathExpression("sqrt($sq) + $b", display, ans, 7, index)
        } else { // SQRT(sq) * b
            val b = random.nextInt(8) + 2
            val ans = root * b
            val display = "SQRT($sq) * $b"
            return MathExpression("sqrt($sq) * $b", display, ans, 7, index)
        }
    }

    // Level 8: Parentheses ( )
    private fun generateLevel8(index: Int, random: Random): MathExpression {
        val type = random.nextInt(3)
        return when (type) {
            0 -> { // (a + b) * c
                val a = random.nextInt(15) + 1
                val b = random.nextInt(15) + 1
                val c = random.nextInt(6) + 2
                val ans = (a + b) * c
                val display = "($a + $b) * $c"
                MathExpression("($a + $b) * $c", display, ans, 8, index)
            }
            1 -> { // a * (b - c)
                val a = random.nextInt(8) + 2
                val c = random.nextInt(10) + 1
                val b = c + random.nextInt(10) + 1
                val ans = a * (b - c)
                val display = "$a * ($b - $c)"
                MathExpression("$a * ($b - $c)", display, ans, 8, index)
            }
            else -> { // (a - b) / c
                val c = random.nextInt(6) + 2
                val q = random.nextInt(8) + 2
                val diff = c * q
                val b = random.nextInt(20) + 1
                val a = b + diff
                val ans = q
                val display = "($a - $b) / $c"
                MathExpression("($a - $b) / $c", display, ans, 8, index)
            }
        }
    }

    // Level 9: Advanced Mix of 3 Operations (+ - * / ^ SQRT ( ))
    private fun generateLevel9(index: Int, random: Random): MathExpression {
        val type = random.nextInt(3)
        return when (type) {
            0 -> { // SQRT(sq) * (a + b)
                val sqs = intArrayOf(9, 16, 25, 36, 49, 64, 81, 100, 144)
                val sq = sqs[random.nextInt(sqs.size)]
                val root = Math.sqrt(sq.toDouble()).toInt()
                val a = random.nextInt(10) + 1
                val b = random.nextInt(10) + 1
                val ans = root * (a + b)
                val display = "SQRT($sq) * ($a + $b)"
                MathExpression("sqrt($sq) * ($a + $b)", display, ans, 9, index)
            }
            1 -> { // a^2 + b * c - d
                val base = random.nextInt(7) + 2
                val b = random.nextInt(5) + 2
                val c = random.nextInt(5) + 2
                val d = random.nextInt(10) + 1
                val ans = (base * base) + (b * c) - d
                val display = "$base^2 + $b * $c - $d"
                MathExpression("$base^2 + $b * $c - $d", display, ans, 9, index)
            }
            else -> { // (a + b) / c + d
                val c = random.nextInt(6) + 2
                val q = random.nextInt(8) + 2
                val sum = c * q
                val a = random.nextInt(sum - 1) + 1
                val b = sum - a
                val d = random.nextInt(20) + 1
                val ans = q + d
                val display = "($a + $b) / $c + $d"
                MathExpression("($a + $b) / $c + $d", display, ans, 9, index)
            }
        }
    }

    // Level 10: BOSS ENCOUNTER - Multi-stage Complex Questions
    private fun generateLevel10(index: Int, random: Random): MathExpression {
        val type = random.nextInt(3)
        return when (type) {
            0 -> { // (SQRT(sq) + base^2) * c - d
                val sqs = intArrayOf(16, 25, 36, 49, 64, 100, 144)
                val sq = sqs[random.nextInt(sqs.size)]
                val root = Math.sqrt(sq.toDouble()).toInt()
                val base = random.nextInt(5) + 2 // 2 to 6
                val c = random.nextInt(4) + 2
                val d = random.nextInt(15) + 1
                val ans = (root + (base * base)) * c - d
                val display = "(SQRT($sq) + $base^2) * $c - $d"
                MathExpression("(sqrt($sq) + $base^2) * $c - $d", display, ans, 10, index)
            }
            1 -> { // (a * b - c) / d + base^2
                val d = random.nextInt(5) + 2
                val q = random.nextInt(6) + 2
                val target = d * q
                val c = random.nextInt(10) + 1
                val product = target + c
                val a = 5
                val b = (product / 5) + 1
                val realProduct = a * b
                val realC = realProduct - target
                val base = random.nextInt(4) + 2
                val ans = q + (base * base)
                val display = "($a * $b - $realC) / $d + $base^2"
                MathExpression("($a * $b - $realC) / $d + $base^2", display, ans, 10, index)
            }
            else -> { // SQRT(sq1) + SQRT(sq2) * (a + b)
                val sqs = intArrayOf(16, 25, 36, 64, 100, 144)
                val sq1 = sqs[random.nextInt(sqs.size)]
                val sq2 = sqs[random.nextInt(sqs.size)]
                val root1 = Math.sqrt(sq1.toDouble()).toInt()
                val root2 = Math.sqrt(sq2.toDouble()).toInt()
                val a = random.nextInt(8) + 2
                val b = random.nextInt(8) + 2
                val ans = root1 + root2 * (a + b)
                val display = "SQRT($sq1) + SQRT($sq2) * ($a + $b)"
                MathExpression("sqrt($sq1) + sqrt($sq2) * ($a + $b)", display, ans, 10, index)
            }
        }
    }
}
