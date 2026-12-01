package com.example.mobiletechnologysolution.zombies

import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.math.collision.BoundingBox
import com.example.mobiletechnologysolution.math.MathExpression

/**
 * Encapsulates a Zombie 3D entity instance, its state machine,
 * procedural animation updates (Horizontal Sway, Walk, Lunge, Procedural 3D Death Collapse), and math question payload.
 * Root Y position is 100% locked to groundHeightAt(x, z) + feetOffset with ZERO Y oscillation during normal states.
 */
class ZombieEntity(
    val id: Int,
    val type: ZombieType,
    val instance: ModelInstance,
    val mathExpression: MathExpression,
    val spawnPosition: Vector3
) {

    enum class State {
        IDLE_SWAY,
        APPROACH_WALK,
        ENCOUNTER_FOCUS,
        LUNGE_ATTACK,
        DEATH_DISSOLVE,
        DEAD
    }

    var state: State = State.IDLE_SWAY
        private set

    val position: Vector3 = Vector3(spawnPosition)
    var yaw: Float = 180f // Facing player looking down -Z axis
    var feetOffset: Float = 0f
        private set
    var lastYWriter: String = "init"
        private set

    private var animTimer: Float = MathUtils.random(0f, 10f)
    private var lungeTimer: Float = 0f
    private var deathTimer: Float = 0f

    // Configurable Death Collapse Parameters & Ground Elevation Helper
    companion object {
        const val DEATH_ANIM_DURATION = 0.8f // 0.8 seconds collapse duration

        fun getGroundYForLevel(levelNumber: Int): Float {
            return when (levelNumber) {
                2 -> 0.10f // Hospital floor tile thickness
                3 -> 0.08f // Warehouse floor panel thickness
                5 -> 0.18f // Metro platform / track thickness
                6 -> 0.10f // Lab floor tile thickness
                8 -> 0.15f // Harbor pier deck thickness
                10 -> 0.12f // Bunker corridor floor thickness
                else -> 0.02f // Level 1, 4, 7, 9 outdoor ground / road surface
            }
        }
    }

    init {
        // Calculate exact foot offset from model bounding box at neutral pose
        val bounds = BoundingBox()
        instance.calculateBoundingBox(bounds)
        feetOffset = -bounds.min.y * type.heightScale

        updateTransformMatrix(position.x, position.y, position.z, yaw, type.widthScale, type.heightScale, type.widthScale)
        lastYWriter = "init"
    }

    private fun updateTransformMatrix(posX: Float, posY: Float, posZ: Float, rotY: Float, scaleX: Float, scaleY: Float, scaleZ: Float) {
        instance.transform.idt()
        instance.transform.translate(posX, posY + feetOffset, posZ)
        instance.transform.rotate(Vector3.Y, rotY)
        instance.transform.scl(scaleX, scaleY, scaleZ)
        lastYWriter = "updateTransformMatrix"
    }

    fun update(delta: Float, playerPos: Vector3) {
        animTimer += delta

        // Update orientation facing player (for active states)
        if (state != State.DEATH_DISSOLVE && state != State.DEAD) {
            val dx = playerPos.x - position.x
            val dz = playerPos.z - position.z
            yaw = MathUtils.atan2(-dx, -dz) * MathUtils.radiansToDegrees
        }

        when (state) {
            State.IDLE_SWAY -> {
                // Horizontal sway and torso rotation ONLY - Root Y is locked!
                val swayX = MathUtils.sin(animTimer * 2f) * 0.08f
                val swayRot = MathUtils.cos(animTimer * 1.5f) * 4f

                updateTransformMatrix(
                    position.x + swayX, position.y, position.z,
                    yaw + swayRot,
                    type.widthScale, type.heightScale, type.widthScale
                )
                lastYWriter = "State.IDLE_SWAY"
            }
            State.APPROACH_WALK -> {
                position.z += 0.8f * delta

                updateTransformMatrix(
                    position.x, position.y, position.z,
                    yaw,
                    type.widthScale, type.heightScale, type.widthScale
                )
                lastYWriter = "State.APPROACH_WALK"
            }
            State.ENCOUNTER_FOCUS -> {
                // Focus locked on player - Root Y is locked!
                updateTransformMatrix(
                    position.x, position.y, position.z,
                    yaw,
                    type.widthScale, type.heightScale, type.widthScale
                )
                lastYWriter = "State.ENCOUNTER_FOCUS"
            }
            State.LUNGE_ATTACK -> {
                // Lunge forward along Z axis - Root Y is locked!
                lungeTimer += delta * 4f
                val lungeProgress = MathUtils.sin(lungeTimer * MathUtils.PI)
                val lungeZ = position.z + (lungeProgress * 1.8f)

                updateTransformMatrix(
                    position.x, position.y, lungeZ,
                    yaw,
                    type.widthScale, type.heightScale, type.widthScale
                )
                lastYWriter = "State.LUNGE_ATTACK"

                if (lungeTimer >= 1.0f) {
                    lungeTimer = 0f
                    state = State.ENCOUNTER_FOCUS
                }
            }
            State.DEATH_DISSOLVE -> {
                // Smooth Procedural 3D Death Collapse Animation (0.8s)
                deathTimer += delta
                val progress = (deathTimer / DEATH_ANIM_DURATION).coerceIn(0f, 1f)

                val fallAngle = progress * 90f // Tilts 90 degrees backward onto ground
                val recoilZ = progress * 0.4f // Recoils slightly away from player
                val sinkY = progress * 0.45f // Sinks into the ground
                val scaleDecay = (1f - progress * 0.75f).coerceAtLeast(0.05f) // Shrinks as it dissolves

                instance.transform.idt()
                instance.transform.translate(position.x, position.y + feetOffset - sinkY, position.z - recoilZ)
                instance.transform.rotate(Vector3.Y, yaw)
                instance.transform.rotate(Vector3.X, fallAngle)
                instance.transform.rotate(Vector3.Z, progress * 20f) // Dramatic side tilt
                instance.transform.scl(type.widthScale * scaleDecay, type.heightScale * scaleDecay, type.widthScale * scaleDecay)

                lastYWriter = "State.DEATH_DISSOLVE"

                if (progress >= 1.0f) {
                    state = State.DEAD
                }
            }
            State.DEAD -> {
                instance.transform.idt()
                instance.transform.translate(0f, -999f, 0f)
                lastYWriter = "State.DEAD"
            }
        }
    }

    fun triggerEncounter() {
        if (state == State.IDLE_SWAY || state == State.APPROACH_WALK) {
            state = State.ENCOUNTER_FOCUS
        }
    }

    fun triggerLungeAttack() {
        state = State.LUNGE_ATTACK
        lungeTimer = 0f
    }

    fun triggerDeath() {
        state = State.DEATH_DISSOLVE
        deathTimer = 0f
    }

    /**
     * Returns true ONLY if the zombie is active/alive for gameplay targeting and level completion checks.
     */
    fun isAlive(): Boolean {
        return state != State.DEAD && state != State.DEATH_DISSOLVE
    }

    /**
     * Returns true if the zombie should be rendered on screen (includes active states AND dying collapse animation).
     */
    fun shouldRender(): Boolean {
        return state != State.DEAD
    }
}
