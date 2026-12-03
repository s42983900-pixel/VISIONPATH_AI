package com.visionpath.ai.ai_detection

import kotlin.math.max
import kotlin.math.min
import kotlin.math.tan

enum class Side { LEFT, AHEAD, RIGHT }

/** A detected object turned into something the user can act on. */
data class Hazard(val label: String, val distanceM: Double, val side: Side, val risk: Double) {
    val steps: Int get() = max(1, Math.round(distanceM / RiskAssessor.STEP_LENGTH_M).toInt())

    fun spoken(): String {
        val where = when (side) {
            Side.AHEAD -> "ahead"
            Side.LEFT -> "on your left"
            Side.RIGHT -> "on your right"
        }
        return "Caution, $label $where, about $steps ${if (steps == 1) "step" else "steps"} away"
    }
}

/**
 * Same idea as the Java prototype: risk = class weight / distance in steps.
 * Distance is estimated from the bounding-box height and the object's typical real height
 * using the pinhole-camera model. It is an approximation (partly visible objects look closer).
 */
object RiskAssessor {
    const val STEP_LENGTH_M = 0.7
    const val CAUTION = 1.5
    const val DANGER = 3.0
    private const val VERTICAL_FOV_DEG = 60.0

    private val weight = mapOf(
        "person" to 3, "car" to 3, "bus" to 3, "truck" to 3, "motorcycle" to 3, "bicycle" to 3,
        "train" to 3, "dog" to 2, "bench" to 2, "chair" to 2, "dining table" to 2, "couch" to 2,
        "potted plant" to 2, "fire hydrant" to 2, "suitcase" to 2, "traffic light" to 1, "stop sign" to 1
    )
    private val realHeightM = mapOf(
        "person" to 1.7, "car" to 1.5, "bus" to 3.0, "truck" to 3.0, "motorcycle" to 1.2, "bicycle" to 1.0,
        "dog" to 0.5, "bench" to 0.9, "chair" to 0.9, "dining table" to 0.75, "couch" to 0.9,
        "potted plant" to 0.6, "fire hydrant" to 0.7, "suitcase" to 0.6, "traffic light" to 0.9,
        "stop sign" to 0.75
    )

    fun assess(r: RawDetection): Hazard? {
        val realH = realHeightM[r.label] ?: return null       // ignore objects we cannot size
        val boxH = max(1f, r.box.height())
        val focalPx = (r.imageHeight / 2.0) / tan(Math.toRadians(VERTICAL_FOV_DEG / 2))
        val distance = min(15.0, max(0.3, realH * focalPx / boxH))

        val cx = r.box.centerX() / r.imageWidth
        val side = when {
            cx < 0.35f -> Side.LEFT
            cx > 0.65f -> Side.RIGHT
            else -> Side.AHEAD
        }
        val steps = max(1.0, distance / STEP_LENGTH_M)
        val risk = (weight[r.label] ?: 1) / steps
        return Hazard(r.label, distance, side, risk)
    }
}
