package com.visionpath.ai.ar_navigation

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

/**
 * Large arrow drawn over the camera preview. 0 degrees = straight ahead, negative = left, positive = right.
 * This overlay is SUPPLEMENTARY: every instruction is also spoken and vibrated for users who cannot see it.
 * To upgrade to full ARCore, anchor a 3D arrow to the route using an ARCore Session and Sceneform/Filament.
 */
class DirectionArrowView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.YELLOW; style = Paint.Style.FILL }
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 10f
    }
    private val arrow = Path()

    var bearingDegrees: Float = 0f
        set(value) {
            field = value
            contentDescription = when {
                value < -20f -> "Arrow pointing left"
                value > 20f -> "Arrow pointing right"
                else -> "Arrow pointing straight ahead"
            }
            invalidate()
        }

    var arrived: Boolean = false
        set(value) { field = value; invalidate() }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val s = min(width, height) * 0.4f
        canvas.save()
        canvas.rotate(bearingDegrees, cx, cy)
        arrow.reset()
        if (arrived) {
            arrow.addCircle(cx, cy, s * 0.7f, Path.Direction.CW)
        } else {
            arrow.moveTo(cx, cy - s)                 // tip
            arrow.lineTo(cx + s * 0.7f, cy)
            arrow.lineTo(cx + s * 0.25f, cy)
            arrow.lineTo(cx + s * 0.25f, cy + s)
            arrow.lineTo(cx - s * 0.25f, cy + s)
            arrow.lineTo(cx - s * 0.25f, cy)
            arrow.lineTo(cx - s * 0.7f, cy)
            arrow.close()
        }
        canvas.drawPath(arrow, fill)
        canvas.drawPath(arrow, edge)
        canvas.restore()
    }
}
