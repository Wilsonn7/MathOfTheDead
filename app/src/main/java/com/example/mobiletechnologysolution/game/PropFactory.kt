package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.Gdx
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
 * Procedural 3D Low-Poly Prop Factory.
 * Builds discrete low-poly 3D models for ambulances, forklifts, shipping containers,
 * stretchers, wheelchairs, bio-vats, tombstones, train cars, trees, barrels, crates,
 * poles, fences, sandbag barriers, escalators, altars, and braziers.
 */
class PropFactory : Disposable {

    private val modelBuilder = ModelBuilder()
    private val modelCache = mutableMapOf<String, Model>()

    fun createPropInstance(propType: String): ModelInstance {
        val model = modelCache.getOrPut(propType) {
            buildPropModel(propType)
        }
        return ModelInstance(model)
    }

    private fun buildPropModel(propType: String): Model {
        try {
            val glbFile = Gdx.files.internal("models/${propType.lowercase()}.glb")
            if (glbFile.exists()) {
                Gdx.app.log("PropFactory", "Found external model file: ${glbFile.path()}")
            }
        } catch (_: Throwable) {
        }

        val attr = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()

        return when (propType) {
            "AMBULANCE" -> {
                val whiteMat = Material(ColorAttribute.createDiffuse(Color(0.9f, 0.9f, 0.92f, 1f)))
                val redCrossMat = Material(ColorAttribute.createDiffuse(Color(0.85f, 0.15f, 0.15f, 1f)))
                val windowMat = Material(ColorAttribute.createDiffuse(Color(0.12f, 0.15f, 0.22f, 1f)))

                modelBuilder.begin()
                val nBody = modelBuilder.node()
                val mpBody = modelBuilder.part("amb_body", GL20.GL_TRIANGLES, attr, whiteMat)
                mpBody.box(2.6f, 2.2f, 5.0f)

                val nCross = modelBuilder.node()
                nCross.translation.set(-1.32f, 0.2f, 0f)
                val mpCross = modelBuilder.part("amb_cross", GL20.GL_TRIANGLES, attr, redCrossMat)
                mpCross.box(0.1f, 0.8f, 0.8f)

                val nWin = modelBuilder.node()
                nWin.translation.set(0f, 0.6f, 2.01f)
                val mpWin = modelBuilder.part("amb_win", GL20.GL_TRIANGLES, attr, windowMat)
                mpWin.box(2.2f, 0.8f, 0.1f)

                modelBuilder.end()
            }
            "FORKLIFT" -> {
                val yellowMat = Material(ColorAttribute.createDiffuse(Color(0.92f, 0.75f, 0.12f, 1f)))
                val darkMat = Material(ColorAttribute.createDiffuse(Color(0.18f, 0.18f, 0.22f, 1f)))

                modelBuilder.begin()
                val nBody = modelBuilder.node()
                val mpBody = modelBuilder.part("fork_body", GL20.GL_TRIANGLES, attr, yellowMat)
                mpBody.box(1.8f, 1.4f, 2.8f)

                val nCage = modelBuilder.node()
                nCage.translation.set(0f, 1.2f, -0.2f)
                val mpCage = modelBuilder.part("fork_cage", GL20.GL_TRIANGLES, attr, darkMat)
                mpCage.box(1.6f, 1.2f, 1.6f)

                val nFork = modelBuilder.node()
                nFork.translation.set(0f, -0.4f, 1.8f)
                val mpFork = modelBuilder.part("fork_lifts", GL20.GL_TRIANGLES, attr, darkMat)
                mpFork.box(1.2f, 0.12f, 1.2f)

                modelBuilder.end()
            }
            "CONTAINER" -> {
                val blueMat = Material(ColorAttribute.createDiffuse(Color(0.18f, 0.32f, 0.52f, 1f)))
                modelBuilder.begin()
                val node = modelBuilder.node()
                val mp = modelBuilder.part("container", GL20.GL_TRIANGLES, attr, blueMat)
                mp.box(2.8f, 2.8f, 6.5f)
                modelBuilder.end()
            }
            "STRETCHER" -> {
                val frameMat = Material(ColorAttribute.createDiffuse(Color(0.75f, 0.78f, 0.82f, 1f)))
                val padMat = Material(ColorAttribute.createDiffuse(Color(0.20f, 0.45f, 0.65f, 1f)))

                modelBuilder.begin()
                val nFrame = modelBuilder.node()
                val mpFrame = modelBuilder.part("stretcher_frame", GL20.GL_TRIANGLES, attr, frameMat)
                mpFrame.box(1.0f, 0.8f, 2.4f)

                val nPad = modelBuilder.node()
                nPad.translation.set(0f, 0.5f, 0f)
                val mpPad = modelBuilder.part("stretcher_pad", GL20.GL_TRIANGLES, attr, padMat)
                mpPad.box(0.9f, 0.2f, 2.2f)

                modelBuilder.end()
            }
            "WHEELCHAIR" -> {
                val steelMat = Material(ColorAttribute.createDiffuse(Color(0.70f, 0.72f, 0.75f, 1f)))
                val seatMat = Material(ColorAttribute.createDiffuse(Color(0.15f, 0.15f, 0.18f, 1f)))

                modelBuilder.begin()
                val nSeat = modelBuilder.node()
                val mpSeat = modelBuilder.part("chair_seat", GL20.GL_TRIANGLES, attr, seatMat)
                mpSeat.box(0.9f, 0.8f, 0.9f)

                val nFrame = modelBuilder.node()
                nFrame.translation.set(0f, -0.4f, 0f)
                val mpFrame = modelBuilder.part("chair_wheels", GL20.GL_TRIANGLES, attr, steelMat)
                mpFrame.cylinder(1.1f, 0.4f, 1.1f, 8)

                modelBuilder.end()
            }
            "BIO_VAT" -> {
                val steelMat = Material(ColorAttribute.createDiffuse(Color(0.35f, 0.38f, 0.42f, 1f)))
                val greenMat = Material(ColorAttribute.createDiffuse(Color(0.2f, 0.9f, 0.3f, 1f)), ColorAttribute.createEmissive(Color(0.2f, 0.9f, 0.3f, 1f)))

                modelBuilder.begin()
                val nVat = modelBuilder.node()
                val mpVat = modelBuilder.part("vat_fluid", GL20.GL_TRIANGLES, attr, greenMat)
                mpVat.cylinder(1.4f, 2.8f, 1.4f, 10)

                val nCap = modelBuilder.node()
                nCap.translation.set(0f, 1.5f, 0f)
                val mpCap = modelBuilder.part("vat_cap", GL20.GL_TRIANGLES, attr, steelMat)
                mpCap.cylinder(1.6f, 0.4f, 1.6f, 10)

                modelBuilder.end()
            }
            "TOMBSTONE" -> {
                val stoneMat = Material(ColorAttribute.createDiffuse(Color(0.32f, 0.32f, 0.35f, 1f)))
                modelBuilder.begin()
                val node = modelBuilder.node()
                val mp = modelBuilder.part("tombstone", GL20.GL_TRIANGLES, attr, stoneMat)
                mp.box(0.8f, 1.4f, 0.3f)
                modelBuilder.end()
            }
            "TRAIN_CAR" -> {
                val bodyMat = Material(ColorAttribute.createDiffuse(Color(0.85f, 0.85f, 0.90f, 1f)))
                val doorMat = Material(ColorAttribute.createDiffuse(Color(0.80f, 0.15f, 0.15f, 1f)))
                val windowMat = Material(ColorAttribute.createDiffuse(Color(0.12f, 0.15f, 0.22f, 1f)))

                modelBuilder.begin()
                val nodeBody = modelBuilder.node()
                val mpBody = modelBuilder.part("train_body", GL20.GL_TRIANGLES, attr, bodyMat)
                mpBody.box(2.8f, 3.2f, 10.0f)

                val nodeDoors = modelBuilder.node()
                nodeDoors.translation.set(-1.42f, -0.2f, 0f)
                val mpDoors = modelBuilder.part("train_doors", GL20.GL_TRIANGLES, attr, doorMat)
                mpDoors.box(0.1f, 2.2f, 2.4f)

                val nodeWin = modelBuilder.node()
                nodeWin.translation.set(-1.42f, 0.6f, 0f)
                val mpWin = modelBuilder.part("train_win", GL20.GL_TRIANGLES, attr, windowMat)
                mpWin.box(0.1f, 1.2f, 7.0f)

                modelBuilder.end()
            }
            "YELLOW_FRONT_TRAIN" -> {
                val bodyMat = Material(ColorAttribute.createDiffuse(Color(0.85f, 0.85f, 0.90f, 1f)))
                val frontMat = Material(ColorAttribute.createDiffuse(Color(0.95f, 0.80f, 0.15f, 1f)))
                val windowMat = Material(ColorAttribute.createDiffuse(Color(0.12f, 0.15f, 0.22f, 1f)))

                modelBuilder.begin()
                val nodeBody = modelBuilder.node()
                val mpBody = modelBuilder.part("train_body", GL20.GL_TRIANGLES, attr, bodyMat)
                mpBody.box(2.8f, 3.2f, 9.0f)

                val nodeFront = modelBuilder.node()
                nodeFront.translation.set(0f, 0.2f, 4.8f)
                val mpFront = modelBuilder.part("train_front", GL20.GL_TRIANGLES, attr, frontMat)
                mpFront.box(2.8f, 2.8f, 1.6f)

                val nodeWin = modelBuilder.node()
                nodeWin.translation.set(0f, 0.8f, 5.5f)
                val mpWin = modelBuilder.part("front_win", GL20.GL_TRIANGLES, attr, windowMat)
                mpWin.box(2.2f, 1.0f, 0.1f)

                modelBuilder.end()
            }
            "TREE_ROUND" -> {
                val trunkMat = Material(ColorAttribute.createDiffuse(Color(0.28f, 0.18f, 0.10f, 1f)))
                val leavesMat = Material(ColorAttribute.createDiffuse(Color(0.12f, 0.38f, 0.15f, 1f)))

                modelBuilder.begin()
                val partTrunk = modelBuilder.node()
                partTrunk.id = "trunk"
                val mpTrunk = modelBuilder.part("trunk_mesh", GL20.GL_TRIANGLES, attr, trunkMat)
                mpTrunk.cylinder(0.6f, 5.0f, 0.6f, 6)

                val partLeaves = modelBuilder.node()
                partLeaves.id = "leaves"
                partLeaves.translation.set(0f, 4.0f, 0f)
                val mpLeaves = modelBuilder.part("leaves_mesh", GL20.GL_TRIANGLES, attr, leavesMat)
                mpLeaves.sphere(3.5f, 3.5f, 3.5f, 8, 8)
                modelBuilder.end()
            }
            "TREE_PINE" -> {
                val trunkMat = Material(ColorAttribute.createDiffuse(Color(0.25f, 0.15f, 0.08f, 1f)))
                val pineMat = Material(ColorAttribute.createDiffuse(Color(0.08f, 0.30f, 0.18f, 1f)))

                modelBuilder.begin()
                val nodeTrunk = modelBuilder.node()
                val mpTrunk = modelBuilder.part("trunk", GL20.GL_TRIANGLES, attr, trunkMat)
                mpTrunk.cylinder(0.5f, 6.0f, 0.5f, 6)

                val nodePine = modelBuilder.node()
                nodePine.translation.set(0f, 3.0f, 0f)
                val mpPine = modelBuilder.part("pine", GL20.GL_TRIANGLES, attr, pineMat)
                mpPine.cone(4.0f, 5.0f, 4.0f, 6)
                modelBuilder.end()
            }
            "TREE_DEAD" -> {
                val deadMat = Material(ColorAttribute.createDiffuse(Color(0.20f, 0.16f, 0.12f, 1f)))
                modelBuilder.begin()
                val nodeTrunk = modelBuilder.node()
                val mp = modelBuilder.part("dead_tree", GL20.GL_TRIANGLES, attr, deadMat)
                mp.cylinder(0.7f, 5.5f, 0.5f, 6)
                modelBuilder.end()
            }
            "BUSH" -> {
                val bushMat = Material(ColorAttribute.createDiffuse(Color(0.15f, 0.35f, 0.12f, 1f)))
                modelBuilder.begin()
                val node = modelBuilder.node()
                val mp = modelBuilder.part("bush", GL20.GL_TRIANGLES, attr, bushMat)
                mp.sphere(2.2f, 1.8f, 2.2f, 6, 6)
                modelBuilder.end()
            }
            "ROCK" -> {
                val rockMat = Material(ColorAttribute.createDiffuse(Color(0.35f, 0.35f, 0.38f, 1f)))
                modelBuilder.begin()
                val node = modelBuilder.node()
                val mp = modelBuilder.part("rock", GL20.GL_TRIANGLES, attr, rockMat)
                mp.box(2.2f, 1.4f, 2.0f)
                modelBuilder.end()
            }
            "CAR" -> {
                val carBodyMat = Material(ColorAttribute.createDiffuse(Color(0.40f, 0.15f, 0.15f, 1f)))
                val cabinMat = Material(ColorAttribute.createDiffuse(Color(0.15f, 0.15f, 0.20f, 1f)))

                modelBuilder.begin()
                val nodeBody = modelBuilder.node()
                val mpBody = modelBuilder.part("body", GL20.GL_TRIANGLES, attr, carBodyMat)
                mpBody.box(2.4f, 1.0f, 4.5f)

                val nodeCabin = modelBuilder.node()
                nodeCabin.translation.set(0f, 0.9f, -0.2f)
                val mpCabin = modelBuilder.part("cabin", GL20.GL_TRIANGLES, attr, cabinMat)
                mpCabin.box(2.2f, 0.9f, 2.2f)
                modelBuilder.end()
            }
            "BARREL" -> {
                val barrelMat = Material(ColorAttribute.createDiffuse(Color(0.2f, 0.2f, 0.25f, 1f)))
                modelBuilder.begin()
                val node = modelBuilder.node()
                val mp = modelBuilder.part("barrel", GL20.GL_TRIANGLES, attr, barrelMat)
                mp.cylinder(1.2f, 1.8f, 1.2f, 8)
                modelBuilder.end()
            }
            "CRATE" -> {
                val crateMat = Material(ColorAttribute.createDiffuse(Color(0.45f, 0.32f, 0.18f, 1f)))
                modelBuilder.begin()
                val node = modelBuilder.node()
                val mp = modelBuilder.part("crate", GL20.GL_TRIANGLES, attr, crateMat)
                mp.box(1.5f, 1.5f, 1.5f)
                modelBuilder.end()
            }
            "POLE" -> {
                val poleMat = Material(ColorAttribute.createDiffuse(Color(0.30f, 0.22f, 0.14f, 1f)))
                modelBuilder.begin()
                val node = modelBuilder.node()
                val mp = modelBuilder.part("pole", GL20.GL_TRIANGLES, attr, poleMat)
                mp.cylinder(0.4f, 8.0f, 0.4f, 6)
                modelBuilder.end()
            }
            "FENCE" -> {
                val fenceMat = Material(ColorAttribute.createDiffuse(Color(0.35f, 0.25f, 0.15f, 1f)))
                modelBuilder.begin()
                val node = modelBuilder.node()
                val mp = modelBuilder.part("fence", GL20.GL_TRIANGLES, attr, fenceMat)
                mp.box(3.5f, 1.2f, 0.2f)
                modelBuilder.end()
            }
            "SANDBAG" -> {
                val sandMat = Material(ColorAttribute.createDiffuse(Color(0.65f, 0.58f, 0.42f, 1f)))
                modelBuilder.begin()
                val node = modelBuilder.node()
                val mp = modelBuilder.part("sandbag", GL20.GL_TRIANGLES, attr, sandMat)
                mp.box(2.8f, 1.0f, 1.2f)
                modelBuilder.end()
            }
            "ESCALATOR" -> {
                val steelMat = Material(ColorAttribute.createDiffuse(Color(0.45f, 0.48f, 0.52f, 1f)))
                val glassMat = Material(ColorAttribute.createDiffuse(Color(0.20f, 0.50f, 0.70f, 0.8f)))

                modelBuilder.begin()
                val nBase = modelBuilder.node()
                val mpBase = modelBuilder.part("esc_base", GL20.GL_TRIANGLES, attr, steelMat)
                mpBase.box(1.8f, 2.8f, 6.0f)

                val nGlass = modelBuilder.node()
                nGlass.translation.set(0f, 1.6f, 0f)
                val mpGlass = modelBuilder.part("esc_glass", GL20.GL_TRIANGLES, attr, glassMat)
                mpGlass.box(1.7f, 1.0f, 5.8f)

                modelBuilder.end()
            }
            "ALTAR_THRONE" -> {
                val darkStoneMat = Material(ColorAttribute.createDiffuse(Color(0.18f, 0.15f, 0.20f, 1f)))
                val redMat = Material(ColorAttribute.createDiffuse(Color(0.80f, 0.12f, 0.15f, 1f)))

                modelBuilder.begin()
                val nBase = modelBuilder.node()
                val mpBase = modelBuilder.part("altar_base", GL20.GL_TRIANGLES, attr, darkStoneMat)
                mpBase.box(3.2f, 1.2f, 3.2f)

                val nSeat = modelBuilder.node()
                nSeat.translation.set(0f, 1.4f, -0.4f)
                val mpSeat = modelBuilder.part("altar_seat", GL20.GL_TRIANGLES, attr, redMat)
                mpSeat.box(2.0f, 1.8f, 1.8f)

                modelBuilder.end()
            }
            "TORCH_BRAZIER" -> {
                val ironMat = Material(ColorAttribute.createDiffuse(Color(0.22f, 0.20f, 0.25f, 1f)))
                val flameMat = Material(ColorAttribute.createDiffuse(Color(1.0f, 0.45f, 0.1f, 1f)), ColorAttribute.createEmissive(Color(1.0f, 0.45f, 0.1f, 1f)))

                modelBuilder.begin()
                val nStand = modelBuilder.node()
                val mpStand = modelBuilder.part("brazier_stand", GL20.GL_TRIANGLES, attr, ironMat)
                mpStand.cylinder(0.8f, 2.2f, 0.8f, 8)

                val nFlame = modelBuilder.node()
                nFlame.translation.set(0f, 1.4f, 0f)
                val mpFlame = modelBuilder.part("brazier_flame", GL20.GL_TRIANGLES, attr, flameMat)
                mpFlame.sphere(1.0f, 1.2f, 1.0f, 6, 6)

                modelBuilder.end()
            }
            else -> {
                val defaultMat = Material(ColorAttribute.createDiffuse(Color.GRAY))
                modelBuilder.createBox(1.5f, 1.5f, 1.5f, defaultMat, attr)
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
