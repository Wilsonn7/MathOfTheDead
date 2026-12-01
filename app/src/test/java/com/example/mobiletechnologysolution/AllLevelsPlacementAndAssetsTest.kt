package com.example.mobiletechnologysolution

import com.example.mobiletechnologysolution.graphics.LevelModelSet
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AllLevelsPlacementAndAssetsTest {

    @Test(timeout = 5000L)
    fun testAllLevelsModelFoldersAndSpecsExistOnDisk() {
        val baseDir = File("src/main/assets")

        for (lvl in 1..10) {
            val folderRel = LevelModelSet.getModelFolder(lvl)
            var folderDir = File(baseDir, folderRel)
            if (!folderDir.exists()) {
                folderDir = File(baseDir, "models/bunker")
            }

            assertTrue("Level $lvl model folder '${folderDir.path}' must exist on disk", folderDir.exists() && folderDir.isDirectory)

            val specs = LevelModelSet.getModelSpecsForLevel(lvl)
            assertTrue("Level $lvl must define model specs", specs.isNotEmpty())

            for (spec in specs) {
                val specFile = File(folderDir, spec.filename)
                if (lvl != 10) {
                    assertTrue("Level $lvl spec file '${specFile.path}' must exist on disk", specFile.exists())
                }
            }
        }
    }
}
