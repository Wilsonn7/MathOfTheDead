package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.Disposable

/**
 * Procedural 3D Particle System for blood bursts, toxic gas, dissolve debris, and safe house glow.
 */
class ParticleSystem3D : Disposable {

    private class Particle(
        val instance: ModelInstance,
        val velocity: Vector3,
        var life: Float,
        var maxLife: Float,
        var scale: Float
    )

    private val particles = mutableListOf<Particle>()
    private val particleModels = mutableMapOf<Color, Model>()
    private val modelBuilder = ModelBuilder()

    private fun getParticleModel(color: Color): Model {
        return particleModels.getOrPut(color) {
            modelBuilder.createBox(
                0.12f, 0.12f, 0.12f,
                Material(ColorAttribute.createDiffuse(color)),
                (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()
            )
        }
    }

    /**
     * Spawn burst of 3D low-poly debris particles at specified position.
     */
    fun spawnBurst(x: Float, y: Float, z: Float, color: Color, count: Int = 20) {
        val model = getParticleModel(color)
        for (i in 0 until count) {
            val instance = ModelInstance(model)
            instance.transform.setToTranslation(x, y + 0.8f, z)

            val vx = (MathUtils.random() - 0.5f) * 6f
            val vy = MathUtils.random(1f, 5f)
            val vz = (MathUtils.random() - 0.5f) * 6f

            val life = MathUtils.random(0.4f, 1.2f)
            val scale = MathUtils.random(0.8f, 1.8f)

            particles.add(Particle(instance, Vector3(vx, vy, vz), life, life, scale))
        }
    }

    fun update(delta: Float) {
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.life -= delta
            if (p.life <= 0f) {
                iterator.remove()
                continue
            }

            p.velocity.y -= 9.8f * delta // Gravity
            p.instance.transform.trn(
                p.velocity.x * delta,
                p.velocity.y * delta,
                p.velocity.z * delta
            )

            // Shrink particle transform over lifespan
            p.instance.transform.scl(0.95f)
        }
    }

    fun render(modelBatch: ModelBatch) {
        for (p in particles) {
            modelBatch.render(p.instance)
        }
    }

    override fun dispose() {
        for (m in particleModels.values) {
            m.dispose()
        }
        particleModels.clear()
        particles.clear()
    }
}
