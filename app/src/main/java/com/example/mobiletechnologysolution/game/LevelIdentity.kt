package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.graphics.Color
import com.example.mobiletechnologysolution.data.GameConfig

/**
 * Single Source of Truth Data Table for the 5 Layers of Level Identity across all 10 levels.
 */
data class LevelIdentity(
    val levelNumber: Int,
    val themeName: String,
    val spaceType: SpaceType,
    val wallModuleName: String,
    val ceilingModuleName: String?,
    val skyColor: Color,
    val fogColor: Color,
    val fogDensity: Float,
    val ambientLightColor: Color,
    val dirLightColor: Color,
    val pointLightColors: List<Color>,
    val landmarkName: String,
    val horizonSilhouettes: List<String>,
    val particleType: ParticleType,
    val setPieceTypes: List<String>,
    val screenTint: Color
) {
    enum class SpaceType {
        SUBURBAN_OUTDOOR,
        INDOOR_CORRIDOR,
        INDOOR_HALL,
        OUTDOOR_FOREST,
        OUTDOOR_STATION,
        INDOOR_LAB,
        OUTDOOR_CATACOMBS,
        OUTDOOR_MILITARY,
        OUTDOOR_RUINS,
        INDOOR_CITADEL
    }

    enum class ParticleType {
        NONE,
        DUST_PUPILS,
        SPARKS_DEBRIS,
        FIREFLIES_FOG,
        BIO_GAS_BUBBLES,
        CANDLE_ASH,
        SMOKE_EMBER
    }

    companion object {
        val TABLE: Map<Int, LevelIdentity> = mapOf(
            1 to LevelIdentity(
                levelNumber = 1,
                themeName = "Suburban Outbreak",
                spaceType = SpaceType.SUBURBAN_OUTDOOR,
                wallModuleName = "SUBURBAN_HOUSE_WALL_MODULE",
                ceilingModuleName = null,
                skyColor = Color(0.18f, 0.08f, 0.12f, 1f),
                fogColor = Color(0.22f, 0.12f, 0.15f, 0.5f),
                fogDensity = 0.018f,
                ambientLightColor = Color(0.25f, 0.20f, 0.22f, 1f),
                dirLightColor = Color(0.95f, 0.55f, 0.20f, 1f),
                pointLightColors = listOf(Color(1.0f, 0.75f, 0.3f, 1f), Color(0.95f, 0.35f, 0.2f, 1f)),
                landmarkName = "SUBURBAN_WATER_TOWER",
                horizonSilhouettes = listOf("SILHOUETTE_HOUSES", "SILHOUETTE_TREES"),
                particleType = ParticleType.DUST_PUPILS,
                setPieceTypes = listOf("CAR_COLLISION_SCENE", "POLICE_BARRICADE_SCENE", "PARK_LUGGAGE_SCENE"),
                screenTint = Color(1.0f, 0.9f, 0.8f, 0.05f)
            ),
            2 to LevelIdentity(
                levelNumber = 2,
                themeName = "Hospital Corridor",
                spaceType = SpaceType.INDOOR_CORRIDOR,
                wallModuleName = "HOSPITAL_WALL_MODULE",
                ceilingModuleName = "HOSPITAL_CEILING_MODULE",
                skyColor = Color(0.04f, 0.07f, 0.10f, 1f),
                fogColor = Color(0.08f, 0.20f, 0.18f, 0.7f),
                fogDensity = 0.035f,
                ambientLightColor = Color(0.15f, 0.22f, 0.25f, 1f),
                dirLightColor = Color(0.30f, 0.85f, 0.75f, 1f),
                pointLightColors = listOf(Color(0.2f, 1.0f, 0.8f, 1f), Color(1.0f, 0.15f, 0.2f, 1f), Color(0.9f, 0.9f, 1.0f, 1f)),
                landmarkName = "SURGERY_RED_DOOR",
                horizonSilhouettes = listOf("SILHOUETTE_HOSPITAL_WING"),
                particleType = ParticleType.DUST_PUPILS,
                setPieceTypes = listOf("TRIAGE_STRETCHERS", "BODYBAG_ROW", "BROKEN_ELEVATOR"),
                screenTint = Color(0.1f, 0.4f, 0.3f, 0.08f)
            ),
            3 to LevelIdentity(
                levelNumber = 3,
                themeName = "Abandoned Warehouse",
                spaceType = SpaceType.INDOOR_HALL,
                wallModuleName = "WAREHOUSE_WALL_MODULE",
                ceilingModuleName = "WAREHOUSE_CEILING_MODULE",
                skyColor = Color(0.05f, 0.05f, 0.05f, 1f),
                fogColor = Color(0.18f, 0.14f, 0.08f, 0.6f),
                fogDensity = 0.025f,
                ambientLightColor = Color(0.20f, 0.18f, 0.12f, 1f),
                dirLightColor = Color(1.0f, 0.82f, 0.25f, 1f),
                pointLightColors = listOf(Color(1.0f, 0.85f, 0.2f, 1f), Color(1.0f, 0.45f, 0.1f, 1f)),
                landmarkName = "GANTRY_CRANE",
                horizonSilhouettes = listOf("SILHOUETTE_FACTORIES"),
                particleType = ParticleType.SPARKS_DEBRIS,
                setPieceTypes = listOf("CRATE_BARRICADE_SCENE", "FORKLIFT_CRASH_SCENE", "BREAKROOM_CORNER_SCENE"),
                screenTint = Color(0.4f, 0.3f, 0.1f, 0.06f)
            ),
            4 to LevelIdentity(
                levelNumber = 4,
                themeName = "Foggy Woods",
                spaceType = SpaceType.OUTDOOR_FOREST,
                wallModuleName = "DENSE_TREE_WALL_MODULE",
                ceilingModuleName = null,
                skyColor = Color(0.04f, 0.10f, 0.08f, 1f),
                fogColor = Color(0.08f, 0.22f, 0.18f, 0.9f),
                fogDensity = 0.055f,
                ambientLightColor = Color(0.10f, 0.20f, 0.16f, 1f),
                dirLightColor = Color(0.30f, 0.80f, 0.60f, 1f),
                pointLightColors = listOf(Color(0.2f, 0.9f, 0.5f, 1f), Color(0.7f, 0.9f, 1.0f, 1f)),
                landmarkName = "WOODEN_WATCHTOWER",
                horizonSilhouettes = listOf("SILHOUETTE_PINE_CANOPY", "SILHOUETTE_MOUNTAIN"),
                particleType = ParticleType.FIREFLIES_FOG,
                setPieceTypes = listOf("ABANDONED_CAMPSITE", "BEAR_TRAP_SITE", "PATROL_CAR_CRASH"),
                screenTint = Color(0.05f, 0.3f, 0.2f, 0.08f)
            ),
            5 to LevelIdentity(
                levelNumber = 5,
                themeName = "Metro Station",
                spaceType = SpaceType.OUTDOOR_STATION,
                wallModuleName = "METRO_PLATFORM_MODULE",
                ceilingModuleName = "METRO_CANOPY_MODULE",
                skyColor = Color(0.05f, 0.09f, 0.18f, 1f),
                fogColor = Color(0.10f, 0.15f, 0.25f, 0.5f),
                fogDensity = 0.020f,
                ambientLightColor = Color(0.15f, 0.20f, 0.30f, 1f),
                dirLightColor = Color(1.0f, 0.75f, 0.20f, 1f),
                pointLightColors = listOf(Color(1.0f, 0.8f, 0.3f, 1f), Color(0.2f, 0.6f, 1.0f, 1f)),
                landmarkName = "METRO_SIGNAL_TOWER",
                horizonSilhouettes = listOf("SILHOUETTE_STATION_ROOF"),
                particleType = ParticleType.DUST_PUPILS,
                setPieceTypes = listOf("DERAILED_METRO_SCENE", "LUGGAGE_PILE_SCENE", "TICKET_BOOTH_SCENE"),
                screenTint = Color(0.1f, 0.2f, 0.4f, 0.06f)
            ),
            6 to LevelIdentity(
                levelNumber = 6,
                themeName = "Secret Underground Lab",
                spaceType = SpaceType.INDOOR_LAB,
                wallModuleName = "LAB_WALL_MODULE",
                ceilingModuleName = "LAB_CEILING_MODULE",
                skyColor = Color(0.02f, 0.08f, 0.10f, 1f),
                fogColor = Color(0.05f, 0.25f, 0.20f, 0.7f),
                fogDensity = 0.030f,
                ambientLightColor = Color(0.10f, 0.25f, 0.25f, 1f),
                dirLightColor = Color(0.0f, 1.0f, 0.8f, 1f),
                pointLightColors = listOf(Color(0.0f, 1.0f, 0.5f, 1f), Color(0.0f, 0.8f, 1.0f, 1f)),
                landmarkName = "GIANT_BIO_REACTOR",
                horizonSilhouettes = listOf("SILHOUETTE_LAB_COMPLEX"),
                particleType = ParticleType.BIO_GAS_BUBBLES,
                setPieceTypes = listOf("SHATTERED_VAT_SPILL_SCENE", "QUARANTINE_CELL_SCENE", "OPERATING_TABLE_SCENE"),
                screenTint = Color(0.0f, 0.4f, 0.4f, 0.08f)
            ),
            7 to LevelIdentity(
                levelNumber = 7,
                themeName = "Ancient Catacombs",
                spaceType = SpaceType.OUTDOOR_CATACOMBS,
                wallModuleName = "CATACOMB_WALL_MODULE",
                ceilingModuleName = null,
                skyColor = Color(0.09f, 0.05f, 0.12f, 1f),
                fogColor = Color(0.15f, 0.08f, 0.20f, 0.6f),
                fogDensity = 0.030f,
                ambientLightColor = Color(0.18f, 0.12f, 0.22f, 1f),
                dirLightColor = Color(0.85f, 0.65f, 0.20f, 1f),
                pointLightColors = listOf(Color(1.0f, 0.5f, 0.1f, 1f), Color(0.7f, 0.3f, 0.9f, 1f)),
                landmarkName = "CATACOMB_BELL_TOWER",
                horizonSilhouettes = listOf("SILHOUETTE_GOTHIC_CHURCH"),
                particleType = ParticleType.CANDLE_ASH,
                setPieceTypes = listOf("CANDLE_RITUAL_CIRCLE_SCENE", "OPEN_GRAVE_SITE_SCENE", "CRACKED_STATUE_SCENE"),
                screenTint = Color(0.3f, 0.1f, 0.3f, 0.08f)
            ),
            8 to LevelIdentity(
                levelNumber = 8,
                themeName = "Harbor Outpost",
                spaceType = SpaceType.OUTDOOR_MILITARY,
                wallModuleName = "HARBOR_CONTAINER_MODULE",
                ceilingModuleName = null,
                skyColor = Color(0.06f, 0.08f, 0.12f, 1f),
                fogColor = Color(0.12f, 0.15f, 0.20f, 0.5f),
                fogDensity = 0.020f,
                ambientLightColor = Color(0.18f, 0.22f, 0.25f, 1f),
                dirLightColor = Color(0.80f, 0.85f, 0.90f, 1f),
                pointLightColors = listOf(Color(1.0f, 0.5f, 0.1f, 1f), Color(0.2f, 0.6f, 1.0f, 1f)),
                landmarkName = "HARBOR_LIGHTHOUSE",
                horizonSilhouettes = listOf("SILHOUETTE_COASTAL_CRANES"),
                particleType = ParticleType.SMOKE_EMBER,
                setPieceTypes = listOf("STRANDED_SHIP_SCENE", "OPEN_CONTAINER_SCENE", "OVERTURNED_BOAT_SCENE"),
                screenTint = Color(0.1f, 0.2f, 0.3f, 0.06f)
            ),
            9 to LevelIdentity(
                levelNumber = 9,
                themeName = "Ruined City Mall",
                spaceType = SpaceType.OUTDOOR_RUINS,
                wallModuleName = "RUINED_BUILDING_MODULE",
                ceilingModuleName = null,
                skyColor = Color(0.12f, 0.05f, 0.05f, 1f),
                fogColor = Color(0.22f, 0.08f, 0.08f, 0.7f),
                fogDensity = 0.035f,
                ambientLightColor = Color(0.22f, 0.12f, 0.12f, 1f),
                dirLightColor = Color(1.0f, 0.35f, 0.15f, 1f),
                pointLightColors = listOf(Color(1.0f, 0.3f, 0.1f, 1f), Color(1.0f, 0.8f, 0.2f, 1f)),
                landmarkName = "BURNING_SKYSCRAPER",
                horizonSilhouettes = listOf("SILHOUETTE_RUINED_CITY"),
                particleType = ParticleType.SMOKE_EMBER,
                setPieceTypes = listOf("CRASHED_TANK_BARRICADE_SCENE", "CRASHED_HELICOPTER_SCENE", "OVERTURNED_BUS_SCENE"),
                screenTint = Color(0.4f, 0.1f, 0.1f, 0.09f)
            ),
            10 to LevelIdentity(
                levelNumber = 10,
                themeName = "The Boss Citadel",
                spaceType = SpaceType.INDOOR_CITADEL,
                wallModuleName = "CITADEL_WALL_MODULE",
                ceilingModuleName = "CITADEL_CEILING_MODULE",
                skyColor = Color(0.08f, 0.0f, 0.0f, 1f),
                fogColor = Color(0.25f, 0.02f, 0.02f, 0.8f),
                fogDensity = 0.040f,
                ambientLightColor = Color(0.25f, 0.05f, 0.05f, 1f),
                dirLightColor = Color(1.0f, 0.15f, 0.1f, 1f),
                pointLightColors = listOf(Color(1.0f, 0.1f, 0.1f, 1f), Color(1.0f, 0.7f, 0.0f, 1f)),
                landmarkName = "GIANT_CITADEL_GATE",
                horizonSilhouettes = listOf("SILHOUETTE_CITADEL_SPIRES"),
                particleType = ParticleType.SMOKE_EMBER,
                setPieceTypes = listOf("CITADEL_THRONE_ALTAR_SCENE", "DESTROYED_CONTROL_ROOM_SCENE", "SHATTERED_CONTAINMENT_TANK_SCENE"),
                screenTint = Color(0.5f, 0.0f, 0.0f, 0.12f)
            )
        )

        fun hasIdentity(levelNumber: Int): Boolean {
            return when (levelNumber) {
                1 -> GameConfig.LEVEL1_IDENTITY
                2 -> true
                3 -> GameConfig.LEVEL3_IDENTITY
                4 -> true
                5 -> GameConfig.LEVEL5_IDENTITY
                6 -> GameConfig.LEVEL6_IDENTITY
                7 -> GameConfig.LEVEL7_IDENTITY
                8 -> GameConfig.LEVEL8_IDENTITY
                9 -> GameConfig.LEVEL9_IDENTITY
                10 -> GameConfig.LEVEL10_IDENTITY
                else -> false
            }
        }

        fun getForLevel(levelNumber: Int): LevelIdentity {
            return TABLE[levelNumber.coerceIn(1, 10)] ?: TABLE[1]!!
        }
    }
}
