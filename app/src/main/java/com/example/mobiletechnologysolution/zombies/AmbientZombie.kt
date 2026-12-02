package com.example.mobiletechnologysolution.zombies

import com.badlogic.gdx.graphics.g3d.utils.AnimationController
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Vector3

/**
 * Background ("latar") zombie: scenery only. It is never part of the encounter list, so it cannot trigger
 * a question, cost HP or count toward level progress. Modes: 0 = wander in a small circle,
 * 1 = bang on something (attack loop), 2 = stand idle.
 */
class AmbientZombie(
    private val visual: ZombieVisual,
    center: Vector3,
    private val baseYawDeg: Float,
    private val mode: Int,
    seed: Long
) {
    val instance = visual.instance
    val position = Vector3(center)
    private val center = Vector3(center)
    private val controller: AnimationController? = if (visual.hasAnimations) AnimationController(instance) else null
    private val radius = 1.2f + (seed % 7) * 0.15f
    private val speed = (0.25f + (seed % 5) * 0.04f) * (if (seed % 2L == 0L) 1f else -1f)
    private var angle = (seed % 628) / 100f
    private var feetOffset = 0f
    private var yawDeg = baseYawDeg

    init {
        val b = com.badlogic.gdx.math.collision.BoundingBox()
        instance.calculateBoundingBox(b)
        feetOffset = -b.min.y * visual.scaleY
        val anim = when (mode) {
            0 -> visual.spec.walkAnim
            1 -> visual.spec.attackAnim
            else -> visual.spec.idleAnim
        }
        try {
            if (controller != null && instance.getAnimation(anim) != null) {
                controller.setAnimation(anim, -1, if (mode == 1) 0.8f else 1f, null)
                controller.update(MathUtils.random(0f, 1.5f))
            }
        } catch (_: Throwable) {}
        applyTransform()
    }

    fun update(delta: Float, animate: Boolean) {
        if (mode == 0) {
            angle += speed * delta
            val nx = center.x + MathUtils.cos(angle) * radius
            val nz = center.z + MathUtils.sin(angle) * radius
            val dx = nx - position.x
            val dz = nz - position.z
            if (dx != 0f || dz != 0f) yawDeg = Math.toDegrees(Math.atan2(dx.toDouble(), dz.toDouble())).toFloat()
            position.x = nx
            position.z = nz
        }
        if (animate) controller?.update(delta)
        applyTransform()
    }

    private fun applyTransform() {
        instance.transform.idt()
        instance.transform.translate(position.x, position.y + feetOffset, position.z)
        instance.transform.rotate(Vector3.Y, yawDeg)
        instance.transform.scl(visual.scaleX, visual.scaleY, visual.scaleZ)
    }
}
