package com.example.mobiletechnologysolution.graphics

/**
 * Data Specs mapping Level ID to GLB/GLTF 3D model filenames, categories, weights,
 * target scale heights in meters, max height caps, minimum lateral offset from path, colliders, horror styling parameters,
 * and explicit roadside placements.
 */
enum class PropCategory {
    OUTDOOR_PROP,
    INTERIOR_MODULE,
    FURNITURE
}

data class ModelSpec(
    val filename: String,
    val category: PropCategory,
    val weight: Float = 1.0f,
    val targetHeightMeters: Float = 2.0f,
    val minLateralOffset: Float = 5.0f,
    val hasCollider: Boolean = false,
    val isDamagedVariant: Boolean = false,
    val maxTargetHeightMeters: Float = 10.0f
)

data class HorrorStyleParams(
    val ambientR: Float = 0.25f,
    val ambientG: Float = 0.28f,
    val ambientB: Float = 0.35f,
    val fogDensity: Float = 0.035f,
    val fogColorR: Float = 0.1f,
    val fogColorG: Float = 0.12f,
    val fogColorB: Float = 0.15f,
    val tintR: Float = 0.65f,
    val tintG: Float = 0.7f,
    val tintB: Float = 0.75f
)

data class Level1PropPlacement(
    val filename: String,
    val targetHeightMeters: Float,
    val offsetFromPath: Float,
    val pathProgress: Float,
    val rotationYDeg: Float = 0.0f
)

object LevelModelSet {

    const val LEVEL2_PROP_SCALE = 1.8f

    val LEVEL_1_PLACEMENTS = listOf(
        // Trees (9 total: 5 tree-large, 4 tree-small)
        Level1PropPlacement("tree-large.glb", 5.5f, -4.5f, 10.0f, 15f),
        Level1PropPlacement("tree-small.glb", 3.8f, 4.8f, 14.0f, -20f),
        Level1PropPlacement("tree-large.glb", 5.2f, -4.6f, 22.0f, 45f),
        Level1PropPlacement("tree-small.glb", 3.5f, 4.5f, 28.0f, 10f),
        Level1PropPlacement("tree-large.glb", 5.8f, -4.8f, 36.0f, -30f),
        Level1PropPlacement("tree-small.glb", 3.6f, 4.6f, 44.0f, 25f),
        Level1PropPlacement("tree-large.glb", 5.4f, -4.5f, 52.0f, 60f),
        Level1PropPlacement("tree-small.glb", 3.7f, 4.7f, 60.0f, -15f),
        Level1PropPlacement("tree-large.glb", 5.6f, -4.6f, 68.0f, 5f),

        // Planters (5 total)
        Level1PropPlacement("planter.glb", 0.9f, 4.1f, 18.0f, 0f),
        Level1PropPlacement("planter.glb", 0.9f, -4.1f, 32.0f, 0f),
        Level1PropPlacement("planter.glb", 0.9f, 4.1f, 48.0f, 0f),
        Level1PropPlacement("planter.glb", 0.9f, -4.1f, 64.0f, 0f),
        Level1PropPlacement("planter.glb", 0.9f, 4.1f, 74.0f, 0f),

        // Fences (6 total: 3 fence-low, 3 fence-1x3)
        Level1PropPlacement("fence-low.glb", 1.2f, -4.3f, 25.0f, 90f),
        Level1PropPlacement("fence-low.glb", 1.2f, 4.3f, 39.0f, -90f),
        Level1PropPlacement("fence-low.glb", 1.2f, -4.3f, 55.0f, 90f),
        Level1PropPlacement("fence-1x3.glb", 1.4f, 4.3f, 20.0f, 0f),
        Level1PropPlacement("fence-1x3.glb", 1.4f, -4.3f, 42.0f, 0f),
        Level1PropPlacement("fence-1x3.glb", 1.4f, 4.3f, 78.0f, 0f)
    )

    fun getModelFolder(levelNumber: Int): String {
        return when (levelNumber) {
            1 -> "models/suburban/"
            2 -> "models/hospital/"
            3 -> "models/warehouse/"
            4 -> "models/forest/"
            5 -> "models/metro/"
            6 -> "models/lab/"
            7 -> "models/graveyard/"
            8 -> "models/harbor/"
            9 -> "models/ruined_city/"
            10 -> "models/bunker/"
            else -> "models/suburban/"
        }
    }

    fun getHorrorStyleParams(levelNumber: Int): HorrorStyleParams {
        return when (levelNumber) {
            1 -> HorrorStyleParams(ambientR = 0.32f, ambientG = 0.35f, ambientB = 0.40f, fogDensity = 0.025f, fogColorR = 0.12f, fogColorG = 0.14f, fogColorB = 0.18f)
            2 -> HorrorStyleParams(ambientR = 0.18f, ambientG = 0.22f, ambientB = 0.20f, fogDensity = 0.045f, fogColorR = 0.08f, fogColorG = 0.12f, fogColorB = 0.10f) // Sickly green
            3 -> HorrorStyleParams(ambientR = 0.20f, ambientG = 0.20f, ambientB = 0.25f, fogDensity = 0.040f, fogColorR = 0.09f, fogColorG = 0.09f, fogColorB = 0.12f)
            4 -> HorrorStyleParams(ambientR = 0.15f, ambientG = 0.25f, ambientB = 0.20f, fogDensity = 0.060f, fogColorR = 0.05f, fogColorG = 0.10f, fogColorB = 0.08f) // Deep fog
            5 -> HorrorStyleParams(ambientR = 0.22f, ambientG = 0.22f, ambientB = 0.18f, fogDensity = 0.035f, fogColorR = 0.10f, fogColorG = 0.10f, fogColorB = 0.08f)
            6 -> HorrorStyleParams(ambientR = 0.15f, ambientG = 0.30f, ambientB = 0.25f, fogDensity = 0.050f, fogColorR = 0.06f, fogColorG = 0.15f, fogColorB = 0.12f) // Biohazard green
            7 -> HorrorStyleParams(ambientR = 0.18f, ambientG = 0.15f, ambientB = 0.25f, fogDensity = 0.055f, fogColorR = 0.08f, fogColorG = 0.05f, fogColorB = 0.12f) // Catacomb purple
            8 -> HorrorStyleParams(ambientR = 0.25f, ambientG = 0.25f, ambientB = 0.28f, fogDensity = 0.030f, fogColorR = 0.11f, fogColorG = 0.11f, fogColorB = 0.14f)
            9 -> HorrorStyleParams(ambientR = 0.28f, ambientG = 0.28f, ambientB = 0.32f, fogDensity = 0.035f, fogColorR = 0.12f, fogColorG = 0.12f, fogColorB = 0.16f)
            10 -> HorrorStyleParams(ambientR = 0.20f, ambientG = 0.12f, ambientB = 0.15f, fogDensity = 0.050f, fogColorR = 0.10f, fogColorG = 0.04f, fogColorB = 0.06f) // Crimson citadel
            else -> HorrorStyleParams()
        }
    }

    fun getModelSpecsForLevel(levelNumber: Int): List<ModelSpec> {
        return when (levelNumber) {
            // Level 1: Suburban (Explicit Roadside Placements)
            1 -> listOf(
                ModelSpec("tree-large.glb", PropCategory.OUTDOOR_PROP, 3.0f, 5.5f, 4.5f),
                ModelSpec("tree-small.glb", PropCategory.OUTDOOR_PROP, 2.5f, 3.5f, 4.8f),
                ModelSpec("planter.glb", PropCategory.OUTDOOR_PROP, 2.0f, 0.8f, 4.2f),
                ModelSpec("fence-low.glb", PropCategory.OUTDOOR_PROP, 2.0f, 1.2f, 4.5f),
                ModelSpec("fence-1x3.glb", PropCategory.OUTDOOR_PROP, 2.0f, 1.4f, 4.5f),
                ModelSpec("building-type-a.glb", PropCategory.OUTDOOR_PROP, 1.0f, 8.0f, 7.5f, hasCollider = true)
            )

            // Level 2: Hospital (Furniture Props)
            2 -> listOf(
                ModelSpec("bedSingle.glb", PropCategory.FURNITURE, 3.0f, 0.9f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 0.9f),
                ModelSpec("desk.glb", PropCategory.FURNITURE, 2.5f, 1.1f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 1.1f),
                ModelSpec("chair.glb", PropCategory.FURNITURE, 2.5f, 1.1f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 1.1f),
                ModelSpec("cabinetBed.glb", PropCategory.FURNITURE, 2.0f, 1.6f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 1.6f),
                ModelSpec("pottedPlant.glb", PropCategory.FURNITURE, 2.0f, 1.4f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 1.4f),
                ModelSpec("trashcan.glb", PropCategory.FURNITURE, 2.0f, 0.9f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 0.9f),
                ModelSpec("lampRoundFloor.glb", PropCategory.FURNITURE, 1.5f, 1.6f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 1.6f),
                ModelSpec("cardboardBoxClosed.glb", PropCategory.FURNITURE, 1.5f, 0.8f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 0.8f),
                ModelSpec("bench.glb", PropCategory.FURNITURE, 1.5f, 0.9f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 0.9f)
            )

            // Level 3: Warehouse (Interior / Industrial Props)
            3 -> listOf(
                ModelSpec("box.glb", PropCategory.FURNITURE, 3.0f, 1.0f, 2.5f, maxTargetHeightMeters = 1.0f),
                ModelSpec("box-large.glb", PropCategory.FURNITURE, 2.5f, 1.4f, 2.5f, maxTargetHeightMeters = 1.4f),
                ModelSpec("barrel.glb", PropCategory.FURNITURE, 3.0f, 1.1f, 2.5f, maxTargetHeightMeters = 1.1f),
                ModelSpec("workbench.glb", PropCategory.FURNITURE, 2.0f, 1.2f, 2.5f, maxTargetHeightMeters = 1.2f),
                ModelSpec("resource-wood.glb", PropCategory.FURNITURE, 2.0f, 1.0f, 2.5f, maxTargetHeightMeters = 1.0f),
                ModelSpec("resource-stone.glb", PropCategory.FURNITURE, 2.0f, 0.9f, 2.5f, maxTargetHeightMeters = 0.9f),
                ModelSpec("chest.glb", PropCategory.FURNITURE, 2.0f, 0.8f, 2.5f, maxTargetHeightMeters = 0.8f),
                ModelSpec("bucket.glb", PropCategory.FURNITURE, 1.5f, 0.6f, 2.5f, maxTargetHeightMeters = 0.6f),
                ModelSpec("bottle.glb", PropCategory.FURNITURE, 1.5f, 0.5f, 2.5f, maxTargetHeightMeters = 0.5f),
                ModelSpec("signpost.glb", PropCategory.FURNITURE, 1.5f, 1.6f, 2.5f, maxTargetHeightMeters = 1.6f)
            )

            // Level 4: Forest (Trees, Logs, Rocks)
            4 -> listOf(
                ModelSpec("tree_fat.glb", PropCategory.OUTDOOR_PROP, 3.0f, 5.5f, 4.8f, maxTargetHeightMeters = 5.5f),
                ModelSpec("tree_oak.glb", PropCategory.OUTDOOR_PROP, 3.0f, 5.8f, 4.8f, maxTargetHeightMeters = 5.8f),
                ModelSpec("tree_tall.glb", PropCategory.OUTDOOR_PROP, 3.0f, 6.2f, 4.8f, maxTargetHeightMeters = 6.2f),
                ModelSpec("tree_thin.glb", PropCategory.OUTDOOR_PROP, 2.5f, 4.8f, 4.5f, maxTargetHeightMeters = 4.8f),
                ModelSpec("tree_small.glb", PropCategory.OUTDOOR_PROP, 2.5f, 3.5f, 4.5f, maxTargetHeightMeters = 3.5f),
                ModelSpec("log.glb", PropCategory.OUTDOOR_PROP, 2.0f, 0.8f, 4.2f, maxTargetHeightMeters = 0.8f),
                ModelSpec("log_large.glb", PropCategory.OUTDOOR_PROP, 2.0f, 1.2f, 4.5f, maxTargetHeightMeters = 1.2f),
                ModelSpec("stump_old.glb", PropCategory.OUTDOOR_PROP, 2.0f, 0.9f, 4.2f, maxTargetHeightMeters = 0.9f),
                ModelSpec("plant_bush.glb", PropCategory.OUTDOOR_PROP, 2.0f, 1.0f, 4.2f, maxTargetHeightMeters = 1.0f),
                ModelSpec("rock_tallA.glb", PropCategory.OUTDOOR_PROP, 2.0f, 1.5f, 4.5f, maxTargetHeightMeters = 1.5f),
                ModelSpec("fence_simple.glb", PropCategory.OUTDOOR_PROP, 1.5f, 1.2f, 4.2f, maxTargetHeightMeters = 1.2f)
            )

            // Level 5: Metro (Open Platform Rails & Trains)
            5 -> listOf(
                ModelSpec("track.glb", PropCategory.OUTDOOR_PROP, 3.0f, 0.4f, 4.5f, maxTargetHeightMeters = 0.4f),
                ModelSpec("railroad-straight.glb", PropCategory.OUTDOOR_PROP, 3.0f, 0.4f, 4.5f, maxTargetHeightMeters = 0.4f),
                ModelSpec("train-carriage-box.glb", PropCategory.OUTDOOR_PROP, 1.5f, 3.5f, 6.0f, maxTargetHeightMeters = 3.5f),
                ModelSpec("train-diesel-a.glb", PropCategory.OUTDOOR_PROP, 1.2f, 3.8f, 6.2f, maxTargetHeightMeters = 3.8f),
                ModelSpec("train-locomotive-a.glb", PropCategory.OUTDOOR_PROP, 1.2f, 3.8f, 6.2f, maxTargetHeightMeters = 3.8f),
                ModelSpec("spline-track-damaged.glb", PropCategory.OUTDOOR_PROP, 2.0f, 0.5f, 4.5f, maxTargetHeightMeters = 0.5f),
                ModelSpec("train-tram-modern.glb", PropCategory.OUTDOOR_PROP, 1.2f, 3.2f, 6.0f, maxTargetHeightMeters = 3.2f),
                ModelSpec("railroad-curve.glb", PropCategory.OUTDOOR_PROP, 2.0f, 0.4f, 4.5f, maxTargetHeightMeters = 0.4f)
            )

            // Level 6: Lab (Sci-Fi / Interior)
            6 -> listOf(
                ModelSpec("bed-single.glb", PropCategory.FURNITURE, 3.0f, 0.9f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 0.9f),
                ModelSpec("chair-armrest.glb", PropCategory.FURNITURE, 2.5f, 1.1f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 1.1f),
                ModelSpec("chair-cushion.glb", PropCategory.FURNITURE, 2.5f, 1.1f * LEVEL2_PROP_SCALE, 2.2f, hasCollider = false, maxTargetHeightMeters = 1.1f),
                ModelSpec("balcony-floor.glb", PropCategory.INTERIOR_MODULE, 2.0f, 0.5f, 2.4f, hasCollider = false, maxTargetHeightMeters = 0.5f),
                ModelSpec("balcony-rail.glb", PropCategory.INTERIOR_MODULE, 2.0f, 1.2f, 2.4f, hasCollider = false, maxTargetHeightMeters = 1.2f)
            )

            // Level 7: Graveyard (Gothic Props)
            7 -> listOf(
                ModelSpec("altar-stone.glb", PropCategory.OUTDOOR_PROP, 3.0f, 1.4f, 4.2f, maxTargetHeightMeters = 1.4f),
                ModelSpec("altar-wood.glb", PropCategory.OUTDOOR_PROP, 2.5f, 1.4f, 4.2f, maxTargetHeightMeters = 1.4f),
                ModelSpec("bench-damaged.glb", PropCategory.OUTDOOR_PROP, 2.0f, 0.9f, 4.2f, maxTargetHeightMeters = 0.9f),
                ModelSpec("bench.glb", PropCategory.OUTDOOR_PROP, 2.0f, 0.9f, 4.2f, maxTargetHeightMeters = 0.9f),
                ModelSpec("border-pillar.glb", PropCategory.OUTDOOR_PROP, 2.5f, 2.0f, 4.5f, maxTargetHeightMeters = 2.0f),
                ModelSpec("brick-wall.glb", PropCategory.OUTDOOR_PROP, 2.0f, 1.8f, 4.5f, maxTargetHeightMeters = 1.8f),
                ModelSpec("candle.glb", PropCategory.OUTDOOR_PROP, 1.5f, 0.6f, 4.0f, maxTargetHeightMeters = 0.6f),
                ModelSpec("candle-multiple.glb", PropCategory.OUTDOOR_PROP, 1.5f, 0.7f, 4.0f, maxTargetHeightMeters = 0.7f)
            )

            // Level 8: Harbor (Harbor / Military Props)
            8 -> listOf(
                ModelSpec("barrel.glb", PropCategory.FURNITURE, 3.0f, 1.1f, 4.2f, maxTargetHeightMeters = 1.1f),
                ModelSpec("boat-row-large.glb", PropCategory.OUTDOOR_PROP, 2.0f, 1.2f, 5.0f, maxTargetHeightMeters = 1.2f),
                ModelSpec("boat-row-small.glb", PropCategory.OUTDOOR_PROP, 2.0f, 0.9f, 4.8f, maxTargetHeightMeters = 0.9f),
                ModelSpec("cannon.glb", PropCategory.OUTDOOR_PROP, 2.5f, 1.3f, 4.5f, maxTargetHeightMeters = 1.3f),
                ModelSpec("cannon-mobile.glb", PropCategory.OUTDOOR_PROP, 2.0f, 1.4f, 4.5f, maxTargetHeightMeters = 1.4f),
                ModelSpec("chest.glb", PropCategory.FURNITURE, 2.0f, 0.8f, 4.2f, maxTargetHeightMeters = 0.8f),
                ModelSpec("crate.glb", PropCategory.FURNITURE, 2.5f, 1.0f, 4.2f, maxTargetHeightMeters = 1.0f),
                ModelSpec("crate-bottles.glb", PropCategory.FURNITURE, 2.0f, 0.9f, 4.2f, maxTargetHeightMeters = 0.9f)
            )

            // Level 9: Ruined City (Outdoor Buildings & Props)
            9 -> listOf(
                ModelSpec("building-a.glb", PropCategory.OUTDOOR_PROP, 2.0f, 8.5f, 8.5f, hasCollider = true, maxTargetHeightMeters = 8.5f),
                ModelSpec("building-b.glb", PropCategory.OUTDOOR_PROP, 2.0f, 8.5f, 8.5f, hasCollider = true, maxTargetHeightMeters = 8.5f),
                ModelSpec("building-c.glb", PropCategory.OUTDOOR_PROP, 2.0f, 8.5f, 8.5f, hasCollider = true, maxTargetHeightMeters = 8.5f),
                ModelSpec("building-d.glb", PropCategory.OUTDOOR_PROP, 2.0f, 8.5f, 8.5f, hasCollider = true, maxTargetHeightMeters = 8.5f),
                ModelSpec("building-e.glb", PropCategory.OUTDOOR_PROP, 2.0f, 8.5f, 8.5f, hasCollider = true, maxTargetHeightMeters = 8.5f),
                ModelSpec("detail-awning.glb", PropCategory.OUTDOOR_PROP, 1.5f, 2.5f, 5.2f, maxTargetHeightMeters = 2.5f),
                ModelSpec("detail-overhang.glb", PropCategory.OUTDOOR_PROP, 1.5f, 2.8f, 5.5f, maxTargetHeightMeters = 2.8f),
                ModelSpec("low-detail-building-a.glb", PropCategory.OUTDOOR_PROP, 2.0f, 8.0f, 9.0f, maxTargetHeightMeters = 8.0f)
            )

            // Level 10: Boss Citadel (Bunker Interior)
            10 -> listOf(
                // models/bunker/ (Kenney Modular Space Kit). The old list pointed at models/scifi/altar.glb and
                // torch-brazier.glb, which do not exist, so level 10 always fell back to legacy props.
                ModelSpec("gate-door.glb", PropCategory.INTERIOR_MODULE, 1.5f, 2.6f, 3.2f, maxTargetHeightMeters = 2.6f),
                ModelSpec("gate.glb", PropCategory.INTERIOR_MODULE, 1.5f, 2.6f, 3.2f, maxTargetHeightMeters = 2.6f)
            )

            else -> listOf(
                ModelSpec("tree-large.glb", PropCategory.OUTDOOR_PROP, 3.0f, 5.0f, 4.5f)
            )
        }
    }
}
