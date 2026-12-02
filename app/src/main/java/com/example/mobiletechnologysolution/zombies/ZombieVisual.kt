package com.example.mobiletechnologysolution.zombies

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g3d.ModelInstance

/**
 * What a zombie looks like on screen: the model instance plus the scale used by [ZombieEntity] and the
 * animation names to play per state. Purely visual: gameplay (type order, count, trigger radius) is unchanged.
 */
class ZombieVisual(
    val instance: ModelInstance,
    val scaleX: Float,
    val scaleY: Float,
    val scaleZ: Float,
    val hasAnimations: Boolean,
    val spec: Spec
) {
    data class Spec(
        val modelPath: String,
        val tint: Color? = null,
        val glow: Color? = null,
        val scale: Float = 1f,
        val widthMul: Float = 1f,
        val idleAnim: String = "idle",
        val walkAnim: String = "walk",
        val attackAnim: String = "attack-melee-right",
        val dieAnim: String = "die"
    )

    companion object {
        const val TARGET_HEIGHT = 1.75f
        private const val ZOMBIE = "models/graveyard/character-zombie.glb"
        private const val SKELETON = "models/graveyard/character-skeleton.glb"
        private const val KEEPER = "models/graveyard/character-keeper.glb"
        private const val VAMPIRE = "models/graveyard/character-vampire.glb"

        /** Variant table from design-review/world-review.md (Pasukan zombie). */
        fun specFor(type: ZombieType, levelNumber: Int): Spec = when (type) {
            ZombieType.WALKER -> if (levelNumber == 7) Spec(SKELETON) else Spec(ZOMBIE)
            ZombieType.RUNNER -> Spec(ZOMBIE, tint = Color.valueOf("FFB3A8FF"), scale = 0.95f, walkAnim = "sprint")
            ZombieType.BLOATER -> Spec(ZOMBIE, tint = Color.valueOf("D9E07AFF"), widthMul = 1.35f)
            ZombieType.CRAWLER -> Spec(ZOMBIE, tint = Color.valueOf("8A9C8AFF"), idleAnim = "crouch", walkAnim = "crouch")
            ZombieType.SOLDIER -> Spec(ZOMBIE, tint = Color.valueOf("9AA86AFF"), scale = 1.08f)
            ZombieType.DOCTOR -> if (levelNumber == 7) Spec(KEEPER, tint = Color.valueOf("B9D0B0FF")) else Spec(ZOMBIE, tint = Color.valueOf("E6EEF2FF"))
            ZombieType.MINER -> Spec(ZOMBIE, tint = Color.valueOf("F0B070FF"))
            ZombieType.TOXIC -> Spec(ZOMBIE, tint = Color.valueOf("5DD16AFF"), glow = Color.valueOf("0F3A16FF"))
            ZombieType.BRUTE -> Spec(ZOMBIE, tint = Color.valueOf("A8A8B4FF"), scale = 1.45f)
            ZombieType.BOSS -> Spec(VAMPIRE, tint = Color.valueOf("FF8A8AFF"), scale = 2.0f)
        }
    }
}
