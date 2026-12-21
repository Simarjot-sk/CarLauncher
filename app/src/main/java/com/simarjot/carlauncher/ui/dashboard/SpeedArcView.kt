package com.simarjot.carlauncher.ui.dashboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.simarjot.carlauncher.R

/**
 * Custom circular arc gauge that renders the current vehicle speed against [maxSpeed].
 */
class SpeedArcView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val rect = RectF()
    private val strokeWidthPx = 18f * resources.displayMetrics.density

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_arc_track)
        style = Paint.Style.STROKE
        strokeWidth = strokeWidthPx
        strokeCap = Paint.Cap.ROUND
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_widget_sage_accent)
        style = Paint.Style.STROKE
        strokeWidth = strokeWidthPx
        strokeCap = Paint.Cap.ROUND
    }

    var maxSpeed: Float = 140f
    var currentSpeed: Float = if (isInEditMode) 64f else 0f
        set(value) {
            field = value.coerceIn(0f, maxSpeed)
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val pad = strokeWidthPx / 2f + 12f
        rect.set(pad, pad, width - pad, height - pad)

        val startAngle = 135f
        val maxSweep = 270f
        val currentSweep = (currentSpeed / maxSpeed) * maxSweep

        canvas.drawArc(rect, startAngle, maxSweep, false, trackPaint)
        if (currentSweep > 0f) {
            canvas.drawArc(rect, startAngle, currentSweep, false, progressPaint)
        }
    }
}
