package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.math.Vector3
import com.example.mobiletechnologysolution.graphics.ModelLoaderSafe
import java.util.Random

/**
 * "Distrik semi-terbuka" dressing (design-review/world-review.md).
 *
 * The route ([LevelPath]) and the encounter zombies stay exactly where they were. This only adds scenery
 * around the route from each level's own Kenney kit: buildings facing the road, fences/trees, a plaza
 * set-piece, far silhouettes, plus spots where ambient (non-encounter) zombies wander.
 *
 * Outdoor levels (1, 4, 7, 8, 9) no longer use the solid corridor wall modules, so the world opens up;
 * indoor levels (2, 3, 5, 6, 10) keep their walls and get denser props along them.
 */
object DistrictDresser {

    /** Files that failed to load this session (don't retry them for every placement). */
    private val failed = mutableSetOf<String>()

    data class Placed(val instance: ModelInstance, val position: Vector3)

    /** Where an ambient zombie stands/wanders. [mode]: 0 = wander circle, 1 = bang (attack loop), 2 = idle. */
    data class AmbientSpot(val position: Vector3, val yawDeg: Float, val mode: Int)

    private data class Row(
        val files: List<String>,
        val minOffset: Float,
        val maxOffset: Float,
        val step: Float,
        val minH: Float,
        val maxH: Float,
        val faceRoad: Boolean = false,
        val chance: Float = 1f,
        val stackMax: Int = 1
    )

    private data class Recipe(
        val folder: String,
        val rows: List<Row>,
        val plaza: List<Pair<String, Float>>,   // file to target height, scattered around the plaza
        val backdrop: List<String>,
        val backdropMinH: Float,
        val backdropMaxH: Float,
        val ambientCount: Int,
        val open: Boolean
    )

    fun isOpenLevel(levelNumber: Int): Boolean = recipe(levelNumber)?.open == true

    private fun recipe(level: Int): Recipe? = when (level) {
        1 -> Recipe(
            "models/suburban/",
            listOf(
                Row(listOf("building-type-a", "building-type-c", "building-type-e", "building-type-g", "building-type-k", "building-type-m", "building-type-o", "building-type-r"), 13f, 15.5f, 11f, 6.5f, 8.5f, faceRoad = true),
                Row(listOf("fence-1x3"), 7.6f, 7.8f, 5.5f, 1.1f, 1.2f, faceRoad = true, chance = 0.8f),
                Row(listOf("tree-large", "tree-small"), 9.5f, 11.5f, 9f, 4.5f, 7f, chance = 0.85f),
                Row(listOf("planter"), 5.6f, 6.2f, 13f, 0.8f, 0.9f, chance = 0.6f)
            ),
            listOf("warehouse/tent-canvas" to 2.6f, "warehouse/tent-canvas" to 2.4f, "warehouse/campfire-pit" to 0.5f, "warehouse/signpost" to 2f, "warehouse/barrel" to 1.1f, "warehouse/barrel" to 1.1f, "warehouse/box-large" to 1.2f, "warehouse/fence-fortified" to 2.2f),
            listOf("ruined_city/low-detail-building-a", "ruined_city/low-detail-building-b", "ruined_city/low-detail-building-c", "suburban/tree-large"),
            9f, 18f, 10, open = true
        )
        2 -> Recipe(
            "models/hospital/",
            listOf(
                Row(listOf("bedSingle", "bedBunk", "cabinetBed"), 2.4f, 2.8f, 3.6f, 0.9f, 1.8f, faceRoad = true, chance = 0.85f),
                Row(listOf("trashcan", "cardboardBoxOpen", "pottedPlant", "bench"), 2.2f, 2.6f, 7f, 0.7f, 1.3f, chance = 0.7f)
            ),
            listOf("hospital/desk" to 1.1f, "hospital/bench" to 0.9f, "hospital/bench" to 0.9f, "hospital/pottedPlant" to 1.4f, "hospital/pottedPlant" to 1.4f),
            emptyList(), 0f, 0f, 6, open = false
        )
        3 -> Recipe(
            "models/warehouse/",
            listOf(
                Row(listOf("box-large", "box", "barrel"), 2.3f, 2.8f, 3.2f, 1.0f, 1.2f, chance = 0.9f, stackMax = 3),
                Row(listOf("resource-wood", "workbench", "resource-planks"), 2.3f, 2.7f, 9f, 0.9f, 1.2f, chance = 0.6f)
            ),
            listOf("warehouse/campfire-pit" to 0.5f, "warehouse/workbench" to 1.2f, "warehouse/barrel" to 1.1f, "warehouse/barrel" to 1.1f, "warehouse/box-large" to 1.2f),
            emptyList(), 0f, 0f, 7, open = false
        )
        4 -> Recipe(
            "models/forest/",
            listOf(
                Row(listOf("tree_pineTallA", "tree_pineTallB", "tree_pineRoundC", "tree_oak_dark", "tree_tall_dark", "tree_default_dark", "tree_fat_darkh"), 6f, 14f, 3.8f, 5f, 11f),
                Row(listOf("tree_pineTallA", "tree_pineTallB", "tree_tall_dark", "tree_default_dark"), 14f, 30f, 4.5f, 7f, 13f, chance = 0.9f),
                Row(listOf("plant_bushLarge", "rock_largeA", "log", "stump_old", "mushroom_redGroup"), 4.4f, 6f, 4f, 0.5f, 1.3f, chance = 0.7f)
            ),
            listOf("forest/tent_detailedOpen" to 2.2f, "forest/tent_smallClosed" to 1.5f, "forest/campfire_logs" to 0.5f, "forest/log_stack" to 0.9f),
            listOf("forest/tree_pineTallA", "forest/tree_pineTallB", "forest/tree_tall_dark"),
            9f, 16f, 12, open = true
        )
        5 -> Recipe(
            "models/metro/",
            listOf(
                Row(listOf("train-electric-subway-a", "train-electric-subway-b", "train-carriage-box", "train-carriage-container-red", "train-carriage-tank"), 6.8f, 7.2f, 13f, 3.2f, 3.6f, faceRoad = false, chance = 0.85f)
            ),
            listOf("hospital/bench" to 0.9f, "hospital/bench" to 0.9f, "warehouse/barrel" to 1.1f),
            emptyList(), 0f, 0f, 8, open = false
        )
        6 -> Recipe(
            "models/lab/",
            listOf(
                Row(listOf("container-tall", "computer-system", "container", "table-display", "structure-barrier-high"), 2.3f, 2.8f, 3.8f, 1.0f, 2.2f, faceRoad = true, chance = 0.85f)
            ),
            listOf("lab/computer-wide" to 1.6f, "lab/table-display" to 1.1f, "lab/container-tall" to 2.2f),
            emptyList(), 0f, 0f, 7, open = false
        )
        7 -> Recipe(
            "models/graveyard/",
            listOf(
                Row(listOf("iron-fence", "iron-fence", "iron-fence-damaged"), 4.6f, 4.7f, 2.4f, 1.6f, 1.6f, faceRoad = true, chance = 0.9f),
                Row(listOf("gravestone-round", "gravestone-cross", "gravestone-broken", "gravestone-wide"), 6f, 14f, 2.8f, 1.0f, 1.5f, chance = 0.6f),
                Row(listOf("crypt", "crypt-large"), 16f, 20f, 16f, 4f, 6f, faceRoad = true, chance = 0.7f),
                Row(listOf("pine", "pine-crooked"), 12f, 28f, 8f, 6f, 10f, chance = 0.75f),
                Row(listOf("fire-basket", "lightpost-single"), 3.8f, 4.0f, 18f, 1.2f, 3.6f, chance = 0.9f)
            ),
            listOf("graveyard/crypt-large" to 7f, "graveyard/lantern-candle" to 0.9f, "graveyard/lantern-candle" to 0.9f, "graveyard/coffin" to 0.6f),
            listOf("graveyard/pine", "graveyard/pine-crooked"),
            8f, 14f, 10, open = true
        )
        8 -> Recipe(
            "models/harbor/",
            listOf(
                Row(listOf("ship-pirate-large", "ship-medium", "ship-wreck"), 17f, 20f, 26f, 9f, 12f, faceRoad = true, chance = 0.9f),
                Row(listOf("crate", "barrel", "crate-bottles", "cannon"), 4.2f, 5.6f, 4.5f, 0.9f, 1.1f, chance = 0.8f, stackMax = 2),
                Row(listOf("palm-bend", "rocks-a"), 10f, 14f, 12f, 3f, 7f, chance = 0.6f)
            ),
            listOf("harbor/tower-watch" to 9f, "harbor/structure" to 4f, "harbor/flag" to 5f, "harbor/barrel" to 1.1f),
            listOf("harbor/palm-bend", "harbor/rocks-a"),
            6f, 10f, 10, open = true
        )
        9 -> Recipe(
            "models/ruined_city/",
            listOf(
                Row(listOf("building-a", "building-b", "building-c", "building-e", "building-g", "building-h"), 14f, 16f, 9f, 10f, 19f, faceRoad = true),
                Row(listOf("detail-awning", "detail-parasol-a"), 10.5f, 11f, 14f, 2.5f, 2.8f, faceRoad = true, chance = 0.6f),
                Row(listOf("graveyard/debris", "warehouse/box", "warehouse/barrel"), 4.6f, 7f, 5f, 0.7f, 1.2f, chance = 0.7f)
            ),
            listOf("warehouse/fence-fortified" to 2.2f, "warehouse/fence-fortified" to 2.2f, "warehouse/barrel" to 1.1f, "warehouse/barrel" to 1.1f, "warehouse/metal-panel" to 2f, "graveyard/fire-basket" to 1.1f),
            listOf("ruined_city/building-skyscraper-a", "ruined_city/building-skyscraper-b", "ruined_city/low-detail-building-d"),
            28f, 55f, 12, open = true
        )
        10 -> Recipe(
            "models/lab/",
            listOf(
                Row(listOf("container", "computer-system", "container-tall"), 2.3f, 2.8f, 4.2f, 1.2f, 2f, faceRoad = true, chance = 0.8f),
                Row(listOf("warehouse/barrel", "warehouse/box-large"), 2.3f, 2.6f, 7f, 1.0f, 1.2f, chance = 0.6f)
            ),
            listOf("lab/container-tall" to 2.2f, "lab/computer-wide" to 1.6f),
            emptyList(), 0f, 0f, 6, open = false
        )
        else -> null
    }

    /**
     * Builds the scenery for [level]. Never places anything within the walkable corridor or on an encounter
     * zombie (2 m clearance), so the route and gameplay are untouched.
     */
    fun dress(level: Int, path: LevelPath, maxProgress: Float, zombieProgresses: List<Float>, rand: Random): List<Placed> {
        val r = recipe(level) ?: return emptyList()
        val out = mutableListOf<Placed>()
        val plazaAt = maxProgress * 0.5f

        for (row in r.rows) {
            var s = 4f + rand.nextFloat() * row.step
            while (s < maxProgress + 6f) {
                for (side in intArrayOf(-1, 1)) {
                    if (rand.nextFloat() > row.chance) continue
                    if (row.maxOffset < 9f && zombieProgresses.any { Math.abs(it - s) < 2f }) continue
                    if (Math.abs(s - plazaAt) < 9f && row.minOffset < 12f && r.open) continue
                    val file = row.files[rand.nextInt(row.files.size)]
                    val off = row.minOffset + rand.nextFloat() * (row.maxOffset - row.minOffset)
                    val h = row.minH + rand.nextFloat() * (row.maxH - row.minH)
                    val stacks = if (row.stackMax > 1) 1 + rand.nextInt(row.stackMax) else 1
                    for (k in 0 until stacks) {
                        place(r.folder, file, path, s + (rand.nextFloat() - 0.5f) * row.step * 0.25f, side * off, h, k * h, row.faceRoad, side, rand)?.let { out.add(it) }
                    }
                }
                s += row.step * (0.8f + rand.nextFloat() * 0.4f)
            }
        }

        // Plaza set-piece next to the route halfway along (outdoor: off to one side; indoor: along the wall)
        val plazaSide = if (rand.nextBoolean()) 1 else -1
        for ((i, pair) in r.plaza.withIndex()) {
            val (file, h) = pair
            val along = plazaAt - 6f + (i % 4) * 4f + rand.nextFloat()
            val off = if (r.open) (7.5f + (i / 4) * 3.5f + rand.nextFloat() * 2f) else (2.4f + rand.nextFloat() * 0.3f)
            place(r.folder, file, path, along, plazaSide * off, h, 0f, true, plazaSide, rand)?.let { out.add(it) }
        }

        // Far silhouettes behind the dressing (outdoor only), faded by the fog
        if (r.backdrop.isNotEmpty()) {
            var s = 0f
            while (s < maxProgress + 20f) {
                for (side in intArrayOf(-1, 1)) {
                    val file = r.backdrop[rand.nextInt(r.backdrop.size)]
                    val off = 32f + rand.nextFloat() * 26f
                    val h = r.backdropMinH + rand.nextFloat() * (r.backdropMaxH - r.backdropMinH)
                    place(r.folder, file, path, s, side * off, h, 0f, false, side, rand)?.let { out.add(it) }
                }
                s += 9f + rand.nextFloat() * 6f
            }
        }
        Gdx.app?.log("DistrictDresser", "Level $level: ${out.size} scenery instances")
        return out
    }

    /** Spots for ambient zombies: beside the route behind the fences / along walls, never in the corridor. */
    fun ambientSpots(level: Int, path: LevelPath, maxProgress: Float, zombieProgresses: List<Float>, rand: Random): List<AmbientSpot> {
        val r = recipe(level) ?: return emptyList()
        val out = mutableListOf<AmbientSpot>()
        var tries = 0
        while (out.size < r.ambientCount && tries < r.ambientCount * 8) {
            tries++
            val s = 10f + rand.nextFloat() * (maxProgress - 6f)
            if (zombieProgresses.any { Math.abs(it - s) < 4f }) continue
            val side = if (rand.nextBoolean()) 1 else -1
            val off = if (r.open) 9f + rand.nextFloat() * 8f else 6.5f + rand.nextFloat() * 2f
            val pt = path.pointAt(s)
            val tan = path.tangentAt(s)
            val right = Vector3(tan).crs(0f, 1f, 0f).nor()
            val pos = Vector3(pt).add(Vector3(right).scl(off * side))
            val yaw = Math.toDegrees(Math.atan2(-right.x.toDouble() * side, -right.z.toDouble() * side)).toFloat()
            val mode = when {
                !r.open -> 2
                rand.nextFloat() < 0.25f -> 1
                rand.nextFloat() < 0.6f -> 0
                else -> 2
            }
            out.add(AmbientSpot(pos, yaw, mode))
        }
        return out
    }

    private fun place(folder: String, file: String, path: LevelPath, s: Float, lateral: Float, h: Float, yLift: Float, faceRoad: Boolean, side: Int, rand: Random): Placed? {
        val full = if (file.contains('/')) "models/$file.glb" else "$folder$file.glb"
        if (full in failed) return null
        val inst = ModelLoaderSafe.loadModelInstanceNormalized(full, h)
        if (inst == null) { failed.add(full); return null }
        val pt = path.pointAt(s.coerceAtLeast(0f))
        val tan = path.tangentAt(s.coerceAtLeast(0f))
        val right = Vector3(tan).crs(0f, 1f, 0f).nor()
        val pos = Vector3(pt).add(Vector3(right).scl(lateral))
        pos.y += yLift
        val baseRot = Math.atan2(-tan.x.toDouble(), -tan.z.toDouble()).toFloat()
        val rot = if (faceRoad) baseRot + (if (side > 0) (Math.PI / 2).toFloat() else (-Math.PI / 2).toFloat()) else baseRot + (rand.nextFloat() - 0.5f) * 2.4f
        val scale = Vector3()
        inst.transform.getScale(scale)
        inst.transform.idt()
        inst.transform.trn(pos)
        inst.transform.rotateRad(Vector3.Y, rot)
        inst.transform.scl(scale)
        return Placed(inst, pos)
    }
}
