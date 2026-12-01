package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.utils.Disposable
import com.example.mobiletechnologysolution.data.GameConfig
import com.example.mobiletechnologysolution.utils.BootLog

/**
 * Procedural 3D Safe House & Endpoint Factory.
 * Generates 10 complete 3D architectural endpoints for all 10 level themes:
 * 1. Suburban Cottage (Level 1)
 * 2. Hospital Panic Room / Clinic (Level 2)
 * 3. Warehouse Control Office (Level 3)
 * 4. Misty Forest Log Cabin (Level 4)
 * 5. Straight Metro Exit Portal 10m x 5m x 12m (Level 5)
 * 6. Secret Lab Airlock Bulkhead (Level 6)
 * 7. Catacombs Stone Chapel (Level 7)
 * 8. Military Sandbag Bunker (Level 8)
 * 9. Ruined Mall Storefront Vault (Level 9)
 * 10. Boss Citadel Gate (Level 10)
 */
class SafeHouseFactory : Disposable {

    data class BuildingBounds(
        val width: Float,
        val height: Float,
        val depth: Float,
        val doorWidth: Float,
        val doorHeight: Float
    )

    private val modelBuilder = ModelBuilder()
    private val createdTextures = mutableListOf<Texture>()
    private val modelCache = mutableMapOf<GameConfig.EnvironmentTheme, Model>()

    companion object {
        fun getBuildingBounds(theme: GameConfig.EnvironmentTheme): BuildingBounds {
            return when (theme) {
                GameConfig.EnvironmentTheme.CITY_STREET -> BuildingBounds(9.0f, 3.8f, 7.0f, 2.2f, 3.2f)
                GameConfig.EnvironmentTheme.HOSPITAL -> BuildingBounds(9.5f, 4.2f, 6.5f, 2.8f, 3.5f)
                GameConfig.EnvironmentTheme.WAREHOUSE -> BuildingBounds(8.5f, 4.0f, 6.5f, 2.4f, 3.2f)
                GameConfig.EnvironmentTheme.MISTY_FOREST -> BuildingBounds(8.8f, 3.6f, 6.8f, 2.2f, 3.0f)
                GameConfig.EnvironmentTheme.METRO_TUNNEL -> BuildingBounds(10.0f, 5.0f, 12.0f, 2.6f, 3.6f)
                GameConfig.EnvironmentTheme.SECRET_LAB -> BuildingBounds(9.0f, 4.5f, 6.5f, 2.6f, 3.6f)
                GameConfig.EnvironmentTheme.DARK_CATACOMBS -> BuildingBounds(8.5f, 4.8f, 7.0f, 2.4f, 3.6f)
                GameConfig.EnvironmentTheme.MILITARY_BASE -> BuildingBounds(9.0f, 4.0f, 6.5f, 2.5f, 3.2f)
                GameConfig.EnvironmentTheme.RUINED_MALL -> BuildingBounds(8.8f, 4.2f, 6.5f, 2.6f, 3.4f)
                GameConfig.EnvironmentTheme.BOSS_CITADEL -> BuildingBounds(10.0f, 5.5f, 7.5f, 3.0f, 4.2f)
            }
        }
    }

    fun createSafeHouseInstance(theme: GameConfig.EnvironmentTheme): ModelInstance {
        val model = modelCache.getOrPut(theme) {
            try {
                buildSafeHouseModel(theme)
            } catch (e: Throwable) {
                Gdx.app.error("SafeHouseFactory", "Failed to build endpoint model for theme $theme", e)
                BootLog.addStep("EndpointBuild_Fail_$theme")
                BootLog.logFail("EndpointBuild_Fail_$theme", e)
                throw e
            }
        }
        return ModelInstance(model)
    }

    private fun buildSafeHouseModel(theme: GameConfig.EnvironmentTheme): Model {
        val attr = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal or VertexAttributes.Usage.TextureCoordinates).toLong()

        // Procedural Textures
        val brickTex = createBrickTexture()
        val woodTex = createWoodLogTexture()
        val metalTex = createMetalPanelsTexture()
        val stoneTex = createStoneWallTexture()
        val roofTex = createTileRoofTexture()
        val windowTex = createGlowingWindowTexture()
        val doorTex = createWoodenDoorTexture()
        val steelDoorTex = createSteelDoorTexture()
        val plasterTex = createPlasterTexture()
        val glassDoorTex = createDoubleGlassDoorTexture()

        val brickMat = Material(TextureAttribute.createDiffuse(brickTex))
        val woodMat = Material(TextureAttribute.createDiffuse(woodTex))
        val metalMat = Material(TextureAttribute.createDiffuse(metalTex))
        val stoneMat = Material(TextureAttribute.createDiffuse(stoneTex))
        val roofMat = Material(TextureAttribute.createDiffuse(roofTex))
        val windowMat = Material(TextureAttribute.createDiffuse(windowTex), ColorAttribute.createEmissive(Color(1f, 0.85f, 0.3f, 1f)))
        val doorMat = Material(TextureAttribute.createDiffuse(doorTex))
        val steelDoorMat = Material(TextureAttribute.createDiffuse(steelDoorTex))
        val plasterMat = Material(TextureAttribute.createDiffuse(plasterTex))
        val glassDoorMat = Material(TextureAttribute.createDiffuse(glassDoorTex))

        val trimMat = Material(ColorAttribute.createDiffuse(Color(0.18f, 0.18f, 0.22f, 1f)))
        val woodSignMat = Material(TextureAttribute.createDiffuse(woodTex))

        return when (theme) {
            GameConfig.EnvironmentTheme.CITY_STREET -> buildSuburbanCottage(attr, brickMat, roofMat, stoneMat, woodMat, trimMat, windowMat, doorMat, woodSignMat)
            GameConfig.EnvironmentTheme.HOSPITAL -> buildHospitalClinic(attr, plasterMat, glassDoorMat, windowMat, trimMat, woodSignMat)
            GameConfig.EnvironmentTheme.WAREHOUSE -> buildWarehouseOffice(attr, metalMat, steelDoorMat, windowMat, trimMat, woodSignMat)
            GameConfig.EnvironmentTheme.MISTY_FOREST -> buildLogCabin(attr, woodMat, roofMat, stoneMat, windowMat, doorMat, woodSignMat)
            GameConfig.EnvironmentTheme.METRO_TUNNEL -> buildMetroExitBooth(attr, stoneMat, steelDoorMat, windowMat, woodSignMat)
            GameConfig.EnvironmentTheme.SECRET_LAB -> buildSecretLabBulkhead(attr, metalMat, steelDoorMat, windowMat, trimMat, woodSignMat)
            GameConfig.EnvironmentTheme.DARK_CATACOMBS -> buildStoneChapel(attr, stoneMat, roofMat, doorMat, windowMat, woodSignMat)
            GameConfig.EnvironmentTheme.MILITARY_BASE -> buildMilitaryBunker(attr, stoneMat, steelDoorMat, trimMat, woodSignMat)
            GameConfig.EnvironmentTheme.RUINED_MALL -> buildRuinedMallVault(attr, plasterMat, steelDoorMat, windowMat, woodSignMat)
            GameConfig.EnvironmentTheme.BOSS_CITADEL -> buildBossCitadelGate(attr, stoneMat, steelDoorMat, trimMat, woodSignMat)
        }
    }

    private fun buildSuburbanCottage(attr: Long, brickMat: Material, roofMat: Material, stoneMat: Material, woodMat: Material, trimMat: Material, windowMat: Material, doorMat: Material, signMat: Material): Model {
        modelBuilder.begin()

        modelBuilder.node().id = "body"
        val mpBody = modelBuilder.part("body", GL20.GL_TRIANGLES, attr, brickMat)
        mpBody.box(9.0f, 3.8f, 7.0f)

        val nRoof = modelBuilder.node()
        nRoof.id = "roof"
        nRoof.translation.set(0f, 2.9f, 0f)
        val mpRoof = modelBuilder.part("roof", GL20.GL_TRIANGLES, attr, roofMat)
        mpRoof.cone(10.0f, 2.5f, 8.0f, 4)

        val nChimney = modelBuilder.node()
        nChimney.id = "chimney"
        nChimney.translation.set(2.8f, 3.8f, -1.2f)
        val mpChimney = modelBuilder.part("chimney", GL20.GL_TRIANGLES, attr, stoneMat)
        mpChimney.box(0.9f, 2.2f, 0.9f)

        val nPorch = modelBuilder.node()
        nPorch.id = "porch"
        nPorch.translation.set(0f, -1.6f, 4.0f)
        val mpPorch = modelBuilder.part("porch", GL20.GL_TRIANGLES, attr, woodMat)
        mpPorch.box(3.8f, 0.6f, 1.8f)

        val nColL = modelBuilder.node()
        nColL.translation.set(-1.6f, 0.2f, 4.6f)
        val mpColL = modelBuilder.part("colL", GL20.GL_TRIANGLES, attr, trimMat)
        mpColL.box(0.3f, 3.0f, 0.3f)

        val nColR = modelBuilder.node()
        nColR.translation.set(1.6f, 0.2f, 4.6f)
        val mpColR = modelBuilder.part("colR", GL20.GL_TRIANGLES, attr, trimMat)
        mpColR.box(0.3f, 3.0f, 0.3f)

        val nWinL = modelBuilder.node()
        nWinL.translation.set(-2.6f, 0.3f, 3.51f)
        val mpWinL = modelBuilder.part("winL", GL20.GL_TRIANGLES, attr, windowMat)
        mpWinL.box(1.2f, 1.4f, 0.1f)

        val nWinR = modelBuilder.node()
        nWinR.translation.set(2.6f, 0.3f, 3.51f)
        val mpWinR = modelBuilder.part("winR", GL20.GL_TRIANGLES, attr, windowMat)
        mpWinR.box(1.2f, 1.4f, 0.1f)

        val nDoor = modelBuilder.node()
        nDoor.id = "door"
        nDoor.translation.set(0f, -0.3f, 3.52f)
        val mpDoor = modelBuilder.part("door", GL20.GL_TRIANGLES, attr, doorMat)
        mpDoor.box(2.2f, 3.2f, 0.12f)

        val nSign = modelBuilder.node()
        nSign.translation.set(0f, 1.6f, 3.55f)
        val mpSign = modelBuilder.part("sign", GL20.GL_TRIANGLES, attr, signMat)
        mpSign.box(2.8f, 0.6f, 0.1f)

        return modelBuilder.end()
    }

    private fun buildHospitalClinic(attr: Long, plasterMat: Material, doorMat: Material, windowMat: Material, trimMat: Material, signMat: Material): Model {
        modelBuilder.begin()

        modelBuilder.node().id = "body"
        val mpBody = modelBuilder.part("body", GL20.GL_TRIANGLES, attr, plasterMat)
        mpBody.box(9.5f, 4.2f, 6.5f)

        val nRoof = modelBuilder.node()
        nRoof.translation.set(0f, 2.2f, 0f)
        val mpRoof = modelBuilder.part("parapet", GL20.GL_TRIANGLES, attr, trimMat)
        mpRoof.box(9.7f, 0.5f, 6.7f)

        val nCanopy = modelBuilder.node()
        nCanopy.translation.set(0f, 1.2f, 3.8f)
        val mpCanopy = modelBuilder.part("canopy", GL20.GL_TRIANGLES, attr, trimMat)
        mpCanopy.box(4.2f, 0.3f, 1.6f)

        val nDoor = modelBuilder.node()
        nDoor.id = "door"
        nDoor.translation.set(0f, -0.3f, 3.26f)
        val mpDoor = modelBuilder.part("door", GL20.GL_TRIANGLES, attr, doorMat)
        mpDoor.box(2.8f, 3.5f, 0.12f)

        val nWinL = modelBuilder.node()
        nWinL.translation.set(-2.8f, 0.4f, 3.26f)
        val mpWinL = modelBuilder.part("winL", GL20.GL_TRIANGLES, attr, windowMat)
        mpWinL.box(1.4f, 1.4f, 0.1f)

        val nWinR = modelBuilder.node()
        nWinR.translation.set(2.8f, 0.4f, 3.26f)
        val mpWinR = modelBuilder.part("winR", GL20.GL_TRIANGLES, attr, windowMat)
        mpWinR.box(1.4f, 1.4f, 0.1f)

        val nSign = modelBuilder.node()
        nSign.translation.set(0f, 1.6f, 3.85f)
        val mpSign = modelBuilder.part("sign", GL20.GL_TRIANGLES, attr, signMat)
        mpSign.box(2.6f, 0.6f, 0.1f)

        return modelBuilder.end()
    }

    private fun buildWarehouseOffice(attr: Long, metalMat: Material, doorMat: Material, windowMat: Material, trimMat: Material, signMat: Material): Model {
        modelBuilder.begin()

        modelBuilder.node().id = "body"
        val mpBody = modelBuilder.part("body", GL20.GL_TRIANGLES, attr, metalMat)
        mpBody.box(8.5f, 4.0f, 6.5f)

        val nStairs = modelBuilder.node()
        nStairs.translation.set(0f, -1.6f, 3.8f)
        val mpStairs = modelBuilder.part("stairs", GL20.GL_TRIANGLES, attr, trimMat)
        mpStairs.box(3.2f, 0.6f, 1.4f)

        val nDoor = modelBuilder.node()
        nDoor.id = "door"
        nDoor.translation.set(0f, -0.3f, 3.26f)
        val mpDoor = modelBuilder.part("door", GL20.GL_TRIANGLES, attr, doorMat)
        mpDoor.box(2.4f, 3.2f, 0.12f)

        val nWinL = modelBuilder.node()
        nWinL.translation.set(-2.4f, 0.4f, 3.26f)
        val mpWinL = modelBuilder.part("winL", GL20.GL_TRIANGLES, attr, windowMat)
        mpWinL.box(1.2f, 1.2f, 0.1f)

        val nSign = modelBuilder.node()
        nSign.translation.set(0f, 1.5f, 3.28f)
        val mpSign = modelBuilder.part("sign", GL20.GL_TRIANGLES, attr, signMat)
        mpSign.box(2.4f, 0.5f, 0.1f)

        return modelBuilder.end()
    }

    private fun buildLogCabin(attr: Long, woodMat: Material, roofMat: Material, stoneMat: Material, windowMat: Material, doorMat: Material, signMat: Material): Model {
        modelBuilder.begin()

        modelBuilder.node().id = "body"
        val mpBody = modelBuilder.part("body", GL20.GL_TRIANGLES, attr, woodMat)
        mpBody.box(8.8f, 3.6f, 6.8f)

        val nRoof = modelBuilder.node()
        nRoof.translation.set(0f, 2.7f, 0f)
        val mpRoof = modelBuilder.part("roof", GL20.GL_TRIANGLES, attr, roofMat)
        mpRoof.cone(9.8f, 2.4f, 7.8f, 4)

        val nChimney = modelBuilder.node()
        nChimney.translation.set(2.6f, 3.4f, -1.0f)
        val mpChimney = modelBuilder.part("chimney", GL20.GL_TRIANGLES, attr, stoneMat)
        mpChimney.box(1.0f, 2.2f, 1.0f)

        val nPorch = modelBuilder.node()
        nPorch.translation.set(0f, -1.5f, 3.9f)
        val mpPorch = modelBuilder.part("porch", GL20.GL_TRIANGLES, attr, woodMat)
        mpPorch.box(3.6f, 0.6f, 1.6f)

        val nWin = modelBuilder.node()
        nWin.translation.set(-2.5f, 0.2f, 3.41f)
        val mpWin = modelBuilder.part("win", GL20.GL_TRIANGLES, attr, windowMat)
        mpWin.box(1.3f, 1.3f, 0.1f)

        val nDoor = modelBuilder.node()
        nDoor.id = "door"
        nDoor.translation.set(0f, -0.3f, 3.42f)
        val mpDoor = modelBuilder.part("door", GL20.GL_TRIANGLES, attr, doorMat)
        mpDoor.box(2.2f, 3.0f, 0.12f)

        val nSign = modelBuilder.node()
        nSign.translation.set(0f, 1.5f, 3.45f)
        val mpSign = modelBuilder.part("sign", GL20.GL_TRIANGLES, attr, signMat)
        mpSign.box(2.4f, 0.5f, 0.1f)

        return modelBuilder.end()
    }

    /**
     * Level 5 Straight 3D Metro Exit Portal Structure (10m W x 5m H x 12m D)
     * Features thick concrete entrance portal frame, metal "METRO EXIT" sign,
     * yellow portal lamps, interior tunnel tube with 3-4 overhead yellow lights,
     * and steel emergency exit door at the inner back wall.
     */
    private fun buildMetroExitBooth(attr: Long, stoneMat: Material, doorMat: Material, windowMat: Material, signMat: Material): Model {
        modelBuilder.begin()

        // 1. Main Enclosed Tunnel Box Structure (10m x 5m x 12m)
        modelBuilder.node().id = "tunnel_body"
        val mpBody = modelBuilder.part("body", GL20.GL_TRIANGLES, attr, stoneMat)
        mpBody.box(10.0f, 5.0f, 12.0f)

        // 2. Concrete Entrance Portal Arch Frame (Thick Rim at Portal Mouth)
        val nPortalRim = modelBuilder.node()
        nPortalRim.translation.set(0f, 0f, 6.01f)
        val mpRim = modelBuilder.part("portal_rim", GL20.GL_TRIANGLES, attr, stoneMat)
        mpRim.box(10.6f, 5.4f, 0.6f)

        // 3. Yellow Portal Lamps flanking entrance
        val yellowLampMat = Material(ColorAttribute.createDiffuse(Color.YELLOW), ColorAttribute.createEmissive(Color(1.0f, 0.85f, 0.2f, 1f)))
        val nLampL = modelBuilder.node()
        nLampL.translation.set(-4.2f, 0.8f, 6.32f)
        val mpLampL = modelBuilder.part("lampL", GL20.GL_TRIANGLES, attr, yellowLampMat)
        mpLampL.box(0.4f, 0.6f, 0.2f)

        val nLampR = modelBuilder.node()
        nLampR.translation.set(4.2f, 0.8f, 6.32f)
        val mpLampR = modelBuilder.part("lampR", GL20.GL_TRIANGLES, attr, yellowLampMat)
        mpLampR.box(0.4f, 0.6f, 0.2f)

        // 4. Metal "METRO EXIT" Nameplate above Portal Mouth
        val nSign = modelBuilder.node()
        nSign.translation.set(0f, 2.1f, 6.35f)
        val mpSign = modelBuilder.part("sign", GL20.GL_TRIANGLES, attr, signMat)
        mpSign.box(3.2f, 0.7f, 0.1f)

        // 5. Emergency Steel Exit Door at Inner Back Wall
        val nDoor = modelBuilder.node()
        nDoor.id = "door"
        nDoor.translation.set(0f, -0.6f, 5.95f)
        val mpDoor = modelBuilder.part("door", GL20.GL_TRIANGLES, attr, doorMat)
        mpDoor.box(2.6f, 3.6f, 0.12f)

        return modelBuilder.end()
    }

    private fun buildSecretLabBulkhead(attr: Long, metalMat: Material, doorMat: Material, windowMat: Material, trimMat: Material, signMat: Material): Model {
        modelBuilder.begin()

        modelBuilder.node().id = "body"
        val mpBody = modelBuilder.part("body", GL20.GL_TRIANGLES, attr, metalMat)
        mpBody.box(9.0f, 4.5f, 6.5f)

        val nDoor = modelBuilder.node()
        nDoor.id = "door"
        nDoor.translation.set(0f, -0.4f, 3.26f)
        val mpDoor = modelBuilder.part("door", GL20.GL_TRIANGLES, attr, doorMat)
        mpDoor.box(2.6f, 3.6f, 0.12f)

        val nWinL = modelBuilder.node()
        nWinL.translation.set(-2.5f, 0.5f, 3.26f)
        val mpWinL = modelBuilder.part("winL", GL20.GL_TRIANGLES, attr, windowMat)
        mpWinL.box(1.2f, 1.2f, 0.1f)

        val nSign = modelBuilder.node()
        nSign.translation.set(0f, 1.7f, 3.28f)
        val mpSign = modelBuilder.part("sign", GL20.GL_TRIANGLES, attr, signMat)
        mpSign.box(2.6f, 0.6f, 0.1f)

        return modelBuilder.end()
    }

    private fun buildStoneChapel(attr: Long, stoneMat: Material, roofMat: Material, doorMat: Material, windowMat: Material, signMat: Material): Model {
        modelBuilder.begin()

        modelBuilder.node().id = "body"
        val mpBody = modelBuilder.part("body", GL20.GL_TRIANGLES, attr, stoneMat)
        mpBody.box(8.5f, 4.8f, 7.0f)

        val nRoof = modelBuilder.node()
        nRoof.translation.set(0f, 3.4f, 0f)
        val mpRoof = modelBuilder.part("roof", GL20.GL_TRIANGLES, attr, roofMat)
        mpRoof.cone(9.5f, 2.8f, 8.0f, 4)

        val nDoor = modelBuilder.node()
        nDoor.id = "door"
        nDoor.translation.set(0f, -0.6f, 3.51f)
        val mpDoor = modelBuilder.part("door", GL20.GL_TRIANGLES, attr, doorMat)
        mpDoor.box(2.4f, 3.6f, 0.12f)

        val nWinL = modelBuilder.node()
        nWinL.translation.set(-2.2f, 0.5f, 3.51f)
        val mpWinL = modelBuilder.part("winL", GL20.GL_TRIANGLES, attr, windowMat)
        mpWinL.box(1.2f, 1.8f, 0.1f)

        val nSign = modelBuilder.node()
        nSign.translation.set(0f, 1.7f, 3.53f)
        val mpSign = modelBuilder.part("sign", GL20.GL_TRIANGLES, attr, signMat)
        mpSign.box(2.4f, 0.6f, 0.1f)

        return modelBuilder.end()
    }

    private fun buildMilitaryBunker(attr: Long, stoneMat: Material, doorMat: Material, trimMat: Material, signMat: Material): Model {
        modelBuilder.begin()

        modelBuilder.node().id = "body"
        val mpBody = modelBuilder.part("body", GL20.GL_TRIANGLES, attr, stoneMat)
        mpBody.box(9.0f, 4.0f, 6.5f)

        val nDoor = modelBuilder.node()
        nDoor.id = "door"
        nDoor.translation.set(0f, -0.4f, 3.26f)
        val mpDoor = modelBuilder.part("door", GL20.GL_TRIANGLES, attr, doorMat)
        mpDoor.box(2.5f, 3.2f, 0.12f)

        val nSign = modelBuilder.node()
        nSign.translation.set(0f, 1.6f, 3.28f)
        val mpSign = modelBuilder.part("sign", GL20.GL_TRIANGLES, attr, signMat)
        mpSign.box(2.6f, 0.6f, 0.1f)

        return modelBuilder.end()
    }

    private fun buildRuinedMallVault(attr: Long, plasterMat: Material, doorMat: Material, windowMat: Material, signMat: Material): Model {
        modelBuilder.begin()

        modelBuilder.node().id = "body"
        val mpBody = modelBuilder.part("body", GL20.GL_TRIANGLES, attr, plasterMat)
        mpBody.box(8.8f, 4.2f, 6.5f)

        val nDoor = modelBuilder.node()
        nDoor.id = "door"
        nDoor.translation.set(0f, -0.4f, 3.26f)
        val mpDoor = modelBuilder.part("door", GL20.GL_TRIANGLES, attr, doorMat)
        mpDoor.box(2.6f, 3.4f, 0.12f)

        val nWinL = modelBuilder.node()
        nWinL.translation.set(-2.4f, 0.4f, 3.26f)
        val mpWinL = modelBuilder.part("winL", GL20.GL_TRIANGLES, attr, windowMat)
        mpWinL.box(1.2f, 1.2f, 0.1f)

        val nSign = modelBuilder.node()
        nSign.translation.set(0f, 1.6f, 3.28f)
        val mpSign = modelBuilder.part("sign", GL20.GL_TRIANGLES, attr, signMat)
        mpSign.box(2.6f, 0.6f, 0.1f)

        return modelBuilder.end()
    }

    private fun buildBossCitadelGate(attr: Long, stoneMat: Material, doorMat: Material, trimMat: Material, signMat: Material): Model {
        modelBuilder.begin()

        modelBuilder.node().id = "body"
        val mpBody = modelBuilder.part("body", GL20.GL_TRIANGLES, attr, stoneMat)
        mpBody.box(10.0f, 5.5f, 7.5f)

        val nDoor = modelBuilder.node()
        nDoor.id = "door"
        nDoor.translation.set(0f, -0.6f, 3.76f)
        val mpDoor = modelBuilder.part("door", GL20.GL_TRIANGLES, attr, doorMat)
        mpDoor.box(3.0f, 4.2f, 0.12f)

        val nSign = modelBuilder.node()
        nSign.translation.set(0f, 2.0f, 3.78f)
        val mpSign = modelBuilder.part("sign", GL20.GL_TRIANGLES, attr, signMat)
        mpSign.box(3.0f, 0.8f, 0.1f)

        return modelBuilder.end()
    }

    private fun createBrickTexture(): Texture {
        val pix = Pixmap(256, 256, Pixmap.Format.RGBA8888)
        pix.setColor(Color(0.48f, 0.22f, 0.16f, 1f))
        pix.fill()

        pix.setColor(Color(0.28f, 0.28f, 0.32f, 1f))
        for (y in 0 until 256 step 16) {
            pix.fillRectangle(0, y, 256, 2)
        }
        for (y in 0 until 256 step 16) {
            val shift = if ((y / 16) % 2 == 0) 0 else 16
            for (x in shift until 256 step 32) {
                pix.fillRectangle(x, y, 2, 16)
            }
        }
        val tex = Texture(pix)
        pix.dispose()
        createdTextures.add(tex)
        return tex
    }

    private fun createWoodLogTexture(): Texture {
        val pix = Pixmap(256, 256, Pixmap.Format.RGBA8888)
        pix.setColor(Color(0.32f, 0.20f, 0.12f, 1f))
        pix.fill()

        pix.setColor(Color(0.18f, 0.10f, 0.06f, 1f))
        for (y in 0 until 256 step 12) {
            pix.fillRectangle(0, y, 256, 2)
        }
        val tex = Texture(pix)
        pix.dispose()
        createdTextures.add(tex)
        return tex
    }

    private fun createMetalPanelsTexture(): Texture {
        val pix = Pixmap(256, 256, Pixmap.Format.RGBA8888)
        pix.setColor(Color(0.30f, 0.32f, 0.36f, 1f))
        pix.fill()

        pix.setColor(Color(0.15f, 0.16f, 0.20f, 1f))
        for (x in 0 until 256 step 32) {
            pix.fillRectangle(x, 0, 2, 256)
        }
        val tex = Texture(pix)
        pix.dispose()
        createdTextures.add(tex)
        return tex
    }

    private fun createStoneWallTexture(): Texture {
        val pix = Pixmap(256, 256, Pixmap.Format.RGBA8888)
        pix.setColor(Color(0.25f, 0.25f, 0.28f, 1f))
        pix.fill()

        pix.setColor(Color(0.12f, 0.12f, 0.15f, 1f))
        for (y in 0 until 256 step 24) {
            pix.fillRectangle(0, y, 256, 3)
        }
        val tex = Texture(pix)
        pix.dispose()
        createdTextures.add(tex)
        return tex
    }

    private fun createTileRoofTexture(): Texture {
        val pix = Pixmap(256, 256, Pixmap.Format.RGBA8888)
        pix.setColor(Color(0.42f, 0.16f, 0.14f, 1f))
        pix.fill()

        pix.setColor(Color(0.20f, 0.08f, 0.06f, 1f))
        for (y in 0 until 256 step 12) {
            pix.fillRectangle(0, y, 256, 2)
        }
        val tex = Texture(pix)
        pix.dispose()
        createdTextures.add(tex)
        return tex
    }

    private fun createGlowingWindowTexture(): Texture {
        val pix = Pixmap(128, 128, Pixmap.Format.RGBA8888)
        pix.setColor(Color(1.0f, 0.85f, 0.30f, 1.0f))
        pix.fill()

        pix.setColor(Color(0.15f, 0.12f, 0.10f, 1.0f))
        pix.fillRectangle(0, 0, 128, 6)
        pix.fillRectangle(0, 122, 128, 6)
        pix.fillRectangle(0, 0, 6, 128)
        pix.fillRectangle(122, 0, 6, 128)
        pix.fillRectangle(61, 0, 6, 128)
        pix.fillRectangle(0, 61, 128, 6)

        val tex = Texture(pix)
        pix.dispose()
        createdTextures.add(tex)
        return tex
    }

    private fun createWoodenDoorTexture(): Texture {
        val pix = Pixmap(128, 256, Pixmap.Format.RGBA8888)
        pix.setColor(Color(0.35f, 0.22f, 0.12f, 1.0f))
        pix.fill()

        pix.setColor(Color(0.12f, 0.12f, 0.15f, 1.0f))
        pix.fillRectangle(0, 0, 128, 8)
        pix.fillRectangle(0, 248, 128, 8)
        pix.fillRectangle(0, 0, 8, 256)
        pix.fillRectangle(120, 0, 8, 256)

        pix.setColor(Color(0.9f, 0.8f, 0.3f, 1.0f))
        pix.fillCircle(100, 128, 6)

        val tex = Texture(pix)
        pix.dispose()
        createdTextures.add(tex)
        return tex
    }

    private fun createSteelDoorTexture(): Texture {
        val pix = Pixmap(128, 256, Pixmap.Format.RGBA8888)
        pix.setColor(Color(0.28f, 0.30f, 0.35f, 1.0f))
        pix.fill()

        pix.setColor(Color(0.12f, 0.12f, 0.15f, 1.0f))
        pix.fillRectangle(0, 0, 128, 8)
        pix.fillRectangle(0, 248, 128, 8)
        pix.fillRectangle(0, 0, 8, 256)
        pix.fillRectangle(120, 0, 8, 256)

        val tex = Texture(pix)
        pix.dispose()
        createdTextures.add(tex)
        return tex
    }

    private fun createPlasterTexture(): Texture {
        val pix = Pixmap(256, 256, Pixmap.Format.RGBA8888)
        pix.setColor(Color(0.72f, 0.75f, 0.78f, 1.0f))
        pix.fill()

        val tex = Texture(pix)
        pix.dispose()
        createdTextures.add(tex)
        return tex
    }

    private fun createDoubleGlassDoorTexture(): Texture {
        val pix = Pixmap(128, 256, Pixmap.Format.RGBA8888)
        pix.setColor(Color(0.25f, 0.35f, 0.40f, 0.85f))
        pix.fill()

        pix.setColor(Color(0.12f, 0.12f, 0.15f, 1.0f))
        pix.fillRectangle(0, 0, 128, 8)
        pix.fillRectangle(0, 248, 128, 8)
        pix.fillRectangle(0, 0, 8, 256)
        pix.fillRectangle(120, 0, 8, 256)
        pix.fillRectangle(62, 0, 4, 256)

        val tex = Texture(pix)
        pix.dispose()
        createdTextures.add(tex)
        return tex
    }

    override fun dispose() {
        for (m in modelCache.values) {
            m.dispose()
        }
        modelCache.clear()
        for (t in createdTextures) {
            t.dispose()
        }
        createdTextures.clear()
    }
}
