package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.math.Vector3
import com.example.mobiletechnologysolution.data.GameConfig

/**
 * Directional Sign Data Class.
 */
data class DirectionalSign(
    val progress: Float,
    val text: String,
    val side: Int // -1 = Left, 1 = Right
)

/**
 * Landmark Data Class.
 */
data class Landmark(
    val progress: Float,
    val propType: String,
    val side: Int
)

/**
 * Dead-End Branch Data Class.
 */
data class DeadEndBranch(
    val startProgress: Float,
    val length: Float,
    val side: Int,
    val signText: String = "DO NOT ENTER"
)

/**
 * Complete Level Layout Specification for all 10 levels and custom levels.
 */
data class LevelLayout(
    val levelNumber: Int,
    val path: LevelPath,
    val turnsCount: Int,
    val intersectionsCount: Int,
    val areasCount: Int,
    val deadEnds: List<DeadEndBranch>,
    val signs: List<DirectionalSign>,
    val landmarks: List<Landmark>,
    val zombieProgresses: List<Float>,
    val zombieLateralOffsets: List<Float>,
    val safeHouseProgress: Float
) {
    companion object {
        fun buildLevelLayout(levelNumber: Int): LevelLayout {
            val levelInfo = GameConfig.getLevelInfo(levelNumber)
            val count = levelInfo.zombieCount

            // Zombie progresses along path: s_i = 22.0 + (i * 12.0)
            val zombieProgresses = List(count) { i -> 22.0f + (i * 12.0f) }

            // Varied zombie lateral offsets (-2.5m to +2.5m)
            val randLat = java.util.Random(levelInfo.baseSeed + 31L)
            val zombieLateralOffsets = List(count) {
                (randLat.nextFloat() * 5.0f - 2.5f)
            }

            val lastZombieProgress = zombieProgresses.last()
            val safeHouseProgress = lastZombieProgress + 15.0f // Exactly 15m after last zombie

            // Generate Waypoints matching total path length
            val waypoints = mutableListOf<Vector3>()
            waypoints.add(Vector3(0f, 0f, 10f)) // Spawn point
            waypoints.add(Vector3(0f, 0f, 0f))

            val rand = java.util.Random(levelInfo.baseSeed)

            var currentDist = 0f
            var currentX = 0f
            var currentZ = 0f
            var currentAngle = 180f // Heading down -Z into corridor

            var turns = 0

            while (currentDist < safeHouseProgress + 25f) {
                val stepLen = 18f + rand.nextFloat() * 12f
                // Turn angle alternating left/right 30 to 55 degrees
                val turnAngle = (30f + rand.nextFloat() * 25f) * (if (turns % 2 == 0) -1f else 1f)
                currentAngle += turnAngle
                turns++

                val rad = Math.toRadians(currentAngle.toDouble())
                currentX += (Math.sin(rad) * stepLen).toFloat()
                currentZ += (Math.cos(rad) * stepLen).toFloat()
                currentDist += stepLen

                waypoints.add(Vector3(currentX, 0f, currentZ))
            }

            val levelPath = LevelPath(waypoints, defaultWidth = 8.0f)

            // Dead-Ends, Signs, and Landmarks
            val deadEnds = listOf(
                DeadEndBranch(startProgress = 25f, length = 12f, side = -1, signText = "DO NOT ENTER"),
                DeadEndBranch(startProgress = 65f, length = 14f, side = 1, signText = "DEAD END")
            )

            val signs = listOf(
                DirectionalSign(progress = 20f, text = "SAFE HOUSE >", side = 1),
                DirectionalSign(progress = 55f, text = "< CLINIC", side = -1),
                DirectionalSign(progress = safeHouseProgress - 12f, text = "SAFE HOUSE AHEAD", side = 1)
            )

            val landmarks = listOf(
                Landmark(progress = 30f, propType = "POLE", side = -1),
                Landmark(progress = 70f, propType = "CAR", side = 1),
                Landmark(progress = safeHouseProgress - 5f, propType = "POLE", side = -1)
            )

            return LevelLayout(
                levelNumber = levelNumber,
                path = levelPath,
                turnsCount = turns,
                intersectionsCount = deadEnds.size,
                areasCount = 3,
                deadEnds = deadEnds,
                signs = signs,
                landmarks = landmarks,
                zombieProgresses = zombieProgresses,
                zombieLateralOffsets = zombieLateralOffsets,
                safeHouseProgress = safeHouseProgress
            )
        }

        fun buildCustomLayout(themeLevel: Int, count: Int, seed: Long): LevelLayout {
            val zombieProgresses = List(count) { i -> 22.0f + (i * 12.0f) }

            val randLat = java.util.Random(seed + 31L)
            val zombieLateralOffsets = List(count) {
                (randLat.nextFloat() * 5.0f - 2.5f)
            }

            val lastZombieProgress = zombieProgresses.lastOrNull() ?: 22.0f
            val safeHouseProgress = lastZombieProgress + 15.0f

            val waypoints = mutableListOf<Vector3>()
            waypoints.add(Vector3(0f, 0f, 10f))
            waypoints.add(Vector3(0f, 0f, 0f))

            val rand = java.util.Random(seed)

            var currentDist = 0f
            var currentX = 0f
            var currentZ = 0f
            var currentAngle = 180f

            var turns = 0

            while (currentDist < safeHouseProgress + 25f) {
                val stepLen = 18f + rand.nextFloat() * 12f
                val turnAngle = (30f + rand.nextFloat() * 25f) * (if (turns % 2 == 0) -1f else 1f)
                currentAngle += turnAngle
                turns++

                val rad = Math.toRadians(currentAngle.toDouble())
                currentX += (Math.sin(rad) * stepLen).toFloat()
                currentZ += (Math.cos(rad) * stepLen).toFloat()
                currentDist += stepLen

                waypoints.add(Vector3(currentX, 0f, currentZ))
            }

            val levelPath = LevelPath(waypoints, defaultWidth = 8.0f)

            return LevelLayout(
                levelNumber = themeLevel,
                path = levelPath,
                turnsCount = turns,
                intersectionsCount = 2,
                areasCount = 3,
                deadEnds = emptyList(),
                signs = emptyList(),
                landmarks = emptyList(),
                zombieProgresses = zombieProgresses,
                zombieLateralOffsets = zombieLateralOffsets,
                safeHouseProgress = safeHouseProgress
            )
        }
    }
}
