package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.utils.Disposable

/**
 * Factory for Discrete Structural Enclosure Modules (~6.0m length) with 0.5m Overlap,
 * Landmarks, and Narrative Set Pieces across all 10 level space types.
 * All modules use strict base pivots (Y = 0) and exact bounding box dimensions.
 */
class ModuleMeshFactory : Disposable {

    private val modelBuilder = ModelBuilder()
    private val modelCache = mutableMapOf<String, Model>()

    fun createModuleInstance(moduleName: String): ModelInstance {
        if (moduleName.isBlank()) {
            return ModelInstance(modelBuilder.createBox(0.01f, 0.01f, 0.01f, Material(), 0))
        }
        val model = modelCache.getOrPut(moduleName) {
            buildModuleModel(moduleName)
        }
        return ModelInstance(model)
    }

    private fun buildModuleModel(moduleName: String): Model {
        val attr = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()

        return when (moduleName) {
            // --- LEVEL 1: SUBURBAN OUTBREAK MODULES ---
            "SUBURBAN_HOUSE_WALL_MODULE" -> {
                val houseWallMat = Material(ColorAttribute.createDiffuse(Color(0.82f, 0.76f, 0.68f, 1f)))
                val roofTileMat = Material(ColorAttribute.createDiffuse(Color(0.55f, 0.22f, 0.18f, 1f)))
                val windowGlowMat = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.85f, 0.4f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.85f, 0.4f, 1f)))
                val fenceMat = Material(ColorAttribute.createDiffuse(Color(0.88f, 0.88f, 0.92f, 1f)))
                val hedgeMat = Material(ColorAttribute.createDiffuse(Color(0.18f, 0.38f, 0.15f, 1f)))

                modelBuilder.begin()

                val nLHouse = modelBuilder.node()
                nLHouse.translation.set(-9.0f, 1.6f, 0f)
                val mpLHouse = modelBuilder.part("sub_lhouse", GL20.GL_TRIANGLES, attr, houseWallMat)
                mpLHouse.box(4.0f, 3.2f, 6.0f)

                val nLRoof = modelBuilder.node()
                nLRoof.translation.set(-9.0f, 4.1f, 0f)
                val mpLRoof = modelBuilder.part("sub_lroof", GL20.GL_TRIANGLES, attr, roofTileMat)
                mpLRoof.box(4.4f, 1.8f, 6.2f)

                val nLWin = modelBuilder.node()
                nLWin.translation.set(-6.95f, 1.8f, 1.2f)
                val mpLWin = modelBuilder.part("sub_lwin", GL20.GL_TRIANGLES, attr, windowGlowMat)
                mpLWin.box(0.1f, 1.0f, 1.2f)

                val nLFence = modelBuilder.node()
                nLFence.translation.set(-6.5f, 0.5f, -1.8f)
                val mpLFence = modelBuilder.part("sub_lfence", GL20.GL_TRIANGLES, attr, fenceMat)
                mpLFence.box(0.15f, 1.0f, 2.8f)

                val nRHouse = modelBuilder.node()
                nRHouse.translation.set(9.0f, 1.6f, 0f)
                val mpRHouse = modelBuilder.part("sub_rhouse", GL20.GL_TRIANGLES, attr, houseWallMat)
                mpRHouse.box(4.0f, 3.2f, 6.0f)

                val nRRoof = modelBuilder.node()
                nRRoof.translation.set(9.0f, 4.1f, 0f)
                val mpRRoof = modelBuilder.part("sub_rroof", GL20.GL_TRIANGLES, attr, roofTileMat)
                mpRRoof.box(4.4f, 1.8f, 6.2f)

                val nRHedge = modelBuilder.node()
                nRHedge.translation.set(6.5f, 0.6f, 1.2f)
                val mpRHedge = modelBuilder.part("sub_rhedge", GL20.GL_TRIANGLES, attr, hedgeMat)
                mpRHedge.box(0.8f, 1.2f, 3.2f)

                modelBuilder.end()
            }
            "SUBURBAN_WATER_TOWER" -> {
                val metalMat = Material(ColorAttribute.createDiffuse(Color(0.60f, 0.62f, 0.68f, 1f)))
                val redRoofMat = Material(ColorAttribute.createDiffuse(Color(0.85f, 0.20f, 0.15f, 1f)))

                modelBuilder.begin()
                val nLegs = modelBuilder.node()
                nLegs.translation.set(0f, 5.0f, 0f)
                val mpLegs = modelBuilder.part("wat_legs", GL20.GL_TRIANGLES, attr, metalMat)
                mpLegs.cylinder(3.0f, 10.0f, 3.0f, 6)

                val nTank = modelBuilder.node()
                nTank.translation.set(0f, 11.5f, 0f)
                val mpTank = modelBuilder.part("wat_tank", GL20.GL_TRIANGLES, attr, metalMat)
                mpTank.cylinder(4.5f, 3.0f, 4.5f, 10)

                val nCap = modelBuilder.node()
                nCap.translation.set(0f, 13.8f, 0f)
                val mpCap = modelBuilder.part("wat_cap", GL20.GL_TRIANGLES, attr, redRoofMat)
                mpCap.box(4.8f, 1.6f, 4.8f)

                modelBuilder.end()
            }

            // --- LEVEL 2: HOSPITAL CORRIDOR MODULES ---
            "HOSPITAL_WALL_MODULE" -> {
                val whiteWallMat = Material(ColorAttribute.createDiffuse(Color(0.85f, 0.88f, 0.85f, 1f)))
                val wainscotMat = Material(ColorAttribute.createDiffuse(Color(0.30f, 0.55f, 0.50f, 1f)))
                val doorMat = Material(ColorAttribute.createDiffuse(Color(0.25f, 0.35f, 0.40f, 1f)))
                val redSignMat = Material(ColorAttribute.createDiffuse(Color(0.85f, 0.15f, 0.15f, 1f)))

                modelBuilder.begin()

                val nLWall = modelBuilder.node()
                nLWall.translation.set(-3.8f, 2.0f, 0f)
                val mpLWall = modelBuilder.part("hosp_lwall", GL20.GL_TRIANGLES, attr, whiteWallMat)
                mpLWall.box(0.3f, 4.0f, 6.5f)

                val nLWain = modelBuilder.node()
                nLWain.translation.set(-3.62f, 0.6f, 0f)
                val mpLWain = modelBuilder.part("hosp_lwain", GL20.GL_TRIANGLES, attr, wainscotMat)
                mpLWain.box(0.1f, 1.2f, 6.5f)

                val nRWall = modelBuilder.node()
                nRWall.translation.set(3.8f, 2.0f, 0f)
                val mpRWall = modelBuilder.part("hosp_rwall", GL20.GL_TRIANGLES, attr, whiteWallMat)
                mpRWall.box(0.3f, 4.0f, 6.5f)

                val nRWain = modelBuilder.node()
                nRWain.translation.set(3.62f, 0.6f, 0f)
                val mpRWain = modelBuilder.part("hosp_rwain", GL20.GL_TRIANGLES, attr, wainscotMat)
                mpRWain.box(0.1f, 1.2f, 6.5f)

                val nDoorL = modelBuilder.node()
                nDoorL.translation.set(-3.6f, 1.1f, 1.2f)
                val mpDoorL = modelBuilder.part("hosp_door_l", GL20.GL_TRIANGLES, attr, doorMat)
                mpDoorL.box(0.15f, 2.2f, 1.2f)

                val nSign = modelBuilder.node()
                nSign.translation.set(-3.55f, 2.6f, 1.2f)
                val mpSign = modelBuilder.part("hosp_sign", GL20.GL_TRIANGLES, attr, redSignMat)
                mpSign.box(0.1f, 0.4f, 1.0f)

                modelBuilder.end()
            }
            "HOSPITAL_CEILING_MODULE" -> {
                val ceilingMat = Material(ColorAttribute.createDiffuse(Color(0.20f, 0.22f, 0.25f, 1f)))
                val neonLightMat = Material(ColorAttribute.createDiffuse(Color(0.8f, 1.0f, 0.9f, 1f)), ColorAttribute.createEmissive(Color(0.8f, 1.0f, 0.9f, 1f)))

                modelBuilder.begin()
                val nCeil = modelBuilder.node()
                nCeil.translation.set(0f, 4.0f, 0f)
                val mpCeil = modelBuilder.part("hosp_ceil", GL20.GL_TRIANGLES, attr, ceilingMat)
                mpCeil.box(8.0f, 0.2f, 6.5f)

                val nNeon = modelBuilder.node()
                nNeon.translation.set(0f, 3.88f, 0f)
                val mpNeon = modelBuilder.part("hosp_neon", GL20.GL_TRIANGLES, attr, neonLightMat)
                mpNeon.box(1.2f, 0.08f, 3.0f)

                modelBuilder.end()
            }
            "SURGERY_RED_DOOR" -> {
                val frameMat = Material(ColorAttribute.createDiffuse(Color(0.15f, 0.15f, 0.18f, 1f)))
                val redDoorMat = Material(ColorAttribute.createDiffuse(Color(0.9f, 0.1f, 0.15f, 1f)), ColorAttribute.createEmissive(Color(0.8f, 0.1f, 0.15f, 1f)))

                modelBuilder.begin()
                val nFrame = modelBuilder.node()
                nFrame.translation.set(0f, 2.2f, 0f)
                val mpFrame = modelBuilder.part("surg_frame", GL20.GL_TRIANGLES, attr, frameMat)
                mpFrame.box(6.0f, 4.4f, 0.4f)

                val nDoor = modelBuilder.node()
                nDoor.translation.set(0f, 1.8f, 0.1f)
                val mpDoor = modelBuilder.part("surg_door", GL20.GL_TRIANGLES, attr, redDoorMat)
                mpDoor.box(3.6f, 3.4f, 0.2f)

                modelBuilder.end()
            }

            // --- LEVEL 3: ABANDONED WAREHOUSE MODULES ---
            "WAREHOUSE_WALL_MODULE" -> {
                val steelWallMat = Material(ColorAttribute.createDiffuse(Color(0.28f, 0.30f, 0.35f, 1f)))
                val rackMat = Material(ColorAttribute.createDiffuse(Color(0.80f, 0.50f, 0.10f, 1f)))
                val crateMat = Material(ColorAttribute.createDiffuse(Color(0.45f, 0.32f, 0.18f, 1f)))

                modelBuilder.begin()

                val nLWall = modelBuilder.node()
                nLWall.translation.set(-4.2f, 2.5f, 0f)
                val mpLWall = modelBuilder.part("ware_lwall", GL20.GL_TRIANGLES, attr, steelWallMat)
                mpLWall.box(0.3f, 5.0f, 6.5f)

                val nLRack = modelBuilder.node()
                nLRack.translation.set(-3.8f, 2.0f, 0f)
                val mpLRack = modelBuilder.part("ware_lrack", GL20.GL_TRIANGLES, attr, rackMat)
                mpLRack.box(0.6f, 4.0f, 6.0f)

                val nLCrate = modelBuilder.node()
                nLCrate.translation.set(-3.6f, 1.2f, 1.0f)
                val mpLCrate = modelBuilder.part("ware_lcrate", GL20.GL_TRIANGLES, attr, crateMat)
                mpLCrate.box(1.2f, 1.2f, 1.2f)

                val nRWall = modelBuilder.node()
                nRWall.translation.set(4.2f, 2.5f, 0f)
                val mpRWall = modelBuilder.part("ware_rwall", GL20.GL_TRIANGLES, attr, steelWallMat)
                mpRWall.box(0.3f, 5.0f, 6.5f)

                val nRRack = modelBuilder.node()
                nRRack.translation.set(3.8f, 2.0f, 0f)
                val mpRRack = modelBuilder.part("ware_rrack", GL20.GL_TRIANGLES, attr, rackMat)
                mpRRack.box(0.6f, 4.0f, 6.0f)

                modelBuilder.end()
            }
            "WAREHOUSE_CEILING_MODULE" -> {
                val trussMat = Material(ColorAttribute.createDiffuse(Color(0.22f, 0.22f, 0.25f, 1f)))
                val lampGlowMat = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.85f, 0.2f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.85f, 0.2f, 1f)))

                modelBuilder.begin()
                val nTruss = modelBuilder.node()
                nTruss.translation.set(0f, 5.0f, 0f)
                val mpTruss = modelBuilder.part("ware_truss", GL20.GL_TRIANGLES, attr, trussMat)
                mpTruss.box(8.8f, 0.4f, 6.5f)

                val nLamp = modelBuilder.node()
                nLamp.translation.set(0f, 4.6f, 0f)
                val mpLamp = modelBuilder.part("ware_lamp", GL20.GL_TRIANGLES, attr, lampGlowMat)
                mpLamp.cylinder(1.0f, 0.4f, 1.0f, 8)

                modelBuilder.end()
            }
            "GANTRY_CRANE" -> {
                val craneYellowMat = Material(ColorAttribute.createDiffuse(Color(0.92f, 0.70f, 0.10f, 1f)))

                modelBuilder.begin()
                val nBeam = modelBuilder.node()
                nBeam.translation.set(0f, 6.5f, 0f)
                val mpBeam = modelBuilder.part("crane_beam", GL20.GL_TRIANGLES, attr, craneYellowMat)
                mpBeam.box(10.0f, 1.0f, 2.2f)

                val nHook = modelBuilder.node()
                nHook.translation.set(0f, 4.2f, 0f)
                val mpHook = modelBuilder.part("crane_hook", GL20.GL_TRIANGLES, attr, craneYellowMat)
                mpHook.box(0.8f, 2.8f, 0.8f)

                modelBuilder.end()
            }

            // --- LEVEL 4: FOGGY WOODS MODULES ---
            "DENSE_TREE_WALL_MODULE" -> {
                val trunkMat = Material(ColorAttribute.createDiffuse(Color(0.22f, 0.14f, 0.08f, 1f)))
                val leavesMat = Material(ColorAttribute.createDiffuse(Color(0.06f, 0.25f, 0.12f, 1f)))
                val rockMat = Material(ColorAttribute.createDiffuse(Color(0.28f, 0.30f, 0.28f, 1f)))

                modelBuilder.begin()

                val nLTrunk1 = modelBuilder.node()
                nLTrunk1.translation.set(-4.2f, 2.5f, -1.5f)
                val mpLTrunk1 = modelBuilder.part("tree_lt1", GL20.GL_TRIANGLES, attr, trunkMat)
                mpLTrunk1.cylinder(0.7f, 6.0f, 0.7f, 6)

                val nLLeaves1 = modelBuilder.node()
                nLLeaves1.translation.set(-4.2f, 5.0f, -1.5f)
                val mpLLeaves1 = modelBuilder.part("tree_ll1", GL20.GL_TRIANGLES, attr, leavesMat)
                mpLLeaves1.box(3.5f, 4.0f, 3.5f)

                val nLTrunk2 = modelBuilder.node()
                nLTrunk2.translation.set(-6.0f, 3.0f, 1.5f)
                val mpLTrunk2 = modelBuilder.part("tree_lt2", GL20.GL_TRIANGLES, attr, trunkMat)
                mpLTrunk2.cylinder(0.9f, 7.0f, 0.9f, 6)

                val nLLeaves2 = modelBuilder.node()
                nLLeaves2.translation.set(-6.0f, 6.0f, 1.5f)
                val mpLLeaves2 = modelBuilder.part("tree_ll2", GL20.GL_TRIANGLES, attr, leavesMat)
                mpLLeaves2.box(4.2f, 4.2f, 4.2f)

                val nRTrunk1 = modelBuilder.node()
                nRTrunk1.translation.set(4.2f, 2.5f, 1.0f)
                val mpRTrunk1 = modelBuilder.part("tree_rt1", GL20.GL_TRIANGLES, attr, trunkMat)
                mpRTrunk1.cylinder(0.7f, 6.0f, 0.7f, 6)

                val nRLeaves1 = modelBuilder.node()
                nRLeaves1.translation.set(4.2f, 5.0f, 1.0f)
                val mpRLeaves1 = modelBuilder.part("tree_rl1", GL20.GL_TRIANGLES, attr, leavesMat)
                mpRLeaves1.box(3.5f, 4.0f, 3.5f)

                val nRTrunk2 = modelBuilder.node()
                nRTrunk2.translation.set(6.2f, 3.0f, -2.0f)
                val mpRTrunk2 = modelBuilder.part("tree_rt2", GL20.GL_TRIANGLES, attr, trunkMat)
                mpRTrunk2.cylinder(0.8f, 7.0f, 0.8f, 6)

                val nRLeaves2 = modelBuilder.node()
                nRLeaves2.translation.set(6.2f, 6.0f, -2.0f)
                val mpRLeaves2 = modelBuilder.part("tree_rl2", GL20.GL_TRIANGLES, attr, leavesMat)
                mpRLeaves2.box(4.5f, 4.5f, 4.5f)

                val nRock = modelBuilder.node()
                nRock.translation.set(-3.8f, 0.4f, 2.0f)
                val mpRock = modelBuilder.part("tree_rock", GL20.GL_TRIANGLES, attr, rockMat)
                mpRock.box(1.8f, 0.8f, 1.8f)

                modelBuilder.end()
            }
            "WOODEN_WATCHTOWER" -> {
                val woodMat = Material(ColorAttribute.createDiffuse(Color(0.28f, 0.18f, 0.10f, 1f)))
                val lightMat = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.95f, 0.6f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.95f, 0.6f, 1f)))

                modelBuilder.begin()
                val nLegs = modelBuilder.node()
                nLegs.translation.set(0f, 5.0f, 0f)
                val mpLegs = modelBuilder.part("tower_legs", GL20.GL_TRIANGLES, attr, woodMat)
                mpLegs.box(3.2f, 10.0f, 3.2f)

                val nCabin = modelBuilder.node()
                nCabin.translation.set(0f, 10.5f, 0f)
                val mpCabin = modelBuilder.part("tower_cabin", GL20.GL_TRIANGLES, attr, woodMat)
                mpCabin.box(4.0f, 2.4f, 4.0f)

                val nSpot = modelBuilder.node()
                nSpot.translation.set(0f, 11.8f, 1.8f)
                val mpSpot = modelBuilder.part("tower_spot", GL20.GL_TRIANGLES, attr, lightMat)
                mpSpot.cylinder(1.2f, 0.6f, 1.2f, 8)

                modelBuilder.end()
            }

            // --- LEVEL 5: METRO STATION MODULES ---
            "METRO_PLATFORM_MODULE" -> {
                val concMat = Material(ColorAttribute.createDiffuse(Color(0.65f, 0.68f, 0.72f, 1f)))
                val yellowLineMat = Material(ColorAttribute.createDiffuse(Color(0.95f, 0.80f, 0.12f, 1f)))
                val pillarMat = Material(ColorAttribute.createDiffuse(Color(0.35f, 0.38f, 0.42f, 1f)))

                modelBuilder.begin()

                val nPlat = modelBuilder.node()
                nPlat.translation.set(0f, 0.05f, 0f)
                val mpPlat = modelBuilder.part("metro_plat", GL20.GL_TRIANGLES, attr, concMat)
                mpPlat.box(7.5f, 0.1f, 6.5f)

                val nLine = modelBuilder.node()
                nLine.translation.set(-2.2f, 0.11f, 0f)
                val mpLine = modelBuilder.part("metro_line", GL20.GL_TRIANGLES, attr, yellowLineMat)
                mpLine.box(0.2f, 0.02f, 6.5f)

                val nPill = modelBuilder.node()
                nPill.translation.set(3.2f, 1.8f, 0f)
                val mpPill = modelBuilder.part("metro_pill", GL20.GL_TRIANGLES, attr, pillarMat)
                mpPill.cylinder(0.6f, 3.6f, 0.6f, 8)

                modelBuilder.end()
            }
            "METRO_CANOPY_MODULE" -> {
                val canopyMat = Material(ColorAttribute.createDiffuse(Color(0.20f, 0.22f, 0.25f, 1f)))
                val lampGlowMat = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.85f, 0.3f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.85f, 0.3f, 1f)))

                modelBuilder.begin()

                val nRoof = modelBuilder.node()
                nRoof.translation.set(0f, 3.8f, 0f)
                val mpRoof = modelBuilder.part("metro_roof", GL20.GL_TRIANGLES, attr, canopyMat)
                mpRoof.box(7.5f, 0.2f, 6.5f)

                val nLamp = modelBuilder.node()
                nLamp.translation.set(0f, 3.65f, 0f)
                val mpLamp = modelBuilder.part("metro_lamp", GL20.GL_TRIANGLES, attr, lampGlowMat)
                mpLamp.box(1.0f, 0.1f, 2.8f)

                modelBuilder.end()
            }
            "METRO_SIGNAL_TOWER" -> {
                val towerMat = Material(ColorAttribute.createDiffuse(Color(0.25f, 0.28f, 0.32f, 1f)))
                val greenLightMat = Material(ColorAttribute.createDiffuse(Color(0.2f, 0.9f, 0.3f, 1f)), ColorAttribute.createEmissive(Color(0.2f, 0.9f, 0.3f, 1f)))

                modelBuilder.begin()

                val nTower = modelBuilder.node()
                nTower.translation.set(0f, 4.5f, 0f)
                val mpTower = modelBuilder.part("sig_tower", GL20.GL_TRIANGLES, attr, towerMat)
                mpTower.cylinder(0.8f, 9.0f, 0.8f, 6)

                val nSign = modelBuilder.node()
                nSign.translation.set(0f, 8.2f, 0f)
                val mpSign = modelBuilder.part("sig_light", GL20.GL_TRIANGLES, attr, greenLightMat)
                mpSign.box(1.8f, 1.2f, 0.4f)

                modelBuilder.end()
            }

            // --- LEVEL 6: SECRET UNDERGROUND LAB MODULES ---
            "LAB_WALL_MODULE" -> {
                val labWallMat = Material(ColorAttribute.createDiffuse(Color(0.85f, 0.88f, 0.90f, 1f)))
                val glassWindowMat = Material(ColorAttribute.createDiffuse(Color(0.1f, 0.8f, 0.7f, 0.8f)))
                val pipeMat = Material(ColorAttribute.createDiffuse(Color(0.35f, 0.40f, 0.45f, 1f)))

                modelBuilder.begin()

                val nLWall = modelBuilder.node()
                nLWall.translation.set(-3.8f, 2.0f, 0f)
                val mpLWall = modelBuilder.part("lab_lwall", GL20.GL_TRIANGLES, attr, labWallMat)
                mpLWall.box(0.3f, 4.0f, 6.5f)

                val nLWin = modelBuilder.node()
                nLWin.translation.set(-3.62f, 2.2f, 0f)
                val mpLWin = modelBuilder.part("lab_lwin", GL20.GL_TRIANGLES, attr, glassWindowMat)
                mpLWin.box(0.1f, 1.4f, 3.2f)

                val nRWall = modelBuilder.node()
                nRWall.translation.set(3.8f, 2.0f, 0f)
                val mpRWall = modelBuilder.part("lab_rwall", GL20.GL_TRIANGLES, attr, labWallMat)
                mpRWall.box(0.3f, 4.0f, 6.5f)

                val nPipe = modelBuilder.node()
                nPipe.translation.set(3.62f, 3.2f, 0f)
                val mpPipe = modelBuilder.part("lab_rpipe", GL20.GL_TRIANGLES, attr, pipeMat)
                mpPipe.cylinder(0.2f, 6.5f, 0.2f, 6)

                modelBuilder.end()
            }
            "LAB_CEILING_MODULE" -> {
                val ceilMat = Material(ColorAttribute.createDiffuse(Color(0.18f, 0.22f, 0.25f, 1f)))
                val cyanStripMat = Material(ColorAttribute.createDiffuse(Color(0.0f, 1.0f, 0.9f, 1f)), ColorAttribute.createEmissive(Color(0.0f, 1.0f, 0.9f, 1f)))

                modelBuilder.begin()

                val nCeil = modelBuilder.node()
                nCeil.translation.set(0f, 4.0f, 0f)
                val mpCeil = modelBuilder.part("lab_ceil", GL20.GL_TRIANGLES, attr, ceilMat)
                mpCeil.box(8.0f, 0.2f, 6.5f)

                val nStrip = modelBuilder.node()
                nStrip.translation.set(0f, 3.88f, 0f)
                val mpStrip = modelBuilder.part("lab_strip", GL20.GL_TRIANGLES, attr, cyanStripMat)
                mpStrip.box(0.8f, 0.08f, 5.0f)

                modelBuilder.end()
            }
            "GIANT_BIO_REACTOR" -> {
                val steelMat = Material(ColorAttribute.createDiffuse(Color(0.25f, 0.28f, 0.32f, 1f)))
                val bioGlowMat = Material(ColorAttribute.createDiffuse(Color(0.0f, 1.0f, 0.5f, 1f)), ColorAttribute.createEmissive(Color(0.0f, 1.0f, 0.5f, 1f)))

                modelBuilder.begin()

                val nBase = modelBuilder.node()
                nBase.translation.set(0f, 1.0f, 0f)
                val mpBase = modelBuilder.part("reactor_base", GL20.GL_TRIANGLES, attr, steelMat)
                mpBase.cylinder(5.0f, 2.0f, 5.0f, 10)

                val nCore = modelBuilder.node()
                nCore.translation.set(0f, 5.0f, 0f)
                val mpCore = modelBuilder.part("reactor_core", GL20.GL_TRIANGLES, attr, bioGlowMat)
                mpCore.cylinder(4.2f, 6.0f, 4.2f, 10)

                modelBuilder.end()
            }

            // --- LEVEL 7: ANCIENT CATACOMBS MODULES ---
            "CATACOMB_WALL_MODULE" -> {
                val stoneMat = Material(ColorAttribute.createDiffuse(Color(0.25f, 0.22f, 0.28f, 1f)))
                val ironMat = Material(ColorAttribute.createDiffuse(Color(0.18f, 0.15f, 0.20f, 1f)))

                modelBuilder.begin()

                val nLFence = modelBuilder.node()
                nLFence.translation.set(-6.2f, 1.2f, 0f)
                val mpLFence = modelBuilder.part("cat_lfence", GL20.GL_TRIANGLES, attr, ironMat)
                mpLFence.box(0.2f, 2.4f, 6.5f)

                val nRFence = modelBuilder.node()
                nRFence.translation.set(6.2f, 1.2f, 0f)
                val mpRFence = modelBuilder.part("cat_rfence", GL20.GL_TRIANGLES, attr, ironMat)
                mpRFence.box(0.2f, 2.4f, 6.5f)

                val nTomb = modelBuilder.node()
                nTomb.translation.set(-6.8f, 0.8f, 1.2f)
                val mpTomb = modelBuilder.part("cat_tomb", GL20.GL_TRIANGLES, attr, stoneMat)
                mpTomb.box(1.2f, 1.6f, 0.4f)

                modelBuilder.end()
            }
            "CATACOMB_BELL_TOWER" -> {
                val stoneMat = Material(ColorAttribute.createDiffuse(Color(0.22f, 0.18f, 0.25f, 1f)))
                val glassGlowMat = Material(ColorAttribute.createDiffuse(Color(0.9f, 0.7f, 0.2f, 1f)), ColorAttribute.createEmissive(Color(0.9f, 0.7f, 0.2f, 1f)))

                modelBuilder.begin()

                val nTower = modelBuilder.node()
                nTower.translation.set(0f, 8.0f, 0f)
                val mpTower = modelBuilder.part("cat_tower", GL20.GL_TRIANGLES, attr, stoneMat)
                mpTower.box(4.5f, 16.0f, 4.5f)

                val nWin = modelBuilder.node()
                nWin.translation.set(0f, 12.0f, 2.3f)
                val mpWin = modelBuilder.part("cat_win", GL20.GL_TRIANGLES, attr, glassGlowMat)
                mpWin.box(1.8f, 3.2f, 0.1f)

                modelBuilder.end()
            }

            // --- LEVEL 8: HARBOR OUTPOST MODULES ---
            "HARBOR_CONTAINER_MODULE" -> {
                val woodDeckMat = Material(ColorAttribute.createDiffuse(Color(0.35f, 0.25f, 0.18f, 1f)))
                val containerMat = Material(ColorAttribute.createDiffuse(Color(0.18f, 0.32f, 0.52f, 1f)))

                modelBuilder.begin()

                val nDeck = modelBuilder.node()
                nDeck.translation.set(0f, 0.05f, 0f)
                val mpDeck = modelBuilder.part("harb_deck", GL20.GL_TRIANGLES, attr, woodDeckMat)
                mpDeck.box(7.5f, 0.1f, 6.5f)

                val nCont = modelBuilder.node()
                nCont.translation.set(5.2f, 1.5f, 0f)
                val mpCont = modelBuilder.part("harb_cont", GL20.GL_TRIANGLES, attr, containerMat)
                mpCont.box(2.8f, 2.8f, 6.0f)

                modelBuilder.end()
            }
            "HARBOR_LIGHTHOUSE" -> {
                val whiteStoneMat = Material(ColorAttribute.createDiffuse(Color(0.85f, 0.85f, 0.90f, 1f)))
                val lightBeamMat = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.95f, 0.7f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.95f, 0.7f, 1f)))

                modelBuilder.begin()

                val nHouse = modelBuilder.node()
                nHouse.translation.set(0f, 9.0f, 0f)
                val mpHouse = modelBuilder.part("light_house", GL20.GL_TRIANGLES, attr, whiteStoneMat)
                mpHouse.cylinder(4.0f, 18.0f, 4.0f, 10)

                val nBeam = modelBuilder.node()
                nBeam.translation.set(0f, 17.0f, 2.1f)
                val mpBeam = modelBuilder.part("light_beam", GL20.GL_TRIANGLES, attr, lightBeamMat)
                mpBeam.box(1.8f, 1.8f, 0.2f)

                modelBuilder.end()
            }

            // --- LEVEL 9: RUINED CITY MALL MODULES ---
            "RUINED_BUILDING_MODULE" -> {
                val concreteMat = Material(ColorAttribute.createDiffuse(Color(0.35f, 0.32f, 0.35f, 1f)))
                val darkWinMat = Material(ColorAttribute.createDiffuse(Color(0.1f, 0.1f, 0.12f, 1f)))

                modelBuilder.begin()

                val nLBldg = modelBuilder.node()
                nLBldg.translation.set(-7.5f, 8.0f, 0f)
                val mpLBldg = modelBuilder.part("ruin_lbldg", GL20.GL_TRIANGLES, attr, concreteMat)
                mpLBldg.box(5.0f, 16.0f, 6.5f)

                val nLWin = modelBuilder.node()
                nLWin.translation.set(-5.0f, 8.0f, 0f)
                val mpLWin = modelBuilder.part("ruin_lwin", GL20.GL_TRIANGLES, attr, darkWinMat)
                mpLWin.box(0.1f, 12.0f, 5.0f)

                val nRBldg = modelBuilder.node()
                nRBldg.translation.set(7.5f, 8.0f, 0f)
                val mpRBldg = modelBuilder.part("ruin_rbldg", GL20.GL_TRIANGLES, attr, concreteMat)
                mpRBldg.box(5.0f, 16.0f, 6.5f)

                modelBuilder.end()
            }
            "BURNING_SKYSCRAPER" -> {
                val bldgMat = Material(ColorAttribute.createDiffuse(Color(0.25f, 0.22f, 0.25f, 1f)))
                val fireGlowMat = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.35f, 0.1f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.35f, 0.1f, 1f)))

                modelBuilder.begin()

                val nSky = modelBuilder.node()
                nSky.translation.set(0f, 12.0f, 0f)
                val mpSky = modelBuilder.part("burn_sky", GL20.GL_TRIANGLES, attr, bldgMat)
                mpSky.box(6.0f, 24.0f, 6.0f)

                val nFire = modelBuilder.node()
                nFire.translation.set(0f, 18.0f, 0f)
                val mpFire = modelBuilder.part("burn_fire", GL20.GL_TRIANGLES, attr, fireGlowMat)
                mpFire.box(6.2f, 6.0f, 6.2f)

                modelBuilder.end()
            }

            // --- LEVEL 10: THE BOSS CITADEL MODULES ---
            "CITADEL_WALL_MODULE" -> {
                val citadelStoneMat = Material(ColorAttribute.createDiffuse(Color(0.18f, 0.12f, 0.15f, 1f)))
                val crimsonGlowMat = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.0f, 0.0f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.0f, 0.0f, 1f)))

                modelBuilder.begin()

                val nLWall = modelBuilder.node()
                nLWall.translation.set(-4.2f, 2.8f, 0f)
                val mpLWall = modelBuilder.part("cit_lwall", GL20.GL_TRIANGLES, attr, citadelStoneMat)
                mpLWall.box(0.4f, 5.6f, 6.5f)

                val nLGlow = modelBuilder.node()
                nLGlow.translation.set(-3.98f, 2.8f, 0f)
                val mpLGlow = modelBuilder.part("cit_lglow", GL20.GL_TRIANGLES, attr, crimsonGlowMat)
                mpLGlow.box(0.08f, 0.4f, 6.0f)

                val nRWall = modelBuilder.node()
                nRWall.translation.set(4.2f, 2.8f, 0f)
                val mpRWall = modelBuilder.part("cit_rwall", GL20.GL_TRIANGLES, attr, citadelStoneMat)
                mpRWall.box(0.4f, 5.6f, 6.5f)

                modelBuilder.end()
            }
            "CITADEL_CEILING_MODULE" -> {
                val ceilMat = Material(ColorAttribute.createDiffuse(Color(0.12f, 0.08f, 0.10f, 1f)))
                val alarmLightMat = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.1f, 0.1f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.1f, 0.1f, 1f)))

                modelBuilder.begin()

                val nCeil = modelBuilder.node()
                nCeil.translation.set(0f, 5.6f, 0f)
                val mpCeil = modelBuilder.part("cit_ceil", GL20.GL_TRIANGLES, attr, ceilMat)
                mpCeil.box(8.8f, 0.3f, 6.5f)

                val nLight = modelBuilder.node()
                nLight.translation.set(0f, 5.4f, 0f)
                val mpLight = modelBuilder.part("cit_alarm", GL20.GL_TRIANGLES, attr, alarmLightMat)
                mpLight.cylinder(0.8f, 0.3f, 0.8f, 8)

                modelBuilder.end()
            }
            "GIANT_CITADEL_GATE" -> {
                val gateMat = Material(ColorAttribute.createDiffuse(Color(0.15f, 0.10f, 0.12f, 1f)))
                val orangeGateGlow = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.45f, 0.0f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.45f, 0.0f, 1f)))

                modelBuilder.begin()

                val nFrame = modelBuilder.node()
                nFrame.translation.set(0f, 5.0f, 0f)
                val mpFrame = modelBuilder.part("gate_frame", GL20.GL_TRIANGLES, attr, gateMat)
                mpFrame.box(8.0f, 10.0f, 0.6f)

                val nGate = modelBuilder.node()
                nGate.translation.set(0f, 4.5f, 0.1f)
                val mpGate = modelBuilder.part("gate_glow", GL20.GL_TRIANGLES, attr, orangeGateGlow)
                mpGate.box(5.5f, 8.5f, 0.2f)

                modelBuilder.end()
            }

            // --- NARRATIVE SET PIECES ---
            "CRATE_BARRICADE_SCENE" -> {
                val crateMat = Material(ColorAttribute.createDiffuse(Color(0.45f, 0.32f, 0.18f, 1f)))
                modelBuilder.begin()
                val nC1 = modelBuilder.node()
                nC1.translation.set(-3.8f, 0.75f, -0.6f)
                val mpC1 = modelBuilder.part("barr_c1", GL20.GL_TRIANGLES, attr, crateMat)
                mpC1.box(1.5f, 1.5f, 1.5f)
                modelBuilder.end()
            }
            "FORKLIFT_CRASH_SCENE" -> {
                val forkMat = Material(ColorAttribute.createDiffuse(Color(0.92f, 0.70f, 0.10f, 1f)))
                modelBuilder.begin()
                val nF = modelBuilder.node()
                nF.translation.set(-4.0f, 0.8f, 0f)
                val mpF = modelBuilder.part("crash_fork", GL20.GL_TRIANGLES, attr, forkMat)
                mpF.box(1.8f, 1.6f, 2.8f)
                modelBuilder.end()
            }
            "BREAKROOM_CORNER_SCENE" -> {
                val tableMat = Material(ColorAttribute.createDiffuse(Color(0.35f, 0.25f, 0.15f, 1f)))
                modelBuilder.begin()
                val nT = modelBuilder.node()
                nT.translation.set(-3.8f, 0.5f, 0f)
                val mpT = modelBuilder.part("brk_table", GL20.GL_TRIANGLES, attr, tableMat)
                mpT.box(1.6f, 0.8f, 1.2f)
                modelBuilder.end()
            }
            "DERAILED_METRO_SCENE" -> {
                val trainMat = Material(ColorAttribute.createDiffuse(Color(0.85f, 0.85f, 0.90f, 1f)))
                modelBuilder.begin()
                val nTr = modelBuilder.node()
                nTr.translation.set(-4.2f, 1.4f, 0f)
                val mpTr = modelBuilder.part("derailed_train", GL20.GL_TRIANGLES, attr, trainMat)
                mpTr.box(2.8f, 2.8f, 6.0f)
                modelBuilder.end()
            }
            "LUGGAGE_PILE_SCENE" -> {
                val bagMat = Material(ColorAttribute.createDiffuse(Color(0.65f, 0.15f, 0.15f, 1f)))
                modelBuilder.begin()
                val nB = modelBuilder.node()
                nB.translation.set(-3.8f, 0.4f, 0f)
                val mpB = modelBuilder.part("lugg_pile", GL20.GL_TRIANGLES, attr, bagMat)
                mpB.box(1.4f, 0.8f, 1.4f)
                modelBuilder.end()
            }
            "TICKET_BOOTH_SCENE" -> {
                val boothMat = Material(ColorAttribute.createDiffuse(Color(0.35f, 0.38f, 0.42f, 1f)))
                modelBuilder.begin()
                val nBo = modelBuilder.node()
                nBo.translation.set(-3.8f, 1.2f, 0f)
                val mpBo = modelBuilder.part("tkt_booth", GL20.GL_TRIANGLES, attr, boothMat)
                mpBo.box(1.6f, 2.4f, 1.6f)
                modelBuilder.end()
            }
            "SHATTERED_VAT_SPILL_SCENE" -> {
                val greenSpillMat = Material(ColorAttribute.createDiffuse(Color(0.0f, 1.0f, 0.4f, 1f)), ColorAttribute.createEmissive(Color(0.0f, 1.0f, 0.4f, 1f)))
                modelBuilder.begin()
                val nSp = modelBuilder.node()
                nSp.translation.set(-3.8f, 0.02f, 0f)
                val mpSp = modelBuilder.part("vat_spill", GL20.GL_TRIANGLES, attr, greenSpillMat)
                mpSp.box(2.2f, 0.04f, 2.2f)
                modelBuilder.end()
            }
            "QUARANTINE_CELL_SCENE" -> {
                val glassCellMat = Material(ColorAttribute.createDiffuse(Color(0.1f, 0.8f, 0.8f, 0.8f)))
                modelBuilder.begin()
                val nQ = modelBuilder.node()
                nQ.translation.set(-3.8f, 1.5f, 0f)
                val mpQ = modelBuilder.part("quar_cell", GL20.GL_TRIANGLES, attr, glassCellMat)
                mpQ.box(1.8f, 3.0f, 1.8f)
                modelBuilder.end()
            }
            "OPERATING_TABLE_SCENE" -> {
                val tableMat = Material(ColorAttribute.createDiffuse(Color(0.75f, 0.78f, 0.82f, 1f)))
                modelBuilder.begin()
                val nO = modelBuilder.node()
                nO.translation.set(-3.8f, 0.5f, 0f)
                val mpO = modelBuilder.part("op_table", GL20.GL_TRIANGLES, attr, tableMat)
                mpO.box(1.2f, 0.9f, 2.2f)
                modelBuilder.end()
            }
            "CANDLE_RITUAL_CIRCLE_SCENE" -> {
                val candleMat = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.7f, 0.2f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.7f, 0.2f, 1f)))
                modelBuilder.begin()
                val nCan = modelBuilder.node()
                nCan.translation.set(-4.2f, 0.4f, 0f)
                val mpCan = modelBuilder.part("rit_candle", GL20.GL_TRIANGLES, attr, candleMat)
                mpCan.cylinder(1.2f, 0.8f, 1.2f, 8)
                modelBuilder.end()
            }
            "OPEN_GRAVE_SITE_SCENE" -> {
                val dirtMat = Material(ColorAttribute.createDiffuse(Color(0.25f, 0.18f, 0.12f, 1f)))
                modelBuilder.begin()
                val nGrave = modelBuilder.node()
                nGrave.translation.set(-4.2f, -0.2f, 0f)
                val mpGrave = modelBuilder.part("open_grave", GL20.GL_TRIANGLES, attr, dirtMat)
                mpGrave.box(1.8f, 0.6f, 2.6f)
                modelBuilder.end()
            }
            "CRACKED_STATUE_SCENE" -> {
                val stoneMat = Material(ColorAttribute.createDiffuse(Color(0.35f, 0.35f, 0.38f, 1f)))
                modelBuilder.begin()
                val nStat = modelBuilder.node()
                nStat.translation.set(-4.2f, 1.2f, 0f)
                val mpStat = modelBuilder.part("crack_statue", GL20.GL_TRIANGLES, attr, stoneMat)
                mpStat.box(1.2f, 2.4f, 1.2f)
                modelBuilder.end()
            }
            "STRANDED_SHIP_SCENE" -> {
                val hullMat = Material(ColorAttribute.createDiffuse(Color(0.20f, 0.22f, 0.25f, 1f)))
                modelBuilder.begin()
                val nShip = modelBuilder.node()
                nShip.translation.set(-6.5f, 2.0f, 0f)
                val mpShip = modelBuilder.part("strand_ship", GL20.GL_TRIANGLES, attr, hullMat)
                mpShip.box(4.0f, 4.0f, 8.0f)
                modelBuilder.end()
            }
            "OPEN_CONTAINER_SCENE" -> {
                val contMat = Material(ColorAttribute.createDiffuse(Color(0.80f, 0.15f, 0.15f, 1f)))
                modelBuilder.begin()
                val nC = modelBuilder.node()
                nC.translation.set(-5.2f, 1.4f, 0f)
                val mpC = modelBuilder.part("open_cont", GL20.GL_TRIANGLES, attr, contMat)
                mpC.box(2.8f, 2.8f, 6.0f)
                modelBuilder.end()
            }
            "OVERTURNED_BOAT_SCENE" -> {
                val boatMat = Material(ColorAttribute.createDiffuse(Color(0.45f, 0.25f, 0.15f, 1f)))
                modelBuilder.begin()
                val nB = modelBuilder.node()
                nB.translation.set(-4.5f, 0.8f, 0f)
                val mpB = modelBuilder.part("over_boat", GL20.GL_TRIANGLES, attr, boatMat)
                mpB.box(1.8f, 1.2f, 3.8f)
                modelBuilder.end()
            }
            "CRASHED_TANK_BARRICADE_SCENE" -> {
                val tankMat = Material(ColorAttribute.createDiffuse(Color(0.28f, 0.32f, 0.25f, 1f)))
                modelBuilder.begin()
                val nT = modelBuilder.node()
                nT.translation.set(-4.5f, 1.5f, 0f)
                val mpT = modelBuilder.part("tank_barr", GL20.GL_TRIANGLES, attr, tankMat)
                mpT.box(3.2f, 2.8f, 5.5f)
                modelBuilder.end()
            }
            "CRASHED_HELICOPTER_SCENE" -> {
                val heliMat = Material(ColorAttribute.createDiffuse(Color(0.18f, 0.20f, 0.22f, 1f)))
                modelBuilder.begin()
                val nH = modelBuilder.node()
                nH.translation.set(-5.0f, 1.2f, 0f)
                val mpH = modelBuilder.part("cras_heli", GL20.GL_TRIANGLES, attr, heliMat)
                mpH.box(3.5f, 2.4f, 6.5f)
                modelBuilder.end()
            }
            "OVERTURNED_BUS_SCENE" -> {
                val busMat = Material(ColorAttribute.createDiffuse(Color(0.85f, 0.70f, 0.15f, 1f)))
                modelBuilder.begin()
                val nBus = modelBuilder.node()
                nBus.translation.set(-4.8f, 1.4f, 0f)
                val mpBus = modelBuilder.part("over_bus", GL20.GL_TRIANGLES, attr, busMat)
                mpBus.box(2.8f, 2.8f, 7.5f)
                modelBuilder.end()
            }
            "CITADEL_THRONE_ALTAR_SCENE" -> {
                val throneMat = Material(ColorAttribute.createDiffuse(Color(0.80f, 0.12f, 0.15f, 1f)))
                modelBuilder.begin()
                val nTh = modelBuilder.node()
                nTh.translation.set(-4.2f, 1.4f, 0f)
                val mpTh = modelBuilder.part("cit_throne", GL20.GL_TRIANGLES, attr, throneMat)
                mpTh.box(2.2f, 2.8f, 2.2f)
                modelBuilder.end()
            }
            "DESTROYED_CONTROL_ROOM_SCENE" -> {
                val ctrlMat = Material(ColorAttribute.createDiffuse(Color(0.25f, 0.28f, 0.32f, 1f)))
                modelBuilder.begin()
                val nCtrl = modelBuilder.node()
                nCtrl.translation.set(-4.2f, 1.2f, 0f)
                val mpCtrl = modelBuilder.part("dest_ctrl", GL20.GL_TRIANGLES, attr, ctrlMat)
                mpCtrl.box(2.4f, 2.4f, 2.4f)
                modelBuilder.end()
            }
            "SHATTERED_CONTAINMENT_TANK_SCENE" -> {
                val tankMat = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.1f, 0.1f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.1f, 0.1f, 1f)))
                modelBuilder.begin()
                val nSh = modelBuilder.node()
                nSh.translation.set(-4.2f, 1.5f, 0f)
                val mpSh = modelBuilder.part("shat_tank", GL20.GL_TRIANGLES, attr, tankMat)
                mpSh.cylinder(2.0f, 3.0f, 2.0f, 8)
                modelBuilder.end()
            }
            "CAR_COLLISION_SCENE" -> {
                val car1Mat = Material(ColorAttribute.createDiffuse(Color(0.40f, 0.15f, 0.15f, 1f)))
                modelBuilder.begin()
                val nC = modelBuilder.node()
                nC.translation.set(-4.2f, 0.6f, 0f)
                val mpC = modelBuilder.part("col_car", GL20.GL_TRIANGLES, attr, car1Mat)
                mpC.box(2.2f, 1.1f, 4.2f)
                modelBuilder.end()
            }
            "POLICE_BARRICADE_SCENE" -> {
                val barMat = Material(ColorAttribute.createDiffuse(Color(0.85f, 0.85f, 0.90f, 1f)))
                modelBuilder.begin()
                val nP = modelBuilder.node()
                nP.translation.set(-4.2f, 0.6f, 0f)
                val mpP = modelBuilder.part("pol_bar", GL20.GL_TRIANGLES, attr, barMat)
                mpP.box(2.8f, 1.2f, 0.3f)
                modelBuilder.end()
            }
            "PARK_LUGGAGE_SCENE" -> {
                val bagMat = Material(ColorAttribute.createDiffuse(Color(0.65f, 0.15f, 0.15f, 1f)))
                modelBuilder.begin()
                val nL = modelBuilder.node()
                nL.translation.set(-3.8f, 0.3f, 0f)
                val mpL = modelBuilder.part("park_bag", GL20.GL_TRIANGLES, attr, bagMat)
                mpL.box(0.8f, 0.6f, 0.8f)
                modelBuilder.end()
            }
            "TRIAGE_STRETCHERS" -> {
                val clothMat = Material(ColorAttribute.createDiffuse(Color(0.8f, 0.8f, 0.85f, 1f)))
                modelBuilder.begin()
                val nS = modelBuilder.node()
                nS.translation.set(-4.2f, 0.4f, 0f)
                val mpS = modelBuilder.part("triage_bed", GL20.GL_TRIANGLES, attr, clothMat)
                mpS.box(1.2f, 0.8f, 2.2f)
                modelBuilder.end()
            }
            "ABANDONED_CAMPSITE" -> {
                val tentMat = Material(ColorAttribute.createDiffuse(Color(0.20f, 0.45f, 0.30f, 1f)))
                modelBuilder.begin()
                val nA = modelBuilder.node()
                nA.translation.set(-4.5f, 1.0f, 0f)
                val mpA = modelBuilder.part("camp_tent", GL20.GL_TRIANGLES, attr, tentMat)
                mpA.box(2.8f, 2.2f, 3.2f)
                modelBuilder.end()
            }

            else -> {
                // Invisible dummy box (0.01m) - No grey box placeholder!
                modelBuilder.begin()
                val nDummy = modelBuilder.node()
                val mpDummy = modelBuilder.part("dummy", GL20.GL_TRIANGLES, attr, Material())
                mpDummy.box(0.01f, 0.01f, 0.01f)
                modelBuilder.end()
            }
        }
    }

    override fun dispose() {
        for (m in modelCache.values) {
            m.dispose()
        }
        modelCache.clear()
    }
}
