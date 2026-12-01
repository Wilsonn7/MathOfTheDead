package com.example.mobiletechnologysolution.math

/**
 * Encapsulates a mathematical expression, its formatted display representation,
 * and its exact integer answer.
 */
data class MathExpression(
    val rawExpression: String,
    val formattedDisplay: String,
    val correctAnswer: Int,
    val difficultyLevel: Int,
    val questionIndex: Int
)
