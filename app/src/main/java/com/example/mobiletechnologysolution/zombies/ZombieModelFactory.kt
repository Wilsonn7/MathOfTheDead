package com.example.mobiletechnologysolution.zombies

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

/**
 * Procedural Low-Poly Horror Zombie Mesh & Texture Generator.
 * Builds unique 3D anatomical models (Hunched Torso, Tilted Head with Glowing Eyes, Outstretched Arms,
 * Bloated Bellies, Armor, Headlamps, Crowns) with procedural Pixmap skin/cloth textures.
 * Supports headless JVM unit testing fallback.
 */
class ZombieModelFactory : Disposable {

    private val modelBuilder = ModelBuilder()
    private val cachedModels = mutableMapOf<ZombieType, Model>()
    private val generatedTextures = mutableListOf<Texture>()

    fun getModel(type: ZombieType): Model {
        return cachedModels.getOrPut(type) {
            buildZombieModel(type)
        }
    }

    /**
     * Animated GLB zombie (models/graveyard/character-*.glb, Kenney CC0) with the variant's tint, emissive and
     * scale. Falls back to the procedural box zombie when the GLB cannot be loaded (e.g. headless tests).
     */
    fun createVisual(type: ZombieType, levelNumber: Int): ZombieVisual {
        val spec = ZombieVisual.specFor(type, levelNumber)
        val model = try { com.example.mobiletechnologysolution.graphics.ModelLoaderSafe.loadModel(spec.modelPath) } catch (_: Throwable) { null }
        if (model == null || Gdx.graphics == null) {
            return ZombieVisual(createInstance(type), type.widthScale, type.heightScale, type.widthScale, hasAnimations = false, spec = spec)
        }
        val instance = ModelInstance(model)
        // Normalise the character to TARGET_HEIGHT metres on its root node (the root is not animated)
        val bounds = com.badlogic.gdx.math.collision.BoundingBox()
        model.calculateBoundingBox(bounds)
        val h = bounds.height.coerceAtLeast(0.01f)
        val base = ZombieVisual.TARGET_HEIGHT / h
        if (instance.nodes.size > 0) {
            instance.nodes[0].scale.set(base, base, base)
            instance.calculateTransforms()
        }
        // Per-instance material tint / glow (ModelInstance owns copies of the materials)
        for (mat in instance.materials) {
            // Brighten the texture itself (diffuse > 1) so zombies stay readable at night without losing
            // their colours, plus a faint self-light. They used to render almost black.
            val d = mat.get(ColorAttribute.Diffuse) as? ColorAttribute
            val c = Color(d?.color ?: Color.WHITE)
            spec.tint?.let { c.mul(it) }
            c.mul(1.4f, 1.4f, 1.4f, 1f)
            mat.set(ColorAttribute.createDiffuse(c))
            // Hue-matched self-light (skin colour of the model, tinted per variant) keeps them on-palette
            val skin = when {
                spec.modelPath.contains("skeleton") -> Color(0.30f, 0.28f, 0.22f, 1f)
                spec.modelPath.contains("vampire") -> Color(0.30f, 0.16f, 0.16f, 1f)
                spec.modelPath.contains("keeper") -> Color(0.24f, 0.24f, 0.20f, 1f)
                else -> Color(0.17f, 0.26f, 0.17f, 1f)
            }
            spec.tint?.let { skin.mul(it) }
            mat.set(ColorAttribute.createEmissive(spec.glow?.let { Color(it).add(skin) } ?: skin))
        }
        return ZombieVisual(instance, spec.scale * spec.widthMul, spec.scale, spec.scale * spec.widthMul, hasAnimations = instance.animations.size > 0, spec = spec)
    }

    fun createInstance(type: ZombieType): ModelInstance {
        val instance = ModelInstance(getModel(type))
        instance.transform.setToScaling(type.widthScale, type.heightScale, type.widthScale)
        return instance
    }

    private fun createProceduralTexture(baseColor: Color, detailColor: Color): Texture? {
        if (Gdx.graphics == null) return null // Headless JVM unit test fallback

        return try {
            val width = 64
            val height = 64
            val pixmap = Pixmap(width, height, Pixmap.Format.RGBA8888)
            pixmap.setColor(baseColor)
            pixmap.fill()

            // Draw vein/stain noise pattern
            pixmap.setColor(detailColor)
            val rand = java.util.Random(baseColor.hashCode().toLong())
            for (i in 0..40) {
                val rx = rand.nextInt(width)
                val ry = rand.nextInt(height)
                val rw = rand.nextInt(8) + 2
                val rh = rand.nextInt(8) + 2
                pixmap.fillRectangle(rx, ry, rw, rh)
            }

            val texture = Texture(pixmap)
            pixmap.dispose()
            generatedTextures.add(texture)
            texture
        } catch (_: Throwable) {
            null
        }
    }

    private fun buildZombieModel(type: ZombieType): Model {
        modelBuilder.begin()

        val skinTex = createProceduralTexture(type.skinColor, Color(0.1f, 0.2f, 0.1f, 0.5f))
        val clothTex = createProceduralTexture(type.clothColor, Color(0.05f, 0.05f, 0.05f, 0.6f))

        val skinMat = if (skinTex != null) Material(TextureAttribute.createDiffuse(skinTex), ColorAttribute.createDiffuse(type.skinColor)) else Material(ColorAttribute.createDiffuse(type.skinColor))
        val clothMat = if (clothTex != null) Material(TextureAttribute.createDiffuse(clothTex), ColorAttribute.createDiffuse(type.clothColor)) else Material(ColorAttribute.createDiffuse(type.clothColor))
        val eyeMat = Material(ColorAttribute.createDiffuse(Color.RED), ColorAttribute.createEmissive(Color.RED))

        val attr = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal or VertexAttributes.Usage.TextureCoordinates).toLong()

        // 1. Hunched Torso
        val torsoWidth = 0.8f * type.widthScale
        val torsoHeight = 1.0f * type.heightScale
        val torsoDepth = 0.5f * type.widthScale

        val torsoPart = modelBuilder.node()
        torsoPart.id = "torso"
        val torsoMesh = modelBuilder.part("torsoBox", GL20.GL_TRIANGLES, attr, clothMat)
        torsoMesh.box(0f, 1.2f, -0.15f, torsoWidth, torsoHeight, torsoDepth)

        // Bloater: Swollen belly sphere
        if (type == ZombieType.BLOATER) {
            val bellyMat = Material(ColorAttribute.createDiffuse(type.accessoryColor ?: Color.YELLOW))
            val bellyPart = modelBuilder.node()
            bellyPart.id = "belly"
            val bellyMesh = modelBuilder.part("bellySphere", GL20.GL_TRIANGLES, attr, bellyMat)
            bellyMesh.sphere(1.1f, 1.0f, 1.1f, 10, 10)
        }

        // 2. Asymmetrical Tilted Head
        val headPart = modelBuilder.node()
        headPart.id = "head"
        val headMesh = modelBuilder.part("headBox", GL20.GL_TRIANGLES, attr, skinMat)
        headMesh.box(0.05f, 1.2f + (torsoHeight / 2f) + 0.28f, -0.2f, 0.52f, 0.52f, 0.52f)

        // Glowing Pupils / Eye Sockets
        val eyePart = modelBuilder.node()
        eyePart.id = "eyes"
        val eyeMesh = modelBuilder.part("eyeBox", GL20.GL_TRIANGLES, attr, eyeMat)
        eyeMesh.box(-0.12f, 1.2f + (torsoHeight / 2f) + 0.32f, -0.47f, 0.12f, 0.12f, 0.08f)
        eyeMesh.box(0.18f, 1.2f + (torsoHeight / 2f) + 0.32f, -0.47f, 0.12f, 0.12f, 0.08f)

        // 3. Outstretched Left Arm
        val leftArmPart = modelBuilder.node()
        leftArmPart.id = "arm_left"
        val armMeshLeft = modelBuilder.part("armLeftBox", GL20.GL_TRIANGLES, attr, skinMat)
        armMeshLeft.box(-torsoWidth / 2f - 0.18f, 1.25f, -0.3f, 0.22f, 0.75f, 0.22f)

        // 4. Outstretched Right Arm
        val rightArmPart = modelBuilder.node()
        rightArmPart.id = "arm_right"
        val armMeshRight = modelBuilder.part("armRightBox", GL20.GL_TRIANGLES, attr, skinMat)
        armMeshRight.box(torsoWidth / 2f + 0.18f, 1.25f, -0.3f, 0.22f, 0.75f, 0.22f)

        // 5. Dragging Legs (Crawler has no lower legs)
        if (type != ZombieType.CRAWLER) {
            val leftLegPart = modelBuilder.node()
            leftLegPart.id = "leg_left"
            val legMeshLeft = modelBuilder.part("legLeftBox", GL20.GL_TRIANGLES, attr, clothMat)
            legMeshLeft.box(-0.20f, 0.4f, 0f, 0.26f, 0.8f, 0.26f)

            val rightLegPart = modelBuilder.node()
            rightLegPart.id = "leg_right"
            val legMeshRight = modelBuilder.part("legRightBox", GL20.GL_TRIANGLES, attr, clothMat)
            legMeshRight.box(0.20f, 0.38f, 0.1f, 0.26f, 0.76f, 0.26f)
        }

        // 6. Custom Archetype Accessories (Hats, Helmets, Headlamps, Crowns)
        if (type.accessoryColor != null) {
            val accMat = Material(ColorAttribute.createDiffuse(type.accessoryColor))
            val accPart = modelBuilder.node()
            accPart.id = "accessory"

            when (type) {
                ZombieType.SOLDIER -> {
                    val accMesh = modelBuilder.part("helmet", GL20.GL_TRIANGLES, attr, accMat)
                    accMesh.box(0f, 1.2f + (torsoHeight / 2f) + 0.58f, -0.2f, 0.62f, 0.18f, 0.62f)
                }
                ZombieType.MINER -> {
                    val accMesh = modelBuilder.part("hardhat", GL20.GL_TRIANGLES, attr, accMat)
                    accMesh.box(0f, 1.2f + (torsoHeight / 2f) + 0.58f, -0.2f, 0.62f, 0.18f, 0.62f)

                    val lampMat = Material(ColorAttribute.createDiffuse(Color.YELLOW), ColorAttribute.createEmissive(Color.YELLOW))
                    val lampMesh = modelBuilder.part("headlamp", GL20.GL_TRIANGLES, attr, lampMat)
                    lampMesh.box(0f, 1.2f + (torsoHeight / 2f) + 0.55f, -0.52f, 0.18f, 0.18f, 0.18f)
                }
                ZombieType.BOSS -> {
                    val crownMesh = modelBuilder.part("crown", GL20.GL_TRIANGLES, attr, accMat)
                    crownMesh.cone(0.9f, 0.6f, 0.9f, 6)
                }
                else -> {
                    val defaultAccMesh = modelBuilder.part("acc", GL20.GL_TRIANGLES, attr, accMat)
                    defaultAccMesh.box(0f, 1.2f + (torsoHeight / 2f) + 0.58f, -0.2f, 0.58f, 0.12f, 0.58f)
                }
            }
        }

        return modelBuilder.end()
    }

    override fun dispose() {
        for (m in cachedModels.values) {
            m.dispose()
        }
        cachedModels.clear()
        for (t in generatedTextures) {
            t.dispose()
        }
        generatedTextures.clear()
    }
}
