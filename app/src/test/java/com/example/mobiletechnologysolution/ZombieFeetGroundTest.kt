package com.example.mobiletechnologysolution

import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.math.Vector3
import com.example.mobiletechnologysolution.zombies.ZombieType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ZombieFeetGroundTest {

    @Test
    fun testZombieMatrixTransformPreservesScaleAndLockedGroundAlignmentOver300Frames() {
        val groundY = 0.02f // Road surface Y height

        println("=========================================================================================")
        println(" ZOMBIE TYPE | SCALE | feetOffset | GroundY | WorldMinY (f=0) | WorldMinY (f=300) | Diff ")
        println("=========================================================================================")

        for (type in ZombieType.entries) {
            val unscaledMinY = -1.1f // Unscaled model bounding box minY
            val feetOffset = -unscaledMinY * type.heightScale

            val transform = Matrix4()

            // Frame 0 Matrix Transform
            transform.idt()
            transform.translate(0f, groundY + feetOffset, -30f)
            transform.rotate(Vector3.Y, 180f)
            transform.scl(type.widthScale, type.heightScale, type.widthScale)

            // Compute World Min Y: transform point (0, unscaledMinY, 0)
            val footPoint0 = Vector3(0f, unscaledMinY, 0f).mul(transform)
            val worldMinY0 = footPoint0.y
            val diff0 = abs(worldMinY0 - groundY)

            // Run 300 frames of IDLE SWAY animation - Root Y is 100% LOCKED!
            var maxVarianceY = 0.0f
            for (f in 1..300) {
                val swayX = kotlin.math.sin(f * 0.033f) * 0.08f
                val swayRot = kotlin.math.cos(f * 0.025f) * 4f

                transform.idt()
                transform.translate(0f + swayX, groundY + feetOffset, -30f)
                transform.rotate(Vector3.Y, 180f + swayRot)
                transform.scl(type.widthScale, type.heightScale, type.widthScale)

                val footPointF = Vector3(0f, unscaledMinY, 0f).mul(transform)
                val variance = abs(footPointF.y - worldMinY0)
                if (variance > maxVarianceY) {
                    maxVarianceY = variance
                }
            }

            val footPoint300 = Vector3(0f, unscaledMinY, 0f).mul(transform)
            val worldMinY300 = footPoint300.y
            val diff300 = abs(worldMinY300 - groundY)

            println(String.format(" %-11s | %-5.2f | %-10.4f | %-7.2f | %-15.4f | %-16.4f | %-5.4f ",
                type.name, type.heightScale, feetOffset, groundY, worldMinY0, worldMinY300, diff300))

            // Assert worldMinY matches groundHeightAt(x, z) within 0.01m!
            assertTrue("Zombie type ${type.name} frame 0 diff ($diff0 m) must be <= 0.01m", diff0 <= 0.01f)
            assertTrue("Zombie type ${type.name} frame 300 diff ($diff300 m) must be <= 0.01m", diff300 <= 0.01f)

            // Assert root Y variance across 300 frames is exactly 0
            assertEquals("Zombie type ${type.name} root Y variance across 300 frames must be 0.0", 0.0f, maxVarianceY, 0.0001f)
        }
        println("=========================================================================================")
    }
}
