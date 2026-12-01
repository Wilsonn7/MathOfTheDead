package com.example.mobiletechnologysolution.data

/**
 * Global game constants, difficulty curves, zombie archetype specifications,
 * and 10 detailed level environment theme definitions.
 */
object GameConfig {

    const val GAME_TITLE = "MATH OF THE DEAD"
    const val TOTAL_LEVELS = 10
    const val MAX_PLAYER_HP = 5

    // Safe mode & Cloud sync flags
    var SAFE_MODE = true
    var CUSTOM_LEVEL_CLOUD_SYNC = false
    var CUSTOM_FORM_V2 = true

    // Debug 3D Cube Test Flag (Disabled in production)
    var DEBUG_CUBE = false

    // Touch Zone & 3D Diagnostics Overlay Flag (Default false for production)
    var SHOW_DIAGNOSTICS = false

    // Level Identity Pass Toggles (Default true for completed identity levels)
    var LEVEL1_IDENTITY = true
    var LEVEL3_IDENTITY = true
    var LEVEL5_IDENTITY = true
    var LEVEL6_IDENTITY = true
    var LEVEL7_IDENTITY = true
    var LEVEL8_IDENTITY = true
    var LEVEL9_IDENTITY = true
    var LEVEL10_IDENTITY = true

    // Green Path Guide Lights Flag (Default false)
    var SHOW_PATH_GUIDE = false

    // Debug Overlay Flag (Set false to hide debug texts across UI and gameplay)
    var SHOW_DEBUG_OVERLAY = false

    // GLB Props & Modular Interior Toggles
    var GLB_PROPS_ENABLED = true

    var LEVEL1_GLB_PROPS = true
    var LEVEL2_GLB_PROPS = true
    var LEVEL3_GLB_PROPS = true
    var LEVEL4_GLB_PROPS = true
    var LEVEL5_GLB_PROPS = true
    var LEVEL6_GLB_PROPS = true
    var LEVEL7_GLB_PROPS = true
    var LEVEL8_GLB_PROPS = true
    var LEVEL9_GLB_PROPS = true
    var LEVEL10_GLB_PROPS = true

    var LEVEL2_GLB_INTERIOR = true
    var LEVEL3_GLB_INTERIOR = true
    var LEVEL5_GLB_INTERIOR = false
    var LEVEL6_GLB_INTERIOR = true
    var LEVEL10_GLB_INTERIOR = true

    // 3D Path Debug & Top-Down Camera View Flag (Default false)
    var SHOW_PATH_DEBUG = false

    // Movement & Camera Controls
    const val DEFAULT_PLAYER_SPEED = 4.5f // meters per second
    const val DEFAULT_LOOK_SENSITIVITY = 0.60f
    const val MIN_LOOK_SENSITIVITY = 0.10f
    const val MAX_LOOK_SENSITIVITY = 2.00f

    // Head bobbing settings
    const val BOB_FREQUENCY = 9.0f
    const val BOB_AMPLITUDE = 0.08f

    // Zombie encounter trigger parameters
    const val ZOMBIE_TRIGGER_RADIUS = 3.5f // meters

    enum class CelestialBody {
        SUN_DAY,
        SUN_SET,
        SUN_SUNSET,
        MOON_FULL,
        MOON_CRESCENT,
        BLOOD_MOON,
        NONE
    }

    data class ThemeSpec(
        val dirLightDirX: Float = -0.4f,
        val dirLightDirY: Float = -0.8f,
        val dirLightDirZ: Float = -0.4f,
        val celestialBody: CelestialBody = CelestialBody.MOON_FULL,
        val pathTextureType: String = "ASPHALT",
        val terrainTextureType: String = "DIRT",
        val propWeights: Map<String, Float> = emptyMap()
    )

    enum class EnvironmentTheme {
        CITY_STREET,
        HOSPITAL,
        WAREHOUSE,
        MISTY_FOREST,
        METRO_TUNNEL,
        SECRET_LAB,
        DARK_CATACOMBS,
        MILITARY_BASE,
        RUINED_MALL,
        BOSS_CITADEL
    }

    data class LevelSpec(
        val levelNumber: Int,
        val title: String,
        val topic: String,
        val zombieCount: Int,
        val environmentTheme: EnvironmentTheme,
        val baseSeed: Long,
        val themeSpec: ThemeSpec = ThemeSpec()
    )

    val LEVEL_SPECS = listOf(
        LevelSpec(1, "Level 1: Suburban Outbreak", "Penjumlahan & Pengurangan Sederhana (1..20)", 6, EnvironmentTheme.CITY_STREET, 1001L, ThemeSpec(-0.3f, -0.9f, -0.3f, CelestialBody.SUN_DAY)),
        LevelSpec(2, "Level 2: Industrial Wasteland", "Perkalian Dasar (1..10)", 8, EnvironmentTheme.HOSPITAL, 2002L, ThemeSpec(-0.5f, -0.7f, -0.5f, CelestialBody.SUN_SET)),
        LevelSpec(3, "Level 3: Abandoned Highway", "Pembagian Sederhana Tanpa Sisa", 10, EnvironmentTheme.WAREHOUSE, 3003L, ThemeSpec(-0.2f, -0.8f, -0.4f, CelestialBody.MOON_FULL)),
        LevelSpec(4, "Level 4: Foggy Woods", "Operasi Campuran Sederhana (+, -)", 12, EnvironmentTheme.MISTY_FOREST, 4004L, ThemeSpec(-0.4f, -0.6f, -0.3f, CelestialBody.MOON_CRESCENT)),
        LevelSpec(5, "Level 5: Desert Highway", "Operasi Campuran Perkalian & Penjumlahan", 14, EnvironmentTheme.METRO_TUNNEL, 5005L, ThemeSpec(-0.1f, -0.9f, -0.2f, CelestialBody.NONE)),
        LevelSpec(6, "Level 6: Toxic Facility", "Persamaan Sederhana (Mencari X)", 16, EnvironmentTheme.SECRET_LAB, 6006L, ThemeSpec(-0.6f, -0.8f, -0.1f, CelestialBody.NONE)),
        LevelSpec(7, "Level 7: Midnight Canyon", "Perkalian Dua Digit Sederhana", 18, EnvironmentTheme.DARK_CATACOMBS, 7007L, ThemeSpec(-0.2f, -0.5f, -0.2f, CelestialBody.BLOOD_MOON)),
        LevelSpec(8, "Level 8: Ruined City Center", "Pembagian & Penjumlahan Campuran", 20, EnvironmentTheme.MILITARY_BASE, 8008L, ThemeSpec(-0.4f, -0.8f, -0.4f, CelestialBody.MOON_FULL)),
        LevelSpec(9, "Level 9: Blizzard Pass", "Persamaan Dua Langkah", 22, EnvironmentTheme.RUINED_MALL, 9009L, ThemeSpec(-0.3f, -0.7f, -0.5f, CelestialBody.MOON_CRESCENT)),
        LevelSpec(10, "Level 10: Safe Zone Perimeter", "Ujian Akhir Matematika Dead Zone", 25, EnvironmentTheme.BOSS_CITADEL, 1010L, ThemeSpec(-0.5f, -0.9f, -0.5f, CelestialBody.BLOOD_MOON))
    )

    data class LevelInfo(
        val number: Int,
        val title: String,
        val topic: String,
        val zombieCount: Int,
        val environmentTheme: EnvironmentTheme,
        val baseSeed: Long,
        val themeSpec: ThemeSpec = ThemeSpec()
    )

    fun getLevelInfo(levelNumber: Int): LevelInfo {
        val spec = LEVEL_SPECS.firstOrNull { it.levelNumber == levelNumber.coerceIn(1, TOTAL_LEVELS) } ?: LEVEL_SPECS[0]
        return LevelInfo(spec.levelNumber, spec.title, spec.topic, spec.zombieCount, spec.environmentTheme, spec.baseSeed, spec.themeSpec)
    }
}
