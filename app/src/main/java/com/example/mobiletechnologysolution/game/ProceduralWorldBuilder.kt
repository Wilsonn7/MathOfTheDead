package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.PerspectiveCamera
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.Environment
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight
import com.badlogic.gdx.graphics.g3d.environment.PointLight
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.math.collision.BoundingBox
import com.badlogic.gdx.utils.Disposable
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.graphics.LevelModelSet
import com.example.mobiletechnologysolution.graphics.ModelLoaderSafe
import com.example.mobiletechnologysolution.graphics.PropCategory
import com.example.mobiletechnologysolution.utils.BootLog
import java.util.Random

/**
 * 3D Procedural World Builder with GLB / GLTF 3D Model Props, Interior Modular Elements,
 * Horror Lighting / Fog Atmosphere, and Fallback Legacy Pipelines.
 */
class ProceduralWorldBuilder : Disposable {

    private val propFactory = PropFactory()
    private val moduleMeshFactory = ModuleMeshFactory()
    private val safeHouseFactory = SafeHouseFactory()
    private val modelBuilder = ModelBuilder()

    private val createdTextures = mutableListOf<Texture>()
    private val createdModels = mutableListOf<Model>()

    val environment = Environment()
    private val dirLight = DirectionalLight()
    private val safeHousePointLight = PointLight()

    private var skyInstance: ModelInstance? = null
    private var sunMoonInstance: ModelInstance? = null
    private var ribbonRoadInstance: ModelInstance? = null
    private var terrainInstance: ModelInstance? = null
    private var safeHouseInstance: ModelInstance? = null
    private var landmarkInstance: ModelInstance? = null

    private val moduleInstances = mutableListOf<ModelInstance>()
    private val modulePositions = mutableListOf<Vector3>()

    private val propInstances = mutableListOf<ModelInstance>()

    /** Static district scenery (DistrictDresser) merged into one cache so hundreds of models stay cheap. */
    private var districtCache: com.badlogic.gdx.graphics.g3d.ModelCache? = null
    private val districtFallback = mutableListOf<ModelInstance>()
    var districtInstanceCount: Int = 0
        private set
    val propPositions = mutableListOf<Vector3>()

    var glbModelsLoadedCount: Int = 0
    var glbSpecsTotalCount: Int = 0
    var glbPlacedInstancesCount: Int = 0
    var glbRenderedInstancesCount: Int = 0
    var glbPathStatusText: String = ""
    var glbDipanggil: Boolean = false

    var firstPropOrigHeight: Float = 0f
    var firstPropScaleFactor: Float = 0f
    var firstPropFinalHeight: Float = 0f
    var firstPropMinInnerX: Float = 0f

    var activeLayout: LevelLayout? = null
        private set

    var activeIdentity: LevelIdentity? = null
        private set

    var safeHouseZ: Float = -91f
        private set

    fun buildWorld(theme: GameConfig.EnvironmentTheme, zombieCount: Int) {
        glbDipanggil = true
        val levelInfo = GameConfig.LEVEL_SPECS.firstOrNull { it.environmentTheme == theme } ?: GameConfig.LEVEL_SPECS[0]
        val identity = LevelIdentity.getForLevel(levelInfo.levelNumber)
        activeIdentity = identity

        val layout = LevelLayout.buildLevelLayout(levelInfo.levelNumber)
        activeLayout = layout
        val path = layout.path

        clearWorld()

        val horrorParams = LevelModelSet.getHorrorStyleParams(levelInfo.levelNumber)

        dirLight.set(
            identity.dirLightColor,
            levelInfo.themeSpec.dirLightDirX,
            levelInfo.themeSpec.dirLightDirY,
            levelInfo.themeSpec.dirLightDirZ
        )
        environment.clear()
        environment.set(ColorAttribute.createAmbient(Color(horrorParams.ambientR, horrorParams.ambientG, horrorParams.ambientB, 1.0f)))
        environment.add(dirLight)
        environment.set(ColorAttribute.createFog(Color(horrorParams.fogColorR, horrorParams.fogColorG, horrorParams.fogColorB, 1.0f)))

        safeHouseZ = layout.safeHouseProgress

        val safeHouseDoorPos = path.pointAt(safeHouseZ)
        safeHousePointLight.set(
            Color(1.0f, 0.85f, 0.5f, 1.0f),
            safeHouseDoorPos.x,
            safeHouseDoorPos.y + 3.2f,
            safeHouseDoorPos.z + 2.5f,
            28.0f
        )
        environment.add(safeHousePointLight)

        val ptLightCount = identity.pointLightColors.size
        for (i in 0 until ptLightCount) {
            val ptLight = PointLight()
            val ptProg = (safeHouseZ / (ptLightCount + 1)) * (i + 1)
            val ptPos = path.pointAt(ptProg)
            ptLight.set(
                identity.pointLightColors[i],
                ptPos.x,
                ptPos.y + 2.8f,
                ptPos.z,
                22.0f
            )
            environment.add(ptLight)
        }

        buildSkyDome(identity.skyColor)
        buildCelestialBody(levelInfo.themeSpec.celestialBody, levelInfo.themeSpec.dirLightDirX, levelInfo.themeSpec.dirLightDirY, levelInfo.themeSpec.dirLightDirZ)

        val attr = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal or VertexAttributes.Usage.TextureCoordinates).toLong()
        val asphaltTex = createAsphaltRoadTexture()
        val grassTex = createGrassTexture()

        val roadMat = Material(TextureAttribute.createDiffuse(asphaltTex))
        val grassMat = Material(TextureAttribute.createDiffuse(grassTex))

        buildRibbonRoadMesh(path, safeHouseZ + 15.0f, roadMat, attr)
        buildSurroundingTerrainMesh(path, safeHouseZ + 15.0f, grassMat, attr)

        val safeHouseDoorTan = path.tangentAt(safeHouseZ)
        val safeHouseRotY = Math.atan2(-safeHouseDoorTan.x.toDouble(), -safeHouseDoorTan.z.toDouble()).toFloat()

        val safeHouseModel = safeHouseFactory.createSafeHouseInstance(levelInfo.environmentTheme)
        safeHouseModel.transform.setToTranslation(safeHouseDoorPos)
        safeHouseModel.transform.rotateRad(Vector3.Y, safeHouseRotY)
        safeHouseInstance = safeHouseModel

        if (identity.landmarkName.isNotEmpty()) {
            val lmProg = (safeHouseZ * 0.6f).coerceAtLeast(15.0f)
            val lmPt = path.pointAt(lmProg)
            val lmTan = path.tangentAt(lmProg)
            val lmRight = Vector3(lmTan).crs(0f, 1f, 0f).nor()
            val lmPos = Vector3(lmPt).add(Vector3(lmRight).scl(35.0f)).add(0f, 0f, -25.0f)

            val lmInst = moduleMeshFactory.createModuleInstance(identity.landmarkName)
            lmInst.transform.setToTranslation(lmPos)
            landmarkInstance = lmInst
        }

        val glbInteriorBuilt = buildGLBInteriorForLevel(levelInfo.levelNumber, path, safeHouseZ + 10.0f)
        if (!glbInteriorBuilt && LevelIdentity.hasIdentity(levelInfo.levelNumber) && !DistrictDresser.isOpenLevel(levelInfo.levelNumber)) {
            buildDiscreteModulesForLevel(levelInfo.levelNumber, identity, path, safeHouseZ + 10.0f)
        }

        val rand = Random(levelInfo.baseSeed + 99L)
        val glbPropsBuilt = buildGLBPropsForLevel(levelInfo.levelNumber, path, safeHouseZ, rand)
        if (!glbPropsBuilt) {
            buildThemedPropsForLevel(levelInfo.levelNumber, identity, path, safeHouseZ, rand)
        }
        buildDistrict(levelInfo.levelNumber, layout, Random(levelInfo.baseSeed + 777L))
    }

    fun buildCustomWorld(themeLevel: Int, layout: LevelLayout) {
        val levelInfo = GameConfig.getLevelInfo(themeLevel)
        val identity = LevelIdentity.getForLevel(themeLevel)
        activeIdentity = identity

        val path = layout.path
        clearWorld()

        val horrorParams = LevelModelSet.getHorrorStyleParams(themeLevel)

        dirLight.set(
            identity.dirLightColor,
            levelInfo.themeSpec.dirLightDirX,
            levelInfo.themeSpec.dirLightDirY,
            levelInfo.themeSpec.dirLightDirZ
        )
        environment.clear()
        environment.set(ColorAttribute.createAmbient(Color(horrorParams.ambientR, horrorParams.ambientG, horrorParams.ambientB, 1.0f)))
        environment.add(dirLight)
        environment.set(ColorAttribute.createFog(Color(horrorParams.fogColorR, horrorParams.fogColorG, horrorParams.fogColorB, 1.0f)))

        safeHouseZ = layout.safeHouseProgress

        val safeHouseDoorPos = path.pointAt(safeHouseZ)
        safeHousePointLight.set(
            Color(1.0f, 0.85f, 0.5f, 1.0f),
            safeHouseDoorPos.x,
            safeHouseDoorPos.y + 3.2f,
            safeHouseDoorPos.z + 2.5f,
            28.0f
        )
        environment.add(safeHousePointLight)

        val ptLightCount = identity.pointLightColors.size
        for (i in 0 until ptLightCount) {
            val ptLight = PointLight()
            val ptProg = (safeHouseZ / (ptLightCount + 1)) * (i + 1)
            val ptPos = path.pointAt(ptProg)
            ptLight.set(
                identity.pointLightColors[i],
                ptPos.x,
                ptPos.y + 2.8f,
                ptPos.z,
                22.0f
            )
            environment.add(ptLight)
        }

        buildSkyDome(identity.skyColor)
        buildCelestialBody(levelInfo.themeSpec.celestialBody, levelInfo.themeSpec.dirLightDirX, levelInfo.themeSpec.dirLightDirY, levelInfo.themeSpec.dirLightDirZ)

        val attr = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal or VertexAttributes.Usage.TextureCoordinates).toLong()
        val asphaltTex = createAsphaltRoadTexture()
        val grassTex = createGrassTexture()

        val roadMat = Material(TextureAttribute.createDiffuse(asphaltTex))
        val grassMat = Material(TextureAttribute.createDiffuse(grassTex))

        buildRibbonRoadMesh(path, safeHouseZ + 15.0f, roadMat, attr)
        buildSurroundingTerrainMesh(path, safeHouseZ + 15.0f, grassMat, attr)

        val safeHouseDoorTan = path.tangentAt(safeHouseZ)
        val safeHouseRotY = Math.atan2(-safeHouseDoorTan.x.toDouble(), -safeHouseDoorTan.z.toDouble()).toFloat()

        val safeHouseModel = safeHouseFactory.createSafeHouseInstance(levelInfo.environmentTheme)
        safeHouseModel.transform.setToTranslation(safeHouseDoorPos)
        safeHouseModel.transform.rotateRad(Vector3.Y, safeHouseRotY)
        safeHouseInstance = safeHouseModel

        if (identity.landmarkName.isNotEmpty()) {
            val lmProg = (safeHouseZ * 0.6f).coerceAtLeast(15.0f)
            val lmPt = path.pointAt(lmProg)
            val lmTan = path.tangentAt(lmProg)
            val lmRight = Vector3(lmTan).crs(0f, 1f, 0f).nor()
            val lmPos = Vector3(lmPt).add(Vector3(lmRight).scl(35.0f)).add(0f, 0f, -25.0f)

            val lmInst = moduleMeshFactory.createModuleInstance(identity.landmarkName)
            lmInst.transform.setToTranslation(lmPos)
            landmarkInstance = lmInst
        }

        val glbInteriorBuilt = buildGLBInteriorForLevel(themeLevel, path, safeHouseZ + 10.0f)
        if (!glbInteriorBuilt && LevelIdentity.hasIdentity(themeLevel) && !DistrictDresser.isOpenLevel(themeLevel)) {
            buildDiscreteModulesForLevel(themeLevel, identity, path, safeHouseZ + 10.0f)
        }

        val rand = Random(layout.path.waypoints.size.toLong() + 123L)
        val glbPropsBuilt = buildGLBPropsForLevel(themeLevel, path, safeHouseZ, rand)
        if (!glbPropsBuilt) {
            buildThemedPropsForLevel(themeLevel, identity, path, safeHouseZ, rand)
        }
        buildDistrict(themeLevel, layout, Random(layout.path.waypoints.size.toLong() + 777L))
    }

    private fun buildGLBPropsForLevel(
        levelNumber: Int,
        path: LevelPath,
        maxProgress: Float,
        rand: Random
    ): Boolean {
        val isEnabled = GameConfig.GLB_PROPS_ENABLED && getGLBPropsFlagForLevel(levelNumber)
        if (!isEnabled) {
            Gdx.app?.log("WorldBuilder", "Level $levelNumber props: LEGACY (Disabled by flag)")
            BootLog.addStep("Level $levelNumber props: LEGACY")
            return false
        }

        val modelSpecs = LevelModelSet.getModelSpecsForLevel(levelNumber).filter { it.category != PropCategory.INTERIOR_MODULE }
        val folder = LevelModelSet.getModelFolder(levelNumber)
        glbSpecsTotalCount = modelSpecs.size

        if (modelSpecs.isEmpty()) {
            Gdx.app?.log("WorldBuilder", "Level $levelNumber props: LEGACY (Specs empty)")
            BootLog.addStep("Level $levelNumber props: LEGACY")
            return false
        }

        val pathCheckList = mutableListOf<String>()
        val uniqueLoadedModels = mutableSetOf<String>()

        for (spec in modelSpecs) {
            val fullPath = "$folder${spec.filename}"
            val exists = Gdx.files.internal(fullPath).exists()
            pathCheckList.add("[${spec.filename}: $exists]")
            if (exists) {
                uniqueLoadedModels.add(fullPath)
            }
        }

        glbModelsLoadedCount = uniqueLoadedModels.size
        glbPathStatusText = pathCheckList.take(4).joinToString(" ")

        var loadedCount = 0
        var skippedViolations = 0

        if (levelNumber == 1) {
            var firstFailureDetail = ""
            for ((idx, p) in LevelModelSet.LEVEL_1_PLACEMENTS.withIndex()) {
                if (p.pathProgress < path.totalLength - 5.0f) {
                    val fullPath = "$folder${p.filename}"
                    val exists = Gdx.files.internal(fullPath).exists()
                    val pt = path.pointAt(p.pathProgress)
                    val tangent = path.tangentAt(p.pathProgress)
                    val right = Vector3(tangent).crs(0f, 1f, 0f).nor()

                    val pos = Vector3(pt).add(Vector3(right).scl(p.offsetFromPath))
                    try {
                        val instance = ModelLoaderSafe.loadModelInstanceNormalized(fullPath, p.targetHeightMeters)
                        if (instance != null) {
                            val bounds = ModelLoaderSafe.getBoundingBox(fullPath) ?: BoundingBox()
                            val dim = Vector3()
                            bounds.getDimensions(dim)
                            val currentHeight = dim.y.coerceAtLeast(0.01f)
                            val scaleFactor = p.targetHeightMeters / currentHeight

                            val baseRotY = Math.atan2(-tangent.x.toDouble(), -tangent.z.toDouble()).toFloat()
                            val rotY = baseRotY + Math.toRadians(p.rotationYDeg.toDouble()).toFloat()

                            instance.transform.idt()
                            instance.transform.trn(pos)
                            instance.transform.rotateRad(Vector3.Y, rotY)
                            instance.transform.scl(scaleFactor)

                            propInstances.add(instance)
                            propPositions.add(pos)
                            loadedCount++
                        } else {
                            if (firstFailureDetail.isEmpty()) {
                                val err = ModelLoaderSafe.lastLoadError.ifEmpty { "instance is null" }
                                firstFailureDetail = "FAIL#$idx: folder='$folder', fullPath='$fullPath', exists=$exists, err='$err'"
                            }
                        }
                    } catch (e: Throwable) {
                        if (firstFailureDetail.isEmpty()) {
                            firstFailureDetail = "EXC#$idx: path='$fullPath', exists=$exists, err='${e.localizedMessage ?: e.toString()}'"
                        }
                    }
                }
            }

            if (firstFailureDetail.isNotEmpty()) {
                glbPathStatusText = firstFailureDetail
            }

            glbPlacedInstancesCount = loadedCount
            val isSuccess = loadedCount > 0
            val statusStr = if (isSuccess) "GLB" else "LEGACY"
            Gdx.app?.log("WorldBuilder", "Level 1 props: $statusStr ($loadedCount GLB instances placed explicitly, detail: $firstFailureDetail)")
            BootLog.addStep("Level 1 props: $statusStr")
            return isSuccess
        }

        var s = 6.0f
        val step = 6.0f

        while (s < maxProgress - 8.0f) {
            val pt = path.pointAt(s)
            val tangent = path.tangentAt(s)
            val right = Vector3(tangent).crs(0f, 1f, 0f).nor()
            val baseRotY = Math.atan2(-tangent.x.toDouble(), -tangent.z.toDouble()).toFloat()

            // Zombie clearance zone: No prop within 2m of any zombie progress
            val isNearZombie = activeLayout?.zombieProgresses?.any { Math.abs(it - s) < 2.0f } == true

            if (!isNearZombie) {
                val side = if ((s / step).toInt() % 2 == 0) -1f else 1f
                val spec = modelSpecs[rand.nextInt(modelSpecs.size)]
                val fullPath = "$folder${spec.filename}"

                val targetHeight = spec.targetHeightMeters.coerceAtMost(spec.maxTargetHeightMeters)
                val instance = ModelLoaderSafe.loadModelInstanceNormalized(fullPath, targetHeight)
                if (instance != null) {
                    val bounds = ModelLoaderSafe.getBoundingBox(fullPath) ?: BoundingBox()
                    val dim = Vector3()
                    bounds.getDimensions(dim)
                    val currentHeight = dim.y.coerceAtLeast(0.01f)
                    val scaleFactor = targetHeight / currentHeight

                    val scaledDimX = dim.x * scaleFactor
                    val scaledDimZ = dim.z * scaleFactor
                    val halfWidth = (scaledDimX.coerceAtLeast(scaledDimZ) * 0.5f).coerceAtLeast(0.3f)

                    // Dynamic offset: Outer edge <= 3.3m (inside 3.5m wall), Inner edge >= 1.8m (free center path)
                    val idealOffset = (3.3f - halfWidth).coerceAtLeast(1.8f + halfWidth)
                    val innerEdge = idealOffset - halfWidth

                    val pos = Vector3(pt).add(Vector3(right).scl(idealOffset * side))

                    if (isPositionValidForProp(pos, path, 1.8f)) {
                        if (loadedCount == 0) {
                            firstPropOrigHeight = currentHeight
                            firstPropScaleFactor = scaleFactor
                            firstPropFinalHeight = targetHeight
                            firstPropMinInnerX = innerEdge
                        }

                        val rotY = baseRotY + ((rand.nextFloat() - 0.5f) * 0.4f)
                        instance.transform.idt()
                        instance.transform.trn(pos)
                        instance.transform.rotateRad(Vector3.Y, rotY)
                        instance.transform.scl(scaleFactor)

                        propInstances.add(instance)
                        propPositions.add(pos)
                        loadedCount++
                    } else {
                        skippedViolations++
                    }
                }
            }

            s += step
        }

        glbPlacedInstancesCount = loadedCount
        val isSuccess = loadedCount > 0
        val statusStr = if (isSuccess) "GLB" else "LEGACY"
        Gdx.app?.log("WorldBuilder", "Level $levelNumber props: $statusStr ($loadedCount GLB instances, $skippedViolations skipped)")
        BootLog.addStep("Level $levelNumber props: $statusStr")

        return isSuccess
    }

    private fun buildGLBInteriorForLevel(
        levelNumber: Int,
        path: LevelPath,
        maxProgress: Float
    ): Boolean {
        val isEnabled = GameConfig.GLB_PROPS_ENABLED && getGLBInteriorFlagForLevel(levelNumber)
        if (!isEnabled) {
            Gdx.app?.log("WorldBuilder", "Level $levelNumber interior: LEGACY (Disabled by flag)")
            BootLog.addStep("Level $levelNumber interior: LEGACY")
            return false
        }

        val folder = LevelModelSet.getModelFolder(levelNumber)
        val moduleSpecs = LevelModelSet.getModelSpecsForLevel(levelNumber).filter { it.category == PropCategory.INTERIOR_MODULE }
        if (moduleSpecs.isEmpty()) {
            Gdx.app?.log("WorldBuilder", "Level $levelNumber interior: N/A")
            BootLog.addStep("Level $levelNumber interior: N/A")
            return false
        }

        var loadedCount = 0
        val moduleStep = 3.2f // Placed every 3.2m with 0.4m overlap along path
        var s = 0.0f

        val wallSpec = moduleSpecs.firstOrNull { it.filename.contains("wall", ignoreCase = true) || it.filename.contains("corridor", ignoreCase = true) }
        val floorSpec = moduleSpecs.firstOrNull { it.filename.contains("floor", ignoreCase = true) }

        while (s < maxProgress) {
            val pt = path.pointAt(s)
            val tangent = path.tangentAt(s)
            val right = Vector3(tangent).crs(0f, 1f, 0f).nor()
            val rotYRad = Math.atan2(-tangent.x.toDouble(), -tangent.z.toDouble()).toFloat()

            if (floorSpec != null) {
                val floorPath = "$folder${floorSpec.filename}"
                val floorInst = ModelLoaderSafe.loadModelInstanceNormalized(floorPath, 0.2f)
                if (floorInst != null) {
                    floorInst.transform.setToTranslation(pt)
                    floorInst.transform.rotateRad(Vector3.Y, rotYRad)
                    moduleInstances.add(floorInst)
                    modulePositions.add(Vector3(pt))
                    loadedCount++
                }
            }

            if (wallSpec != null) {
                val wallPath = "$folder${wallSpec.filename}"
                val leftPos = Vector3(pt).sub(Vector3(right).scl(3.5f))
                val leftInst = ModelLoaderSafe.loadModelInstanceNormalized(wallPath, wallSpec.targetHeightMeters)
                if (leftInst != null) {
                    leftInst.transform.setToTranslation(leftPos)
                    leftInst.transform.rotateRad(Vector3.Y, rotYRad)
                    moduleInstances.add(leftInst)
                    modulePositions.add(Vector3(leftPos))
                    loadedCount++
                }

                val rightPos = Vector3(pt).add(Vector3(right).scl(3.5f))
                val rightInst = ModelLoaderSafe.loadModelInstanceNormalized(wallPath, wallSpec.targetHeightMeters)
                if (rightInst != null) {
                    rightInst.transform.setToTranslation(rightPos)
                    rightInst.transform.rotateRad(Vector3.Y, rotYRad + Math.PI.toFloat())
                    moduleInstances.add(rightInst)
                    modulePositions.add(Vector3(rightPos))
                    loadedCount++
                }
            }

            s += moduleStep
        }

        val isSuccess = loadedCount > 0
        val statusStr = if (isSuccess) "GLB" else "LEGACY"
        Gdx.app?.log("WorldBuilder", "Level $levelNumber interior: $statusStr ($loadedCount GLB interior modules)")
        BootLog.addStep("Level $levelNumber interior: $statusStr")

        return isSuccess
    }

    private fun isPositionValidForProp(
        pos: Vector3,
        path: LevelPath,
        minLateralOffset: Float
    ): Boolean {
        val proj = path.projectPlayer(pos)
        if (Math.abs(proj.lateralOffset.toDouble()) < minLateralOffset.toDouble()) {
            return false
        }
        return true
    }

    private fun getGLBPropsFlagForLevel(levelNumber: Int): Boolean {
        return when (levelNumber) {
            1 -> GameConfig.LEVEL1_GLB_PROPS
            2 -> GameConfig.LEVEL2_GLB_PROPS
            3 -> GameConfig.LEVEL3_GLB_PROPS
            4 -> GameConfig.LEVEL4_GLB_PROPS
            5 -> GameConfig.LEVEL5_GLB_PROPS
            6 -> GameConfig.LEVEL6_GLB_PROPS
            7 -> GameConfig.LEVEL7_GLB_PROPS
            8 -> GameConfig.LEVEL8_GLB_PROPS
            9 -> GameConfig.LEVEL9_GLB_PROPS
            10 -> GameConfig.LEVEL10_GLB_PROPS
            else -> true
        }
    }

    private fun getGLBInteriorFlagForLevel(levelNumber: Int): Boolean {
        return when (levelNumber) {
            2 -> GameConfig.LEVEL2_GLB_INTERIOR
            3 -> GameConfig.LEVEL3_GLB_INTERIOR
            5 -> GameConfig.LEVEL5_GLB_INTERIOR
            6 -> GameConfig.LEVEL6_GLB_INTERIOR
            10 -> GameConfig.LEVEL10_GLB_INTERIOR
            else -> false
        }
    }

    private fun buildDistrict(levelNumber: Int, layout: LevelLayout, rand: Random) {
        try {
            val placed = DistrictDresser.dress(levelNumber, layout.path, safeHouseZ, layout.zombieProgresses, rand)
            districtInstanceCount = placed.size
            if (placed.isEmpty()) return
            if (Gdx.gl == null) {
                placed.forEach { districtFallback.add(it.instance) }
                return
            }
            val cache = com.badlogic.gdx.graphics.g3d.ModelCache()
            cache.begin()
            for (p in placed) cache.add(p.instance)
            cache.end()
            districtCache = cache
            BootLog.addStep("Level $levelNumber district: ${placed.size}")
        } catch (e: Throwable) {
            Gdx.app?.error("WorldBuilder", "District dressing failed for level $levelNumber", e)
        }
    }

    private fun buildDiscreteModulesForLevel(levelNumber: Int, identity: LevelIdentity, path: LevelPath, maxProgress: Float) {
        if (identity.wallModuleName.isEmpty()) return

        val moduleStep = 5.5f
        var s = 0.0f

        while (s < maxProgress) {
            val pt = path.pointAt(s)
            val tangent = path.tangentAt(s)
            val rotYRad = Math.atan2(-tangent.x.toDouble(), -tangent.z.toDouble()).toFloat()

            val wallInst = moduleMeshFactory.createModuleInstance(identity.wallModuleName)
            wallInst.transform.setToTranslation(pt)
            wallInst.transform.rotateRad(Vector3.Y, rotYRad)

            moduleInstances.add(wallInst)
            modulePositions.add(Vector3(pt))

            if (!identity.ceilingModuleName.isNullOrEmpty()) {
                val ceilInst = moduleMeshFactory.createModuleInstance(identity.ceilingModuleName)
                ceilInst.transform.setToTranslation(pt)
                ceilInst.transform.rotateRad(Vector3.Y, rotYRad)

                moduleInstances.add(ceilInst)
                modulePositions.add(Vector3(pt))
            }

            s += moduleStep
        }
    }

    private fun buildThemedPropsForLevel(levelNumber: Int, identity: LevelIdentity, path: LevelPath, maxProgress: Float, rand: Random) {
        val palette = when (levelNumber) {
            1 -> listOf("CAR", "FENCE", "BARREL", "POLE", "CRATE", "TREE_DEAD", "TREE_PINE", "ROCK")
            2 -> listOf("STRETCHER", "WHEELCHAIR", "POLE", "CRATE", "BARREL")
            3 -> listOf("CRATE", "BARREL", "FORKLIFT", "CONTAINER", "FENCE")
            4 -> listOf("TREE_ROUND", "TREE_PINE", "TREE_DEAD", "BUSH", "ROCK")
            5 -> listOf("TRAIN_CAR", "YELLOW_FRONT_TRAIN", "CRATE", "POLE", "BARREL")
            6 -> listOf("BIO_VAT", "CRATE", "BARREL", "POLE")
            7 -> listOf("TOMBSTONE", "STRETCHER", "POLE", "ROCK", "TORCH_BRAZIER")
            8 -> listOf("SANDBAG", "AMBULANCE", "CRATE", "BARREL", "POLE", "FENCE")
            9 -> listOf("FENCE", "ESCALATOR", "CRATE", "BARREL", "POLE")
            10 -> listOf("ALTAR_THRONE", "TORCH_BRAZIER", "POLE", "ROCK", "STRETCHER")
            else -> listOf("CRATE", "BARREL", "FENCE", "POLE")
        }

        if (LevelIdentity.hasIdentity(levelNumber)) {
            val setPieceCount = identity.setPieceTypes.size
            for (i in 0 until setPieceCount) {
                val spProg = (maxProgress / (setPieceCount + 1)) * (i + 1)
                val spPt = path.pointAt(spProg)
                val spTan = path.tangentAt(spProg)
                val spRight = Vector3(spTan).crs(0f, 1f, 0f).nor()
                val spRotRad = Math.atan2(-spTan.x.toDouble(), -spTan.z.toDouble()).toFloat()

                val spType = identity.setPieceTypes[i]
                val spInst = moduleMeshFactory.createModuleInstance(spType)

                val spPos = Vector3(spPt).sub(Vector3(spRight).scl(4.2f))
                spInst.transform.setToTranslation(spPos)
                spInst.transform.rotateRad(Vector3.Y, spRotRad)

                propInstances.add(spInst)
                propPositions.add(spPos)
            }
        }

        var s = 6.0f
        val step = 6.5f

        while (s < maxProgress - 6.0f) {
            val pt = path.pointAt(s)
            val tangent = path.tangentAt(s)
            val right = Vector3(tangent).crs(0f, 1f, 0f).nor()
            val baseRotY = Math.atan2(-tangent.x.toDouble(), -tangent.z.toDouble()).toFloat()

            if (rand.nextFloat() < 0.75f) {
                val propType = palette[rand.nextInt(palette.size)]
                val pInst = propFactory.createPropInstance(propType)

                val offsetL = 4.2f + (rand.nextFloat() * 2.5f)
                val posL = Vector3(pt).sub(Vector3(right).scl(offsetL))
                val rotL = baseRotY + ((rand.nextFloat() - 0.5f) * 0.8f)
                val scaleL = 0.85f + (rand.nextFloat() * 0.3f)

                pInst.transform.setToTranslation(posL)
                pInst.transform.rotateRad(Vector3.Y, rotL)
                pInst.transform.scl(scaleL)

                propInstances.add(pInst)
                propPositions.add(posL)
            }

            if (rand.nextFloat() < 0.75f) {
                val propType = palette[rand.nextInt(palette.size)]
                val pInst = propFactory.createPropInstance(propType)

                val offsetR = 4.2f + (rand.nextFloat() * 2.5f)
                val posR = Vector3(pt).add(Vector3(right).scl(offsetR))
                val rotR = baseRotY + ((rand.nextFloat() - 0.5f) * 0.8f)
                val scaleR = 0.85f + (rand.nextFloat() * 0.3f)

                pInst.transform.setToTranslation(posR)
                pInst.transform.rotateRad(Vector3.Y, rotR)
                pInst.transform.scl(scaleR)

                propInstances.add(pInst)
                propPositions.add(posR)
            }

            s += step
        }
    }

    private fun buildRibbonRoadMesh(path: LevelPath, maxProgress: Float, roadMat: Material, attr: Long) {
        val step = 1.0f

        modelBuilder.begin()
        val mpRoad = modelBuilder.part("road_ribbon", GL20.GL_TRIANGLES, attr, roadMat)

        var s = -5.0f
        while (s < maxProgress + 10f) {
            val pt0 = path.pointAt(s)
            val tan0 = path.tangentAt(s)
            val right0 = Vector3(tan0).crs(0f, 1f, 0f).nor()

            val pt1 = path.pointAt(s + step)
            val tan1 = path.tangentAt(s + step)
            val right1 = Vector3(tan1).crs(0f, 1f, 0f).nor()

            val v0L = Vector3(pt0).sub(Vector3(right0).scl(4.0f))
            val v0R = Vector3(pt0).add(Vector3(right0).scl(4.0f))

            val v1L = Vector3(pt1).sub(Vector3(right1).scl(4.0f))
            val v1R = Vector3(pt1).add(Vector3(right1).scl(4.0f))

            val v0TexY = s / 4.0f
            val v1TexY = (s + step) / 4.0f

            val v00 = MeshPartBuilder.VertexInfo().setPos(v0L.x, 0.02f, v0L.z).setNor(0f, 1f, 0f).setUV(0f, v0TexY)
            val v10 = MeshPartBuilder.VertexInfo().setPos(v0R.x, 0.02f, v0R.z).setNor(0f, 1f, 0f).setUV(1f, v0TexY)
            val v11 = MeshPartBuilder.VertexInfo().setPos(v1R.x, 0.02f, v1R.z).setNor(0f, 1f, 0f).setUV(1f, v1TexY)
            val v01 = MeshPartBuilder.VertexInfo().setPos(v1L.x, 0.02f, v1L.z).setNor(0f, 1f, 0f).setUV(0f, v1TexY)

            mpRoad.rect(v00, v10, v11, v01)

            s += step
        }

        val roadModel = modelBuilder.end()
        createdModels.add(roadModel)
        ribbonRoadInstance = ModelInstance(roadModel)
    }

    private fun buildSurroundingTerrainMesh(path: LevelPath, maxProgress: Float, grassMat: Material, attr: Long) {
        val step = 2.0f

        modelBuilder.begin()
        val mpGrass = modelBuilder.part("grass_terrain", GL20.GL_TRIANGLES, attr, grassMat)

        var s = -10.0f
        while (s < maxProgress + 15f) {
            val pt0 = path.pointAt(s)
            val tan0 = path.tangentAt(s)
            val right0 = Vector3(tan0).crs(0f, 1f, 0f).nor()

            val pt1 = path.pointAt(s + step)
            val tan1 = path.tangentAt(s + step)
            val right1 = Vector3(tan1).crs(0f, 1f, 0f).nor()

            val roadLeft0 = Vector3(pt0).sub(Vector3(right0).scl(4.0f))
            val roadRight0 = Vector3(pt0).add(Vector3(right0).scl(4.0f))
            val outerLeft0 = Vector3(pt0).sub(Vector3(right0).scl(30.0f))
            val outerRight0 = Vector3(pt0).add(Vector3(right0).scl(30.0f))

            val roadLeft1 = Vector3(pt1).sub(Vector3(right1).scl(4.0f))
            val roadRight1 = Vector3(pt1).add(Vector3(right1).scl(4.0f))
            val outerLeft1 = Vector3(pt1).sub(Vector3(right1).scl(30.0f))
            val outerRight1 = Vector3(pt1).add(Vector3(right1).scl(30.0f))

            val texY0 = s / 6.0f
            val texY1 = (s + step) / 6.0f

            val vL_Out0 = MeshPartBuilder.VertexInfo().setPos(outerLeft0.x, 0f, outerLeft0.z).setNor(0f, 1f, 0f).setUV(0f, texY0)
            val vL_In0 = MeshPartBuilder.VertexInfo().setPos(roadLeft0.x, 0f, roadLeft0.z).setNor(0f, 1f, 0f).setUV(1f, texY0)
            val vL_In1 = MeshPartBuilder.VertexInfo().setPos(roadLeft1.x, 0f, roadLeft1.z).setNor(0f, 1f, 0f).setUV(1f, texY1)
            val vL_Out1 = MeshPartBuilder.VertexInfo().setPos(outerLeft1.x, 0f, outerLeft1.z).setNor(0f, 1f, 0f).setUV(0f, texY1)

            mpGrass.rect(vL_Out0, vL_In0, vL_In1, vL_Out1)

            val vR_In0 = MeshPartBuilder.VertexInfo().setPos(roadRight0.x, 0f, roadRight0.z).setNor(0f, 1f, 0f).setUV(0f, texY0)
            val vR_Out0 = MeshPartBuilder.VertexInfo().setPos(outerRight0.x, 0f, outerRight0.z).setNor(0f, 1f, 0f).setUV(1f, texY0)
            val vR_Out1 = MeshPartBuilder.VertexInfo().setPos(outerRight1.x, 0f, outerRight1.z).setNor(0f, 1f, 0f).setUV(1f, texY1)
            val vR_In1 = MeshPartBuilder.VertexInfo().setPos(roadRight1.x, 0f, roadRight1.z).setNor(0f, 1f, 0f).setUV(0f, texY1)

            mpGrass.rect(vR_In0, vR_Out0, vR_Out1, vR_In1)

            s += step
        }

        val terrainModel = modelBuilder.end()
        createdModels.add(terrainModel)
        terrainInstance = ModelInstance(terrainModel)
    }

    private fun buildSkyDome(horizonColor: Color) {
        val skyMat = Material(ColorAttribute.createDiffuse(horizonColor))

        modelBuilder.begin()
        val mp = modelBuilder.part("skydome", GL20.GL_TRIANGLES, (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(), skyMat)
        mp.sphere(250f, 250f, 250f, 16, 16)
        val m = modelBuilder.end()
        createdModels.add(m)
        skyInstance = ModelInstance(m)
    }

    private fun buildCelestialBody(celestial: GameConfig.CelestialBody, dirX: Float, dirY: Float, dirZ: Float) {
        val cColor = if (celestial == GameConfig.CelestialBody.SUN_DAY || celestial == GameConfig.CelestialBody.SUN_SUNSET) Color(1.0f, 0.95f, 0.7f, 1f) else Color(0.85f, 0.90f, 1.0f, 1f)
        val cMat = Material(ColorAttribute.createDiffuse(cColor), ColorAttribute.createEmissive(cColor))

        modelBuilder.begin()
        val mp = modelBuilder.part("celestial", GL20.GL_TRIANGLES, (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(), cMat)
        mp.sphere(12f, 12f, 12f, 10, 10)
        val m = modelBuilder.end()
        createdModels.add(m)

        val inst = ModelInstance(m)
        val cPos = Vector3(-dirX, -dirY, -dirZ).nor().scl(120f)
        inst.transform.setToTranslation(cPos)
        sunMoonInstance = inst
    }

    private fun createAsphaltRoadTexture(): Texture {
        val pixmap = Pixmap(64, 64, Pixmap.Format.RGBA8888)
        pixmap.setColor(0.18f, 0.18f, 0.20f, 1.0f)
        pixmap.fill()

        pixmap.setColor(0.24f, 0.24f, 0.26f, 1.0f)
        for (i in 0 until 120) {
            val rx = (Math.random() * 64).toInt()
            val ry = (Math.random() * 64).toInt()
            pixmap.drawPixel(rx, ry)
        }

        // Thin, faded, dashed centre line (was a solid 6/64 stripe ≈ 75 cm wide)
        pixmap.setColor(0.62f, 0.58f, 0.38f, 1.0f)
        pixmap.fillRectangle(31, 0, 2, 36)

        val tex = Texture(pixmap)
        tex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat)
        pixmap.dispose()

        createdTextures.add(tex)
        return tex
    }

    private fun createGrassTexture(): Texture {
        val pixmap = Pixmap(64, 64, Pixmap.Format.RGBA8888)
        pixmap.setColor(0.12f, 0.22f, 0.12f, 1.0f)
        pixmap.fill()

        pixmap.setColor(0.16f, 0.28f, 0.16f, 1.0f)
        for (i in 0 until 200) {
            val rx = (Math.random() * 64).toInt()
            val ry = (Math.random() * 64).toInt()
            pixmap.drawPixel(rx, ry)
        }

        val tex = Texture(pixmap)
        tex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat)
        pixmap.dispose()

        createdTextures.add(tex)
        return tex
    }

    fun render(modelBatch: ModelBatch, camera: PerspectiveCamera) {
        try {
            skyInstance?.let {
                it.transform.setToTranslation(camera.position)
                modelBatch.render(it)
            }
            sunMoonInstance?.let { modelBatch.render(it) }

            ribbonRoadInstance?.let { modelBatch.render(it) }
            terrainInstance?.let { modelBatch.render(it) }
            safeHouseInstance?.let { modelBatch.render(it) }
            districtCache?.let { modelBatch.render(it, environment) }
            for (inst in districtFallback) modelBatch.render(inst, environment)
            landmarkInstance?.let { modelBatch.render(it) }

            val camPos = camera.position
            var renderedThisFrame = 0

            for (i in moduleInstances.indices) {
                val modInst = moduleInstances[i]
                val modPos = modulePositions[i]
                if (modPos.dst(camPos) <= 80.0f) {
                    modelBatch.render(modInst, environment)
                    renderedThisFrame++
                }
            }

            for (i in propInstances.indices) {
                val propInst = propInstances[i]
                val propPos = propPositions[i]
                if (propPos.dst(camPos) <= 80.0f) {
                    modelBatch.render(propInst, environment)
                    renderedThisFrame++
                }
            }
            glbRenderedInstancesCount = renderedThisFrame
        } catch (e: Throwable) {
            Gdx.app.error("WorldBuilder", "Render error: ${e.localizedMessage}")
        }
    }

    fun clearWorld() {
        try { districtCache?.dispose() } catch (_: Throwable) {}
        districtCache = null
        districtFallback.clear()
        districtInstanceCount = 0
        moduleInstances.clear()
        modulePositions.clear()
        propInstances.clear()
        propPositions.clear()

        for (m in createdModels) {
            try {
                m.dispose()
            } catch (_: Throwable) {
            }
        }
        createdModels.clear()

        for (t in createdTextures) {
            try {
                t.dispose()
            } catch (_: Throwable) {
            }
        }
        createdTextures.clear()

        ModelLoaderSafe.clearCache()
    }

    override fun dispose() {
        clearWorld()
    }
}
