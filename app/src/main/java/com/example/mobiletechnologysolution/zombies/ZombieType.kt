package com.example.mobiletechnologysolution.zombies

import com.badlogic.gdx.graphics.Color

/**
 * Enumeration of the 10 distinct low-poly Horror Zombie Archetypes.
 * Every archetype features unique silhouettes, body proportions, procedural texture tints, and accessories.
 */
enum class ZombieType(
    val typeName: String,
    val skinColor: Color,
    val clothColor: Color,
    val accessoryColor: Color?,
    val heightScale: Float,
    val widthScale: Float,
    val isBoss: Boolean = false
) {
    WALKER(
        typeName = "Tattered Walker",
        skinColor = Color(0.35f, 0.45f, 0.35f, 1f), // Decaying green skin
        clothColor = Color(0.25f, 0.25f, 0.3f, 1f),
        accessoryColor = null,
        heightScale = 1.0f,
        widthScale = 0.95f
    ),
    BLOATER(
        typeName = "Swollen Bloater",
        skinColor = Color(0.45f, 0.45f, 0.25f, 1f), // Pus-stained yellow-green
        clothColor = Color(0.35f, 0.2f, 0.15f, 1f),
        accessoryColor = Color(0.6f, 0.8f, 0.1f, 1f), // Toxic belly stains
        heightScale = 1.15f,
        widthScale = 1.65f
    ),
    RUNNER(
        typeName = "Feral Runner",
        skinColor = Color(0.55f, 0.28f, 0.28f, 1f), // Blood-streaked pale skin
        clothColor = Color(0.15f, 0.15f, 0.18f, 1f),
        accessoryColor = Color(0.9f, 0.1f, 0.1f, 1f), // Glowing red eyes
        heightScale = 0.95f,
        widthScale = 0.80f
    ),
    SOLDIER(
        typeName = "Armored Soldier",
        skinColor = Color(0.3f, 0.4f, 0.35f, 1f),
        clothColor = Color(0.2f, 0.3f, 0.2f, 1f), // Tactical camo
        accessoryColor = Color(0.12f, 0.18f, 0.12f, 1f), // Kevlar vest & helmet
        heightScale = 1.08f,
        widthScale = 1.15f
    ),
    DOCTOR(
        typeName = "Zombie Doctor",
        skinColor = Color(0.4f, 0.48f, 0.42f, 1f),
        clothColor = Color(0.8f, 0.82f, 0.85f, 1f), // Blood-stained lab coat
        accessoryColor = Color(0.2f, 0.5f, 0.7f, 1f), // Surgical mask
        heightScale = 1.02f,
        widthScale = 0.92f
    ),
    MINER(
        typeName = "Construction Miner",
        skinColor = Color(0.38f, 0.42f, 0.38f, 1f),
        clothColor = Color(0.85f, 0.45f, 0.1f, 1f), // Orange safety vest
        accessoryColor = Color(0.95f, 0.85f, 0.1f, 1f), // Hardhat with headlamp
        heightScale = 1.0f,
        widthScale = 1.08f
    ),
    CRAWLER(
        typeName = "Legless Crawler",
        skinColor = Color(0.28f, 0.38f, 0.32f, 1f),
        clothColor = Color(0.2f, 0.18f, 0.18f, 1f),
        accessoryColor = null,
        heightScale = 0.45f,
        widthScale = 1.0f
    ),
    TOXIC(
        typeName = "Radioactive Toxic",
        skinColor = Color(0.15f, 0.9f, 0.25f, 1f), // Neon green skin
        clothColor = Color(0.12f, 0.12f, 0.15f, 1f),
        accessoryColor = Color(0.3f, 1.0f, 0.2f, 1f), // Glowing veins
        heightScale = 1.08f,
        widthScale = 1.10f
    ),
    BRUTE(
        typeName = "Mutated Brute",
        skinColor = Color(0.32f, 0.35f, 0.38f, 1f), // Stone grey skin
        clothColor = Color(0.15f, 0.12f, 0.18f, 1f),
        accessoryColor = Color(0.5f, 0.5f, 0.6f, 1f), // Iron chains
        heightScale = 1.45f,
        widthScale = 1.60f
    ),
    BOSS(
        typeName = "THE ZOMBIE OVERLORD",
        skinColor = Color(0.6f, 0.1f, 0.15f, 1f), // Dark red skin
        clothColor = Color(0.1f, 0.1f, 0.15f, 1f), // Obsidian armor
        accessoryColor = Color(1.0f, 0.8f, 0.1f, 1f), // Glowing gold horns/crown
        heightScale = 2.0f,
        widthScale = 2.0f,
        isBoss = true
    );

    companion object {
        fun getTypeForLevel(levelNumber: Int, zombieIndex: Int, totalZombies: Int): ZombieType {
            if (levelNumber == 10 && zombieIndex == totalZombies - 1) {
                return BOSS // Final Boss at end of Level 10
            }
            return when (levelNumber) {
                1 -> if (zombieIndex % 3 == 2) RUNNER else WALKER
                2 -> if (zombieIndex % 3 == 1) DOCTOR else WALKER
                3 -> if (zombieIndex % 3 == 0) BLOATER else WALKER
                4 -> if (zombieIndex % 3 == 1) MINER else RUNNER
                5 -> if (zombieIndex % 4 == 2) SOLDIER else WALKER
                6 -> if (zombieIndex % 4 == 3) TOXIC else DOCTOR
                7 -> if (zombieIndex % 3 == 1) CRAWLER else WALKER
                8 -> if (zombieIndex % 4 == 0) SOLDIER else BRUTE
                9 -> if (zombieIndex % 3 == 2) TOXIC else BRUTE
                10 -> if (zombieIndex % 4 == 1) BRUTE else SOLDIER
                else -> WALKER
            }
        }
    }
}
