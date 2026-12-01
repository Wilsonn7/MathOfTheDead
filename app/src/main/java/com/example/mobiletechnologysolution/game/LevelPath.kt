package com.example.mobiletechnologysolution.game

import com.badlogic.gdx.math.Vector3
import kotlin.math.sqrt

/**
 * Waypoint-based 3D Curvilinear Level Path.
 * Manages distance progress, tangent direction vectors, closest point projection,
 * lateral offset calculation, and sliding collision clamping along curving paths.
 */
class LevelPath(
    val waypoints: List<Vector3>,
    val defaultWidth: Float = 8.0f
) {

    data class ProjectResult(
        val progress: Float,
        val lateralOffset: Float,
        val closestPoint: Vector3,
        val tangent: Vector3,
        val right: Vector3
    )

    private val segmentLengths = FloatArray(waypoints.size - 1)
    private val cumulativeDistances = FloatArray(waypoints.size)

    val totalLength: Float

    init {
        require(waypoints.size >= 2) { "LevelPath must contain at least 2 waypoints" }

        var total = 0f
        cumulativeDistances[0] = 0f

        for (i in 0 until waypoints.size - 1) {
            val len = waypoints[i].dst(waypoints[i + 1])
            segmentLengths[i] = len
            total += len
            cumulativeDistances[i + 1] = total
        }

        totalLength = total
    }

    /**
     * Returns 3D point on path at cumulative distance s.
     */
    fun pointAt(distance: Float): Vector3 {
        val s = distance.coerceIn(0f, totalLength)
        val segIndex = findSegmentIndex(s)

        val s0 = cumulativeDistances[segIndex]
        val s1 = cumulativeDistances[segIndex + 1]
        val segLen = segmentLengths[segIndex]

        val t = if (segLen > 0.001f) (s - s0) / segLen else 0f
        val w0 = waypoints[segIndex]
        val w1 = waypoints[segIndex + 1]

        return Vector3(
            w0.x + t * (w1.x - w0.x),
            w0.y + t * (w1.y - w0.y),
            w0.z + t * (w1.z - w0.z)
        )
    }

    /**
     * Returns normalized tangent vector along path at cumulative distance s.
     */
    fun tangentAt(distance: Float): Vector3 {
        val s = distance.coerceIn(0f, totalLength)
        val segIndex = findSegmentIndex(s)

        val w0 = waypoints[segIndex]
        val w1 = waypoints[segIndex + 1]

        return Vector3(w1.x - w0.x, w1.y - w0.y, w1.z - w0.z).nor()
    }

    /**
     * Projects player 3D position onto the closest point along the path.
     */
    fun projectPlayer(position: Vector3): ProjectResult {
        var bestSeg = 0
        var bestT = 0f
        var minDstSq = Float.MAX_VALUE
        val bestClosestPoint = Vector3()

        for (i in 0 until waypoints.size - 1) {
            val w0 = waypoints[i]
            val w1 = waypoints[i + 1]

            val segVec = Vector3(w1).sub(w0)
            val pVec = Vector3(position).sub(w0)

            val segLenSq = segVec.len2()
            val t = if (segLenSq > 0.0001f) (pVec.dot(segVec) / segLenSq).coerceIn(0f, 1f) else 0f

            val projPoint = Vector3(w0).add(Vector3(segVec).scl(t))
            val dstSq = position.dst2(projPoint)

            if (dstSq < minDstSq) {
                minDstSq = dstSq
                bestSeg = i
                bestT = t
                bestClosestPoint.set(projPoint)
            }
        }

        val progress = cumulativeDistances[bestSeg] + bestT * segmentLengths[bestSeg]

        val tangent = tangentAt(progress)
        val right = Vector3(tangent).crs(0f, 1f, 0f).nor() // Right vector ( horizontal XZ )

        val pToPlayer = Vector3(position).sub(bestClosestPoint)
        val lateralOffset = pToPlayer.dot(right)

        return ProjectResult(
            progress = progress,
            lateralOffset = lateralOffset,
            closestPoint = bestClosestPoint,
            tangent = tangent,
            right = right
        )
    }

    /**
     * Clamps player position laterally within path boundaries with smooth sliding.
     */
    fun clampPlayerPosition(position: Vector3, maxLateralOffset: Float = (defaultWidth / 2f) - 0.8f): Vector3 {
        val proj = projectPlayer(position)
        val clampedOffset = proj.lateralOffset.coerceIn(-maxLateralOffset, maxLateralOffset)

        val targetX = proj.closestPoint.x + proj.right.x * clampedOffset
        val targetZ = proj.closestPoint.z + proj.right.z * clampedOffset

        return Vector3(targetX, position.y, targetZ)
    }

    private fun findSegmentIndex(distance: Float): Int {
        for (i in 0 until waypoints.size - 1) {
            if (distance <= cumulativeDistances[i + 1]) {
                return i
            }
        }
        return (waypoints.size - 2).coerceAtLeast(0)
    }
}
