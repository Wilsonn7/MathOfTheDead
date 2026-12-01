package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.graphics.LevelModelSet
import com.example.mobiletechnologysolution.graphics.ModelLoaderSafe
import com.example.mobiletechnologysolution.graphics.PropCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit Test Suite verifying GLB/GLTF ModelLoaderSafe, LevelModelSet specs for all 10 levels,
 * Horror Style Parameters, and Legacy Fallback Safety.
 */
class GlbModelAndLevelSetTest {

    @Test(timeout = 3000L)
    fun testModelLoaderSafe_MissingFileReturnsNullWithoutCrash() {
        val nonExistentPath = "models/non_existent_folder/missing_model.glb"
        val model = ModelLoaderSafe.loadModel(nonExistentPath)
        assertNull("Missing GLB model must return null safely without throwing exception", model)
    }

    @Test(timeout = 3000L)
    fun testModelLoaderSafe_ClearCacheSafety() {
        ModelLoaderSafe.clearCache()
        assertNull(ModelLoaderSafe.getBoundingBox("non_existent_key"))
    }

    @Test(timeout = 3000L)
    fun testLevelModelSet_AllTenLevelsHaveFolderAndSpecs() {
        for (lvl in 1..GameConfig.TOTAL_LEVELS) {
            val folder = LevelModelSet.getModelFolder(lvl)
            assertTrue("Folder for level $lvl must start with 'models/'", folder.startsWith("models/"))

            val specs = LevelModelSet.getModelSpecsForLevel(lvl)
            assertTrue("Level $lvl must have model specs defined", specs.isNotEmpty())

            val params = LevelModelSet.getHorrorStyleParams(lvl)
            assertNotNull("Level $lvl must have HorrorStyleParams", params)
            assertTrue("Fog density must be > 0", params.fogDensity > 0f)
        }
    }

    @Test(timeout = 3000L)
    fun testLevelModelSet_OrderExecutionSpecs() {
        // Order: 7, 4, 1, 9, 8, then interior 6, 10, 3, 2, 5
        val levelOrder = listOf(7, 4, 1, 9, 8, 6, 10, 3, 2, 5)

        for (lvl in levelOrder) {
            val specs = LevelModelSet.getModelSpecsForLevel(lvl)
            assertTrue("Level $lvl specs must contain valid ModelSpec entries", specs.isNotEmpty())
            for (spec in specs) {
                assertTrue("Model filename '${spec.filename}' must end with .glb", spec.filename.endsWith(".glb", ignoreCase = true))
                assertTrue("Target height must be > 0.1m", spec.targetHeightMeters >= 0.1f)
                assertTrue("Min lateral offset must be >= 2.0m", spec.minLateralOffset >= 2.0f)
            }
        }
    }

    @Test(timeout = 3000L)
    fun testInteriorModuleCategories() {
        val labSpecs = LevelModelSet.getModelSpecsForLevel(6)
        val labModules = labSpecs.filter { it.category == PropCategory.INTERIOR_MODULE }
        assertTrue("Lab (Level 6) must contain interior modules", labModules.isNotEmpty())

        val bunkerSpecs = LevelModelSet.getModelSpecsForLevel(10)
        val bunkerModules = bunkerSpecs.filter { it.category == PropCategory.INTERIOR_MODULE }
        assertTrue("Bunker (Level 10) must contain interior modules", bunkerModules.isNotEmpty())
    }
}
